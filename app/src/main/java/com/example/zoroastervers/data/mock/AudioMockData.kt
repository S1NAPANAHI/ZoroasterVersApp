package com.example.zoroastervers.data.mock

import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode

object AudioMockData {

    val sampleAudiobooks = listOf(
        Audiobook(
            id = "ab_gathas",
            title = "The Gathas: Hymns of Zarathushtra",
            description = "A profound collection of the Gathas, the most sacred texts of Zoroastrianism, believed to have been composed by Zarathushtra himself. Narrated with deep reverence and scholarly insight.",
            coverArtUrl = "https://example.com/gathas_cover.jpg",
            author = "Zarathushtra",
            narrator = "Dr. Ardeshir Mehta",
            category = "Sacred Texts",
            totalDurationMillis = 3600000L * 5, // 5 hours
            isPremium = false,
            episodeIds = listOf("ep_gathas_1", "ep_gathas_2", "ep_gathas_3", "ep_gathas_4", "ep_gathas_5")
        ),
        Audiobook(
            id = "ab_yasna",
            title = "The Yasna: The Principal Liturgy",
            description = "An audio rendition of the Yasna, the primary liturgical collection of the Avesta. Essential for understanding Zoroastrian rituals and prayers.",
            coverArtUrl = "https://example.com/yasna_cover.jpg",
            author = "Ancient Scribes",
            narrator = "Prof. K.R. Cama",
            category = "Sacred Texts",
            totalDurationMillis = 3600000L * 8, // 8 hours
            isPremium = true,
            episodeIds = listOf("ep_yasna_1", "ep_yasna_2", "ep_yasna_3", "ep_yasna_4", "ep_yasna_5", "ep_yasna_6", "ep_yasna_7", "ep_yasna_8")
        ),
        Audiobook(
            id = "ab_history",
            title = "A Brief History of Zoroastrianism",
            description = "Explore the rich and ancient history of Zoroastrianism, from its origins in ancient Persia to its global presence today. A captivating journey through millennia.",
            coverArtUrl = "https://example.com/history_cover.jpg",
            author = "Dr. P.P. Anklesaria",
            narrator = "Sarah Jenkins",
            category = "History",
            totalDurationMillis = 3600000L * 3, // 3 hours
            isPremium = false,
            episodeIds = listOf("ep_history_1", "ep_history_2", "ep_history_3")
        ),
        Audiobook(
            id = "ab_philosophy",
            title = "Zoroastrian Philosophy: Good Thoughts, Words, Deeds",
            description = "Delve into the core philosophical tenets of Zoroastrianism, focusing on the ethical triad of Humata, Hukhta, Hvarshta. Understand its impact on Western thought.",
            coverArtUrl = "https://example.com/philosophy_cover.jpg",
            author = "Various Scholars",
            narrator = "David Attenborough", // Just for fun, a recognizable voice
            category = "Philosophy",
            totalDurationMillis = 3600000L * 4, // 4 hours
            isPremium = true,
            episodeIds = listOf("ep_philosophy_1", "ep_philosophy_2", "ep_philosophy_3", "ep_philosophy_4")
        )
    )

    val sampleEpisodes = listOf(
        AudioEpisode(
            id = "ep_gathas_1",
            seriesId = "ab_gathas",
            title = "Ahunavaiti Gatha (Yasna 28-34)",
            description = "The first and longest Gatha, focusing on Zarathushtra's initial revelations and his call to Ahura Mazda.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-01-15",
            episodeNumber = 1
        ),
        AudioEpisode(
            id = "ep_gathas_2",
            seriesId = "ab_gathas",
            title = "Ushtavaiti Gatha (Yasna 43-46)",
            description = "Hymns of happiness and well-being, emphasizing the choice between good and evil.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-01-15",
            episodeNumber = 2
        ),
        AudioEpisode(
            id = "ep_gathas_3",
            seriesId = "ab_gathas",
            title = "Spenta Mainyu Gatha (Yasna 47-50)",
            description = "Focuses on the Holy Spirit and the creative power of Ahura Mazda.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-01-15",
            episodeNumber = 3
        ),
        AudioEpisode(
            id = "ep_gathas_4",
            seriesId = "ab_gathas",
            title = "Vohu Khshathra Gatha (Yasna 51)",
            description = "Hymns on good dominion and the ideal kingdom of Ahura Mazda.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-01-15",
            episodeNumber = 4
        ),
        AudioEpisode(
            id = "ep_gathas_5",
            seriesId = "ab_gathas",
            title = "Vahishto Ishti Gatha (Yasna 53)",
            description = "The shortest Gatha, dealing with the highest wish and the ultimate reward.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-01-15",
            episodeNumber = 5
        ),

        AudioEpisode(
            id = "ep_yasna_1",
            seriesId = "ab_yasna",
            title = "Yasna 1-11: Invocation and Preparations",
            description = "The initial sections of the Yasna, setting the stage for the ritual.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 1
        ),
        AudioEpisode(
            id = "ep_yasna_2",
            seriesId = "ab_yasna",
            title = "Yasna 12-27: Confession of Faith and Offerings",
            description = "Key prayers and declarations of adherence to the Zoroastrian faith.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 2
        ),
        AudioEpisode(
            id = "ep_yasna_3",
            seriesId = "ab_yasna",
            title = "Yasna 28-34: The Ahunavaiti Gatha (Recitation)",
            description = "A ritual recitation of the first Gatha within the Yasna ceremony.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 3
        ),
        AudioEpisode(
            id = "ep_yasna_4",
            seriesId = "ab_yasna",
            title = "Yasna 35-42: Homage to Water and Fire",
            description = "Sections dedicated to the veneration of sacred elements.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 4
        ),
        AudioEpisode(
            id = "ep_yasna_5",
            seriesId = "ab_yasna",
            title = "Yasna 43-46: The Ushtavaiti Gatha (Recitation)",
            description = "A ritual recitation of the second Gatha.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 5
        ),
        AudioEpisode(
            id = "ep_yasna_6",
            seriesId = "ab_yasna",
            title = "Yasna 47-50: The Spenta Mainyu Gatha (Recitation)",
            description = "A ritual recitation of the third Gatha.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 6
        ),
        AudioEpisode(
            id = "ep_yasna_7",
            seriesId = "ab_yasna",
            title = "Yasna 51: The Vohu Khshathra Gatha (Recitation)",
            description = "A ritual recitation of the fourth Gatha.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 7
        ),
        AudioEpisode(
            id = "ep_yasna_8",
            seriesId = "ab_yasna",
            title = "Yasna 52-72: Concluding Prayers and Blessings",
            description = "The final sections of the Yasna, including various blessings and dedications.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-02-01",
            episodeNumber = 8
        ),

        AudioEpisode(
            id = "ep_history_1",
            seriesId = "ab_history",
            title = "Origins in Ancient Persia",
            description = "Tracing the roots of Zoroastrianism to the Bronze Age and the prophet Zarathushtra.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-03-10",
            episodeNumber = 1
        ),
        AudioEpisode(
            id = "ep_history_2",
            seriesId = "ab_history",
            title = "The Achaemenid Empire and Beyond",
            description = "The golden age of Zoroastrianism under Persian empires and its spread.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-03-10",
            episodeNumber = 2
        ),
        AudioEpisode(
            id = "ep_history_3",
            seriesId = "ab_history",
            title = "Decline, Revival, and Modern Diaspora",
            description = "Challenges faced by the faith, its revival, and the journey of Zoroastrians across the globe.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-03-10",
            episodeNumber = 3
        ),

        AudioEpisode(
            id = "ep_philosophy_1",
            seriesId = "ab_philosophy",
            title = "Dualism and Free Will",
            description = "Understanding the core concept of cosmic dualism and humanity's role in choosing between Asha (truth) and Druj (falsehood).",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-17.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-04-05",
            episodeNumber = 1
        ),
        AudioEpisode(
            id = "ep_philosophy_2",
            seriesId = "ab_philosophy",
            title = "Asha: The Cosmic Order",
            description = "A deep dive into Asha, the principle of truth, order, and righteousness, and its manifestation in the world.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-18.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-04-05",
            episodeNumber = 2
        ),
        AudioEpisode(
            id = "ep_philosophy_3",
            seriesId = "ab_philosophy",
            title = "Humata, Hukhta, Hvarshta: The Ethical Triad",
            description = "Exploring the practical application of Zoroastrian ethics: Good Thoughts, Good Words, Good Deeds.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-19.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-04-05",
            episodeNumber = 3
        ),
        AudioEpisode(
            id = "ep_philosophy_4",
            seriesId = "ab_philosophy",
            title = "Frashokereti: The Renovation of the World",
            description = "The Zoroastrian concept of the ultimate triumph of good over evil and the final renewal of creation.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-20.mp3",
            durationMillis = 3600000L, // 1 hour
            releaseDate = "2024-04-05",
            episodeNumber = 4
        )
    )

    fun getAudiobookById(id: String): Audiobook? {
        return sampleAudiobooks.find { it.id == id }
    }

    fun getEpisodesBySeriesId(seriesId: String): List<AudioEpisode> {
        return sampleEpisodes.filter { it.seriesId == seriesId }
    }

    fun getEpisodeById(id: String): AudioEpisode? {
        return sampleEpisodes.find { it.id == id }
    }
}
