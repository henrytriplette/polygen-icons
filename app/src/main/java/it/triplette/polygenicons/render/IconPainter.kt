package it.triplette.polygenicons.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import it.triplette.polygenicons.data.PreviewShape
import it.triplette.polygenicons.kit.Arc
import it.triplette.polygenicons.kit.Block
import it.triplette.polygenicons.kit.Dot
import it.triplette.polygenicons.kit.ICON_SIZE
import it.triplette.polygenicons.kit.IconComposer
import it.triplette.polygenicons.kit.IconPalette
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.kit.Line
import it.triplette.polygenicons.kit.Mark
import it.triplette.polygenicons.kit.VISIBLE_INSET
import it.triplette.polygenicons.kit.VISIBLE_SIZE
import androidx.core.graphics.createBitmap

/**
 * Draws iconkit marks on an Android Canvas. Mirrors the generator's Java2D backend, so a pinned
 * shortcut and the static pack PNG of the same spec are the same picture.
 */
object IconPainter {
    /** HyperOS 3 icon corner, as a fraction of the visible size. */
    private const val HYPER_CORNER = 0.3f

    /** Canvas must already be scaled to 108 units. */
    fun draw(canvas: Canvas, marks: List<Mark>, palette: IconPalette, ground: Boolean = true) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
        }
        if (ground) canvas.drawColor(palette.bg)
        val rect = RectF()
        marks.forEach { m ->
            val color = palette.of(m.ink)
            when (m) {
                is Dot -> canvas.drawCircle(m.x, m.y, m.r, fill.apply { this.color = color })
                is Block -> {
                    rect.set(m.x - m.w / 2, m.y - m.h / 2, m.x + m.w / 2, m.y + m.h / 2)
                    canvas.drawRoundRect(rect, m.corner, m.corner, fill.apply { this.color = color })
                }
                is Line -> canvas.drawLine(m.x1, m.y1, m.x2, m.y2, stroke.styled(color, m.width, m.round))
                is Arc -> {
                    rect.set(m.cx - m.r, m.cy - m.r, m.cx + m.r, m.cy + m.r)
                    canvas.drawArc(rect, m.startDeg, m.sweepDeg, false, stroke.styled(color, m.width, m.round))
                }
            }
        }
    }

    private fun Paint.styled(color: Int, width: Float, round: Boolean) = apply {
        this.color = color
        strokeWidth = width
        strokeCap = if (round) Paint.Cap.ROUND else Paint.Cap.BUTT
    }

    /** The whole 108-unit canvas: an adaptive bitmap the launcher masks to its own shape. */
    fun adaptive(spec: IconSpec, px: Int): Bitmap {
        val bitmap = createBitmap(px, px)
        val canvas = Canvas(bitmap)
        canvas.scale(px / ICON_SIZE, px / ICON_SIZE)
        draw(canvas, spec.marks(), spec.palette)
        return bitmap
    }

    /** The visible window, already masked: for launchers that take a finished bitmap. */
    fun masked(spec: IconSpec, px: Int, shape: PreviewShape): Bitmap {
        val bitmap = createBitmap(px, px)
        drawMasked(Canvas(bitmap), spec, px.toFloat(), shape)
        return bitmap
    }

    /** Draws the visible 72-unit window into a [sizePx] square, clipped to [shape]. */
    fun drawMasked(canvas: Canvas, spec: IconSpec, sizePx: Float, shape: PreviewShape, marks: List<Mark> = spec.marks()) {
        canvas.save()
        canvas.clipPath(maskPath(sizePx, shape))
        val s = sizePx / VISIBLE_SIZE
        canvas.scale(s, s)
        canvas.translate(-VISIBLE_INSET, -VISIBLE_INSET)
        draw(canvas, marks, spec.palette)
        canvas.restore()
    }

    fun maskPath(sizePx: Float, shape: PreviewShape) = Path().apply {
        when (shape) {
            PreviewShape.CIRCLE -> addCircle(sizePx / 2, sizePx / 2, sizePx / 2, Path.Direction.CW)
            PreviewShape.HYPER -> {
                val r = sizePx * HYPER_CORNER
                addRoundRect(RectF(0f, 0f, sizePx, sizePx), r, r, Path.Direction.CW)
            }
        }
    }
}

fun IconSpec.marks(): List<Mark> = IconComposer.compose(this)
