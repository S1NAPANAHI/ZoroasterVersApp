package com.example.zoroastervers.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.ui.theme.ZoroasterVersTheme

@Composable
fun ShimmerAnimation(
    isLoading: Boolean,
    contentAfterLoading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    shimmerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    highlightColor: Color = MaterialTheme.colorScheme.surface
) {
    if (!isLoading) {
        contentAfterLoading()
    } else {
        val transition = rememberInfiniteTransition(label = "shimmerTransition")
        val translateAnim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ), label = "shimmerTranslate"
        )

        val brush = Brush.linearGradient(
            colors = listOf(shimmerColor, highlightColor, shimmerColor),
            start = Offset(x = translateAnim - 500f, y = 0f),
            end = Offset(x = translateAnim + 500f, y = 0f)
        )

        Box(modifier = modifier.background(brush)) {
            contentAfterLoading()
        }
    }
}

@Composable
fun BookListItemSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .width(60.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAfterLoading = {}
            )
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                ShimmerAnimation(
                    isLoading = true,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentAfterLoading = {}
                )
                Spacer(Modifier.height(8.dp))
                ShimmerAnimation(
                    isLoading = true,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentAfterLoading = {}
                )
                Spacer(Modifier.height(8.dp))
                ShimmerAnimation(
                    isLoading = true,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentAfterLoading = {}
                )
            }
        }
    }
}

@Composable
fun CharacterCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .aspectRatio(0.8f),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAfterLoading = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(20.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentAfterLoading = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun AudiobookCardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(150.dp)
    ) {
        ShimmerAnimation(
            isLoading = true,
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentAfterLoading = {}
        )
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerAnimation(
            isLoading = true,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentAfterLoading = {}
        )
        Spacer(modifier = Modifier.height(4.dp))
        ShimmerAnimation(
            isLoading = true,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentAfterLoading = {}
        )
    }
}

@Composable
fun AudiobookListItemSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerAnimation(
            isLoading = true,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentAfterLoading = {}
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp)),
            contentAfterLoading = {}
            )
            Spacer(modifier = Modifier.height(4.dp))
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentAfterLoading = {}
            )
            Spacer(modifier = Modifier.height(4.dp))
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentAfterLoading = {}
            )
        }
    }
}

@Composable
fun ProminentContinueListeningCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            ShimmerAnimation(
                isLoading = true,
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                contentAfterLoading = {}
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    ShimmerAnimation(
                        isLoading = true,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(24.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentAfterLoading = {}
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ShimmerAnimation(
                        isLoading = true,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(20.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentAfterLoading = {}
                    )
                }
                ShimmerAnimation(
                    isLoading = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentAfterLoading = {}
                )
                ShimmerAnimation(
                    isLoading = true,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentAfterLoading = {}
                )
            }
        }
    }
}

@Composable
fun ProminentFeaturedAudiobookCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp) // Make it taller than continue listening
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        ShimmerAnimation(
            isLoading = true,
            modifier = Modifier.fillMaxSize(),
            contentAfterLoading = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AudiobookCardSkeletonPreview() {
    ZoroasterVersTheme {
        AudiobookCardSkeleton()
    }
}

@Preview(showBackground = true)
@Composable
fun AudiobookListItemSkeletonPreview() {
    ZoroasterVersTheme {
        AudiobookListItemSkeleton()
    }
}

@Preview(showBackground = true)
@Composable
fun ProminentContinueListeningCardSkeletonPreview() {
    ZoroasterVersTheme {
        ProminentContinueListeningCardSkeleton()
    }
}

@Preview(showBackground = true)
@Composable
fun ProminentFeaturedAudiobookCardSkeletonPreview() {
    ZoroasterVersTheme {
        ProminentFeaturedAudiobookCardSkeleton()
    }
}
