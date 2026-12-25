package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlin.random.Random

private const val FRAME = 1f / 30

/** Longer than a short word or a sum is enjoyed. */
private const val LONG_ENOUGH = 5f

/** Remembers all that was said, played and kept. */
private class Notes : Stagehands {
    val said = mutableListOf<String>()
    val played = mutableListOf<Tone>()
    var kept: Adventure? = null

    override fun say(words: String) {
        said += words
    }

    override fun play(tone: Tone) {
        played += tone
    }

    override fun keep(adventure: Adventure) {
        kept = adventure
    }
}

private fun Director.wait(seconds: Float) = repeat((seconds / FRAME).toInt() + 1) { tick(FRAME) }

private fun Director.tap(s: Spot) {
    down(s.x, s.y)
    tick(FRAME)
    up(s.x, s.y)
    tick(FRAME)
}

private fun Director.drag(from: Spot, to: Spot) {
    down(from.x, from.y)
    for (k in 1..5) {
        move(from.x + (to.x - from.x) * k / 5, from.y + (to.y - from.y) * k / 5)
        tick(FRAME)
    }
    up(to.x, to.y)
    tick(FRAME)
}

/** Solves what is in front of her by touch alone, as a child who knows it would. */
private fun Director.solve() {
    var n = 0
    while (solvedAt == null && n++ < 20) {
        val v = checkNotNull(adventure.visit)
        val pieces = Stage.pieces(v)
        val slots = Stage.slots(v)
        when (val p = v.puzzle) {
            is Puzzle.Words -> tap(pieces[p.choice.options.indexOf(p.choice.answer)])
            is Puzzle.Gems -> tap(pieces[p.choice.options.indexOf(p.choice.answer)])
            is Puzzle.Spelling -> {
                val s = p.spell
                val slot = s.word.indices.first { i -> s.crystals.none { it.slot == i } }
                drag(
                    pieces[
                        s.crystals.indexOfFirst { it.slot == null && it.letter == s.word[slot] }],
                    slots[slot],
                )
            }
            is Puzzle.Stones -> {
                val f = p.door.fact
                val want = if (f.adding && p.door.placed.isEmpty()) f.a else f.b
                val i =
                    p.door.stones.indices.first {
                        it !in p.door.placed && p.door.stones[it] == want
                    }
                drag(pieces[i], slots[p.door.placed.size])
            }
        }
    }
    checkNotNull(solvedAt) { "not solved by touch: $adventure" }
}

class DirectorTest :
    StringSpec({
        "the whole region is played by touch alone: every puzzle asked, praised and kept" {
            checkAll(25, Arb.int()) { seed ->
                val notes = Notes()
                val d = Director(Adventure(), Random(seed), notes)
                for (place in Place.entries) {
                    d.screen shouldBe Screen.MAP
                    d.tap(Stage.map(place))
                    checkNotNull(d.adventure.visit).place shouldBe place
                    repeat(Adventure.ROUNDS) {
                        d.solve()
                        d.pose shouldBe Pose.CHEER
                        d.wait(LONG_ENOUGH)
                    }
                    d.clearedAt?.first shouldBe place
                }
                d.adventure.cleared shouldBe Place.entries.toSet()
                notes.kept?.cleared shouldBe Place.entries.toSet()
                notes.said.size shouldBe Place.entries.size * Adventure.ROUNDS * 2
            }
        }

        "a shut place does not open; a slip fizzles, is spoken of kindly, and the piece is back" {
            val notes = Notes()
            val d = Director(Adventure(), Random(1), notes)
            d.tap(Stage.map(Place.SKY))
            d.screen shouldBe Screen.MAP
            d.guide.refused?.first shouldBe Place.SKY
            notes.said.last() shouldBe "Not yet! First, let's mend the bridge!"
            d.tap(Stage.GARDEN) // nothing made: no garden yet
            d.screen shouldBe Screen.MAP
            d.tap(Stage.map(Place.GORGE))
            val v = checkNotNull(d.adventure.visit)
            val s = checkNotNull(v.puzzle as? Puzzle.Spelling).spell
            val wrong = s.crystals.indexOfFirst { it.letter != s.word[0] }
            d.drag(Stage.pieces(v)[wrong], Stage.slots(v)[0])
            d.pose shouldBe Pose.FIZZLE
            notes.played.last() shouldBe Tones.FIZZLE
            d.held shouldBe null
            checkNotNull(d.adventure.visit).puzzle.misses shouldBe 1
            d.wait(2f)
            d.pose shouldBe Pose.IDLE
        }

        "a piece let go nowhere, or a finger resting, changes nothing; the speaker asks again" {
            val notes = Notes()
            val d = Director(Adventure(), Random(2), notes)
            d.tap(Stage.map(Place.GORGE))
            val v = checkNotNull(d.adventure.visit)
            d.drag(Stage.pieces(v)[0], Spot(300f, 300f, 1f))
            d.adventure.visit shouldBe v
            d.tap(Stage.SPEAKER)
            notes.said shouldBe listOf(Prompts.ask(v.puzzle), Prompts.ask(v.puzzle))
            d.wait(13f)
            d.pose shouldBe Pose.THINK
            notes.said.size shouldBe 3
            d.adventure.visit shouldBe v
        }

        "the map button leaves a place at once, even while a solved puzzle is enjoyed" {
            val d = Director(Adventure(), Random(3), Notes())
            d.tap(Stage.map(Place.GORGE))
            d.solve()
            d.tap(Stage.HOME)
            d.screen shouldBe Screen.MAP
            d.wait(LONG_ENOUGH)
            d.screen shouldBe Screen.MAP
            d.adventure.visit shouldBe null
        }

        "only a long hold of the map's corner opens the parent's page, and the corner closes it" {
            val d = Director(Adventure(), Random(4), Notes())
            d.tap(Stage.HOME)
            d.screen shouldBe Screen.MAP
            d.down(Stage.HOME.x, Stage.HOME.y)
            d.wait(Director.PARENT_HOLD + 0.1f)
            d.screen shouldBe Screen.PARENT
            d.up(Stage.HOME.x, Stage.HOME.y)
            d.tap(Stage.HOME)
            d.screen shouldBe Screen.MAP
        }

        "in the garden everything made can be reached: it hops, says its name, and can be moved" {
            val all = Lessons.levels(Skill.SPELLING).flatten().toSet()
            val notes = Notes()
            val d = Director(Adventure(made = all), Random(5), notes)
            d.tap(Stage.GARDEN)
            d.screen shouldBe Screen.GARDEN
            for (w in all) {
                val s = d.garden.spot(w)
                check(s.x in 60f..Stage.WIDTH - 60 && s.y in 60f..Stage.HEIGHT - 60) {
                    "$w is at $s"
                }
                d.tap(s)
                notes.said.last() shouldBe w
                check(checkNotNull(d.garden.hopped(w)) <= d.now)
            }
            d.drag(d.garden.spot("cat"), Spot(800f, 900f, 1f))
            check(d.garden.spot("cat").distance(800f, 900f) < 1f)
            val again = checkNotNull(notes.kept) { "the garden was not kept" }
            val saved = SaveCodec.decode(SaveCodec.encode(again))
            val back = Director(checkNotNull((saved as? Outcome.Ok)?.value), Random(6), Notes())
            check(back.garden.spot("cat").distance(800f, 900f) < 1f) { "the cat went back" }
        }

        "on the map he says where to go, soon, then only now and then; a long word is heard out" {
            val notes = Notes()
            val d = Director(Adventure(), Random(7), notes)
            d.wait(4f)
            notes.said shouldBe listOf("Let's mend the bridge!")
            d.wait(10f)
            notes.said.size shouldBe 1
            check(Director.enjoyed(Puzzle.Spelling(Spell("pumpkin", emptyList()))) > 6f)
        }
    })
