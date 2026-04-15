package com.apkings.hamsa.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.apkings.hamsa.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    // Insert or update an existing payment
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity)

    // Reactive stream. If the network updates the DB to "SUCCESS", this Flow fires automatically.
    @Query("SELECT * FROM payments WHERE id = :paymentId")
    fun observePayment(paymentId: String): Flow<PaymentEntity?>
}