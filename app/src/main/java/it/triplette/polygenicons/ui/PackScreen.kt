package it.triplette.polygenicons.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.data.PreviewShape
import it.triplette.polygenicons.kit.Face
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.kit.Hue
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.ui.components.Caption
import it.triplette.polygenicons.ui.components.Panel
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.Segmented
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgShapes

private const val COLUMNS = 4

@Composable
fun PackScreen(state: IconsState) {
    val c = Pg.colors
    SectionHeader("01", "Pack", note = "${Glyphs.all.size} glyphs · ${Face.entries.size} faces · ${Hue.entries.size} hues")
    Spacer(Modifier.height(10.dp))
    Caption("Set 01 follows the Nothing OS 5.0 clock faces, set 02 makes the glyph the whole icon, set 03 keeps it small and plain. Pick a look, then tap a glyph to dress an app with it.")
    Spacer(Modifier.height(16.dp))

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 18.dp)) {
            StyleControls(state.style, state::updateStyle)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("PREVIEW MASK", Modifier.weight(1f), style = monoStyle(c.textMute, 10.sp, bold = true))
                Segmented(
                    listOf(PreviewShape.HYPER to "HyperOS", PreviewShape.CIRCLE to "Circle"),
                    state.shape,
                    state::updateShape,
                )
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    Glyphs.all.chunked(COLUMNS).forEachIndexed { row, glyphs ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            glyphs.forEachIndexed { col, glyph ->
                val index = row * COLUMNS + col + 1
                val spec = IconSpec(glyph, state.style.face, state.style.hue, state.style.ground, index = index)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(PgShapes.Small)
                        .clickable(role = Role.Button) { state.useGlyph(glyph) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BoxWithConstraints(Modifier.fillMaxWidth(0.82f).aspectRatio(1f)) {
                        IconPreview(spec, maxWidth, state.shape)
                    }
                    Spacer(Modifier.height(6.dp))
                    BasicText(
                        glyph.title.uppercase(),
                        style = monoStyle(c.textDim, 9.sp).copy(textAlign = TextAlign.Center),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            repeat(COLUMNS - glyphs.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(8.dp))
    }
}
