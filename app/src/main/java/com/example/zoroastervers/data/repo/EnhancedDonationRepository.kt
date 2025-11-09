package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.models.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class EnhancedDonationRepository {
    
    // In-memory storage (replace with Supabase later)
    private val _categories = MutableStateFlow(generateSampleCategories())
    private val _supporters = MutableStateFlow(generateSampleSupporters())
    private val _membershipTiers = MutableStateFlow(generateSampleMembershipTiers())
    private val _roadmapMilestones = MutableStateFlow(generateSampleRoadmapMilestones())
    private val _donations = MutableStateFlow<List<Donation>>(emptyList())
    private val _paymentInstructions = MutableStateFlow(generatePaymentInstructions())

    val categories: StateFlow<List<SupportCategory>> = _categories.asStateFlow()
    val supporters: StateFlow<List<Supporter>> = _supporters.asStateFlow()
    val membershipTiers: StateFlow<List<MembershipTier>> = _membershipTiers.asStateFlow()
    val roadmapMilestones: StateFlow<List<RoadmapMilestone>> = _roadmapMilestones.asStateFlow()
    val donations: StateFlow<List<Donation>> = _donations.asStateFlow()
    val paymentInstructions: StateFlow<List<PaymentInstruction>> = _paymentInstructions.asStateFlow()

    suspend fun addDonation(donation: Donation) {
        delay(500) // Simulate network delay
        
        // Add donation to list
        _donations.value = _donations.value + donation.copy(
            status = DonationStatus.COMPLETED,
            processed_at = Date()
        )
        
        // Update category raised amount
        val updatedCategories = _categories.value.map { category ->
            if (category.id == donation.category_id) {
                category.copy(raised = category.raised + donation.amount)
            } else category
        }
        _categories.value = updatedCategories
        
        // Update or add supporter
        updateSupporter(donation)
        
        // Update roadmap milestones
        updateRoadmapProgress(donation.category_id, donation.amount)
    }

    private fun updateSupporter(donation: Donation) {
        val supporterId = donation.supporter_id ?: return
        val currentSupporters = _supporters.value.toMutableList()
        
        val existingSupporterIndex = currentSupporters.indexOfFirst { it.id == supporterId }
        
        if (existingSupporterIndex >= 0) {
            // Update existing supporter
            val existingSupporter = currentSupporters[existingSupporterIndex]
            val updatedSupporter = existingSupporter.copy(
                total_contributed = existingSupporter.total_contributed + donation.amount,
                contribution_count = existingSupporter.contribution_count + 1,
                last_contribution = Date(),
                tier = determineSupporterTier(existingSupporter.total_contributed + donation.amount),
                is_recurring_supporter = donation.recurring
            )
            currentSupporters[existingSupporterIndex] = updatedSupporter
        } else {
            // Add new supporter
            val newSupporter = Supporter(
                id = supporterId,
                name = "Supporter ${currentSupporters.size + 1}",
                email = "supporter${currentSupporters.size + 1}@example.com",
                initials = "S${currentSupporters.size + 1}",
                total_contributed = donation.amount,
                contribution_count = 1,
                tier = determineSupporterTier(donation.amount),
                last_contribution = Date(),
                is_recurring_supporter = donation.recurring
            )
            currentSupporters.add(newSupporter)
        }
        
        _supporters.value = currentSupporters.sortedByDescending { it.total_contributed }
    }

    private fun determineSupporterTier(totalAmount: Float): SupporterTier {
        return when {
            totalAmount >= SupporterTier.LEGEND.minAmount -> SupporterTier.LEGEND
            totalAmount >= SupporterTier.CHAMPION.minAmount -> SupporterTier.CHAMPION
            totalAmount >= SupporterTier.PATRON.minAmount -> SupporterTier.PATRON
            else -> SupporterTier.SUPPORTER
        }
    }

    private fun updateRoadmapProgress(categoryId: String, amount: Float) {
        val updatedMilestones = _roadmapMilestones.value.map { milestone ->
            if (milestone.category_id == categoryId) {
                val newAmount = milestone.current_amount + amount
                val newStatus = if (milestone.target_amount?.let { newAmount >= it } == true) {
                    MilestoneStatus.COMPLETED
                } else if (newAmount > 0) {
                    MilestoneStatus.IN_PROGRESS
                } else {
                    milestone.status
                }
                milestone.copy(
                    current_amount = newAmount,
                    status = newStatus,
                    completed_at = if (newStatus == MilestoneStatus.COMPLETED) Date() else milestone.completed_at
                )
            } else milestone
        }
        _roadmapMilestones.value = updatedMilestones
    }

    fun getTotalStats(): DonationStats {
        val categories = _categories.value
        val donations = _donations.value
        
        return DonationStats(
            totalGoal = categories.sumOf { it.goal_amount.toDouble() }.toFloat(),
            totalRaised = categories.sumOf { it.raised.toDouble() }.toFloat(),
            supporterCount = _supporters.value.size,
            donationCount = donations.size,
            averageDonation = if (donations.isNotEmpty()) donations.map { it.amount }.average().toFloat() else 0f
        )
    }

    // Sample data generators
    private fun generateSampleCategories(): List<SupportCategory> = listOf(
        SupportCategory(
            id = "art_fund",
            title = "Art & Illustration Fund",
            description = "Commission cover art, character designs, and world illustrations",
            emoji = "🎨",
            goal_amount = 2000f,
            raised = 650f,
            priority = 1
        ),
        SupportCategory(
            id = "audio_fund", 
            title = "Audio & Voice Fund",
            description = "Support audiobook production, soundscapes, and voice talent",
            emoji = "🎧",
            goal_amount = 3500f,
            raised = 1200f,
            priority = 2
        ),
        SupportCategory(
            id = "marketing_fund",
            title = "Marketing & Outreach Fund", 
            description = "Fuel social media campaigns, advertising, and community building",
            emoji = "📢",
            goal_amount = 1500f,
            raised = 320f,
            priority = 3
        ),
        SupportCategory(
            id = "merch_fund",
            title = "Merch & Printing Fund",
            description = "Enable physical books, posters, merchandise, and print-on-demand",
            emoji = "🛍️",
            goal_amount = 2500f,
            raised = 180f,
            priority = 4
        )
    )

    private fun generateSampleSupporters(): List<Supporter> = listOf(
        Supporter(
            id = "supporter_1",
            name = "Alex Chen",
            email = "alex.chen@example.com",
            initials = "AC",
            total_contributed = 125f,
            contribution_count = 3,
            tier = SupporterTier.PATRON,
            badges = listOf("Early Supporter", "Art Patron")
        ),
        Supporter(
            id = "supporter_2", 
            name = "Maria Garcia",
            email = "maria.garcia@example.com",
            initials = "MG",
            total_contributed = 75f,
            contribution_count = 2,
            tier = SupporterTier.PATRON,
            badges = listOf("Audio Champion")
        ),
        Supporter(
            id = "supporter_3",
            name = null,
            email = "anonymous@example.com",
            initials = "AN",
            total_contributed = 50f,
            contribution_count = 1,
            tier = SupporterTier.SUPPORTER,
            is_anonymous = true
        )
    )

    private fun generateSampleMembershipTiers(): List<MembershipTier> = listOf(
        MembershipTier(
            id = "explorer",
            title = "Explorer",
            description = "Join the journey with early access and updates",
            price = 3f,
            benefits = listOf(
                "Early access to new chapters",
                "Monthly behind-the-scenes updates",
                "Supporter badge in app",
                "Access to community Discord"
            ),
            badge_emoji = "🌱",
            priority = 1
        ),
        MembershipTier(
            id = "world_builder",
            title = "World Builder", 
            description = "Help shape the Zoroastervers with exclusive perks",
            price = 10f,
            benefits = listOf(
                "All Explorer benefits",
                "Vote on story decisions",
                "Exclusive artwork previews",
                "Monthly video calls with author",
                "Name in credits"
            ),
            badge_emoji = "🌟",
            priority = 2,
            is_popular = true
        ),
        MembershipTier(
            id = "legendary_patron",
            title = "Legendary Patron",
            description = "Maximum impact supporter with ultimate access",
            price = 25f,
            benefits = listOf(
                "All World Builder benefits",
                "Character naming rights",
                "Signed physical copies",
                "One-on-one story consultations",
                "Custom audiobook messages",
                "Lifetime access guarantee"
            ),
            badge_emoji = "👑",
            priority = 3
        )
    )

    private fun generateSampleRoadmapMilestones(): List<RoadmapMilestone> = listOf(
        RoadmapMilestone(
            id = "volume_1_cover",
            title = "Volume 1 Cover Art",
            description = "Commission professional cover art for the first volume",
            target_amount = 800f,
            current_amount = 650f,
            status = MilestoneStatus.IN_PROGRESS,
            category_id = "art_fund",
            priority = 1,
            estimated_completion = Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000) // 30 days from now
        ),
        RoadmapMilestone(
            id = "audio_equipment",
            title = "Professional Audio Setup",
            description = "Acquire professional microphone and audio editing software",
            target_amount = 1200f,
            current_amount = 0f,
            status = MilestoneStatus.PLANNED,
            category_id = "audio_fund",
            priority = 2,
            estimated_completion = Date(System.currentTimeMillis() + 60L * 24 * 60 * 60 * 1000) // 60 days from now
        ),
        RoadmapMilestone(
            id = "website_launch",
            title = "Official Website Launch",
            description = "Launch zoroastervers.com with full content library",
            target_amount = 500f,
            current_amount = 320f,
            status = MilestoneStatus.IN_PROGRESS,
            category_id = "marketing_fund",
            priority = 3,
            estimated_completion = Date(System.currentTimeMillis() + 45L * 24 * 60 * 60 * 1000) // 45 days from now
        )
    )

    private fun generatePaymentInstructions(): List<PaymentInstruction> = listOf(
        PaymentInstruction(
            method = PaymentMethod.CRYPTO_BTC,
            title = "Bitcoin (BTC) Donations",
            description = "Send Bitcoin to support the Zoroastervers directly",
            address = "bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh",
            instructions = listOf(
                "Send BTC to the address above",
                "Email screenshot to support@zoroastervers.com",
                "Include your preferred name for credits (optional)",
                "You'll receive confirmation within 24 hours"
            )
        ),
        PaymentInstruction(
            method = PaymentMethod.CRYPTO_ETH,
            title = "Ethereum (ETH) Donations",
            description = "Send Ethereum to support creative development", 
            address = "0x742d35cc6ba4f48f2b4a9c5e5f5c9b3b8d2e1f9a",
            instructions = listOf(
                "Send ETH to the address above",
                "Email transaction hash to support@zoroastervers.com", 
                "Include your preferred display name",
                "Confirmation usually takes 1-6 hours"
            )
        ),
        PaymentInstruction(
            method = PaymentMethod.GIFT_CARD_GOOGLE,
            title = "Google Play Gift Cards",
            description = "Easy way to support using gift cards",
            instructions = listOf(
                "Purchase Google Play Gift Card of any amount",
                "Email the gift card code to support@zoroastervers.com",
                "Include which category you'd like to support",
                "Perfect for regions with banking restrictions"
            )
        ),
        PaymentInstruction(
            method = PaymentMethod.GIFT_CARD_AMAZON, 
            title = "Amazon Gift Cards",
            description = "Support through Amazon gift cards",
            instructions = listOf(
                "Buy Amazon Gift Card (digital or physical)",
                "Send code to support@zoroastervers.com",
                "Mention your preferred supporter name",
                "Great alternative payment method"
            )
        )
    )
}

data class DonationStats(
    val totalGoal: Float,
    val totalRaised: Float, 
    val supporterCount: Int,
    val donationCount: Int,
    val averageDonation: Float
) {
    val overallProgress: Float get() = if (totalGoal > 0) (totalRaised / totalGoal).coerceIn(0f, 1f) else 0f
    val progressPercentage: Int get() = (overallProgress * 100).toInt()
}
