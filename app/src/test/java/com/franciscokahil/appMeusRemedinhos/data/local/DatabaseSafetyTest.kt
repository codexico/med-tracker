package com.franciscokahil.appMeusRemedinhos.data.local

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.ArrayDeque

class DatabaseSafetyTest {

    private data class ParsedDatabaseAnnotation(
        val version: Int,
        val exportSchema: Boolean,
        val autoMigrations: List<Pair<Int, Int>>,
    )

    private val schemaDirectory: File by lazy {
        val packageDir = "com.franciscokahil.appMeusRemedinhos.data.local.AppDatabase"
        val moduleRelative = File("schemas/$packageDir")
        if (moduleRelative.exists()) moduleRelative else File("app/schemas/$packageDir")
    }

    private val appDatabaseSourceFile: File by lazy {
        val relativePath = "src/main/java/com/franciscokahil/appMeusRemedinhos/data/local/AppDatabase.kt"
        val moduleRelative = File(relativePath)
        if (moduleRelative.exists()) moduleRelative else File("app/$relativePath")
    }

    private val appDatabaseCode: String by lazy {
        assertTrue("Could not find AppDatabase.kt at ${appDatabaseSourceFile.path}", appDatabaseSourceFile.exists())
        stripComments(appDatabaseSourceFile.readText())
    }

    // Room's @Database annotation has BINARY retention, so parse the declaration from source.
    private val databaseAnnotation: ParsedDatabaseAnnotation by lazy {
        val blockMatch = Regex("""@Database\s*\(([\s\S]*?)\)\s*(?:@|abstract\s+class)""")
            .find(appDatabaseCode)
        assertNotNull("AppDatabase must be annotated with @Database(...)", blockMatch)
        val body = blockMatch!!.groupValues[1]

        val versionMatch = Regex("""\bversion\s*=\s*(\d+)""").find(body)
        assertNotNull("@Database must declare an explicit integer version.", versionMatch)

        val exportSchemaMatch = Regex("""\bexportSchema\s*=\s*(true|false)""").find(body)
        assertNotNull("@Database must declare exportSchema explicitly.", exportSchemaMatch)

        val autoMigrations = Regex("""AutoMigration\s*\(\s*(?:from\s*=\s*)?(\d+)\s*,\s*(?:to\s*=\s*)?(\d+)""")
            .findAll(body)
            .map { it.groupValues[1].toInt() to it.groupValues[2].toInt() }
            .toList()

        ParsedDatabaseAnnotation(
            version = versionMatch!!.groupValues[1].toInt(),
            exportSchema = exportSchemaMatch!!.groupValues[1].toBoolean(),
            autoMigrations = autoMigrations,
        )
    }

    private val lockedSchemaHashes = mapOf(
        3 to "30000000000000000000000000000003",
        4 to "40000000000000000000000000000004",
        5 to "50000000000000000000000000000005",
        6 to "977101ca28814ce676d032f8019627a4",
    )

    @Test
    fun `database must export schema`() {
        assertTrue(
            "AppDatabase must keep exportSchema = true so schema changes are tracked and testable.",
            databaseAnnotation.exportSchema,
        )
    }

    @Test
    fun `database must not use destructive migration fallback`() {
        assertFalse(
            "AppDatabase must never call fallbackToDestructiveMigration because it wipes user schedules and stock.",
            appDatabaseCode.contains("fallbackToDestructiveMigration"),
        )
        assertTrue(
            "AppDatabase must register explicit migrations via .addMigrations(...).",
            appDatabaseCode.contains(".addMigrations("),
        )
    }

    @Test
    fun `every shipped database version must have a migration path to current version`() {
        val currentVersion = databaseAnnotation.version
        val adjacency = mutableMapOf<Int, MutableSet<Int>>()

        AppDatabaseMigrations.ALL_MIGRATIONS.forEach { migration ->
            adjacency.getOrPut(migration.startVersion) { mutableSetOf() }.add(migration.endVersion)
        }
        databaseAnnotation.autoMigrations.forEach { (from, to) ->
            adjacency.getOrPut(from) { mutableSetOf() }.add(to)
        }

        for (startVersion in AppDatabaseMigrations.MIN_SUPPORTED_VERSION until currentVersion) {
            assertTrue(
                "Missing migration path from DB version $startVersion to $currentVersion.",
                canReach(adjacency, startVersion, currentVersion),
            )
        }
    }

    @Test
    fun `every database version must have an exported schema file`() {
        val currentVersion = databaseAnnotation.version
        for (version in AppDatabaseMigrations.MIN_SUPPORTED_VERSION..currentVersion) {
            val schemaFile = File(schemaDirectory, "$version.json")
            assertTrue(
                "Missing exported Room schema file: ${schemaFile.path}",
                schemaFile.exists(),
            )
        }
    }

    @Test
    fun `shipped schema identity hashes must remain immutable`() {
        lockedSchemaHashes.forEach { (version, expectedHash) ->
            val schemaFile = File(schemaDirectory, "$version.json")
            assertTrue("Missing schema file for version $version: ${schemaFile.path}", schemaFile.exists())
            val root = Json.parseToJsonElement(schemaFile.readText()).jsonObject
            val actualHash = root["database"]!!.jsonObject["identityHash"]!!.jsonPrimitive.content
            assertEquals(
                "Schema identityHash changed for shipped DB version $version. Bump @Database(version) and add a non-destructive Migration instead of modifying a shipped schema.",
                expectedHash,
                actualHash,
            )
        }
    }

    @Test
    fun `EventTypeConverter handles all enum values and unknown values safely`() {
        val converter = EventTypeConverter()
        EventType.entries.forEach { type ->
            val serialized = converter.fromEventType(type)
            assertEquals(type, converter.toEventType(serialized))
        }
        assertEquals(EventType.OTHER, converter.toEventType("NON_EXISTENT_TYPE"))
    }

    private fun canReach(adjacency: Map<Int, Set<Int>>, start: Int, target: Int): Boolean {
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<Int>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == target) return true
            adjacency[current].orEmpty().forEach { next ->
                if (visited.add(next)) {
                    queue.add(next)
                }
            }
        }
        return false
    }

    private fun stripComments(source: String): String {
        val withoutBlockComments = source.replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
        return withoutBlockComments.replace(Regex("//.*"), "")
    }
}
