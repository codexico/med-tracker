package com.franciscokahil.appMeusRemedinhos.background

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.franciscokahil.appMeusRemedinhos.R
import com.franciscokahil.appMeusRemedinhos.data.local.AppDatabase
import com.franciscokahil.appMeusRemedinhos.data.local.Medication
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationDao
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.spyk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class StockWorkerTest {

    private val mockContext = mockk<Context>(relaxed = true)
    private lateinit var notificationHelper: NotificationHelper

    @Before
    fun setup() {
        every { mockContext.getString(R.string.stock_banner_title) } returns "Estoque Baixo"
        every { mockContext.getString(R.string.stock_notification_single, "Med A") } returns "O medicamento Med A está acabando."
        every { mockContext.getString(R.string.stock_notification_single, "Med B") } returns "O medicamento Med B está acabando."
        every { mockContext.getString(R.string.stock_notification_single, "Med C") } returns "O medicamento Med C está acabando."
        every { mockContext.getString(R.string.stock_notification_single, "Med Eq") } returns "O medicamento Med Eq está acabando."

        notificationHelper = spyk(NotificationHelper(mockContext))
        justRun { notificationHelper.showNotification(any(), any(), any(), any()) }
        justRun { notificationHelper.cancelStockNotification(any()) }
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `processMedications posts separate notifications for multiple low stock medications`() {
        val medA = Medication(id = "med-a", name = "Med A", currentStock = 1f, lowStockThreshold = 5f)
        val medB = Medication(id = "med-b", name = "Med B", currentStock = 2f, lowStockThreshold = 4f)

        StockWorker.processMedications(mockContext, listOf(medA, medB), notificationHelper)

        verify(exactly = 1) {
            notificationHelper.showNotification(
                "Estoque Baixo",
                "O medicamento Med A está acabando.",
                NotificationHelper.NotificationType.STOCK,
                NotificationHelper.stockNotificationId("med-a"),
            )
        }
        verify(exactly = 1) {
            notificationHelper.showNotification(
                "Estoque Baixo",
                "O medicamento Med B está acabando.",
                NotificationHelper.NotificationType.STOCK,
                NotificationHelper.stockNotificationId("med-b"),
            )
        }
        verify(exactly = 0) { notificationHelper.cancelStockNotification(any()) }
    }

    @Test
    fun `processMedications posts only low stock alerts and cancels replenished or disabled medications`() {
        val replenishedMedA = Medication(id = "med-a", name = "Med A", currentStock = 10f, lowStockThreshold = 5f)
        val lowStockMedB = Medication(id = "med-b", name = "Med B", currentStock = 2f, lowStockThreshold = 5f)
        val disabledAlertMedC = Medication(id = "med-c", name = "Med C", currentStock = 0f, lowStockThreshold = 0f)

        StockWorker.processMedications(
            mockContext,
            listOf(replenishedMedA, lowStockMedB, disabledAlertMedC),
            notificationHelper,
        )

        verify(exactly = 1) {
            notificationHelper.showNotification(
                "Estoque Baixo",
                "O medicamento Med B está acabando.",
                NotificationHelper.NotificationType.STOCK,
                NotificationHelper.stockNotificationId("med-b"),
            )
        }
        verify(exactly = 0) {
            notificationHelper.showNotification(
                any(),
                any(),
                any(),
                NotificationHelper.stockNotificationId("med-a"),
            )
        }
        verify(exactly = 0) {
            notificationHelper.showNotification(
                any(),
                any(),
                any(),
                NotificationHelper.stockNotificationId("med-c"),
            )
        }
        verify(exactly = 1) { notificationHelper.cancelStockNotification("med-a") }
        verify(exactly = 1) { notificationHelper.cancelStockNotification("med-c") }
        verify(exactly = 0) { notificationHelper.cancelStockNotification("med-b") }
    }

    @Test
    fun `processMedications treats stock equal to positive threshold as low stock`() {
        val medEqual = Medication(id = "med-eq", name = "Med Eq", currentStock = 5f, lowStockThreshold = 5f)

        StockWorker.processMedications(mockContext, listOf(medEqual), notificationHelper)

        verify(exactly = 1) {
            notificationHelper.showNotification(
                "Estoque Baixo",
                "O medicamento Med Eq está acabando.",
                NotificationHelper.NotificationType.STOCK,
                NotificationHelper.stockNotificationId("med-eq"),
            )
        }
        verify(exactly = 0) { notificationHelper.cancelStockNotification("med-eq") }
    }

    @Test
    fun `doWork returns success and updates notifications per medication`() = runTest {
        val medA = Medication(id = "med-a", name = "Med A", currentStock = 1f, lowStockThreshold = 5f)
        val medB = Medication(id = "med-b", name = "Med B", currentStock = 10f, lowStockThreshold = 5f)
        val mockDatabase = mockk<AppDatabase>()
        val mockDao = mockk<MedicationDao>()
        val mockParams = mockk<WorkerParameters>(relaxed = true)

        every { mockContext.applicationContext } returns mockContext
        mockkObject(AppDatabase.Companion)
        every { AppDatabase.getDatabase(mockContext) } returns mockDatabase
        every { mockDatabase.medicationDao() } returns mockDao
        coEvery { mockDao.getAllMedications() } returns flowOf(listOf(medA, medB))

        mockkConstructor(NotificationHelper::class)
        justRun { anyConstructed<NotificationHelper>().showNotification(any(), any(), any(), any()) }
        justRun { anyConstructed<NotificationHelper>().cancelStockNotification(any()) }

        val worker = StockWorker(mockContext, mockParams)
        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        verify(exactly = 1) {
            anyConstructed<NotificationHelper>().showNotification(
                "Estoque Baixo",
                "O medicamento Med A está acabando.",
                NotificationHelper.NotificationType.STOCK,
                NotificationHelper.stockNotificationId("med-a"),
            )
        }
        verify(exactly = 1) {
            anyConstructed<NotificationHelper>().cancelStockNotification("med-b")
        }
        verify(exactly = 0) {
            anyConstructed<NotificationHelper>().cancelStockNotification("med-a")
        }
    }
}
