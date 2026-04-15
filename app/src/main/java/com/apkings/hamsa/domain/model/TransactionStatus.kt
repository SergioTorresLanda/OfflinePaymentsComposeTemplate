package com.apkings.hamsa.domain.model

sealed interface TransactionStatus {
    data object Pending : TransactionStatus
    data class Success(val receiptId: String, val timestamp: Long) : TransactionStatus
    data class Failed(val errorCode: String, val message: String) : TransactionStatus
}