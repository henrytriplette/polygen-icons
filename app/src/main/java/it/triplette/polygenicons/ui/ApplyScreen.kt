package it.triplette.polygenicons.ui

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.R
import it.triplette.polygenicons.data.Apps
import it.triplette.polygenicons.data.ThemeMode
import it.triplette.polygenicons.kit.AppMap
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.pin.HyperOs
import it.triplette.polygenicons.pin.Launcher
import it.triplette.polygenicons.pin.Shortcuts
import it.triplette.polygenicons.ui.components.AccentRule
import it.triplette.polygenicons.ui.components.Caption
import it.triplette.polygenicons.ui.components.Kicker
import it.triplette.polygenicons.ui.components.Panel
import it.triplette.polygenicons.ui.components.PillButton
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.Segmented
import it.triplette.polygenicons.ui.components.SettingRow
import it.triplette.polygenicons.ui.components.Tag
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgFonts

@Composable
fun ApplyScreen(state: IconsState) {
    val c = Pg.colors
    val context = LocalContext.current
    val launcher = Launcher.entries.firstOrNull { it.packageName == state.defaultLauncher }
    SectionHeader("04", "Apply", note = "this phone · launchers")
    Spacer(Modifier.height(16.dp))

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 18.dp)) {
            Kicker("This phone", color = c.accent)
            Spacer(Modifier.height(10.dp))
            BasicText(
                HyperOs.deviceName.uppercase(),
                style = TextStyle(fontFamily = PgFonts.Display, fontWeight = FontWeight.Black, fontSize = 26.sp, color = c.text),
            )
            Spacer(Modifier.height(6.dp))
            Kicker(listOfNotNull(HyperOs.osName, "Android ${Build.VERSION.RELEASE}").joinToString(" · "), size = 9.sp)
            Spacer(Modifier.height(14.dp))
            AccentRule()
            Spacer(Modifier.height(12.dp))
            Caption(
                when {
                    launcher == Launcher.HYPEROS -> "Default launcher is HyperOS's System Launcher. It ignores icon packs, so dress apps as pinned shortcuts in 02 · Make, then hide or folder the originals."
                    launcher != null -> "Default launcher is ${launcher.title}. It reads icon packs: apply the pack below, or pin single shortcuts from 02 · Make."
                    else -> "Default launcher: ${state.defaultLauncher ?: "unknown"}. If it reads icon packs, pick Polygen Icons in its settings; otherwise pin shortcuts from 02 · Make."
                },
            )
        }
    }

    Spacer(Modifier.height(24.dp))
    SectionHeader("04.1", "Shortcuts", note = "the route that works everywhere")
    Spacer(Modifier.height(4.dp))
    SettingRow("Pinned shortcuts", if (Shortcuts.supported(context)) "Default launcher accepts them" else "Default launcher refuses them") {
        Tag(if (Shortcuts.supported(context)) "Ready" else "Unsupported", accent = !Shortcuts.supported(context))
    }
    if (HyperOs.isXiaomi) {
        SettingRow("Home screen shortcuts", "HyperOS permission for this app") {
            when (state.shortcutsAllowed) {
                true -> Tag("Allowed", accent = false)
                false -> PillButton("Allow", { HyperOs.openPermissions(context) }, primary = true)
                null -> PillButton("Check", { HyperOs.openPermissions(context) })
            }
        }
    }

    Spacer(Modifier.height(24.dp))
    SectionHeader("04.2", "Icon pack", note = "${Glyphs.all.size} icons · ${AppMap.entries.sumOf { it.components.size }} apps")
    Spacer(Modifier.height(10.dp))
    Caption("The static pack ships the Matrix face in red on black. Apps it doesn't know sit on the dot plate at 58%.")
    Spacer(Modifier.height(4.dp))
    Launcher.entries.filter { it.readsPacks }.forEach { l ->
        val installed = Apps.isInstalled(context, l.packageName)
        val isDefault = l.packageName == state.defaultLauncher
        SettingRow(l.title, if (isDefault) "default · ${l.note}" else l.note) {
            if (installed) {
                PillButton("Apply", { l.applyIntent(context)?.let { runCatching { context.startActivity(it) } } }, primary = isDefault)
            } else {
                PillButton("Get", { runCatching { context.startActivity(l.storeIntent()) } })
            }
        }
    }

    Spacer(Modifier.height(24.dp))
    SectionHeader("04.3", "App")
    Spacer(Modifier.height(4.dp))
    SettingRow("Theme", "App surface") {
        Segmented(
            listOf(ThemeMode.SYSTEM to "Sys", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark"),
            state.theme,
            state::updateTheme,
        )
    }

    Spacer(Modifier.height(24.dp))
    Licenses()
}

@Composable
private fun Licenses() {
    val c = Pg.colors
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    SettingRow("Fonts", "Doto · Space Mono · Space Grotesk — SIL OFL 1.1") {
        PillButton(if (open) "Hide" else "Read", { open = !open })
    }
    if (open) {
        val text = remember { context.resources.openRawResource(R.raw.licenses).bufferedReader().use { it.readText() } }
        Spacer(Modifier.height(12.dp))
        BasicText(text, style = monoStyle(c.textDim, 10.sp).copy(lineHeight = 15.sp))
    }
}
