package org.odclcslkrpb5k.wisewizard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.svg.Drawing

/**
 * The game's art, painted once each into a picture at the screen's own sharpness ([scale] pixels to
 * a unit of the stage), so that every frame only has to place them. Made on the disk thread; drawn
 * on the main one. Also the words and numbers written on things.
 */
class Art(drawings: Map<String, Drawing>, private val scale: Float) {
    private class Picture(val bitmap: Bitmap, val width: Float, val height: Float)

    private val pictures: Map<String, Picture> = drawings.mapValues { (_, d) ->
        val b = createBitmap((d.width * scale).toInt(), (d.height * scale).toInt())
        SvgPainter(d).draw(Canvas(b), 0f, 0f, b.width.toFloat(), b.height.toFloat())
        Picture(b, d.width, d.height)
    }
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val pen =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }

    /** Piece [name] with its corner at [at], [at]'s size times its own size, [alpha] solid. */
    fun place(canvas: Canvas, name: String, at: Spot = WHOLE, alpha: Float = 1f) {
        val p = pictures[name] ?: return
        paint.alpha = (alpha.coerceIn(0f, 1f) * SOLID).toInt()
        canvas.withSave {
            translate(at.x, at.y)
            scale(at.size / scale, at.size / scale)
            drawBitmap(p.bitmap, 0f, 0f, paint)
        }
    }

    /** Piece [name] with its middle at [at], as wide as [at] says. */
    fun centre(canvas: Canvas, name: String, at: Spot, alpha: Float = 1f) {
        val p = pictures[name] ?: return
        val k = at.size / p.width
        place(canvas, name, Spot(at.x - at.size / 2, at.y - p.height * k / 2, k), alpha)
    }

    /** [text] with its middle at [at], [high] units high unless it must shrink to [at]'s size. */
    fun write(canvas: Canvas, text: String, at: Spot, high: Float, color: Int = INK) {
        pen.textSize = high
        val wide = pen.measureText(text)
        if (wide > at.size) pen.textSize = high * at.size / wide
        pen.color = color
        canvas.drawText(text, at.x, at.y - (pen.ascent() + pen.descent()) / 2, pen)
    }

    companion object {
        const val INK: Int = 0xFF1B1430.toInt()
        const val GOLD: Int = 0xFFFFD54F.toInt()
        const val WHITE: Int = -1
        private val WHOLE = Spot(0f, 0f, 1f)
        private const val SOLID = 255
    }
}
