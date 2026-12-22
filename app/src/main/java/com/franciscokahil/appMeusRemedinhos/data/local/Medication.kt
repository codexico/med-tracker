package com.franciscokahil.appMeusRemedinhos.data.local

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.franciscokahil.appMeusRemedinhos.R
import kotlinx.serialization.Serializable
import java.util.Locale
import java.util.UUID

@Entity(tableName = "medications")
@Serializable
data class Medication(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dosageValue: String = "", // Default dosage for this med
    val dosageUnit: String = "",  // Default unit for this med ("unit:<id>" or custom text)
    val currentStock: Float = 0f,
    val lowStockThreshold: Float = 0f,
) {
    val resolvedUnit: MedicationUnit?
        get() = MedicationUnit.fromStoredValue(dosageUnit)

    val displayName: String
        get() = MedicationUnit.formatDisplayName(name, dosageValue, dosageUnit)

    val nameWithEmoji: String
        get() = MedicationUnit.formatDisplayName(name, "", dosageUnit)
}

enum class MedicationUnit(
    val id: String,
    @DrawableRes val iconRes: Int,
    val emoji: String,
    @StringRes val labelRes: Int,
) {
    PILL("pill", R.drawable.ic_unit_pill, "⚪", R.string.unit_pill),
    CAPSULE("capsule", R.drawable.ic_unit_capsule, "💊", R.string.unit_capsule),
    DROPS("drops", R.drawable.ic_unit_drops, "💧", R.string.unit_drops),
    ML("ml", R.drawable.ic_unit_ml, "🧴", R.string.unit_ml),
    SPOON("spoon", R.drawable.ic_unit_spoon, "🥄", R.string.unit_spoon),
    WALK("walk", R.drawable.ic_unit_walk, "🚶", R.string.unit_walk),
    EXERCISE("exercise", R.drawable.ic_unit_exercise, "🏋️", R.string.unit_exercise),
    MINUTES("min", R.drawable.ic_unit_minutes, "⏱️", R.string.unit_min),
    SPRAY("spray", R.drawable.ic_unit_spray, "💨", R.string.unit_spray),
    APPLICATION("application", R.drawable.ic_unit_application, "🩹", R.string.unit_application),
    SACHET("sachet", R.drawable.ic_unit_sachet, "✉️", R.string.unit_sachet),
    PATCH("patch", R.drawable.ic_unit_patch, "🩹", R.string.unit_patch),
    MG("mg", R.drawable.ic_unit_mg, "⚖️", R.string.unit_mg),
    GRAM("gram", R.drawable.ic_unit_gram, "⚖️", R.string.unit_g),
    UI("ui", R.drawable.ic_unit_ui, "💉", R.string.unit_ui),
    ;

    val storageId: String
        get() = "$STORAGE_PREFIX$id"

    companion object {
        const val STORAGE_PREFIX = "unit:"

        val DEFAULT_UNITS: List<MedicationUnit> = entries
        val PLACEHOLDER_UNITS: List<MedicationUnit> = listOf(PILL, DROPS, SPOON, WALK)

        private val byId: Map<String, MedicationUnit> = entries.associateBy { it.id }

        private val legacyByNormalizedString: Map<String, MedicationUnit> = buildMap {
            fun register(unit: MedicationUnit, vararg values: String) {
                values.forEach { put(normalizeLegacyKey(it), unit) }
            }

            register(PILL, "💊 comprimido", "💊 pill", "⚪ comprimido", "⚪ pill")
            register(CAPSULE, "💊 cápsula", "💊 capsule")
            register(DROPS, "💧 gotas", "💧 drops")
            register(ML, "🧪 ml", "🧴 ml")
            register(SPOON, "🥄 colher", "🥄 spoon")
            register(WALK, "🚶 caminhada", "🚶 walk")
            register(EXERCISE, "🏋️ exercício", "🏋️ exercise")
            register(MINUTES, "⏱️ min")
            register(SPRAY, "💨 jato", "💨 spray")
            register(APPLICATION, "💉 aplicação", "💉 application", "🩹 aplicação", "🩹 application")
            register(SACHET, "✉️ sachê", "✉️ sachet")
            register(PATCH, "🩹 adesivo", "🩹 patch")
            register(MG, "⚖️ mg")
            register(GRAM, "⚖️ g")
            register(UI, "💉 ui")
        }

        fun fromId(id: String): MedicationUnit? = byId[id.trim().lowercase(Locale.ROOT)]

        /**
         * Resolves predefined units stored as `"unit:<id>"` or legacy `"<emoji> <label>"` strings.
         * Plain free-form strings (e.g., `"comprimidos"`, `"adesivo"`, `"água morna"`) return `null`
         * so custom user units are preserved verbatim.
         */
        fun fromStoredValue(raw: String): MedicationUnit? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            if (trimmed.startsWith(STORAGE_PREFIX)) {
                return fromId(trimmed.removePrefix(STORAGE_PREFIX))
            }
            return legacyByNormalizedString[normalizeLegacyKey(trimmed)]
        }

        fun extractTextDisplayUnit(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            fromStoredValue(trimmed)?.let { return it.emoji }

            val firstCodePoint = trimmed.codePointAt(0)
            return if (!Character.isLetterOrDigit(firstCodePoint)) {
                trimmed.split(" ").firstOrNull() ?: trimmed
            } else {
                trimmed
            }
        }

        fun formatDisplayName(name: String, dosageValue: String, dosageUnit: String): String {
            val trimmedValue = dosageValue.trim()
            val unitPart = extractTextDisplayUnit(dosageUnit)
            return when {
                trimmedValue.isEmpty() && unitPart.isEmpty() -> name
                trimmedValue.isEmpty() -> "$unitPart $name"
                unitPart.isEmpty() -> "$trimmedValue $name"
                else -> "$trimmedValue $unitPart $name"
            }
        }

        private fun normalizeLegacyKey(value: String): String =
            value
                .trim()
                .replace("\uFE0F", "")
                .replace(Regex("\\s+"), " ")
                .lowercase(Locale.ROOT)
    }
}
