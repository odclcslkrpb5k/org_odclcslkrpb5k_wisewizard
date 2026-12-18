package org.odclcslkrpb5k.wisewizard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import android.view.View
import org.odclcslkrpb5k.wisewizard.core.svg.Drawing

/**
 * The trial screen: the game's art drawn by its own painter, one piece at a time (a tap anywhere
 * shows the next: the wizard's sheet, the gorge, the cavern, the hall), and a speaker button at the
 * top right that says the next test word in the tablet's voice. How long each piece takes to draw
 * is logged.
 */
class TrialView(context: Context) : View(context) {
    private var painters: List<SvgPainter> = emptyList()
    private var showing = 0
    private var word = 0
    private val button = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Says a word; set by the activity. */
    var say: (String) -> Unit = {}

    /** The pieces, once read. */
    fun show(drawings: List<Drawing>) {
        painters = drawings.map(::SvgPainter)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(BACKDROP)
        val p = painters.getOrNull(showing) ?: return
        val start = SystemClock.elapsedRealtimeNanos()
        p.draw(canvas, 0f, 0f, width.toFloat(), height.toFloat())
        val ms = (SystemClock.elapsedRealtimeNanos() - start) / NANOS_PER_MS
        if (Log.isLoggable(TAG, Log.INFO)) Log.i(TAG, "piece $showing drawn in $ms ms")
        val r = height * BUTTON
        button.color = SPEAKER
        canvas.drawCircle(width - r * MARGIN, r * MARGIN, r, button)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_UP) return true
        performClick()
        val r = height * BUTTON
        val onSpeaker = event.x > width - r * 2 * MARGIN && event.y < r * 2 * MARGIN
        if (onSpeaker) {
            say(WORDS[word])
            word = (word + 1) % WORDS.size
        } else if (painters.isNotEmpty()) {
            showing = (showing + 1) % painters.size
            invalidate()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    private companion object {
        const val TAG = "Trial"
        const val NANOS_PER_MS = 1_000_000L
        const val BUTTON = 0.05f
        const val MARGIN = 1.4f
        const val BACKDROP = Color.BLACK
        const val SPEAKER = 0xFF7FD8FF.toInt()
        val WORDS = listOf("bridge", "said", "seven")
    }
}
