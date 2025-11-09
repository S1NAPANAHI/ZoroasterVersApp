package com.example.zoroastervers.data.repository

import android.content.Context
import com.example.zoroastervers.data.model.TimelineAge
import com.example.zoroastervers.data.model.TimelineEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimelineRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun getTimelineData(): List<TimelineAge> {
        // For now, hardcode the data from timeline.md
        // In a real app, you might parse the markdown file or fetch from a database/API
        return listOf(
            TimelineAge(
                id = "age1",
                title = "Age 1: The Age of Creation",
                yearRange = "Years 1-3000",
                events = listOf(
                    TimelineEvent(
                        id = "event1_1",
                        title = "The creation of the spiritual world.",
                        description = "The initial phase where the spiritual realm came into existence.",
                        yearRange = "Year 1"
                    ),
                    TimelineEvent(
                        id = "event1_2",
                        title = "The creation of the physical world.",
                        description = "The material universe and its elements were formed.",
                        yearRange = "Years 1-3000"
                    ),
                    TimelineEvent(
                        id = "event1_3",
                        title = "The emergence of the first beings.",
                        description = "The appearance of primordial life forms.",
                        yearRange = "Years 1-3000"
                    )
                )
            ),
            TimelineAge(
                id = "age2",
                title = "Age 2: The Golden Age",
                yearRange = "Years 3001-6000",
                events = listOf(
                    TimelineEvent(
                        id = "event2_1",
                        title = "A period of peace and harmony.",
                        description = "An era characterized by tranquility and prosperity.",
                        yearRange = "Years 3001-6000"
                    ),
                    TimelineEvent(
                        id = "event2_2",
                        title = "The reign of the first kings.",
                        description = "The establishment of early monarchies.",
                        yearRange = "Years 3001-6000"
                    ),
                    TimelineEvent(
                        id = "event2_3",
                        title = "The establishment of the first civilizations.",
                        description = "The development of organized societies and cultures.",
                        yearRange = "Years 3001-6000"
                    )
                )
            ),
            TimelineAge(
                id = "age3",
                title = "Age 3: The Age of Mixture",
                yearRange = "Years 6001-9000",
                events = listOf(
                    TimelineEvent(
                        id = "event3_1",
                        title = "The invasion of the evil spirit.",
                        description = "The disruption of harmony by malevolent forces.",
                        yearRange = "Years 6001-9000"
                    ),
                    TimelineEvent(
                        id = "event3_2",
                        title = "The beginning of the conflict between good and evil.",
                        description = "The onset of a cosmic struggle between opposing forces.",
                        yearRange = "Years 6001-9000"
                    ),
                    TimelineEvent(
                        id = "event3_3",
                        title = "The coming of the prophet Zoroaster.",
                        description = "The arrival of the spiritual leader Zoroaster.",
                        yearRange = "Years 6001-9000"
                    )
                )
            ),
            TimelineAge(
                id = "age4",
                title = "Age 4: The Age of Separation",
                yearRange = "Years 9001-12000",
                events = listOf(
                    TimelineEvent(
                        id = "event4_1",
                        title = "The final battle between good and evil.",
                        description = "The climactic confrontation between cosmic forces.",
                        yearRange = "Years 9001-12000"
                    ),
                    TimelineEvent(
                        id = "event4_2",
                        title = "The triumph of good.",
                        description = "The ultimate victory of benevolent forces.",
                        yearRange = "Years 9001-12000"
                    ),
                    TimelineEvent(
                        id = "event4_3",
                        title = "The renovation of the world.",
                        description = "The renewal and purification of the universe.",
                        yearRange = "Years 9001-12000"
                    )
                )
            )
        )
    }
}