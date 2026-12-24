package ch.klassomat.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.io.File

/** Which settings sections are open. Survives tab switches and rotation; nothing is saved. */
class SettingsSession {
    var open by mutableStateOf<Set<String>>(emptySet())
        private set
    fun isOpen(key: String): Boolean = key in open
    fun toggle(key: String) {
        open = if (key in open) open - key else open + key
    }
}

/**
 * View model of the session. Owns the class data (saved through [Store]) and the session states
 * of the four tabs. Lives across rotation and tab switches.
 */
class AppModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(File(app.filesDir, "klassomat.json"))

    var data by mutableStateOf(store.load())
        private set

    val group = GroupSession()
    val draw = DrawSession()
    val time = TimeSession()
    val settings = SettingsSession()
    val random = RandomSession()

    /** Whether the attendance card (Kinder) is open. Shared by Gruppen and Zeit. */
    var attendanceOpen by mutableStateOf(false)
        private set

    /** Applies [edit]; saves in the background and clears groups unless [clearGroups] is false. */
    private fun change(clearGroups: Boolean = true, edit: (AppData) -> AppData) {
        val next = edit(data)
        if (next == data) return
        data = next
        if (clearGroups) group.clear()
        store.save(next)
    }

    override fun onCleared() {
        store.close()
    }

    // --- Kinder ---
    fun addKid(name: String, level: Int, gender: Gender, preferred: Set<Int>, excluded: Set<Int>) {
        change { it.addKid(name, level, preferred, excluded, gender) }
    }

    fun addKids(entries: List<NewKid>) {
        if (entries.none { it.name.isNotBlank() }) return
        change { it.addKids(entries) }
    }

    fun importClass(name: String, entries: List<NewKid>) {
        if (entries.none { it.name.isNotBlank() }) return
        change { it.importClass(name, entries) }
        draw.reset()
        time.resetAll()
    }

    fun updateKid(id: Int, name: String, level: Int, gender: Gender, preferred: Set<Int>, excluded: Set<Int>) {
        change { it.updateKid(id, name, level, preferred, excluded, gender) }
    }

    fun removeKid(id: Int) {
        change { it.removeKid(id) }
        forgetKid(id)
    }

    fun moveKid(fromId: Int, toId: Int) {
        change(clearGroups = false) { it.moveKid(fromId, toId) }
    }

    fun setGroupSize(size: Int) {
        change { it.withGroupSize(size) }
    }

    fun setGroupCount(count: Int) {
        change { it.withGroupCount(count) }
    }

    /** Switches between «Kinder pro Gruppe» ([byCount] = false) and «Anzahl Gruppen» (true). */
    fun setGroupByCount(byCount: Boolean) {
        change { d ->
            // Start the count mode with the number of groups the current group size would give.
            if (byCount && !d.groupByCount) {
                d.withGroupCount(Grouper.sizesFor(d.presentKids, GroupRule.BySize(d.effectiveGroupSize), d.genderMode).size)
                    .withGroupByCount(true)
            } else {
                d.withGroupByCount(byCount)
            }
        }
    }

    fun setUseStrength(value: Boolean) {
        change { it.copy(useStrength = value) }
    }

    fun setFairDraw(value: Boolean) {
        // The fair draw does not change the grouping, so a shown result stays.
        change(clearGroups = false) { it.copy(fairDraw = value) }
    }

    fun setGenderMode(mode: GenderMode) {
        change { it.copy(genderMode = mode) }
    }

    // --- Anwesenheit ---
    fun togglePresent(id: Int) = setPresent(id, present = id in data.absent)

    fun setPresent(id: Int, present: Boolean) {
        if ((id !in data.absent) == present) return
        change { it.withPresent(id, present) }
        if (!present) forgetKid(id)
    }

    fun allPresent() {
        change { it.allPresent() }
    }

    fun toggleAttendance() {
        attendanceOpen = !attendanceOpen
    }

    private fun forgetKid(id: Int) {
        time.reset(id)
        draw.forget(id)
    }

    // --- Klassen ---
    fun selectClass(id: Int) {
        if (id == data.activeClassId || data.classes.none { it.id == id }) return
        change { it.selectClass(id) }
        draw.reset()
        time.resetAll()
    }

    fun addClass(name: String) {
        change { it.addClass(name) }
        draw.reset()
        time.resetAll()
    }

    fun renameClass(id: Int, name: String) {
        change(clearGroups = false) { it.renameClass(id, name) }
    }

    fun removeClass(id: Int) {
        if (data.classes.size <= 1 || data.classes.none { it.id == id }) return
        change { it.removeClass(id) }
        draw.reset()
        time.resetAll()
    }

    fun replaceAll(next: AppData) {
        if (next == data) return
        data = next
        group.clear()
        draw.reset()
        time.resetAll()
        random.wheel.clear()
        store.save(next)
    }

    // --- Darstellung ---
    fun setTheme(mode: ThemeMode) {
        change(clearGroups = false) { it.copy(theme = mode) }
    }

    fun setAccent(key: String) {
        change(clearGroups = false) { it.copy(accent = key) }
    }

    fun setTimeList(value: Boolean) {
        change(clearGroups = false) { it.copy(timeList = value) }
    }

    // --- Gruppen ---
    fun selectGroupsTab(tab: Int) = group.selectTab(tab)

    fun buildGroups(): Boolean =
        group.build(data.presentKids, data.groupRule, data.useStrength, data.genderMode, puzzle = group.puzzle)

    fun setGroupPuzzle(on: Boolean): Boolean = group.setPuzzle(on)
    fun adjustGroups() = group.adjust()
    fun finishShuffle() = group.finishShuffle()
    fun shuffleOrder() = group.shuffleOrder(data.presentKids)
    fun clearOrder() = group.clearOrder()

    // --- Zufallsauswahl ---
    fun drawKid() = draw.start(data.presentKids)

    fun finishDraw() {
        val id = draw.finish(data.presentKids, data.fairDraw)
        val next = data.afterDraw(id, data.fairDraw)
        if (next != data) change(clearGroups = false) { next }
    }

    fun resetDraw() {
        val hadDrawn = draw.drawnIds.isNotEmpty()
        draw.reset()
        val next = data.afterDrawReset(hadDrawn, data.fairDraw)
        if (next != data) change(clearGroups = false) { next }
    }

    // --- Zufall ---
    private fun changeWheel(edit: (List<WheelField>) -> List<WheelField>) {
        change(clearGroups = false) { it.copy(wheel = edit(it.wheel)) }
        random.wheel.clear()
    }

    fun addWheelField(field: WheelField) = changeWheel { it + field }

    fun updateWheelField(index: Int, field: WheelField) {
        if (index !in data.wheel.indices) return
        changeWheel { list -> list.mapIndexed { i, f -> if (i == index) field else f } }
    }

    fun removeWheelField(index: Int) {
        if (data.wheel.size <= 2 || index !in data.wheel.indices) return
        changeWheel { list -> list.filterIndexed { i, _ -> i != index } }
    }

    fun moveWheelField(index: Int, by: Int) {
        val to = index + by
        if (index !in data.wheel.indices || to !in data.wheel.indices) return
        changeWheel { list -> list.toMutableList().apply { add(to, removeAt(index)) } }
    }

    // --- Zeit ---
    fun timer(id: Int): Stopwatch = time.timer(id)
    fun toggleTimer(id: Int) = time.toggle(id)
    fun lap(id: Int) = time.lap(id)
    fun resetTimer(id: Int) = time.reset(id)
    fun startAll() = time.startAll(data.presentKids.map { it.id })
    fun stopAll() = time.stopAll()
    fun continueAll() = time.continueAll(data.presentKids.map { it.id })
    fun resetAll() = time.resetAll()
}
