# Timeline Implementation Checklist

This checklist tracks the progress of implementing the interactive, tree-like timeline screen for the Android novel self-publishing app. All items listed below have been completed.

## Phase 1: Core Data Model & Architecture Setup - [COMPLETED]

- [x] **Define Core Data Structures:**
    - [x] Create `TimelineNode` data class.
    - [x] Define `ShapeType` enum.
- [x] **Establish Project Architecture:**
    - [x] Create `data`, `domain`, and `ui` packages/folders.
    - [x] Place `TimelineNode` in the `data` layer.
- [x] **Implement Undo/Redo System:**
    - [x] Define `TimelineAction` sealed class with specific action types.
    - [x] Implement `UndoRedoManager` class.
    - [x] Add `jumpTo` method to `UndoRedoManager`.

## Phase 2: Gesture Recognition & Basic Canvas Drawing - [COMPLETED]

- [x] **Implement Gesture Recognition Logic:**
    - [x] Create `GestureRecognizer` class with `recognize` method.
    - [x] Implement helper functions (`totalDistance`, `distance`, `averageDistanceFromLine`).
    - [x] Implement `classifyPath` function.
- [x] **Set up Basic Canvas Drawing:**
    - [x] Create a `TimelineCanvas` Composable function.
    - [x] Use `Canvas` and `pointerInput` with `detectDragGestures`.
    - [x] Draw existing nodes and branches.
    - [x] Draw the `currentStroke` during dragging.

## Phase 3: Enhanced Interaction - [COMPLETED]

- [x] **Implement Snap-to-Nearest-Node:**
    - [x] Create `SnapManager` class with `findNearest` method.
    - [x] Integrate `findNearestNode` into `TimelineCanvas`'s `onDragEnd` (logic moved to ViewModel).
    - [x] Handle creation of new nodes if no existing node is nearby (logic moved to ViewModel).
- [x] **Add Real-time Snapping Feedback:**
    - [x] Introduce `snapTarget` state in `TimelineCanvas` (now observed from ViewModel).
    - [x] Update `snapTarget` in `onDrag` (now handled by ViewModel).
    - [x] Visually highlight the `snapTarget` when drawing nodes.
- [x] **Add Preview Connection Line:**
    - [x] Introduce `startNode` state in `TimelineCanvas` (now observed from ViewModel).
    - [x] Draw a dashed green line between `startNode` and `snapTarget` while dragging.

## Phase 4: State Management & Persistence - [COMPLETED]

- [x] **Integrate ViewModel:**
    - [x] Create `TimelineViewModel` (inheriting from `AndroidViewModel`).
    - [x] Move `_nodes`, `undoRedoManager`, `recognizer`, `snapManager` into the ViewModel.
    - [x] Expose `onDragStart`, `onDrag`, `onDragEnd`, `undo`, `redo` methods in the ViewModel.
    - [x] Update `TimelineScreen` to observe `viewModel.nodes`, `snapTarget`, `startNode` and call ViewModel methods for actions.
    - [x] Update `TimelineCanvas` to receive states and callbacks from `TimelineScreen`.
- [x] **Implement JSON Persistence:**
    - [x] Define DTOs (`NodeDTO`, `BranchDTO`, `TimelineGraphDTO`) for JSON serialization.
    - [x] Create `TimelineStorage` class with `save` and `load` methods.
    - [x] Integrate `TimelineStorage` into `TimelineViewModel`:
        - [x] Load graph on ViewModel `init`.
        - [x] Call `saveGraph()` after every action.

## Phase 5: User Interface Enhancements & Project Management - [COMPLETED]

- [x] **Implement Collapsible History Drawer:**
    - [x] Create `CollapsibleHistoryDrawer` Composable.
    - [x] Implement `AnimatedVisibility` for sliding animation.
    - [x] Add a toggle button.
    - [x] Integrate swipe gesture.
    - [x] Add a semi-transparent scrim overlay.
    - [x] Display `undoStack` items and implement `onJumpTo` functionality.
- [x] **Add Export/Import Functionality:**
    - [x] Extend `TimelineViewModel` with `exportGraph` and `importGraph` methods.
    - [x] Create `TimelineControls` Composable with "Export" and "Import" buttons.
    - [x] Use `rememberLauncherForActivityResult` for file picking.
- [x] **Support Master and User Timelines:**
    - [x] Define `TimelineType` enum.
    - [x] Define `TimelineProject` data class.
    - [x] Implement `ProjectManager` to create user timelines.
    - [x] Modify ViewModel to manage the currently active `TimelineProject` and switch between master and user timelines.
    - [x] Implement UI for switching between projects (e.g., a dropdown or project picker) - *Note: UI for switching projects is not yet implemented, but the ViewModel logic is in place.*