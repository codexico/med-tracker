package com.franciscokahil.appMeusRemedinhos.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicationTest {

    @Test
    fun `displayName should format correctly for legacy unit with emoji`() {
        val med = Medication(name = "Aspirina", dosageValue = "1", dosageUnit = "💊 comprimido")

        assertEquals("1 ⚪ Aspirina", med.displayName)
    }

    @Test
    fun `displayName should format correctly for unit without emoji`() {
        val med = Medication(name = "Curativo", dosageValue = "2", dosageUnit = "adesivo")

        assertEquals("2 adesivo Curativo", med.displayName)
    }

    @Test
    fun `displayName should preserve accented custom unit without truncating`() {
        val med = Medication(name = "Chá", dosageValue = "200", dosageUnit = "água morna")

        assertEquals("200 água morna Chá", med.displayName)
    }

    @Test
    fun `displayName should format correctly without unit`() {
        val med = Medication(name = "Água", dosageValue = "200", dosageUnit = "")

        assertEquals("200 Água", med.displayName)
    }

    @Test
    fun `displayName should return only name if dosage and unit are empty`() {
        val med = Medication(name = "Vitamina C", dosageValue = "", dosageUnit = "")

        assertEquals("Vitamina C", med.displayName)
    }

    @Test
    fun `displayName should include emoji when dosageValue is empty and unit is stored by id`() {
        val med = Medication(name = "Caminhada", dosageValue = "", dosageUnit = MedicationUnit.WALK.storageId)
        val medWithDosage = MedicationWithDosage(
            crossRef = EventMedicationEntity("e1", med.id, "", MedicationUnit.WALK.storageId),
            medication = med,
        )

        assertEquals("🚶 Caminhada", med.displayName)
        assertEquals("🚶 Caminhada", medWithDosage.displayName)
    }

    @Test
    fun `displayName should format capsule and ml using new fallback emojis`() {
        val capsuleMed = Medication(name = "Ômega 3", dosageValue = "1", dosageUnit = MedicationUnit.CAPSULE.storageId)
        val mlMed = Medication(name = "Xarope", dosageValue = "10", dosageUnit = MedicationUnit.ML.storageId)

        assertEquals("1 💊 Ômega 3", capsuleMed.displayName)
        assertEquals("10 🧴 Xarope", mlMed.displayName)
    }

    @Test
    fun `displayName should handle multi-character custom emojis correctly`() {
        val med = Medication(name = "Almoço", dosageValue = "1", dosageUnit = "🍽️ refeição")

        assertEquals("1 🍽️ Almoço", med.displayName)
    }

    @Test
    fun `fromStoredValue should resolve all predefined units by storage id`() {
        MedicationUnit.DEFAULT_UNITS.forEach { unit ->
            assertEquals(unit, MedicationUnit.fromStoredValue(unit.storageId))
        }
    }

    @Test
    fun `fromStoredValue should resolve legacy emoji strings in pt and en`() {
        assertEquals(MedicationUnit.PILL, MedicationUnit.fromStoredValue("💊 comprimido"))
        assertEquals(MedicationUnit.PILL, MedicationUnit.fromStoredValue("💊 pill"))
        assertEquals(MedicationUnit.CAPSULE, MedicationUnit.fromStoredValue("💊 cápsula"))
        assertEquals(MedicationUnit.CAPSULE, MedicationUnit.fromStoredValue("💊 capsule"))
        assertEquals(MedicationUnit.ML, MedicationUnit.fromStoredValue("🧪 ml"))
        assertEquals(MedicationUnit.DROPS, MedicationUnit.fromStoredValue("💧 gotas"))
        assertEquals(MedicationUnit.SPOON, MedicationUnit.fromStoredValue("🥄 colher"))
        assertEquals(MedicationUnit.APPLICATION, MedicationUnit.fromStoredValue("💉 aplicação"))
        assertEquals(MedicationUnit.APPLICATION, MedicationUnit.fromStoredValue("💉 application"))
        assertEquals(MedicationUnit.MG, MedicationUnit.fromStoredValue("⚖️ mg"))
        assertEquals(MedicationUnit.GRAM, MedicationUnit.fromStoredValue("⚖ g"))
        assertEquals(MedicationUnit.UI, MedicationUnit.fromStoredValue("💉 UI"))
        assertEquals(MedicationUnit.SPRAY, MedicationUnit.fromStoredValue("💨 jato"))
    }

    @Test
    fun `fromStoredValue should return null for custom plain text units and empty strings`() {
        assertNull(MedicationUnit.fromStoredValue(""))
        assertNull(MedicationUnit.fromStoredValue("   "))
        assertNull(MedicationUnit.fromStoredValue("comprimidos"))
        assertNull(MedicationUnit.fromStoredValue("adesivo"))
        assertNull(MedicationUnit.fromStoredValue("ml"))
        assertNull(MedicationUnit.fromStoredValue("água morna"))
    }

    @Test
    fun `default units should include new entries with unique vector icons`() {
        assertTrue(MedicationUnit.WALK in MedicationUnit.DEFAULT_UNITS)
        assertTrue(MedicationUnit.EXERCISE in MedicationUnit.DEFAULT_UNITS)
        assertTrue(MedicationUnit.MINUTES in MedicationUnit.DEFAULT_UNITS)
        assertTrue(MedicationUnit.SACHET in MedicationUnit.DEFAULT_UNITS)
        assertTrue(MedicationUnit.PATCH in MedicationUnit.DEFAULT_UNITS)

        val uniqueIconRes = MedicationUnit.DEFAULT_UNITS.map { it.iconRes }.toSet()
        assertEquals(MedicationUnit.DEFAULT_UNITS.size, uniqueIconRes.size)
        assertNotEquals(MedicationUnit.PILL.emoji, MedicationUnit.CAPSULE.emoji)
    }

    @Test
    fun `placeholder units should include walk and exclude application`() {
        assertEquals(
            listOf(MedicationUnit.PILL, MedicationUnit.DROPS, MedicationUnit.SPOON, MedicationUnit.WALK),
            MedicationUnit.PLACEHOLDER_UNITS,
        )
        assertTrue(MedicationUnit.WALK in MedicationUnit.PLACEHOLDER_UNITS)
        assertFalse(MedicationUnit.APPLICATION in MedicationUnit.PLACEHOLDER_UNITS)
    }
}
