package it.triplette.polygenicons.kit

/**
 * An icon is a flat list of marks in a 108×108 adaptive-icon space (centre 54,54). The launcher
 * shows roughly the inner 72×72, so faces keep everything that matters inside a radius of ~32.
 *
 * Marks carry an [Ink] role, not a colour: the same list renders dark or light, in any hue.
 */
const val ICON_SIZE = 108f
const val ICON_CENTER = 54f

/** Offset of the visible 72-unit window inside the 108-unit canvas. */
const val VISIBLE_INSET = 18f
const val VISIBLE_SIZE = 72f

/** [TINT] is the accent sunk into the ground: glows and soft plates. */
enum class Ink { BG, FG, DIM, LINE, GHOST, ACCENT, TINT }

sealed interface Mark {
    val ink: Ink
}

data class Dot(val x: Float, val y: Float, val r: Float, override val ink: Ink) : Mark

/** Filled rounded rectangle, centred on [x],[y]. */
data class Block(val x: Float, val y: Float, val w: Float, val h: Float, val corner: Float, override val ink: Ink) : Mark

data class Line(
    val x1: Float, val y1: Float, val x2: Float, val y2: Float,
    val width: Float, val round: Boolean, override val ink: Ink,
) : Mark

/** Stroked arc. Angles in degrees, 0 = three o'clock, positive = clockwise on screen. */
data class Arc(
    val cx: Float, val cy: Float, val r: Float,
    val startDeg: Float, val sweepDeg: Float,
    val width: Float, val round: Boolean, override val ink: Ink,
) : Mark

/** Resolved colours for one icon, as ARGB ints. */
data class IconPalette(
    val bg: Int, val fg: Int, val dim: Int, val line: Int, val ghost: Int, val accent: Int,
    val tint: Int = mix(accent, bg, 0.28f),
) {
    fun of(ink: Ink): Int = when (ink) {
        Ink.BG -> bg
        Ink.FG -> fg
        Ink.DIM -> dim
        Ink.LINE -> line
        Ink.GHOST -> ghost
        Ink.ACCENT -> accent
        Ink.TINT -> tint
    }
}

/** [a] over [b] at [amount], opaque. */
fun mix(a: Int, b: Int, amount: Float): Int {
    fun ch(shift: Int) = (((a shr shift) and 0xFF) * amount + ((b shr shift) and 0xFF) * (1 - amount)).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
}

/** The ground the icon sits on: the triplet·design dark or light sheet. */
enum class Ground(val title: String) {
    DARK("Dark"),
    LIGHT("Light");

    internal val bg get() = if (this == DARK) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    internal val fg get() = if (this == DARK) 0xFFF4F4F4.toInt() else 0xFF0A0A0A.toInt()
    internal val dim get() = if (this == DARK) 0xFF7D7D7D.toInt() else 0xFF767676.toInt()
    internal val line get() = if (this == DARK) 0xFF383838.toInt() else 0xFFCFCFCF.toInt()
    internal val ghost get() = if (this == DARK) 0xFF1E1E1E.toInt() else 0xFFE6E6E6.toInt()
}

/**
 * Nothing OS 5.0 lets the clock take one of eight hues; red stays the system default.
 * Each hue has a dark-ground and a light-ground value (the light one is deepened to stay legible
 * on white), and MONO hands the accent role back to the ink.
 */
enum class Hue(val title: String, private val onDark: Int, private val onLight: Int) {
    RED("Red", 0xFFFF2B32.toInt(), 0xFFD71921.toInt()),
    ORANGE("Orange", 0xFFFF6A13.toInt(), 0xFFE0560B.toInt()),
    AMBER("Amber", 0xFFFFC21A.toInt(), 0xFFC99400.toInt()),
    LIME("Lime", 0xFFD4F24B.toInt(), 0xFF7FA300.toInt()),
    GREEN("Green", 0xFF34D399.toInt(), 0xFF1A9C4A.toInt()),
    CYAN("Cyan", 0xFF4ECBE0.toInt(), 0xFF0E8AA8.toInt()),
    BLUE("Blue", 0xFF4D7CFF.toInt(), 0xFF2357E6.toInt()),
    VIOLET("Violet", 0xFFA97BFF.toInt(), 0xFF7445E0.toInt()),
    MONO("Mono", 0, 0);

    fun on(ground: Ground): Int = when {
        this == MONO -> ground.fg
        ground == Ground.DARK -> onDark
        else -> onLight
    }
}

fun palette(ground: Ground, hue: Hue) = IconPalette(
    bg = ground.bg,
    fg = ground.fg,
    dim = ground.dim,
    line = ground.line,
    ghost = ground.ghost,
    accent = hue.on(ground),
)
