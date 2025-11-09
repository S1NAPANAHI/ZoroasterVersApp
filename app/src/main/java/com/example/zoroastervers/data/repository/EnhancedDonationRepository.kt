
package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.models.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class EnhancedDonationRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) {

    fun getCategories(): Flow<List<SupportCategory>> = flow {
        val result = supabaseClient.from("support_categories").select().decodeList<SupportCategory>()
        emit(result)
    }

    fun getSupporters(): Flow<List<Supporter>> = flow {
        val result = supabaseClient.from("supporters").select().decodeList<Supporter>()
        emit(result)
    }

    fun getMembershipTiers(): Flow<List<MembershipTier>> = flow {
        val result = supabaseClient.from("membership_tiers").select().decodeList<MembershipTier>()
        emit(result)
    }

    fun getRoadmapMilestones(): Flow<List<RoadmapMilestone>> = flow {
        val result = supabaseClient.from("roadmap_milestones").select().decodeList<RoadmapMilestone>()
        emit(result)
    }

    suspend fun addDonation(donation: Donation) {
        supabaseClient.from("donations").insert(donation)
    }

    fun getPaymentInstructions(): Flow<List<PaymentInstruction>> = flow {
        val result = supabaseClient.from("payment_instructions").select().decodeList<PaymentInstruction>()
        emit(result)
    }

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
