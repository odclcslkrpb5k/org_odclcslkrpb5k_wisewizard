package org.odclcslkrpb5k.wisewizard

import android.content.Context
import android.graphics.Canvas
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.withSave
import kotlin.math.abs
import kotlin.math.sin
import org.odclcslkrpb5k.wisewizard.core.Director
import org.odclcslkrpb5k.wisewizard.core.Screen
import org.odclcslkrpb5k.wisewizard.core.Spot
import org.odclcslkrpb5k.wisewizard.core.Stage

/**
 * The game on the screen: the stage fitted to it, drawn anew each frame from what the [Director]
 * says, and one finger's touches passed to the director in the stage's own space (a second finger,
 * or a resting palm, is ignored).
 */
class PlayView(context: Context) : View(context) {
    private class Show(val director: Director, art: Art) {
        val place = PlacePainter(art)
        val map = MapPainter(art)
        val garden = GardenPainter(art)
    }

    private var show: Show? = null
    private var last = 0L
    private var finger = NONE

    /** The show begins (once its art and her progress are read). */
    fun begin(director: Director, art: Art) {
        show = Show(director, art)
        invalidate()
    }

    private val scaled: Float
        get() = minOf(width / Stage.WIDTH, height / Stage.HEIGHT)

    private val left: Float
        get() = (width - Stage.WIDTH * scaled) / 2

    private val top: Float
        get() = (height - Stage.HEIGHT * scaled) / 2

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(BACKDROP)
        val s = show ?: return
        val now = SystemClock.uptimeMillis()
        s.director.tick(if (last == 0L) 0f else ((now - last) / MILLIS).coerceAtMost(LONGEST))
        last = now
        canvas.withSave {
            translate(left, top)
            scale(scaled, scaled)
            clipRect(0f, 0f, Stage.WIDTH, Stage.HEIGHT)
            when (s.director.screen) {
                Screen.MAP -> s.map.draw(this, s.director)
                Screen.PARENT -> s.map.parent(this, s.director)
                Screen.GARDEN -> s.garden.draw(this, s.director)
                Screen.PLACE ->
                    s.director.adventure.visit?.let { s.place.draw(this, s.director, it) }
            }
        }
        postInvalidateOnAnimation()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val d = show?.director ?: return true
        val at = event.actionIndex
        val mine = event.getPointerId(at) == finger
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                finger = event.getPointerId(at)
                d.down(x(event, at), y(event, at))
            }
            MotionEvent.ACTION_MOVE -> {
                val i = event.findPointerIndex(finger)
                if (i >= 0) d.move(x(event, i), y(event, i))
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP ->
                if (mine) {
                    finger = NONE
                    performClick()
                    d.up(x(event, at), y(event, at))
                }
            // let go nowhere: whatever was held floats back
            MotionEvent.ACTION_CANCEL -> {
                finger = NONE
                d.up(AWAY, AWAY)
            }
        }
        return true
    }

    private fun x(e: MotionEvent, i: Int) = (e.getX(i) - left) / scaled

    private fun y(e: MotionEvent, i: Int) = (e.getY(i) - top) / scaled

    override fun performClick(): Boolean = super.performClick()

    private companion object {
        const val BACKDROP = 0xFF1B1430.toInt()
        const val NONE = -1
        const val AWAY = -9999f
        const val MILLIS = 1000f

        /** After a pause the show goes on from where it was, not by the time away. */
        const val LONGEST = 0.1f
    }
}

/** Her garden, everything she has made in it, back to front; what was touched hopping. */
class GardenPainter(private val art: Art) {
    fun draw(canvas: Canvas, d: Director) {
        art.place(canvas, "bg-garden")
        for (w in d.garden.order(d.adventure.made)) {
            val s = d.garden.spot(w)
            val age = d.garden.hopped(w)?.let { d.now - it } ?: HOPS
            val up = if (age < HOPS) abs(sin(age * SPRING)) * HIGH * (1 - age / HOPS) else 0f
            art.centre(canvas, "thing-$w", Spot(s.x, s.y - up, s.size))
        }
        art.centre(canvas, "home", Stage.HOME)
    }

    private companion object {
        const val HOPS = 1.4f
        const val SPRING = 7f
        const val HIGH = 90f
    }
}
