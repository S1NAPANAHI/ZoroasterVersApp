package com.example.zoroastervers.ui.author

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.zoroastervers.ui.author.components.AudienceInsightsSection
import com.example.zoroastervers.ui.author.components.AuthorStatsSection
import com.example.zoroastervers.ui.author.components.CommunityEngagementSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorDashboardScreen(
    navController: NavHostController,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToContent: (contentId: String) -> Unit,
    viewModel: AuthorDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadAuthorContent()
    }

    val hasAccess = uiState.hasAuthorAccess

    if (!hasAccess) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Lock, contentDescription = "Access Denied", modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Access Denied",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "You do not have sufficient permissions to access the author dashboard.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                AuthorStatsSection(
                    totalContent = uiState.totalContent,
                    totalReads = uiState.totalReads,
                    totalFollowers = uiState.totalFollowers,
                    totalLikes = 123, // dummy data
                    totalComments = 45, // dummy data
                    totalEarnings = 123.45f // dummy data
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElevatedButton(
                        onClick = { navController.navigate("author_upload") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Upload Content")
                    }

                    ElevatedButton(
                        onClick = { navController.navigate("publish_update") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Publish Update")
                    }

                    OutlinedButton(
                        onClick = onNavigateToAnalytics,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Analytics")
                    }

                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))

                // Content List
                Text(
                    text = "Your Published Content",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var contentTypeExpanded by remember { mutableStateOf(false) }
                    var selectedContentType by remember { mutableStateOf(ContentType.EBOOK) }
                    ExposedDropdownMenuBox(
                        expanded = contentTypeExpanded,
                        onExpandedChange = { contentTypeExpanded = !contentTypeExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        TextField(
                            value = selectedContentType.name,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = contentTypeExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = contentTypeExpanded,
                            onDismissRequest = { contentTypeExpanded = false }
                        ) {
                            ContentType.values().forEach { contentType ->
                                DropdownMenuItem(
                                    text = { Text(contentType.name) },
                                    onClick = {
                                        selectedContentType = contentType
                                        contentTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    var sortExpanded by remember { mutableStateOf(false) }
                    var selectedSort by remember { mutableStateOf("Most Recent") }
                    ExposedDropdownMenuBox(
                        expanded = sortExpanded,
                        onExpandedChange = { sortExpanded = !sortExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        TextField(
                            value = selectedSort,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false }
                        ) {
                            listOf("Most Recent", "Most Popular").forEach { sortOption ->
                                DropdownMenuItem(
                                    text = { Text(sortOption) },
                                    onClick = {
                                        selectedSort = sortOption
                                        sortExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (uiState.publishedContent.isEmpty()) {
                item {
                    EmptyContentState({ navController.navigate("author_upload") })
                }
            } else {
                items(uiState.publishedContent) { content ->
                    AuthorContentItem(
                        content = content,
                        onContentClick = { onNavigateToContent(content.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                AudienceInsightsSection()
                Spacer(modifier = Modifier.height(24.dp))
                CommunityEngagementSection()
            }
        }
    }
}

@Composable
fun EmptyContentState(onNavigateToUpload: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.LibraryBooks,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No content published yet",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Start sharing your stories with your audience",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onNavigateToUpload) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Upload Your First Content")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorContentItem(
    content: PublishedContent,
    onContentClick: () -> Unit
) {
    Card(
        onClick = onContentClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content.thumbnailUrl?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                content.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Stat(icon = Icons.Default.Visibility, value = content.views.toString())
                    Stat(icon = Icons.Default.ThumbUp, value = content.likes.toString())
                    Stat(icon = Icons.Default.Comment, value = content.comments.toString())
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Badge {
                    Text(content.status.name)
                }
                Spacer(modifier = Modifier.height(8.dp))
                IconButton(onClick = { /* TODO: Show menu */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More actions")
                }
            }
        }
    }
}

@Composable
fun Stat(icon: ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = value, style = MaterialTheme.typography.bodySmall)
    }
}
