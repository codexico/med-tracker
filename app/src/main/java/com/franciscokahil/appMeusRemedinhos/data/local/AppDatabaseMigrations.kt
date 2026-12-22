package com.franciscokahil.appMeusRemedinhos.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONArray
import java.util.Locale
import java.util.UUID

object AppDatabaseMigrations {
    const val MIN_SUPPORTED_VERSION = 3

    private data class LegacyEventRow(
        val id: String,
        val title: String,
        val time: String,
        val medicationsRaw: String,
        val isEnabled: Int,
        val icon: String,
    )

    private data class LegacyMedication(
        val name: String,
        val dosageValue: String,
        val dosageUnit: String,
    )

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val legacyEvents = mutableListOf<LegacyEventRow>()
            db.query("SELECT `id`, `title`, `time`, `medications`, `isEnabled`, `icon` FROM `events`")
                .use { cursor ->
                    val idIndex = cursor.getColumnIndexOrThrow("id")
                    val titleIndex = cursor.getColumnIndexOrThrow("title")
                    val timeIndex = cursor.getColumnIndexOrThrow("time")
                    val medicationsIndex = cursor.getColumnIndexOrThrow("medications")
                    val isEnabledIndex = cursor.getColumnIndexOrThrow("isEnabled")
                    val iconIndex = cursor.getColumnIndexOrThrow("icon")

                    while (cursor.moveToNext()) {
                        legacyEvents.add(
                            LegacyEventRow(
                                id = cursor.getString(idIndex),
                                title = cursor.getString(titleIndex),
                                time = cursor.getString(timeIndex),
                                medicationsRaw = cursor.getString(medicationsIndex) ?: "",
                                isEnabled = cursor.getInt(isEnabledIndex),
                                icon = cursor.getString(iconIndex) ?: "access_time",
                            )
                        )
                    }
                }

            db.execSQL("DROP TABLE `events`")

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `events` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `time` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `isEnabled` INTEGER NOT NULL, `icon` TEXT NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `medications` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `dosageValue` TEXT NOT NULL, `dosageUnit` TEXT NOT NULL, `currentStock` REAL NOT NULL, `lowStockThreshold` REAL NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `event_medications` (`eventId` TEXT NOT NULL, `medicationId` TEXT NOT NULL, `dosageValue` TEXT NOT NULL, `dosageUnit` TEXT NOT NULL, PRIMARY KEY(`eventId`, `medicationId`), FOREIGN KEY(`eventId`) REFERENCES `events`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`medicationId`) REFERENCES `medications`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_event_medications_eventId` ON `event_medications` (`eventId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_event_medications_medicationId` ON `event_medications` (`medicationId`)"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `dose_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `eventId` TEXT NOT NULL, `medicationId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `amountTaken` REAL NOT NULL, `status` TEXT NOT NULL)"
            )

            val medIdsByNormalizedName = mutableMapOf<String, String>()
            val migratedAt = System.currentTimeMillis()

            for (event in legacyEvents) {
                db.execSQL(
                    "INSERT INTO `events` (`id`, `title`, `time`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?)",
                    arrayOf<Any>(event.id, event.title, event.time, migratedAt, event.isEnabled, event.icon),
                )

                val legacyMedications = parseLegacyMedications(event.medicationsRaw)
                for (med in legacyMedications) {
                    val normalizedKey = med.name.trim().lowercase(Locale.ROOT)
                    val medicationId = medIdsByNormalizedName.getOrPut(normalizedKey) {
                        val newId = UUID.randomUUID().toString()
                        db.execSQL(
                            "INSERT INTO `medications` (`id`, `name`, `dosageValue`, `dosageUnit`, `currentStock`, `lowStockThreshold`) VALUES (?, ?, ?, ?, ?, ?)",
                            arrayOf<Any>(newId, med.name, med.dosageValue, med.dosageUnit, 0f, 0f),
                        )
                        newId
                    }

                    db.execSQL(
                        "INSERT OR REPLACE INTO `event_medications` (`eventId`, `medicationId`, `dosageValue`, `dosageUnit`) VALUES (?, ?, ?, ?)",
                        arrayOf<Any>(event.id, medicationId, med.dosageValue, med.dosageUnit),
                    )
                }
            }
        }

        private fun parseLegacyMedications(raw: String): List<LegacyMedication> {
            if (raw.isBlank()) return emptyList()
            return try {
                val jsonArray = JSONArray(raw)
                buildList {
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        if (name.isEmpty()) continue
                        add(
                            LegacyMedication(
                                name = name,
                                dosageValue = obj.optString("dosageValue", ""),
                                dosageUnit = obj.optString("dosageUnit", ""),
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                raw.split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .map {
                        LegacyMedication(
                            name = it,
                            dosageValue = "",
                            dosageUnit = "",
                        )
                    }
            }
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `events` ADD COLUMN `type` TEXT NOT NULL DEFAULT 'OTHER'")
            db.execSQL(
                """
                UPDATE `events` SET `type` = CASE `icon`
                    WHEN '🍳' THEN 'BREAKFAST'
                    WHEN '☀️' THEN 'MORNING'
                    WHEN '🍽️' THEN 'LUNCH'
                    WHEN '🌤️' THEN 'AFTERNOON'
                    WHEN '🍴' THEN 'DINNER'
                    WHEN '🌙' THEN 'SLEEP'
                    ELSE 'OTHER'
                END
                """.trimIndent()
            )
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `dose_history` ADD COLUMN `recordedAt` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE `dose_history` SET `recordedAt` = `timestamp`")
            db.execSQL("ALTER TABLE `dose_history` ADD COLUMN `isOverdue` INTEGER NOT NULL DEFAULT 0")
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
    )
}
