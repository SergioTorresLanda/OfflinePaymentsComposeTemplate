package com.apkings.hamsa.presentation.payment

// A single source of truth for what the UI should display right now
data class PaymentUiState(
    val amountInput: String = "",
    val isProcessing: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    // Helper to disable the button if input is empty or currently processing
    val isPayButtonEnabled: Boolean
        get() = amountInput.isNotBlank() && !isProcessing
}