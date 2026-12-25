package org.odclcslkrpb5k.wisewizard.core

import kotlin.random.Random

/** A letter crystal in the tray, or in its [slot] once placed. */
data class Crystal(val id: Int, val letter: Char, val slot: Int? = null)

/**
 * A spelling spell: [word]'s letters among the [crystals], a slot for each. A crystal dropped on an
 * empty slot whose letter it is stays; any other floats back and counts a miss. After [HELP_AFTER]
 * misses without a hit the next right crystal glimmers. Letters that repeat are interchangeable.
 * There is no failing.
 */
data class Spell(
    val word: String,
    val crystals: List<Crystal>,
    val misses: Int = 0,
    val stuck: Int = 0,
) {
    val done: Boolean
        get() = word.indices.all { s -> crystals.any { it.slot == s } }

    /** The crystal to glimmer: the first empty slot's letter, once she seems stuck. */
    val glimmer: Crystal?
        get() {
            val slot = word.indices.firstOrNull { s -> crystals.none { it.slot == s } }
            if (slot == null || stuck < HELP_AFTER) return null
            return crystals.firstOrNull { it.slot == null && it.letter == word[slot] }
        }

    /** Crystal [id] dropped on [slot]. */
    fun drop(id: Int, slot: Int): Spell {
        val c = crystals.firstOrNull { it.id == id && it.slot == null }
        val taken = crystals.any { it.slot == slot }
        if (c == null || slot !in word.indices || taken) return this
        if (c.letter != word[slot]) return copy(misses = misses + 1, stuck = stuck + 1)
        return copy(
            crystals = crystals.map { if (it.id == id) it.copy(slot = slot) else it },
            stuck = 0,
        )
    }

    companion object {
        const val HELP_AFTER: Int = 2

        /** A spell for [word] with [extra] letters it does not use, shuffled. */
        fun of(word: String, extra: Int, random: Random): Spell {
            val others = ('a'..'z').filter { it !in word }.shuffled(random).take(extra)
            val letters = (word.toList() + others).shuffled(random)
            return Spell(word, letters.mapIndexed { i, l -> Crystal(i, l) })
        }
    }
}

/**
 * A choice: one of [options] is the [answer] (the wisp carrying the spoken word, the tile with how
 * many gems there are). A wrong one drifts off ([gone]) and counts a miss, so it always ends well.
 */
data class Choice(
    val answer: String,
    val options: List<String>,
    val gone: Set<String> = emptySet(),
    val done: Boolean = false,
) {
    val misses: Int
        get() = gone.size

    fun pick(option: String): Choice =
        when {
            done || option !in options || option in gone -> this
            option == answer -> copy(done = true)
            else -> copy(gone = gone + option)
        }

    companion object {
        /** [answer] among [n] - 1 others from [pool], shuffled. */
        fun of(answer: String, pool: List<String>, n: Int, random: Random): Choice {
            val others = (pool.distinct() - answer).shuffled(random).take(n - 1)
            return Choice(answer, (others + answer).shuffled(random))
        }
    }
}

/**
 * A number door for [fact]. Adding: it shows the total, and two [stones] that make it go in its two
 * sockets, either way round. Taking away: it shows the first number and what must be left, and the
 * one stone to knock off goes in its single socket. A wrong set floats back and counts a miss, and
 * so does a first stone that none of the others can complete, at once. After [Spell.HELP_AFTER]
 * misses the next right stone glimmers. Whatever makes the number true opens it; the stones offered
 * allow one way only.
 */
data class Door(
    val fact: Fact,
    val stones: List<Int>,
    val placed: List<Int> = emptyList(),
    val misses: Int = 0,
    val done: Boolean = false,
) {
    val sockets: Int
        get() = if (fact.adding) 2 else 1

    /** The stone at [index] of [stones] put in the next empty socket. */
    fun place(index: Int): Door {
        if (done || index !in stones.indices || index in placed) return this
        val now = placed + index
        val whole = now.size == sockets
        val fits = if (whole) opens(now.map { stones[it] }) else partner(index) != null
        return if (fits) copy(placed = now, done = whole)
        else copy(placed = emptyList(), misses = misses + 1)
    }

    /** The stone that makes the total with the one at [index], or null. */
    private fun partner(index: Int): Int? =
        stones.indices.firstOrNull { it != index && stones[it] + stones[index] == fact.answer }

    /** The stone to glimmer, once she seems stuck. */
    val glimmer: Int?
        get() {
            if (done || misses < Spell.HELP_AFTER) return null
            val first = placed.firstOrNull()
            return if (first != null) partner(first)
            else stones.indexOf(if (fact.adding) fact.a else fact.b)
        }

    private fun opens(put: List<Int>): Boolean =
        if (fact.adding) put.sum() == fact.answer else fact.a - put.single() == fact.answer

    companion object {
        /** A door for [fact] with [n] stones, only one set of which opens it. */
        fun of(fact: Fact, n: Int, random: Random): Door {
            val right = if (fact.adding) listOf(fact.a, fact.b) else listOf(fact.b)
            val stones = right.toMutableList()
            for (s in (1..maxOf(fact.a, LEAST) + 2).shuffled(random)) {
                if (stones.size >= n) break
                val clash =
                    s in stones ||
                        (fact.adding &&
                            (s * 2 == fact.answer || stones.any { it + s == fact.answer }))
                if (!clash) stones += s
            }
            return Door(fact, stones.shuffled(random))
        }

        /** Small facts still get stones up to a few beyond this to choose from. */
        private const val LEAST = 6
    }
}
