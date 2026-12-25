package org.odclcslkrpb5k.wisewizard.core.svg

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import org.odclcslkrpb5k.wisewizard.core.Lessons
import org.odclcslkrpb5k.wisewizard.core.Outcome
import org.odclcslkrpb5k.wisewizard.core.Place
import org.odclcslkrpb5k.wisewizard.core.Pose
import org.odclcslkrpb5k.wisewizard.core.Skill
import org.odclcslkrpb5k.wisewizard.core.Stage

/** [o]'s value, or a failure saying what it was instead. */
private fun <T> ok(o: Outcome<T, String>): T =
    checkNotNull((o as? Outcome.Ok)?.value) { "not ok: $o" }

/** [o]'s error, or a failure saying it was not one. */
private fun err(o: Outcome<*, String>): String =
    checkNotNull((o as? Outcome.Err)?.error) { "not an error: $o" }

private fun segs(d: String): List<Seg> = ok(PathData.parse(d))

private fun near(a: Float, b: Float, eps: Float = 0.01f) = abs(a - b) <= eps

private fun end(s: Seg): Pair<Float, Float>? =
    when (s) {
        is Seg.Move -> s.x to s.y
        is Seg.Line -> s.x to s.y
        is Seg.Cubic -> s.x to s.y
        is Seg.Quad -> s.x to s.y
        Seg.Close -> null
    }

private val ART = File("../app/src/main/assets/art")

class SvgTest :
    StringSpec({
        "xml: elements, both quotes, entities, comments, self-closing; anything broken is an error" {
            val x =
                Xml.read(
                    "<?xml version=\"1.0\"?><!-- hi --><a k='1' j=\"&lt;2&amp;\"><b/>t&#65;<c>x</c></a>"
                )
            val a = ok(x)
            a.attrs shouldBe mapOf("k" to "1", "j" to "<2&")
            a.elements.map { it.name } shouldBe listOf("b", "c")
            a.text shouldBe "tA"
            check(Xml.read("<a><b></a>") is Outcome.Err)
            check(Xml.read("<a k=1/>") is Outcome.Err)
            check(Xml.read("<a>&bogus;</a>") is Outcome.Err)
            check(Xml.read("<a>this & that</a>") is Outcome.Err)
        }

        "no file, however cut short or garbled, throws: it is read or it is an error" {
            val source = File(ART, "bg-cavern.svg").readText()
            checkAll(200, Arb.int(0, source.length)) { n ->
                val r = Svg.read(source.take(n))
                check(r is Outcome.Ok || r is Outcome.Err)
            }
            checkAll(200, Arb.int(0, source.length - 1), Arb.int(0, 127)) { at, c ->
                val garbled = source.substring(0, at) + c.toChar() + source.substring(at + 1)
                val r = Svg.read(garbled)
                check(r is Outcome.Ok || r is Outcome.Err)
            }
        }

        "relative commands are the absolute ones from where the pen is" {
            checkAll(Arb.list(Arb.float(-500f, 500f, includeNaNs = false), 12..12)) { v ->
                val p = v.map { if (it.isFinite()) it else 0f }
                val abs =
                    "M${p[0]} ${p[1]} L${p[2]} ${p[3]} C${p[4]} ${p[5]} ${p[6]} ${p[7]} ${p[8]} ${p[9]} Q${p[10]} ${p[11]} ${p[0]} ${p[1]} Z"
                val rel =
                    "m${p[0]} ${p[1]} l${p[2]-p[0]} ${p[3]-p[1]} " +
                        "c${p[4]-p[2]} ${p[5]-p[3]} ${p[6]-p[2]} ${p[7]-p[3]} ${p[8]-p[2]} ${p[9]-p[3]} " +
                        "q${p[10]-p[8]} ${p[11]-p[9]} ${p[0]-p[8]} ${p[1]-p[9]} z"
                val a = segs(abs).mapNotNull(::end)
                val r = segs(rel).mapNotNull(::end)
                a.size shouldBe r.size
                a.zip(r).forEach { (u, w) ->
                    check(near(u.first, w.first, 0.05f) && near(u.second, w.second, 0.05f)) {
                        "$u vs $w"
                    }
                }
            }
        }

        "after a move, more pairs are lines; H and V; S reflects the last control" {
            segs("M0 0 10 0 10 10") shouldBe
                listOf(Seg.Move(0f, 0f), Seg.Line(10f, 0f), Seg.Line(10f, 10f))
            segs("M1 2 H5 V7 h-1 v-1") shouldBe
                listOf(
                    Seg.Move(1f, 2f),
                    Seg.Line(5f, 2f),
                    Seg.Line(5f, 7f),
                    Seg.Line(4f, 7f),
                    Seg.Line(4f, 6f),
                )
            val s = segs("M0 0 C0 10 10 10 10 0 S20 -10 20 0")
            checkNotNull(s[2] as? Seg.Cubic).let {
                check(near(it.x1, 10f) && near(it.y1, -10f)) { "$it" }
            }
            check(PathData.parse("10 10") is Outcome.Err)
            check(PathData.parse("M10") is Outcome.Err)
        }

        "an arc ends where it says, and its curve stays on its circle" {
            checkAll(Arb.float(5f, 200f, includeNaNs = false), Arb.int(0, 1), Arb.int(0, 1)) {
                r0,
                large,
                sweep ->
                val r = if (r0.isFinite()) r0 else 50f
                val s = segs("M0 0 A$r $r 0 $large $sweep ${r} ${r}")
                val last = checkNotNull(end(s.last()))
                check(near(last.first, r, 0.05f) && near(last.second, r, 0.05f)) { "ends at $last" }
                // the curve's points lie on a circle of radius r about one of the two possible
                // centres
                for (c in s.filterIsInstance<Seg.Cubic>()) {
                    val d1 = hypot(c.x - 0f, c.y - r)
                    val d2 = hypot(c.x - r, c.y - 0f)
                    check(near(d1, r, 0.05f * r) || near(d2, r, 0.05f * r)) { "$c off the circle" }
                }
            }
        }

        "transforms compose in order; rotate about a point keeps that point" {
            val t = checkNotNull(Transforms.parse("translate(10 0) scale(2)"))
            check(near(t.x(1f, 0f), 12f))
            val rot = checkNotNull(Transforms.parse("rotate(90)"))
            check(near(rot.x(1f, 0f), 0f) && near(rot.y(1f, 0f), 1f))
            val about = checkNotNull(Transforms.parse("rotate(37 5 7)"))
            check(near(about.x(5f, 7f), 5f) && near(about.y(5f, 7f), 7f))
            check(Transforms.parse("skew(3)") == null)
        }

        "every piece of the game's art reads, all of it, its gradients and clips found" {
            val files = checkNotNull(ART.listFiles()).filter { it.extension == "svg" }
            check(files.size >= 60) { "only ${files.size} pieces" }
            for (f in files) check(ok(Svg.read(f.readText())).items.isNotEmpty()) {
                "${f.name} is empty"
            }
            for (place in Place.entries) {
                val d = ok(Svg.read(File(ART, "bg-${place.name.lowercase()}.svg").readText()))
                check(d.width == Stage.WIDTH && d.height == Stage.HEIGHT)
                check(d.items.size > 25 && d.items.any { it.fill is Paint.Shade }) {
                    "$place is bare"
                }
            }
            for (w in Lessons.levels(Skill.SPELLING).flatten()) check(
                File(ART, "thing-$w.svg").exists()
            ) {
                "no $w"
            }
            for (p in Pose.entries) check(File(ART, "wizard-${p.name.lowercase()}.svg").exists()) {
                "no $p"
            }
            val hall = ok(Svg.read(File(ART, "bg-hall.svg").readText()))
            check(hall.items.count { it.clips.isNotEmpty() } > 5) {
                "the dragon's parts lost their clips"
            }
        }

        "a rect sized in percentages fills that share of the drawing" {
            val d =
                ok(
                    Svg.read(
                        "<svg viewBox=\"0 0 200 100\"><rect width=\"100%\" height=\"50%\" fill=\"#FFF8EA\"/></svg>"
                    )
                )
            d.items.single().bounds shouldBe listOf(0f, 0f, 200f, 50f)
        }

        "a missing gradient, clip or a bad colour is an error naming it" {
            val bad = "<svg viewBox=\"0 0 10 10\"><path d=\"M0 0 L1 1\" fill=\"url(#nope)\"/></svg>"
            err(Svg.read(bad)) shouldBe "no gradient nope"
            check(
                Svg.read(
                    "<svg viewBox=\"0 0 10 10\"><path d=\"M0 0\" clip-path=\"url(#x)\"/></svg>"
                ) is Outcome.Err
            )
            check(
                Svg.read("<svg viewBox=\"0 0 10 10\"><path d=\"M0 0\" fill=\"#12\"/></svg>")
                    is Outcome.Err
            )
        }
    })
