package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Director
import org.odclcslkrpb5k.wisewizard.core.Fact
import org.odclcslkrpb5k.wisewizard.core.Place
import org.odclcslkrpb5k.wisewizard.core.Puzzle
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.Stage
import org.odclcslkrpb5k.wisewizard.core.Visit

/** The puzzle in front of her: slots, pieces in them, in the tray and under her finger. */
class PuzzlePainter(private val art: Art) {
    private val marks = Marks()

    fun draw(canvas: Canvas, d: Director, v: Visit) {
        when (val p = v.puzzle) {
            is Puzzle.Spelling -> spelling(canvas, d, v, p)
            is Puzzle.Stones -> stones(canvas, d, v, p)
            is Puzzle.Words -> words(canvas, d, v, p)
            is Puzzle.Gems -> gems(canvas, d, v, p)
        }
    }

    private fun spelling(canvas: Canvas, d: Director, v: Visit, p: Puzzle.Spelling) {
        val slots = Stage.slots(v)
        for (s in slots) marks.dashed(canvas, s, round = false)
        val shy = p.spell.glimmer
        for ((i, at) in Stage.pieces(v).withIndex()) {
            val c = p.spell.crystals[i]
            val slot = c.slot
            val letter = c.letter.toString()
            if (slot != null) {
                val s = slots[slot]
                art.centre(
                    canvas,
                    if (v.place == Place.GORGE) "plank" else "chalk",
                    s.copy(size = s.size + SNUG),
                )
                art.write(canvas, letter, s, s.size * LETTER)
            } else if (d.held?.piece != i) {
                if (c == shy) marks.glow(canvas, at, d.now)
                crystal(canvas, letter, at)
            }
        }
        d.held?.let { h ->
            crystal(
                canvas,
                p.spell.crystals[h.piece].letter.toString(),
                Spot(h.x, h.y - LIFT, HELD),
            )
        }
    }

    private fun crystal(canvas: Canvas, letter: String, at: Spot) {
        art.centre(canvas, "crystal", at)
        art.write(canvas, letter, at.copy(y = at.y + at.size * LOW), at.size * LETTER)
    }

    private fun stones(canvas: Canvas, d: Director, v: Visit, p: Puzzle.Stones) {
        val door = p.door
        plaque(canvas, door.fact)
        val slots = Stage.slots(v)
        for (s in slots) marks.dashed(canvas, s, round = true)
        val sign = if (door.fact.adding) "+" else "${door.fact.a} −"
        art.write(canvas, sign, if (door.fact.adding) PLUS else TAKE, SIGN, Art.GOLD)
        for ((i, at) in Stage.pieces(v).withIndex()) {
            val n = door.placed.indexOf(i)
            if (d.held?.piece == i) continue
            if (i == door.glimmer) marks.glow(canvas, at, d.now)
            stone(canvas, door.stones[i], if (n >= 0) slots[n] else at)
        }
        d.held?.let { h -> stone(canvas, door.stones[h.piece], Spot(h.x, h.y - LIFT, STONE)) }
    }

    /** A stone, its number, and as many dots, in fives. */
    private fun stone(canvas: Canvas, n: Int, at: Spot) {
        art.centre(canvas, "stone", at)
        art.write(canvas, "$n", at.copy(y = at.y - at.size * HIGH), at.size * NUMBER)
        marks.dots(canvas, n, Spot(at.x, at.y + at.size * UNDER, at.size * DOT), Art.INK)
    }

    /** What the door wants: its number and that many dots. */
    private fun plaque(canvas: Canvas, f: Fact) {
        marks.disc(canvas, PLAQUE)
        art.write(canvas, "${f.answer}", PLAQUE, PLAQUE.size * LETTER)
        marks.dots(
            canvas,
            f.answer,
            Spot(PLAQUE.x, PLAQUE.y + PLAQUE.size * DOTS_BELOW, BIG_DOT),
            Art.GOLD,
        )
    }

    private fun words(canvas: Canvas, d: Director, v: Visit, p: Puzzle.Words) {
        val sky = v.place == Place.SKY
        for ((i, s) in Stage.pieces(v).withIndex()) {
            val word = p.choice.options[i]
            val shown = if (p.done) word == p.choice.answer else word !in p.choice.gone
            if (!shown) continue
            val at = s.copy(y = s.y + sin(d.now * FLOAT + i * 2) * DRIFT)
            art.centre(
                canvas,
                if (sky) "cloud" else "wisp",
                at.copy(size = at.size * if (sky) PUFF else FLAME),
            )
            art.write(
                canvas,
                word,
                Spot(at.x, at.y + if (sky) CLOUD_LOW else WISP_LOW, at.size * WORD_WIDE),
                WORD,
            )
        }
    }

    private fun gems(canvas: Canvas, d: Director, v: Visit, p: Puzzle.Gems) {
        cushion(canvas, p.fact, (d.now * ROLL) % 1f)
        for ((i, at) in Stage.pieces(v).withIndex()) {
            val n = p.choice.options[i]
            if (n in p.choice.gone) continue
            if (p.done && n == p.choice.answer) marks.glow(canvas, at, d.now)
            art.centre(canvas, "tile", at)
            art.write(canvas, n, at, at.size * LETTER)
        }
    }

    /**
     * The gems to count: two colours to add; or those taken away rolling off, [going] of the way.
     */
    private fun cushion(canvas: Canvas, f: Fact, going: Float) {
        val all = if (f.adding) f.a + f.b else f.a
        val across = if (all > FIVE * 2) FIVE * 2 else all
        val apart = minOf(CUSHION.size, CUSHION_WIDE / across)
        for (i in 0 until all) {
            val second = i >= all - f.b
            val x = CUSHION.x + (i % across - (across - 1) / 2f) * apart
            val y = CUSHION.y - if (all > across && i < across) CUSHION.size * STACK else 0f
            val at = Spot(x, y, minOf(GEM, apart))
            when {
                !second -> art.centre(canvas, "gem-a", at)
                f.adding -> art.centre(canvas, "gem-b", at)
                else ->
                    art.centre(
                        canvas,
                        "gem-a",
                        at.copy(x = x + going * ROLL_FAR),
                        (1 - going) * FADED,
                    )
            }
        }
    }

    private companion object {
        val PLAQUE = Spot(1080f, 388f, 150f)
        val PLUS = Spot(1080f, 640f, 60f)
        val TAKE = Spot(985f, 644f, 130f)
        val CUSHION = Spot(640f, 712f, 74f)
        const val CUSHION_WIDE = 420f
        const val STACK = 0.72f
        const val GEM = 58f
        const val ROLL = 0.5f
        const val ROLL_FAR = 60f
        const val FADED = 0.75f
        const val SNUG = 6f
        const val LETTER = 0.62f
        const val LOW = 0.05f
        const val LIFT = 24f
        const val HELD = 104f
        const val STONE = 140f
        const val SIGN = 62f
        const val HIGH = 0.13f
        const val NUMBER = 0.36f
        const val UNDER = 0.13f
        const val DOT = 0.115f
        const val DOTS_BELOW = 0.72f
        const val BIG_DOT = 28f
        const val FIVE = 5
        const val FLOAT = 1.6f
        const val DRIFT = 8f
        const val PUFF = 1.18f
        const val FLAME = 1.27f
        const val CLOUD_LOW = 14f
        const val WISP_LOW = 36f
        const val WORD = 54f
        const val WORD_WIDE = 0.86f
    }
}
