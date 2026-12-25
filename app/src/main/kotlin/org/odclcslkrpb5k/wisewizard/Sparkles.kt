package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.Stage

/**
 * Magic: a ring of stars bursting out from where it happened and drifting down, and a second, wider
 * one just after. Worked out from the time alone, so nothing has to be kept between frames.
 */
class Sparkles(private val art: Art) {
    /** The burst at [from], [age] seconds in. */
    fun burst(canvas: Canvas, from: Spot, age: Float) {
        ring(canvas, from, age, INNER)
        ring(canvas, from, age - DELAY, OUTER)
    }

    private fun ring(canvas: Canvas, from: Spot, age: Float, reach: Float) {
        if (age !in 0f..LASTS) return
        val k = age / LASTS
        val out = 1 - (1 - k) * (1 - k)
        for (i in 0 until STARS) {
            val a = i * 2 * PI.toFloat() / STARS + reach
            val far = reach * (if (i % 2 == 0) 1f else NEAR) * out
            val x = from.x + cos(a) * far
            val y = (from.y + sin(a) * far + FALL * k * k).coerceAtMost(Stage.HEIGHT)
            val size = (BIG - i % VARIETY * SMALLER) * (1 - k * k)
            art.centre(canvas, "star", Spot(x, y, size), alpha = 1 - k * k)
        }
    }

    private companion object {
        const val STARS = 14
        const val INNER = 260f
        const val OUTER = 430f
        const val NEAR = 0.62f
        const val DELAY = 0.25f
        const val LASTS = 1.8f
        const val FALL = 170f
        const val BIG = 74f
        const val SMALLER = 14f
        const val VARIETY = 4
    }
}
