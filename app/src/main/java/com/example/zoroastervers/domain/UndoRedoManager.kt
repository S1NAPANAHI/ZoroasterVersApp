package com.example.zoroastervers.domain

import com.example.zoroastervers.data.TimelineNode
import com.example.zoroastervers.domain.actions.TimelineAction
import com.example.zoroastervers.domain.actions.TimelineAction.* // Import all actions

class UndoRedoManager {
    private val undoStack = ArrayDeque<TimelineAction>()
    private val redoStack = ArrayDeque<TimelineAction>()

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun perform(action: TimelineAction, nodes: MutableList<TimelineNode>) {
        apply(action, nodes)
        undoStack.addLast(action)
        redoStack.clear()
    }

    fun undo(nodes: MutableList<TimelineNode>) {
        if (undoStack.isNotEmpty()) {
            val action = undoStack.removeLast()
            reverse(action, nodes)
            redoStack.addLast(action)
        }
    }

    fun redo(nodes: MutableList<TimelineNode>) {
        if (redoStack.isNotEmpty()) {
            val action = redoStack.removeLast()
            apply(action, nodes)
            undoStack.addLast(action)
        }
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }

    fun getUndoHistory(): List<TimelineAction> = undoStack.toList()

    fun jumpTo(index: Int, nodes: MutableList<TimelineNode>) {
        // Roll back until we reach the desired index
        while (undoStack.size > index + 1) {
            val action = undoStack.removeLast()
            reverse(action, nodes)
            redoStack.addLast(action)
        }
        // Clear redo stack as we've jumped to a new point in history
        redoStack.clear()
    }

    private fun apply(action: TimelineAction, nodes: MutableList<TimelineNode>) {
        when (action) {
            is AddNode -> nodes.add(action.node)
            is AddBranch -> action.from.children.add(action.to)
            is RemoveNode -> nodes.remove(action.node)
            is RemoveBranch -> action.from.children.remove(action.to)
            is MoveNodeAction -> action.node.position = action.to
            is CompoundAction -> action.actions.forEach { apply(it, nodes) }
        }
    }

    private fun reverse(action: TimelineAction, nodes: MutableList<TimelineNode>) {
        when (action) {
            is AddNode -> nodes.remove(action.node)
            is AddBranch -> action.from.children.remove(action.to)
            is RemoveNode -> nodes.add(action.node)
            is RemoveBranch -> action.from.children.add(action.to)
            is MoveNodeAction -> action.node.position = action.from
            is CompoundAction -> action.actions.reversed().forEach { reverse(it, nodes) }
        }
    }
}
