package ch.klassomat.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// --- Overview and open tool frame ---

@Composable
fun RandomTab(model: AppModel) {
    val tool = model.random.tool
    BackHandler(enabled = tool != null) { model.random.closeTool() }
    // The wheel keeps spinning on the session clock even while its tool or tab is closed.
    val wheel = model.random.wheel
    LaunchedEffect(wheel.spinning) {
        while (wheel.spinning) {
            wheel.finishIfDue()
            if (wheel.spinning) delay(wheel.remainingMs().coerceAtLeast(1L))
        }
    }
    AnimatedContent(
        targetState = tool,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(200)) + slideInHorizontally(tween(230)) { it / 8 }) togetherWith fadeOut(tween(120))
            } else {
                (fadeIn(tween(200)) + slideInHorizontally(tween(230)) { -it / 12 }) togetherWith
                    (fadeOut(tween(120)) + slideOutHorizontally(tween(200)) { it / 8 })
            }
        },
        label = "randomTool",
    ) { open ->
        if (open == null) {
            ScreenColumn {
                ScreenTitle("Zufall")
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RandomTool.entries.chunked(columns).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { t ->
                                    AppCard(Modifier.weight(1f), onClick = { model.random.openTool(t) }) {
                                        Column(Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ToolGlyph(t, MaterialTheme.colorScheme.primary)
                                            Text(t.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.fillMaxWidth().widthIn(max = MAX_CONTENT_WIDTH)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { model.random.closeTool() }) { Icon(AppIcons.ArrowBack, "Zurück", Modifier.size(24.dp)) }
                        Text(open.title, style = MaterialTheme.typography.titleLarge)
                    }
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (open) {
                            RandomTool.Wheel -> WheelTool(model)
                            RandomTool.Dice -> DiceTool(model)
                            RandomTool.Number -> NumberTool(model)
                            RandomTool.Bingo -> BingoTool(model)
                            RandomTool.Coin -> CoinTool(model)
                        }
                    }
                }
            }
        }
    }
}
