package ch.klassomat.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// --- Bingo ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BingoTool(model: AppModel) {
    val b = model.random.bingo
    val c = MaterialTheme.colorScheme
    val numbers = b.mode == BingoMode.Numbers
    val hasResult = if (numbers) b.drawn.isNotEmpty() else b.drawnWords.isNotEmpty()
    val exhausted = if (numbers) b.range != null && b.remaining == 0 else b.words.isNotEmpty() && b.wordRemaining == 0
    var pop by remember { mutableStateOf(false) }
    val lastCount = if (numbers) b.drawn.size else b.drawnWords.size
    LaunchedEffect(lastCount) { if (lastCount > 0) { pop = true; delay(220L); pop = false } }
    val scale by animateFloatAsState(if (pop) 1.08f else 1f, tween(160), label = "bingoPop")

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val lastNumber = b.drawn.lastOrNull()
            val lastWord = b.drawnWords.lastOrNull()
            if (numbers && lastNumber != null) {
                Text("LETZTE ZAHL", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text("$lastNumber", fontSize = 92.sp, lineHeight = 100.sp, fontWeight = FontWeight.Bold, color = c.primary, modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            } else if (!numbers && lastWord != null) {
                Text("LETZTES WORT", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text(lastWord, fontSize = if (lastWord.length > 12) 34.sp else 50.sp, lineHeight = 56.sp, fontWeight = FontWeight.Bold, color = c.primary, textAlign = TextAlign.Center, modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            } else {
                Text(if (numbers) "Noch keine Zahl gezogen." else "Noch kein Wort gezogen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton(if (numbers) "Zahl ziehen" else "Wort ziehen", { b.draw() }, Modifier.weight(1f), enabled = !exhausted)
                PillButton("Zurücksetzen", { b.reset() }, Modifier.weight(1f), tonal = true, enabled = hasResult)
            }
            if (exhausted) {
                Text(if (numbers) "Alle Zahlen sind gezogen. Zurücksetzen startet eine neue Serie." else "Alle Wörter sind gezogen. Zurücksetzen startet eine neue Serie.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }

    AnimatedVisibility(!hasResult) {
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Segmented(listOf("Zahlen", "Wörter"), if (numbers) 0 else 1, { b.selectMode(if (it == 0) BingoMode.Numbers else BingoMode.Words) }, Modifier.fillMaxWidth())
                if (numbers) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberField(b.from, "Von", { b.changeFrom(it) }, Modifier.weight(1f))
                        NumberField(b.to, "Bis", { b.changeTo(it) }, Modifier.weight(1f))
                    }
                    Text("Zahlen von 1 bis $BINGO_LIMIT; beide Grenzen sind eingeschlossen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    b.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.error) }
                    Text("${b.remaining} Zahlen übrig", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                } else {
                    OutlinedTextField(b.wordText, { b.changeWordText(it) }, Modifier.fillMaxWidth().height(130.dp), label = { Text("Wortliste") })
                    Text("Ein Wort pro Zeile oder mit Komma getrennt; höchstens $BINGO_WORD_MAX Wörter je $BINGO_WORD_LENGTH Zeichen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    Text("${b.words.size} Wörter bereit · ${b.wordRemaining} übrig", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    PillButton("Wörter übernehmen", { b.applyWords() }, Modifier.fillMaxWidth(), tonal = true, enabled = b.wordText.isNotBlank())
                }
            }
        }
    }

    if (numbers && b.drawn.isNotEmpty() || !numbers && b.drawnWords.isNotEmpty()) {
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (numbers) {
                    val r = b.range
                    if (r != null) {
                        Text("Zahlen", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (n in r.first..r.last) NumberChip("$n", large = false, accent = n in b.drawn)
                        }
                    }
                } else {
                    Text("Gezogene Wörter", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        b.drawnWords.forEachIndexed { i, w -> NumberChip(w, large = false, accent = i == b.drawnWords.lastIndex) }
                    }
                }
            }
        }
    }
}
