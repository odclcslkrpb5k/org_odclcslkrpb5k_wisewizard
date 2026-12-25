package org.odclcslkrpb5k.wisewizard

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowInsets
import android.view.WindowInsetsController
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.random.Random
import org.odclcslkrpb5k.wisewizard.adapters.ArtFiles
import org.odclcslkrpb5k.wisewizard.adapters.ProgressStore
import org.odclcslkrpb5k.wisewizard.adapters.Speaker
import org.odclcslkrpb5k.wisewizard.adapters.Voice
import org.odclcslkrpb5k.wisewizard.core.Adventure
import org.odclcslkrpb5k.wisewizard.core.Director
import org.odclcslkrpb5k.wisewizard.core.Outcome
import org.odclcslkrpb5k.wisewizard.core.Stage
import org.odclcslkrpb5k.wisewizard.core.Stagehands
import org.odclcslkrpb5k.wisewizard.core.Tone

/**
 * Wise Wizard, full screen. The art and her progress are read on the disk thread, then the map
 * shows; progress is saved there each time a puzzle is solved.
 */
class MainActivity : Activity() {
    private val view by lazy { PlayView(this) }
    private var voice: Voice? = null
    private var speaker: Speaker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(view)
        // The voice takes a moment to start: begun first, it is ready by the first word.
        val says = Voice(this)
        voice = says
        val sounds = Speaker()
        speaker = sounds
        // Made when first used, on the disk thread: finding the folder already reads the disk.
        val store by lazy { ProgressStore(filesDir) }
        val files = ArtFiles(assets)
        val screen = resources.displayMetrics
        val scale = minOf(screen.widthPixels / Stage.WIDTH, screen.heightPixels / Stage.HEIGHT)
        val hands =
            object : Stagehands {
                override fun say(words: String) = says.say(words)

                override fun play(tone: Tone) = sounds.play(tone)

                override fun keep(adventure: Adventure) = disk.execute { store.save(adventure) }
            }
        // A fixed game only for a launch with the seed extra (adb: the emulator scenarios).
        val random =
            if (intent.hasExtra(SEED)) Random(intent.getLongExtra(SEED, 0)) else Random.Default
        disk.execute {
            val drawings =
                files.names().mapNotNull { n ->
                    (files.load(n) as? Outcome.Ok)?.let { n to it.value }
                }
            val art = Art(drawings.toMap(), scale)
            val start = store.load()
            main.post { if (!isDestroyed) view.begin(Director(start, random, hands), art) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voice?.release()
        speaker?.release()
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
        /** `adb shell am start -n org.odclcslkrpb5k.wisewizard/.MainActivity --el seed 7` */
        const val SEED = "seed"

        /** The one thread that reads the art and reads and writes her progress, in order. */
        val disk: ExecutorService = Executors.newSingleThreadExecutor()
        val main = Handler(Looper.getMainLooper())
    }
}
