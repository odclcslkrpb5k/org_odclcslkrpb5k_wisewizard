package org.odclcslkrpb5k.wisewizard.core.svg

/** A gradient's colour at [offset] (0..1), with its own opacity. */
data class Stop(val offset: Float, val argb: Int)

/**
 * A gradient in the shape's bounding box (0..1 each way: SVG's default units): linear from ([x1],
 * [y1]) to ([x2], [y2]), or radial about ([cx], [cy]) out to [r].
 */
sealed interface Gradient {
    val stops: List<Stop>

    data class Linear(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        override val stops: List<Stop>,
    ) : Gradient

    data class Radial(val cx: Float, val cy: Float, val r: Float, override val stops: List<Stop>) :
        Gradient
}

/** How a shape is filled or stroked: a colour (ARGB) or a gradient. */
sealed interface Paint {
    data class Solid(val argb: Int) : Paint

    data class Shade(val gradient: Gradient) : Paint
}

/** A shape that clips another: its outline in the clipped shape's user space. */
data class Clip(val segs: List<Seg>, val transform: Affine)

/** A line of text, at ([x], [y]) (its baseline), anchored start, middle or end. */
data class Label(
    val text: String,
    val x: Float,
    val y: Float,
    val size: Float,
    val bold: Boolean,
    val anchor: String,
)

/** A stroke's look. */
data class Line(
    val paint: Paint,
    val width: Float,
    val cap: String = "butt",
    val join: String = "miter",
    val dash: List<Float> = emptyList(),
)

/**
 * One thing to draw, in order: its outline ([segs], or a [label]) in its own space ([transform] to
 * the drawing's), its fill and its stroke (either may be absent), opacity for each and over all,
 * the clips it lies within, and whether its stroke goes under its fill ([strokeFirst]). [bounds] is
 * its outline's box (left, top, right, bottom), where its gradients are laid.
 */
data class Item(
    val segs: List<Seg>,
    val transform: Affine,
    val fill: Paint?,
    val stroke: Line?,
    val alpha: Float = 1f,
    val fillAlpha: Float = 1f,
    val strokeAlpha: Float = 1f,
    val clips: List<Clip> = emptyList(),
    val label: Label? = null,
    val strokeFirst: Boolean = false,
    val bounds: List<Float> = listOf(0f, 0f, 0f, 0f),
)

/** A picture: its size (the viewBox's), and everything in it, back to front. */
data class Drawing(val width: Float, val height: Float, val items: List<Item>)
