package org.odclcslkrpb5k.wisewizard.core

import kotlin.random.Random

/** The places of the first region, in the order they open; each practises one [skill]. */
enum class Place(val skill: Skill) {
    /** Letters are the planks of a bridge. */
    GORGE(Skill.SPELLING),

    /** Number stones open a rune door. */
    CAVERN(Skill.NUMBERS),

    /** Wisps carry words; the right one lights the path. */
    FOREST(Skill.SIGHT),

    /** Gems to count, some joining or rolling away, by a sleeping dragon. */
    HALL(Skill.NUMBERS),

    /** Orders to spell; what is spelled is served. */
    TAVERN(Skill.SPELLING),

    /** Clouds carry words; the right one is a step up. */
    SKY(Skill.SIGHT),
}

/** The puzzle in front of her, and the practice item it is about. */
sealed interface Puzzle {
    val item: String
    val misses: Int
    val done: Boolean

    data class Spelling(val spell: Spell) : Puzzle {
        override val item: String = spell.word
        override val misses: Int = spell.misses
        override val done: Boolean = spell.done
    }

    data class Words(val choice: Choice) : Puzzle {
        override val item: String = choice.answer
        override val misses: Int = choice.misses
        override val done: Boolean = choice.done
    }

    data class Stones(val door: Door) : Puzzle {
        override val item: String = door.fact.id
        override val misses: Int = door.misses
        override val done: Boolean = door.done
    }

    data class Gems(val fact: Fact, val choice: Choice) : Puzzle {
        override val item: String = fact.id
        override val misses: Int = choice.misses
        override val done: Boolean = choice.done
    }
}

/** What she does to a puzzle. */
sealed interface Move {
    data class Letter(val crystal: Int, val slot: Int) : Move

    data class Stone(val index: Int) : Move

    data class Pick(val option: String) : Move
}

/** Being at a [place]: which [round] of [Adventure.ROUNDS] (from 0), and its [puzzle]. */
data class Visit(val place: Place, val round: Int, val puzzle: Puzzle)

/**
 * One child's whole game: how each skill is going, the things she has [made] by spelling them (her
 * garden's, [arranged] as she likes), the places [cleared], and where she is ([visit], or on the
 * map). A place takes [ROUNDS] puzzles; clearing it opens the next, and any open place may be
 * played again.
 */
data class Adventure(
    val practice: Map<Skill, Practice> =
        Skill.entries.associateWith { Practice(Lessons.levels(it)) },
    val made: Set<String> = emptySet(),
    val cleared: Set<Place> = emptySet(),
    val visit: Visit? = null,
    val arranged: Map<String, Spot> = emptyMap(),
) {
    /** Where to go next: the first open place not cleared, or null once all are. */
    val ahead: Place?
        get() = Place.entries.firstOrNull { it !in cleared && isOpen(it) }

    fun of(skill: Skill): Practice = practice.getValue(skill)

    fun isOpen(place: Place): Boolean =
        place.ordinal == 0 || Place.entries[place.ordinal - 1] in cleared

    /** At [place], its first puzzle set; a place not open yet changes nothing. */
    fun enter(place: Place, random: Random): Adventure =
        if (isOpen(place)) copy(visit = Visit(place, 0, puzzle(place, null, random))) else this

    fun leave(): Adventure = copy(visit = null)

    /** After [move]; solving the puzzle is taken in by the practice, once. */
    fun play(move: Move): Adventure {
        val v = visit
        if (v == null || v.puzzle.done) return this
        val now = moved(v.puzzle, move)
        val here = copy(visit = v.copy(puzzle = now))
        if (!now.done) return here
        val skill = v.place.skill
        return here.copy(
            practice = practice + (skill to of(skill).answered(now.item, right = now.misses == 0)),
            made = if (now is Puzzle.Spelling) made + now.item else made,
            cleared = if (v.round == ROUNDS - 1) cleared + v.place else cleared,
        )
    }

    /** On from a solved puzzle: the next round, or back to the map after the last. */
    fun next(random: Random): Adventure {
        val v = visit
        if (v == null || !v.puzzle.done) return this
        if (v.round == ROUNDS - 1) return leave()
        return copy(visit = Visit(v.place, v.round + 1, puzzle(v.place, v.puzzle.item, random)))
    }

    private fun moved(p: Puzzle, move: Move): Puzzle =
        when (p) {
            is Puzzle.Spelling ->
                if (move is Move.Letter) Puzzle.Spelling(p.spell.drop(move.crystal, move.slot))
                else p
            is Puzzle.Stones ->
                if (move is Move.Stone) Puzzle.Stones(p.door.place(move.index)) else p
            is Puzzle.Words ->
                if (move is Move.Pick) Puzzle.Words(p.choice.pick(move.option)) else p
            is Puzzle.Gems ->
                if (move is Move.Pick) p.copy(choice = p.choice.pick(move.option)) else p
        }

    private fun puzzle(place: Place, last: String?, random: Random): Puzzle {
        val p = of(place.skill)
        val item = p.next(last)
        return when (place) {
            Place.GORGE,
            Place.TAVERN -> Puzzle.Spelling(Spell.of(item, minOf(p.open, MOST_EXTRA), random))
            Place.FOREST,
            Place.SKY ->
                Puzzle.Words(Choice.of(item, p.levels.take(p.open).flatten(), OPTIONS, random))
            Place.CAVERN -> Puzzle.Stones(Door.of(fact(item), STONES, random))
            Place.HALL -> gems(fact(item), random)
        }
    }

    private fun fact(item: String): Fact = checkNotNull(Fact.of(item)) { "not a fact: $item" }

    /** The gems of [f], and number tiles near its answer to choose from. */
    private fun gems(f: Fact, random: Random): Puzzle {
        val near = (maxOf(1, f.answer - NEAR)..f.answer + NEAR).map { "$it" }
        val c = Choice.of("${f.answer}", near, STONES, random)
        return Puzzle.Gems(f, c.copy(options = c.options.sortedBy { it.toInt() }))
    }

    companion object {
        /** Puzzles in a place before it is cleared. */
        const val ROUNDS: Int = 3
        private const val OPTIONS = 3
        private const val STONES = 4
        private const val MOST_EXTRA = 2
        private const val NEAR = 3
    }
}
