package it.triplette.polygenicons.kit

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Faces come in sets of four that share a source. */
enum class FaceSet(val index: String, val title: String, val caption: String) {
    CLOCK("01", "Clock", "after the Nothing OS 5.0 lock-screen clocks"),
    BOLD("02", "Bold", "icon-first · one big glyph, no dial"),
    QUIET("03", "Quiet", "minimal · a small glyph on a plain ground"),
}

/**
 * The icon faces. Set 01 follows the Nothing OS 5.0 lock-screen clocks: the dot-matrix display,
 * Gooey's fluid numerals, Micrographics' hardware dial and the segmented analogue ring, each with
 * one accent mark at twelve o'clock. Set 02 drops the dial: the glyph, fitted to one box, is the
 * whole icon, as a punched tile, a riso print, a neon tube or a pop-art halftone. Set 03 takes
 * everything else away too: a small glyph with air around it, as drawn line art, fine dots, a tonal
 * plate or one flat shape.
 */
enum class Face(val title: String, val caption: String, val set: FaceSet) {
    MATRIX("Matrix", "dot-matrix display · lit cells on a ghost grid", FaceSet.CLOCK),
    GOOEY("Gooey", "fluid shapes · cells melt into each other", FaceSet.CLOCK),
    MICRO("Micro", "micrographics · hardware dial with micro labels", FaceSet.CLOCK),
    SEGMENT("Segment", "segmented analogue ring · glyph at the hub", FaceSet.CLOCK),
    TILE("Tile", "hue plate · the glyph punched out in square cells", FaceSet.BOLD),
    RISO("Riso", "two-colour print · the hue lands off register", FaceSet.BOLD),
    NEON("Neon", "one glowing tube down the middle of every stroke", FaceSet.BOLD),
    POP("Pop", "halftone sun behind a solid, keylined glyph", FaceSet.BOLD),
    LINE("Line", "drawn line art · a single mark of the hue", FaceSet.QUIET),
    DOT("Dot", "fine dots on a bare ground · no grid, no marker", FaceSet.QUIET),
    TONE("Tone", "tone on tone · line art in the hue on a tinted ground", FaceSet.QUIET),
    FLAT("Flat", "one flat shape in the hue · nothing else", FaceSet.QUIET),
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
        Face.TILE -> tile(spec.glyph)
        Face.RISO -> riso(spec)
        Face.NEON -> neon(spec)
        Face.POP -> pop(spec.glyph)
        Face.LINE -> line(spec.glyph)
        Face.DOT -> dot(spec.glyph)
        Face.TONE -> tone(spec.glyph)
        Face.FLAT -> flat(spec)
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
        glyph.cells.forEach { cell ->
            val x = cellX(glyph, cell.col, pitch)
            val y = cellY(glyph, cell.row, pitch)
            marks += Dot(x, y, r, Ink.ACCENT)
            bridges(glyph, cell).forEach { (dc, dr) ->
                val diagonal = dc != 0 && dr != 0
                marks += Line(
                    x, y, cellX(glyph, cell.col + dc, pitch), cellY(glyph, cell.row + dr, pitch),
                    width = r * if (diagonal) 1.7f else 2f, round = true, ink = Ink.ACCENT,
                )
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

    // --- set 02 · Bold: the glyph is the icon. One fitted size, no dial, no marker. ---------------

    /** Cell pitch that fits the glyph's lit box into a [box]-unit square, centred. */
    private fun fit(glyph: Glyph, box: Float): Float {
        if (glyph.cells.isEmpty()) return 1f
        val cols = glyph.cells.maxOf { it.col } - glyph.cells.minOf { it.col } + 1
        val rows = glyph.cells.maxOf { it.row } - glyph.cells.minOf { it.row } + 1
        return box / maxOf(cols, rows, 7)
    }

    private fun cells(glyph: Glyph, pitch: Float, size: Float, corner: Float, ink: (Glyph.Cell) -> Ink, dx: Float = 0f, dy: Float = 0f) =
        glyph.cells.map { Block(cellX(glyph, it.col, pitch) + dx, cellY(glyph, it.row, pitch) + dy, size, size, corner, ink(it)) }

    /** Square cells that overlap a hair, so they print as one shape with no seams. */
    private fun solid(glyph: Glyph, pitch: Float, ink: (Glyph.Cell) -> Ink, dx: Float = 0f, dy: Float = 0f) =
        cells(glyph, pitch, pitch * 1.05f, 0f, ink, dx, dy)

    private fun plate(ink: Ink) = Block(C, C, ICON_SIZE, ICON_SIZE, 0f, ink)

    /** TILE: a plate of the hue with the glyph punched out of it in chunky square cells. */
    private fun tile(glyph: Glyph): List<Mark> {
        val pitch = fit(glyph, 46f)
        val marks = mutableListOf<Mark>(plate(Ink.ACCENT))
        marks += cells(glyph, pitch, pitch * 0.84f, pitch * 0.2f, { if (it.accent) Ink.FG else Ink.BG })
        return marks
    }

    /** RISO: two-colour print, the hue plate landing a little off register under the ink. */
    private fun riso(spec: IconSpec): List<Mark> {
        val glyph = spec.glyph
        val pitch = fit(glyph, 44f)
        val off = pitch * 0.3f
        val second = if (spec.hue == Hue.MONO) Ink.DIM else Ink.ACCENT
        val marks = mutableListOf<Mark>()
        marks += solid(glyph, pitch, { second }, dx = off, dy = off)
        marks += solid(glyph, pitch, { if (it.accent) second else Ink.FG }, dx = -off * 0.4f, dy = -off * 0.4f)
        return marks
    }

    /** NEON: one tube run down the middle of every stroke: glow, tube and hot core, nested. */
    private fun neon(spec: IconSpec): List<Mark> {
        val glyph = spec.glyph
        val pitch = fit(glyph, 44f)
        // The core is whichever end of the ground is brightest: white on dark, the wall on light.
        val core = if (spec.ground == Ground.DARK) Ink.FG else Ink.BG
        val marks = mutableListOf<Mark>()
        marks += tube(glyph, pitch, pitch * 1.45f, Ink.TINT)
        marks += tube(glyph, pitch, pitch * 0.74f, Ink.ACCENT)
        marks += tube(glyph, pitch, pitch * 0.26f, core)
        glyph.cells.filter { it.accent }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * 0.34f, core)
        }
        return marks
    }

    /** A stroke of [width] through the cell centres; filled patches of the glyph stay filled. */
    private fun tube(glyph: Glyph, pitch: Float, width: Float, ink: Ink): List<Mark> {
        val marks = mutableListOf<Mark>()
        glyph.cells.forEach { cell ->
            val x = cellX(glyph, cell.col, pitch)
            val y = cellY(glyph, cell.row, pitch)
            marks += Dot(x, y, width / 2f, ink)
            bridges(glyph, cell).forEach { (dc, dr) ->
                marks += Line(x, y, cellX(glyph, cell.col + dc, pitch), cellY(glyph, cell.row + dr, pitch), width, round = true, ink = ink)
            }
            val square = glyph.isLit(cell.col + 1, cell.row) && glyph.isLit(cell.col, cell.row + 1) && glyph.isLit(cell.col + 1, cell.row + 1)
            if (square) marks += Block(x + pitch / 2f, y + pitch / 2f, pitch, pitch, 0f, ink)
        }
        return marks
    }

    /** POP: a halftone sun in the hue behind a solid glyph with a cut-out keyline. */
    private fun pop(glyph: Glyph): List<Mark> {
        val pitch = fit(glyph, 42f)
        val marks = mutableListOf<Mark>()
        val step = 4.4f
        val rowStep = step * 0.866f
        for (j in -10..10) for (i in -10..10) {
            val x = C + i * step + if (j % 2 == 0) 0f else step / 2f
            val y = C + j * rowStep
            val r = step * 0.6f * (1f - hypot(x - C, y - C) / 48f).coerceIn(0f, 1f)
            if (r > 0.5f) marks += Dot(x, y, r, Ink.ACCENT)
        }
        marks += cells(glyph, pitch, pitch * 1.7f, pitch * 0.5f, { Ink.BG })
        marks += solid(glyph, pitch, { Ink.FG })
        glyph.cells.filter { it.accent }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * 0.32f, Ink.ACCENT)
        }
        return marks
    }

    // --- set 03 · Quiet: a small glyph, air around it, and one use of the hue. ---------------------

    /** Smaller than Bold's box, so the ground does half the work. */
    private const val QUIET_BOX = 34f

    /** Stroke and hue-dot sizes for Line, in units of the vector grid. */
    private const val LINE_WIDTH = 1.3f
    private const val LINE_DOT = 1.5f
    private const val TONE_WIDTH = 2f
    private const val TONE_DOT = 1.6f

    /** LINE: the glyph redrawn as vector line art, with one dot of the hue. */
    private fun line(glyph: Glyph): List<Mark> {
        val scale = QUIET_BOX / Strokes.SPAN
        if (Strokes.has(glyph)) return Strokes.draw(glyph, scale, LINE_WIDTH, Ink.FG, Ink.ACCENT, LINE_DOT)
        // Letters have no drawing: run the same stroke through their dot-matrix cells.
        val pitch = fit(glyph, QUIET_BOX)
        val width = LINE_WIDTH * scale
        val marks = mutableListOf<Mark>()
        marks += tube(glyph, pitch, width, Ink.FG)
        glyph.cells.filter { lone(glyph, it) }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), width * 0.8f, Ink.FG)
        }
        glyph.cells.filter { it.accent }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), LINE_DOT * scale, Ink.ACCENT)
        }
        return marks
    }

    /** DOT: the display with everything unlit taken away. */
    private fun dot(glyph: Glyph): List<Mark> {
        val pitch = fit(glyph, QUIET_BOX)
        return glyph.cells.map {
            Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), pitch * if (it.accent) 0.42f else 0.33f, if (it.accent) Ink.ACCENT else Ink.FG)
        }
    }

    /** TONE: the line art in the hue, heavier, on a ground tinted with the same hue. */
    private fun tone(glyph: Glyph): List<Mark> {
        val scale = QUIET_BOX / Strokes.SPAN
        val marks = mutableListOf<Mark>(plate(Ink.TINT))
        if (Strokes.has(glyph)) return marks + Strokes.draw(glyph, scale, TONE_WIDTH, Ink.ACCENT, Ink.FG, TONE_DOT)
        val pitch = fit(glyph, QUIET_BOX)
        marks += tube(glyph, pitch, TONE_WIDTH * scale, Ink.ACCENT)
        glyph.cells.filter { it.accent }.forEach {
            marks += Dot(cellX(glyph, it.col, pitch), cellY(glyph, it.row, pitch), TONE_DOT * scale, Ink.FG)
        }
        return marks
    }

    /** FLAT: the glyph as one crisp shape in the hue. */
    private fun flat(spec: IconSpec): List<Mark> {
        val glyph = spec.glyph
        val pitch = fit(glyph, QUIET_BOX)
        val second = if (spec.hue == Hue.MONO) Ink.DIM else Ink.FG
        return solid(glyph, pitch, { if (it.accent) second else Ink.ACCENT })
    }

    // --- helpers --------------------------------------------------------------------------------

    /** True when none of the eight cells around [cell] is lit. */
    private fun lone(glyph: Glyph, cell: Glyph.Cell): Boolean =
        (-1..1).none { dr -> (-1..1).any { dc -> (dc != 0 || dr != 0) && glyph.isLit(cell.col + dc, cell.row + dr) } }

    /** Neighbours a cell joins up with. A diagonal only joins a true diagonal stroke; inside a corner it would fill the notch. */
    private fun bridges(glyph: Glyph, cell: Glyph.Cell): List<Pair<Int, Int>> =
        listOf(1 to 0, 0 to 1, 1 to 1, -1 to 1).filter { (dc, dr) ->
            val diagonal = dc != 0 && dr != 0
            val corner = diagonal && (glyph.isLit(cell.col + dc, cell.row) || glyph.isLit(cell.col, cell.row + dr))
            glyph.isLit(cell.col + dc, cell.row + dr) && !corner
        }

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
