package ch.klassomat.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun SettingsTab(model: AppModel) {
    val data = model.data
    ScreenColumn {
        ScreenTitle("Einstellungen")
        SettingsSection(
            model, "classes", "Klassen",
            "${data.activeClass.name} · ${if (data.classes.size == 1) "1 Klasse" else "${data.classes.size} Klassen"}",
        ) { ClassesContent(model) }
        Spacer(Modifier.height(10.dp))
        SettingsSection(
            model, "kids", "Kinder",
            "${data.kids.size} ${if (data.kids.size == 1) "Kind" else "Kinder"} in ${data.activeClass.name}",
        ) { KidsContent(model) }
        Spacer(Modifier.height(10.dp))
        SettingsSection(
            model, "grouping", "Gruppierung",
            "${if (data.useStrength) "Stärke ausgeglichen" else "Stärke egal"} · ${data.genderMode.label}",
        ) { GroupingContent(model) }
        Spacer(Modifier.height(10.dp))
        SettingsSection(
            model, "appearance", "Darstellung",
            "${data.theme.label} · ${Accents.firstOrNull { it.key == data.accent }?.label ?: "Blau"} · ${if (data.timeList) "Liste" else "Karten"}",
        ) { AppearanceContent(model) }
        Spacer(Modifier.height(10.dp))
        SettingsSection(model, "backup", "Sicherung / Import", "Backup (JSON) und CSV für Excel") { BackupContent(model) }
        Spacer(Modifier.height(18.dp))
        Text(
            "Klassomat ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SettingsSection(model: AppModel, key: String, title: String, info: String, content: @Composable () -> Unit) {
    val open = model.settings.isOpen(key)
    val c = MaterialTheme.colorScheme
    val chevron by animateFloatAsState(if (open) 180f else 0f, tween(220), label = "sectionChevron")
    AppCard(Modifier.fillMaxWidth(), highlighted = open) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button) { model.settings.toggle(key) }
                .semantics { stateDescription = if (open) "Offen" else "Geschlossen" }
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (open) c.primary else c.onSurface)
                Text(info, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(AppIcons.KeyboardArrowDown, null, Modifier.size(24.dp).rotate(chevron), tint = if (open) c.primary else c.onSurfaceVariant)
            }
        }
        AnimatedVisibility(open) {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVariant))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, hint: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// --- Klassen ---

@Composable
private fun ClassesContent(model: AppModel) {
    val data = model.data
    var dialog by rememberSaveable { mutableStateOf<String?>(null) } // "new", "rename"
    var removeAsk by rememberSaveable { mutableStateOf(false) }
    val active = data.activeClass
    val c = MaterialTheme.colorScheme

    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        data.classes.forEach { cl ->
            SelectChip(cl.id == data.activeClassId, { model.selectClass(cl.id) }, horizontalPadding = 16.dp) {
                Text(cl.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton("Neue Klasse", { dialog = "new" }, Modifier.weight(1f), tonal = true)
        PillButton("Umbenennen", { dialog = "rename" }, Modifier.weight(1f), tonal = true)
    }
    PillButton(
        "Entfernen", { removeAsk = true }, Modifier.fillMaxWidth(), tonal = true,
        enabled = data.classes.size > 1,
    ) {
        Icon(AppIcons.Delete, null, Modifier.size(18.dp))
    }
    if (data.classes.size <= 1) {
        Text("Die letzte Klasse bleibt erhalten.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    }

    if (dialog == "new" || dialog == "rename") {
        val renaming = dialog == "rename"
        NameDialog(
            title = if (renaming) "Klasse umbenennen" else "Neue Klasse",
            initial = if (renaming) active.name else "",
            confirm = if (renaming) "Speichern" else "Anlegen",
            onDismiss = { dialog = null },
        ) { name ->
            if (renaming) model.renameClass(active.id, name) else model.addClass(name)
            dialog = null
        }
    }
    if (removeAsk) {
        ConfirmDialog(
            title = "Klasse entfernen?",
            text = "Die Klasse «${active.name}» mit ${active.kids.size} Kindern wird entfernt. Andere Klassen bleiben.",
            confirm = "Entfernen",
            onConfirm = { model.removeClass(active.id); removeAsk = false },
            onDismiss = { removeAsk = false },
            danger = true,
        )
    }
}

@Composable
private fun NameDialog(title: String, initial: String, confirm: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp), containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title) },
        text = { OutlinedTextField(name, { name = it.take(40) }, Modifier.fillMaxWidth(), label = { Text("Name der Klasse") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

// --- Kinder ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KidsContent(model: AppModel) {
    val data = model.data
    val c = MaterialTheme.colorScheme
    var editId by rememberSaveable { mutableStateOf<Int?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var multi by rememberSaveable { mutableStateOf(false) }
    var removeId by rememberSaveable { mutableStateOf<Int?>(null) }

    if (data.kids.isEmpty()) {
        Text("Noch keine Kinder in dieser Klasse.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    }
    data.kids.forEachIndexed { i, kid ->
        if (i > 0) SectionDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).height(52.dp).clickable { editId = kid.id }, verticalAlignment = Alignment.CenterVertically) {
                val rose = accentColors("rose")
                ColorDot(if (kid.gender == Gender.Male) c.primary else if (LocalIsDarkTheme.current) rose.dark else rose.light, size = 10)
                Spacer(Modifier.width(10.dp))
                Text(kid.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1)
                Text("Stufe ${kid.level}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            IconButton(onClick = { removeId = kid.id }, modifier = Modifier.size(48.dp)) { Icon(AppIcons.Delete, "Kind entfernen", Modifier.size(20.dp)) }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton("Kind hinzufügen", { adding = true }, Modifier.weight(1f))
        PillButton("Mehrere", { multi = true }, Modifier.weight(1f), tonal = true)
    }

    val kids = data.kids
    if (adding) {
        KidDialog(kid = null, all = kids, onDismiss = { adding = false }) { name, level, gender, pref, excl ->
            model.addKid(name, level, gender, pref, excl); adding = false
        }
    }
    editId?.let { id ->
        val kid = kids.firstOrNull { it.id == id }
        if (kid != null) {
            KidDialog(kid = kid, all = kids, onDismiss = { editId = null }) { name, level, gender, pref, excl ->
                model.updateKid(id, name, level, gender, pref, excl); editId = null
            }
        }
    }
    if (multi) {
        MultiKidDialog(onDismiss = { multi = false }) { entries -> model.addKids(entries); multi = false }
    }
    removeId?.let { id ->
        val kid = kids.firstOrNull { it.id == id }
        if (kid != null) {
            ConfirmDialog(
                title = "Kind entfernen?",
                text = "«${kid.name}» wird aus «${data.activeClass.name}» entfernt. Partner- und Ausschlussregeln anderer Kinder werden angepasst.",
                confirm = "Entfernen",
                onConfirm = { model.removeKid(id); removeId = null },
                onDismiss = { removeId = null },
                danger = true,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KidDialog(
    kid: Kid?,
    all: List<Kid>,
    onDismiss: () -> Unit,
    onSave: (String, Int, Gender, Set<Int>, Set<Int>) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(kid?.name ?: "") }
    var gender by rememberSaveable { mutableStateOf(kid?.gender ?: Gender.Male) }
    var level by rememberSaveable { mutableIntStateOf(kid?.level ?: 3) }
    var preferred by rememberSaveable { mutableStateOf(kid?.preferred ?: emptySet()) }
    var excluded by rememberSaveable { mutableStateOf(kid?.excluded ?: emptySet()) }
    val others = all.filter { it.id != kid?.id }
    val c = MaterialTheme.colorScheme
    DialogFrame(onDismiss) {
        Text(if (kid == null) "Kind hinzufügen" else "Kind bearbeiten", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(name, { name = it.take(40) }, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
        Segmented(listOf("Junge", "Mädchen"), if (gender == Gender.Male) 0 else 1, { gender = if (it == 0) Gender.Male else Gender.Female }, Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Stärke", style = MaterialTheme.typography.titleMedium)
                Text(LEVEL_LABELS[level.coerceIn(1, MAX_LEVEL) - 1], style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            CountStepper(level, 1, MAX_LEVEL) { level = it }
        }
        if (others.isNotEmpty()) {
            Text("Bevorzugte Partner", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                others.forEach { o ->
                    val sel = o.id in preferred
                    SelectChip(sel, { preferred = if (sel) preferred - o.id else preferred + o.id; if (!sel) excluded = excluded - o.id }) {
                        Text(o.name, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Text("Nicht zusammen", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                others.forEach { o ->
                    val sel = o.id in excluded
                    SelectChip(
                        sel,
                        { excluded = if (sel) excluded - o.id else excluded + o.id; if (!sel) preferred = preferred - o.id },
                        selectedColor = c.error, selectedContentColor = c.onError,
                    ) {
                        Text(o.name, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Text("Ausschlüsse gehen vor: Wer nicht zusammen darf, wird nie als Partner bevorzugt.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        DialogActions(if (kid == null) "Hinzufügen" else "Speichern", { onSave(name, level, gender, preferred, excluded) }, onDismiss, confirmEnabled = name.isNotBlank())
    }
}

@Composable
private fun MultiKidDialog(onDismiss: () -> Unit, onSave: (List<NewKid>) -> Unit) {
    val rows = remember { mutableStateListOf(NewKid()) }
    val c = MaterialTheme.colorScheme
    DialogFrame(onDismiss) {
        Text("Mehrere Kinder", style = MaterialTheme.typography.titleLarge)
        Text("Name, Geschlecht und Stärke. Partner und Ausschlüsse setzt man danach pro Kind.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        rows.forEachIndexed { i, row ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(row.name, { v -> rows[i] = row.copy(name = v.take(40)) }, Modifier.weight(1f), label = { Text("Name") }, singleLine = true)
                    IconButton(onClick = { rows.removeAt(i) }, enabled = rows.size > 1, modifier = Modifier.size(48.dp)) { Icon(AppIcons.Close, "Zeile entfernen", Modifier.size(20.dp)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Segmented(listOf("J", "M"), if (row.gender == Gender.Male) 0 else 1, { rows[i] = row.copy(gender = if (it == 0) Gender.Male else Gender.Female) }, Modifier.weight(1f))
                    CountStepper(row.level, 1, MAX_LEVEL) { rows[i] = row.copy(level = it) }
                }
            }
        }
        PillButton("Zeile hinzufügen", { rows.add(NewKid()) }, Modifier.fillMaxWidth(), tonal = true, enabled = rows.size < 40)
        DialogActions("Hinzufügen", { onSave(rows.toList()) }, onDismiss, confirmEnabled = rows.any { it.name.isNotBlank() })
    }
}

// --- Gruppierung ---

@Composable
private fun GroupingContent(model: AppModel) {
    val data = model.data
    val c = MaterialTheme.colorScheme
    ToggleRow("Nach Stärke mischen", "Gruppen möglichst gleich stark besetzen.", data.useStrength, { model.setUseStrength(it) })
    ToggleRow("Fair auswählen", "Kinder, die lange nicht gezogen wurden, kommen zuerst.", data.fairDraw, { model.setFairDraw(it) })
    if (!data.fairDraw) {
        Text("Pausiert, solange der Schalter aus ist.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    }
    SectionDivider()
    Text("Geschlecht", style = MaterialTheme.typography.titleMedium)
    val modes = GenderMode.entries
    Segmented(modes.map { it.label }, modes.indexOf(data.genderMode), { model.setGenderMode(modes[it]) }, Modifier.fillMaxWidth())
    Text(data.genderMode.hint, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
}

// --- Darstellung ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceContent(model: AppModel) {
    val data = model.data
    val c = MaterialTheme.colorScheme
    val dark = LocalIsDarkTheme.current
    Text("Erscheinungsbild", style = MaterialTheme.typography.titleMedium)
    val themes = ThemeMode.entries
    Segmented(themes.map { it.label }, themes.indexOf(data.theme), { model.setTheme(themes[it]) }, Modifier.fillMaxWidth())
    Spacer(Modifier.height(4.dp))
    Text("Akzentfarbe", style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Accents.forEach { a ->
            val tones = accentColors(a.key)
            ColorSwatch(if (dark) tones.dark else tones.light, a.key == data.accent, { model.setAccent(a.key) }, "Akzentfarbe ${a.label}")
        }
    }
    SectionDivider()
    Text("Zeitansicht", style = MaterialTheme.typography.titleMedium)
    Segmented(listOf("Karten", "Liste"), if (data.timeList) 1 else 0, { model.setTimeList(it == 1) }, Modifier.fillMaxWidth())
    Text(if (data.timeList) "Alle Kinder untereinander in einer kompakten Liste." else "Eine Karte pro Kind, per Langdruck verschiebbar.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
}
