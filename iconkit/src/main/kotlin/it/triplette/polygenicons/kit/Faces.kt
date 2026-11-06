package it.triplette.polygenicons.kit

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The four icon faces, each after a Nothing OS 5.0 lock-screen clock:
 * the dot-matrix display, Gooey's fluid numerals, Micrographics' hardware dial and the
 * segmented analogue ring. Every face puts one accent mark at twelve o'clock.
 */
enum class Face(val title: String, val caption: String) {
    MATRIX("Matrix", "dot-matrix display · lit cells on a ghost grid"),
    GOOEY("Gooey", "fluid shapes · cells melt into each other"),
    MICRO("Micro", "micrographics · hardware dial with micro labels"),
    SEGMENT("Segment", "segmented analogue ring · glyph at the hub"),
}

data class IconSpec(
    val glyph: Glyph,
    val face: Face = Face.MATRIX,
    val hue: Hue = Hue.RED,
    val ground: Ground = Ground.DARK,
    /** Micrographics label, up to four characters. */
    val code: String = codeFor(glyph.title),
    /** Micrographics index read-out. */
    val index: Int = 1,
) {
    val palette: IconPalette get() = palette(ground, hue)

    companion object {
        /** `Camera` → `CAM`, `X` → `X`, `YT Music` → `YTM`. */
        fun codeFor(label: String): String =
            label.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(3).ifEmpty { "APP" }
    }
}

object IconComposer {
    private const val C = ICON_CENTER

    fun compose(spec: IconSpec): List<Mark> = when (spec.face) {
        Face.MATRIX -> matrix(spec.glyph)
        Face.GOOEY -> gooey(spec.glyph)
        Face.MICRO -> micro(spec)
        Face.SEGMENT -> segment(spec.glyph)
    }

    // --- MATRIX: lit dots over the unlit grid of the display ---------------------------------

    private fun matrix(glyph: Glyph): List<Mark> {
        val pitch = 3.9f * glyph.scale
        val marks = mutableListOf<Mark>()
        // Ghost grid aligned to the glyph's own cells, clipped to a disc.
        val span = (30f / pitch).toInt() + 1
        val baseCol = glyph.midCol.toInt()
        val baseRow = glyph.midRow.toInt()
        for (row in baseRow - span..baseRow + span + 1) {
            for (col in baseCol - span..baseCol + span + 1) {
                if (glyph.isLit(col, row)) continue
                val x = cellX(glyph, col, pitch)
                val y = cellY(glyph, row, pitch)
                if (hypot(x - C, y - C) > 29.5f || y < 26f) continue
                marks += Dot(x, y, pitch * 0.14f, Ink.GHOST)
            }
        }
        glyph.cells.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * 0.38f, if (it.accent) Ink.ACCENT else Ink.FG)
        }
        marks += Dot(C, 21.5f, 1.7f, Ink.ACCENT)
        return marks
    }

    // --- GOOEY: fat cells bridged to their neighbours, so the glyph reads as one fluid shape ---

    private fun gooey(glyph: Glyph): List<Mark> {
        val pitch = 4.2f * glyph.scale
        val r = pitch * 0.55f
        val marks = mutableListOf<Mark>()
        val neighbours = listOf(1 to 0, 0 to 1, 1 to 1, -1 to 1)
        glyph.cells.forEach { cell ->
            val x = cellX(glyph, cell.col, pitch)
            val y = cellY(glyph, cell.row, pitch)
            marks += Dot(x, y, r, Ink.ACCENT)
            neighbours.forEach { (dc, dr) ->
                val diagonal = dc != 0 && dr != 0
                // A diagonal only bridges a true diagonal stroke; inside a corner it would fill the notch.
                val corner = diagonal && (glyph.isLit(cell.col + dc, cell.row) || glyph.isLit(cell.col, cell.row + dr))
                if (glyph.isLit(cell.col + dc, cell.row + dr) && !corner) {
                    marks += Line(
                        x, y, cellX(glyph, cell.col + dc, pitch), cellY(glyph, cell.row + dr, pitch),
                        width = r * if (diagonal) 1.7f else 2f, round = true, ink = Ink.ACCENT,
                    )
                }
            }
        }
        // Accent cells become the one light droplet inside the goo.
        glyph.cells.filter { it.accent }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * 0.3f, Ink.FG)
        }
        marks += Dot(C, 20.5f, 2.1f, Ink.FG)
        return marks
    }

    // --- MICRO: Micrographics, a hardware dial with tick ring, micro labels and a square-cell glyph

    private fun micro(spec: IconSpec): List<Mark> {
        val glyph = spec.glyph
        val marks = mutableListOf<Mark>()
        marks += Arc(C, C, 31.5f, 0f, 360f, 0.6f, round = false, ink = Ink.LINE)
        for (i in 0 until 60) {
            val major = i % 5 == 0
            val (inner, width, ink) = when {
                i == 0 -> Triple(24.2f, 1.5f, Ink.ACCENT)
                major -> Triple(26.4f, 0.9f, Ink.FG)
                else -> Triple(28.2f, 0.5f, Ink.DIM)
            }
            val a = Math.toRadians(i * 6.0 - 90.0)
            val ca = cos(a).toFloat()
            val sa = sin(a).toFloat()
            marks += Line(C + ca * inner, C + sa * inner, C + ca * 29.6f, C + sa * 29.6f, width, round = false, ink = ink)
        }
        // Registration crosses at three and nine o'clock.
        listOf(C - 21f, C + 21f).forEach { x ->
            marks += Line(x - 1.6f, C, x + 1.6f, C, 0.5f, round = false, ink = Ink.DIM)
            marks += Line(x, C - 1.6f, x, C + 1.6f, 0.5f, round = false, ink = Ink.DIM)
        }
        marks += microText(spec.code.take(4), C, C - 18.5f, 0.62f, Ink.DIM)
        marks += microText("%02d".format(spec.index.coerceIn(0, 99)), C, C + 18.5f, 0.62f, Ink.FG)

        val pitch = 2.5f * glyph.scale
        glyph.cells.forEach {
            val s = pitch * 0.74f
            marks += Block(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), s, s, s * 0.18f, if (it.accent) Ink.ACCENT else Ink.FG)
        }
        return marks
    }

    // --- SEGMENT: twelve arc segments, a run of them lit from twelve o'clock -------------------

    private fun segment(glyph: Glyph): List<Mark> {
        val marks = mutableListOf<Mark>()
        val lit = 3 + abs(glyph.id.hashCode()) % 6
        for (i in 0 until 12) {
            val ink = when {
                i == 0 -> Ink.ACCENT
                i <= lit -> Ink.FG
                else -> Ink.LINE
            }
            marks += Arc(C, C, 29f, -90f - 11.5f + i * 30f, 23f, 4.2f, round = false, ink = ink)
        }
        marks += Arc(C, C, 23.6f, 0f, 360f, 0.5f, round = false, ink = Ink.GHOST)
        val pitch = 2.7f * glyph.scale
        glyph.cells.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * 0.4f, if (it.accent) Ink.ACCENT else Ink.FG)
        }
        return marks
    }

    // --- helpers --------------------------------------------------------------------------------

    private fun cellX(glyph: Glyph, col: Int, pitch: Float) = C + (col - glyph.midCol) * pitch
    private fun cellY(glyph: Glyph, row: Int, pitch: Float) = C + (row - glyph.midRow) * pitch

    /** Tiny 5×7 text as square dots, centred on [cx],[cy]. */
    fun microText(text: String, cx: Float, cy: Float, pitch: Float, ink: Ink): List<Mark> {
        val advance = DotFont.WIDTH + 1
        val width = (text.length * advance - 1) * pitch
        val left = cx - width / 2f + pitch / 2f
        val top = cy - (DotFont.HEIGHT - 1) * pitch / 2f
        val s = pitch * 0.86f
        val marks = mutableListOf<Mark>()
        text.forEachIndexed { i, ch ->
            for (row in 0 until DotFont.HEIGHT) for (col in 0 until DotFont.WIDTH) {
                if (DotFont.isLit(ch, col, row)) {
                    marks += Block(left + (i * advance + col) * pitch, top + row * pitch, s, s, 0f, ink)
                }
            }
        }
        return marks
    }
}
