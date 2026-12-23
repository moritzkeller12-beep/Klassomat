package ch.klassomat.app

import java.io.File

/**
 * Persistent storage of [AppData] in one JSON file.
 *
 * - Saving runs on one background thread; quick changes keep their order. `save` after `close`
 *   writes synchronously, so no work is lost.
 * - Before a new main file replaces an existing one, the old main file becomes `<name>.bak`.
 * - `load` falls back to the backup when the main file is unreadable.
 * - Files with an old format version (no `version` field, or version < [DATA_VERSION]) are
 *   migrated on load: the original bytes are kept once in `<name>.v<old>.bak`, then the migrated
 *   data is written to the main file. A failed migration leaves the main file untouched, so the
 *   migration can run again. Loading a migrated file changes nothing.
 */
class Store(val file: File) {

    private val lock = Object()
    private var worker: Thread? = null
    private var pending: String? = null
    private var closed = false

    private val backup get() = File(file.parentFile, file.name + ".bak")

    fun load(): AppData {
        // A running save of an older state must not replace the loaded result later.
        val main = readFile(file)
        val mainVersion = main?.let { dataVersionOf(it) }
        if (main != null && mainVersion != null) {
            val data = appDataFromJson(main) ?: return loadFromBackup()
            if (mainVersion < DATA_VERSION) migrate(main, mainVersion, data)
            return data
        }
        return loadFromBackup()
    }

    /** Reads the backup. An old backup is migrated into the main file; the backup itself is kept. */
    private fun loadFromBackup(): AppData {
        val bak = readFile(backup) ?: return AppData()
        val version = dataVersionOf(bak) ?: return AppData()
        val data = appDataFromJson(bak) ?: return AppData()
        if (version < DATA_VERSION) migrate(bak, version, data)
        return data
    }

    /** Keeps the old bytes once and writes the migrated data. Any error leaves the source as it was. */
    private fun migrate(legacyText: String, legacyVersion: Int, data: AppData) {
        val migrated = data.toJson()
        if (appDataFromJson(migrated) == null) return
        val keep = File(file.parentFile, file.name + ".v$legacyVersion.bak")
        try {
            if (!keep.exists()) writeAtomic(keep, legacyText)
            writeAtomic(file, migrated)
        } catch (_: Exception) {
            // Keep the legacy file and try again on the next load.
        }
    }

    /** Queues [data] for saving. Returns at once; only the newest queued state is written. */
    fun save(data: AppData) {
        val text = data.toJson()
        synchronized(lock) {
            pending = text
            if (closed) {
                writeNow(text)
                return
            }
            if (worker == null) {
                worker = Thread({ drain() }, "klassomat-store").apply { isDaemon = true; start() }
            }
            lock.notifyAll()
        }
    }

    private fun drain() {
        while (true) {
            val text: String
            synchronized(lock) {
                while (pending == null && !closed) lock.wait()
                val next = pending
                if (next == null) { worker = null; lock.notifyAll(); return }
                pending = null
                text = next
            }
            writeNow(text)
        }
    }

    /** Stops the worker after it finishes the queued state. Later saves write synchronously. */
    fun close() {
        synchronized(lock) {
            closed = true
            lock.notifyAll()
            // Wait until the worker has written the queued state.
            while (worker != null && worker != Thread.currentThread()) lock.wait()
        }
    }

    private fun writeNow(text: String) {
        synchronized(lock) {
            try {
                // Only a readable main file replaces the backup; a corrupt main file must not
                // destroy a good backup.
                val old = readFile(file)
                if (old != null && dataVersionOf(old) != null) writeAtomic(backup, old)
                writeAtomic(file, text)
            } catch (_: Exception) {
                // Disk full or no permission: the app keeps working in memory.
            }
        }
    }

    private fun readFile(f: File): String? = try {
        if (f.isFile) f.readText() else null
    } catch (_: Exception) {
        null
    }

    /** Writes [text] to a temporary file, syncs it and replaces [target] in one step. */
    private fun writeAtomic(target: File, text: String) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(target)) {
            target.delete()
            if (!tmp.renameTo(target)) { tmp.delete(); error("rename failed") }
        }
    }
}
