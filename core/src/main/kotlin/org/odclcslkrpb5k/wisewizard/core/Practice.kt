package org.odclcslkrpb5k.wisewizard.core

/**
 * How well one item is known: its [box] (0 new or shaky, [Practice.TOP] solid) and the turn it is
 * next [due]; and how often it was got [right] and [wrong].
 */
data class Card(val box: Int = 0, val due: Long = 0, val right: Int = 0, val wrong: Int = 0)

/**
 * One child's practice of one skill: what to ask next, and what an answer teaches the game. Items
 * sit in boxes (Leitner): one got right moves up a box and comes back later, one got wrong moves
 * down and comes back soon. One right the first time it is ever seen was known already, and starts
 * higher, so a child who can do more moves on quickly. The next level opens when most of the newest
 * is known, and never shuts again. Every few turns an easy one is asked, so a hard patch always has
 * a win in it; shaky things come first, and going over known ones never holds up meeting new ones.
 * Nothing here is ever shown as a score.
 */
data class Practice(
    val levels: List<List<String>>,
    val cards: Map<String, Card> = emptyMap(),
    val turn: Long = 0,
    val open: Int = 1,
) {
    private val asked: List<String>
        get() = levels.take(open).flatten()

    fun card(item: String): Card = cards[item] ?: Card()

    /** What to ask now, never [last] again at once. The same state always asks the same. */
    fun next(last: String? = null): String {
        val choices = asked.filter { it != last }
        val seen = choices.filter { it in cards }
        val easy = seen.filter { card(it).box >= KNOWN }
        val due = seen.filter { card(it).due <= turn }
        val shaky = due.filter { card(it).box < KNOWN }
        val fresh = choices.filter { it !in cards }
        val review = turn % REVIEW_EVERY == REVIEW_EVERY - 1
        return when {
            turn % EASY_EVERY == EASY_EVERY - 1 && easy.isNotEmpty() -> easy.minBy { card(it).due }
            shaky.isNotEmpty() -> shaky.minBy { card(it).due }
            fresh.isNotEmpty() && !(review && due.isNotEmpty()) -> newest(fresh)
            due.isNotEmpty() -> due.minBy { card(it).due }
            else -> seen.minBy { card(it).due }
        }
    }

    /** A new item from the hardest open level that has one, in an order shuffled by the item. */
    private fun newest(fresh: List<String>): String {
        val level = levels.take(open).last { l -> l.any { it in fresh } }
        return level.filter { it in fresh }.minBy { (it.hashCode() * SHUFFLE) ushr 1 }
    }

    /** After [item] was answered: [right] only if it was got without a miss. */
    fun answered(item: String, right: Boolean): Practice {
        val c = card(item)
        val box =
            when {
                !right -> (c.box - 1).coerceAtLeast(0)
                item !in cards -> KNOWN
                else -> (c.box + 1).coerceAtMost(TOP)
            }
        val wait = if (right) GAPS[box] else SOON
        val now =
            Card(box, turn + 1 + wait, c.right + if (right) 1 else 0, c.wrong + if (right) 0 else 1)
        val next = copy(cards = cards + (item to now), turn = turn + 1)
        return if (next.readyForMore()) next.copy(open = open + 1) else next
    }

    /** Whether the newest open level is known well enough to open the next. */
    private fun readyForMore(): Boolean {
        if (open >= levels.size) return false
        val level = levels[open - 1]
        val known = level.count { card(it).box >= KNOWN }
        return known >= minOf(level.size, ENOUGH)
    }

    /** What she finds hard: missed at least twice and not yet known, the most missed first. */
    val tricky: List<String>
        get() =
            cards
                .filter { (_, c) -> c.wrong >= 2 && c.box < KNOWN }
                .entries
                .sortedByDescending { it.value.wrong }
                .map { it.key }

    companion object {
        const val TOP: Int = 5

        /** From this box up an item counts as known. */
        const val KNOWN: Int = 2

        /** Items known in a level before the next opens. */
        const val ENOUGH: Int = 8
        private const val EASY_EVERY = 4L
        private const val SOON = 2L

        /** Known things are gone over one turn in this many while there is something new. */
        private const val REVIEW_EVERY = 3L

        /** Turns before an item comes back, by its box. */
        private val GAPS = longArrayOf(2, 4, 8, 16, 32, 64)
        private const val SHUFFLE = 0x45D9F3B
    }
}
