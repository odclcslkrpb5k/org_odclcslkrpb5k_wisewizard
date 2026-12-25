package org.odclcslkrpb5k.wisewizard.core

import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

/** A place on the stage: its middle, and how wide a thing there is drawn. */
data class Spot(val x: Float, val y: Float, val size: Float) {
    fun distance(px: Float, py: Float): Float = hypot(px - x, py - y)
}

/**
 * Where things are in each place, in the art's own space ([WIDTH] by [HEIGHT]): the wizard's feet,
 * the slots a puzzle fills (where the action is), and the pieces to fill them with (in the tray, or
 * wisps and clouds in the air). Kept with the game, not its drawing, so that what is drawn and what
 * a finger touches can never differ, and so that nothing overlaps can be tested.
 */
object Stage {
    const val WIDTH: Float = 1600f
    const val HEIGHT: Float = 1000f

    /** The tray's pieces sit along this line. */
    const val TRAY_Y: Float = 912f

    /** Says the puzzle again. */
    val SPEAKER: Spot = Spot(110f, 912f, 92f)

    /** Back to the map. */
    val HOME: Spot = Spot(76f, 76f, 96f)

    private val WIZARD =
        mapOf(
            Place.GORGE to Spot(330f, 655f, 0.62f),
            Place.CAVERN to Spot(460f, 790f, 0.62f),
            Place.FOREST to Spot(300f, 780f, 0.66f),
            Place.HALL to Spot(240f, 800f, 0.62f),
            Place.TAVERN to Spot(330f, 790f, 0.66f),
            Place.SKY to Spot(290f, 768f, 0.66f),
        )

    private val WISPS =
        listOf(Spot(620f, 370f, 220f), Spot(880f, 200f, 220f), Spot(980f, 480f, 220f))
    private val CLOUDS =
        listOf(Spot(600f, 330f, 210f), Spot(850f, 250f, 210f), Spot(1100f, 330f, 210f))
    private val TWO_SOCKETS = listOf(Spot(990f, 644f, 148f), Spot(1170f, 644f, 148f))
    private val ONE_SOCKET = listOf(Spot(1150f, 644f, 148f))

    private val MAP =
        mapOf(
            Place.GORGE to Spot(330f, 270f, 360f),
            Place.CAVERN to Spot(800f, 230f, 360f),
            Place.FOREST to Spot(1270f, 270f, 360f),
            Place.HALL to Spot(1270f, 600f, 360f),
            Place.TAVERN to Spot(800f, 560f, 360f),
            Place.SKY to Spot(330f, 600f, 360f),
        )

    /** The way into her garden, under the places. */
    val GARDEN: Spot = Spot(800f, 860f, 300f)

    /** [place]'s picture on the map: its middle and its width (the stage's own shape). */
    fun map(place: Place): Spot = MAP.getValue(place)

    /** Whether ([x], [y]) is on the map picture [s]. */
    fun onMap(s: Spot, x: Float, y: Float): Boolean =
        kotlin.math.abs(x - s.x) <= s.size / 2 &&
            kotlin.math.abs(y - s.y) <= s.size / 2 * HEIGHT / WIDTH

    /** Where he stands at [place], and his scale. */
    fun wizard(place: Place): Spot = WIZARD.getValue(place)

    /** The slots [v]'s puzzle fills, in order (none where the answer is tapped). */
    fun slots(v: Visit): List<Spot> =
        when (val p = v.puzzle) {
            is Puzzle.Spelling -> letters(v.place, p.spell.word.length)
            is Puzzle.Stones -> if (p.door.sockets == 2) TWO_SOCKETS else ONE_SOCKET
            is Puzzle.Words,
            is Puzzle.Gems -> emptyList()
        }

    /** The gorge's planks along the sagging bridge, or the squares on the tavern's board. */
    private fun letters(place: Place, n: Int): List<Spot> {
        val bridge = place == Place.GORGE
        val from = if (bridge) BRIDGE_FROM else BOARD_FROM
        val to = if (bridge) BRIDGE_TO else BOARD_TO
        val step = minOf((to - from) / n, WIDEST)
        val first = (from + to - step * (n - 1)) / 2
        return List(n) { i ->
            val x = first + i * step
            val t = (x - from) / (to - from)
            val y = if (bridge) BRIDGE_Y + SAG * sin(PI.toFloat() * t) else BOARD_Y
            Spot(x, y, step - GAP)
        }
    }

    /** Where [v]'s pieces wait: crystals, stones and tiles in the tray, words in the air. */
    fun pieces(v: Visit): List<Spot> =
        when (val p = v.puzzle) {
            is Puzzle.Spelling -> tray(p.spell.crystals.size, CRYSTAL)
            is Puzzle.Stones -> tray(p.door.stones.size, STONE)
            is Puzzle.Gems -> tray(p.choice.options.size, STONE)
            is Puzzle.Words -> if (v.place == Place.SKY) CLOUDS else WISPS
        }

    private fun tray(n: Int, size: Float): List<Spot> {
        val step = minOf(TRAY_WIDTH / n, size * SPREAD)
        return List(n) { i -> Spot(TRAY_MIDDLE + (i - (n - 1) / 2f) * step, TRAY_Y, size) }
    }

    /** The slot of [v] a piece let go at ([x], [y]) is meant for: the nearest within reach. */
    fun slotAt(v: Visit, x: Float, y: Float, empty: (Int) -> Boolean): Int? =
        slots(v)
            .withIndex()
            .filter { empty(it.index) && it.value.distance(x, y) <= REACH }
            .minByOrNull { it.value.distance(x, y) }
            ?.index

    /** The piece of [v] under a finger at ([x], [y]), generously. */
    fun pieceAt(v: Visit, x: Float, y: Float): Int? =
        pieces(v)
            .withIndex()
            .filter { it.value.distance(x, y) <= it.value.size * TOUCH }
            .minByOrNull { it.value.distance(x, y) }
            ?.index

    private const val BRIDGE_FROM = 700f
    private const val BRIDGE_TO = 1155f
    private const val BRIDGE_Y = 592f
    private const val SAG = 32f
    private const val BOARD_FROM = 550f
    private const val BOARD_TO = 1210f
    private const val BOARD_Y = 318f

    /** Letters stand no farther apart than this, and this much of it is the gap. */
    private const val WIDEST = 120f
    private const val GAP = 10f
    private const val CRYSTAL = 88f
    private const val STONE = 132f
    private const val SPREAD = 1.35f
    private const val TRAY_WIDTH = 1180f
    private const val TRAY_MIDDLE = 860f

    /** How near a slot a piece may be let go: a small hand is not exact. */
    private const val REACH = 120f
    private const val TOUCH = 0.62f
}
