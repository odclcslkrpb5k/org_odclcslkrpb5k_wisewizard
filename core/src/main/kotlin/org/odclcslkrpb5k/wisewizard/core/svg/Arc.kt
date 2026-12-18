package org.odclcslkrpb5k.wisewizard.core.svg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * An SVG elliptical arc as cubic curves (each six numbers: two controls and an end), by the
 * endpoint-to-centre conversion of the SVG spec (F.6.5), radii scaled up if too small, at most a
 * quarter turn a curve. An arc with a zero radius, or ending where it starts, is none (a line, or
 * nothing).
 */
internal object Arc {
    fun toCubics(x0: Float, y0: Float, a: FloatArray, x: Float, y: Float): List<FloatArray> {
        var rx = abs(a[0].toDouble())
        var ry = abs(a[1].toDouble())
        val flat = rx == 0.0 || ry == 0.0
        if (flat || (x0 == x && y0 == y)) return emptyList()
        val phi = Math.toRadians(a[2].toDouble())
        val large = a[3] != 0f
        val sweep = a[4] != 0f
        val cp = cos(phi)
        val sp = sin(phi)
        val dx = (x0 - x) / 2.0
        val dy = (y0 - y) / 2.0
        val x1 = cp * dx + sp * dy
        val y1 = -sp * dx + cp * dy
        val lambda = (x1 * x1) / (rx * rx) + (y1 * y1) / (ry * ry)
        if (lambda > 1) {
            rx *= sqrt(lambda)
            ry *= sqrt(lambda)
        }
        val num = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1
        val den = rx * rx * y1 * y1 + ry * ry * x1 * x1
        val k = (if (large == sweep) -1 else 1) * sqrt((num / den).coerceAtLeast(0.0))
        val cx1 = k * rx * y1 / ry
        val cy1 = -k * ry * x1 / rx
        val cx = cp * cx1 - sp * cy1 + (x0 + x) / 2.0
        val cy = sp * cx1 + cp * cy1 + (y0 + y) / 2.0
        val start = angle(1.0, 0.0, (x1 - cx1) / rx, (y1 - cy1) / ry)
        var delta = angle((x1 - cx1) / rx, (y1 - cy1) / ry, (-x1 - cx1) / rx, (-y1 - cy1) / ry)
        if (!sweep && delta > 0) delta -= 2 * PI
        if (sweep && delta < 0) delta += 2 * PI
        return curves(Ellipse(cx, cy, rx, ry, cp, sp), start, delta)
    }

    private class Ellipse(
        val cx: Double,
        val cy: Double,
        val rx: Double,
        val ry: Double,
        val cp: Double,
        val sp: Double,
    ) {
        fun x(ex: Double, ey: Double) = cx + cp * rx * ex - sp * ry * ey

        fun y(ex: Double, ey: Double) = cy + sp * rx * ex + cp * ry * ey
    }

    private fun curves(e: Ellipse, start: Double, delta: Double): List<FloatArray> {
        val n = ceil(abs(delta) / (PI / 2)).toInt().coerceAtLeast(1)
        val step = delta / n
        val t = 4.0 / 3.0 * tan(step / 4)
        return (0 until n).map { i ->
            val a1 = start + i * step
            val a2 = a1 + step
            val (c1, s1) = cos(a1) to sin(a1)
            val (c2, s2) = cos(a2) to sin(a2)
            floatArrayOf(
                e.x(c1 - t * s1, s1 + t * c1).toFloat(),
                e.y(c1 - t * s1, s1 + t * c1).toFloat(),
                e.x(c2 + t * s2, s2 - t * c2).toFloat(),
                e.y(c2 + t * s2, s2 - t * c2).toFloat(),
                e.x(c2, s2).toFloat(),
                e.y(c2, s2).toFloat(),
            )
        }
    }

    /** The signed angle from vector (ux, uy) to (vx, vy). */
    private fun angle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
        val dot = ux * vx + uy * vy
        val len = sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy)
        val a = kotlin.math.acos((dot / len).coerceIn(-1.0, 1.0))
        return if (ux * vy - uy * vx < 0) -a else a
    }
}
