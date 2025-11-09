package com.example.zoroastervers.ui.donation

import android.app.Activity
import android.app.Application
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import com.android.billingclient.api.ProductDetails
import com.example.zoroastervers.R
import com.example.zoroastervers.data.models.*
import com.example.zoroastervers.billing.BillingClientWrapper
import com.example.zoroastervers.data.repository.FakeSupportersRepository
import com.example.zoroastervers.data.repository.SupportersRepository
import com.example.zoroastervers.ui.theme.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationScreen(
    navController: NavController,
    vm: DonationViewModel = hiltViewModel()
) {
    var showConfetti by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Support the Author") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showConfetti = true }, // global support action
                text = { Text("Support the Journey ✨") },
                icon = {}
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
            ) {
                // 1. Hero Section
                HeroSection()

                // 2. Intro Copy
                IntroSection()

                // 3. Support Categories
                SupportCategoriesSection(vm = vm, onSupport = { category, amount ->
                    vm.donate(category, amount)
                    showConfetti = true
                })

                // 4. Membership / Recurring Support
                MembershipSection(vm = vm)

                // 5. Roadmap & Transparency
                RoadmapSection(vm = vm)

                // 6. Community & Recognition
                CommunitySection(vm = vm)

                // 7. Payment Options
                PaymentOptionsSection()

                // 8. Closing Note
                ClosingNoteSection()
            }

            // Confetti overlay
            if (showConfetti) {
                ConfettiAnimation(onFinished = { showConfetti = false })
            }
        }
    }
}

@Composable
fun HeroSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(Color(0xFF1E3C72)) // placeholder gradient
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Join Me in Building the Zoroastervers",
                style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
            )
            Text(
                "Your support fuels stories, art, and audio.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
            )
        }
    }
}

@Composable
fun IntroSection() {
    Column(Modifier.padding(16.dp)) {
        Text(
            "I’m creating a 20-volume saga with ebooks, podcasts, and audiobooks. This app is the heart of that journey, and you’re invited to walk it with me.",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCategoriesSection(vm: DonationViewModel, onSupport: (SupportCategory, Float) -> Unit) {
    val categories by vm.categories.collectAsState()

    Column(Modifier.padding(16.dp)) {
        Text("Choose Your Impact", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        categories.forEach { category ->
            Card(
                onClick = { onSupport(category, 5f) }, // Make the card clickable for donation
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("${category.emoji} ${category.title}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Goal: ${category.goal_amount.toInt()} — Raised: ${category.raised.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    AnimatedProgressBar(progress = (category.raised / category.goal_amount).coerceIn(0f, 1f))
                }
            }
        }
    }
}


@Composable
fun AnimatedProgressBar(progress: Float) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
        label = "Animated Progress"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
        trackColor = Color(0xFFE6E6EF),
        color = Color(0xFFFFA726)
    )
}

@Composable
fun MembershipSection(vm: DonationViewModel) {
    val membershipTiers by vm.membershipTiers.collectAsState()

    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Membership / Recurring Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (membershipTiers.isEmpty()) {
            Text("No membership tiers available yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            membershipTiers.forEach { tier ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${tier.title} – $${tier.price}/month", fontWeight = FontWeight.Bold)
                        tier.benefits.forEach { perk ->
                            Text("• $perk", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { /* TODO: Handle subscription for tier.id */ }) {
                            Text("Subscribe")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoadmapSection(vm: DonationViewModel) {
    val roadmapMilestones by vm.roadmapMilestones.collectAsState()

    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Roadmap", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        if (roadmapMilestones.isEmpty()) {
            Text("No roadmap milestones defined yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            roadmapMilestones.forEach { milestone ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val icon = when (milestone.status) {
                        MilestoneStatus.COMPLETED -> "✅"
                        MilestoneStatus.IN_PROGRESS -> "🔄"
                        MilestoneStatus.PLANNED -> "⏳"
                        MilestoneStatus.ON_HOLD -> "⏸️"
                        MilestoneStatus.CANCELLED -> "❌"
                    }
                    Text(icon, modifier = Modifier.padding(end = 8.dp))
                    Column {
                        Text(milestone.title, fontWeight = FontWeight.Medium)
                        milestone.description?.let { desc ->
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunitySection(vm: DonationViewModel) {
    val supporters by vm.supporters.collectAsState()

    Column(Modifier.padding(16.dp)) {
        Text("Supporters’ Wall", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(supporters.size) { i ->
                val supporter = supporters[i]
                SupporterAvatar(supporter.initials ?: "??", supporter.tier.emoji)
            }
        }
    }
}

@Composable
fun SupporterAvatar(initials: String, badge: String? = null) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFF1E3C72)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
        badge?.let {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 4.dp) // Adjust offset for better positioning
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFC107)),
                contentAlignment = Alignment.Center
            ) {
                Text("★", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun PaymentOptionsSection() {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Alternative Payment Options", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        ExpandablePaymentOption(title = "Crypto Donations (BTC, ETH, USDT)") {
            val clipboardManager = LocalClipboardManager.current
            val cryptoAddress = "bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh" // Placeholder BTC address

            Column {
                Text("You can support the Zoroastervers directly using cryptocurrency. Please send your donation to the address below:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cryptoAddress, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(cryptoAddress))
                            // TODO: Show a toast message "Copied to clipboard!"
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy address")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Please send a screenshot of your transaction to [your_email@example.com] so we can confirm your donation and add you to the Supporters' Wall!", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(12.dp))

        ExpandablePaymentOption(title = "Gift Card Donations (Google Play, Amazon)") {
            Column {
                Text("You can also support by sending digital gift cards. This is a great option if traditional banking is difficult.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("1. Purchase a gift card from your preferred retailer (e.g., Google Play, Amazon).")
                Spacer(Modifier.height(4.dp))
                Text("2. Send the gift card code to [your_email@example.com].")
                Spacer(Modifier.height(8.dp))
                Text("We'll confirm receipt and add you to the Supporters' Wall!", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ClosingNoteSection() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Your contribution, big or small, makes this universe possible.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Thank you for being a part of the journey.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ExpandablePaymentOption(
    title: String,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(
                onClick = { expanded = !expanded },
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Icon(
                imageVector = if (expanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }

        if (expanded) {
            Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                content()
            }
        }
    }
}

@Composable
fun ConfettiAnimation(onFinished: () -> Unit) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.confetti))
    val progress by animateLottieCompositionAsState(composition)

    if (progress < 1.0f) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        onFinished()
    }
}
