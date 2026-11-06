package it.triplette.polygenicons.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.ui.components.Caption
import it.triplette.polygenicons.ui.components.Hairline
import it.triplette.polygenicons.ui.components.Kicker
import it.triplette.polygenicons.ui.components.PillButton
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.Tag
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.components.sansStyle
import it.triplette.polygenicons.ui.theme.Pg

@Composable
fun PinnedScreen(state: IconsState) {
    val c = Pg.colors
    val live = state.pinned.count { it.id in state.onHome }
    var result by remember { mutableStateOf<String?>(null) }
    SectionHeader("03", "Pinned", note = "$live on home")
    Spacer(Modifier.height(10.dp))
    Caption("Shortcuts this app has dressed. Tap one to edit it; restyle them all at once with the current look.")
    Spacer(Modifier.height(16.dp))

    if (state.pinned.isEmpty()) {
        Empty("No icons pinned yet. Make one in 02 · Make.")
        return
    }

    Hairline()
    state.pinned.forEachIndexed { i, icon ->
        val onHome = icon.id in state.onHome
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { state.edit(icon) }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText("%02d".format(i + 1), style = monoStyle(if (onHome) c.accent else c.textGhost, 10.sp, bold = true))
            Spacer(Modifier.width(12.dp))
            IconPreview(icon.spec(), 44.dp, state.shape)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                BasicText(icon.label, style = sansStyle(c.text, 15.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Kicker("${icon.glyph.title} · ${icon.style.face.title} · ${icon.style.hue.title}", size = 9.sp)
            }
            Tag(if (onHome) "On home" else "Not on home", accent = onHome)
        }
        Hairline()
    }

    Spacer(Modifier.height(20.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        PillButton("Restyle all", {
            val n = state.restyleAll()
            result = "Redrew $n on the home screen as ${state.style.face.title} · ${state.style.hue.title}."
        }, primary = true)
        if (live < state.pinned.size) {
            Spacer(Modifier.width(10.dp))
            PillButton("Forget missing", { state.forgetRemoved() })
        }
    }
    Spacer(Modifier.height(10.dp))
    Kicker("Restyle uses the face · hue · ground set in 01 · Pack", size = 9.sp, color = c.textGhost)
    result?.let {
        Spacer(Modifier.height(12.dp))
        BasicText(it, style = monoStyle(c.accent, 11.sp))
    }
}
