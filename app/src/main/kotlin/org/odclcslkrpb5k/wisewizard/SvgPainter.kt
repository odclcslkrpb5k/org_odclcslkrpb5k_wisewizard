package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.graphics.withSave
import org.odclcslkrpb5k.wisewizard.core.svg.Affine
import org.odclcslkrpb5k.wisewizard.core.svg.Drawing
import org.odclcslkrpb5k.wisewizard.core.svg.Gradient
import org.odclcslkrpb5k.wisewizard.core.svg.Item
import org.odclcslkrpb5k.wisewizard.core.svg.Paint
import org.odclcslkrpb5k.wisewizard.core.svg.Seg

/**
 * Draws a [Drawing] (the game's art, read by the core) with Android's canvas, scaled to fit a
 * rectangle: each item's outline built once and kept, its own transform, the clips it lies in, its
 * fill (a colour, or a gradient laid over its own box), its stroke (width, caps, joins, dashes),
 * its opacities, and text, stroke under fill where the art asks.
 */
class SvgPainter(private val drawing: Drawing) {
    private class Prepared(
        val item: Item,
        val path: Path,
        val matrix: Matrix,
        val clips: List<Path>,
        val fill: AndroidPaint?,
        val stroke: AndroidPaint?,
    )

    private val prepared: List<Prepared> = drawing.items.map(::prepare)

    /** The drawing fitted inside [w] by [h] at ([x], [y]), centred, its shape kept. */
    fun draw(canvas: Canvas, x: Float, y: Float, w: Float, h: Float) {
        val s = minOf(w / drawing.width, h / drawing.height)
        canvas.withSave {
            translate(x + (w - drawing.width * s) / 2, y + (h - drawing.height * s) / 2)
            scale(s, s)
            for (p in prepared) item(this, p)
        }
    }

    private fun item(canvas: Canvas, p: Prepared) {
        canvas.withSave {
            for (c in p.clips) clipPath(c)
            concat(p.matrix)
            val label = p.item.label
            val order =
                if (p.item.strokeFirst) listOf(p.stroke, p.fill) else listOf(p.fill, p.stroke)
            for (paint in order) {
                if (paint == null) continue
                if (label == null) drawPath(p.path, paint)
                else drawText(label.text, label.x, label.y, paint)
            }
        }
    }

    private fun prepare(item: Item): Prepared {
        val box = item.bounds
        val fill =
            item.fill
                ?.let { paint(it, item.alpha * item.fillAlpha, box) }
                ?.apply { style = AndroidPaint.Style.FILL }
        val stroke =
            item.stroke?.let { line ->
                paint(line.paint, item.alpha * item.strokeAlpha, box).apply {
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = line.width
                    strokeCap = CAPS[line.cap] ?: AndroidPaint.Cap.BUTT
                    strokeJoin = JOINS[line.join] ?: AndroidPaint.Join.MITER
                    if (line.dash.isNotEmpty())
                        pathEffect = DashPathEffect(line.dash.toFloatArray(), 0f)
                }
            }
        item.label?.let { label ->
            for (p in listOfNotNull(fill, stroke)) {
                p.textSize = label.size
                p.typeface = if (label.bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                p.textAlign = ALIGN[label.anchor] ?: AndroidPaint.Align.LEFT
            }
        }
        val clips = item.clips.map { c -> path(c.segs).apply { transform(matrix(c.transform)) } }
        return Prepared(item, path(item.segs), matrix(item.transform), clips, fill, stroke)
    }

    /** A paint for [p] at [alpha]; a gradient laid over [box] (its units are the box's). */
    private fun paint(p: Paint, alpha: Float, box: List<Float>): AndroidPaint =
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            when (p) {
                is Paint.Solid -> color = p.argb
                is Paint.Shade -> {
                    shader =
                        shader(p.gradient).apply {
                            setLocalMatrix(
                                Matrix().apply {
                                    setScale(
                                        maxOf(box[2] - box[0], TINY),
                                        maxOf(box[BOTTOM] - box[1], TINY),
                                    )
                                    postTranslate(box[0], box[1])
                                }
                            )
                        }
                }
            }
            this.alpha = (this.alpha * alpha.coerceIn(0f, 1f)).toInt()
        }

    private fun shader(g: Gradient): Shader {
        val colors = g.stops.map { it.argb }.toIntArray()
        val offsets = g.stops.map { it.offset.coerceIn(0f, 1f) }.toFloatArray()
        return when (g) {
            is Gradient.Linear ->
                LinearGradient(g.x1, g.y1, g.x2, g.y2, colors, offsets, Shader.TileMode.CLAMP)
            is Gradient.Radial ->
                RadialGradient(g.cx, g.cy, maxOf(g.r, TINY), colors, offsets, Shader.TileMode.CLAMP)
        }
    }

    private fun path(segs: List<Seg>): Path =
        Path().apply {
            for (s in segs) {
                when (s) {
                    is Seg.Move -> moveTo(s.x, s.y)
                    is Seg.Line -> lineTo(s.x, s.y)
                    is Seg.Quad -> quadTo(s.x1, s.y1, s.x, s.y)
                    is Seg.Cubic -> cubicTo(s.x1, s.y1, s.x2, s.y2, s.x, s.y)
                    Seg.Close -> close()
                }
            }
        }

    private fun matrix(a: Affine): Matrix =
        Matrix().apply { setValues(floatArrayOf(a.a, a.c, a.e, a.b, a.d, a.f, 0f, 0f, 1f)) }

    private companion object {
        const val TINY = 1e-3f

        /** The bottom in a box (left, top, right, bottom). */
        const val BOTTOM = 3
        val CAPS = mapOf("round" to AndroidPaint.Cap.ROUND, "square" to AndroidPaint.Cap.SQUARE)
        val JOINS = mapOf("round" to AndroidPaint.Join.ROUND, "bevel" to AndroidPaint.Join.BEVEL)
        val ALIGN = mapOf("middle" to AndroidPaint.Align.CENTER, "end" to AndroidPaint.Align.RIGHT)
    }
}
