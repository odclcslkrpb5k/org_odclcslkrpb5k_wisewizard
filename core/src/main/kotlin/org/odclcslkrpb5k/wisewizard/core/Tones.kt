package org.odclcslkrpb5k.wisewizard.core

import kotlin.math.PI
import kotlin.math.sin

/** A game sound, as 16-bit mono samples at [Tones.RATE]. */
class Tone(val name: String, val samples: ShortArray)

/** What a note sounds like. */
enum class Wave {
    /** A pure tone. */
    SINE,

    /** A buzz: odd harmonics, square-ish but soft-edged, so it never clicks. */
    BUZZ,

    /** A hiss or a crunch: noise smoothed below the note's pitch (higher pitch, brighter). */
    NOISE,

    /** An engine's roar: a buzz with rumbling noise under it. */
    ROAR,
}

/**
 * The game's sounds, made from waves when the game starts: no recordings, so they are original,
 * tiny, and the same on every device. Each note fades in and out over a few milliseconds and stays
 * well below full scale. A note can slide from one pitch to another and wobble around it.
 */
object Tones {
    const val RATE: Int = 22_050

    /** Loudest sample, as a share of full scale. */
    const val PEAK: Double = 0.35

    /** A piece picked up: a soft tick. */
    val PICK: Tone = Tone("pick", notes(listOf(Note(880.0, 0.05, to = 990.0))))

    /** A piece in its place: a music-box ting. */
    val PLACED: Tone = Tone("placed", notes(listOf(Note(1047.0, 0.08), Note(1568.0, 0.2))))

    /** A slip: a little fizzle sinking away, funny, never a buzzer. */
    val FIZZLE: Tone =
        Tone(
            "fizzle",
            notes(
                listOf(
                    Note(520.0, 0.35, to = 180.0, wobble = 45.0),
                    Note(1200.0, 0.3, to = 300.0, wave = Wave.NOISE),
                )
            ),
        )

    /** Solved: a music-box run up, and a shimmer. */
    val SOLVED: Tone =
        Tone(
            "solved",
            notes(
                listOf(523.0, 659.0, 784.0, 1047.0, 1319.0).map { Note(it, 0.1) } +
                    Note(1568.0, 0.5, wobble = 10.0)
            ),
        )

    /** A place cleared: a small fanfare. */
    val CLEARED: Tone =
        Tone(
            "cleared",
            notes(
                listOf(
                    Note(523.0, 0.14),
                    Note(523.0, 0.1),
                    Note(784.0, 0.18),
                    Note(659.0, 0.14),
                    Note(784.0, 0.14),
                    Note(1047.0, 0.6, wobble = 6.0),
                )
            ),
        )

    /** Something in the garden hops: a boing up. */
    val HOP: Tone = Tone("hop", notes(listOf(Note(330.0, 0.16, to = 760.0, wobble = 20.0))))

    val ALL: List<Tone> = listOf(PICK, PLACED, FIZZLE, SOLVED, CLEARED, HOP)

    /** How many of a tone may sound at once; one asked for beyond that is skipped, never cut. */
    const val VOICES: Int = 2

    /**
     * A note of [seconds], sliding from [hertz] to [to], [wobble] hertz up and down around that
     * [WOBBLE_HERTZ] times a second; [hertz] 0 with a sine is a rest.
     */
    private class Note(
        val hertz: Double,
        val seconds: Double,
        val to: Double = hertz,
        val wave: Wave = Wave.SINE,
        val wobble: Double = 0.0,
    )

    private fun notes(notes: List<Note>): ShortArray {
        val out = ShortArray(notes.sumOf { (it.seconds * RATE).toInt() })
        var at = 0
        for (note in notes) {
            val n = (note.seconds * RATE).toInt()
            val fade = minOf((FADE_SECONDS * RATE).toInt(), n / 2)
            var phase = 0.0
            val noise = Noise(at.toLong())
            for (i in 0 until n) {
                val envelope = minOf(1.0, i.toDouble() / fade, (n - 1 - i).toDouble() / fade)
                val t = i.toDouble() / RATE
                val hertz =
                    note.hertz +
                        (note.to - note.hertz) * i / n +
                        note.wobble * sin(2 * PI * WOBBLE_HERTZ * t)
                phase += 2 * PI * hertz / RATE
                val value =
                    when (note.wave) {
                        Wave.SINE -> sin(phase)
                        Wave.BUZZ -> buzz(phase, hertz)
                        Wave.NOISE -> noise.next(hertz)
                        Wave.ROAR ->
                            buzz(phase, hertz) * ROAR_BUZZ + noise.next(hertz * RUMBLE) * ROAR_NOISE
                    }
                out[at + i] = (value * envelope * PEAK * Short.MAX_VALUE).toInt().toShort()
            }
            at += n
        }
        return out
    }

    /**
     * Odd harmonics to the seventh, each weaker, scaled to stay within -1..1; none above [BUZZ_TOP]
     * hertz, so a high buzz stays smooth.
     */
    private fun buzz(phase: Double, hertz: Double): Double {
        var sum = 0.0
        for (k in 1..BUZZ_LAST step 2) if (k == 1 || k * hertz < BUZZ_TOP) sum += sin(k * phase) / k
        return sum / BUZZ_SCALE
    }

    /**
     * Noise, the same every time from [seed], smoothed twice below a pitch (so it never clicks) and
     * scaled back up to about -1..1.
     */
    private class Noise(seed: Long) {
        private var state = seed * NOISE_MIX + 1
        private var once = 0.0
        private var twice = 0.0

        fun next(hertz: Double): Double {
            state = state * NOISE_A + NOISE_C
            val white = ((state ushr NOISE_SHIFT) and NOISE_MASK).toDouble() / NOISE_MASK * 2 - 1
            val k = 1 - kotlin.math.exp(-2 * PI * minOf(hertz, NOISE_TOP) / RATE)
            once += (white - once) * k
            twice += (once - twice) * k
            return (twice * NOISE_GAIN).coerceIn(-1.0, 1.0)
        }
    }

    private const val NOISE_MIX = 6_364_136_223_846_793_005L
    private const val NOISE_A = 2_862_933_555_777_941_757L
    private const val NOISE_C = 3_037_000_493L
    private const val NOISE_SHIFT = 33
    private const val NOISE_MASK = 0xFFFFFFL
    private const val NOISE_TOP = 1_500.0
    private const val NOISE_GAIN = 2.5
    private const val ROAR_BUZZ = 0.6
    private const val ROAR_NOISE = 0.5
    private const val RUMBLE = 4.0
    private const val FADE_SECONDS = 0.006
    private const val WOBBLE_HERTZ = 12.0
    private const val BUZZ_SCALE = 1.2
    private const val BUZZ_TOP = 2_000.0
    private const val BUZZ_LAST = 7
}
