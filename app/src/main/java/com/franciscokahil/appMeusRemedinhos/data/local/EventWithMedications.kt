package com.franciscokahil.appMeusRemedinhos.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class EventWithMedications(
    @Embedded val event: EventEntity,
    @Relation(
        entity = EventMedicationEntity::class,
        parentColumn = "id",
        entityColumn = "eventId",
    )
    val medications: List<MedicationWithDosage>
)

data class MedicationWithDosage(
    @Embedded val crossRef: EventMedicationEntity,
    @Relation(
        parentColumn = "medicationId",
        entityColumn = "id"
    )
    val medication: Medication
) {
    val resolvedUnit: MedicationUnit?
        get() = MedicationUnit.fromStoredValue(crossRef.dosageUnit)

    val displayName: String
        get() = MedicationUnit.formatDisplayName(
            name = medication.name,
            dosageValue = crossRef.dosageValue,
            dosageUnit = crossRef.dosageUnit,
        )
}
