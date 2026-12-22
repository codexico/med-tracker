package com.franciscokahil.appMeusRemedinhos.data.local

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private val testDb = "migration-test-db"
    private val testDbV4 = "migration-test-db-v4"
    private val testDbV5 = "migration-test-db-v5"

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        instrumentation,
        AppDatabase::class.java,
    )

    @Before
    @After
    fun cleanUpDatabases() {
        val context = instrumentation.targetContext
        context.deleteDatabase(testDb)
        context.deleteDatabase(testDbV4)
        context.deleteDatabase(testDbV5)
    }

    @Test
    fun migrate3To4_preservesEventsAndExtractsJsonAndLegacyMedications() {
        helper.createDatabase(testDb, 3).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `medications`, `isEnabled`, `isTakenToday`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    "e1",
                    "Café d'Água",
                    "08:00",
                    """[{"name":"Aspirina","dosageValue":"1","dosageUnit":"💊 comprimido"},{"name":"Vitamina D'Ouro","dosageValue":"2","dosageUnit":"💧 gotas"}]""",
                    1,
                    0,
                    "🍳",
                ),
            )
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `medications`, `isEnabled`, `isTakenToday`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    "e2",
                    "Almoço",
                    "12:00",
                    """[{"name":"aspirina","dosageValue":"2","dosageUnit":"💊 comprimido"}]""",
                    1,
                    1,
                    "🍽️",
                ),
            )
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `medications`, `isEnabled`, `isTakenToday`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    "e3",
                    "Tarde",
                    "16:00",
                    "Dipirona, Paracetamol",
                    0,
                    0,
                    "🌤️",
                ),
            )
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `medications`, `isEnabled`, `isTakenToday`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    "e4",
                    "Sem Meds",
                    "22:00",
                    "",
                    1,
                    0,
                    "🌙",
                ),
            )
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(
            testDb,
            4,
            true,
            AppDatabaseMigrations.MIGRATION_3_4,
        )

        val eventRows = mutableMapOf<String, Triple<String, String, Int>>()
        migratedDb.query("SELECT `id`, `title`, `time`, `isEnabled` FROM `events`").use { cursor ->
            while (cursor.moveToNext()) {
                eventRows[cursor.getString(0)] = Triple(
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getInt(3),
                )
            }
        }
        assertEquals(4, eventRows.size)
        assertEquals(Triple("Café d'Água", "08:00", 1), eventRows["e1"])
        assertEquals(Triple("Almoço", "12:00", 1), eventRows["e2"])
        assertEquals(Triple("Tarde", "16:00", 0), eventRows["e3"])
        assertEquals(Triple("Sem Meds", "22:00", 1), eventRows["e4"])

        val medicationsByName = mutableMapOf<String, Triple<String, Float, Float>>()
        migratedDb.query("SELECT `id`, `name`, `currentStock`, `lowStockThreshold` FROM `medications`").use { cursor ->
            while (cursor.moveToNext()) {
                medicationsByName[cursor.getString(1)] = Triple(
                    cursor.getString(0),
                    cursor.getFloat(2),
                    cursor.getFloat(3),
                )
            }
        }
        assertEquals(4, medicationsByName.size)
        assertTrue(medicationsByName.containsKey("Aspirina"))
        assertTrue(medicationsByName.containsKey("Vitamina D'Ouro"))
        assertTrue(medicationsByName.containsKey("Dipirona"))
        assertTrue(medicationsByName.containsKey("Paracetamol"))
        medicationsByName.values.forEach { (_, stock, threshold) ->
            assertEquals(0f, stock, 0.001f)
            assertEquals(0f, threshold, 0.001f)
        }

        val aspirinId = medicationsByName.getValue("Aspirina").first
        val links = mutableMapOf<Pair<String, String>, String>()
        migratedDb.query("SELECT `eventId`, `medicationId`, `dosageValue` FROM `event_medications`").use { cursor ->
            while (cursor.moveToNext()) {
                links[cursor.getString(0) to cursor.getString(1)] = cursor.getString(2)
            }
        }
        assertEquals(5, links.size)
        assertEquals("1", links["e1" to aspirinId])
        assertEquals("2", links["e2" to aspirinId])
        migratedDb.close()
    }

    @Test
    fun migrate4To5_preservesEventsMedicationsStockAndInfersPresetTypes() {
        helper.createDatabase(testDbV4, 4).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("e1", "Café", "08:00", 1700000000000L, 1, "🍳"),
            )
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("e2", "Custom", "15:30", 1700000001000L, 1, "⏰"),
            )
            execSQL(
                "INSERT INTO `medications` (`id`, `name`, `dosageValue`, `dosageUnit`, `currentStock`, `lowStockThreshold`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("m1", "Losartana", "1", "💊 comprimido", 30f, 7f),
            )
            execSQL(
                "INSERT INTO `event_medications` (`eventId`, `medicationId`, `dosageValue`, `dosageUnit`) VALUES (?, ?, ?, ?)",
                arrayOf<Any>("e1", "m1", "1", "💊 comprimido"),
            )
            execSQL(
                "INSERT INTO `dose_history` (`id`, `eventId`, `medicationId`, `timestamp`, `amountTaken`, `status`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(1L, "e1", "m1", 1700000002000L, 1f, "TAKEN"),
            )
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(
            testDbV4,
            5,
            true,
            AppDatabaseMigrations.MIGRATION_4_5,
        )

        val typesById = mutableMapOf<String, String>()
        migratedDb.query("SELECT `id`, `type` FROM `events`").use { cursor ->
            while (cursor.moveToNext()) {
                typesById[cursor.getString(0)] = cursor.getString(1)
            }
        }
        assertEquals("BREAKFAST", typesById["e1"])
        assertEquals("OTHER", typesById["e2"])

        migratedDb.query("SELECT `name`, `currentStock`, `lowStockThreshold` FROM `medications` WHERE `id` = 'm1'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Losartana", cursor.getString(0))
            assertEquals(30f, cursor.getFloat(1), 0.001f)
            assertEquals(7f, cursor.getFloat(2), 0.001f)
        }

        migratedDb.query("SELECT COUNT(*) FROM `event_medications` WHERE `eventId` = 'e1' AND `medicationId` = 'm1'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }

        migratedDb.query("SELECT `timestamp`, `status` FROM `dose_history` WHERE `id` = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1700000002000L, cursor.getLong(0))
            assertEquals("TAKEN", cursor.getString(1))
        }
        migratedDb.close()
    }

    @Test
    fun migrate5To6_preservesSchedulesStockAndBackfillsDoseHistory() {
        val scheduledTimestamp = 1700000000000L
        helper.createDatabase(testDbV5, 5).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `type`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("e1", "Noite", "22:00", "SLEEP", 1699999999000L, 1, "🌙"),
            )
            execSQL(
                "INSERT INTO `medications` (`id`, `name`, `dosageValue`, `dosageUnit`, `currentStock`, `lowStockThreshold`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("m1", "Melatonina", "1", "💊 comprimido", 15.5f, 5f),
            )
            execSQL(
                "INSERT INTO `event_medications` (`eventId`, `medicationId`, `dosageValue`, `dosageUnit`) VALUES (?, ?, ?, ?)",
                arrayOf<Any>("e1", "m1", "1", "💊 comprimido"),
            )
            execSQL(
                "INSERT INTO `dose_history` (`id`, `eventId`, `medicationId`, `timestamp`, `amountTaken`, `status`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(1L, "e1", "m1", scheduledTimestamp, 1f, "TAKEN"),
            )
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(
            testDbV5,
            6,
            true,
            AppDatabaseMigrations.MIGRATION_5_6,
        )

        migratedDb.query("SELECT `title`, `time`, `type` FROM `events` WHERE `id` = 'e1'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Noite", cursor.getString(0))
            assertEquals("22:00", cursor.getString(1))
            assertEquals("SLEEP", cursor.getString(2))
        }

        migratedDb.query("SELECT `currentStock`, `lowStockThreshold` FROM `medications` WHERE `id` = 'm1'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(15.5f, cursor.getFloat(0), 0.001f)
            assertEquals(5f, cursor.getFloat(1), 0.001f)
        }

        migratedDb.query("SELECT `eventId`, `medicationId` FROM `event_medications`").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("e1", cursor.getString(0))
            assertEquals("m1", cursor.getString(1))
        }

        migratedDb.query("SELECT `timestamp`, `recordedAt`, `isOverdue` FROM `dose_history` WHERE `id` = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(scheduledTimestamp, cursor.getLong(0))
            assertEquals(scheduledTimestamp, cursor.getLong(1))
            assertEquals(0, cursor.getInt(2))
        }
        migratedDb.close()
    }

    @Test
    fun migrateAll_from3To6_opensCleanlyWithRealAppDatabaseAndDaos() = runBlocking {
        helper.createDatabase(testDb, 3).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `medications`, `isEnabled`, `isTakenToday`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    "e1",
                    "Café da manhã",
                    "08:00",
                    """[{"name":"Omeprazol","dosageValue":"1","dosageUnit":"💊 comprimido"}]""",
                    1,
                    0,
                    "🍳",
                ),
            )
            close()
        }

        val db = Room.databaseBuilder(
            instrumentation.targetContext,
            AppDatabase::class.java,
            testDb,
        )
            .addMigrations(*AppDatabaseMigrations.ALL_MIGRATIONS)
            .build()

        try {
            val events = db.eventDao().getAllEventsWithMedicationsSnapshot()
            val medications = db.medicationDao().getAllMedications().first()

            assertEquals(1, events.size)
            assertEquals("Café da manhã", events[0].event.title)
            assertEquals("08:00", events[0].event.time)
            assertEquals(EventType.BREAKFAST, events[0].event.type)
            assertEquals(1, events[0].medications.size)
            assertEquals("Omeprazol", events[0].medications[0].medication.name)
            assertEquals(1, medications.size)
            assertEquals("Omeprazol", medications[0].name)
        } finally {
            db.close()
        }
    }

    @Test
    fun migrateAll_from4To6_and5To6_preserveStockAndSchedulesThroughRealDaos() = runBlocking {
        // v4 -> v6
        helper.createDatabase(testDbV4, 4).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("e4", "Almoço", "12:00", 1700000000000L, 1, "🍽️"),
            )
            execSQL(
                "INSERT INTO `medications` (`id`, `name`, `dosageValue`, `dosageUnit`, `currentStock`, `lowStockThreshold`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("m4", "Vitamina C", "1", "💊 comprimido", 42f, 10f),
            )
            execSQL(
                "INSERT INTO `event_medications` (`eventId`, `medicationId`, `dosageValue`, `dosageUnit`) VALUES (?, ?, ?, ?)",
                arrayOf<Any>("e4", "m4", "1", "💊 comprimido"),
            )
            close()
        }

        val dbFromV4 = Room.databaseBuilder(
            instrumentation.targetContext,
            AppDatabase::class.java,
            testDbV4,
        )
            .addMigrations(*AppDatabaseMigrations.ALL_MIGRATIONS)
            .build()

        try {
            val events = dbFromV4.eventDao().getAllEventsWithMedicationsSnapshot()
            val meds = dbFromV4.medicationDao().getAllMedications().first()
            assertEquals(1, events.size)
            assertEquals(EventType.LUNCH, events[0].event.type)
            assertEquals(1, meds.size)
            assertEquals(42f, meds[0].currentStock, 0.001f)
            assertEquals(10f, meds[0].lowStockThreshold, 0.001f)
        } finally {
            dbFromV4.close()
        }

        // v5 -> v6
        val historyTime = 1710000000000L
        helper.createDatabase(testDbV5, 5).apply {
            execSQL(
                "INSERT INTO `events` (`id`, `title`, `time`, `type`, `createdAt`, `isEnabled`, `icon`) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("e5", "Jantar", "20:00", "DINNER", 1700000000000L, 1, "🍴"),
            )
            execSQL(
                "INSERT INTO `medications` (`id`, `name`, `dosageValue`, `dosageUnit`, `currentStock`, `lowStockThreshold`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>("m5", "Metformina", "1", "💊 comprimido", 19.5f, 6f),
            )
            execSQL(
                "INSERT INTO `event_medications` (`eventId`, `medicationId`, `dosageValue`, `dosageUnit`) VALUES (?, ?, ?, ?)",
                arrayOf<Any>("e5", "m5", "1", "💊 comprimido"),
            )
            execSQL(
                "INSERT INTO `dose_history` (`id`, `eventId`, `medicationId`, `timestamp`, `amountTaken`, `status`) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(1L, "e5", "m5", historyTime, 1f, "TAKEN"),
            )
            close()
        }

        val dbFromV5 = Room.databaseBuilder(
            instrumentation.targetContext,
            AppDatabase::class.java,
            testDbV5,
        )
            .addMigrations(*AppDatabaseMigrations.ALL_MIGRATIONS)
            .build()

        try {
            val events = dbFromV5.eventDao().getAllEventsWithMedicationsSnapshot()
            val meds = dbFromV5.medicationDao().getAllMedications().first()
            val history = dbFromV5.doseHistoryDao().getAllHistory().first()
            assertEquals(1, events.size)
            assertEquals(EventType.DINNER, events[0].event.type)
            assertEquals(1, meds.size)
            assertEquals(19.5f, meds[0].currentStock, 0.001f)
            assertEquals(6f, meds[0].lowStockThreshold, 0.001f)
            assertEquals(1, history.size)
            assertEquals(historyTime, history[0].recordedAt)
            assertEquals(false, history[0].isOverdue)
        } finally {
            dbFromV5.close()
        }
    }
}
