# Enhanced Donation ViewModel

```kotlin
// File: app/src/main/java/com/example/zoroastervers/ui/donation/EnhancedDonationViewModel.kt

package com.example.zoroastervers.ui.donation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.models.*
import com.example.zoroastervers.data.repository.EnhancedDonationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class EnhancedDonationViewModel(
    application: Application,
    private val repository: EnhancedDonationRepository = EnhancedDonationRepository()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(DonationUiState())
    val uiState: StateFlow<DonationUiState> = _uiState.asStateFlow()

    private val _selectedCategory = MutableStateFlow<SupportCategory?>(null)
    val selectedCategory: StateFlow<SupportCategory?> = _selectedCategory.asStateFlow()

    private val _customDonationAmount = MutableStateFlow("")
    val customDonationAmount: StateFlow<String> = _customDonationAmount.asStateFlow()

    private val _showPaymentMethodSheet = MutableStateFlow(false)
    val showPaymentMethodSheet: StateFlow<Boolean> = _showPaymentMethodSheet.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow<PaymentMethod?>(null)
    val selectedPaymentMethod: StateFlow<PaymentMethod?> = _selectedPaymentMethod.asStateFlow()

    init {
        loadInitialData()
        observeRepositoryChanges()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Initial load is handled by repository flows
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load data: ${e.message}"
                )
            }
        }
    }

    private fun observeRepositoryChanges() {
        viewModelScope.launch {
            combine(
                repository.categories,
                repository.supporters, 
                repository.membershipTiers,
                repository.roadmapMilestones,
                repository.paymentInstructions
            ) { categories, supporters, tiers, milestones, payments ->
                DonationUiState(
                    categories = categories,
                    supporters = supporters,
                    membershipTiers = tiers,
                    roadmapMilestones = milestones,
                    paymentInstructions = payments,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState.copy(
                    showThankYouDialog = _uiState.value.showThankYouDialog,
                    lastDonationAmount = _uiState.value.lastDonationAmount,
                    error = _uiState.value.error
                )
            }
        }
    }

    fun quickDonate(category: SupportCategory, amount: Float) {
        viewModelScope.launch {
            try {
                val donation = Donation(
                    supporter_id = getCurrentUserId(),
                    category_id = category.id,
                    amount = amount,
                    method = PaymentMethod.GOOGLE_PLAY, // Default for quick donations
                    recurring = false
                )
                
                repository.addDonation(donation)
                
                // Show success state
                _uiState.value = _uiState.value.copy(
                    showThankYouDialog = true,
                    lastDonationAmount = amount
                )
                
                // Auto-dismiss thank you dialog after 3 seconds
                kotlinx.coroutines.delay(3000)
                dismissThankYouDialog()
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Donation failed: ${e.message}"
                )
            }
        }
    }

    fun startCustomDonation(category: SupportCategory) {
        _selectedCategory.value = category
        _showPaymentMethodSheet.value = true
    }

    fun setCustomDonationAmount(amount: String) {
        _customDonationAmount.value = amount
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    fun processCustomDonation() {
        viewModelScope.launch {
            val category = _selectedCategory.value ?: return@launch
            val amountText = _customDonationAmount.value
            val paymentMethod = _selectedPaymentMethod.value ?: return@launch
            
            try {
                val amount = amountText.toFloatOrNull()
                if (amount == null || amount <= 0) {
                    _uiState.value = _uiState.value.copy(error = "Please enter a valid amount")
                    return@launch
                }
                
                val donation = Donation(
                    supporter_id = getCurrentUserId(),
                    category_id = category.id,
                    amount = amount,
                    method = paymentMethod,
                    recurring = false
                )
                
                repository.addDonation(donation)
                
                // Reset form and show success
                resetDonationForm()
                _uiState.value = _uiState.value.copy(
                    showThankYouDialog = true,
                    lastDonationAmount = amount
                )
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Donation failed: ${e.message}"
                )
            }
        }
    }

    fun subscribeTo(membershipTier: MembershipTier) {
        viewModelScope.launch {
            try {
                // In a real app, this would integrate with billing system
                val donation = Donation(
                    supporter_id = getCurrentUserId(),
                    category_id = "membership", // Special category for memberships
                    amount = membershipTier.price,
                    method = PaymentMethod.GOOGLE_PLAY,
                    recurring = true
                )
                
                repository.addDonation(donation)
                
                _uiState.value = _uiState.value.copy(
                    showThankYouDialog = true,
                    lastDonationAmount = membershipTier.price
                )
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Subscription failed: ${e.message}"
                )
            }
        }
    }

    fun dismissThankYouDialog() {
        _uiState.value = _uiState.value.copy(
            showThankYouDialog = false,
            lastDonationAmount = null
        )
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun hidePaymentMethodSheet() {
        _showPaymentMethodSheet.value = false
        resetDonationForm()
    }

    private fun resetDonationForm() {
        _selectedCategory.value = null
        _customDonationAmount.value = ""
        _selectedPaymentMethod.value = null
        _showPaymentMethodSheet.value = false
    }

    private fun getCurrentUserId(): String {
        // In a real app, get from auth system
        return "user_${UUID.randomUUID().toString().take(8)}"
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Repository handles real-time updates via flows
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to refresh: ${e.message}"
                )
            }
        }
    }

    // Analytics and tracking functions
    fun trackDonationStart(category: SupportCategory) {
        // Track analytics event
        viewModelScope.launch {
            // Analytics implementation
        }
    }

    fun trackPaymentMethodSelected(method: PaymentMethod) {
        // Track payment method selection
        viewModelScope.launch {
            // Analytics implementation  
        }
    }

    fun trackDonationCompleted(amount: Float, category: String, method: PaymentMethod) {
        // Track successful donation
        viewModelScope.launch {
            // Analytics implementation
        }
    }

    // Utility functions for UI state
    fun getCategoryProgress(categoryId: String): Float {
        return _uiState.value.categories.find { it.id == categoryId }?.progress ?: 0f
    }

    fun getTotalProgress(): Float {
        return _uiState.value.overallProgress
    }

    fun getTopSupporters(limit: Int = 10): List<Supporter> {
        return _uiState.value.supporters
            .sortedByDescending { it.total_contributed }
            .take(limit)
    }

    fun getActiveMilestones(): List<RoadmapMilestone> {
        return _uiState.value.roadmapMilestones.filter { 
            it.status == MilestoneStatus.IN_PROGRESS || it.status == MilestoneStatus.PLANNED 
        }
    }

    fun getPaymentInstructionsFor(method: PaymentMethod): PaymentInstruction? {
        return _uiState.value.paymentInstructions.find { it.method == method }
    }

    override fun onCleared() {
        super.onCleared()
        // Cleanup any resources
    }
}

// Extension functions for better UX
fun DonationUiState.hasError(): Boolean = error != null
fun DonationUiState.hasData(): Boolean = categories.isNotEmpty()
fun DonationUiState.isEmpty(): Boolean = !isLoading && categories.isEmpty()
```