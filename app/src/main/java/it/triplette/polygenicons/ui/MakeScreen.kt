package it.triplette.polygenicons.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import it.triplette.polygenicons.data.InstalledApp
import it.triplette.polygenicons.kit.Glyph
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.pin.HyperOs
import it.triplette.polygenicons.ui.components.AccentRule
import it.triplette.polygenicons.ui.components.Caption
import it.triplette.polygenicons.ui.components.Kicker
import it.triplette.polygenicons.ui.components.Panel
import it.triplette.polygenicons.ui.components.PillButton
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.Tag
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.components.sansStyle
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgShapes

@Composable
fun MakeScreen(state: IconsState) {
    val c = Pg.colors
    val context = LocalContext.current
    val target = state.target
    SectionHeader("02", "Make", note = "pinned shortcut · any launcher")
    Spacer(Modifier.height(10.dp))
    Caption(
        if (HyperOs.isXiaomi) "HyperOS's launcher takes no icon packs, so icons go on as shortcuts: pick an app, dress it, pin it next to (or instead of) the original."
        else "Pick an app, dress it, and pin it to the home screen as a shortcut.",
    )
    Spacer(Modifier.height(12.dp))
    PillButton("Dress many apps", state::openBulk)
    Spacer(Modifier.height(16.dp))

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 18.dp)) {
            Kicker(if (target == null) "No app yet" else "Before → after", color = c.accent)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OriginalIcon(target, Modifier.size(56.dp))
                BasicText("  →  ", style = monoStyle(c.textGhost, 14.sp))
                IconPreview(state.draftSpec, 132.dp, state.shape)
            }
            Spacer(Modifier.height(16.dp))
            AccentRule()
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    BasicText(target?.label ?: "Choose the app to dress", style = sansStyle(c.text, 17.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(3.dp))
                    Kicker(target?.packageName ?: "every launchable app on this phone", size = 9.sp)
                }
                Spacer(Modifier.width(10.dp))
                PillButton(if (target == null) "Choose" else "Change", { state.picking = true }, primary = target == null)
            }
        }
    }

    Spacer(Modifier.height(22.dp))
    Kicker("Glyph")
    Spacer(Modifier.height(8.dp))
    GlyphStrip(state)

    Spacer(Modifier.height(20.dp))
    StyleControls(state.style, state::updateStyle)

    Spacer(Modifier.height(20.dp))
    Kicker("Label")
    Spacer(Modifier.height(8.dp))
    BasicTextField(
        value = state.label,
        onValueChange = { state.label = it.take(24) },
        singleLine = true,
        textStyle = sansStyle(c.text, 15.sp),
        cursorBrush = SolidColor(c.accent),
        modifier = Modifier
            .fillMaxWidth()
            .clip(PgShapes.Small)
            .background(c.panel2)
            .border(1.dp, c.line, PgShapes.Small)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        decorationBox = { inner ->
            if (state.label.isEmpty()) BasicText(target?.label ?: "Shown under the icon", style = sansStyle(c.textGhost, 15.sp))
            inner()
        },
    )

    // HyperOS's own prompt denies itself after three seconds, so send people to the permanent
    // switch first and keep the racy prompt as the fallback.
    val gated = state.shortcutsAllowed == false
    if (gated) {
        Spacer(Modifier.height(18.dp))
        Notice("HyperOS needs one switch first: Other permissions → Home screen shortcuts → Allow. Come back here and pin.")
    }

    Spacer(Modifier.height(22.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (gated) {
            PillButton("Allow shortcuts", { HyperOs.openPermissions(context) }, primary = true, key = "1")
            Spacer(Modifier.width(10.dp))
            PillButton("Pin anyway", state::pin, enabled = target != null)
        } else {
            PillButton(
                if (state.isOnHome(target)) "Update on home" else "Pin to home",
                state::pin,
                primary = true,
                enabled = target != null,
                key = "↵",
            )
        }
        if (state.isOnHome(target)) {
            Spacer(Modifier.width(10.dp))
            Tag("On home", accent = false)
        }
    }
    state.notice?.let {
        Spacer(Modifier.height(12.dp))
        BasicText(it, style = monoStyle(c.accent, 11.sp).copy(lineHeight = 17.sp))
    }
}

/** The app's own icon, for the before/after read. */
@Composable
private fun OriginalIcon(app: InstalledApp?, modifier: Modifier) {
    val c = Pg.colors
    val context = LocalContext.current
    val bitmap = remember(app?.packageName) { app?.icon(context)?.toBitmap(144, 144)?.asImageBitmap() }
    if (bitmap != null) {
        Image(bitmap, app?.label, modifier)
    } else {
        Box(modifier.border(1.dp, c.line, PgShapes.Small), contentAlignment = Alignment.Center) {
            BasicText("?", style = monoStyle(c.textGhost, 16.sp))
        }
    }
}

/** AUTO (the app map's choice), then the whole library, then the app's initial. */
@Composable
private fun GlyphStrip(state: IconsState) {
    val c = Pg.colors
    val auto = state.target?.glyph
    val initial = Glyphs.letter(state.label.trim().firstOrNull() ?: state.target?.label?.firstOrNull() ?: 'A')
    val options: List<Pair<Glyph?, String>> =
        listOf<Pair<Glyph?, String>>(null to "Auto") + Glyphs.all.map { it to it.title } + listOf(initial to "Initial")
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (glyph, title) ->
            val on = state.glyph?.id == glyph?.id
            val shown = glyph ?: auto ?: Glyphs.POLYGEN
            Column(
                Modifier
                    .clip(PgShapes.Small)
                    .border(1.dp, if (on) c.accent else Color.Transparent, PgShapes.Small)
                    .background(if (on) c.accentSoft else Color.Transparent)
                    .clickable(role = Role.RadioButton) { state.glyph = glyph }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconPreview(
                    IconSpec(shown, state.style.face, state.style.hue, state.style.ground, IconSpec.codeFor(title)),
                    44.dp,
                    state.shape,
                )
                Spacer(Modifier.height(4.dp))
                BasicText(title.uppercase().take(8), style = monoStyle(if (on) c.text else c.textMute, 8.sp, bold = true))
            }
        }
    }
}
