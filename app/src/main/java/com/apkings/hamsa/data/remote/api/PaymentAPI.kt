package com.apkings.hamsa.data.remote.api
import com.apkings.hamsa.data.remote.dto.PaymentRequestDto
import com.apkings.hamsa.data.remote.dto.PaymentResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PaymentApi {

    @POST("v1/payments")
    suspend fun processPayment(
        // 🔑 The Fintech Core: The server reads this header.
        // If it sees this UUID again, it returns the previous result instead of charging twice.
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: PaymentRequestDto
    ): Response<PaymentResponseDto>
}