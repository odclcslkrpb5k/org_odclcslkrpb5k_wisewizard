package org.odclcslkrpb5k.wisewizard.core

/** What a child practises: each kind has its own levels and its own pace. */
enum class Skill {
    /** Spelling a thing's name, which makes the thing. */
    SPELLING,

    /** Knowing a common word on sight. */
    SIGHT,

    /** Adding and taking away. */
    NUMBERS,
}

/** A number fact: [a] and [b] added, or [b] taken from [a]. */
data class Fact(val a: Int, val b: Int, val adding: Boolean) {
    val answer: Int
        get() = if (adding) a + b else a - b

    /** How it is saved and practised: "3+4", "9-2". */
    val id: String
        get() = "$a${if (adding) '+' else '-'}$b"

    companion object {
        fun of(id: String): Fact? {
            val at = id.indexOfFirst { it == '+' || it == '-' }
            if (at <= 0) return null
            val a = id.take(at).toIntOrNull()
            val b = id.drop(at + 1).toIntOrNull()
            return if (a == null || b == null) null else Fact(a, b, id[at] == '+')
        }
    }
}

/**
 * The levels of each [Skill], easiest first. Spelling words are all things that can be drawn, as
 * spelling one makes it. An item belongs to one level only; items may be added, never renamed (what
 * a child has learned is saved by name).
 */
object Lessons {
    private val SPELLING =
        listOf(
            words("cat sun hat bed cup dog pig hen bug fox"),
            words("key star tree lamp boat frog fish drum moon ship"),
            words("bridge castle dragon rocket candle rabbit flower ladder basket pumpkin"),
        )

    private val SIGHT =
        listOf(
            words("the and is it in you to me we go"),
            words("said come here look what they was have this with"),
            words("where there because could would their people every after again"),
        )

    private val NUMBERS: List<List<String>> =
        listOf(
            adding(2..FIVE),
            adding(FIVE + 1..TEN),
            takingAway(2..TEN),
            adding(TEN + 1..TWENTY).filter { easyBridge(it) },
            takingAway(TEN + 1..TWENTY).filter { easyBridge(it) },
        )

    fun levels(skill: Skill): List<List<String>> =
        when (skill) {
            Skill.SPELLING -> SPELLING
            Skill.SIGHT -> SIGHT
            Skill.NUMBERS -> NUMBERS
        }

    private fun words(list: String) = list.split(' ')

    /** Every sum with a total in [totals], the bigger number first. */
    private fun adding(totals: IntRange): List<String> = totals.flatMap { t ->
        (1..t / 2).map { b -> Fact(t - b, b, adding = true).id }
    }

    /** Every taking away from a number in [from] that leaves at least one. */
    private fun takingAway(from: IntRange): List<String> = from.flatMap { a ->
        (1 until a).map { b -> Fact(a, b, adding = false).id }
    }

    /** Past ten, only facts whose second number is a single digit. */
    private fun easyBridge(id: String): Boolean = (Fact.of(id)?.b ?: TEN) < TEN

    private const val FIVE = 5
    private const val TEN = 10
    private const val TWENTY = 20
}
