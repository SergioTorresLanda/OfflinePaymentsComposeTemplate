package com.apkings.hamsa.domain.model
import java.math.BigDecimal

data class Payment(
    val id: String,
    val idempotencyKey: String, // 🔑 The Fintech Core requirement
    val amount: BigDecimal,
    val currency: String = "MXN",
    val status: TransactionStatus = TransactionStatus.Pending
)

//Never use Double or Float for money due to floating-point precision errors.
//Always use BigDecimal or a Long representing cents.
//We will use BigDecimal.