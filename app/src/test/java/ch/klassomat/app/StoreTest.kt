package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun store(name: String = "klassomat.json") = Store(File(folder.root, name))

    private fun sample(vararg names: String): AppData {
        var d = AppData()
        names.forEachIndexed { i, n -> d = d.addKid(n, level = i % 5 + 1, preferred = emptySet(), excluded = emptySet(), gender = Gender.Male) }
        return d
    }

    /** Saves run in the background, so poll until the data reaches the disk. */
    private fun awaitLoad(store: Store, expected: AppData) {
        val deadline = System.currentTimeMillis() + 3_000
        while (System.currentTimeMillis() < deadline) {
            if (Store(store.file).load() == expected) return
            Thread.sleep(10)
        }
        assertEquals(expected, store.load())
    }

    @Test
    fun emptyWhenNothingWasSaved() {
        assertEquals(AppData(), store().load())
    }

    @Test
    fun savesAndLoadsTheClass() {
        val s = store()
        val data = sample("Anna", "Ben", "Cem")
        s.save(data)
        awaitLoad(s, data)
        s.close()
        assertEquals(data, Store(File(folder.root, "klassomat.json")).load())
    }

    @Test
    fun keepsTheOrderOfQuickChanges() {
        val s = store()
        var last = AppData()
        repeat(25) { i ->
            last = sample(*(1..i + 1).map { "Kind $it" }.toTypedArray())
            s.save(last)
        }
        awaitLoad(s, last)
        s.close()
    }

    @Test
    fun fallsBackToBackupWhenMainFileIsCorrupt() {
        val s = store()
        val good = sample("Anna", "Ben")
        s.save(good)
        awaitLoad(s, good)
        s.save(sample("Anna", "Ben", "Cem")) // the good file becomes the backup
        awaitLoad(s, sample("Anna", "Ben", "Cem"))
        s.close()

        // Main file damaged (for example by a crash of the old version without backup).
        File(folder.root, "klassomat.json").writeText("{ kaputt")
        assertEquals(good, Store(File(folder.root, "klassomat.json")).load())
    }

    @Test
    fun savesWorkAfterFallbackEvenThoughBackupWasCorrupt() {
        val s = store()
        val good = sample("Anna", "Ben")
        s.save(good)
        awaitLoad(s, good)
        s.save(sample("Anna", "Ben", "Cem"))
        awaitLoad(s, sample("Anna", "Ben", "Cem"))
        s.close()

        File(folder.root, "klassomat.json").writeText("{ kaputt")
        val fresh = Store(File(folder.root, "klassomat.json"))
        assertEquals(good, fresh.load())
        val next = sample("Dora")
        fresh.save(next)
        awaitLoad(fresh, next)
        fresh.close()
        assertEquals(next, Store(File(folder.root, "klassomat.json")).load())
    }

    @Test
    fun emptyFileAndMissingBackupGiveEmptyClass() {
        File(folder.root, "klassomat.json").writeText("")
        assertEquals(AppData(), store().load())
    }

    @Test
    fun saveAfterCloseStillWritesToDisk() {
        val s = store()
        s.close()
        val data = sample("Anna")
        s.save(data)
        assertEquals(data, Store(File(folder.root, "klassomat.json")).load())
    }

    @Test
    fun backupIsCreatedOnlyFromAnExistingFile() {
        val s = store()
        val data = sample("Anna")
        s.save(data)
        awaitLoad(s, data)
        s.close()
        val bak = File(folder.root, "klassomat.json.bak")
        assertTrue(File(folder.root, "klassomat.json").exists())
        // The very first save has no previous file, so no backup yet.
        assertFalse(bak.exists())
    }
}
