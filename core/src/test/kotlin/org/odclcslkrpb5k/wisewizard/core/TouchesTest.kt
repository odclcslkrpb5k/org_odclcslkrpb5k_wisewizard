package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.random.Random

/** The emulator scenario `play` launches the game with this seed. */
private const val SEED = 7L

/** Tablet pixels (1920 wide) to a unit of the stage. */
private const val PIXELS = 1.2f

private object Quiet : Stagehands {
    override fun say(words: String) = Unit

    override fun play(tone: Tone) = Unit

    override fun keep(adventure: Adventure) = Unit
}

/** Plays through a [Director], writing each touch down as the emulator is to make it. */
private class Script(start: Adventure) {
    val lines = mutableListOf<String>()
    val d = Director(start, Random(SEED), Quiet)

    private fun px(s: Spot) = "${(s.x * PIXELS).toInt()} ${(s.y * PIXELS).toInt()}"

    fun tap(s: Spot) {
        lines += "tap ${px(s)}"
        d.down(s.x, s.y)
        d.up(s.x, s.y)
    }

    fun drag(from: Spot, to: Spot) {
        lines += "drag ${px(from)} ${px(to)}"
        d.down(from.x, from.y)
        d.move(to.x, to.y)
        d.up(to.x, to.y)
    }

    /** A wrong letter in the first place. */
    fun slip() {
        val v = checkNotNull(d.adventure.visit)
        val s = checkNotNull(v.puzzle as? Puzzle.Spelling).spell
        drag(Stage.pieces(v)[s.crystals.indexOfFirst { it.letter != s.word[0] }], Stage.slots(v)[0])
        lines += "slipped"
    }

    fun solve() {
        while (d.solvedAt == null) touch(d.adventure)
        lines += "solved ${checkNotNull(d.adventure.visit).round}"
    }

    fun rest() = repeat(100) { d.tick(0.05f) }

    private fun touch(a: Adventure) {
        val v = checkNotNull(a.visit)
        val pieces = Stage.pieces(v)
        val slots = Stage.slots(v)
        when (val p = v.puzzle) {
            is Puzzle.Words -> tap(pieces[p.choice.options.indexOf(p.choice.answer)])
            is Puzzle.Gems -> tap(pieces[p.choice.options.indexOf(p.choice.answer)])
            is Puzzle.Spelling -> {
                val s = p.spell
                val slot = s.word.indices.first { i -> s.crystals.none { it.slot == i } }
                val from = s.crystals.indexOfFirst { it.slot == null && it.letter == s.word[slot] }
                drag(pieces[from], slots[slot])
            }
            is Puzzle.Stones -> {
                val f = p.door.fact
                val want = if (f.adding && p.door.placed.isEmpty()) f.a else f.b
                val from =
                    p.door.stones.indices.first {
                        it !in p.door.placed && p.door.stones[it] == want
                    }
                drag(pieces[from], slots[p.door.placed.size])
            }
        }
    }
}

/**
 * The touches the emulator scenario makes, worked out by playing the same seed here: when the game
 * or its layout changes, this fails with the new ones to put in the file.
 */
class TouchesTest :
    StringSpec({
        "the emulator scenario's touches solve what the game sets it" {
            val first = Script(Adventure())
            first.tap(Stage.map(Place.GORGE))
            first.slip()
            repeat(Adventure.ROUNDS) {
                first.solve()
                first.rest()
            }
            first.d.screen shouldBe Screen.MAP
            var open = Adventure(cleared = Place.entries.toSet())
            val others = mutableListOf<String>()
            for (place in Place.entries.drop(1)) {
                // launched afresh for each, so the seed starts over
                val rest = Script(open)
                rest.lines += "enter ${place.name.lowercase()}"
                rest.tap(Stage.map(place))
                rest.solve()
                rest.tap(Stage.HOME)
                open = rest.d.adventure
                others += rest.lines
            }
            val wanted = (first.lines + others).joinToString("\n", postfix = "\n")
            val file = File("../test-fixtures/scenarios/play.touches")
            check(file.exists() && file.readText() == wanted) { "play.touches should be:\n$wanted" }
        }
    })
