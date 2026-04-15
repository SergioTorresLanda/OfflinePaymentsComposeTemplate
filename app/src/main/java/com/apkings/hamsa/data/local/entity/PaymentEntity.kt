package com.apkings.hamsa.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val idempotencyKey: String,
    val amount: String, // Stored as String to prevent SQLite floating point precision loss
    val currency: String,
    val status: String, // e.g., "PENDING", "SUCCESS", "FAILED"
    val receiptId: String? = null,
    val errorCode: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)