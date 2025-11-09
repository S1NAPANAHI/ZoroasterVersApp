package com.example.zoroastervers.ui.common

import com.example.zoroastervers.ui.theme.BlueArc
import com.example.zoroastervers.ui.theme.GreenArc
import com.example.zoroastervers.ui.theme.PinkArc
import com.example.zoroastervers.ui.theme.YellowArc

fun sampleTimeline(): Timeline = Timeline(
    events = listOf(
        TimelineEvent(
            id = "A",
            title = "Main Event A",
            color = YellowArc,
            subEvents = listOf(
                SubEvent("A1", "Sub Event A.1", chapterId = "chapter_a1", details = listOf("Detail A1.1", "Detail A1.2")),
                SubEvent("A2", "Sub Event A.2", chapterId = "chapter_a2", details = listOf("Detail A2.1", "Detail A2.2", "Detail A2.3"))
            )
        ),
        TimelineEvent(
            id = "B",
            title = "Main Event B",
            color = BlueArc,
            subEvents = emptyList()
        ),
        TimelineEvent(
            id = "C",
            title = "Main Event C",
            color = PinkArc,
            subEvents = listOf(
                SubEvent("C1", "Sub Event C.1", chapterId = "chapter_c1", details = listOf("Detail C1.1")),
                SubEvent("C2", "Sub Event C.2", chapterId = "chapter_c2", details = listOf("Detail C2.1", "Detail C2.2"))
            )
        ),
        TimelineEvent(
            id = "D",
            title = "Main Event D",
            color = GreenArc,
            subEvents = listOf(
                SubEvent("D1", "Sub Event D.1", chapterId = "chapter_d1", details = listOf("Detail D1.1", "Detail D1.2")),
                SubEvent("D2", "Sub Event D.2", chapterId = "chapter_d2", details = listOf("Detail D2.1"))
            )
        )
    )
)
