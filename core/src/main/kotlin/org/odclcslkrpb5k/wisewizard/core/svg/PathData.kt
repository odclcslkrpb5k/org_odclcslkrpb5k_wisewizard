package org.odclcslkrpb5k.wisewizard.core.svg

import org.odclcslkrpb5k.wisewizard.core.Outcome

/** A piece of an outline, in absolute coordinates. */
sealed interface Seg {
    data class Move(val x: Float, val y: Float) : Seg

    data class Line(val x: Float, val y: Float) : Seg

    data class Cubic(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val x: Float,
        val y: Float,
    ) : Seg

    data class Quad(val x1: Float, val y1: Float, val x: Float, val y: Float) : Seg

    data object Close : Seg
}

/**
 * SVG path data ("M10 20 C ... Z") turned into [Seg]s, absolute: every command, upper case
 * (absolute) and lower case (relative), with implicit repeats; H and V as lines, S and T with their
 * reflected control points, arcs as cubic curves.
 */
object PathData {
    fun parse(d: String): Outcome<List<Seg>, String> =
        try {
            Outcome.Ok(segs(Tokens.of(d) ?: unreadable("bad number in path")))
        } catch (e: Unreadable) {
            Outcome.Err(e.message ?: "unreadable path")
        }

    private fun segs(tokens: List<Token>): List<Seg> {
        val pen = Pen()
        var i = 0
        var command = ' '
        while (i < tokens.size) {
            val t = tokens[i]
            if (t is Token.Command) {
                command = t.c
                i++
            } else if (command == ' ') {
                unreadable("path does not start with a command")
            }
            if (command == 'Z' || command == 'z') {
                if (t !is Token.Command) unreadable("numbers after Z")
                pen.close()
                continue
            }
            val n = ARGS[command.uppercaseChar()] ?: unreadable("unknown command $command")
            pen.apply(
                command,
                numbers(tokens, i, n) ?: unreadable("too few numbers after $command"),
            )
            i += n
            // after a moveto, further pairs are linetos
            command = FOLLOW[command] ?: command
        }
        return pen.segs
    }

    private fun numbers(tokens: List<Token>, from: Int, n: Int): FloatArray? {
        if (from + n > tokens.size) return null
        val out = FloatArray(n)
        for (k in 0 until n) out[k] = (tokens[from + k] as? Token.Num)?.v ?: return null
        return out
    }

    private val FOLLOW = mapOf('M' to 'L', 'm' to 'l')

    private val ARGS =
        mapOf(
            'M' to 2,
            'L' to 2,
            'H' to 1,
            'V' to 1,
            'C' to 6,
            'S' to 4,
            'Q' to 4,
            'T' to 2,
            'A' to 7,
        )
}

/** A command letter or a number in path data. */
internal sealed interface Token {
    data class Command(val c: Char) : Token

    data class Num(val v: Float) : Token
}

internal object Tokens {
    private val NUMBER = Regex("[-+]?(\\d+\\.?\\d*|\\.\\d+)([eE][-+]?\\d+)?")
    private const val LETTERS = "MmLlHhVvCcSsQqTtAaZz"

    fun of(d: String): List<Token>? {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < d.length) {
            val c = d[i]
            when {
                c.isWhitespace() || c == ',' -> i++
                c in LETTERS -> out += Token.Command(c).also { i++ }
                else -> {
                    val m = NUMBER.matchAt(d, i) ?: return null
                    out += Token.Num(m.value.toFloat())
                    i += m.value.length
                }
            }
        }
        return out
    }
}
