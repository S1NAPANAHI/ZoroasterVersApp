package com.example.zoroastervers.domain.actions

import androidx.compose.ui.geometry.Offset
import com.example.zoroastervers.data.TimelineNode

sealed class TimelineAction(val label: String) {
    data class AddNode(val node: TimelineNode) : TimelineAction("Added Node")
    data class AddBranch(val from: TimelineNode, val to: TimelineNode) : TimelineAction("Created Branch")
    data class RemoveNode(val node: TimelineNode) : TimelineAction("Removed Node")
    data class RemoveBranch(val from: TimelineNode, val to: TimelineNode) : TimelineAction("Removed Branch")
    data class MoveNodeAction(
        val node: TimelineNode,
        val from: Offset,
        val to: Offset
    ) : TimelineAction("Moved Node")
    data class CompoundAction(val actions: List<TimelineAction>, val actionLabel: String) : TimelineAction(actionLabel)
}
