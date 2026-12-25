package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import androidx.core.graphics.withSave
import kotlin.math.abs
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Director
import org.odclcslkrpb5k.wisewizard.core.Place
import org.odclcslkrpb5k.wisewizard.core.Practice
import org.odclcslkrpb5k.wisewizard.core.Skill
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.Stage

/**
 * The map: a picture of each place along a dotted trail, a star on those cleared, a lock on those
 * not open yet, the next to play swelling gently; her garden below. And the parent's page.
 */
class MapPainter(private val art: Art) {
    private val sparkles = Sparkles(art)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val trail = DashPathEffect(floatArrayOf(STEP, STEP), 0f)
    private val frame = Path()

    fun draw(canvas: Canvas, d: Director) {
        canvas.drawColor(PARCHMENT)
        line.color = TRAIL
        line.strokeWidth = THICK
        line.pathEffect = trail
        for ((a, b) in Place.entries.zipWithNext()) {
            val from = Stage.map(a)
            val to = Stage.map(b)
            canvas.drawLine(from.x, from.y, to.x, to.y, line)
        }
        line.pathEffect = null
        val a = d.adventure
        val next = a.ahead
        for (p in Place.entries) {
            val at = Stage.map(p)
            val swell = if (p == next) 1 + sin(d.now * SWELLS) * SWELL else 1f
            picture(
                canvas,
                "bg-${p.name.lowercase()}",
                at.copy(size = at.size * swell),
                shut = !a.isOpen(p),
            )
            val corner = Spot(at.x + at.size * CORNER_X, at.y - at.size * CORNER_Y, BADGE)
            if (p in a.cleared) art.centre(canvas, "star", corner)
            if (!a.isOpen(p)) art.centre(canvas, "lock", Spot(at.x + rattle(d, p), at.y, LOCK))
        }
        if (next != null) wizard(canvas, Stage.map(next), d.now)
        if (a.made.isNotEmpty()) picture(canvas, "bg-garden", Stage.GARDEN, shut = false)
        for ((i, w) in a.made.toList().takeLast(SHOWN).withIndex()) art.centre(
            canvas,
            "thing-$w",
            Spot(Stage.GARDEN.x + (i - 1) * PEEK, Stage.GARDEN.y + PEEK / 2, PEEK),
        )
        d.clearedAt?.let { (place, at) ->
            if (d.now - at < Director.CELEBRATE)
                sparkles.burst(canvas, Stage.map(place), d.now - at)
        }
    }

    /** He stands beside the place to go to next, hopping: this way! */
    private fun wizard(canvas: Canvas, by: Spot, now: Float) {
        val hop = abs(sin(now * SWELLS)) * HOP
        art.place(canvas, "wizard-cheer", Spot(by.x - BESIDE, by.y - ABOVE - hop, SMALL))
    }

    /** How far [p]'s lock is shaken aside just now: it was touched, and is not open yet. */
    private fun rattle(d: Director, p: Place): Float {
        val (place, at) = d.guide.refused ?: return 0f
        val age = d.now - at
        return if (place == p && age < RATTLES) sin(age * SHAKES) * SHAKE * (1 - age / RATTLES)
        else 0f
    }

    /** Scene [name] small, framed at [at]; dimmed if [shut]. */
    private fun picture(canvas: Canvas, name: String, at: Spot, shut: Boolean) {
        val h = at.size * Stage.HEIGHT / Stage.WIDTH
        val left = at.x - at.size / 2
        val top = at.y - h / 2
        frame.rewind()
        frame.addRoundRect(left, top, left + at.size, top + h, ROUND, ROUND, Path.Direction.CW)
        canvas.withSave {
            clipPath(frame)
            art.place(this, name, Spot(left, top, at.size / Stage.WIDTH))
            if (shut) drawColor(SHADE)
        }
        line.color = Art.INK
        line.strokeWidth = FRAME
        canvas.drawPath(frame, line)
    }

    /** For a parent: how far each skill has come, and what is hard just now. */
    fun parent(canvas: Canvas, d: Director) {
        canvas.drawColor(PARCHMENT)
        art.centre(canvas, "home", Stage.HOME)
        art.write(canvas, "How it is going", TITLE, HEAD)
        for ((i, s) in Skill.entries.withIndex()) {
            val p = d.adventure.of(s)
            val y = TITLE.y + (i + 1) * ROW
            val known = p.cards.values.count { it.box >= Practice.KNOWN }
            val all = p.levels.sumOf { it.size }
            art.write(canvas, NAMES.getValue(s), Spot(TITLE.x, y, TITLE.size), HEAD * SMALLER)
            val sum = "level ${p.open} of ${p.levels.size}, $known of $all known, ${p.turn} played"
            art.write(canvas, sum, Spot(TITLE.x, y + LINE, TITLE.size), BODY)
            val hard = p.tricky.take(HARDEST)
            val says =
                if (hard.isEmpty()) "nothing tricky just now"
                else "tricky: ${hard.joinToString(", ")}"
            art.write(canvas, says, Spot(TITLE.x, y + LINE * 2, TITLE.size), BODY)
        }
    }

    private companion object {
        val TITLE = Spot(800f, 110f, 1300f)
        val NAMES =
            mapOf(
                Skill.SPELLING to "Spelling",
                Skill.SIGHT to "Words on sight",
                Skill.NUMBERS to "Numbers",
            )
        const val PARCHMENT = 0xFFF3E2BC.toInt()
        const val TRAIL = 0xFFB5803A.toInt()
        const val SHADE = 0xA0304058.toInt()
        const val STEP = 18f
        const val THICK = 12f
        const val FRAME = 6f
        const val ROUND = 26f
        const val SWELL = 0.05f
        const val SWELLS = 3f
        const val CORNER_X = 0.44f
        const val CORNER_Y = 0.25f
        const val BADGE = 92f
        const val LOCK = 74f
        const val SHOWN = 3
        const val HOP = 22f
        const val BESIDE = 290f
        const val ABOVE = 105f
        const val SMALL = 0.3f
        const val RATTLES = 0.7f
        const val SHAKES = 38f
        const val SHAKE = 16f
        const val PEEK = 76f
        const val HEAD = 64f
        const val SMALLER = 0.75f
        const val BODY = 36f
        const val ROW = 220f
        const val LINE = 52f
        const val HARDEST = 6
    }
}
