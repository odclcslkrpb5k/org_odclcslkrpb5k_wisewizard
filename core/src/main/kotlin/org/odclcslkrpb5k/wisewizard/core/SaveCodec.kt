package org.odclcslkrpb5k.wisewizard.core

/**
 * The saved form of an [Adventure] (where she is in a place is not kept: she returns to the map).
 * Lines of plain text, items by name, so lists may grow between versions:
 *
 *     wisewizard 1
 *     skill SPELLING <turn> <levels open>
 *     card <item> <box> <due> <right> <wrong>        (of the skill above it)
 *     made <word>
 *     cleared <place>
 *     stands <word> <x> <y>                          (moved in the garden)
 *
 * Items, skills and places this version does not know are left out; anything malformed is an error
 * value, never an exception (BD-1): the game then starts afresh rather than crash.
 */
object SaveCodec {
    private const val HEADER = "wisewizard 1"

    fun encode(a: Adventure): String = buildString {
        appendLine(HEADER)
        for ((skill, p) in a.practice) {
            appendLine("skill $skill ${p.turn} ${p.open}")
            for ((item, c) in p.cards) appendLine(
                "card $item ${c.box} ${c.due} ${c.right} ${c.wrong}"
            )
        }
        for (w in a.made) appendLine("made $w")
        for (p in a.cleared) appendLine("cleared $p")
        for ((w, s) in a.arranged) appendLine("stands $w ${s.x.toInt()} ${s.y.toInt()}")
    }

    fun decode(text: String): Outcome<Adventure, String> {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.firstOrNull() != HEADER) return Outcome.Err("not a save this version reads")
        val r = Reading()
        val bad = lines.drop(1).firstOrNull { !r.line(it.split(' ')) }
        return if (bad == null) Outcome.Ok(r.adventure)
        else Outcome.Err("bad line: ${bad.take(SHOWN)}")
    }

    /** Takes in a save line by line. */
    private class Reading {
        var adventure = Adventure()
        private var skill: Skill? = null

        /** Whether the line made of [w] could be read. */
        fun line(w: List<String>): Boolean =
            when {
                w.first() == "skill" && w.size == SKILL_WORDS -> skill(w)
                w.first() == "card" && w.size == CARD_WORDS -> card(w)
                w.first() == "made" && w.size == 2 -> made(w[1])
                w.first() == "cleared" && w.size == 2 -> cleared(w[1])
                w.first() == "stands" && w.size == STANDS_WORDS -> stands(w)
                else -> false
            }

        private fun skill(w: List<String>): Boolean {
            val turn = w[2].toLongOrNull()?.takeIf { it >= 0 }
            val open = w.last().toIntOrNull()?.takeIf { it >= 1 }
            val s = Skill.entries.firstOrNull { it.name == w[1] }
            skill = s
            if (turn == null || open == null) return false
            if (s != null) set(s) { it.copy(turn = turn, open = open.coerceAtMost(it.levels.size)) }
            return true
        }

        private fun card(w: List<String>): Boolean {
            val n = w.drop(2).map { it.toLongOrNull()?.takeIf { v -> v >= 0 } ?: return false }
            val (box, due, right) = n
            if (box > Practice.TOP || maxOf(right, n.last()) > Int.MAX_VALUE) return false
            val card = Card(box.toInt(), due, right.toInt(), n.last().toInt())
            val s = skill
            if (s != null && w[1] in Lessons.levels(s).flatten())
                set(s) { it.copy(cards = it.cards + (w[1] to card)) }
            return true
        }

        private fun made(word: String): Boolean {
            if (word in Lessons.levels(Skill.SPELLING).flatten())
                adventure = adventure.copy(made = adventure.made + word)
            return true
        }

        private fun stands(w: List<String>): Boolean {
            val x = w[2].toIntOrNull()?.takeIf { it in 0..Stage.WIDTH.toInt() }
            val y = w.last().toIntOrNull()?.takeIf { it in 0..Stage.HEIGHT.toInt() }
            if (x == null || y == null) return false
            if (w[1] in Lessons.levels(Skill.SPELLING).flatten()) {
                val spot = Spot(x.toFloat(), y.toFloat(), 1f)
                adventure = adventure.copy(arranged = adventure.arranged + (w[1] to spot))
            }
            return true
        }

        private fun cleared(name: String): Boolean {
            val p = Place.entries.firstOrNull { it.name == name }
            if (p != null) adventure = adventure.copy(cleared = adventure.cleared + p)
            return true
        }

        private fun set(s: Skill, change: (Practice) -> Practice) {
            adventure =
                adventure.copy(practice = adventure.practice + (s to change(adventure.of(s))))
        }
    }

    private const val SKILL_WORDS = 4
    private const val STANDS_WORDS = 4
    private const val CARD_WORDS = 6
    private const val SHOWN = 40
}
