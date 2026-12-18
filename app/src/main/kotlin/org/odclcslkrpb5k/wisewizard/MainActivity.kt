package org.odclcslkrpb5k.wisewizard

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowInsets
import android.view.WindowInsetsController
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import org.odclcslkrpb5k.wisewizard.adapters.ArtFiles
import org.odclcslkrpb5k.wisewizard.adapters.Voice
import org.odclcslkrpb5k.wisewizard.core.Outcome

/**
 * Wise Wizard's trial, full screen: the game's art read on the disk thread and shown by the game's
 * own painter, and the tablet's voice saying test words. (The game itself comes next.)
 */
class MainActivity : Activity() {
    private val view by lazy { TrialView(this) }
    private val voice by lazy { Voice(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(view)
        view.say = { voice.say(it) }
        val art = ArtFiles(assets)
        disk.execute {
            val drawings = PIECES.mapNotNull { (art.load(it) as? Outcome.Ok)?.value }
            main.post { if (!isDestroyed) view.show(drawings) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voice.release()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        window.insetsController?.let {
            it.hide(WindowInsets.Type.systemBars())
            it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private companion object {
        val PIECES = listOf("wizard-sheet", "gorge", "cavern", "hall")

        /** The one thread that reads the art, in the order asked. */
        val disk: ExecutorService = Executors.newSingleThreadExecutor()
        val main = Handler(Looper.getMainLooper())
    }
}
