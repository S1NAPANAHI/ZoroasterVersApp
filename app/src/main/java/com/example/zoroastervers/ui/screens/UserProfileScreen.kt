package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.preferences.UserPreferences
import com.example.zoroastervers.data.preferences.UserPreferenceData
import com.example.zoroastervers.data.preferences.readerSettingsDataStore
import com.example.zoroastervers.ui.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    onNavigateBack: () -> Unit,
    onNavigateToThemeSettings: () -> Unit,
    onNavigateToReadingProgress: () -> Unit,
    onNavigateToAccountSettings: () -> Unit,
    onNavigateToEbookLibrary: () -> Unit,
    onNavigateToOpenSourceLicenses: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToHelpSupport: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onLogout: () -> Unit,
    viewModel: UserProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context.readerSettingsDataStore) }
    val userPreferenceData by userPreferences.userPreferenceDataFlow.collectAsStateWithLifecycle(
        initialValue = UserPreferenceData(
            themeMode = com.example.zoroastervers.ui.theme.ThemeMode.SYSTEM,
            dynamicColor = true,
            fontSize = 18f,
            lineSpacing = 1.5f,
            paragraphSpacing = 8f,
            typographyStyle = "default",
            textMarginHorizontal = 0f,
            backgroundTexture = "None",
            enableVerticalScroll = true,
            autoScrollSpeed = 30,
            enableAutoScroll = false,
            keepScreenOn = false,
            enableNightMode = false,
            enableAudio = false,
            audioSpeed = 1.0f,
            audioVolume = 0.8f,
            highlightEnabled = true,
            notesEnabled = true,
            bookmarksEnabled = true,
            lastReadChapter = 1,
            lastReadVerse = 1,
            dailyReminderEnabled = false,
            reminderTime = "08:00",
            studyGoalMinutes = 15,
            analyticsEnabled = false,
            cloudSyncEnabled = false,
            ttsSpeed = 1.0f,
            appIcon = "Default",
            accentColor = "Default",
            showHomeNav = true,
            showLibraryNav = true,
            showAudioHomeNav = true,
            showCharactersNav = true,
            showTimelineNav = true,
            showProfileNav = true,
            showContinueReading = true,
            showRecentlyAdded = true,
            showRecommendations = true,
            wallpaperUri = null
        )
    )

    var showDailyGoalDialog by remember { mutableStateOf(false) }
    var showReminderTimeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Profile Header
            item {
                UserProfileHeader(
                    isLoggedIn = uiState.isLoggedIn,
                    userName = uiState.currentUser?.username ?: "Guest User",
                    userEmail = uiState.currentUser?.email ?: "guest@zoroaster.app",
                    isPremiumUser = uiState.currentUser?.isPremium ?: false
                )
            }

            // Account Settings
            if (uiState.isLoggedIn) {
                item {
                    ProfileSectionTitle("Account")
                }

                item {
                    ProfileSettingsCard {
                        ProfileSettingItem(
                            title = "Theme & Appearance",
                            subtitle = "Customize reading experience",
                            icon = Icons.Default.Palette,
                            onClick = onNavigateToThemeSettings
                        )

                        Divider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )

                        ProfileSettingItem(
                            title = "Reading Progress",
                            subtitle = "View your reading statistics",
                            icon = Icons.Default.Analytics,
                            onClick = onNavigateToReadingProgress
                        )

                        Divider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )

                        ProfileSettingItem(
                            title = "Ebook Library",
                            subtitle = "Browse your ebook collection",
                            icon = Icons.Default.MenuBook,
                            onClick = onNavigateToEbookLibrary
                        )

                        Divider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )

                        ProfileSettingItem(
                            title = "Account Settings",
                            subtitle = "Manage your account",
                            icon = Icons.Default.Settings,
                            onClick = onNavigateToAccountSettings
                        )
                    }
                }
            }

            // Reading Goals & Reminders
            if (uiState.isLoggedIn) {
                item {
                    ProfileSectionTitle("Reading Goals & Reminders")
                }

                item {
                    ProfileSettingsCard {
                        ProfileSettingItem(
                            title = "Set Daily Goal",
                            subtitle = "${userPreferenceData.studyGoalMinutes} minutes per day",
                            icon = Icons.Default.CheckCircle,
                            onClick = { showDailyGoalDialog = true }
                        )

                        Divider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )

                        ProfileSettingItem(
                            title = "Reading Reminders",
                            subtitle = if (userPreferenceData.dailyReminderEnabled) "Daily at ${userPreferenceData.reminderTime}" else "Off",
                            icon = Icons.Default.Notifications,
                            onClick = { showReminderTimeDialog = true }
                        )
                    }
                }
            }

            // App Settings
            item {
                ProfileSectionTitle("App")
            }

            item {
                ProfileSettingsCard {
                    ProfileSettingItem(
                        title = "About",
                        subtitle = "App info and version",
                        icon = Icons.Default.Info,
                        onClick = onNavigateToAbout
                    )

                    Divider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    ProfileSettingItem(
                        title = "Help & Support",
                        subtitle = "Get help and support",
                        icon = Icons.Default.Help,
                        onClick = onNavigateToHelpSupport
                    )

                    Divider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    ProfileSettingItem(
                        title = "App Updates",
                        subtitle = "See what's new",
                        icon = Icons.Default.Notifications,
                        onClick = onNavigateToUpdates
                    )
                }
            }

            // Logout Button
            if (uiState.isLoggedIn) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
            item {
                if (showDailyGoalDialog) {
                    DailyGoalDialog(
                        currentGoal = userPreferenceData.studyGoalMinutes,
                        onDismiss = { showDailyGoalDialog = false },
                        onSave = { newGoal ->
                            viewModel.viewModelScope.launch {
                                userPreferences.updateStudyGoalMinutes(newGoal)
                            }
                            showDailyGoalDialog = false
                        }
                    )
                }
            }
            item {
                if (showReminderTimeDialog) {
                    ReminderTimeDialog(
                        currentReminderTime = userPreferenceData.reminderTime,
                        dailyReminderEnabled = userPreferenceData.dailyReminderEnabled,
                        onDismiss = { showReminderTimeDialog = false },
                        onSave = { time, enabled ->
                            viewModel.viewModelScope.launch {
                                userPreferences.updateReminderTime(time)
                                userPreferences.updateDailyReminderEnabled(enabled)
                            }
                            showReminderTimeDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UserProfileHeader(
    isLoggedIn: Boolean,
    userName: String,
    userEmail: String,
    isPremiumUser: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Avatar
            Box {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (isPremiumUser) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD700))
                            .align(Alignment.BottomEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Premium",
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User Name
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            // User Email
            Text(
                text = userEmail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )

            // Premium Badge
            if (isPremiumUser) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFD700).copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Premium Member",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun ProfileSettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(4.dp)
        ) {
            content()
        }
    }
}

@Composable
fun ProfileSettingItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = title,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        Icon(
            Icons.AutoMirrored.Filled.NavigateNext,
            contentDescription = "Navigate",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimeDialog(
    currentReminderTime: String,
    dailyReminderEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit
) {
    var newTime by rememberSaveable { mutableStateOf(currentReminderTime) }
    var newEnabled by rememberSaveable { mutableStateOf(dailyReminderEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Reading Reminder") },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Enable Daily Reminder")
                    Switch(checked = newEnabled, onCheckedChange = { newEnabled = it })
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newTime,
                    onValueChange = { newTime = it },
                    label = { Text("Reminder Time (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(newTime, newEnabled) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyGoalDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var newGoal by rememberSaveable { mutableStateOf(currentGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Daily Reading Goal") },
        text = {
            Column {
                Text("How many minutes would you like to read per day?")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newGoal,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() } || newValue.isEmpty()) {
                            newGoal = newValue
                        }
                    },
                    label = { Text("Minutes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(newGoal.toIntOrNull() ?: 0) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
