# Complete Enhanced Donation Screen

```kotlin
// File: app/src/main/java/com/example/zoroastervers/ui/donation/EnhancedDonationScreen.kt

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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.zoroastervers.ui.donation.components.*
import com.example.zoroastervers.ui.donation.sheets.PaymentMethodBottomSheet
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedDonationScreen(
    navController: NavController,
    viewModel: EnhancedDonationViewModel = viewModel()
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
                                enter = fadeIn(delayMillis = 200) + slideInVertically(initialOffsetY = { -30 })
                            ) {
                                IntroSection()
                            }
                        }
                        
                        // Support Categories
                        item {
                            AnimatedVisibility(
                                visible = uiState.categories.isNotEmpty(),
                                enter = fadeIn(delayMillis = 400) + slideInVertically(initialOffsetY = { -30 })
                            ) {
                                SupportCategoriesSection(
                                    categories = uiState.categories,
                                    onQuickDonate = viewModel::quickDonate,
                                    onCustomDonate = viewModel::startCustomDonation
                                )
                            }
                        }
                        
                        // Overall Progress
                        if (uiState.categories.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(delayMillis = 600)
                                ) {
                                    OverallProgressSection(
                                        totalRaised = uiState.totalRaised,
                                        totalGoal = uiState.totalGoal,
                                        progress = uiState.overallProgress,
                                        supporterCount = uiState.supporters.size
                                    )
                                }
                            }
                        }
                        
                        // Membership Tiers
                        if (uiState.membershipTiers.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(delayMillis = 800)
                                ) {
                                    MembershipSection(
                                        tiers = uiState.membershipTiers,
                                        onSubscribe = viewModel::subscribeTo
                                    )
                                }
                            }
                        }
                        
                        // Roadmap
                        if (uiState.roadmapMilestones.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(delayMillis = 1000)
                                ) {
                                    RoadmapSection(milestones = uiState.roadmapMilestones)
                                }
                            }
                        }
                        
                        // Supporters Wall
                        if (uiState.supporters.isNotEmpty()) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(delayMillis = 1200)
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
                                    enter = fadeIn(delayMillis = 1400)
                                ) {
                                    PaymentOptionsSection(
                                        paymentInstructions = uiState.paymentInstructions
                                    )
                                }
                            }
                        }
                        
                        // Closing Message
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(delayMillis = 1600)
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

@Composable
private fun IntroSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = "Building the Zoroastervers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "20-volume epic saga",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "I'm creating a comprehensive universe with ebooks, podcasts, and audiobooks. This app is the heart of that journey, and your support makes each chapter possible.",
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2
            )
        }
    }
}

@Composable
private fun SupportCategoriesSection(
    categories: List<com.example.zoroastervers.data.models.SupportCategory>,
    onQuickDonate: (com.example.zoroastervers.data.models.SupportCategory, Float) -> Unit,
    onCustomDonate: (com.example.zoroastervers.data.models.SupportCategory) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Choose Your Impact",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        Text(
            text = "Every contribution goes directly toward creating the Zoroastervers",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        
        categories.forEach { category ->
            EnhancedSupportCategoryCard(
                category = category,
                onQuickDonate = { amount -> onQuickDonate(category, amount) },
                onCustomDonate = { onCustomDonate(category) }
            )
        }
    }
}

@Composable
private fun OverallProgressSection(
    totalRaised: Float,
    totalGoal: Float,
    progress: Float,
    supporterCount: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Overall Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$${totalRaised.toInt()}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Raised", style = MaterialTheme.typography.bodySmall)
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("of $${totalGoal.toInt()}", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            AnimatedProgressBar(
                progress = progress,
                modifier = Modifier.height(12.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "$supporterCount supporters helping build the Zoroastervers",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun MembershipSection(
    tiers: List<com.example.zoroastervers.data.models.MembershipTier>,
    onSubscribe: (com.example.zoroastervers.data.models.MembershipTier) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.CardMembership,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Recurring Support",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        Text(
            text = "Join the journey with ongoing support and exclusive perks",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        
        tiers.forEach { tier ->
            MembershipTierCard(
                tier = tier,
                onSubscribe = { onSubscribe(tier) },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun RoadmapSection(
    milestones: List<com.example.zoroastervers.data.models.RoadmapMilestone>
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.Timeline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Project Roadmap",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        Text(
            text = "Track progress on major milestones and upcoming features",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        
        milestones.forEach { milestone ->
            RoadmapMilestone(
                milestone = milestone,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun PaymentOptionsSection(
    paymentInstructions: List<com.example.zoroastervers.data.models.PaymentInstruction>
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.Payment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Alternative Payment Methods",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        Text(
            text = "Multiple ways to support, accommodating different regions and preferences",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        
        paymentInstructions.filter { it.is_active }.forEach { instruction ->
            PaymentInstructionCard(
                instruction = instruction,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun ClosingSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("✨", fontSize = 32.sp)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Every supporter is part of this story",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Together, we'll bring the Zoroastervers to life and create something truly magical.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Loading support options...")
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onDismiss) {
                    Text("Dismiss")
                }
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🚧",
            fontSize = 64.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Support options coming soon",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "We're setting up the donation system",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}
```