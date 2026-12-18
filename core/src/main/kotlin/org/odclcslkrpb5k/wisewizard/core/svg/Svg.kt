package org.odclcslkrpb5k.wisewizard.core.svg

import org.odclcslkrpb5k.wisewizard.core.Outcome

/**
 * Reads the game's art (SVG, as its generators write it) into a [Drawing]: groups, paths, circles,
 * ellipses, rects and text; transforms; fills and strokes in colours or gradients (in the shape's
 * bounding box); opacities; clip paths; dashes; paint order. Anything it cannot read is an error
 * naming what, never an exception and never a silent gap.
 */
object Svg {
    fun read(source: String): Outcome<Drawing, String> {
        val root =
            when (val x = Xml.read(source)) {
                is Outcome.Ok -> x.value
                is Outcome.Err -> return Outcome.Err("xml: ${x.error}")
            }
        if (root.name != "svg") return Outcome.Err("not an svg")
        val size = size(root) ?: return Outcome.Err("no size")
        val defs = Defs.of(root)
        val r = Walk(defs, size)
        r.children(root, Style())
        val err = r.error ?: defs.error
        return if (err != null) Outcome.Err(err)
        else Outcome.Ok(Drawing(size.first, size.second, r.items))
    }

    private fun size(root: Element): Pair<Float, Float>? {
        val vb = root.attrs["viewBox"]?.split(Regex("[\\s,]+"))?.mapNotNull { it.toFloatOrNull() }
        if (vb != null && vb.size == VIEWBOX) return vb[2] to vb[VIEWBOX_H]
        val w = root.attrs["width"]?.removeSuffix("px")?.toFloatOrNull()
        val h = root.attrs["height"]?.removeSuffix("px")?.toFloatOrNull()
        return if (w != null && h != null) w to h else null
    }

    private const val VIEWBOX = 4
    private const val VIEWBOX_H = 3
}

/** Gradients and clip paths by id, read before drawing. */
internal class Defs(
    val gradients: Map<String, Gradient>,
    val clips: Map<String, Element>,
    val error: String?,
) {
    companion object {
        fun of(root: Element): Defs {
            val gradients = HashMap<String, Gradient>()
            val clips = HashMap<String, Element>()
            var error: String? = null
            fun visit(e: Element) {
                val id = e.attrs["id"]
                when (e.name) {
                    "linearGradient",
                    "radialGradient" ->
                        if (id != null) {
                            val g = Gradients.of(e)
                            if (g == null) error = error ?: "bad gradient $id"
                            else gradients[id] = g
                        }
                    "clipPath" -> if (id != null) clips[id] = e
                    else -> e.elements.forEach(::visit)
                }
            }
            visit(root)
            return Defs(gradients, clips, error)
        }
    }
}

internal object Gradients {
    fun of(e: Element): Gradient? {
        val stops = e.elements.filter { it.name == "stop" }.map { stop(it) ?: return null }
        if (stops.isEmpty()) return null
        fun n(k: String, d: Float) = e.attrs[k]?.let { number(it) } ?: d
        return if (e.name == "linearGradient")
            Gradient.Linear(n("x1", 0f), n("y1", 0f), n("x2", 1f), n("y2", 0f), stops)
        else Gradient.Radial(n("cx", HALF), n("cy", HALF), n("r", HALF), stops)
    }

    private fun stop(e: Element): Stop? {
        val offset = e.attrs["offset"]?.let { number(it) } ?: 0f
        val c = Colors.parse(e.attrs["stop-color"] ?: "black") as? ColorValue.Rgb ?: return null
        val a = e.attrs["stop-opacity"]?.toFloatOrNull() ?: 1f
        return Stop(offset, withAlpha(c.argb, a))
    }

    /** A number, or a percentage as a share. */
    fun number(t: String): Float? =
        if (t.endsWith("%")) t.dropLast(1).toFloatOrNull()?.div(PERCENT) else t.toFloatOrNull()

    fun withAlpha(argb: Int, a: Float): Int =
        ((a.coerceIn(0f, 1f) * OPAQUE).toInt() shl ALPHA_SHIFT) or (argb and RGB)

    private const val HALF = 0.5f
    private const val PERCENT = 100f
    private const val OPAQUE = 255
    private const val ALPHA_SHIFT = 24
    private const val RGB = 0xFFFFFF
}
