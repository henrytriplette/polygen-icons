package it.triplette.polygenicons.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.ui.components.Hairline
import it.triplette.polygenicons.ui.components.Wordmark
import it.triplette.polygenicons.ui.components.dotGrid
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.theme.Pg

@Composable
fun IconsApp(state: IconsState) {
    val c = Pg.colors
    BackHandler(enabled = state.picking || state.bulkOpen || state.tab != Tab.PACK) {
        when {
            state.picking -> state.picking = false
            state.bulkRun?.running == true -> state.stopBulk()
            state.bulkOpen -> state.bulkOpen = false
            else -> state.tab = Tab.PACK
        }
    }
    Box(Modifier.fillMaxSize().background(c.bg).dotGrid(c.dot)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Wordmark("POLYGEN", "ICONS", Modifier.weight(1f), tag = "NOS 5", size = 20.sp)
                DotClock()
            }
            // Each tab keeps its own scroll position.
            key(state.tab) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                        when (state.tab) {
                            Tab.PACK -> PackScreen(state)
                            Tab.MAKE -> MakeScreen(state)
                            Tab.PINNED -> PinnedScreen(state)
                            Tab.APPLY -> ApplyScreen(state)
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
            TabBar(state.tab) { state.tab = it }
        }
        if (state.picking) AppPicker(state)
        if (state.bulkOpen) BulkSheet(state)
    }
}

/** Index + name in tracked mono; the selected tab wears the red bar on its top edge. */
@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val c = Pg.colors
    Column(Modifier.fillMaxWidth().background(c.bg)) {
        Hairline()
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
            Tab.entries.forEach { tab ->
                val on = tab == selected
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(role = Role.Tab) { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth(0.5f).height(2.dp).background(if (on) c.accent else Color.Transparent))
                    Spacer(Modifier.height(10.dp))
                    BasicText(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = if (on) c.accent else c.textGhost)) { append(tab.index) }
                            append(" ")
                            append(tab.title.uppercase())
                        },
                        style = monoStyle(if (on) c.text else c.textMute, 10.sp, bold = true, tracking = 0.14.em),
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}
