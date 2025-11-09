package com.example.zoroastervers.ui.donation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.models.Donation
import com.example.zoroastervers.data.models.MembershipTier
import com.example.zoroastervers.data.models.RoadmapMilestone
import com.example.zoroastervers.data.models.SupportCategory
import com.example.zoroastervers.data.models.Supporter
import com.example.zoroastervers.data.repository.DonationRepository
import com.example.zoroastervers.data.models.PaymentMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DonationViewModel @Inject constructor(
    private val donationRepository: DonationRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<SupportCategory>>(emptyList())
    val categories: StateFlow<List<SupportCategory>> = _categories

    private val _supporters = MutableStateFlow<List<Supporter>>(emptyList())
    val supporters: StateFlow<List<Supporter>> = _supporters

    private val _membershipTiers = MutableStateFlow<List<MembershipTier>>(emptyList())
    val membershipTiers: StateFlow<List<MembershipTier>> = _membershipTiers

    private val _roadmapMilestones = MutableStateFlow<List<RoadmapMilestone>>(emptyList())
    val roadmapMilestones: StateFlow<List<RoadmapMilestone>> = _roadmapMilestones

    var goalTitle by mutableStateOf("Fund cover art for Volume 1")
        private set
    var goalProgress by mutableStateOf(0.0f) // Initial progress
        private set

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _categories.value = donationRepository.getSupportCategories()
            // For each category, calculate the current progress
            _categories.value = _categories.value.map { category ->
                val totalRaised = donationRepository.getTotalRaisedForCategory(category.id)
                category.copy(raised = totalRaised)
            }
            _supporters.value = donationRepository.getSupporters()
            _membershipTiers.value = donationRepository.getMembershipTiers()
            _roadmapMilestones.value = donationRepository.getRoadmapMilestones()
            // Update overall goal progress based on all categories (simplified for now)
            val totalGoal = _categories.value.sumOf { it.goal_amount.toDouble() }.toFloat()
            val totalRaised = _categories.value.sumOf { it.raised.toDouble() }.toFloat()
            goalProgress = if (totalGoal > 0) (totalRaised / totalGoal).coerceAtMost(1f) else 0f
        }
    }

    fun donate(category: SupportCategory, amount: Float) {
        viewModelScope.launch {
            val donation = Donation(
                supporter_id = null, // TODO: Link to actual user ID if authenticated
                category_id = category.id,
                amount = amount,
                currency = "USD", // TODO: Make dynamic based on payment method
                method = PaymentMethod.OTHER, // TODO: Make dynamic based on payment method
                recurring = false
            )
            donationRepository.addDonation(donation)
            refreshData() // Refresh data to update progress and supporters
        }
    }

    // TODO: Add functions for handling membership subscriptions, etc.
}
