package com.example.zoroastervers.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zoroastervers.ui.login.LoginScreen
import com.example.zoroastervers.ui.auth.BackendAuthViewModel
import com.example.zoroastervers.ui.audio.AudioHomeScreen
import com.example.zoroastervers.ui.audio.AudiobookDetailScreen
import com.example.zoroastervers.ui.audio.AudioPlayerScreen
import com.example.zoroastervers.ui.audiobook.AudiobookScreen
import com.example.zoroastervers.ui.podcast.PodcastScreen
import com.example.zoroastervers.ui.reader.ReaderScreen
import com.example.zoroastervers.ui.timeline.TimelineScreen
import com.example.zoroastervers.ui.screens.SubscriptionScreen
import com.example.zoroastervers.ui.screens.SignUpScreen
import com.example.zoroastervers.ui.screens.UserProfileScreen
import com.example.zoroastervers.ui.screens.ReadingProgressScreen
import com.example.zoroastervers.ui.screens.AccountSettingsScreen
import com.example.zoroastervers.ui.screens.OfflineContentScreen
import com.example.zoroastervers.ui.screens.AboutScreen
import com.example.zoroastervers.ui.screens.LibraryScreen
import com.example.zoroastervers.ui.screens.CharactersScreen
import com.example.zoroastervers.ui.screens.EbookLibraryScreen
import com.example.zoroastervers.ui.screens.OpenSourceLicensesScreen
import com.example.zoroastervers.ui.userfiles.UserFilesScreen
import com.example.zoroastervers.ui.screens.HomeScreen
import com.example.zoroastervers.ui.screens.AnimatedSplashScreen
import com.example.zoroastervers.ui.author.upload.ContentUploadScreen
import com.example.zoroastervers.ui.author.upload.PublishUpdateScreen
import androidx.navigation.navigation

import com.example.zoroastervers.ui.screens.UpdatesScreen

import com.example.zoroastervers.ui.screens.CharacterDetailScreen
import com.example.zoroastervers.ui.screens.AdvancedSearchScreen
import com.example.zoroastervers.ui.donation.EnhancedDonationScreen
import com.example.zoroastervers.ui.donation.DonationScreen
import com.example.zoroastervers.ui.screens.AppThemeSettingsScreen
import com.example.zoroastervers.ui.screens.HomeScreenSettingsScreen
import com.example.zoroastervers.ui.screens.NavigationSettingsScreen
import com.example.zoroastervers.ui.screens.PersonalizationSettingsScreen
import com.example.zoroastervers.ui.screens.ReadingSettingsScreen
import com.example.zoroastervers.ui.screens.SettingsScreen
import com.example.zoroastervers.ui.author.AuthorDashboardScreen

@Composable
fun ZoroasterversNavigation(
    onOpenDrawer: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            val authViewModel: BackendAuthViewModel = hiltViewModel()
            val isAuthenticated by authViewModel.isAuthenticated.collectAsStateWithLifecycle()
            AnimatedSplashScreen(
                onAnimationComplete = {
                    navController.navigate(if (isAuthenticated) "mainGraph" else "login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                navController = navController,
                onLoginSuccess = {
                    navController.navigate("mainGraph") {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("signup") {
            SignUpScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate("mainGraph") {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToSignIn = {
                    navController.navigate("login") {
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }

        navigation(startDestination = Screen.Home.route, route = "mainGraph") {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToReader = { bookId ->
                        navController.navigate("${Screen.Reader.route}/$bookId")
                    },
                    onNavigateToUserFiles = {
                        navController.navigate("user_files")
                    },
                    onOpenDrawer = onOpenDrawer
                )
            }

            composable("logout") {
                val authViewModel: BackendAuthViewModel = hiltViewModel()
                LaunchedEffect(Unit) {
                    authViewModel.signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }

            composable("library") {
                LibraryScreen(
                    onNavigateToReader = { bookId ->
                        navController.navigate("${Screen.Reader.route}/$bookId")
                    },
                    onNavigateBack = { navController.popBackStack() },
                    onOpenDrawer = onOpenDrawer
                )
            }

            composable("ebook_library") {
                EbookLibraryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AudioHome.route) {
                AudioHomeScreen(
                    onNavigateToAudiobookDetail = { _ ->
                        navController.navigate(Screen.Audiobook.route)
                    },
                    onNavigateToPodcastDetail = { _ ->
                        navController.navigate(Screen.Podcast.route)
                    },
                    onNavigateToPlayer = { episodeId ->
                        navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", episodeId))
                    },
                    onMenuClick = onOpenDrawer,
                    onSearchClick = { navController.navigate(Screen.Search.route) }
                )
            }

            composable(
                route = Screen.AudiobookDetail.route,
                arguments = listOf(navArgument("audiobookId") { type = NavType.StringType })
            ) {
                AudiobookDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPlayer = { episodeId ->
                        navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", episodeId))
                    }
                )
            }

            composable(Screen.Podcast.route) {
                PodcastScreen(navController = navController)
            }

            composable(Screen.Audiobook.route) {
                AudiobookScreen(navController = navController)
            }

            composable(
                route = Screen.AudioPlayer.route,
                arguments = listOf(navArgument(
                    "episodeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val episodeId = backStackEntry.arguments?.getString("episodeId") ?: ""
                AudioPlayerScreen(
                    navController = navController,
                    episodeId = episodeId
                )
            }

            composable("${Screen.Reader.route}/{bookId}", arguments = listOf(navArgument("bookId") { type = NavType.StringType })) {
                backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId")
                ReaderScreen(bookId = bookId)
            }

            composable("reader_settings") {
                ReadingSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                "character/{characterSlug}",
                arguments = listOf(navArgument("characterSlug") { type = NavType.StringType })
            ) { backStackEntry ->
                val characterSlug = backStackEntry.arguments?.getString("characterSlug") ?: ""
                CharacterDetailScreen(
                    characterSlug = characterSlug,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Search.route) {
                AdvancedSearchScreen(
                    onNavigateToResult = { resultId: String ->
                        navController.navigate("${Screen.Reader.route}/$resultId")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Characters.route) {
                CharactersScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCharacterDetail = { characterSlug ->
                        navController.navigate("character/$characterSlug")
                    }
                )
            }

            composable(Screen.Timeline.route) {
                TimelineScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("subscription") {
                SubscriptionScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MainSettings.route) {
                SettingsScreen(
                    navController = navController,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SettingsAppTheme.route) {
                AppThemeSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SettingsReading.route) {
                ReadingSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SettingsPersonalization.route) {
                PersonalizationSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SettingsNavigation.route) {
                NavigationSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SettingsHomeScreen.route) {
                HomeScreenSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                UserProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToThemeSettings = { navController.navigate(Screen.MainSettings.route) },
                    onNavigateToReadingProgress = { navController.navigate("reading_progress") },
                    onNavigateToAccountSettings = { navController.navigate("account_settings") },
                    onNavigateToEbookLibrary = { navController.navigate("ebook_library") },
                    onNavigateToOpenSourceLicenses = { navController.navigate("open_source_licenses") },
                    onNavigateToAbout = { navController.navigate(Screen.About.route) },
                    onNavigateToHelpSupport = { /* TODO: Implement Help & Support Screen */ },
                    onNavigateToUpdates = { navController.navigate("updates") },
                    onLogout = { navController.navigate("logout") }
                )
            }

            composable("reading_progress") {
                ReadingProgressScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("account_settings") {
                AccountSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("offline") {
                OfflineContentScreen(
                    onNavigateBack = { navController.popBackStack() },
                    isPremiumUser = false
                )
            }

            composable(Screen.About.route) {
                AboutScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToOpenSourceLicenses = { navController.navigate("open_source_licenses") }
                )
            }

            composable("open_source_licenses") {
                OpenSourceLicensesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("user_files") {
                UserFilesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Donation.route) {
                val useEnhancedDonation = remember { mutableStateOf(true) } // TODO: Replace with actual preference
                if (useEnhancedDonation.value) {
                    EnhancedDonationScreen(navController = navController)
                } else {
                    DonationScreen(navController = navController)
                }
            }

            composable(Screen.AuthorDashboard.route) {
                AuthorDashboardScreen(
                    navController = navController,
                    onNavigateToAnalytics = { /* TODO */ },
                    onNavigateToContent = { /* TODO */ }
                )
            }

            composable("author_upload") {
                ContentUploadScreen(
                    onClose = { navController.popBackStack() },
                    onPublished = { _ ->
                        // TODO: navigate to content detail, for now go back
                        navController.popBackStack()
                    }
                )
            }

            composable("publish_update") {
                PublishUpdateScreen(
                    navController = navController
                )
            }

            composable("updates") {
                UpdatesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
