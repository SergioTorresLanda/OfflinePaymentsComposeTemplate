package com.apkings.hamsa.domain.usecase
import com.apkings.hamsa.domain.model.Payment
import com.apkings.hamsa.domain.repository.PaymentRepository
import java.math.BigDecimal
import java.util.UUID

class ProcessPaymentUseCase(
    private val repository: PaymentRepository
) {
    // 'operator fun invoke' allows you to call this class instance like a function: processPayment(100.0)
    suspend operator fun invoke(amount: BigDecimal): Result<Payment> {

        // 1. Generate the Idempotency Key locally BEFORE any network call
        val idempotencyKey = UUID.randomUUID().toString()

        // 2. Construct the initial domain model
        val pendingPayment = Payment(
            id = UUID.randomUUID().toString(), // Local DB ID
            idempotencyKey = idempotencyKey,
            amount = amount
        )

        // 3. Delegate the execution to the repository
        return repository.processPayment(pendingPayment)
    }
}