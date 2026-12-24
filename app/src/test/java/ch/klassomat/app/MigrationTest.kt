package ch.klassomat.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class MigrationTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun file() = File(folder.root, "klassomat.json")

    /** Old format (version 1): no version field, kids at the root. */
    private fun legacyV1() = """{"kids":[{"id":1,"name":"Anna","level":4,"gender":"Female","lastPicked":0,"preferred":[2],"excluded":[]},{"id":2,"name":"Ben","level":2,"gender":"Male"}],"nextId":3,"groupSize":3,"useStrength":true,"genderMode":"Mixed","timeList":true,"fairDraw":true}"""

    @Test
    fun newDataIsWrittenWithVersionTwo() {
        val s = Store(file())
        s.save(AppData())
        s.close()
        assertEquals(DATA_VERSION, dataVersionOf(file().readText()))
        assertEquals(2, JSONObject(file().readText()).getInt("version"))
    }

    @Test
    fun oldFileIsMigratedAndKeepsItsOriginalBytes() {
        file().writeText(legacyV1())
        val data = Store(file()).load()
        assertEquals(listOf("Anna", "Ben"), data.kids.map { it.name })
        assertEquals(4, data.kids[0].level)
        assertEquals(Gender.Female, data.kids[0].gender)
        assertEquals(setOf(2), data.kids[0].preferred)
        // Main file now has version 2 and the same data.
        assertEquals(2, dataVersionOf(file().readText()))
        assertEquals(data, appDataFromJson(file().readText()))
        // Original bytes are kept once.
        assertEquals(legacyV1(), File(folder.root, "klassomat.json.v0.bak").readText())
        assertFalse(File(folder.root, "klassomat.json.bak").exists())
    }

    @Test
    fun migrationIsRepeatableWithoutChanges() {
        file().writeText(legacyV1())
        val first = Store(file()).load()
        val migrated = file().readText()
        val keep = File(folder.root, "klassomat.json.v0.bak")
        val kept = keep.readText()
        // Loading again changes nothing, not the main file and not the kept original.
        assertEquals(first, Store(file()).load())
        assertEquals(migrated, file().readText())
        assertEquals(kept, keep.readText())
        // Even after deleting the kept original, loading the migrated file does not migrate again.
        keep.delete()
        assertEquals(first, Store(file()).load())
        assertFalse(keep.exists())
    }

    @Test
    fun oldBackupIsMigratedWhenMainFileIsCorrupt() {
        file().writeText("{ kaputt")
        val bak = File(folder.root, "klassomat.json.bak")
        bak.writeText(legacyV1())
        val data = Store(file()).load()
        assertEquals(listOf("Anna", "Ben"), data.kids.map { it.name })
        assertEquals(legacyV1(), bak.readText())
        assertEquals(legacyV1(), File(folder.root, "klassomat.json.v0.bak").readText())
        assertEquals(data, appDataFromJson(file().readText()))
    }

    @Test
    fun readingDamagedDataKeepsTheFileForTheNextTry() {
        // Valid JSON, but no usable content: load gives an empty class and writes nothing.
        file().writeText("{ kaputt")
        assertEquals(AppData(), Store(file()).load())
        assertEquals("{ kaputt", file().readText())
        assertFalse(File(folder.root, "klassomat.json.v0.bak").exists())
    }

    @Test
    fun unknownNewerVersionIsNotDowngraded() {
        val newer = AppData().toJson().replace("\"version\":2", "\"version\":99")
        file().writeText(newer)
        val data = Store(file()).load()
        assertNotNull(data)
        // A newer version is read like the current one and left as it is.
        assertEquals(newer, file().readText())
        assertFalse(File(folder.root, "klassomat.json.v99.bak").exists())
        assertTrue(dataVersionOf(newer) == 99)
    }
}
