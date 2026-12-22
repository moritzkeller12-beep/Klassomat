package ch.klassomat.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat

/** Entry point and app shortcuts. All screens live in the rebuilt package ch.klassomat.app. */
class MainActivity : ComponentActivity() {
    private val model: AppModel by viewModels()
    private val shortcutTab = mutableStateOf<Tab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val startTab = tabFromIntent(intent) ?: Tab.Groups
        setContent {
            AppRoot(
                model = model,
                onDarkTheme = { dark ->
                    val bars = WindowCompat.getInsetsController(window, window.decorView)
                    bars.isAppearanceLightStatusBars = !dark
                    bars.isAppearanceLightNavigationBars = !dark
                },
                initialTab = startTab,
                tabRequest = shortcutTab.value,
                onTabRequestHandled = { shortcutTab.value = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        tabFromIntent(intent)?.let { shortcutTab.value = it }
    }

    private fun tabFromIntent(intent: Intent?): Tab? = when (intent?.action) {
        ACTION_OPEN_GROUPS -> Tab.Groups
        ACTION_OPEN_TIME -> Tab.Time
        else -> null
    }

    companion object {
        const val ACTION_OPEN_GROUPS = "ch.klassomat.app.action.OPEN_GROUPS"
        const val ACTION_OPEN_TIME = "ch.klassomat.app.action.OPEN_TIME"
    }
}
