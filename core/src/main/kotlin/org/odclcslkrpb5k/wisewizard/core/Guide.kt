package org.odclcslkrpb5k.wisewizard.core

/**
 * The voice on the map: says where to go when it has been quiet a little, and when a place not open
 * yet is touched, whose lock then rattles.
 */
class Guide(private val hands: Stagehands) {
    /** The shut place last touched, and when. */
    var refused: Pair<Place, Float>? = null
        private set

    private var quietFrom = -WAITS

    /** Something happened on the map at [now], so he waits again before speaking. */
    internal fun hush(now: Float) {
        quietFrom = now - WAITS
    }

    internal fun tick(a: Adventure, now: Float) {
        if (now - quietFrom < AGAIN) return
        quietFrom = now
        hands.say(Prompts.ahead(a.ahead))
    }

    internal fun refuse(place: Place, a: Adventure, now: Float) {
        refused = place to now
        quietFrom = now
        hands.play(Tones.FIZZLE)
        hands.say(Prompts.notYet(a.ahead))
    }

    private companion object {
        /** He speaks after a few seconds' quiet, and again after this many. */
        const val AGAIN = 20f
        const val WAITS = 17f
    }
}
