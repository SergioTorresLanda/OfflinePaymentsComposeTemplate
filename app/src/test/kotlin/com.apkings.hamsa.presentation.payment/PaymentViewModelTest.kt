package com.apkings.hamsa.presentation.payment
import com.apkings.hamsa.presentation.payment.PaymentViewModel
import com.apkings.hamsa.domain.model.Payment
import com.apkings.hamsa.domain.model.TransactionStatus
import com.apkings.hamsa.domain.usecase.ProcessPaymentUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentViewModelTest {

    // 1. Mock the Domain Layer (No real databases or networks)
    private val mockUseCase: ProcessPaymentUseCase = mockk()
    private lateinit var classUnderTest: PaymentViewModel

    // Required to test Coroutines (ViewModelScope) on a local JVM
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        classUnderTest = PaymentViewModel(mockUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when amount is entered, button becomes enabled`() {
        // Assert initial state
        assertFalse(classUnderTest.uiState.value.isPayButtonEnabled)

        // Action
        classUnderTest.updateAmount("150.50")

        // Assert new state
        assertTrue(classUnderTest.uiState.value.isPayButtonEnabled)
        assertEquals("150.50", classUnderTest.uiState.value.amountInput)
    }

    @Test
    fun `successful payment updates state with success message`() = runTest {
        // 1. Arrange: Tell the mock UseCase to return a Success Result
        val amount = "100.00"
        val fakePayment = Payment(
            id = "123",
            idempotencyKey = UUID.randomUUID().toString(),
            amount = BigDecimal(amount),
            status = TransactionStatus.Success("RCPT-999", System.currentTimeMillis())
        )
        coEvery { mockUseCase(BigDecimal(amount)) } returns Result.success(fakePayment)

        // 2. Act
        classUnderTest.updateAmount(amount)
        classUnderTest.submitPayment()

        // Advance the coroutine dispatcher to let the ViewModelScope finish
        testDispatcher.scheduler.advanceUntilIdle()

        // 3. Assert
        val finalState = classUnderTest.uiState.value
        assertFalse(finalState.isProcessing)
        assertEquals("", finalState.amountInput) // Input should clear on success
        assertEquals("Payment of 100.00 MXN processed!", finalState.successMessage)
    }
}