package ch.klassomat.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import java.time.LocalDate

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
private fun SectionDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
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
            val sel = cl.id == data.activeClassId
            Box(
                Modifier.height(48.dp).clip(RoundedCornerShape(50)).background(if (sel) c.primary else c.surfaceVariant).clickable { model.selectClass(cl.id) }.padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) { Text(cl.name, style = MaterialTheme.typography.labelLarge, color = if (sel) c.onPrimary else c.onSurface, maxLines = 1) }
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
        AlertDialog(
            onDismissRequest = { removeAsk = false },
            shape = RoundedCornerShape(28.dp), containerColor = c.surface,
            title = { Text("Klasse entfernen?") },
            text = { Text("Die Klasse «${active.name}» mit ${active.kids.size} Kindern wird entfernt. Andere Klassen bleiben.") },
            confirmButton = { TextButton(onClick = { model.removeClass(active.id); removeAsk = false }) { Text("Entfernen", color = c.error) } },
            dismissButton = { TextButton(onClick = { removeAsk = false }) { Text("Abbrechen") } },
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
                ColorDot(if (kid.gender == Gender.Male) c.primary else Color(0xFFD6336C), size = 10)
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
        KidDialog(kid = null, all = kids, levelLabels = LEVEL_LABELS, onDismiss = { adding = false }) { name, level, gender, pref, excl ->
            model.addKid(name, level, gender, pref, excl); adding = false
        }
    }
    editId?.let { id ->
        val kid = kids.firstOrNull { it.id == id }
        if (kid != null) {
            KidDialog(kid = kid, all = kids, levelLabels = LEVEL_LABELS, onDismiss = { editId = null }) { name, level, gender, pref, excl ->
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
            AlertDialog(
                onDismissRequest = { removeId = null },
                shape = RoundedCornerShape(28.dp), containerColor = c.surface,
                title = { Text("Kind entfernen?") },
                text = { Text("«${kid.name}» wird aus «${data.activeClass.name}» entfernt. Partner- und Ausschlussregeln anderer Kinder werden angepasst.") },
                confirmButton = { TextButton(onClick = { model.removeKid(id); removeId = null }) { Text("Entfernen", color = c.error) } },
                dismissButton = { TextButton(onClick = { removeId = null }) { Text("Abbrechen") } },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KidDialog(
    kid: Kid?,
    all: List<Kid>,
    levelLabels: List<String>,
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
                Text(levelLabels[level.coerceIn(1, MAX_LEVEL) - 1], style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            CountStepper(level, 1, MAX_LEVEL) { level = it }
        }
        if (others.isNotEmpty()) {
            Text("Bevorzugte Partner", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                others.forEach { o ->
                    val sel = o.id in preferred
                    Box(
                        Modifier.height(48.dp).clip(RoundedCornerShape(50)).background(if (sel) c.primary else c.surfaceVariant)
                            .clickable { preferred = if (sel) preferred - o.id else preferred + o.id; if (!sel) excluded = excluded - o.id }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(o.name, style = MaterialTheme.typography.labelLarge, color = if (sel) c.onPrimary else c.onSurface) }
                }
            }
            Text("Nicht zusammen", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                others.forEach { o ->
                    val sel = o.id in excluded
                    Box(
                        Modifier.height(48.dp).clip(RoundedCornerShape(50)).background(if (sel) c.error else c.surfaceVariant)
                            .clickable { excluded = if (sel) excluded - o.id else excluded + o.id; if (!sel) preferred = preferred - o.id }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(o.name, style = MaterialTheme.typography.labelLarge, color = if (sel) c.onError else c.onSurface) }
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
    Text("Erscheinungsbild", style = MaterialTheme.typography.titleMedium)
    val themes = ThemeMode.entries
    Segmented(themes.map { it.label }, themes.indexOf(data.theme), { model.setTheme(themes[it]) }, Modifier.fillMaxWidth())
    Spacer(Modifier.height(4.dp))
    Text("Akzentfarbe", style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Accents.forEach { a ->
            val sel = a.key == data.accent
            val col = Color(accentHex(a.key).toColorInt())
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(col).border(if (sel) 3.dp else 0.dp, c.onSurface, CircleShape)
                    .semantics { contentDescription = "Akzentfarbe ${a.label}" }
                    .clickable { model.setAccent(a.key) },
                contentAlignment = Alignment.Center,
            ) { if (sel) Icon(AppIcons.Check, null, Modifier.size(20.dp), tint = Color.White) }
        }
    }
    SectionDivider()
    Text("Zeitansicht", style = MaterialTheme.typography.titleMedium)
    Segmented(listOf("Karten", "Liste"), if (data.timeList) 1 else 0, { model.setTimeList(it == 1) }, Modifier.fillMaxWidth())
    Text(if (data.timeList) "Alle Kinder untereinander in einer kompakten Liste." else "Eine Karte pro Kind, per Langdruck verschiebbar.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
}

private fun accentHex(key: String): String = when (key) {
    "indigo" -> "#5457D6"; "violett" -> "#8E44D0"; "rose" -> "#D6336C"; "orange" -> "#C2680A"
    "gruen" -> "#1E8A4C"; "petrol" -> "#0B7F8C"; "graphit" -> "#4B4B57"; else -> "#0A6CFF"
}

// --- Sicherung / Import ---

@Composable
private fun BackupContent(model: AppModel) {
    val context = LocalContext.current
    val c = MaterialTheme.colorScheme
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingBackup by remember { mutableStateOf<AppData?>(null) }

    val createBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val ok = writeTextToUri(context, uri, model.data.toJson())
            message = if (ok) "Backup gespeichert." else "Backup konnte nicht gespeichert werden."
        }
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            val imported = text?.let { backupFromJson(it) }
            message = when {
                text == null -> "Die Datei konnte nicht gelesen werden."
                imported == null -> "Die Datei ist kein gültiges Klassomat-Backup."
                else -> { pendingBackup = imported; null }
            }
        }
    }
    val createCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val kids = model.data.kids
            val ok = writeTextToUri(context, uri, "\uFEFF" + kidsToCsv(kids))
            message = if (ok) "CSV exportiert (${kids.size} Kinder)." else "CSV konnte nicht gespeichert werden."
        }
    }
    val openCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            if (text == null) {
                message = "Die Datei konnte nicht gelesen werden."
            } else {
                val result = parseKidsCsv(text)
                if (result.kids.isEmpty()) {
                    message = "Keine Kinder in der Datei gefunden."
                } else {
                    model.importClass(classNameFromCsvFile(displayNameFromUri(context, uri)), result.kids)
                    message = buildString {
                        append("Neue Klasse «").append(model.data.activeClass.name).append("» mit ")
                        append(result.kids.size).append(if (result.kids.size == 1) " Kind" else " Kindern").append(" erstellt")
                        if (result.skipped > 0) {
                            append(" (").append(result.skipped).append(if (result.skipped == 1) " Zeile" else " Zeilen").append(" übersprungen)")
                        }
                        append(".")
                    }
                }
            }
        }
    }

    Text("Backup", style = MaterialTheme.typography.titleMedium)
    Text("Alle Klassen und Einstellungen als JSON-Datei.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    PillButton("Backup speichern", { createBackup.launch("klassomat-backup-${LocalDate.now()}.json") }, Modifier.fillMaxWidth())
    PillButton("Backup laden", { openBackup.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth(), tonal = true)
    SectionDivider()
    Text("CSV für Excel", style = MaterialTheme.typography.titleMedium)
    Text("Export: Kinder der aktiven Klasse (Name, Geschlecht J/M, Stärke 1–5). Import: legt immer eine neue Klasse an, benannt nach der Datei.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    PillButton("CSV exportieren", { createCsv.launch(csvFileName(model.data.activeClass.name)) }, Modifier.fillMaxWidth(), tonal = true)
    PillButton("CSV importieren", { openCsv.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth(), tonal = true)

    pendingBackup?.let { backup ->
        val kidCount = backup.classes.sumOf { it.kids.size }
        AlertDialog(
            onDismissRequest = { pendingBackup = null },
            shape = RoundedCornerShape(28.dp), containerColor = c.surface,
            title = { Text("Backup laden?") },
            text = {
                val classesText = if (backup.classes.size == 1) "1 Klasse" else "${backup.classes.size} Klassen"
                Text("Alle aktuellen Klassen und Einstellungen werden ersetzt ($classesText, $kidCount Kinder).")
            },
            confirmButton = { TextButton(onClick = { model.replaceAll(backup); pendingBackup = null; message = "Backup geladen." }) { Text("Laden", style = MaterialTheme.typography.labelLarge) } },
            dismissButton = { TextButton(onClick = { pendingBackup = null }) { Text("Abbrechen", style = MaterialTheme.typography.labelLarge) } },
        )
    }
    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            shape = RoundedCornerShape(28.dp), containerColor = c.surface,
            title = { Text("Sicherung / Import") },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { message = null }) { Text("OK", style = MaterialTheme.typography.labelLarge) } },
        )
    }
}
