package com.apkings.hamsa.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apkings.hamsa.domain.usecase.ProcessPaymentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val processPayment: ProcessPaymentUseCase
) : ViewModel() {

    // Internal mutable state
    private val _uiState = MutableStateFlow(PaymentUiState())
    // Public immutable state (the UI strictly observes this)
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    // EVENT: User typing in the text field
    fun updateAmount(newAmount: String) {
        // Simple validation: only allow numbers and one decimal point
        if (newAmount.isEmpty() || newAmount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.update { it.copy(amountInput = newAmount, errorMessage = null) }
        }
    }

    // EVENT: User clicked "Pay"
    fun submitPayment() {
        val currentAmountStr = _uiState.value.amountInput
        if (currentAmountStr.isBlank()) return

        _uiState.update { it.copy(isProcessing = true, errorMessage = null, successMessage = null) }

        // Launch a coroutine to handle the suspend function
        viewModelScope.launch {
            try {
                val amount = BigDecimal(currentAmountStr)

                // 🚀 Call the Domain Use Case (which triggers the Offline-First Repo)
                val result = processPayment(amount)

                result.fold(
                    onSuccess = { payment ->
                        _uiState.update {
                            it.copy(
                                isProcessing = false,
                                successMessage = "Payment of $currentAmountStr ${payment.currency} processed!",
                                amountInput = "" // Clear field on success
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isProcessing = false,
                                errorMessage = error.message ?: "An unknown error occurred"
                            )
                        }
                    }
                )
            } catch (e: NumberFormatException) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Invalid amount format") }
            }
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}