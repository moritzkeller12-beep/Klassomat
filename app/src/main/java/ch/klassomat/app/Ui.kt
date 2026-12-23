package ch.klassomat.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Widest content column of all four tabs; wider screens keep the same calm layout. */
internal val MAX_CONTENT_WIDTH = 640.dp

/** Corner shape of every card in the app (cards, group cards, stopwatch cards). */
internal val CARD_SHAPE = RoundedCornerShape(24.dp)

/** Hairline border colour of a neutral card, the same on every tab. */
@Composable
internal fun neutralCardBorder(): Color =
    MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (LocalIsDarkTheme.current) 0.8f else 0.6f)

/** Headline of a main tab, with the same spacing on every screen. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.headlineLarge,
        modifier = modifier.padding(top = 10.dp, bottom = 14.dp),
    )
}

/**
 * Rounded card with a hairline border and a soft shadow. Used for nearly every block in the app.
 * [highlighted] marks an active card (for example an open settings section): accent border and
 * a little more shadow.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = CARD_SHAPE
    val c = MaterialTheme.colorScheme
    val borderColor by animateColorAsState(if (highlighted) c.primary else neutralCardBorder(), label = "cardBorder")
    val borderWidth by animateDpAsState(if (highlighted) 2.dp else 1.dp, label = "cardBorderWidth")
    val border = BorderStroke(borderWidth, borderColor)
    val elevation = if (highlighted) 3.dp else 2.dp
    if (onClick != null) {
        // A tap presses the card down a little, like a physical key.
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            if (pressed) 0.98f else 1f,
            spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
            label = "cardPress",
        )
        Surface(
            onClick = onClick,
            modifier = modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
            shape = shape,
            color = c.surface,
            border = border,
            shadowElevation = elevation,
            interactionSource = interaction,
        ) {
            Column(content = content)
        }
    } else {
        Surface(modifier = modifier, shape = shape, color = c.surface, border = border, shadowElevation = elevation) {
            Column(content = content)
        }
    }
}

/** Card with a short title and a hint line, for empty lists. */
@Composable
fun HintCard(title: String, text: String, modifier: Modifier = Modifier) {
    AppCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Segmented option switch. [compact] gives the flat style used inside dialogs.
 * The bar is 48 dp high, so every option is a full-size touch target.
 */
@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val outerShape = if (compact) RoundedCornerShape(12.dp) else RoundedCornerShape(50)
    val innerShape = if (compact) RoundedCornerShape(9.dp) else RoundedCornerShape(50)
    val indicatorHeight = if (compact) 34.dp else 38.dp
    Row(
        modifier
            .selectableGroup()
            .clip(outerShape)
            .background(colors.surfaceVariant.copy(alpha = 0.7f))
            .height(48.dp)
            .padding(horizontal = if (compact) 4.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Three or more options must stay readable on a phone: slightly smaller, tighter label.
        val labelStyle = if (options.size > 2) MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, letterSpacing = (-0.2).sp)
        else MaterialTheme.typography.labelLarge
        options.forEachIndexed { i, label ->
            val isSelected = i == selected
            val bg by animateColorAsState(
                if (isSelected) (if (compact) colors.primary else colors.surface) else Color.Transparent,
                label = "segBg",
            )
            val fg by animateColorAsState(
                if (isSelected) (if (compact) colors.onPrimary else colors.onSurface) else colors.onSurfaceVariant,
                label = "segFg",
            )
            // The selectable cell fills the whole 48 dp height; the visible pill sits inside it.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(indicatorHeight)
                        .clip(innerShape)
                        .background(bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        color = fg,
                        style = labelStyle,
                        fontWeight = if (compact && isSelected) FontWeight.SemiBold else null,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Pill-shaped action button, filled or tonal, with the label kept on one line.
 * All action buttons are 50 dp high (touch targets are at least 48 dp).
 */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tonal: Boolean = false,
    danger: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    val height = 50.dp
    val shape = RoundedCornerShape(height / 2)
    val padding = PaddingValues(horizontal = 14.dp)
    val label: @Composable () -> Unit = {
        if (content != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                content()
                Spacer(Modifier.width(5.dp))
                Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
    if (tonal) {
        FilledTonalButton(onClick, modifier.height(height), enabled, shape = shape, contentPadding = padding) { label() }
    } else if (danger) {
        Button(
            onClick,
            modifier.height(height),
            enabled,
            shape = shape,
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) { label() }
    } else {
        Button(onClick, modifier.height(height), enabled, shape = shape, contentPadding = padding) { label() }
    }
}

/**
 * Small − / value / + switch, the same everywhere (group size on the Gruppen tab, dice count,
 * number count). Every button has a 48 dp touch target.
 */
@Composable
fun CountStepper(value: Int, min: Int, max: Int, modifier: Modifier = Modifier, enabled: Boolean = true, onChange: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StepperGlyph("−", value > min && enabled, "Kleiner") { onChange(value - 1) }
        Text(
            "$value",
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) c.onSurface else c.outline,
        )
        StepperGlyph("+", value < max && enabled, "Grösser") { onChange(value + 1) }
    }
}

@Composable
private fun StepperGlyph(glyph: String, enabled: Boolean, label: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(enabled = enabled, onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, fontSize = 24.sp, fontWeight = FontWeight.Medium, color = if (enabled) c.onSurface else c.outline)
    }
}

/**
 * Dialog frame: full-screen host so the keyboard cannot cover the buttons, rounded surface,
 * scrollable content, centred on screen.
 */
@Composable
fun DialogFrame(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Edge to edge, then inset for status bar, navigation bar, cutout and keyboard:
        // the dialog shrinks above the keyboard instead of being pushed off the top.
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.widthIn(max = 560.dp),
            ) {
                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * Pill-shaped choice chip, the same base for attendance, class, partner, exclusion and word
 * chips. 48 dp high touch target; [selected] fills it with [selectedColor], otherwise it stays
 * neutral ([surfaceVariant]). The content gets the matching text colour. The round group-size
 * quick pick is the separate [SizeChip] below, which carries radio semantics.
 */
@Composable
fun SelectChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurface,
    horizontalPadding: Dp = 14.dp,
    content: @Composable () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val (bg, fg) = chipColors(selected, selectedColor, c.surfaceVariant, selectedContentColor, unselectedContentColor, "chip")
    ChipPill(bg, fg, modifier, Modifier.clickable(role = Role.Button, onClick = onClick).padding(horizontal = horizontalPadding), content)
}

/** Animated background/foreground of a chip: [selectedBg]/[selectedFg] when selected, else [unselectedBg]/[unselectedFg]. */
@Composable
private fun chipColors(
    selected: Boolean, selectedBg: Color, unselectedBg: Color,
    selectedFg: Color, unselectedFg: Color, label: String,
): Pair<Color, Color> {
    val bg by animateColorAsState(if (selected) selectedBg else unselectedBg, label = "${label}Bg")
    val fg by animateColorAsState(if (selected) selectedFg else unselectedFg, label = "${label}Fg")
    return bg to fg
}

/**
 * Shared pill body of the chips: 48 dp tall, rounded, animated colours, content in the chip's
 * foreground colour. [modifier] sizes the pill, [interactive] adds click/radio and inner padding.
 */
@Composable
private fun ChipPill(bg: Color, fg: Color, modifier: Modifier, interactive: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(50)).background(bg).then(interactive),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) { content() }
    }
}

/** Round quick-choice chip for the group size; 48 dp touch target, filled when selected. */
@Composable
fun SizeChip(value: Int, selected: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val (bg, fg) = chipColors(selected, c.primary, c.surfaceVariant.copy(alpha = 0.8f), c.onPrimary, c.onSurface, "sizeChip")
    ChipPill(
        bg, fg,
        Modifier.defaultMinSize(minWidth = 48.dp),
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Text("$value", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Round colour swatch (48 dp): a ring marks the selected colour, a white check sits inside. */
@Composable
fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
            .semantics { contentDescription = description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { if (selected) Icon(AppIcons.Check, null, Modifier.size(20.dp), tint = Color.White) }
}

/**
 * Plain confirmation dialog: title, message, confirm button and «Abbrechen».
 * [danger] colours the confirm button red (remove, reset). Without [dismissible] only the
 * confirm button shows (short message with «OK»).
 */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
    dismissible: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp), containerColor = c.surface,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = if (danger) c.error else Color.Unspecified, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = if (dismissible) {
            { TextButton(onClick = onDismiss) { Text("Abbrechen", style = MaterialTheme.typography.labelLarge) } }
        } else {
            null
        },
    )
}

/**
 * Filled display chip for a drawn number or word (Zufallszahl, Bingo). [large] is the big bold
 * result, otherwise the small chip; [accent] marks a drawn one in the accent colour.
 */
@Composable
fun NumberChip(value: String, large: Boolean = true, accent: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.clip(RoundedCornerShape(if (large) 18.dp else 50.dp)).background(if (accent) c.primary else c.surfaceVariant).padding(horizontal = if (large) 18.dp else 12.dp, vertical = if (large) 10.dp else 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(value, fontSize = if (large) 34.sp else 16.sp, fontWeight = FontWeight.Bold, color = if (accent) c.onPrimary else c.onSurface, maxLines = 1)
    }
}

/** Footer of the kid dialogs: "Abbrechen" and the confirm button, right-aligned. */
@Composable
fun DialogActions(confirmText: String, onConfirm: () -> Unit, onDismiss: () -> Unit, confirmEnabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onDismiss) { Text("Abbrechen", style = MaterialTheme.typography.labelLarge) }
        PillButton(confirmText, onConfirm, enabled = confirmEnabled)
    }
}

/** Single-line number field used by the random tools (Zufallszahl, Bingo limits). */
@Composable
fun NumberField(value: String, label: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value, onChange, modifier, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

/** Thin separator line between rows of a settings section. */
@Composable
fun SectionDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}
