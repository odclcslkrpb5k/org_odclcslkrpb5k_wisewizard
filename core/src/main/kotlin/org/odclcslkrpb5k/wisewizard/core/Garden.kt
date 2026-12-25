package org.odclcslkrpb5k.wisewizard.core

/**
 * Her garden: everything she has made stands in it. A touch makes a thing hop and say its name; a
 * drag moves it, and there it stays ([arranged], kept with her progress).
 */
class Garden(arranged: Map<String, Spot> = emptyMap()) {
    private val moved = mutableMapOf<String, Spot>()
    private var dragged = false
    private val hops = mutableMapOf<String, Float>()
    private var held: String? = null

    /** Where [word]'s thing stands: farther back is smaller; things of the sky are up in it. */
    fun spot(word: String): Spot = moved[word] ?: home(word)

    private fun home(word: String): Spot {
        val i = ORDER.indexOf(word).coerceAtLeast(0)
        val sky = SKY.indexOf(word)
        if (sky >= 0) return Spot(SKY_X + sky * SKY_STEP, SKY_Y, SKY_SIZE)
        val row = i % ROWS
        val x = LEFT + (i / ROWS) * STEP + row * STAGGER
        return at(x, TOP + row * DEEP)
    }

    /** A spot at ([x], [y]), its size by how near it is. */
    private fun at(x: Float, y: Float): Spot =
        Spot(x, y, SMALL + (y - TOP).coerceAtLeast(0f) * NEARER)

    /** When [word] last hopped, or null. */
    fun hopped(word: String): Float? = hops[word]

    /** The things in [made], back to front. */
    fun order(made: Set<String>): List<String> = made.sortedBy { spot(it).y }

    /** Touched at ([x], [y]) at [now]: the thing there, which hops. */
    internal fun down(made: Set<String>, x: Float, y: Float, now: Float): String? {
        val word = order(made).lastOrNull { spot(it).distance(x, y) <= spot(it).size / 2 }
        held = word
        if (word != null) hops[word] = now
        return word
    }

    internal fun move(x: Float, y: Float) {
        val w = held ?: return
        put(w, x, y)
        dragged = true
    }

    private fun put(w: String, x: Float, y: Float) {
        val cx = x.coerceIn(EDGE, Stage.WIDTH - EDGE)
        moved[w] =
            if (w in SKY) Spot(cx, y.coerceIn(EDGE, SKY_LOWEST), SKY_SIZE)
            else at(cx, y.coerceIn(TOP, Stage.HEIGHT - EDGE))
    }

    init {
        for ((w, s) in arranged) put(w, s.x, s.y)
    }

    /** Where things were moved to. */
    val arranged: Map<String, Spot>
        get() = moved.toMap()

    /** The finger up: whether anything was moved. */
    internal fun up(): Boolean {
        val was = dragged
        held = null
        dragged = false
        return was
    }

    private companion object {
        val SKY = listOf("sun", "star", "moon", "rocket")
        val ORDER = Lessons.levels(Skill.SPELLING).flatten() - SKY.toSet()
        const val ROWS = 3
        const val LEFT = 120f
        const val STEP = 164f
        const val STAGGER = 36f
        const val TOP = 520f
        const val DEEP = 165f
        const val SMALL = 130f
        const val NEARER = 0.12f
        const val SKY_X = 420f
        const val SKY_STEP = 280f
        const val SKY_Y = 170f
        const val SKY_SIZE = 150f
        const val SKY_LOWEST = 330f
        const val EDGE = 80f
    }
}
