package it.triplette.polygenicons.kit

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * Vector drawings of the library glyphs, for faces that need true line art. A dot-matrix glyph
 * can only be traced cell by cell, which turns every diagonal into a staircase; these are drawn
 * as strokes instead, on a 24-unit grid with the artwork inside 2..22.
 *
 * Each drawing is strokes in the ink plus, at most, one mark in the hue.
 */
internal object Strokes {
    /** Width of the artwork on the grid: what a face fits to its box. */
    const val SPAN = 20f

    fun has(glyph: Glyph) = glyph.id in drawings

    /** [scale] is canvas units per grid unit; [width] and [dot] are in grid units. */
    fun draw(glyph: Glyph, scale: Float, width: Float, ink: Ink, hue: Ink, dot: Float): List<Mark> {
        val pen = Pen(scale, width, ink, hue, dot)
        drawings[glyph.id]?.invoke(pen)
        // The hue goes down last, so it sits on top of any stroke it touches.
        return pen.marks.sortedBy { it.ink == hue && hue != ink }
    }

    private fun d(id: String, block: Pen.() -> Unit) = id to block

    private val drawings: Map<String, Pen.() -> Unit> = mapOf(
        d("phone") {
            // Drawn lying flat along u, cups towards +v, then turned 45 degrees.
            val k = 0.7071
            fun at(vararg uv: Double): Array<Number> =
                uv.toList().chunked(2).flatMap { (u, v) -> listOf<Number>(12 + (u + v) * k, 12 + (u - v) * k) }.toTypedArray()
            val back = at(-10.0, -0.4, -6.0, -4.4, 6.0, -4.4, 10.0, -0.4)
            val grip = at(-5.0, 0.8, -3.0, -1.5, 3.0, -1.5, 5.0, 0.8)
            curve(back[0], back[1], back[2], back[3], back[4], back[5], back[6], back[7])
            curve(grip[0], grip[1], grip[2], grip[3], grip[4], grip[5], grip[6], grip[7])
            bend(1.4, *at(-10.0, -0.4, -10.0, 3.2, -5.0, 3.2, -5.0, 0.8))
            bend(1.4, *at(10.0, -0.4, 10.0, 3.2, 5.0, 3.2, 5.0, 0.8))
            hue(17.6, 6.4)
        },
        d("message") {
            shape(2.5, 3, 4, 21, 4, 21, 17, 11.5, 17, 7, 21, 7, 17, 3, 17, tight = setOf(3, 4, 5))
            line(7.5, 8.7, 16.5, 8.7)
            line(7.5, 12.5, 12, 12.5)
            hue(16.2, 12.5)
        },
        d("chat") {
            arc(12, 11.5, 8.5, 150, 330)
            line(4.64, 15.75, 4, 21, 7.75, 18.86)
            dot(8.3, 11.5)
            dot(15.7, 11.5)
            hue(12, 11.5)
        },
        d("send") {
            shape(0.8, 21, 3, 3, 10.5, 10, 14, 13.5, 21)
            line(10, 14, 21, 3)
            hue(5.5, 18.5)
        },
        d("mail") {
            rect(2.5, 5, 21.5, 19, 2.5)
            bend(0.8, 3.4, 6.6, 12, 13, 20.6, 6.6)
            hue(12, 13)
        },
        d("person") {
            circle(12, 7.5, 4.3)
            arc(12, 21, 8.5, 180, 180)
        },
        d("camera") {
            rect(2.5, 7, 21.5, 19.5, 2.5)
            bend(0.8, 8.2, 7, 9.8, 4.3, 14.2, 4.3, 15.8, 7)
            circle(12, 13.2, 3.6)
            hue(18, 10.4)
        },
        d("gallery") {
            rect(3, 4, 21, 20, 2.5)
            bend(0.8, 3, 16.5, 8.5, 11, 14.2, 16.7)
            bend(0.8, 12.6, 15.1, 15.6, 12.1, 21, 17.5)
            hue(15.8, 8.3)
        },
        d("video") {
            rect(2.5, 6, 15.5, 18, 2.5)
            bend(0.8, 15.5, 10.6, 21.5, 7.2, 21.5, 16.8, 15.5, 13.4)
            hue(7, 10.5)
        },
        d("lens") {
            circle(12, 12, 9.5)
            circle(12, 12, 4.6)
            hue(12, 12)
        },
        d("clock") {
            circle(12, 12, 9.5)
            line(12, 6.3, 12, 12, 15.8, 14.2)
            hue(12, 12)
        },
        d("calendar") {
            rect(3, 5, 21, 21, 2.5)
            line(3, 10, 21, 10)
            line(8, 2.8, 8, 6.8)
            line(16, 2.8, 16, 6.8)
            hue(15.8, 15.6)
        },
        d("weather") {
            arc(7.5, 16, 4, 90, 181.4)
            arc(12.5, 13, 5, 191.6, 168.4)
            arc(17.5, 16.5, 3.5, 270, 180)
            line(7.5, 20, 17.5, 20)
            hue(19.2, 6.2)
        },
        d("note") {
            rect(5, 3, 19, 21, 2.5)
            line(8.5, 8, 15.5, 8)
            line(8.5, 12, 15.5, 12)
            line(8.5, 16, 11.5, 16)
            hue(15.2, 16)
        },
        d("check") {
            bend(0.8, 3.5, 12.5, 9.2, 18.2, 20.5, 6)
            hue(9.2, 18.2)
        },
        d("calc") {
            line(4, 7.5, 10, 7.5)
            line(7, 4.5, 7, 10.5)
            line(14, 7.5, 20, 7.5)
            line(4.9, 14.4, 9.1, 18.6)
            line(9.1, 14.4, 4.9, 18.6)
            line(14, 15, 20, 15, hue = true)
            line(14, 18.2, 20, 18.2, hue = true)
        },
        d("settings") {
            val teeth = ArrayList<Number>()
            for (i in 0 until 8) {
                listOf(6.9 to -14.0, 9.6 to -8.0, 9.6 to 8.0, 6.9 to 14.0).forEach { (r, a) ->
                    val t = (i * 45.0 + a) * PI / 180.0
                    teeth += 12 + r * cos(t)
                    teeth += 12 + r * sin(t)
                }
            }
            shape(0.7, *teeth.toTypedArray())
            circle(12, 12, 3.1)
            hue(12, 12)
        },
        d("palette") {
            arc(12, 12, 9.5, 80, 290)
            arc(20.5, 20.5, 6.9, 172.8, 104.4)
            dot(7.6, 13.4)
            dot(9.4, 8.6)
            hue(14.2, 7.4)
        },
        d("shield") {
            bend(1.2, 4, 12, 4, 5.6, 12, 2.6, 20, 5.6, 20, 12)
            curve(20, 12, 20, 17, 16, 20, 12, 21.6)
            curve(4, 12, 4, 17, 8, 20, 12, 21.6)
            hue(12, 11.6)
        },
        d("key") {
            circle(7.2, 12, 4.7)
            bend(0.8, 11.9, 12, 21.5, 12, 21.5, 16)
            line(17.6, 12, 17.6, 15.2)
            hue(7.2, 12)
        },
        d("globe") {
            circle(12, 12, 9.5)
            ellipse(12, 12, 4.2, 9.5)
            line(2.5, 12, 21.5, 12)
        },
        d("search") {
            circle(10.3, 10.3, 7.3)
            line(15.6, 15.6, 21.2, 21.2)
            hue(10.3, 10.3)
        },
        d("pin") {
            arc(12, 9.5, 6.5, 147.2, 245.6)
            line(6.54, 13.02, 12, 21.5, 17.46, 13.02)
            hue(12, 9.5)
        },
        d("compass") {
            circle(12, 12, 9.5)
            shape(0.6, 16.6, 7.4, 13.7, 13.7, 7.4, 16.6, 10.3, 10.3)
            hue(12, 12)
        },
        d("plane") {
            shape(
                0.7, 12, 2.5, 14.4, 6, 14.4, 9.6, 21.5, 14, 21.5, 16.2, 14.4, 14.3, 14, 18.3, 16.5, 20.3, 16.5, 21.5,
                12, 20.5, 7.5, 21.5, 7.5, 20.3, 10, 18.3, 9.6, 14.3, 2.5, 16.2, 2.5, 14, 9.6, 9.6, 9.6, 6,
            )
            hue(12, 11.6)
        },
        d("music") {
            circle(6, 18, 3)
            circle(17, 16, 3)
            line(9, 18, 9, 6, 20, 4, 20, 16)
            hue(17, 16)
        },
        d("headphones") {
            arc(12, 13, 8.5, 180, 180)
            line(3.5, 13, 3.5, 15.5)
            line(20.5, 13, 20.5, 15.5)
            rect(3.5, 13.5, 8, 20.5, 1.6)
            rect(16, 13.5, 20.5, 20.5, 1.6)
            hue(18.25, 17)
        },
        d("play") {
            rect(2.5, 5, 21.5, 19, 3)
            shape(0.8, 9.8, 8.6, 15.8, 12, 9.8, 15.4, hue = true)
        },
        d("mic") {
            rect(8.8, 2.5, 15.2, 13.6, 3.2)
            arc(12, 11, 6.6, 0, 180)
            line(12, 17.6, 12, 21.5)
            line(8.5, 21.5, 15.5, 21.5)
            hue(12, 7.6)
        },
        d("book") {
            bend(0.8, 12, 8, 12, 21)
            line(3, 4.5, 8.5, 4.5)
            arc(8.5, 8, 3.5, 270, 90)
            line(3, 17.5, 8.5, 17.5)
            arc(8.5, 21, 3.5, 270, 90)
            line(3, 4.5, 3, 17.5)
            line(21, 4.5, 15.5, 4.5)
            arc(15.5, 8, 3.5, 180, 90)
            line(21, 17.5, 15.5, 17.5)
            arc(15.5, 21, 3.5, 180, 90)
            line(21, 4.5, 21, 17.5)
            hue(16.5, 11)
        },
        d("bag") {
            rect(3.5, 8, 20.5, 21, 2.5)
            arc(12, 8, 4.2, 180, 180)
            hue(12, 14.5)
        },
        d("cart") {
            bend(0.8, 2.5, 4, 5.2, 4, 7.6, 15.5, 18.4, 15.5, 20.6, 7.6, 6, 7.6)
            dot(9.2, 19.6, 1.3)
            hue(16.8, 19.6)
        },
        d("card") {
            rect(2.5, 5, 21.5, 19, 2.5)
            line(2.5, 10, 21.5, 10)
            line(13.5, 14.8, 17.5, 14.8)
            hue(7, 14.8)
        },
        d("folder") {
            shape(1.6, 3, 5.5, 9, 5.5, 11.6, 8.5, 21, 8.5, 21, 19.5, 3, 19.5)
            hue(16.6, 15.2)
        },
        d("download") {
            line(12, 3, 12, 15.3)
            bend(0.8, 6.4, 9.8, 12, 15.4, 17.6, 9.8)
            line(4.5, 20.5, 19.5, 20.5, hue = true)
        },
        d("doc") {
            shape(2, 5, 3, 14, 3, 19, 8, 19, 21, 5, 21, tight = setOf(1, 2))
            bend(0.8, 14, 3, 14, 8, 19, 8)
            line(8.5, 12.5, 15.5, 12.5)
            line(8.5, 16.5, 12, 16.5)
            hue(15.3, 16.5)
        },
        d("sheet") {
            rect(3, 4, 21, 20, 2.5)
            line(3, 9.4, 21, 9.4)
            line(3, 14.7, 21, 14.7)
            line(9, 4, 9, 20)
            hue(15, 12.05)
        },
        d("drive") {
            shape(1.6, 6, 5, 18, 5, 21, 13, 21, 20, 3, 20, 3, 13)
            line(3, 13, 21, 13)
            hue(17, 16.5)
        },
        d("qr") {
            bend(2, 3, 8, 3, 3, 8, 3)
            bend(2, 16, 3, 21, 3, 21, 8)
            bend(2, 21, 16, 21, 21, 16, 21)
            bend(2, 8, 21, 3, 21, 3, 16)
            line(6.5, 12, 17.5, 12, hue = true)
        },
        d("sparkle") {
            curve(12, 2.5, 13, 9, 15, 11, 21.5, 12)
            curve(21.5, 12, 15, 13, 13, 15, 12, 21.5)
            curve(12, 21.5, 11, 15, 9, 13, 2.5, 12)
            curve(2.5, 12, 9, 11, 11, 9, 12, 2.5)
            hue(12, 12)
        },
        d("insta") {
            rect(3, 3, 21, 21, 5)
            circle(12, 12, 4.3)
            hue(16.9, 7.1)
        },
        d("x") {
            line(4.5, 4.5, 19.5, 19.5)
            line(19.5, 4.5, 4.5, 19.5)
            hue(12, 12)
        },
        d("hash") {
            line(9.5, 3.5, 8, 20.5)
            line(16, 3.5, 14.5, 20.5)
            line(4, 9, 20.5, 9)
            line(3.5, 15, 20, 15)
            hue(15.5, 9)
        },
        d("gamepad") {
            rect(2.5, 6.5, 21.5, 17.5, 5.2)
            line(6.2, 12, 10.2, 12)
            line(8.2, 10, 8.2, 14)
            dot(14.6, 13.2, 1.1)
            hue(17.6, 10.9)
        },
        d("heart") {
            curve(12, 21, 5, 15.5, 2.5, 12, 2.5, 8.5)
            curve(2.5, 8.5, 2.5, 5.5, 5, 3.5, 7.5, 3.5)
            curve(7.5, 3.5, 9.5, 3.5, 11, 4.5, 12, 6.2)
            curve(12, 6.2, 13, 4.5, 14.5, 3.5, 16.5, 3.5)
            curve(16.5, 3.5, 19, 3.5, 21.5, 5.5, 21.5, 8.5)
            curve(21.5, 8.5, 21.5, 12, 19, 15.5, 12, 21)
            hue(12, 11.6)
        },
        d("watch") {
            circle(12, 12, 6.5)
            bend(1, 8.9, 6.3, 9.6, 2.5, 14.4, 2.5, 15.1, 6.3)
            bend(1, 8.9, 17.7, 9.6, 21.5, 14.4, 21.5, 15.1, 17.7)
            line(12, 8.6, 12, 12)
            hue(12, 12)
        },
        d("terminal") {
            rect(2.5, 4.5, 21.5, 19.5, 2.5)
            bend(0.8, 7, 9, 10.6, 12, 7, 15)
            line(12.6, 15, 16.6, 15, hue = true)
        },
        d("network") {
            circle(12, 5.2, 2.7)
            circle(5.2, 18.3, 2.7)
            circle(18.8, 18.3, 2.7)
            line(12, 7.9, 12, 12.6)
            line(12, 12.6, 7.4, 16.6)
            line(12, 12.6, 16.6, 16.6)
            hue(12, 12.6)
        },
        d("keyboard") {
            rect(2.5, 6, 21.5, 18, 2.5)
            dot(6.6, 10.2)
            dot(10.2, 10.2)
            dot(13.8, 10.2)
            line(8.5, 14.3, 15.5, 14.3)
            hue(17.4, 10.2)
        },
        d("wave") {
            curve(2.5, 12, 6, 1.5, 8.5, 1.5, 12, 12)
            curve(12, 12, 15.5, 22.5, 18, 22.5, 21.5, 12)
            hue(21.5, 12)
        },
        d("translate") {
            bend(0.8, 2.8, 19, 7.8, 6, 12.8, 19)
            line(4.7, 14.4, 10.9, 14.4)
            line(14.5, 9, 21.5, 9, hue = true)
            line(18, 6.4, 18, 9, hue = true)
            line(20, 9, 15, 18, hue = true)
            line(16.6, 13.2, 21, 18, hue = true)
        },
        d("polygen") {
            shape(1.4, 21.5, 12, 16.75, 20.23, 7.25, 20.23, 2.5, 12, 7.25, 3.77, 16.75, 3.77)
            hue(12, 12)
        },

        // The alphabet, for apps that take their initial. Caps run from 4 to 20.
        d("letter_A") { bend(0.8, 5, 20, 12, 4, 19, 20); line(7.4, 14.5, 16.6, 14.5) },
        d("letter_B") {
            line(13, 4, 7, 4, 7, 20, 13.5, 20)
            arc(13, 7.75, 3.75, 270, 180)
            line(7, 11.5, 13.5, 11.5)
            arc(13.5, 15.75, 4.25, 270, 180)
        },
        d("letter_C") { arc(13, 12, 8, 40, 280) },
        d("letter_D") { line(10.5, 4, 6.5, 4, 6.5, 20, 10.5, 20); arc(10.5, 12, 8, 270, 180) },
        d("letter_E") { line(17, 4, 7, 4, 7, 20, 17, 20); line(7, 12, 15, 12) },
        d("letter_F") { line(17, 4, 7.5, 4, 7.5, 20); line(7.5, 12, 15, 12) },
        d("letter_G") { arc(12.5, 12, 8, 0, 320); line(20.5, 12, 14.5, 12) },
        d("letter_H") { line(6.5, 4, 6.5, 20); line(17.5, 4, 17.5, 20); line(6.5, 12, 17.5, 12) },
        d("letter_I") { line(12, 4, 12, 20); line(8.5, 4, 15.5, 4); line(8.5, 20, 15.5, 20) },
        d("letter_J") { line(10, 4, 15.5, 4, 15.5, 15.5); arc(11, 15.5, 4.5, 0, 180) },
        d("letter_K") { line(7, 4, 7, 20); line(17.5, 4, 7, 13.6); line(10.7, 10.2, 18, 20) },
        d("letter_L") { line(7.5, 4, 7.5, 20, 17.5, 20) },
        d("letter_M") { bend(0.6, 5, 20, 5, 4, 12, 14, 19, 4, 19, 20) },
        d("letter_N") { bend(0.6, 6.5, 20, 6.5, 4, 17.5, 20, 17.5, 4) },
        d("letter_O") { circle(12, 12, 8) },
        d("letter_P") { line(13, 12.5, 7.5, 12.5); line(7.5, 20, 7.5, 4, 13, 4); arc(13, 8.25, 4.25, 270, 180) },
        d("letter_Q") { circle(12, 12, 8); line(14.5, 15.5, 19.5, 20.5) },
        d("letter_R") {
            line(13, 12.5, 7.5, 12.5)
            line(7.5, 20, 7.5, 4, 13, 4)
            arc(13, 8.25, 4.25, 270, 180)
            line(12.5, 12.5, 17.5, 20)
        },
        d("letter_S") { arc(12, 8, 4, 90, 225); arc(12, 16, 4, 270, 225) },
        d("letter_T") { line(5.5, 4, 18.5, 4); line(12, 4, 12, 20) },
        d("letter_U") { line(6.5, 4, 6.5, 14.5); arc(12, 14.5, 5.5, 0, 180); line(17.5, 14.5, 17.5, 4) },
        d("letter_V") { bend(0.8, 5, 4, 12, 20, 19, 4) },
        d("letter_W") { bend(0.6, 3.5, 4, 8, 20, 12, 8, 16, 20, 20.5, 4) },
        d("letter_X") { line(6, 4, 18, 20); line(18, 4, 6, 20) },
        d("letter_Y") { line(5.5, 4, 12, 12.5, 18.5, 4); line(12, 12.5, 12, 20) },
        d("letter_Z") { bend(0.6, 6, 4, 18, 4, 6, 20, 18, 20) },
        d("letter_0") { ellipse(12, 12, 6, 8) },
        d("letter_1") { line(8.5, 7.5, 12.5, 4, 12.5, 20); line(8.5, 20, 16.5, 20) },
        d("letter_2") { arc(12, 9, 5, 180, 225); line(15.54, 12.54, 6.5, 20, 17.5, 20) },
        d("letter_3") { arc(11.5, 8, 4, 210, 240); arc(11.5, 16, 4, 270, 240) },
        d("letter_4") { line(15, 20, 15, 4, 5.5, 15, 19, 15) },
        d("letter_5") { line(16.5, 4, 8.2, 4, 7.64, 11.32); arc(11.5, 14.8, 5.2, 222, 288) },
        d("letter_6") { circle(12, 15, 5); curve(15.5, 4, 10, 7, 7, 11, 7, 15) },
        d("letter_7") { line(6, 4, 18, 4, 10, 20) },
        d("letter_8") { circle(12, 8, 3.8); circle(12, 16, 4.2) },
        d("letter_9") { circle(12, 9, 5); curve(17, 9, 17, 13, 14, 17, 8.5, 20) },
        d("letter_?") { arc(12, 8.5, 4.5, 180, 270); line(12, 13, 12, 15.5); dot(12, 19.6) },
    )
}

/** Draws on the 24-unit grid and records marks in canvas units. */
internal class Pen(private val scale: Float, private val width: Float, private val ink: Ink, private val hue: Ink, private val dot: Float) {
    val marks = mutableListOf<Mark>()

    private fun cx(v: Double) = (ICON_CENTER + (v - 12.0) * scale).toFloat()
    private fun len(v: Double) = (v * scale).toFloat()
    private fun of(hue: Boolean) = if (hue) this.hue else ink

    private fun seg(x1: Double, y1: Double, x2: Double, y2: Double, hue: Boolean) {
        marks += Line(cx(x1), cx(y1), cx(x2), cx(y2), width * scale, round = true, ink = of(hue))
    }

    /** Straight strokes through the points, joined round. */
    fun line(vararg p: Number, hue: Boolean = false) = path(0.0, closed = false, p, emptySet(), hue)

    /** An open path with its corners turned on radius [r]. */
    fun bend(r: Number, vararg p: Number, hue: Boolean = false) = path(r.toDouble(), closed = false, p, emptySet(), hue)

    /** A closed path with its corners turned on radius [r]; corners listed in [tight] stay sharp. */
    fun shape(r: Number, vararg p: Number, tight: Set<Int> = emptySet(), hue: Boolean = false) =
        path(r.toDouble(), closed = true, p, tight, hue)

    fun rect(x1: Number, y1: Number, x2: Number, y2: Number, r: Number) = shape(r, x1, y1, x2, y1, x2, y2, x1, y2)

    fun circle(x: Number, y: Number, r: Number) = arc(x, y, r, 0, 360)

    /** Degrees, 0 at three o'clock, sweeping clockwise. */
    fun arc(x: Number, y: Number, r: Number, start: Number, sweep: Number, hue: Boolean = false) {
        marks += Arc(cx(x.toDouble()), cx(y.toDouble()), len(r.toDouble()), start.toFloat(), sweep.toFloat(), width * scale, round = true, ink = of(hue))
    }

    fun ellipse(x: Number, y: Number, rx: Number, ry: Number) {
        val steps = 48
        val pts = (0..steps).map { i ->
            val t = 2 * PI * i / steps
            x.toDouble() + rx.toDouble() * cos(t) to y.toDouble() + ry.toDouble() * sin(t)
        }
        pts.zipWithNext { a, b -> seg(a.first, a.second, b.first, b.second, false) }
    }

    /** Cubic Bézier: start, two controls, end. */
    fun curve(x0: Number, y0: Number, x1: Number, y1: Number, x2: Number, y2: Number, x3: Number, y3: Number) {
        val steps = 24
        fun at(t: Double, a: Number, b: Number, c: Number, d: Number): Double {
            val u = 1 - t
            return u * u * u * a.toDouble() + 3 * u * u * t * b.toDouble() + 3 * u * t * t * c.toDouble() + t * t * t * d.toDouble()
        }
        val pts = (0..steps).map { i -> (i.toDouble() / steps).let { at(it, x0, x1, x2, x3) to at(it, y0, y1, y2, y3) } }
        pts.zipWithNext { a, b -> seg(a.first, a.second, b.first, b.second, false) }
    }

    /** A filled dot in the ink. */
    fun dot(x: Number, y: Number, r: Number = 0.95) {
        marks += Dot(cx(x.toDouble()), cx(y.toDouble()), len(r.toDouble()), ink)
    }

    /** The one dot of the hue. */
    fun hue(x: Number, y: Number) {
        marks += Dot(cx(x.toDouble()), cx(y.toDouble()), dot * scale, hue)
    }

    private fun path(r: Double, closed: Boolean, p: Array<out Number>, tight: Set<Int>, hue: Boolean) {
        val pts = p.toList().chunked(2) { it[0].toDouble() to it[1].toDouble() }
        val n = pts.size
        if (n < 2) return
        // Where the straight run leaves each point, and where the next one arrives at it.
        val leave = pts.toMutableList()
        val arrive = pts.toMutableList()
        for (i in 0 until n) {
            val corner = closed || (i > 0 && i < n - 1)
            if (!corner || r <= 0.0 || i in tight) continue
            val v = pts[i]
            val a = pts[(i - 1 + n) % n]
            val b = pts[(i + 1) % n]
            val la = hypot(a.first - v.first, a.second - v.second)
            val lb = hypot(b.first - v.first, b.second - v.second)
            if (la == 0.0 || lb == 0.0) continue
            val ua = (a.first - v.first) / la to (a.second - v.second) / la
            val ub = (b.first - v.first) / lb to (b.second - v.second) / lb
            val cosine = (ua.first * ub.first + ua.second * ub.second).coerceIn(-1.0, 1.0)
            val half = kotlin.math.acos(cosine) / 2
            if (half > PI / 2 - 0.02 || half < 0.02) continue
            // Never eat more than half of either side.
            val t = min(r / tan(half), min(la, lb) / 2)
            val radius = t * tan(half)
            val t1 = v.first + ua.first * t to v.second + ua.second * t
            val t2 = v.first + ub.first * t to v.second + ub.second * t
            val bl = hypot(ua.first + ub.first, ua.second + ub.second)
            val d = radius / sin(half)
            val c = v.first + (ua.first + ub.first) / bl * d to v.second + (ua.second + ub.second) / bl * d
            val a1 = Math.toDegrees(atan2(t1.second - c.second, t1.first - c.first))
            val a2 = Math.toDegrees(atan2(t2.second - c.second, t2.first - c.first))
            var sweep = a2 - a1
            while (sweep > 180) sweep -= 360
            while (sweep < -180) sweep += 360
            val start = if (sweep < 0) a2 else a1
            arc(c.first, c.second, radius, (start + 360) % 360, kotlin.math.abs(sweep), hue)
            arrive[i] = t1
            leave[i] = t2
        }
        val last = if (closed) n else n - 1
        for (i in 0 until last) {
            val from = leave[i]
            val to = arrive[(i + 1) % n]
            seg(from.first, from.second, to.first, to.second, hue)
        }
    }
}
