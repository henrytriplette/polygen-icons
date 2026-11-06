package it.triplette.polygenicons.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import it.triplette.polygenicons.data.Apps
import it.triplette.polygenicons.data.InstalledApp
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.ui.components.Hairline
import it.triplette.polygenicons.ui.components.Kicker
import it.triplette.polygenicons.ui.components.PillButton
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.Tag
import it.triplette.polygenicons.ui.components.dotGrid
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.components.sansStyle
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgShapes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Full-screen sheet over the app: every launchable app, searchable, with the glyph it would wear. */
@Composable
fun AppPicker(state: IconsState) {
    val c = Pg.colors
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (state.apps == null) state.apps = withContext(Dispatchers.IO) { Apps.load(context) }
    }
    val apps = state.apps
    val shown = remember(apps, query) {
        val q = query.trim().lowercase()
        apps.orEmpty().filter { q.isEmpty() || q in it.label.lowercase() || q in it.packageName }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(c.bg)
            .dotGrid(c.dot)
            .clickable(enabled = false) {}
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader("02", "Choose app", Modifier.weight(1f), note = apps?.let { "${it.size} apps" })
            PillButton("Close", { state.picking = false }, key = "esc")
        }
        Spacer(Modifier.height(14.dp))
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = monoStyle(c.text, 13.sp),
            cursorBrush = SolidColor(c.accent),
            modifier = Modifier
                .fillMaxWidth()
                .clip(PgShapes.Small)
                .background(c.panel2)
                .border(1.dp, c.line, PgShapes.Small)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) BasicText("search name or package…", style = monoStyle(c.textGhost, 13.sp))
                inner()
            },
        )
        Spacer(Modifier.height(10.dp))
        if (apps == null) {
            Kicker("Reading launcher apps…")
            return
        }
        Hairline()
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(shown, key = { it.packageName }) { app ->
                AppRow(app, state) { state.choose(app) }
                Hairline()
            }
        }
    }
}

@Composable
private fun AppRow(app: InstalledApp, state: IconsState, onClick: () -> Unit) {
    val c = Pg.colors
    val context = LocalContext.current
    val original = remember(app.packageName) { app.icon(context)?.toBitmap(96, 96)?.asImageBitmap() }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (original != null) Image(original, null, Modifier.size(36.dp)) else Spacer(Modifier.size(36.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            BasicText(app.label, style = sansStyle(c.text, 15.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            BasicText(app.packageName, style = monoStyle(c.textMute, 9.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (state.isOnHome(app)) {
            Tag("On home", accent = false)
            Spacer(Modifier.width(8.dp))
        } else if (app.mapped == null) {
            Tag("Initial", accent = false)
            Spacer(Modifier.width(8.dp))
        }
        IconPreview(
            IconSpec(app.glyph, state.style.face, state.style.hue, state.style.ground, IconSpec.codeFor(app.label)),
            36.dp,
            state.shape,
        )
    }
}
