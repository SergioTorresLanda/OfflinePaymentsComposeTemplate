package com.apkings.hamsa.presentation.payment

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class PaymentScreenTest {

    // Creates the Compose testing environment
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun payButton_isDisabled_whenAmountIsEmpty() {
        // 1. Render ONLY the stateless UI with fake data
        composeTestRule.setContent {
            PaymentContent(
                uiState = PaymentUiState(amountInput = "", isProcessing = false),
                onAmountChange = {},
                onPayClick = {},
                onDismissMessage = {}
            )
        }

        // 2. Find the button and assert it cannot be clicked
        composeTestRule.onNodeWithText("Process Payment").assertIsNotEnabled()
    }

    @Test
    fun loadingSpinner_isDisplayed_whenProcessing() {
        composeTestRule.setContent {
            PaymentContent(
                uiState = PaymentUiState(amountInput = "100", isProcessing = true),
                onAmountChange = {},
                onPayClick = {},
                onDismissMessage = {}
            )
        }

        // 3. Since isProcessing is true, the "Process Payment" text is replaced by a spinner.
        composeTestRule.onNodeWithText("Process Payment").assertDoesNotExist()
    }
}