package com.apkings.hamsa.presentation.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// 1. STATEFUL Wrapper: Connects to the ViewModel
@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel // Injected automatically by Hilt/Navigation
) {
    // collectAsStateWithLifecycle is the safest way to collect flows in Android UI
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PaymentContent(
        uiState = uiState,
        onAmountChange = viewModel::updateAmount,
        onPayClick = viewModel::submitPayment,
        onDismissMessage = viewModel::dismissMessage
    )
}

// 2. STATELESS Content: Pure UI, completely testable
@Composable
fun PaymentContent(
    uiState: PaymentUiState,
    onAmountChange: (String) -> Unit,
    onPayClick: () -> Unit,
    onDismissMessage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Enter Payment Amount",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Amount (MXN)") },
            prefix = { Text("$") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onPayClick,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = uiState.isPayButtonEnabled
        ) {
            if (uiState.isProcessing) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text("Process Payment")
            }
        }

        // Show Messages (In a real app, this might be a Snackbar)
        if (uiState.successMessage != null || uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            AlertDialog(
                onDismissRequest = onDismissMessage,
                confirmButton = {
                    TextButton(onClick = onDismissMessage) { Text("OK") }
                },
                title = { Text(if (uiState.successMessage != null) "Success" else "Error") },
                text = { Text(uiState.successMessage ?: uiState.errorMessage ?: "") }
            )
        }
    }
}