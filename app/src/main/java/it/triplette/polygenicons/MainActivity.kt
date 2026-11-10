package it.triplette.polygenicons

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import it.triplette.polygenicons.ui.IconsApp
import it.triplette.polygenicons.ui.IconsState
import it.triplette.polygenicons.ui.theme.PgTheme
import it.triplette.polygenicons.ui.theme.isDark

/** The app, and the entry third-party launchers open when they list the icon pack. */
class MainActivity : ComponentActivity() {
    private lateinit var state: IconsState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        state = IconsState(this)
        setContent {
            // System-bar icons follow the app theme, not the system one.
            val dark = isDark(state.theme)
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(bars, bars)
            }
            PgTheme(state.theme) { IconsApp(state) }
        }
    }

    override fun onResume() {
        super.onResume()
        state.resumed = true
        // Shortcuts may have been placed, removed or permitted while we were away.
        state.refresh()
    }

    override fun onPause() {
        super.onPause()
        state.resumed = false
    }
}
