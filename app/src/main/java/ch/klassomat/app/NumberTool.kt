package ch.klassomat.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// --- Zufallszahl ---

@Composable
internal fun NumberTool(model: AppModel) {
    val n = model.random.number
    val c = MaterialTheme.colorScheme
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumberField(n.from, "Von", { n.changeFrom(it) }, Modifier.weight(1f))
                NumberField(n.to, "Bis", { n.changeTo(it) }, Modifier.weight(1f))
            }
            Text("Zahlen von 0 bis 9999; beide Grenzen sind eingeschlossen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            n.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.error) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Anzahl", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                CountStepper(n.count, 1, NUMBER_COUNT_MAX) { n.changeCount(it) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Ohne Wiederholung", style = MaterialTheme.typography.titleMedium)
                    Text("Jede Zahl nur einmal pro Serie.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                Switch(checked = n.unique, onCheckedChange = { n.changeUnique(it) })
            }
            if (n.results.isNotEmpty()) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    n.results.forEach { NumberChip("$it") }
                }
            }
            PillButton("Ziehen", { n.draw() }, Modifier.fillMaxWidth(), enabled = n.canDraw)
            if (!n.canDraw) {
                val reason = when {
                    n.range == null -> "Die Grenzen sind noch nicht gültig."
                    n.unique && n.remaining < n.count -> if (n.remaining == 0) "Alle Zahlen der Serie sind gezogen." else "Zu wenige Zahlen übrig (${n.remaining} von ${n.count} nötig)."
                    else -> null
                }
                reason?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant) }
            }
            if (n.unique) {
                val r = n.range
                if (r != null) {
                    Text("Gezogen: ${n.drawn.size} von ${r.last - r.first + 1} · übrig: ${n.remaining}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                if (n.drawn.isNotEmpty() || n.results.isNotEmpty()) {
                    PillButton("Neue Serie", { n.clearSeries() }, Modifier.fillMaxWidth(), tonal = true)
                }
            }
        }
    }
}
