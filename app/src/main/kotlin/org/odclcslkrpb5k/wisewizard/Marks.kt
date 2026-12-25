package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import androidx.core.graphics.withSave
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Spot

/** The simple shapes of a puzzle, drawn as they are needed: empty slots, dots to count, a glow. */
class Marks {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    private val door = Path()
    private val dashes = DashPathEffect(floatArrayOf(DASH, DASH), 0f)

    /** A dark pill behind the round's stars, so they show on any wall. */
    fun shade(canvas: Canvas, s: Spot) {
        val h = s.size * PILL
        fill.color = PANEL
        canvas.drawRoundRect(s.x - s.size / 2, s.y - h, s.x + s.size / 2, s.y + h, h, h, fill)
    }

    /** The door [age] seconds after it began to open: golden light widening from the middle. */
    fun doorway(canvas: Canvas, sill: Spot, age: Float) {
        val open = age.coerceIn(0f, 1f) * sill.size / 2
        if (open <= 0f) return
        val top = sill.y - sill.size * DOOR_TALL
        door.rewind()
        door.addRoundRect(
            sill.x - sill.size / 2,
            top,
            sill.x + sill.size / 2,
            sill.y + sill.size / 2,
            sill.size / 2,
            sill.size / 2,
            Path.Direction.CW,
        )
        canvas.withSave {
            clipRect(sill.x - open, top, sill.x + open, sill.y)
            clipPath(door)
            fill.color = LIGHT
            drawPaint(fill)
            fill.color = BRIGHT
            drawCircle(sill.x, sill.y, sill.size * RAYS, fill)
        }
    }

    /** A pale disc, inked round. */
    fun disc(canvas: Canvas, s: Spot) {
        fill.color = PAPER
        canvas.drawCircle(s.x, s.y, s.size / 2, fill)
        line.color = Art.INK
        line.strokeWidth = NARROW
        canvas.drawCircle(s.x, s.y, s.size / 2, line)
    }

    /** [n] dots in rows of five (ten, past ten), the first row's middle at [at]. */
    fun dots(canvas: Canvas, n: Int, at: Spot, color: Int) {
        val across = if (n > FIVE * 2) FIVE * 2 else FIVE
        fill.color = color
        for (i in 0 until n) {
            val row = i / across
            val inRow = minOf(across, n - row * across)
            val x =
                at.x + (i % across - (inRow - 1) / 2f) * at.size * if (across > FIVE) TIGHT else 1f
            canvas.drawCircle(
                x,
                at.y + row * at.size,
                at.size * if (across > FIVE) THIN else FAT,
                fill,
            )
        }
    }

    /** An empty slot: dashed gold over dark, so it shows on anything. */
    fun dashed(canvas: Canvas, s: Spot, round: Boolean) {
        val w = s.size / 2
        val h = if (round) w * OVAL else w * TALL
        val r = if (round) w else CORNER
        fill.color = SHADOW
        canvas.drawRoundRect(s.x - w, s.y - h, s.x + w, s.y + h, r, r, fill)
        for ((color, width) in listOf(EDGE to WIDE, Art.GOLD to NARROW)) {
            line.color = color
            line.strokeWidth = width
            line.pathEffect = dashes
            canvas.drawRoundRect(s.x - w, s.y - h, s.x + w, s.y + h, r, r, line)
        }
        line.pathEffect = null
    }

    /** A pulsing glow behind a piece: this one. */
    fun glow(canvas: Canvas, at: Spot, now: Float) {
        val k = 1 + sin(now * PULSE) * PULSES
        fill.color = HALO
        canvas.drawCircle(at.x, at.y, at.size * HALO_WIDE * k, fill)
        canvas.drawCircle(at.x, at.y, at.size * HALO_WIDE * k * HALO_IN, fill)
    }

    private companion object {
        const val PAPER = 0xFFFFE9A0.toInt()
        const val SHADOW = 0x66241830
        const val EDGE = 0xFF6B4A12.toInt()
        const val HALO = 0x88FFE066.toInt()
        const val DASH = 13f
        const val WIDE = 9f
        const val NARROW = 5f
        const val CORNER = 12f
        const val OVAL = 0.86f
        const val TALL = 1.16f
        const val FAT = 0.36f
        const val THIN = 0.24f
        const val TIGHT = 0.62f
        const val PULSE = 5f
        const val PULSES = 0.1f
        const val HALO_WIDE = 0.85f
        const val HALO_IN = 0.8f
        const val FIVE = 5
        const val PANEL = 0xB0241830.toInt()
        const val PILL = 0.19f
        const val DOOR_TALL = 1.33f
        const val LIGHT = 0xFFFFE08A.toInt()
        const val BRIGHT = 0xFFFFF6D0.toInt()
        const val RAYS = 0.7f
    }
}
