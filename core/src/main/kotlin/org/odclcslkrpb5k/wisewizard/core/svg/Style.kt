package org.odclcslkrpb5k.wisewizard.core.svg

/**
 * What an element draws with: the inherited properties (fill, stroke and their opacities, line
 * width, caps, joins, dashes, text size, weight and anchor, paint order), what its groups add up to
 * (opacity multiplied, transforms and clips gathered), and errors met along the way.
 */
internal data class Style(
    val fill: ColorValue = ColorValue.Rgb(BLACK),
    val fillOpacity: Float = 1f,
    val stroke: ColorValue = ColorValue.None,
    val strokeOpacity: Float = 1f,
    val strokeWidth: Float = 1f,
    val cap: String = "butt",
    val join: String = "miter",
    val dash: List<Float> = emptyList(),
    val fontSize: Float = DEFAULT_FONT,
    val bold: Boolean = false,
    val anchor: String = "start",
    val strokeFirst: Boolean = false,
    val alpha: Float = 1f,
    val transform: Affine = Affine.IDENTITY,
    val clips: List<Clip> = emptyList(),
) {
    /** This style with [attrs] applied, or the name of the attribute that could not be read. */
    fun with(attrs: Map<String, String>): Pair<Style?, String?> {
        var s = this
        for ((k, v) in attrs) {
            s = s.one(k, v) ?: return null to k
        }
        return s to null
    }

    private fun one(k: String, v: String): Style? =
        when (k) {
            "fill" -> Colors.parse(v).takeIf { it != ColorValue.Bad }?.let { copy(fill = it) }
            "stroke" -> Colors.parse(v).takeIf { it != ColorValue.Bad }?.let { copy(stroke = it) }
            "fill-opacity" -> v.toFloatOrNull()?.let { copy(fillOpacity = it) }
            "stroke-opacity" -> v.toFloatOrNull()?.let { copy(strokeOpacity = it) }
            "opacity" -> v.toFloatOrNull()?.let { copy(alpha = alpha * it) }
            "stroke-width" -> v.toFloatOrNull()?.let { copy(strokeWidth = it) }
            "stroke-linecap" -> copy(cap = v)
            "stroke-linejoin" -> copy(join = v)
            "stroke-dasharray" -> dashes(v)?.let { copy(dash = it) }
            "font-size" -> v.removeSuffix("px").toFloatOrNull()?.let { copy(fontSize = it) }
            "font-weight" -> copy(bold = v == "bold" || (v.toIntOrNull() ?: 0) >= BOLD)
            "text-anchor" -> copy(anchor = v)
            "paint-order" -> copy(strokeFirst = v.trim().startsWith("stroke"))
            "transform" -> Transforms.parse(v)?.let { copy(transform = transform.then(it)) }
            else -> this
        }

    private fun dashes(v: String): List<Float>? {
        if (v.trim() == "none") return emptyList()
        val parts = v.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
        val out = parts.map { it.toFloatOrNull() ?: return null }
        return if (out.size % 2 == 1) out + out else out
    }

    companion object {
        const val BLACK: Int = -0x1000000
        const val DEFAULT_FONT: Float = 16f
        const val BOLD: Int = 600
    }
}
