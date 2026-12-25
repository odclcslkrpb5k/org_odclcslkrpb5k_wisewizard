package org.odclcslkrpb5k.wisewizard.core

/**
 * What the voice says, for a child who cannot read yet: each puzzle asked in a short sentence with
 * the thing asked for last, where it is remembered, and a word when it is solved.
 */
object Prompts {
    fun ask(p: Puzzle): String =
        when (p) {
            is Puzzle.Spelling -> "Can you spell: ${p.item}?"
            is Puzzle.Words -> "Find the word: ${p.item}."
            is Puzzle.Stones -> stones(p.door.fact)
            is Puzzle.Gems -> gems(p.fact)
        }

    private fun stones(f: Fact): String =
        if (f.adding) "Which two stones make ${f.answer}?"
        else "${f.a}, take away what, leaves ${f.answer}?"

    private fun gems(f: Fact): String =
        if (f.adding) "${count(f.a)}, and ${f.b} more. How many gems?"
        else
            "${count(f.a)}. ${f.b} ${if (f.b == 1) "is" else "are"} rolling away. How many are left?"

    private fun count(n: Int) = "$n gem${if (n == 1) "" else "s"}"

    /** Said when [p] is solved; [n] picks one of a few ways, so it does not grate. */
    fun solved(p: Puzzle, n: Int): String {
        val praise = PRAISE[Math.floorMod(n, PRAISE.size)]
        return when (p) {
            is Puzzle.Spelling -> "${p.spell.word.toList().joinToString(", ")}. ${p.item}! $praise"
            is Puzzle.Words -> "${p.item}! $praise"
            is Puzzle.Stones -> "${fact(p.door.fact)}. $praise"
            is Puzzle.Gems -> "${fact(p.fact)}. $praise"
        }
    }

    private fun fact(f: Fact) =
        if (f.adding) "${f.a} and ${f.b} make ${f.answer}"
        else "${f.a} take away ${f.b} is ${f.answer}"

    /** Said after a slip: never "no" or "wrong"; a word to find is said again. */
    fun slip(p: Puzzle, n: Int): String {
        val oops = SLIPS[Math.floorMod(n, SLIPS.size)]
        return if (p is Puzzle.Words) "$oops ${ask(p)}" else oops
    }

    /** On the map: what to do next (she cannot read it, so it is said). */
    fun ahead(place: Place?): String =
        when (place) {
            Place.GORGE -> "Let's mend the bridge!"
            Place.CAVERN -> "Let's open the cavern door!"
            Place.FOREST -> "Let's light the forest path!"
            Place.HALL -> "Let's count the dragon's gems!"
            Place.TAVERN -> "Let's help the goblin cook!"
            Place.SKY -> "Let's climb the clouds!"
            null -> "Where shall we go?"
        }

    /** A place not open yet was touched. */
    fun notYet(ahead: Place?): String =
        "Not yet! First, ${ahead(ahead).replaceFirstChar { it.lowercase() }}"

    private val PRAISE = listOf("Well done!", "Magic!", "You did it!", "Wonderful!")
    private val SLIPS =
        listOf("Oops! It fizzled.", "Hmm, my beard! Try another.", "Poof! Have another go.")
}
