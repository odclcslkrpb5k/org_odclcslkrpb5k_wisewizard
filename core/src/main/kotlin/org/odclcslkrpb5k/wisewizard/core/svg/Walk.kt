package org.odclcslkrpb5k.wisewizard.core.svg

import org.odclcslkrpb5k.wisewizard.core.Outcome

/** Walks the elements in order, turning each shape into an [Item] with its style resolved. */
internal class Walk(private val defs: Defs, private val size: Pair<Float, Float>) {
    val items = mutableListOf<Item>()
    var error: String? = null

    fun children(e: Element, style: Style) {
        for (c in e.elements) element(c, style)
    }

    private fun element(e: Element, parent: Style) {
        if (e.name in SKIP || error != null) return
        val (style0, bad) = parent.with(e.attrs)
        val style = style0 ?: return fail<Unit>("bad ${e.name} attribute ${bad.orEmpty()}").let {}
        val clipped = clip(e, style) ?: return
        when (e.name) {
            "g",
            "svg" -> children(e, clipped)
            "text" -> text(e, clipped)
            else -> shape(e, clipped)
        }
    }

    /** The style with this element's clip path added (in its own user space), or null on error. */
    private fun clip(e: Element, style: Style): Style? {
        val ref = e.attrs["clip-path"] ?: return style
        val id = ref.removePrefix("url(").removeSuffix(")").trim().removePrefix("#")
        val c = defs.clips[id] ?: return fail("no clip path $id")
        val parts =
            c.elements.map { part ->
                val t =
                    part.attrs["transform"]?.let {
                        Transforms.parse(it) ?: return fail("bad clip transform")
                    }
                val segs = Shapes.of(part) ?: return fail("bad clip shape in $id")
                Clip(segs, style.transform.then(t ?: Affine.IDENTITY))
            }
        return style.copy(clips = style.clips + parts)
    }

    private fun shape(e: Element, s: Style) {
        val segs = Shapes.of(e, size) ?: return fail<Unit>("bad ${e.name}").let {}
        items += item(segs, s, null) ?: return
    }

    private fun text(e: Element, s: Style) {
        fun n(k: String) = e.attrs[k]?.toFloatOrNull() ?: 0f
        val label = Label(e.text, n("x"), n("y"), s.fontSize, s.bold, s.anchor)
        items += item(emptyList(), s, label) ?: return
    }

    private fun item(segs: List<Seg>, s: Style, label: Label?): Item? {
        val fill = paint(s.fill) ?: return null
        val strokePaint = paint(s.stroke) ?: return null
        val stroke =
            (strokePaint as? Painted.Some)?.paint?.let {
                Line(it, s.strokeWidth, s.cap, s.join, s.dash)
            }
        return Item(
            segs = segs,
            transform = s.transform,
            fill = (fill as? Painted.Some)?.paint,
            stroke = stroke,
            alpha = s.alpha,
            fillAlpha = s.fillOpacity,
            strokeAlpha = s.strokeOpacity,
            clips = s.clips,
            label = label,
            strokeFirst = s.strokeFirst,
            bounds = Shapes.bounds(segs),
        )
    }

    /** A paint, none, or null (an error, recorded). */
    private fun paint(c: ColorValue): Painted? =
        when (c) {
            is ColorValue.Rgb -> Painted.Some(Paint.Solid(c.argb))
            is ColorValue.Ref ->
                defs.gradients[c.id]?.let { Painted.Some(Paint.Shade(it)) }
                    ?: fail("no gradient ${c.id}")
            ColorValue.None -> Painted.Nothing
            ColorValue.Bad -> fail("bad colour")
        }

    private sealed interface Painted {
        data class Some(val paint: Paint) : Painted

        data object Nothing : Painted
    }

    private fun <T> fail(why: String): T? {
        if (error == null) error = why
        return null
    }

    private companion object {
        val SKIP =
            setOf("defs", "linearGradient", "radialGradient", "clipPath", "stop", "title", "desc")
    }
}

/** Shapes as outlines, and outlines' boxes. */
internal object Shapes {
    fun of(e: Element, size: Pair<Float, Float> = 0f to 0f): List<Seg>? {
        fun n(k: String): Float {
            val v = e.attrs[k] ?: return 0f
            val across = k == "x" || k == "width" || k == "cx" || k == "rx"
            return Gradients.number(v)?.let {
                if (v.endsWith("%")) it * (if (across) size.first else size.second) else it
            } ?: 0f
        }
        return when (e.name) {
            "path" -> (PathData.parse(e.attrs["d"] ?: return null) as? Outcome.Ok)?.value
            "circle" -> ellipse(n("cx"), n("cy"), n("r"), n("r"))
            "ellipse" -> ellipse(n("cx"), n("cy"), n("rx"), n("ry"))
            "rect" ->
                rect(n("x"), n("y"), n("width"), n("height"), e.attrs["rx"]?.toFloatOrNull() ?: 0f)
            else -> null
        }
    }

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float): List<Seg> {
        val kx = rx * KAPPA
        val ky = ry * KAPPA
        return listOf(
            Seg.Move(cx + rx, cy),
            Seg.Cubic(cx + rx, cy + ky, cx + kx, cy + ry, cx, cy + ry),
            Seg.Cubic(cx - kx, cy + ry, cx - rx, cy + ky, cx - rx, cy),
            Seg.Cubic(cx - rx, cy - ky, cx - kx, cy - ry, cx, cy - ry),
            Seg.Cubic(cx + kx, cy - ry, cx + rx, cy - ky, cx + rx, cy),
            Seg.Close,
        )
    }

    private fun rect(x: Float, y: Float, w: Float, h: Float, r0: Float): List<Seg> {
        val r = r0.coerceAtMost(minOf(w, h) / 2)
        if (r <= 0f)
            return listOf(
                Seg.Move(x, y),
                Seg.Line(x + w, y),
                Seg.Line(x + w, y + h),
                Seg.Line(x, y + h),
                Seg.Close,
            )
        val k = r * (1 - KAPPA)
        return listOf(
            Seg.Move(x + r, y),
            Seg.Line(x + w - r, y),
            Seg.Cubic(x + w - k, y, x + w, y + k, x + w, y + r),
            Seg.Line(x + w, y + h - r),
            Seg.Cubic(x + w, y + h - k, x + w - k, y + h, x + w - r, y + h),
            Seg.Line(x + r, y + h),
            Seg.Cubic(x + k, y + h, x, y + h - k, x, y + h - r),
            Seg.Line(x, y + r),
            Seg.Cubic(x, y + k, x + k, y, x + r, y),
            Seg.Close,
        )
    }

    /** The outline's box (left, top, right, bottom), its curves sampled. */
    fun bounds(segs: List<Seg>): List<Float> {
        val b = Box()
        var px = 0f
        var py = 0f
        for (s in segs) {
            when (s) {
                is Seg.Move -> b.add(s.x, s.y)
                is Seg.Line -> b.add(s.x, s.y)
                is Seg.Quad ->
                    sample(b, floatArrayOf(px, s.x1, s.x1, s.x), floatArrayOf(py, s.y1, s.y1, s.y))
                is Seg.Cubic ->
                    sample(b, floatArrayOf(px, s.x1, s.x2, s.x), floatArrayOf(py, s.y1, s.y2, s.y))
                Seg.Close -> Unit
            }
            end(s)?.let { (ex, ey) ->
                px = ex
                py = ey
            }
        }
        return b.list()
    }

    private fun end(s: Seg): Pair<Float, Float>? =
        when (s) {
            is Seg.Move -> s.x to s.y
            is Seg.Line -> s.x to s.y
            is Seg.Quad -> s.x to s.y
            is Seg.Cubic -> s.x to s.y
            Seg.Close -> null
        }

    private class Box {
        var l = Float.MAX_VALUE
        var t = Float.MAX_VALUE
        var r = -Float.MAX_VALUE
        var b = -Float.MAX_VALUE

        fun add(x: Float, y: Float) {
            l = minOf(l, x)
            t = minOf(t, y)
            r = maxOf(r, x)
            b = maxOf(b, y)
        }

        fun list(): List<Float> = if (l > r) listOf(0f, 0f, 0f, 0f) else listOf(l, t, r, b)
    }

    /** A cubic curve ([xs], [ys]: start, two controls, end) added to [b], sampled. */
    private fun sample(b: Box, xs: FloatArray, ys: FloatArray) {
        for (i in 1..SAMPLES) {
            val t = i.toFloat() / SAMPLES
            val u = 1 - t
            val w = floatArrayOf(u * u * u, CUBIC * u * u * t, CUBIC * u * t * t, t * t * t)
            b.add(dot(w, xs), dot(w, ys))
        }
    }

    private fun dot(w: FloatArray, p: FloatArray): Float {
        var sum = 0f
        for (k in w.indices) sum += w[k] * p[k]
        return sum
    }

    private const val CUBIC = 3f
    private const val KAPPA = 0.5522848f
    private const val SAMPLES = 16
}
