// File: app/src/main/java/com/example/zoroastervers/data/models/SupportModels.kt

package com.example.zoroastervers.data.models

import kotlinx.serialization.Serializable
import java.util.Date
import java.util.UUID

@Serializable
data class SupportCategory(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val emoji: String,
    val goal_amount: Float,
    val raised: Float = 0f,
    val priority: Int = 0,
    val is_active: Boolean = true,
    @Serializable(with = DateSerializer::class)
    val created_at: Date = Date(),
    @Serializable(with = DateSerializer::class)
    val updated_at: Date = Date()
) {
    val progress: Float get() = (raised / goal_amount).coerceIn(0f, 1f)
    val progressPercentage: Int get() = (progress * 100).toInt()
    val remainingAmount: Float get() = (goal_amount - raised).coerceAtLeast(0f)
    val isComplete: Boolean get() = raised >= goal_amount
}

@Serializable
data class MembershipTier(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val price: Float,
    val currency: String = "USD",
    val billing_cycle: String = "monthly", // monthly, yearly
    val benefits: List<String>,
    val badge_emoji: String,
    val priority: Int = 0,
    val is_popular: Boolean = false,
    val is_active: Boolean = true,
    val subscriber_count: Int = 0,
    @Serializable(with = DateSerializer::class)
    val created_at: Date = Date()
) {
    val formattedPrice: String get() = "$${"%.2f".format(price)}/$billing_cycle"
    val popularBadge: String? get() = if (is_popular) "🌟 Most Popular" else null
}

@Serializable
data class RoadmapMilestone(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String?,
    val target_amount: Float?,
    val current_amount: Float = 0f,
    val status: MilestoneStatus = MilestoneStatus.PLANNED,
    val category_id: String?, // Link to support category
    val priority: Int = 0,
    @Serializable(with = DateSerializer::class)
    val estimated_completion: Date?,
    @Serializable(with = DateSerializer::class)
    val created_at: Date = Date(),
    @Serializable(with = DateSerializer::class)
    val completed_at: Date? = null
) {
    val progress: Float get() = target_amount?.let { (current_amount / it).coerceIn(0f, 1f) } ?: 0f
    val isComplete: Boolean get() = status == MilestoneStatus.COMPLETED
}

@Serializable
enum class MilestoneStatus(val displayName: String, val emoji: String) {
    PLANNED("Planned", "⏳"),
    IN_PROGRESS("In Progress", "🔄"),
    COMPLETED("Completed", "✅"),
    ON_HOLD("On Hold", "⏸️"),
    CANCELLED("Cancelled", "❌")
}

@Serializable
data class Supporter(
    val id: String = UUID.randomUUID().toString(),
    val name: String?,
    val initials: String?,
    val email: String?,
    val avatar_url: String? = null,
    val total_contributed: Float = 0f,
    val contribution_count: Int = 0,
    val tier: SupporterTier = SupporterTier.SUPPORTER,
    val badges: List<String> = emptyList(),
    val is_anonymous: Boolean = false,
    @Serializable(with = DateSerializer::class)
    val joined_at: Date = Date(),
    @Serializable(with = DateSerializer::class)
    val last_contribution: Date? = null,
    val membership_tier_id: String? = null,
    val is_recurring_supporter: Boolean = false
) {
    val displayName: String get() = if (is_anonymous) "Anonymous" else (name ?: "Supporter")
    val displayInitials: String get() = initials ?: (name?.take(2)?.uppercase() ?: "??")
    val tierBadge: String get() = tier.emoji
}

@Serializable
enum class SupporterTier(val displayName: String, val emoji: String, val minAmount: Float) {
    SUPPORTER("Supporter", "🌱", 0f),
    PATRON("Patron", "🌟", 50f),
    CHAMPION("Champion", "🏆", 200f),
    LEGEND("Legend", "👑", 500f)
}

@Serializable
data class Donation(
    val id: String = UUID.randomUUID().toString(),
    val supporter_id: String?,
    val category_id: String,
    val amount: Float,
    val currency: String = "USD",
    val method: PaymentMethod,
    val recurring: Boolean = false,
    val transaction_id: String? = null,
    val status: DonationStatus = DonationStatus.PENDING,
    @Serializable(with = DateSerializer::class)
    val created_at: Date = Date(),
    @Serializable(with = DateSerializer::class)
    val processed_at: Date? = null,
    val notes: String? = null
)

@Serializable
enum class PaymentMethod(val displayName: String, val emoji: String) {
    GOOGLE_PLAY("Google Play", "🏪"),
    CRYPTO_BTC("Bitcoin", "₿"),
    CRYPTO_ETH("Ethereum", "Ξ"),
    CRYPTO_USDT("USDT", "₮"),
    GIFT_CARD_AMAZON("Amazon Gift Card", "📦"),
    GIFT_CARD_GOOGLE("Google Play Gift Card", "🎁"),
    PAYPAL("PayPal", "💳"),
    BANK_TRANSFER("Bank Transfer", "🏦"),
    EXTERNAL_LINK("External Link", "🔗"),
    OTHER("Other", "💰")
}

@Serializable
enum class DonationStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    REFUNDED
}

@Serializable
data class PaymentInstruction(
    val method: PaymentMethod,
    val title: String,
    val description: String,
    val address: String? = null,
    val instructions: List<String>,
    val is_active: Boolean = true,
    val url: String? = null
)

// UI State Models
@Serializable
data class DonationUiState(
    val categories: List<SupportCategory> = emptyList(),
    val supporters: List<Supporter> = emptyList(),
    val membershipTiers: List<MembershipTier> = emptyList(),
    val roadmapMilestones: List<RoadmapMilestone> = emptyList(),
    val paymentInstructions: List<PaymentInstruction> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showThankYouDialog: Boolean = false,
    val lastDonationAmount: Float? = null
) {
    val totalGoal: Float get() = categories.sumOf { it.goal_amount.toDouble() }.toFloat()
    val totalRaised: Float get() = categories.sumOf { it.raised.toDouble() }.toFloat()
    val overallProgress: Float get() = if (totalGoal > 0) (totalRaised / totalGoal).coerceIn(0f, 1f) else 0f
}
