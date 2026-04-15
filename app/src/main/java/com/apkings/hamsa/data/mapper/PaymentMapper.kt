package com.apkings.hamsa.data.mapper

import com.apkings.hamsa.data.local.entity.PaymentEntity
import com.apkings.hamsa.domain.model.Payment
import com.apkings.hamsa.domain.model.TransactionStatus
import java.math.BigDecimal

fun Payment.toEntity(): PaymentEntity {
    return PaymentEntity(
        id = id,
        idempotencyKey = idempotencyKey,
        amount = amount.toPlainString(),
        currency = currency,
        status = when (status) {
            is TransactionStatus.Pending -> "PENDING"
            is TransactionStatus.Success -> "SUCCESS"
            is TransactionStatus.Failed -> "FAILED"
        },
        receiptId = (status as? TransactionStatus.Success)?.receiptId,
        errorCode = (status as? TransactionStatus.Failed)?.errorCode
    )
}

fun PaymentEntity.toDomain(): Payment {
    val domainStatus = when (status) {
        "SUCCESS" -> TransactionStatus.Success(receiptId ?: "", timestamp)
        "FAILED" -> TransactionStatus.Failed(errorCode ?: "UNKNOWN", "Transaction failed")
        else -> TransactionStatus.Pending
    }

    return Payment(
        id = id,
        idempotencyKey = idempotencyKey,
        amount = BigDecimal(amount),
        currency = currency,
        status = domainStatus
    )
}