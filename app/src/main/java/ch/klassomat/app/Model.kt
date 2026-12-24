package ch.klassomat.app

import org.json.JSONArray
import org.json.JSONObject

/** Version of the stored JSON format written by this implementation. */
const val DATA_VERSION = 2

const val MAX_LEVEL = 5
val LEVEL_LABELS = listOf("Sehr wenig", "Wenig", "Mittel", "Stark", "Sehr stark")

/** J = Junge, M = Mädchen. */
enum class Gender(val label: String, val short: String) { Male("Junge (J)", "J"), Female("Mädchen (M)", "M") }

data class NewKid(val name: String = "", val gender: Gender = Gender.Male, val level: Int = 3)

/** How the group setup is chosen: kids per group or a fixed number of groups. */
sealed interface GroupRule {
    data class BySize(val size: Int) : GroupRule
    data class ByCount(val count: Int) : GroupRule
}

enum class GenderMode(val label: String, val hint: String) {
    Separate("Getrennt", "Jungen und Mädchen kommen in getrennte Gruppen."),
    Random("Zufall", "Das Geschlecht wird nicht berücksichtigt."),
    Mixed("Gemischt", "Jede Gruppe wird möglichst gleichmässig mit Jungen und Mädchen besetzt."),
}

enum class ThemeMode(val label: String) { System("System"), Light("Hell"), Dark("Dunkel") }

/** One accent colour of the app. */
class Accent(val key: String, val label: String)

val Accents = listOf(
    Accent("blau", "Blau"), Accent("indigo", "Indigo"), Accent("violett", "Violett"), Accent("rose", "Rosé"),
    Accent("orange", "Orange"), Accent("gruen", "Grün"), Accent("petrol", "Petrol"), Accent("graphit", "Graphit"),
)

fun genderByKey(key: String): Gender = Gender.entries.firstOrNull { it.name == key } ?: Gender.Male
fun genderModeByKey(key: String): GenderMode = GenderMode.entries.firstOrNull { it.name == key } ?: GenderMode.Random
fun themeModeByKey(key: String): ThemeMode = ThemeMode.entries.firstOrNull { it.name == key } ?: ThemeMode.System

/** A kid with strength level, grouping rules and fair-draw history. Partner/exclusion links are symmetric. */
data class Kid(
    val id: Int,
    val name: String,
    val level: Int = 3,
    val preferred: Set<Int> = emptySet(),
    val excluded: Set<Int> = emptySet(),
    val gender: Gender = Gender.Male,
    val lastPicked: Int = 0,
)

/** One field of the wheel: optional label, optional symbol, colour index. */
data class WheelField(val label: String, val symbol: String = "", val color: Int = 0)

const val WHEEL_COLOR_COUNT = 8

val DEFAULT_WHEEL = listOf(
    WheelField("Rot", color = 0), WheelField("Blau", color = 1),
    WheelField("Grün", color = 2), WheelField("Gelb", color = 3),
)

data class SchoolClass(
    val id: Int,
    val name: String,
    val kids: List<Kid> = emptyList(),
    val nextId: Int = 1,
    val absent: Set<Int> = emptySet(),
    val drawRound: Int = 1,
)

/** All persistent app data: classes and shared settings. */
data class AppData(
    val classes: List<SchoolClass> = listOf(SchoolClass(1, "Klasse 1")),
    val activeClassId: Int = 1,
    val groupSize: Int = 3,
    /** True: the setup picks the number of groups ([groupCount]); false: kids per group ([groupSize]). */
    val groupByCount: Boolean = false,
    val groupCount: Int = 4,
    val useStrength: Boolean = true,
    val fairDraw: Boolean = true,
    val genderMode: GenderMode = GenderMode.Random,
    val theme: ThemeMode = ThemeMode.System,
    val accent: String = Accents.first().key,
    val timeList: Boolean = false,
    val wheel: List<WheelField> = DEFAULT_WHEEL,
) {
    val activeClass: SchoolClass get() = classes.firstOrNull { it.id == activeClassId } ?: classes.first()
    val kids: List<Kid> get() = activeClass.kids
    val nextId: Int get() = activeClass.nextId
    val absent: Set<Int> get() = activeClass.absent
    val presentKids: List<Kid> get() = kids.filter { it.id !in absent }
}

private fun AppData.withActive(change: (SchoolClass) -> SchoolClass): AppData {
    val active = activeClass
    return copy(classes = classes.map { if (it.id == active.id) change(it) else it }, activeClassId = active.id)
}

/** Mirrors the links of [kid] onto the other kids of the same class. */
private fun List<Kid>.withKidLinks(kid: Kid): List<Kid> = map { k ->
    if (k.id == kid.id) kid else {
        val preferred = if (k.id in kid.preferred) k.preferred + kid.id else k.preferred - kid.id
        val excluded = if (k.id in kid.excluded) k.excluded + kid.id else k.excluded - kid.id
        if (preferred == k.preferred && excluded == k.excluded) k else k.copy(preferred = preferred, excluded = excluded)
    }
}

private fun SchoolClass.cleanLinks(id: Int, preferred: Set<Int>, excluded: Set<Int>): Kid {
    val ids = kids.mapTo(HashSet()) { it.id }
    val excl = (excluded intersect ids) - id
    return Kid(id, "", 3, (preferred intersect ids) - excl - id, excl)
}

fun AppData.addKid(name: String, level: Int, preferred: Set<Int>, excluded: Set<Int>, gender: Gender = Gender.Male): AppData =
    withActive { c ->
        val ids = c.kids.mapTo(HashSet()) { it.id }
        val excl = excluded intersect ids
        val kid = Kid(c.nextId, name.trim(), level.coerceIn(1, MAX_LEVEL), preferred intersect ids - excl, excl, gender)
        c.copy(kids = (c.kids + kid).withKidLinks(kid), nextId = c.nextId + 1)
    }

fun AppData.addKids(entries: List<NewKid>): AppData {
    var d = this
    for (e in entries) if (e.name.isNotBlank()) d = d.addKid(e.name, e.level, emptySet(), emptySet(), e.gender)
    return d
}

fun AppData.updateKid(id: Int, name: String, level: Int, preferred: Set<Int>, excluded: Set<Int>, gender: Gender = Gender.Male): AppData =
    withActive { c ->
        val ids = c.kids.asSequence().map { it.id }.filter { it != id }.toHashSet()
        val excl = excluded intersect ids
        val kid = Kid(id, name.trim(), level.coerceIn(1, MAX_LEVEL), preferred intersect ids - excl, excl, gender)
        c.copy(kids = c.kids.map { if (it.id == kid.id) kid else it }.withKidLinks(kid))
    }

fun AppData.removeKid(id: Int): AppData = withActive { c ->
    c.copy(
        kids = c.kids.filter { it.id != id }.map { it.copy(preferred = it.preferred - id, excluded = it.excluded - id) },
        absent = c.absent - id,
    )
}

/** Moves kid [fromId] to the place of kid [toId]; all other kids keep their order. */
fun AppData.moveKid(fromId: Int, toId: Int): AppData = withActive { c ->
    val from = c.kids.indexOfFirst { it.id == fromId }
    val to = c.kids.indexOfFirst { it.id == toId }
    if (from < 0 || to < 0 || from == to) c else {
        val list = c.kids.toMutableList()
        list.add(to, list.removeAt(from))
        c.copy(kids = list)
    }
}

private fun AppData.clampedGroupSize(size: Int): Int = size.coerceIn(2, maxOf(2, presentKids.size))

fun AppData.withGroupSize(size: Int): AppData = copy(groupSize = clampedGroupSize(size))

/** The stored group size, limited to the kids who are present (for example after marking kids absent). */
val AppData.effectiveGroupSize: Int get() = clampedGroupSize(groupSize)

private fun AppData.clampedGroupCount(count: Int): Int = count.coerceIn(1, maxOf(1, presentKids.size))

fun AppData.withGroupCount(count: Int): AppData = copy(groupCount = clampedGroupCount(count))

fun AppData.withGroupByCount(byCount: Boolean): AppData = copy(groupByCount = byCount)

/** The stored number of groups, limited to the kids who are present (for example after marking kids absent). */
val AppData.effectiveGroupCount: Int get() = clampedGroupCount(groupCount)

/** The active grouping rule: either the effective group size or the effective number of groups. */
val AppData.groupRule: GroupRule
    get() = if (groupByCount) GroupRule.ByCount(effectiveGroupCount) else GroupRule.BySize(effectiveGroupSize)

fun AppData.withPresent(id: Int, present: Boolean): AppData = withActive { c ->
    c.copy(absent = if (present) c.absent - id else c.absent + id)
}

fun AppData.allPresent(): AppData = withActive { it.copy(absent = emptySet()) }

fun AppData.withPicked(id: Int): AppData = withActive { c ->
    if (c.kids.none { it.id == id }) c
    else c.copy(kids = c.kids.map { if (it.id == id) it.copy(lastPicked = maxOf(1, c.drawRound)) else it })
}

fun AppData.nextDrawRound(): AppData = withActive { it.copy(drawRound = maxOf(1, it.drawRound) + 1) }

fun AppData.afterDraw(id: Int?, fair: Boolean): AppData = if (id != null && fair) withPicked(id) else this
fun AppData.afterDrawReset(hadDrawn: Boolean, fair: Boolean): AppData = if (hadDrawn && fair) nextDrawRound() else this

// --- Classes ---

fun AppData.addClass(name: String): AppData {
    val id = (classes.maxOfOrNull { it.id } ?: 0) + 1
    val label = name.trim().ifEmpty { "Klasse $id" }
    return copy(classes = classes + SchoolClass(id, label), activeClassId = id)
}

/** Creates a class named after [name]; a taken name gets a counting suffix ("3b 2", "3b 3", ...). */
fun AppData.importClass(name: String, entries: List<NewKid>): AppData {
    val base = name.trim().take(40)
    val label = if (base.isEmpty()) "" else {
        var candidate = base
        var n = 2
        while (classes.any { it.name.equals(candidate, ignoreCase = true) }) candidate = "$base ${n++}"
        candidate
    }
    return addClass(label).addKids(entries)
}

fun AppData.renameClass(id: Int, name: String): AppData {
    val label = name.trim()
    if (label.isEmpty() || classes.none { it.id == id }) return this
    return copy(classes = classes.map { if (it.id == id) it.copy(name = label) else it })
}

/** Removes a class; the last remaining class stays. */
fun AppData.removeClass(id: Int): AppData {
    if (classes.size <= 1 || classes.none { it.id == id }) return this
    val remaining = classes.filter { it.id != id }
    return copy(classes = remaining, activeClassId = if (activeClassId == id) remaining.first().id else activeClassId)
}

fun AppData.selectClass(id: Int): AppData =
    if (id != activeClassId && classes.any { it.id == id }) copy(activeClassId = id) else this

/** Formats milliseconds as mm:ss.cc (or h:mm:ss.cc from one hour on). */
fun formatTime(ms: Long): String {
    val total = ms.coerceAtLeast(0L)
    val hours = total / 3_600_000
    val minutes = (total / 60_000) % 60
    val seconds = (total / 1_000) % 60
    val hundreds = (total % 1_000) / 10
    val sb = StringBuilder()
    if (hours > 0) sb.append(hours).append(':')
    if (minutes < 10) sb.append('0')
    sb.append(minutes).append(':')
    if (seconds < 10) sb.append('0')
    sb.append(seconds).append('.')
    if (hundreds < 10) sb.append('0')
    sb.append(hundreds)
    return sb.toString()
}

// --- JSON (format version 2, reads version 0/1 files) ---

/** Version stored in [text], or null when [text] is not valid JSON. Missing version means an old file (0). */
fun dataVersionOf(text: String): Int? = try {
    JSONObject(text).optInt("version", 0)
} catch (_: Exception) {
    null
}

private fun idsFrom(o: JSONObject, key: String): Set<Int> {
    val a = o.optJSONArray(key) ?: return emptySet()
    return (0 until a.length()).mapTo(HashSet()) { a.getInt(it) }
}

private fun idsToJson(ids: Set<Int>): JSONArray = JSONArray().apply { ids.sorted().forEach { put(it) } }

private fun kidsToJson(kids: List<Kid>): JSONArray = JSONArray().apply {
    kids.forEach { k ->
        put(JSONObject().apply {
            put("id", k.id); put("name", k.name); put("level", k.level); put("gender", k.gender.name)
            put("lastPicked", k.lastPicked); put("preferred", idsToJson(k.preferred)); put("excluded", idsToJson(k.excluded))
        })
    }
}

/** Reads kids and drops unusable links (unknown ids, self links, partner that is also excluded). */
private fun kidsFromJson(array: JSONArray): List<Kid> {
    val kids = ArrayList<Kid>()
    for (i in 0 until array.length()) {
        val o = array.getJSONObject(i)
        kids += Kid(
            id = o.getInt("id"), name = o.getString("name"),
            level = o.optInt("level", 3).coerceIn(1, MAX_LEVEL),
            preferred = idsFrom(o, "preferred"), excluded = idsFrom(o, "excluded"),
            gender = genderByKey(o.optString("gender", "")),
            lastPicked = o.optInt("lastPicked", 0).coerceAtLeast(0),
        )
    }
    val kidIds = kids.mapTo(HashSet()) { it.id }
    return kids.map { k ->
        val excl = k.excluded.intersect(kidIds) - k.id
        k.copy(preferred = (k.preferred.intersect(kidIds) - k.id) - excl, excluded = excl)
    }
}

private fun classFromJson(o: JSONObject, index: Int): SchoolClass {
    val kids = kidsFromJson(o.optJSONArray("kids") ?: JSONArray())
    val kidIds = kids.mapTo(HashSet()) { it.id }
    val id = o.optInt("id", index + 1)
    return SchoolClass(
        id = id,
        name = o.optString("name", "").trim().ifEmpty { "Klasse $id" },
        kids = kids,
        nextId = maxOf(o.optInt("nextId", 1), (kids.maxOfOrNull { it.id } ?: 0) + 1),
        absent = idsFrom(o, "absent").intersect(kidIds),
        drawRound = maxOf(1, o.optInt("drawRound", 1)),
    )
}

private fun wheelFromJson(array: JSONArray?): List<WheelField> {
    if (array == null) return DEFAULT_WHEEL
    val fields = ArrayList<WheelField>()
    for (i in 0 until array.length()) {
        val o = array.optJSONObject(i) ?: continue
        fields += WheelField(
            o.optString("label", "").trim().take(24),
            o.optString("symbol", "").take(4),
            o.optInt("color", i % WHEEL_COLOR_COUNT).coerceIn(0, WHEEL_COLOR_COUNT - 1),
        )
    }
    return fields.ifEmpty { DEFAULT_WHEEL }
}

fun AppData.toJson(): String = JSONObject().apply {
    put("version", DATA_VERSION)
    put("groupSize", groupSize); put("groupByCount", groupByCount); put("groupCount", groupCount)
    put("useStrength", useStrength); put("fairDraw", fairDraw)
    put("genderMode", genderMode.name); put("theme", theme.name); put("accent", accent)
    put("timeList", timeList); put("activeClassId", activeClass.id)
    put("wheel", JSONArray().apply {
        wheel.forEach { f ->
            put(JSONObject().apply { put("label", f.label); put("symbol", f.symbol); put("color", f.color) })
        }
    })
    put("classes", JSONArray().apply {
        classes.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id); put("name", c.name); put("nextId", c.nextId)
                put("absent", idsToJson(c.absent)); put("drawRound", c.drawRound); put("kids", kidsToJson(c.kids))
            })
        }
    })
}.toString()

/** Reads stored JSON. Accepts format version 2 and old files (kids at the root or version 0/1), repairs bad values; null if unreadable. */
fun appDataFromJson(text: String): AppData? = try {
    val root = JSONObject(text)
    val classes = ArrayList<SchoolClass>()
    val classArray = root.optJSONArray("classes")
    if (classArray != null) {
        for (i in 0 until classArray.length()) classes += classFromJson(classArray.getJSONObject(i), i)
    }
    // Old files have the kids at the root: keep them as one class.
    if (classes.isEmpty()) {
        val kids = kidsFromJson(root.optJSONArray("kids") ?: JSONArray())
        val kidIds = kids.mapTo(HashSet()) { it.id }
        classes += SchoolClass(
            1, "Klasse 1", kids,
            nextId = maxOf(root.optInt("nextId", 1), (kids.maxOfOrNull { it.id } ?: 0) + 1),
            absent = idsFrom(root, "absent").intersect(kidIds),
        )
    }
    val ids = classes.map { it.id }.toSet()
    val activeId = root.optInt("activeClassId", 0).takeIf { it in ids } ?: classes.first().id
    val accent = root.optString("accent", "").takeIf { key -> Accents.any { it.key == key } } ?: Accents.first().key
    AppData(
        classes = classes, activeClassId = activeId,
        groupSize = root.optInt("groupSize", 3).coerceIn(2, 99),
        groupByCount = root.optBoolean("groupByCount", false),
        groupCount = root.optInt("groupCount", 4).coerceIn(1, 99),
        useStrength = root.optBoolean("useStrength", true), fairDraw = root.optBoolean("fairDraw", true),
        genderMode = genderModeByKey(root.optString("genderMode", "")),
        theme = themeModeByKey(root.optString("theme", "")), accent = accent,
        timeList = root.optBoolean("timeList", false),
        wheel = wheelFromJson(root.optJSONArray("wheel")),
    )
} catch (_: Exception) {
    null
}

/**
 * Reads a backup file. Only files with a known Klassomat structure are accepted: a `classes`
 * list or the old top-level `kids` list. Anything else (for example `{}` or foreign JSON)
 * returns null, so loading it cannot wipe the data with an empty class.
 */
fun backupFromJson(text: String): AppData? = try {
    val root = JSONObject(text)
    if (root.opt("classes") is JSONArray || root.opt("kids") is JSONArray) appDataFromJson(text) else null
} catch (_: Exception) {
    null
}
