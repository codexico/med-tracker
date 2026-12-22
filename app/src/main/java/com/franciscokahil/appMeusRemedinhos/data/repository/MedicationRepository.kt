package com.franciscokahil.appMeusRemedinhos.data.repository

import android.content.Context
import com.franciscokahil.appMeusRemedinhos.background.NotificationHelper
import com.franciscokahil.appMeusRemedinhos.data.local.DoseHistoryDao
import com.franciscokahil.appMeusRemedinhos.data.local.DoseHistoryEntity
import com.franciscokahil.appMeusRemedinhos.data.local.Medication
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationDao
import com.franciscokahil.appMeusRemedinhos.widget.WidgetUpdateManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface MedicationRepository {
    val allMedications: Flow<List<Medication>>
    val allHistory: Flow<List<DoseHistoryEntity>>
    
    suspend fun insertMedication(medication: Medication): String
    suspend fun updateMedication(medication: Medication)
    suspend fun deleteMedication(medication: Medication)
    suspend fun markAsTaken(
        eventId: String,
        medicationId: String,
        amount: Float,
        timestamp: Long,
        recordedAt: Long,
        isOverdue: Boolean = false,
    )
    suspend fun markAsSkipped(
        eventId: String,
        medicationId: String,
        timestamp: Long,
        recordedAt: Long,
        isOverdue: Boolean = false,
    )
    suspend fun unmarkAsTaken(eventId: String, startOfDay: Long)
    fun getDosesForEventToday(eventId: String, startOfDay: Long): Flow<List<DoseHistoryEntity>>
}

class MedicationRepositoryImpl(
    private val context: Context,
    private val medicationDao: MedicationDao,
    private val doseHistoryDao: DoseHistoryDao,
    private val notificationHelper: NotificationHelper = NotificationHelper(context),
) : MedicationRepository {
    private val mutex = Mutex()

    override val allMedications: Flow<List<Medication>> = medicationDao.getAllMedications()
    override val allHistory: Flow<List<DoseHistoryEntity>> = doseHistoryDao.getAllHistory()

    override suspend fun insertMedication(medication: Medication): String {
        return mutex.withLock {
            val existing = medicationDao.getMedicationByName(medication.name)
                ?: medicationDao.getMedicationById(medication.id)
            if (existing != null) {
                // Reuse existing ID and preserve tracked stock/threshold when callers
                // (such as EventCard) pass default zero values.
                val merged = existing.copy(
                    name = medication.name,
                    dosageValue = medication.dosageValue.ifEmpty { existing.dosageValue },
                    dosageUnit = medication.dosageUnit.ifEmpty { existing.dosageUnit },
                    currentStock = if (medication.currentStock > 0f) medication.currentStock else existing.currentStock,
                    lowStockThreshold = if (medication.lowStockThreshold > 0f) medication.lowStockThreshold else existing.lowStockThreshold,
                )
                medicationDao.updateMedication(merged)
                if (!NotificationHelper.isLowStock(merged)) {
                    notificationHelper.cancelStockNotification(existing.id)
                }
                existing.id
            } else {
                medicationDao.insertMedication(medication)
                medication.id
            }
        }
    }

    override suspend fun updateMedication(medication: Medication) {
        medicationDao.updateMedication(medication)
        if (!NotificationHelper.isLowStock(medication)) {
            notificationHelper.cancelStockNotification(medication.id)
        }
    }

    override suspend fun deleteMedication(medication: Medication) {
        medicationDao.deleteMedication(medication)
        notificationHelper.cancelStockNotification(medication.id)
    }

    override suspend fun markAsTaken(
        eventId: String,
        medicationId: String,
        amount: Float,
        timestamp: Long,
        recordedAt: Long,
        isOverdue: Boolean,
    ) {
        mutex.withLock {
            val dose = DoseHistoryEntity(
                eventId = eventId,
                medicationId = medicationId,
                timestamp = timestamp,
                amountTaken = amount,
                status = "TAKEN",
                recordedAt = recordedAt,
                isOverdue = isOverdue,
            )
            doseHistoryDao.insertDose(dose)
            medicationDao.subtractFromStock(medicationId, amount)
            updateWidgets()
        }
    }

    override suspend fun markAsSkipped(
        eventId: String,
        medicationId: String,
        timestamp: Long,
        recordedAt: Long,
        isOverdue: Boolean,
    ) {
        val dose = DoseHistoryEntity(
            eventId = eventId,
            medicationId = medicationId,
            timestamp = timestamp,
            amountTaken = 0f,
            status = "SKIPPED",
            recordedAt = recordedAt,
            isOverdue = isOverdue,
        )
        doseHistoryDao.insertDose(dose)
        updateWidgets()
    }

    override suspend fun unmarkAsTaken(eventId: String, startOfDay: Long) {
        mutex.withLock {
            val dosesToday = doseHistoryDao.getDosesForEventTodaySync(eventId, startOfDay)
            dosesToday.forEach { dose ->
                if (dose.status == "TAKEN") {
                    val medication = medicationDao.getMedicationById(dose.medicationId)
                    val restoredStock = (medication?.currentStock ?: 0f) + dose.amountTaken
                    medicationDao.updateStock(dose.medicationId, restoredStock)
                    if (medication != null && !NotificationHelper.isLowStock(medication.copy(currentStock = restoredStock))) {
                        notificationHelper.cancelStockNotification(dose.medicationId)
                    }
                }
            }
            doseHistoryDao.deleteDosesForEventToday(eventId, startOfDay)
            updateWidgets()
        }
    }

    override fun getDosesForEventToday(eventId: String, startOfDay: Long): Flow<List<DoseHistoryEntity>> {
        return doseHistoryDao.getDosesForEventToday(eventId, startOfDay)
    }

    private fun updateWidgets() {
        WidgetUpdateManager.updateWidgets(context)
    }
}
