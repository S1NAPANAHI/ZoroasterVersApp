package com.example.zoroastervers.domain

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.NodeDTO
import com.example.zoroastervers.data.ShapeType
import com.example.zoroastervers.data.TimelineGraphDTO
import com.example.zoroastervers.data.TimelineNode
import com.example.zoroastervers.data.TimelineStorage
import com.example.zoroastervers.data.BranchDTO
import com.example.zoroastervers.data.TimelineProject
import com.example.zoroastervers.data.TimelineType
import com.example.zoroastervers.domain.actions.TimelineAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

class TimelineViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = TimelineStorage(application)
    private val projectManager = ProjectManager(application)

    // Active Project State
    private val _activeProject = MutableStateFlow<TimelineProject>(
        TimelineProject(
            id = "master_timeline",
            name = "Master Timeline",
            type = TimelineType.MASTER,
            filePath = application.filesDir.resolve("master_timeline.json").absolutePath
        )
    )
    val activeProject: StateFlow<TimelineProject> = _activeProject

    // Graph state
    private val _nodes = mutableStateListOf<TimelineNode>()
    val nodes: List<TimelineNode> get() = _nodes

    // Managers
    val undoRedoManager = UndoRedoManager()
    private val recognizer = GestureRecognizer()
    private val snapManager = SnapManager()

    // Live feedback states for UI
    private val _snapTarget = MutableStateFlow<TimelineNode?>(null)
    val snapTarget: StateFlow<TimelineNode?> = _snapTarget

    private val _startNode = MutableStateFlow<TimelineNode?>(null)
    val startNode: StateFlow<TimelineNode?> = _startNode

    init {
        loadProject(_activeProject.value) // Load the master project on init
    }

    // Gesture handling
    fun onDragStart(offset: Offset) {
        _startNode.value = snapManager.findNearest(offset, _nodes)
        _snapTarget.value = null
    }

    fun onDrag(currentPosition: Offset) {
        _snapTarget.value = snapManager.findNearest(currentPosition, _nodes)
    }

    fun onDragEnd(strokePoints: List<Offset>) {
        val shape = recognizer.recognize(strokePoints)

        when (shape) {
            ShapeType.Dot -> {
                val node = TimelineNode(position = strokePoints.first())
                undoRedoManager.perform(TimelineAction.AddNode(node), _nodes)
            }
            ShapeType.Line -> {
                val start = strokePoints.first()
                val end = strokePoints.last()

                val actualStartNode = _startNode.value ?: snapManager.findNearest(start, _nodes)
                val actualEndNode = _snapTarget.value ?: snapManager.findNearest(end, _nodes)

                if (actualStartNode != null && actualEndNode != null && actualStartNode != actualEndNode) {
                    undoRedoManager.perform(TimelineAction.AddBranch(actualStartNode, actualEndNode), _nodes)
                } else {
                    // If no nearby nodes, create new ones and then connect
                    val newStart = actualStartNode ?: TimelineNode(position = start)
                    val newEnd = actualEndNode ?: TimelineNode(position = end)

                    val actions = mutableListOf<TimelineAction>()
                    if (actualStartNode == null) actions.add(TimelineAction.AddNode(newStart))
                    if (actualEndNode == null) actions.add(TimelineAction.AddNode(newEnd))
                    actions.add(TimelineAction.AddBranch(newStart, newEnd))

                    if (actions.isNotEmpty()) {
                        undoRedoManager.perform(TimelineAction.CompoundAction(actions, "Created Node(s) and Branch"), _nodes)
                    }
                }
            }
            else -> { /* ignore */ }
        }
        _startNode.value = null
        _snapTarget.value = null
        saveGraph()
    }

    fun undo() {
        undoRedoManager.undo(_nodes)
        saveGraph()
    }
    fun redo() {
        undoRedoManager.redo(_nodes)
        saveGraph()
    }

    private fun saveGraph() {
        val dto = TimelineGraphDTO(
            nodes = _nodes.map { NodeDTO(it.id, it.position.x, it.position.y, it.title, it.timestamp) },
            branches = _nodes.flatMap { from ->
                from.children.map { to -> BranchDTO(from.id, to.id) }
            }
        )
        storage.save(dto, _activeProject.value.filePath)
    }

    fun exportGraph(uri: Uri, context: Context) {
        val dto = TimelineGraphDTO(
            nodes = _nodes.map { NodeDTO(it.id, it.position.x, it.position.y, it.title, it.timestamp) },
            branches = _nodes.flatMap { from ->
                from.children.map { to -> BranchDTO(from.id, to.id) }
            }
        )
        val json = Json.encodeToString(dto)
        context.contentResolver.openOutputStream(uri)?.use {
            it.write(json.toByteArray())
        }
    }

    fun importGraph(uri: Uri, context: Context) {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()?.let { json ->
            val dto = Json.decodeFromString<TimelineGraphDTO>(json)
            val nodeMap = dto.nodes.associate { it.id to TimelineNode(it.id, Offset(it.x, it.y), title = it.title, timestamp = it.timestamp) }
            _nodes.clear()
            _nodes.addAll(nodeMap.values)
            dto.branches.forEach { branch ->
                nodeMap[branch.fromId]?.children?.add(nodeMap[branch.toId]!!)
            }
            undoRedoManager.clear() // Clear undo/redo history after import
            saveGraph() // Save the imported graph
        }
    }



    private fun loadProject(project: TimelineProject) {
        _nodes.clear()
        storage.load(project.filePath)?.let { dto ->
            val nodeMap = dto.nodes.associate { it.id to TimelineNode(it.id, Offset(it.x, it.y), title = it.title, timestamp = it.timestamp) }
            dto.branches.forEach { branch ->
                nodeMap[branch.fromId]?.children?.add(nodeMap[branch.toId]!!)
            }
            _nodes.addAll(nodeMap.values)
        }
        _activeProject.value = project
        undoRedoManager.clear()
    }

    fun createAndSwitchToUserProject(name: String) {
        val newProject = projectManager.createUserTimeline(name)
        loadProject(newProject)
    }
}

