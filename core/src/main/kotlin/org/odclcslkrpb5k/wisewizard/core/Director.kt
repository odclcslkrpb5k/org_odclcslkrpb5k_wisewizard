package org.odclcslkrpb5k.wisewizard.core

import kotlin.random.Random

/** Which screen is up. */
enum class Screen {
    MAP,
    PLACE,
    GARDEN,

    /** How each child is getting on, for a parent. */
    PARENT,
}

/** What the wizard is doing. */
enum class Pose {
    IDLE,
    CAST,
    CHEER,
    FIZZLE,
    THINK,
}

/** A piece under her finger, where it is now. */
data class Held(val piece: Int, val x: Float, val y: Float)

/** What the game asks of the tablet: words said, sounds played, progress kept. */
interface Stagehands {
    fun say(words: String)

    fun play(tone: Tone)

    fun keep(adventure: Adventure)
}

/**
 * Runs the show: takes her touches (in the stage's own space, [Stage]) and the passing of time, and
 * decides what happens: pieces picked up and let go, the wizard's reactions, what is said and when
 * the next puzzle comes. All of it without a screen, so a whole game can be played in a test by
 * touches alone. Times are in seconds.
 */
class Director(start: Adventure, private val random: Random, private val hands: Stagehands) {
    var adventure: Adventure = start
        private set

    var screen: Screen = Screen.MAP
        private set

    /** Seconds since the show began. */
    var now: Float = 0f
        private set

    var pose: Pose = Pose.IDLE
        private set(value) {
            field = value
            poseSince = now
        }

    /** When this pose began, for its movement. */
    var poseSince: Float = 0f
        private set

    var held: Held? = null
        private set

    /** When the puzzle in front of her was solved, or null while it is not. */
    var solvedAt: Float? = null
        private set

    /** The place just cleared, celebrated on the map until [CELEBRATE] has passed. */
    var clearedAt: Pair<Place, Float>? = null
        private set

    val garden: Garden = Garden(start.arranged)
    val guide: Guide = Guide(hands)
    private var turns = random.nextInt(MANY)
    private var lastTouch = 0f
    private var cornerSince: Float? = null

    /** The finger that opened the parent's page is still down: lifting it does nothing. */
    private var spent = false

    fun tick(dt: Float) {
        now += dt
        val solved = solvedAt
        if (solved != null && now - solved >= enjoyed(adventure.visit?.puzzle)) goOn()
        if (screen == Screen.MAP) guide.tick(adventure, now)
        val length = LENGTHS[pose]
        if (length != null && now - poseSince >= length) pose = Pose.IDLE
        val waiting = screen == Screen.PLACE && solved == null && held == null
        if (waiting && pose == Pose.IDLE && now - lastTouch >= PONDER) ponder()
        val corner = cornerSince
        if (corner != null && now - corner >= PARENT_HOLD) {
            cornerSince = null
            spent = true
            screen = Screen.PARENT
        }
    }

    /** A finger down at ([x], [y]). */
    fun down(x: Float, y: Float) {
        lastTouch = now
        if (pose == Pose.THINK) pose = Pose.IDLE
        when (screen) {
            Screen.MAP -> if (Stage.HOME.distance(x, y) <= Stage.HOME.size) cornerSince = now
            Screen.PLACE -> adventure.visit?.let { pickUp(it, x, y) }
            Screen.GARDEN ->
                garden.down(adventure.made, x, y, now)?.let {
                    hands.play(Tones.HOP)
                    hands.say(it)
                }
            Screen.PARENT -> Unit
        }
    }

    fun move(x: Float, y: Float) {
        lastTouch = now
        held = held?.copy(x = x, y = y)
        if (screen == Screen.GARDEN) garden.move(x, y)
    }

    /** The finger up at ([x], [y]). */
    fun up(x: Float, y: Float) {
        lastTouch = now
        cornerSince = null
        if (garden.up()) {
            adventure = adventure.copy(arranged = garden.arranged)
            hands.keep(adventure)
        }
        val piece = held
        held = null
        val home = Stage.HOME.distance(x, y) <= Stage.HOME.size * NEARLY
        when {
            spent -> spent = false
            screen == Screen.MAP -> choose(x, y)
            home -> toMap()
            screen == Screen.PLACE && piece != null ->
                adventure.visit?.let { v -> letGo(v, piece.piece, x, y) }?.let(::act)
        }
    }

    private fun choose(x: Float, y: Float) {
        guide.hush(now)
        val place = Place.entries.firstOrNull { Stage.onMap(Stage.map(it), x, y) }
        when {
            adventure.made.isNotEmpty() && Stage.onMap(Stage.GARDEN, x, y) -> screen = Screen.GARDEN
            place == null -> Unit
            !adventure.isOpen(place) -> guide.refuse(place, adventure, now)
            else -> {
                adventure = adventure.enter(place, random)
                screen = Screen.PLACE
                begin()
            }
        }
    }

    private fun toMap() {
        adventure = adventure.leave()
        solvedAt = null
        screen = Screen.MAP
        guide.hush(now)
    }

    /** A new puzzle: asked aloud. */
    private fun begin() {
        solvedAt = null
        lastTouch = now
        pose = Pose.IDLE
        adventure.visit?.let { hands.say(Prompts.ask(it.puzzle)) }
    }

    /** Quiet a while: he scratches his head, and asks again. */
    private fun ponder() {
        begin()
        pose = Pose.THINK
    }

    private fun pickUp(v: Visit, x: Float, y: Float) {
        if (Stage.SPEAKER.distance(x, y) <= Stage.SPEAKER.size * NEARLY)
            hands.say(Prompts.ask(v.puzzle))
        val piece = Stage.pieceAt(v, x, y)
        if (solvedAt != null || piece == null) return
        val answer = picked(v.puzzle, piece)
        if (answer != null) {
            act(answer)
        } else if (inTray(v.puzzle, piece)) {
            held = Held(piece, x, y)
            hands.play(Tones.PICK)
        }
    }

    /** Plays [move], and shows her what came of it. */
    private fun act(move: Move) {
        val before = adventure.visit?.puzzle
        adventure = adventure.play(move)
        val after = adventure.visit?.puzzle
        if (before == null || after == null || after == before) return
        turns++
        when {
            after.done -> {
                solvedAt = now
                pose = Pose.CHEER
                hands.play(Tones.SOLVED)
                hands.say(Prompts.solved(after, turns))
                hands.keep(adventure)
            }
            after.misses > before.misses -> {
                pose = Pose.FIZZLE
                hands.play(Tones.FIZZLE)
                hands.say(Prompts.slip(after, turns))
            }
            else -> {
                pose = Pose.CAST
                hands.play(Tones.PLACED)
            }
        }
    }

    /** On to the next puzzle, or, the place cleared, back to the map to see it. */
    private fun goOn() {
        val place = adventure.visit?.place
        adventure = adventure.next(random)
        if (adventure.visit != null) return begin()
        toMap()
        if (place != null) clearedAt = place to now
        hands.play(Tones.CLEARED)
    }

    companion object {
        /**
         * How long a solved [p] is enjoyed: a word is spelled out letter by letter, then praised.
         */
        fun enjoyed(p: Puzzle?): Float =
            if (p is Puzzle.Spelling) SPOKEN + p.item.length * LETTER else AFTER_SOLVED

        private const val AFTER_SOLVED = 4f
        private const val SPOKEN = 3f
        private const val LETTER = 0.5f

        /** How long a cleared place shines on the map. */
        const val CELEBRATE: Float = 3f

        /** How long a parent holds the map's corner. */
        const val PARENT_HOLD: Float = 3f

        /** Quiet for this long, he scratches his head. */
        private const val PONDER = 12f
        private const val NEARLY = 0.6f
        private const val MANY = 1000
        private val LENGTHS =
            mapOf(Pose.CAST to 0.7f, Pose.CHEER to 3.4f, Pose.FIZZLE to 1.6f, Pose.THINK to 5f)
    }
}

/** The move made by touching [piece], where a touch is the answer. */
private fun picked(p: Puzzle, piece: Int): Move? =
    when (p) {
        is Puzzle.Words -> Move.Pick(p.choice.options[piece])
        is Puzzle.Gems -> Move.Pick(p.choice.options[piece])
        is Puzzle.Spelling,
        is Puzzle.Stones -> null
    }

/** Whether [piece] is still there to be picked up. */
private fun inTray(p: Puzzle, piece: Int): Boolean =
    when (p) {
        is Puzzle.Spelling -> p.spell.crystals[piece].slot == null
        is Puzzle.Stones -> piece !in p.door.placed
        is Puzzle.Words,
        is Puzzle.Gems -> false
    }

/** The move made by letting go of [piece] at ([x], [y]), or null if that is nowhere. */
private fun letGo(v: Visit, piece: Int, x: Float, y: Float): Move? =
    when (val p = v.puzzle) {
        is Puzzle.Spelling ->
            Stage.slotAt(v, x, y) { s -> p.spell.crystals.none { it.slot == s } }
                ?.let { Move.Letter(p.spell.crystals[piece].id, it) }
        is Puzzle.Stones ->
            Stage.slotAt(v, x, y) { it >= p.door.placed.size }?.let { Move.Stone(piece) }
        is Puzzle.Words,
        is Puzzle.Gems -> null
    }
