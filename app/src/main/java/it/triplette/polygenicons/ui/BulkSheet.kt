package it.triplette.polygenicons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.data.Apps
import it.triplette.polygenicons.data.InstalledApp
import it.triplette.polygenicons.pin.HyperOs
import it.triplette.polygenicons.ui.components.Caption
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

/** Full-screen sheet over the app: one look, ticked apps, pinned one after another. */
@Composable
fun BulkSheet(state: IconsState) {
    val c = Pg.colors
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if (state.apps == null) state.apps = withContext(Dispatchers.IO) { Apps.load(context) }
        state.pickUndressed()
    }
    val apps = state.apps
    val running = state.bulkRun?.running == true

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
            SectionHeader("02", "Dress many", Modifier.weight(1f), note = apps?.let { "${state.bulkPicked.size} of ${it.size}" })
            if (!running) PillButton("Close", { state.bulkOpen = false }, key = "esc")
        }
        Spacer(Modifier.height(10.dp))
        if (apps == null) {
            Kicker("Reading launcher apps…")
            return
        }
        // The controls leave the list during a run; without this the list stays anchored past them.
        val list = rememberLazyListState()
        LaunchedEffect(running) { list.scrollToItem(0) }
        LazyColumn(Modifier.fillMaxWidth().weight(1f), state = list) {
            if (!running) {
                item(key = "controls") {
                    Caption("One look for every ticked app. Each becomes a shortcut, and the original icons stay where they are.")
                    Spacer(Modifier.height(16.dp))
                    StyleControls(state.style, state::updateStyle)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton("Undressed", state::pickUndressed)
                        PillButton("All", { state.bulkPicked = apps.map { it.packageName }.toSet() })
                        PillButton("None", { state.bulkPicked = emptySet() })
                    }
                    Spacer(Modifier.height(12.dp))
                    Hairline()
                }
            }
            items(apps, key = { it.packageName }) { app ->
                BulkRow(app, state, enabled = !running)
                Hairline()
            }
        }
        Spacer(Modifier.height(12.dp))
        BulkFooter(state)
    }
}

@Composable
private fun BulkRow(app: InstalledApp, state: IconsState, enabled: Boolean) {
    val c = Pg.colors
    val on = app.packageName in state.bulkPicked
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = on, enabled = enabled, role = Role.Checkbox) {
                state.bulkPicked = if (it) state.bulkPicked + app.packageName else state.bulkPicked - app.packageName
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(PgShapes.Small)
                .background(if (on) c.accent else Color.Transparent)
                .border(1.dp, if (on) c.accent else c.line, PgShapes.Small),
        )
        Spacer(Modifier.width(12.dp))
        IconPreview(state.bulkIcon(app).spec(), 40.dp, state.shape)
        Spacer(Modifier.width(12.dp))
        BasicText(app.label, Modifier.weight(1f), style = sansStyle(if (on) c.text else c.textMute, 15.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (state.isOnHome(app)) {
            Spacer(Modifier.width(8.dp))
            Tag("On home", accent = false)
        } else if (app.mapped == null) {
            Spacer(Modifier.width(8.dp))
            Tag("Initial", accent = false)
        }
    }
}

/** Progress while running; otherwise how the last run ended and what to press next. */
@Composable
private fun BulkFooter(state: IconsState) {
    val c = Pg.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val run = state.bulkRun
    val left = state.bulkPicked.size

    if (run?.running == true) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(c.line)) {
            Box(Modifier.fillMaxWidth(run.done / run.total.toFloat()).height(2.dp).background(c.accent))
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                "%02d/%02d · %s".format(run.done + 1, run.total, run.current?.label.orEmpty()),
                Modifier.weight(1f),
                style = monoStyle(c.text, 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(10.dp))
            PillButton("Stop", state::stopBulk)
        }
        return
    }

    val name = run?.current?.label
    val message = when (run?.end) {
        null -> null
        BulkEnd.DONE -> "Done: ${run.placed} new, ${run.redrawn} redrawn."
        BulkEnd.STOPPED -> "Stopped. $left left, still ticked."
        BulkEnd.DISMISSED -> "$name wasn't added: its prompt was dismissed. $left left, still ticked."
        BulkEnd.MISSED ->
            if (HyperOs.isXiaomi) "$name didn't land. HyperOS may need Allow shortcuts. $left left, still ticked."
            else "$name didn't reach the home screen. $left left, still ticked."
        BulkEnd.UNSUPPORTED -> "This launcher doesn't take pinned shortcuts. Use the icon pack from 04 · Apply."
    }
    message?.let {
        BasicText(it, style = monoStyle(c.accent, 11.sp).copy(lineHeight = 17.sp))
        Spacer(Modifier.height(12.dp))
    }

    val gated = state.shortcutsAllowed == false
    if (gated && run == null) {
        Notice("HyperOS needs one switch first: Other permissions → Home screen shortcuts → Allow. Come back here and pin.")
        Spacer(Modifier.height(12.dp))
    }
    val pinLabel = if (run == null || run.end == BulkEnd.DONE) "Pin $left ${if (left == 1) "app" else "apps"}" else "Continue · $left"
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (gated) {
            PillButton("Allow shortcuts", { HyperOs.openPermissions(context) }, primary = true, key = "1")
            Spacer(Modifier.width(10.dp))
            PillButton("Pin anyway", { state.startBulk(scope) }, enabled = left > 0)
        } else if (run?.end == BulkEnd.DONE && left == 0) {
            PillButton("See pinned", {
                state.bulkOpen = false
                state.tab = Tab.PINNED
            }, primary = true)
        } else {
            PillButton(pinLabel, { state.startBulk(scope) }, primary = true, enabled = left > 0, key = "↵")
        }
    }
}
