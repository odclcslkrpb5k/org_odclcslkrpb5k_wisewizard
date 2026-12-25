package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import kotlin.random.Random

/** Plays the puzzle she is at to its end, missing first when [slip]. */
private fun solve(start: Adventure, slip: Boolean, r: Random): Adventure {
    var a = start
    var slips = if (slip) 1 else 0
    var n = 0
    while (n++ < 40) {
        val p = checkNotNull(a.visit).puzzle
        if (p.done) return a
        a = a.play(if (slips-- > 0) wrong(p) else right(p, r))
    }
    error("never solved: $a")
}

private fun right(p: Puzzle, r: Random): Move =
    when (p) {
        is Puzzle.Spelling -> {
            val s = p.spell
            val slot = s.word.indices.first { i -> s.crystals.none { it.slot == i } }
            Move.Letter(
                s.crystals.filter { it.slot == null && it.letter == s.word[slot] }.random(r).id,
                slot,
            )
        }
        is Puzzle.Stones -> {
            val f = p.door.fact
            val want = if (f.adding && p.door.placed.isEmpty()) f.a else f.b
            Move.Stone(
                p.door.stones.indices.first { it !in p.door.placed && p.door.stones[it] == want }
            )
        }
        is Puzzle.Words -> Move.Pick(p.choice.answer)
        is Puzzle.Gems -> Move.Pick(p.choice.answer)
    }

private fun wrong(p: Puzzle): Move =
    when (p) {
        is Puzzle.Spelling ->
            Move.Letter(p.spell.crystals.first { it.letter != p.spell.word[0] }.id, 0)
        is Puzzle.Stones ->
            Move.Stone(p.door.stones.indices.first { p.door.stones[it] != p.door.fact.b })
        is Puzzle.Words -> Move.Pick(p.choice.options.first { it != p.choice.answer })
        is Puzzle.Gems -> Move.Pick(p.choice.options.first { it != p.choice.answer })
    }

/** Every place through once, in order. */
private fun journey(
    seed: Int,
    slip: (Int) -> Boolean = { false },
    from: Adventure = Adventure(),
): Adventure {
    val r = Random(seed)
    var a = from
    var n = 0
    for (place in Place.entries) {
        a = a.enter(place, r)
        repeat(Adventure.ROUNDS) { a = solve(a, slip(n++), r).next(r) }
        a.visit shouldBe null
    }
    return a
}

/** A save is refused, or gives a game that can be saved again and played. */
private fun playable(save: String) {
    val a = (SaveCodec.decode(save) as? Outcome.Ok)?.value ?: return
    SaveCodec.decode(SaveCodec.encode(a)) shouldBe Outcome.Ok(a)
    val r = Random(save.length)
    check(solve(a.enter(Place.GORGE, r), slip = false, r).made.isNotEmpty())
}

class AdventureTest :
    StringSpec({
        "from any start the whole region can be played through, slips and all" {
            checkAll(60, Arb.int(), Arb.int(1, 5)) { seed, every ->
                val a = journey(seed, slip = { it % every == 0 })
                a.cleared shouldBe Place.entries.toSet()
                check(a.made.size in 2..6) { "made ${a.made}" }
                a.practice.values.sumOf { it.turn } shouldBe
                    Place.entries.size * Adventure.ROUNDS.toLong()
            }
        }

        "a place opens only when the one before is cleared; a shut one cannot be entered" {
            val a = Adventure()
            a.isOpen(Place.GORGE) shouldBe true
            a.isOpen(Place.CAVERN) shouldBe false
            a.enter(Place.CAVERN, Random(1)) shouldBe a
        }

        "solving counts once, and only a clean solve counts as known" {
            val r = Random(3)
            val at = Adventure().enter(Place.GORGE, r)
            val word = checkNotNull(at.visit).puzzle.item
            val clean = solve(at, slip = false, r)
            clean.of(Skill.SPELLING).card(word).right shouldBe 1
            clean.play(Move.Letter(0, 0)) shouldBe clean
            clean.made shouldBe setOf(word)
            solve(at, slip = true, r).of(Skill.SPELLING).card(word).wrong shouldBe 1
        }

        "played for a long time by a child who knows it, every kind of puzzle can still be solved" {
            var a = Adventure()
            repeat(12) { a = journey(it, from = a) }
            for (s in Skill.entries) check(a.of(s).open > 1) { "$s stuck at the first level" }
            check(a.of(Skill.SPELLING).open == 3) { "spelling at ${a.of(Skill.SPELLING).open}" }
        }

        "a save reads back as it was, but for where she stood" {
            checkAll(40, Arb.int(), Arb.int(1, 4)) { seed, every ->
                val a = journey(seed, slip = { it % every == 0 })
                val back = SaveCodec.decode(SaveCodec.encode(a.enter(Place.GORGE, Random(seed))))
                back shouldBe Outcome.Ok(a)
            }
        }

        "a save cut short, garbled or from elsewhere is read or refused, never thrown at" {
            val good = SaveCodec.encode(journey(5))
            for (n in 0..good.length) playable(good.take(n))
            checkAll(Arb.string(0, 60)) { junk ->
                check(SaveCodec.decode(junk) is Outcome.Err)
                playable("wisewizard 1\n$junk")
            }
            for (bad in
                listOf(
                    "card cat 9 0 0 0",
                    "skill SPELLING -1 1",
                    "skill SPELLING 1 0",
                    "made",
                    "x y",
                )) check(
                SaveCodec.decode("wisewizard 1\nskill SPELLING 1 1\n$bad") is Outcome.Err
            ) {
                bad
            }
            val newer =
                SaveCodec.decode(
                    "wisewizard 1\nskill MUSIC 3 1\ncard do 1 1 1 1\nmade zeppelin\ncleared MOON"
                )
            newer shouldBe Outcome.Ok(Adventure())
        }
    })
