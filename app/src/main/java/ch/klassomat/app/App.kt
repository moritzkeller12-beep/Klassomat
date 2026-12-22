package ch.klassomat.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Tab(val label: String, @DrawableRes val icon: Int) {
    Groups("Gruppen", R.drawable.ic_group),
    Time("Zeit", R.drawable.ic_timer),
    Random("Zufall", R.drawable.ic_random),
    Settings("Einstellungen", R.drawable.ic_settings),
}

/**
 * Root composable. [onDarkTheme] tells the window whether the dark palette is active (for bar icons).
 * [initialTab] is the tab at cold start; [tabRequest] switches the tab later (app shortcut) and
 * then calls [onTabRequestHandled].
 */
@Composable
fun AppRoot(
    model: AppModel,
    onDarkTheme: (Boolean) -> Unit = {},
    initialTab: Tab = Tab.Groups,
    tabRequest: Tab? = null,
    onTabRequestHandled: () -> Unit = {},
) {
    val data = model.data
    KlassomatTheme(mode = data.theme, accent = accentColors(data.accent)) {
        val dark = LocalIsDarkTheme.current
        LaunchedEffect(dark) { onDarkTheme(dark) }
        AppContent(model, initialTab, tabRequest, onTabRequestHandled)
    }
}

@Composable
private fun AppContent(model: AppModel, initialTab: Tab, tabRequest: Tab?, onTabRequestHandled: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    LaunchedEffect(tabRequest) {
        if (tabRequest != null) {
            tab = tabRequest
            onTabRequestHandled()
        }
    }
    // A tap on the Gruppen tab returns to the setup screen (attendance, size, build) while groups
    // are shown. On the active Zufall tab a tap closes the open tool and returns to the tool grid.
    // Other taps on the active tab do nothing.
    val selectTab: (Tab) -> Unit = { t ->
        if (t == Tab.Groups && model.group.showingGroups) model.adjustGroups()
        if (t == tab) {
            if (t == Tab.Random) model.random.closeTool()
        } else {
            tab = t
        }
    }
    val c = MaterialTheme.colorScheme
    // Soft ambient light: the background gets a faint accent tint towards the bottom.
    val background = Brush.verticalGradient(
        listOf(c.background, lerp(c.background, c.primary, if (LocalIsDarkTheme.current) 0.08f else 0.06f)),
    )
    BoxWithConstraints(Modifier.fillMaxSize().background(background)) {
        val rail = maxWidth >= 840.dp
        Scaffold(
            containerColor = Color.Transparent,
            // Transparent has no content colour of its own, so set it explicitly:
            // otherwise text outside a card would stay black in the dark theme.
            contentColor = c.onBackground,
            contentWindowInsets = WindowInsets.systemBars,
            bottomBar = { if (!rail) BottomBar(tab, selectTab) },
        ) { inner ->
            Row(Modifier.fillMaxSize().padding(inner)) {
                if (rail) Rail(tab, selectTab)
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 60 }) togetherWith fadeOut(tween(110))
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    label = "tab",
                ) { t ->
                    when (t) {
                        Tab.Groups -> GroupsTab(model)
                        Tab.Time -> TimeTab(model)
                        Tab.Random -> RandomTab(model)
                        Tab.Settings -> SettingsTab(model)
                    }
                }
            }
        }
    }
}

/** One navigation entry. [vertical] = stacked in the rail, otherwise side by side in the bottom bar. */
@Composable
private fun NavItem(tab: Tab, selected: Boolean, vertical: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val fg by animateColorAsState(if (selected) c.primary else c.onSurfaceVariant, label = "navFg")
    val bg by animateColorAsState(if (selected) c.primary.copy(alpha = 0.13f) else Color.Transparent, label = "navBg")
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = if (vertical) 10.dp else 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (vertical) 3.dp else 2.dp),
    ) {
        Icon(
            painterResource(tab.icon),
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(if (vertical) 24.dp else 22.dp),
        )
        Text(
            tab.label,
            color = fg,
            fontSize = if (vertical) 10.sp else 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun BottomBar(tab: Tab, onSelect: (Tab) -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = c.surface.copy(alpha = 0.96f),
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.6f)),
        ) {
            Row(Modifier.widthIn(max = 460.dp).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Tab.entries.forEach { t -> NavItem(t, t == tab, vertical = false, modifier = Modifier.weight(1f)) { onSelect(t) } }
            }
        }
    }
}

@Composable
private fun Rail(tab: Tab, onSelect: (Tab) -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.fillMaxHeight().padding(start = 12.dp, top = 12.dp, bottom = 12.dp), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = c.surface.copy(alpha = 0.96f),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.6f)),
        ) {
            Column(Modifier.width(92.dp).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Tab.entries.forEach { t -> NavItem(t, t == tab, vertical = true, modifier = Modifier.width(80.dp)) { onSelect(t) } }
            }
        }
    }
}
