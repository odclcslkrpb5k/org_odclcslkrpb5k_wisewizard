package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlin.math.abs
import kotlin.random.Random

/** Every place with every item it can ask. */
private val ALL: List<Pair<Place, String>> =
    Place.entries.flatMap { p -> Lessons.levels(p.skill).flatten().map { p to it } }

/** [place]'s puzzle about [item], as the game makes it on the last level (the most pieces). */
private fun visit(place: Place, item: String, seed: Int): Visit {
    val only =
        Practice(listOf(listOf(item)) + Lessons.levels(place.skill), open = 3).let {
            it.copy(
                cards =
                    it.levels.flatten().filter { i -> i != item }.associateWith { Card(due = 99) }
            )
        }
    val open =
        Adventure(
            practice = Adventure().practice + (place.skill to only),
            cleared = Place.entries.toSet(),
        )
    return checkNotNull(open.enter(place, Random(seed)).visit)
}

class StageTest :
    StringSpec({
        "whatever is asked, pieces and slots are on the stage and none touch, buttons included" {
            for ((place, item) in ALL) {
                val v = visit(place, item, 1)
                v.puzzle.item shouldBe item
                val spots = Stage.pieces(v) + Stage.slots(v) + Stage.HOME + Stage.SPEAKER
                for ((i, a) in spots.withIndex()) {
                    check(a.size >= 50f) { "$place $item: a piece only ${a.size} wide" }
                    check(
                        a.x - a.size / 2 >= 0 &&
                            a.x + a.size / 2 <= Stage.WIDTH &&
                            a.y + a.size / 2 <= Stage.HEIGHT
                    )
                    for (b in spots.drop(i + 1)) {
                        val apart = maxOf(abs(a.x - b.x), abs(a.y - b.y))
                        check(apart >= (a.size + b.size) / 2 - 1) {
                            "$place $item: $a and $b touch"
                        }
                    }
                }
            }
        }

        "a piece is picked up where it is drawn, and lands in the slot it is let go over" {
            checkAll(300, Arb.element(ALL), Arb.int(), Arb.int(-20, 20)) { (place, item), seed, off
                ->
                val v = visit(place, item, seed)
                Stage.pieces(v).forEachIndexed { i, s ->
                    Stage.pieceAt(v, s.x + off, s.y + off) shouldBe i
                }
                Stage.slots(v).forEachIndexed { i, s ->
                    Stage.slotAt(v, s.x + off, s.y + off) { true } shouldBe i
                }
                Stage.slotAt(v, Stage.SPEAKER.x, Stage.SPEAKER.y) { true } shouldBe null
            }
        }

        "every puzzle can be asked and praised aloud, and a slip is never called wrong" {
            checkAll(300, Arb.element(ALL), Arb.int()) { (place, item), n ->
                val p = visit(place, item, n).puzzle
                check(Prompts.ask(p).length in 10..70) { Prompts.ask(p) }
                check(Prompts.solved(p, n).isNotBlank())
                check(
                    listOf("no", "wrong", "bad").none {
                        it in
                            Prompts.slip(p, n)
                                .removeSuffix(Prompts.ask(p))
                                .lowercase()
                                .split(Regex("\\W+"))
                    }
                )
            }
            Prompts.ask(Puzzle.Gems(Fact(5, 1, false), Choice("4", listOf("4")))) shouldBe
                "5 gems. 1 is rolling away. How many are left?"
        }

        "the wizard stands on the stage in every place, left of the goal" {
            checkAll(Arb.enum<Place>()) {
                check(Stage.wizard(it).x < 500 && Stage.wizard(it).y in 600f..820f)
            }
        }

        "every sound is short, gentle, audible, and starts and ends at silence" {
            for (t in Tones.ALL) {
                val peak = (Tones.PEAK * Short.MAX_VALUE).toInt() + 1
                check(t.samples.size in 500..Tones.RATE * 2) { "${t.name}: ${t.samples.size}" }
                check(
                    t.samples.all { abs(it.toInt()) <= peak } &&
                        t.samples.any { abs(it.toInt()) > peak / 4 }
                ) {
                    t.name
                }
                check(abs(t.samples.first().toInt()) < 400 && abs(t.samples.last().toInt()) < 400) {
                    "${t.name} clicks"
                }
            }
        }
    })
