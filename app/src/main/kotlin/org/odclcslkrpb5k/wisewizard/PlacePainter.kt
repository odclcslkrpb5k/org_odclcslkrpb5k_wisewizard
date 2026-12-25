package org.odclcslkrpb5k.wisewizard

import android.graphics.Canvas
import kotlin.math.abs
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Adventure
import org.odclcslkrpb5k.wisewizard.core.Director
import org.odclcslkrpb5k.wisewizard.core.Place
import org.odclcslkrpb5k.wisewizard.core.Pose
import org.odclcslkrpb5k.wisewizard.core.Puzzle
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.Stage
import org.odclcslkrpb5k.wisewizard.core.Visit

/** A place as it is now: its scenery and creatures, the wizard, the puzzle, and the magic. */
class PlacePainter(private val art: Art) {
    private val puzzles = PuzzlePainter(art)
    private val sparkles = Sparkles(art)
    private val marks = Marks()

    fun draw(canvas: Canvas, d: Director, v: Visit) {
        val solved = d.solvedAt?.let { d.now - it }
        art.place(canvas, "bg-${v.place.name.lowercase()}")
        earned(canvas, v, solved)
        creatures(canvas, v.place, d.now, solved)
        val across = across(v, solved)
        if (across == 0f) wizard(canvas, d, v.place)
        hint(canvas, v, solved)
        puzzles.draw(canvas, d, v)
        if (across > 0f) wizard(canvas, d, v.place, across)
        if (solved != null && v.place == Place.CAVERN)
            marks.doorway(canvas, DOOR, solved - DOOR_WAITS)
        if (solved != null) made(canvas, v, solved)
        marks.shade(canvas, STARS)
        for (i in 0 until Adventure.ROUNDS) {
            val done = i < v.round || (i == v.round && solved != null)
            art.centre(
                canvas,
                "star",
                Spot(ROUND.x + i * ROUND.size, ROUND.y, ROUND.size),
                if (done) 1f else DIM,
            )
        }
        art.centre(canvas, "home", Stage.HOME)
        art.centre(canvas, "speaker", Stage.SPEAKER)
    }

    /** What right answers have won here: the lit path, the steps of cloud, the rainbow. */
    private fun earned(canvas: Canvas, v: Visit, solved: Float?) {
        val now = (solved ?: 0f).coerceAtMost(1f)
        for (i in 0..v.round) {
            val a = if (i < v.round) 1f else now
            if (v.place == Place.FOREST) art.place(canvas, "forest-lit-$i", alpha = a)
            if (v.place == Place.SKY) art.centre(canvas, "cloud", STEPS[i], a)
        }
        if (v.place == Place.SKY && v.round == Adventure.ROUNDS - 1)
            art.place(canvas, "sky-rainbow", alpha = now)
    }

    /** The friends who wait in some places: breathing, and jumping for joy when it is solved. */
    private fun creatures(canvas: Canvas, place: Place, now: Float, solved: Float?) {
        val breath = sin(now * BREATH) * BREATHES
        val joy = if (solved != null && solved < JOY) -abs(sin(solved * JUMPS)) * JUMP else 0f
        when (place) {
            Place.FOREST -> put(canvas, "owlbear", OWLBEAR, breath + joy)
            Place.SKY -> put(canvas, "griffin", GRIFFIN, breath + joy)
            Place.TAVERN -> {
                put(canvas, "goblin", GOBLIN, breath + joy / 2)
                put(canvas, "tavern-counter", COUNTER, 0f)
                put(canvas, "goblin-hands", HANDS, 0f)
            }
            Place.GORGE,
            Place.CAVERN,
            Place.HALL -> Unit
        }
    }

    /** Piece [name] with its corner at [at], [at]'s size its scale, moved down by [dy]. */
    private fun put(canvas: Canvas, name: String, at: Spot, dy: Float) =
        art.place(canvas, name, at.copy(y = at.y + dy))

    /** How far over the bridge he has walked, once it is mended for good. */
    private fun across(v: Visit, solved: Float?): Float =
        if (v.place != Place.GORGE || v.round != Adventure.ROUNDS - 1 || solved == null) 0f
        else ((solved - WALK_WAITS) / WALKS).coerceIn(0f, 1f)

    private fun wizard(canvas: Canvas, d: Director, place: Place, across: Float = 0f) {
        val from = Stage.wizard(place)
        val up = (across * STEPS_UP).coerceAtMost(1f)
        val at =
            from.copy(
                x = from.x + (FAR_SIDE.x - from.x) * across,
                y = from.y + (FAR_SIDE.y - from.y) * up,
            )
        val t = d.now - d.poseSince
        val (dx, dy) =
            when (d.pose) {
                Pose.CHEER -> 0f to -abs(sin(t * JUMPS)) * JUMP * (1 - t / CALM).coerceAtLeast(0f)
                Pose.FIZZLE -> sin(t * SHAKES) * SHAKE * (1 - t).coerceAtLeast(0f) to 0f
                Pose.IDLE,
                Pose.CAST,
                Pose.THINK -> 0f to sin(d.now * BREATH) * BREATHES
            }
        val k = at.size
        art.place(
            canvas,
            "wizard-${d.pose.name.lowercase()}",
            Spot(at.x - FEET.x * k + dx, at.y - FEET.y * k + dy, k),
        )
    }

    /** A picture of the thing to spell, in a bubble: hers to see while she listens. */
    private fun hint(canvas: Canvas, v: Visit, solved: Float?) {
        if (v.puzzle !is Puzzle.Spelling || solved != null) return
        val at = if (v.place == Place.TAVERN) ORDER else THOUGHT
        art.centre(canvas, "bubble", at)
        art.centre(
            canvas,
            "thing-${v.puzzle.item}",
            Spot(at.x, at.y - at.size * RAISED, at.size * INSIDE),
        )
    }

    /** The magic of a solved puzzle: stars, and what was spelled springing into being. */
    private fun made(canvas: Canvas, v: Visit, age: Float) {
        val at = GOALS.getValue(v.place)
        sparkles.burst(canvas, at, age)
        if (v.puzzle !is Puzzle.Spelling) return
        val spring =
            if (age < SPRING) age / SPRING
            else 1f + sin((age - SPRING) * JUMPS) * WOBBLE / (1 + age * 2)
        art.centre(canvas, "thing-${v.puzzle.item}", at.copy(size = at.size * spring))
    }

    private companion object {
        /** The wizard's feet on his own sheet. */
        val FEET = Spot(240f, 700f, 1f)
        val ROUND = Spot(1392f, 66f, 66f)
        val STEPS = listOf(Spot(640f, 727f, 161f), Spot(830f, 685f, 161f), Spot(1020f, 637f, 161f))
        val OWLBEAR = Spot(1130f, 352f, 0.82f)
        val GRIFFIN = Spot(1190f, 352f, 0.68f)
        val GOBLIN = Spot(810f, 408.5f, 0.68f)
        val COUNTER = Spot(620f, 620f, 1f)
        val HANDS = Spot(810f, 602f, 0.68f)
        val ORDER = Spot(1152f, 498f, 200f)
        val THOUGHT = Spot(505f, 330f, 210f)
        val GOALS =
            mapOf(
                Place.GORGE to Spot(930f, 440f, 220f),
                Place.CAVERN to Spot(1080f, 470f, 220f),
                Place.FOREST to Spot(1290f, 520f, 220f),
                Place.HALL to Spot(640f, 700f, 220f),
                Place.TAVERN to Spot(732f, 560f, 190f),
                Place.SKY to Spot(1290f, 460f, 220f),
            )
        val STARS = Spot(1458f, 66f, 218f)

        /** The door: the middle of its sill, and its width. */
        val DOOR = Spot(1080f, 745f, 316f)

        /** She sees her sum whole before the door opens. */
        const val DOOR_WAITS = 0.9f
        val FAR_SIDE = Spot(1270f, 640f, 1f)
        const val WALK_WAITS = 1.4f
        const val WALKS = 2.4f
        const val STEPS_UP = 5f
        const val DIM = 0.4f
        const val BREATH = 2.2f
        const val BREATHES = 4f
        const val JOY = 2.4f
        const val JUMPS = 6f
        const val JUMP = 46f
        const val CALM = 2.6f
        const val SHAKES = 34f
        const val SHAKE = 12f
        const val RAISED = 0.05f
        const val INSIDE = 0.56f
        const val SPRING = 0.35f
        const val WOBBLE = 0.3f
    }
}
