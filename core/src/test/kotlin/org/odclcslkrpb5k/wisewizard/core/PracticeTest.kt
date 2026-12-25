package org.odclcslkrpb5k.wisewizard.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll

/** [turns] turns of [skill], each answered by [knows]; [each] sees what was asked. */
private fun play(
    skill: Skill,
    turns: Int,
    knows: (String) -> Boolean,
    each: (String, Practice) -> Unit = { _, _ -> },
): Practice {
    var p = Practice(Lessons.levels(skill))
    var last: String? = null
    repeat(turns) {
        val item = p.next(last)
        each(item, p)
        p = p.answered(item, knows(item))
        last = item
    }
    return p
}

class PracticeTest :
    StringSpec({
        "every item is in one level only, and every fact reads back and is right" {
            for (s in Skill.entries) {
                val all = Lessons.levels(s).flatten()
                all.toSet().size shouldBe all.size
                check(Lessons.levels(s).all { it.isNotEmpty() })
            }
            for (id in Lessons.levels(Skill.NUMBERS).flatten()) {
                val f = checkNotNull(Fact.of(id)) { "$id does not read" }
                f.id shouldBe id
                check(f.answer in 1..20 && f.b >= 1) { "$id makes ${f.answer}" }
            }
            Fact.of("+3") shouldBe null
            Fact.of("cat") shouldBe null
        }

        "a child who knows it all reaches the last level quickly" {
            for (s in Skill.entries) {
                val levels = Lessons.levels(s).size
                val p = play(s, turns = levels * 14, knows = { true })
                check(p.open == levels) { "$s: level ${p.open} of $levels" }
            }
        }

        "a child who always misses stays on the first level, and nothing breaks" {
            checkAll(20, Arb.enum<Skill>()) { s ->
                val p = play(s, turns = 200, knows = { false })
                p.open shouldBe 1
                check(p.cards.values.all { it.box == 0 })
            }
        }

        "a child who knows only the first level stays there, and keeps getting wins" {
            val first = Lessons.levels(Skill.SPELLING).first().toSet()
            var wins = 0
            val p =
                play(Skill.SPELLING, 200, { it in first }) { item, _ -> if (item in first) wins++ }
            p.open shouldBe 2
            check(wins >= 50) { "only $wins easy ones in 200" }
            check(p.tricky.isNotEmpty() && p.tricky.none { it in first }) { "tricky: ${p.tricky}" }
        }

        "nothing is asked twice running, only open levels are asked, and a level never shuts" {
            checkAll(100, Arb.enum<Skill>(), Arb.list(Arb.boolean(), 1..150)) { s, answers ->
                var p = Practice(Lessons.levels(s))
                var last: String? = null
                for (right in answers) {
                    val item = p.next(last)
                    check(item != last) { "$item twice" }
                    check(item in Lessons.levels(s).take(p.open).flatten()) {
                        "$item is not open yet"
                    }
                    val next = p.answered(item, right)
                    check(next.open >= p.open)
                    p = next
                    last = item
                }
            }
        }

        "one got wrong comes back within a few turns; one well known waits much longer" {
            var p = Practice(Lessons.levels(Skill.SPELLING))
            val missed = p.next()
            p = p.answered(missed, right = false)
            var gap = 0
            var last: String? = missed
            while (gap < 20) {
                val item = p.next(last)
                gap++
                if (item == missed) break
                p = p.answered(item, right = true)
                last = item
            }
            check(gap <= 5) { "$missed came back after $gap turns" }
            val known =
                p.copy(cards = mapOf("cat" to Card(box = 4)), turn = 100).answered("cat", true)
            check(known.card("cat").due - known.turn > 30)
        }

        "everything in the open levels is asked in time: nothing is forgotten" {
            checkAll(20, Arb.int(0, 9)) { slip ->
                var n = 0
                val asked = mutableSetOf<String>()
                val p = play(Skill.SIGHT, 400, { n++ % 10 != slip }) { item, _ -> asked += item }
                asked shouldBe Lessons.levels(Skill.SIGHT).take(p.open).flatten().toSet()
            }
        }
    })
