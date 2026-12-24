package ch.klassomat.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The few Material icons the app uses, kept as local vectors so the app needs no icon
 * library. The paths are the official Material Symbols paths (Apache 2.0). Tint sets the colour.
 */
internal object AppIcons {
    private fun icon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(build).build()

    private val black get() = SolidColor(Color.Black)

    val ArrowBack: ImageVector = icon("ArrowBack") {
        path(fill = black) {
            moveTo(20f, 11f); horizontalLineTo(7.83f); lineToRelative(5.59f, -5.59f); lineTo(12f, 4f); lineToRelative(-8f, 8f)
            lineToRelative(8f, 8f); lineToRelative(1.41f, -1.41f); lineTo(7.83f, 13f); horizontalLineTo(20f); verticalLineToRelative(-2f); close()
        }
    }

    val ArrowDownward: ImageVector = icon("ArrowDownward") {
        path(fill = black) {
            moveTo(20f, 12f); lineToRelative(-1.41f, -1.41f); lineTo(13f, 16.17f); verticalLineTo(4f); horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f); lineToRelative(-5.58f, -5.59f); lineTo(4f, 12f); lineToRelative(8f, 8f); lineToRelative(8f, -8f); close()
        }
    }

    val ArrowUpward: ImageVector = icon("ArrowUpward") {
        path(fill = black) {
            moveTo(4f, 12f); lineToRelative(1.41f, 1.41f); lineTo(11f, 7.83f); verticalLineTo(20f); horizontalLineToRelative(2f)
            verticalLineTo(7.83f); lineToRelative(5.58f, 5.59f); lineTo(20f, 12f); lineToRelative(-8f, -8f); lineToRelative(-8f, 8f); close()
        }
    }

    val Add: ImageVector = icon("Add") {
        path(fill = black) {
            moveTo(19f, 13f); horizontalLineToRelative(-6f); verticalLineToRelative(6f); horizontalLineToRelative(-2f)
            verticalLineToRelative(-6f); horizontalLineTo(5f); verticalLineToRelative(-2f); horizontalLineToRelative(6f)
            verticalLineTo(5f); horizontalLineToRelative(2f); verticalLineToRelative(6f); horizontalLineToRelative(6f)
            verticalLineToRelative(2f); close()
        }
    }

    val Check: ImageVector = icon("Check") {
        path(fill = black) {
            moveTo(9f, 16.17f); lineTo(4.83f, 12f); lineToRelative(-1.42f, 1.41f); lineTo(9f, 19f); lineTo(21f, 7f)
            lineToRelative(-1.41f, -1.41f); close()
        }
    }

    val Close: ImageVector = icon("Close") {
        path(fill = black) {
            moveTo(19f, 6.41f); lineTo(17.59f, 5f); lineTo(12f, 10.59f); lineTo(6.41f, 5f); lineTo(5f, 6.41f)
            lineTo(10.59f, 12f); lineTo(5f, 17.59f); lineTo(6.41f, 19f); lineTo(12f, 13.41f); lineTo(17.59f, 19f)
            lineTo(19f, 17.59f); lineTo(13.41f, 12f); close()
        }
    }

    val Delete: ImageVector = icon("Delete") {
        path(fill = black) {
            moveTo(6f, 19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(7f); horizontalLineTo(6f)
            verticalLineToRelative(12f); close()
            moveTo(19f, 4f); horizontalLineToRelative(-3.5f); lineToRelative(-1f, -1f); horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f); horizontalLineTo(5f); verticalLineToRelative(2f); horizontalLineToRelative(14f)
            verticalLineTo(4f); close()
        }
    }

    val Extension: ImageVector = icon("Extension") {
        path(fill = black) {
            moveTo(20.5f, 11f); horizontalLineTo(19f); verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); horizontalLineToRelative(-4f); verticalLineTo(3.5f)
            curveTo(13f, 2.12f, 11.88f, 1f, 10.5f, 1f); reflectiveCurveTo(8f, 2.12f, 8f, 3.5f); verticalLineTo(5f)
            horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f); verticalLineToRelative(3.8f); horizontalLineTo(3.5f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f); reflectiveCurveToRelative(-1.21f, 2.7f, -2.7f, 2.7f)
            horizontalLineTo(2f); verticalLineTo(20f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(3.8f)
            verticalLineToRelative(-1.5f); curveToRelative(0f, -1.49f, 1.21f, -2.7f, 2.7f, -2.7f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f); verticalLineTo(22f); horizontalLineTo(17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineToRelative(-4f); horizontalLineToRelative(1.5f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f); reflectiveCurveTo(21.88f, 11f, 20.5f, 11f); close()
        }
    }

    val KeyboardArrowDown: ImageVector = icon("KeyboardArrowDown") {
        path(fill = black) {
            moveTo(7.41f, 8.59f); lineToRelative(4.59f, 4.58f); lineToRelative(4.59f, -4.58f); lineTo(18f, 10f)
            lineToRelative(-6f, 6f); lineToRelative(-6f, -6f); close()
        }
    }

    val PlayArrow: ImageVector = icon("PlayArrow") {
        path(fill = black) {
            moveTo(8f, 5f); verticalLineToRelative(14f); lineToRelative(11f, -7f); close()
        }
    }

    val Refresh: ImageVector = icon("Refresh") {
        path(fill = black) {
            moveTo(17.65f, 6.35f)
            curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
            curveToRelative(-4.42f, 0f, -7.99f, 3.58f, -8f, 8f)
            reflectiveCurveToRelative(3.58f, 8f, 8f, 8f)
            curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
            horizontalLineToRelative(-2.08f)
            curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
            lineTo(13f, 11f); horizontalLineToRelative(7f); verticalLineTo(4f); lineToRelative(-2.35f, 2.35f); close()
        }
    }

    val Warning: ImageVector = icon("Warning") {
        path(fill = black) {
            moveTo(1f, 21f); horizontalLineToRelative(22f); lineTo(12f, 2f); lineTo(1f, 21f); close()
            moveTo(13f, 18f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f)
            verticalLineToRelative(2f); close()
            moveTo(13f, 14f); horizontalLineToRelative(-2f); verticalLineToRelative(-4f); horizontalLineToRelative(2f)
            verticalLineToRelative(4f); close()
        }
    }
}
