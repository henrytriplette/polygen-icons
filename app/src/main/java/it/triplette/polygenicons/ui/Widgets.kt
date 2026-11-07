package it.triplette.polygenicons.ui

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.triplette.polygenicons.data.PreviewShape
import it.triplette.polygenicons.data.Style
import it.triplette.polygenicons.kit.Face
import it.triplette.polygenicons.kit.FaceSet
import it.triplette.polygenicons.kit.Ground
import it.triplette.polygenicons.kit.Hue
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.render.IconPainter
import it.triplette.polygenicons.render.marks
import it.triplette.polygenicons.ui.components.Kicker
import it.triplette.polygenicons.ui.components.Segmented
import it.triplette.polygenicons.ui.components.monoStyle
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgFonts
import it.triplette.polygenicons.ui.theme.PgShapes
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * An icon as the launcher will show it: the visible window, masked. A hairline traces the mask so
 * a black-ground icon still reads as a shape on the black app surface.
 */
@Composable
fun IconPreview(spec: IconSpec, size: Dp, shape: PreviewShape, modifier: Modifier = Modifier) {
    val marks = remember(spec) { spec.marks() }
    val outline = Pg.colors.lineStrong
    Canvas(modifier.size(size).semantics { contentDescription = spec.glyph.title }) {
        drawIntoCanvas { IconPainter.drawMasked(it.nativeCanvas, spec, this.size.width, shape, marks) }
        drawPath(IconPainter.maskPath(this.size.width, shape).asComposePath(), outline, style = Stroke(1.dp.toPx()))
    }
}

/** Hours and minutes in Doto, the colon in red: the clockface the icons come from. */
@Composable
fun DotClock(modifier: Modifier = Modifier, size: TextUnit = 22.sp) {
    val c = Pg.colors
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000 - now % 60_000)
        }
    }
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val h = cal.get(if (DateFormat.is24HourFormat(context)) Calendar.HOUR_OF_DAY else Calendar.HOUR).let { if (it == 0 && !DateFormat.is24HourFormat(context)) 12 else it }
    val m = cal.get(Calendar.MINUTE)
    BasicText(
        buildAnnotatedString {
            append("%02d".format(h))
            withStyle(SpanStyle(color = c.accent)) { append(":") }
            append("%02d".format(m))
        },
        modifier,
        style = TextStyle(fontFamily = PgFonts.Display, fontWeight = FontWeight.Black, fontSize = size, color = c.text),
    )
}

/** Face · hue · ground: the three choices every icon is made of. */
@Composable
fun StyleControls(style: Style, onStyle: (Style) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        FaceSet.entries.forEach { set ->
            Kicker("${set.index} · ${set.title}")
            Spacer(Modifier.height(8.dp))
            Segmented(
                Face.entries.filter { it.set == set }.map { it to it.title },
                style.face,
                { onStyle(style.copy(face = it)) },
                Modifier.horizontalScroll(rememberScrollState()),
            )
            Spacer(Modifier.height(10.dp))
        }
        Kicker(style.face.caption, size = 9.sp, color = Pg.colors.textGhost)
        Spacer(Modifier.height(16.dp))
        Kicker("Hue")
        Spacer(Modifier.height(8.dp))
        HueSwatches(style.hue, style.ground) { onStyle(style.copy(hue = it)) }
        Spacer(Modifier.height(16.dp))
        Kicker("Ground")
        Spacer(Modifier.height(8.dp))
        Segmented(Ground.entries.map { it to it.title }, style.ground, { onStyle(style.copy(ground = it)) })
    }
}

/** Nothing OS 5.0's eight clock hues, plus mono. Square, like everything clickable here. */
@Composable
fun HueSwatches(selected: Hue, ground: Ground, onSelect: (Hue) -> Unit) {
    val c = Pg.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Hue.entries.forEach { hue ->
            val on = hue == selected
            Box(
                Modifier
                    .weight(1f)
                    .widthIn(max = 36.dp)
                    .aspectRatio(1f)
                    .clip(PgShapes.Small)
                    .border(if (on) 2.dp else 1.dp, if (on) c.text else c.line, PgShapes.Small)
                    .clickable(role = Role.RadioButton) { onSelect(hue) }
                    .semantics { contentDescription = hue.title }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (hue == Hue.MONO) {
                    Row(Modifier.fillMaxSize().clip(SwatchShape)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF0A0A0A)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFFF4F4F4)))
                    }
                } else {
                    Box(Modifier.fillMaxSize().clip(SwatchShape).background(Color(hue.on(ground))))
                }
            }
        }
    }
}

private val SwatchShape = RoundedCornerShape(4.dp)

/** Soft red callout: something needs the user before it can work. */
@Composable
fun Notice(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val c = Pg.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(PgShapes.Small)
            .background(c.accentSoft)
            .border(1.dp, c.accent.copy(alpha = 0.5f), PgShapes.Small)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(text, Modifier.weight(1f), style = monoStyle(c.text, 11.sp).copy(lineHeight = 17.sp))
        if (action != null) {
            Spacer(Modifier.width(12.dp))
            action()
        }
    }
}

/** Quiet empty state: one dim mono line. */
@Composable
fun Empty(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text,
        modifier.fillMaxWidth().border(1.dp, Pg.colors.line, PgShapes.Small).padding(18.dp),
        style = monoStyle(Pg.colors.textMute, 11.sp),
    )
}
