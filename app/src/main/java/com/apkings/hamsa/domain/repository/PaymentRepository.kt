package com.apkings.hamsa.domain.repository
import com.apkings.hamsa.domain.model.Payment
import com.apkings.hamsa.domain.model.TransactionStatus
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    // One-shot action to attempt a payment
    suspend fun processPayment(payment: Payment): Result<Payment>

    // Reactive stream to observe status changes (e.g., from local database)
    fun observePaymentStatus(paymentId: String): Flow<TransactionStatus>
}