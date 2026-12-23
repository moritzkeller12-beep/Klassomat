package ch.klassomat.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate

// --- Sicherung / Import ---

@Composable
internal fun BackupContent(model: AppModel) {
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
        val classesText = if (backup.classes.size == 1) "1 Klasse" else "${backup.classes.size} Klassen"
        ConfirmDialog(
            title = "Backup laden?",
            text = "Alle aktuellen Klassen und Einstellungen werden ersetzt ($classesText, $kidCount Kinder).",
            confirm = "Laden",
            onConfirm = { model.replaceAll(backup); pendingBackup = null; message = "Backup geladen." },
            onDismiss = { pendingBackup = null },
        )
    }
    message?.let { text ->
        ConfirmDialog(
            title = "Sicherung / Import",
            text = text,
            confirm = "OK",
            onConfirm = { message = null },
            onDismiss = { message = null },
            dismissible = false,
        )
    }
}
