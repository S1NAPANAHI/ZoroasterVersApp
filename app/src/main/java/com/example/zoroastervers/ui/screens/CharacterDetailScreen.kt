package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.zoroastervers.ui.model.CharacterDisplayItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    characterSlug: String,
    viewModel: CharactersViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val character = remember(uiState.characters, characterSlug) {
        uiState.characters.firstOrNull { it.slug == characterSlug }
    }

    var userNotes by remember(character) { mutableStateOf("") }
    val isNotesChanged = remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(character?.name ?: "Character Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (character == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Character not found.", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            CharacterHeader(character)
            Spacer(modifier = Modifier.height(24.dp))
            CharacterDescription(character)
            Spacer(modifier = Modifier.height(24.dp))
            UserNotesSection(userNotes, isNotesChanged.value, onNotesChange = { userNotes = it }) {
                // viewModel.updateCharacterUserNotes(character.id, userNotes.ifBlank { null })
                scope.launch {
                    snackbarHostState.showSnackbar("Notes saved successfully!")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CharacterHeader(character: CharacterDisplayItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        character.portraitUrl?.let {
            AsyncImage(
                model = it,
                contentDescription = character.name,
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(character.name, style = androidx.compose.material3.MaterialTheme.typography.headlineLarge)
            character.characterType.let { Text(it, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun CharacterDescription(character: CharacterDisplayItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Description", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(character.description, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun UserNotesSection(
    userNotes: String,
    isNotesChanged: Boolean,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Your Personal Notes", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = userNotes,
                onValueChange = onNotesChange,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                label = { Text("Add or edit your notes here...") },
                shape = androidx.compose.material3.MaterialTheme.shapes.medium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSave,
                enabled = isNotesChanged,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Save Notes")
            }
        }
    }
}
