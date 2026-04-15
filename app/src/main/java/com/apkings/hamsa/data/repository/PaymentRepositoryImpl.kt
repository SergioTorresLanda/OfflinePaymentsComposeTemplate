package com.apkings.hamsa.data.repository

import androidx.work.WorkManager
import com.apkings.hamsa.data.local.dao.PaymentDao
import com.apkings.hamsa.data.mapper.toDomain
import com.apkings.hamsa.data.mapper.toEntity
import com.apkings.hamsa.data.remote.api.PaymentApi
import com.apkings.hamsa.domain.model.Payment
import com.apkings.hamsa.domain.model.TransactionStatus
import com.apkings.hamsa.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.workDataOf
import com.apkings.hamsa.data.remote.dto.PaymentRequestDto
import com.apkings.hamsa.data.worker.SyncPaymentWorker
import java.io.IOException

class PaymentRepositoryImpl(
    private val dao: PaymentDao,
    private val api: PaymentApi,
    private val workManager: WorkManager
) : PaymentRepository {

    override fun observePaymentStatus(paymentId: String): Flow<TransactionStatus> {
        // Map the Entity Flow to a Domain Model Flow for the UI layer
        return dao.observePayment(paymentId)
            .mapNotNull { entity ->
                entity?.toDomain()?.status
            }
    }

    override suspend fun processPayment(payment: Payment): Result<Payment> {
        // 1. OFFLINE FIRST: Save to DB as Pending immediately
        dao.upsertPayment(payment.toEntity())

        return try {
            // 2. Attempt the Network Call
            val request = PaymentRequestDto(
                amount = payment.amount.toPlainString(),
                currency = payment.currency
            )
            val response = api.processPayment(payment.idempotencyKey, request)

            if (response.isSuccessful && response.body() != null) {
                // 3. SUCCESS: Update DB (Flow will auto-update the UI)
                val successEntity = payment.toEntity().copy(
                    status = "SUCCESS",
                    receiptId = response.body()?.receiptId
                )
                dao.upsertPayment(successEntity)
            } else {
                // 4. BUSINESS ERROR (e.g., declined card): Update DB to failed
                val failedEntity = payment.toEntity().copy(
                    status = "FAILED",
                    errorCode = response.code().toString()
                )
                dao.upsertPayment(failedEntity)
            }
            Result.success(payment)

        } catch (e: IOException) {
            // 5. NETWORK ERROR (No internet / Timeout)
            // This is the magic! We don't fail. We schedule a background worker.
            scheduleBackgroundSync(payment.id)

            // We return success because from the user's perspective, the system accepted
            // the request and is processing it (UI still shows Pending).
            Result.success(payment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scheduleBackgroundSync(paymentId: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWork = OneTimeWorkRequestBuilder<SyncPaymentWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf("PAYMENT_ID" to paymentId))
            .build()

        workManager.enqueue(syncWork)
    }
}