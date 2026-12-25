package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlin.random.Random

private val WORDS = Lessons.levels(Skill.SPELLING).flatten()
private val FACTS = Lessons.levels(Skill.NUMBERS).flatten().mapNotNull(Fact::of)

class PuzzlesTest :
    StringSpec({
        "every word can be spelled from its crystals, in any order, repeated letters either way" {
            checkAll(Arb.element(WORDS), Arb.int()) { word, seed ->
                val r = Random(seed)
                var s = Spell.of(word, extra = 2, r)
                s.crystals.size shouldBe word.length + 2
                for (slot in word.indices.shuffled(r)) {
                    val c =
                        s.crystals.filter { it.slot == null && it.letter == word[slot] }.random(r)
                    s = s.drop(c.id, slot)
                }
                check(s.done && s.misses == 0) { "$word: $s" }
            }
        }

        "a wrong letter floats back; after two the right one glimmers, and a hit clears that" {
            var s = Spell.of("cat", extra = 2, Random(1))
            val wrong = s.crystals.first { it.letter != 'c' }
            s = s.drop(wrong.id, 0)
            s.misses shouldBe 1
            s.glimmer shouldBe null
            s.crystals.all { it.slot == null } shouldBe true
            s = s.drop(wrong.id, 0)
            s.glimmer?.letter shouldBe 'c'
            s = s.drop(checkNotNull(s.glimmer).id, 0)
            s.glimmer shouldBe null
            s.misses shouldBe 2
        }

        "dropping on a filled slot, off the end, or a crystal already placed changes nothing" {
            var s = Spell.of("cat", extra = 0, Random(2))
            val c = s.crystals.first { it.letter == 'c' }
            s = s.drop(c.id, 0)
            s.drop(s.crystals.first { it.letter == 'a' }.id, 0) shouldBe s
            s.drop(c.id, 1) shouldBe s
            s.drop(s.crystals.first { it.letter == 'a' }.id, 9) shouldBe s
        }

        "a door has one set of stones that opens it, and any other set floats back" {
            checkAll(Arb.element(FACTS), Arb.int()) { fact, seed ->
                val d = Door.of(fact, n = 4, Random(seed))
                d.stones.size shouldBe 4
                val i = d.stones.indices
                val tries =
                    if (fact.adding)
                        i.flatMap { a -> i.filter { it > a }.map { b -> listOf(a, b) } }
                    else i.map { listOf(it) }
                val opened = tries.map { t -> t.fold(d) { door, k -> door.place(k) } }
                opened.count { it.done } shouldBe 1
                opened.filter { !it.done }.forEach { check(it.misses in 1..2) }
            }
        }

        "a door for adding opens with its stones either way round" {
            val d = Door(Fact(3, 4, adding = true), listOf(3, 4, 5, 6))
            d.place(0).place(1).done shouldBe true
            d.place(1).place(0).done shouldBe true
            d.place(0).place(0).placed shouldBe listOf(0)
        }

        "a stone nothing completes floats back at once; after two misses the right ones glimmer" {
            val d = Door(Fact(2, 2, adding = true), listOf(4, 2, 7, 2))
            val once = d.place(0)
            check(once.placed.isEmpty() && once.misses == 1 && once.glimmer == null)
            val twice = once.place(2)
            twice.glimmer shouldBe 1
            twice.place(1).glimmer shouldBe 3
            twice.place(1).place(3).done shouldBe true
            val away = Door(Fact(9, 2, adding = false), listOf(5, 2, 3, 1)).place(0).place(2)
            away.glimmer shouldBe 1
        }

        "a choice always ends well: wrong ones drift off, the right one ends it" {
            checkAll(Arb.element(Lessons.levels(Skill.SIGHT).flatten()), Arb.int()) { word, seed ->
                val pool = Lessons.levels(Skill.SIGHT).flatten()
                var c = Choice.of(word, pool, n = 3, Random(seed))
                c.options.toSet().size shouldBe 3
                for (o in c.options.filter { it != word }) c = c.pick(o)
                c.misses shouldBe 2
                c = c.pick(word)
                check(c.done && c.pick("nothing") == c)
            }
        }
    })
