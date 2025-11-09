package com.example.zoroastervers.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.Surface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

class VideoClipGenerator(private val context: Context) {

    private val VIDEO_WIDTH = 720
    private val VIDEO_HEIGHT = 1280 // Portrait aspect ratio
    private val VIDEO_BITRATE = 2000000 // 2 Mbps
    private val VIDEO_FRAME_RATE = 30
    private val VIDEO_IFRAME_INTERVAL = 1 // seconds
    private val AUDIO_BITRATE = 128000 // 128 Kbps
    private val AUDIO_SAMPLE_RATE = 44100
    private val TIMEOUT_USEC = 10000L // 10 milliseconds

    suspend fun generateVideoClip(
        audiobookTitle: String,
        audiobookAuthor: String,
        coverArtUri: Uri?,
        audioSourceUri: Uri,
        selectionStartMillis: Long,
        selectionEndMillis: Long,
        outputFile: File
    ): Uri = withContext(Dispatchers.IO) {
        var videoTrackIndex = -1
        var audioTrackIndex = -1
        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var inputSurface: Surface? = null
        var muxerStarted = false
        var audioExtractor: MediaExtractor? = null // Moved declaration

        try {
            // 1. Setup MediaMuxer
            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            // 2. Setup Video Encoder
            val videoFormat = createVideoFormat(VIDEO_WIDTH, VIDEO_HEIGHT, VIDEO_BITRATE, VIDEO_FRAME_RATE, VIDEO_IFRAME_INTERVAL)
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            // 3. Setup Audio Extractor and Encoder
            audioExtractor = MediaExtractor() // Assign to the declared variable
            audioExtractor.setDataSource(context, audioSourceUri, null)
            var audioInputFormat: MediaFormat? = null
            var audioTrackIndexExtractor = -1
            for (i in 0 until audioExtractor.trackCount) {
                val format = audioExtractor.getTrackFormat(i)
                if (format.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                    audioExtractor.selectTrack(i)
                    audioInputFormat = format
                    audioTrackIndexExtractor = i
                    break
                }
            }

            if (audioInputFormat == null) {
                throw RuntimeException("No audio track found in $audioSourceUri")
            }

            val audioOutputFormat = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_AAC,
                AUDIO_SAMPLE_RATE,
                audioInputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            ).apply {
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            }

            audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            audioEncoder.configure(audioOutputFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            audioEncoder.start()

            // Start muxer after all tracks are added
            // Muxer will be started after both video and audio tracks are added.
            // For now, we'll just add the audio track.
            // The actual muxer.start() will be called later when both tracks are ready.

            val audioBufferInfo = MediaCodec.BufferInfo()

            var audioExtractedDone = false
            var videoEncodedDone = false
            var audioEncodedDone = false


            // Process audio
            val audioInputBuffer = ByteBuffer.allocate(1024 * 2) // A reasonable buffer size

            while (!audioEncodedDone) {
                if (!audioExtractedDone) {
                    val inputBufferId = audioEncoder.dequeueInputBuffer(TIMEOUT_USEC)
                    if (inputBufferId >= 0) {
                        val inputBuffer = audioEncoder.getInputBuffer(inputBufferId) ?: continue
                        inputBuffer.clear()
                        val sampleSize = audioExtractor.readSampleData(inputBuffer, 0)
                        val sampleTime = audioExtractor.sampleTime

                        if (sampleSize < 0 || sampleTime >= selectionEndMillis * 1000) {
                            audioEncoder.queueInputBuffer(inputBufferId, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            audioExtractedDone = true
                        } else if (sampleTime < selectionStartMillis * 1000) {
                            // Skip samples before selection start
                            audioExtractor.advance()
                        } else {
                            audioEncoder.queueInputBuffer(inputBufferId, 0, sampleSize, sampleTime - (selectionStartMillis * 1000), 0)
                            audioExtractor.advance()
                        }
                    }
                }

                val outputBufferId = audioEncoder.dequeueOutputBuffer(audioBufferInfo, TIMEOUT_USEC)
                if (outputBufferId >= 0) {
                    val encodedBuffer = audioEncoder.getOutputBuffer(outputBufferId) ?: continue
                    if (audioBufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                        audioBufferInfo.size = 0
                    }
                    if (audioBufferInfo.size != 0) {
                        if (audioTrackIndex == -1) {
                            audioTrackIndex = muxer.addTrack(audioEncoder.outputFormat)
                            muxer.start() // Start muxer after both tracks are added
                        }
                        encodedBuffer.position(audioBufferInfo.offset)
                        encodedBuffer.limit(audioBufferInfo.offset + audioBufferInfo.size)
                        muxer.writeSampleData(audioTrackIndex, encodedBuffer, audioBufferInfo)
                    }
                    audioEncoder.releaseOutputBuffer(outputBufferId, false)
                    if (audioBufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        audioEncodedDone = true
                    }
                } else if (outputBufferId == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (audioTrackIndex == -1) {
                        audioTrackIndex = muxer.addTrack(audioEncoder.outputFormat)
                        muxer.start() // Start muxer after both tracks are added
                    }
                }
            }

            // 4. Video Frame Generation and Muxing
            val videoBufferInfo = MediaCodec.BufferInfo()
            var allInputEncoded = false
            var allOutputEncoded = false

            var presentationTimeUs: Long = 0

            while (!allOutputEncoded) {
                // Drain video encoder output
                val encoderStatus = videoEncoder.dequeueOutputBuffer(videoBufferInfo, TIMEOUT_USEC)
                if (encoderStatus == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    // no output available yet
                } else if (encoderStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (videoTrackIndex != -1) throw RuntimeException("video format changed twice")
                    videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                    if (audioTrackIndex != -1 && !muxerStarted) {
                        muxer.start()
                        muxerStarted = true
                    }
                } else if (encoderStatus < 0) {
                    // unexpected status
                } else {
                    val encodedData = videoEncoder.getOutputBuffer(encoderStatus)
                        ?: throw RuntimeException("encoderOutputBuffer $encoderStatus was null")

                    if (videoBufferInfo.size != 0) {
                        if (videoTrackIndex == -1) throw RuntimeException("muxer not started")
                        encodedData.position(videoBufferInfo.offset)
                        encodedData.limit(videoBufferInfo.offset + videoBufferInfo.size)
                        muxer.writeSampleData(videoTrackIndex, encodedData, videoBufferInfo)
                    }

                    videoEncoder.releaseOutputBuffer(encoderStatus, false)
                    if ((videoBufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        allOutputEncoded = true
                    }
                }

                if (!allInputEncoded) {
                    // Draw frame
                    val canvas = inputSurface.lockCanvas(null)
                    try {
                        // Clear canvas
                        canvas.drawColor(Color.BLACK)

                        // Draw cover art
                        coverArtUri?.let {
                            val bitmap = BitmapFactory.decodeStream(context.contentResolver.openInputStream(it))
                            val src = Rect(0, 0, bitmap.width, bitmap.height)
                            val dst = Rect(0, 0, VIDEO_WIDTH, VIDEO_WIDTH) // Square cover art
                            canvas.drawBitmap(bitmap, src, dst, null)
                        }

                        // Draw title
                        val titlePaint = TextPaint().apply {
                            color = Color.WHITE
                            textSize = 60f
                            isAntiAlias = true
                        }
                        val titleLayout = StaticLayout.Builder.obtain(audiobookTitle, 0, audiobookTitle.length, titlePaint, VIDEO_WIDTH - 40)
                            .setAlignment(Layout.Alignment.ALIGN_CENTER)
                            .build()
                        canvas.save()
                        canvas.translate(20f, (VIDEO_WIDTH + 40).toFloat())
                        titleLayout.draw(canvas)
                        canvas.restore()

                        // Draw author
                        val authorPaint = TextPaint().apply {
                            color = Color.LTGRAY
                            textSize = 40f
                            isAntiAlias = true
                        }
                        val authorLayout = StaticLayout.Builder.obtain(audiobookAuthor, 0, audiobookAuthor.length, authorPaint, VIDEO_WIDTH - 40)
                            .setAlignment(Layout.Alignment.ALIGN_CENTER)
                            .build()
                        canvas.save()
                        canvas.translate(20f, (VIDEO_WIDTH + 40 + titleLayout.height + 20).toFloat())
                        authorLayout.draw(canvas)
                        canvas.restore()

                        // Draw progress bar
                        val progress = (presentationTimeUs.toFloat() / ((selectionEndMillis - selectionStartMillis) * 1000))
                        val progressRect = Rect(20, VIDEO_HEIGHT - 100, (VIDEO_WIDTH - 20), VIDEO_HEIGHT - 80)
                        val progressPaint = Paint().apply { color = Color.LTGRAY }
                        canvas.drawRect(progressRect, progressPaint)
                        progressPaint.color = Color.WHITE
                        progressRect.right = (20 + (VIDEO_WIDTH - 40) * progress).toInt()
                        canvas.drawRect(progressRect, progressPaint)

                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                    }

                    presentationTimeUs += 1_000_000 / VIDEO_FRAME_RATE
                    if (presentationTimeUs >= (selectionEndMillis - selectionStartMillis) * 1000) {
                        videoEncoder.signalEndOfInputStream()
                        allInputEncoded = true
                    }
                }
            }

            // For now, just return a dummy URI
            Uri.fromFile(outputFile)
        } finally {
            videoEncoder?.stop()
            videoEncoder?.release()
            audioEncoder?.stop()
            audioEncoder?.release()
            muxer?.stop()
            muxer?.release()
            inputSurface?.release()
            audioExtractor?.release() // Release audio extractor
        }
    }

    private fun createVideoFormat(width: Int, height: Int, bitrate: Int, frameRate: Int, iFrameInterval: Int): MediaFormat {
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height)
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, iFrameInterval)
        return format
    }
}