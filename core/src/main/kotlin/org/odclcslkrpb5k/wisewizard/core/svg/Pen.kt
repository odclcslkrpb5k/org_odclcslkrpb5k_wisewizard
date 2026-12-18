package org.odclcslkrpb5k.wisewizard.core.svg

/** Follows path commands, keeping the current point, the subpath's start and the last control. */
internal class Pen {
    val segs = mutableListOf<Seg>()
    private var x = 0f
    private var y = 0f
    private var startX = 0f
    private var startY = 0f

    /** The last curve's second control point (for S and T), or null. */
    private var lastCubic: Pair<Float, Float>? = null
    private var lastQuad: Pair<Float, Float>? = null

    fun close() {
        segs += Seg.Close
        x = startX
        y = startY
        lastCubic = null
        lastQuad = null
    }

    /** Command [command] with its numbers [a] (relative ones taken from the current point). */
    fun apply(command: Char, a: FloatArray) {
        val rel = command.isLowerCase()
        when (command.uppercaseChar()) {
            'H' -> line(a.first() + if (rel) x else 0f, y)
            'V' -> line(x, a.first() + if (rel) y else 0f)
            'A' -> arc(a, rel)
            else -> pairs(command.uppercaseChar(), if (rel) shifted(a, x, y) else a)
        }
    }

    private fun pairs(c: Char, p: FloatArray) {
        when (c) {
            'M' -> move(p.first(), p.last())
            'L' -> line(p.first(), p.last())
            'C' -> cubic(p)
            'S' -> smooth(p)
            'Q' -> quad(p)
            else -> smoothQuad(p.first(), p.last())
        }
    }

    private fun move(nx: Float, ny: Float) {
        segs += Seg.Move(nx, ny)
        at(nx, ny)
        startX = nx
        startY = ny
    }

    private fun line(nx: Float, ny: Float) {
        segs += Seg.Line(nx, ny)
        at(nx, ny)
    }

    private fun at(nx: Float, ny: Float) {
        x = nx
        y = ny
        lastCubic = null
        lastQuad = null
    }

    /** A cubic curve: [p] is two controls and an end, six numbers. */
    private fun cubic(p: FloatArray) {
        segs += Seg.Cubic(p[0], p[1], p[2], p[C_Y2], p[C_X], p[C_Y])
        at(p[C_X], p[C_Y])
        lastCubic = p[2] to p[C_Y2]
    }

    private fun smooth(p: FloatArray) {
        val (cx, cy) = lastCubic ?: (x to y)
        cubic(floatArrayOf(2 * x - cx, 2 * y - cy) + p)
    }

    private fun quad(p: FloatArray) {
        segs += Seg.Quad(p[0], p[1], p[2], p[Q_Y])
        at(p[2], p[Q_Y])
        lastQuad = p[0] to p[1]
    }

    private fun smoothQuad(nx: Float, ny: Float) {
        val (cx, cy) = lastQuad ?: (x to y)
        quad(floatArrayOf(2 * x - cx, 2 * y - cy, nx, ny))
    }

    /** An elliptical arc ([a]: rx ry rotation large sweep x y) as cubic curves. */
    private fun arc(a: FloatArray, rel: Boolean) {
        val ex = a[a.size - 2] + if (rel) x else 0f
        val ey = a.last() + if (rel) y else 0f
        val curves = Arc.toCubics(x, y, a, ex, ey)
        if (curves.isEmpty()) line(ex, ey) else curves.forEach(::cubic)
    }

    private companion object {
        const val C_Y2 = 3
        const val C_X = 4
        const val C_Y = 5
        const val Q_Y = 3
    }
}

/** [a], taken as (x, y) pairs, moved by ([x], [y]). */
private fun shifted(a: FloatArray, x: Float, y: Float) =
    FloatArray(a.size) { i -> a[i] + if (i % 2 == 0) x else y }
