package com.example.zoroastervers.ui.donation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.zoroastervers.ui.donation.components.*
import com.example.zoroastervers.ui.donation.sheets.PaymentMethodBottomSheet
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedDonationScreen(
    navController: NavController,
    viewModel: EnhancedDonationViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val showPaymentSheet by viewModel.showPaymentMethodSheet.collectAsState()
    
    // Handle payment method bottom sheet
    if (showPaymentSheet) {
        PaymentMethodBottomSheet(
            paymentInstructions = uiState.paymentInstructions,
            selectedCategory = viewModel.selectedCategory.collectAsState().value,
            customAmount = viewModel.customDonationAmount.collectAsState().value,
            onAmountChange = viewModel::setCustomDonationAmount,
            onPaymentMethodSelected = viewModel::selectPaymentMethod,
            onConfirm = viewModel::processCustomDonation,
            onDismiss = viewModel::hidePaymentMethodSheet
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Support the Journey",
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !uiState.isLoading && uiState.hasData(),
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(stiffness = Spring.StiffnessHigh)
                )
            ) {
                ExtendedFloatingActionButton(
                    onClick = { 
                        // Open general support dialog or scroll to top
                        viewModel.startCustomDonation(uiState.categories.firstOrNull() ?: return@ExtendedFloatingActionButton)
                    },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    text = { Text("Support Now ✨") },
                    containerColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    LoadingContent(modifier = Modifier.align(Alignment.Center))
                }
                
                uiState.hasError() -> {
                    ErrorContent(
                        error = uiState.error!!,
                        onRetry = { viewModel.refreshData() },
                        onDismiss = { viewModel.dismissError() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                uiState.isEmpty() -> {
                    EmptyContent(modifier = Modifier.align(Alignment.Center))
                }
                
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hero Section
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { -50 })
                            ) {
                                EnhancedHeroSection()
                            }
                        }
                        
                        // Intro Section
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { -30 })
                            ) {
                                IntroSection()
                            }
                        }
                        
                        // Support Categories
                        item {
                            AnimatedVisibility(
                                visible = uiState.categories.isNotEmpty(),
                                enter = fadeIn() + slideInVertically(initialOffsetY = { -30 })
                            ) {
                                SupportCategoriesSection(
                                    vm = viewModel,
                                    onSupport = { categoryId, amount ->
                                        uiState.categories.find { it.id == categoryId }?.let { category ->
                                            viewModel.quickDonate(category, amount)
                                        }
                                    }
                                )
                            }
                        }
                        
                        // Overall Progress
                        if (uiState.categories.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn()
                                ) {
                                    CircularOverallProgress(
                                        progress = uiState.overallProgress,
                                        totalRaised = uiState.totalRaised,
                                        goal = uiState.totalGoal
                                    )
                                }
                            }
                        }
                        
                        // Membership Tiers
                        if (uiState.membershipTiers.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn()
                                ) {
                                    MembershipSection(
                                        vm = viewModel
                                    )
                                }
                            }
                        }
                        
                        // Roadmap
                        if (uiState.roadmapMilestones.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn()
                                ) {
                                    EnhancedRoadmapSection(
                                        milestones = uiState.roadmapMilestones
                                    )
                                }
                            }
                        }
                        
                        // Supporters Wall
                        if (uiState.supporters.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn()
                                ) {
                                    SupportersWall(
                                        supporters = uiState.supporters,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                        
                        // Payment Options
                        if (uiState.paymentInstructions.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn()
                                ) {
                                    EnhancedPaymentOptionsSection(
                                        instructions = uiState.paymentInstructions
                                    )
                                }
                            }
                        }
                        
                        // Closing Message
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn()
                            ) {
                                ClosingSection()
                            }
                        }
                        
                        // Bottom padding for FAB
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
            
            // Thank You Dialog
            ThankYouDialog(
                isVisible = uiState.showThankYouDialog,
                donationAmount = uiState.lastDonationAmount,
                onDismiss = viewModel::dismissThankYouDialog
            )
            
            // Snackbar for errors (alternative to error overlay)
            uiState.error?.let { error ->
                LaunchedEffect(error) {
                    delay(5000) // Auto dismiss after 5 seconds
                    viewModel.dismissError()
                }
            }
        }
    }
}