package org.odclcslkrpb5k.wisewizard.core.svg

import kotlin.math.cos
import kotlin.math.sin

/**
 * A 2D affine transform: x' = a x + c y + e, y' = b x + d y + f (SVG's matrix(a b c d e f)). [then]
 * applies another inside this one: `outer.then(inner)` maps a point by inner, then outer.
 */
data class Affine(
    val a: Float = 1f,
    val b: Float = 0f,
    val c: Float = 0f,
    val d: Float = 1f,
    val e: Float = 0f,
    val f: Float = 0f,
) {
    fun then(o: Affine): Affine =
        Affine(
            a * o.a + c * o.b,
            b * o.a + d * o.b,
            a * o.c + c * o.d,
            b * o.c + d * o.d,
            a * o.e + c * o.f + e,
            b * o.e + d * o.f + f,
        )

    fun x(px: Float, py: Float): Float = a * px + c * py + e

    fun y(px: Float, py: Float): Float = b * px + d * py + f

    companion object {
        val IDENTITY: Affine = Affine()

        fun translate(tx: Float, ty: Float): Affine = Affine(e = tx, f = ty)

        fun scale(sx: Float, sy: Float): Affine = Affine(a = sx, d = sy)

        fun rotate(degrees: Float): Affine {
            val r = Math.toRadians(degrees.toDouble())
            val cs = cos(r).toFloat()
            val sn = sin(r).toFloat()
            return Affine(cs, sn, -sn, cs)
        }
    }
}

/** An SVG transform list ("translate(10 20) rotate(30) scale(2)") as one [Affine]. */
object Transforms {
    private val ITEM = Regex("([a-zA-Z]+)\\s*\\(([^)]*)\\)")

    fun parse(text: String): Affine? {
        var out = Affine.IDENTITY
        var rest = text.trim()
        while (rest.isNotEmpty()) {
            val m = ITEM.find(rest) ?: return null
            if (rest.substring(0, m.range.first).any { !it.isWhitespace() && it != ',' })
                return null
            val args =
                m.groupValues[2]
                    .split(Regex("[\\s,]+"))
                    .filter { it.isNotEmpty() }
                    .map {
                        it.toFloatOrNull() ?: return null
                    }
            out = out.then(one(m.groupValues[1], args) ?: return null)
            rest = rest.substring(m.range.last + 1).trim().trimStart(',').trim()
        }
        return out
    }

    private fun one(name: String, v: List<Float>): Affine? =
        when {
            name == "translate" && v.size in 1..2 -> Affine.translate(v[0], v.getOrElse(1) { 0f })
            name == "scale" && v.size in 1..2 -> Affine.scale(v[0], v.getOrElse(1) { v[0] })
            name == "rotate" && v.size == 1 -> Affine.rotate(v[0])
            name == "rotate" && v.size == ROTATE_ABOUT ->
                Affine.translate(v[1], v[2])
                    .then(Affine.rotate(v[0]))
                    .then(Affine.translate(-v[1], -v[2]))
            name == "matrix" && v.size == MATRIX -> Affine(v[0], v[1], v[2], v[M_D], v[M_E], v[M_F])
            else -> null
        }

    private const val ROTATE_ABOUT = 3
    private const val MATRIX = 6
    private const val M_D = 3
    private const val M_E = 4
    private const val M_F = 5
}

/** Colours as SVG writes them: #rgb, #rrggbb, or a few names; "none" is null. */
object Colors {
    private val NAMES = mapOf("white" to 0xFFFFFF, "black" to 0x000000, "red" to 0xFF0000)

    /** The colour as opaque RGB (alpha 0xFF), or null for none; [Bad] if unreadable. */
    fun parse(text: String): ColorValue {
        val t = text.trim()
        val rgb =
            when {
                t == "none" -> return ColorValue.None
                t.startsWith("url(") ->
                    return ColorValue.Ref(
                        t.removePrefix("url(").removeSuffix(")").trim().removePrefix("#")
                    )
                t.startsWith("#") && t.length == SHORT ->
                    t.drop(1).map { "$it$it" }.joinToString("").toIntOrNull(HEX)
                t.startsWith("#") && t.length == LONG -> t.drop(1).toIntOrNull(HEX)
                else -> NAMES[t]
            }
        return if (rgb == null) ColorValue.Bad else ColorValue.Rgb(rgb or OPAQUE)
    }

    private const val SHORT = 4
    private const val LONG = 7
    private const val HEX = 16
    private const val OPAQUE = -0x1000000
}

/** A colour attribute's value. */
sealed interface ColorValue {
    data class Rgb(val argb: Int) : ColorValue

    data class Ref(val id: String) : ColorValue

    data object None : ColorValue

    data object Bad : ColorValue
}
