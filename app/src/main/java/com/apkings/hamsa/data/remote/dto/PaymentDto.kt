package com.apkings.hamsa.data.remote.dto
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PaymentRequestDto(
    val amount: String,
    val currency: String
    // Notice: IdempotencyKey isn't in the body, it goes in the Header!
)

@JsonClass(generateAdapter = true)
data class PaymentResponseDto(
    val receiptId: String,
    val status: String, // e.g., "APPROVED", "DECLINED"
    val errorCode: String?
)