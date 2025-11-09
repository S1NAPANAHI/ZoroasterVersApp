package com.example.zoroastervers

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.zoroastervers.data.model.UserRole
import com.example.zoroastervers.ui.auth.BackendAuthViewModel
import com.example.zoroastervers.ui.components.AppSidebar
import com.example.zoroastervers.ui.navigation.Screen
import com.example.zoroastervers.ui.navigation.ZoroasterversNavigation
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel
import com.example.zoroastervers.ui.reader.ScreenOrientation
import com.example.zoroastervers.ui.settings.SettingsViewModel
import com.example.zoroastervers.ui.theme.ZoroasterVersTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            Log.d("MainActivity", "Starting onCreate")
            enableEdgeToEdge()

            setContent {
                val readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
                val readerSettings by readerSettingsViewModel.settings.collectAsStateWithLifecycle()
                val context = LocalContext.current

                LaunchedEffect(readerSettings.screenOrientation) {
                    val activity = context as ComponentActivity
                    activity.requestedOrientation = when (readerSettings.screenOrientation) {
                        ScreenOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        ScreenOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }

                val settingsViewModel: SettingsViewModel = hiltViewModel()
                val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

                ZoroasterVersTheme(
                    themeMode = settingsUiState.themeMode,
                    dynamicColor = settingsUiState.dynamicColor
                ) {
                    val navController = rememberNavController()
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    val backendAuthViewModel: BackendAuthViewModel = hiltViewModel()
                    val isAuthenticated by backendAuthViewModel.isAuthenticated.collectAsStateWithLifecycle()
                    val currentUser by backendAuthViewModel.currentUser.collectAsStateWithLifecycle()

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            AppSidebar(
                                currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "",
                                isLoggedIn = isAuthenticated,
                                isPremiumUser = backendAuthViewModel.isPremiumUser(),
                                userName = currentUser?.username ?: "Guest User",
                                userEmail = currentUser?.email ?: "guest@zoroaster.app",
                                userRole = currentUser?.role ?: UserRole.READER,
                                onNavigateToRoute = { route ->
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    scope.launch { drawerState.close() }
                                },
                                onNavigateToProfile = { navController.navigate("profile"); scope.launch { drawerState.close() } },
                                onNavigateToLogin = { navController.navigate("login"); scope.launch { drawerState.close() } },
                                onNavigateToAudioPlayer = { navController.navigate(Screen.AudioHome.route); scope.launch { drawerState.close() } },
                                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route); scope.launch { drawerState.close() } },
                                onClose = { scope.launch { drawerState.close() } }
                            )
                        }
                    ) {
                        ZoroasterversNavigation(
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            navController = navController
                        )
                    }
                }
            }
            Log.d("MainActivity", "onCreate completed successfully")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
            // Fallback to a basic error screen
            setContent {
                MaterialTheme {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = e.message ?: "Unknown error")
                    }
                }
            }
        }
    }
}
