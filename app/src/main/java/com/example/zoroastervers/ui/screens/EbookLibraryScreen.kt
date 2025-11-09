package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EbookLibraryScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ebook Library") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        EbookLibraryContent(
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun EbookLibraryContent(
    modifier: Modifier = Modifier
) {
    val books = remember { sampleBooks }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(books) { book ->
            BookItem(book = book)
        }
    }
}

@Composable
fun BookItem(book: Book) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClick = { expanded = !expanded },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() })
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Book, contentDescription = "Book", modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            if (expanded) {
                Column(modifier = Modifier.padding(start = 32.dp, end = 16.dp, bottom = 8.dp)) {
                    book.volumes.forEach { volume ->
                        VolumeItem(volume = volume)
                    }
                }
            }
        }
    }
}

@Composable
fun VolumeItem(volume: Volume) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = { expanded = !expanded },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() })
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Volume ${volume.number}: ${volume.title}", style = MaterialTheme.typography.titleSmall)
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }
        if (expanded) {
            Column(modifier = Modifier.padding(start = 16.dp)) {
                volume.sagas.forEach { saga ->
                    SagaItem(saga = saga)
                }
            }
        }
    }
}

@Composable
fun SagaItem(saga: Saga) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = { expanded = !expanded },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() })
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Saga: ${saga.title}", style = MaterialTheme.typography.bodyLarge)
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }
        if (expanded) {
            Column(modifier = Modifier.padding(start = 16.dp)) {
                saga.arcs.forEach { arc ->
                    ArcItem(arc = arc)
                }
            }
        }
    }
}

@Composable
fun ArcItem(arc: Arc) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = { expanded = !expanded },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() })
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Arc: ${arc.title}", style = MaterialTheme.typography.bodyMedium)
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }
        if (expanded) {
            Column(modifier = Modifier.padding(start = 16.dp)) {
                arc.issues.forEach { issue ->
                    IssueItem(issue = issue)
                }
            }
        }
    }
}

@Composable
fun IssueItem(issue: Issue) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = { expanded = !expanded },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() })
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Issue ${issue.number}: ${issue.title}", style = MaterialTheme.typography.bodySmall)
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }
        if (expanded) {
            Column(modifier = Modifier.padding(start = 16.dp)) {
                issue.chapters.forEach { chapter ->
                    ChapterItem(chapter = chapter)
                }
            }
        }
    }
}

@Composable
fun ChapterItem(chapter: Chapter) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = { /* TODO: Navigate to chapter content */ },
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.ChevronRight, contentDescription = "Chapter", modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Chapter ${chapter.number}: ${chapter.title}", style = MaterialTheme.typography.bodySmall)
    }
}

// Data Models
data class Chapter(val number: Int, val title: String)
data class Issue(val number: Int, val title: String, val chapters: List<Chapter>)
data class Arc(val title: String, val issues: List<Issue>)
data class Saga(val title: String, val arcs: List<Arc>)
data class Volume(val number: Int, val title: String, val sagas: List<Saga>)
data class Book(val title: String, val volumes: List<Volume>)

// Sample Data
val sampleBooks = listOf(
    Book(
        title = "The Epic of Zoroaster",
        volumes = listOf(
            Volume(
                number = 1,
                title = "The Dawn of Prophecy",
                sagas = listOf(
                    Saga(
                        title = "Zarathushtra's Youth",
                        arcs = listOf(
                            Arc(
                                title = "Early Visions",
                                issues = listOf(
                                    Issue(
                                        number = 1,
                                        title = "The Calling",
                                        chapters = listOf(
                                            Chapter(1, "Birth and Childhood"),
                                            Chapter(2, "The First Revelation")
                                        )
                                    ),
                                    Issue(
                                        number = 2,
                                        title = "Divine Encounters",
                                        chapters = listOf(
                                            Chapter(1, "Meeting Vohu Manah"),
                                            Chapter(2, "The Seven Amesha Spentas")
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Saga(
                        title = "The Great Wanderings",
                        arcs = listOf(
                            Arc(
                                title = "Seeking Truth",
                                issues = listOf(
                                    Issue(
                                        number = 1,
                                        title = "Journey to the East",
                                        chapters = listOf(
                                            Chapter(1, "Encounters with Sages"),
                                            Chapter(2, "Meditations in the Wilderness")
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            ),
            Volume(
                number = 2,
                title = "The Teachings Unveiled",
                sagas = listOf(
                    Saga(
                        title = "Gathas and Hymns",
                        arcs = listOf(
                            Arc(
                                title = "The Message of Asha",
                                issues = listOf(
                                    Issue(
                                        number = 1,
                                        title = "Good Thoughts, Good Words, Good Deeds",
                                        chapters = listOf(
                                            Chapter(1, "The Principle of Asha"),
                                            Chapter(2, "Dualism and Free Will")
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    )
)
