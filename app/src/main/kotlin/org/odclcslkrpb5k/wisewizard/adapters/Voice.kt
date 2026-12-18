package org.odclcslkrpb5k.wisewizard.adapters

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

/**
 * The tablet's own voice (ER-3: the only code that touches text-to-speech), offline, for saying
 * words to a child who cannot read yet. Until the engine is ready, or if it has no English voice,
 * words are not spoken and that is logged once: the game never waits for its voice.
 */
class Voice(context: Context) {
    @Volatile private var ready = false

    private val tts: TextToSpeech =
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts.setLanguage(Locale.US)
                ready =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                if (!ready) Log.w(TAG, "no English voice: $result")
                tts.setSpeechRate(RATE)
            } else {
                Log.w(TAG, "text-to-speech did not start: $status")
            }
        }

    /** Says [word] now (cutting off whatever was being said). */
    fun say(word: String) {
        if (ready) tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, word)
        else Log.w(TAG, "not ready to say a word")
    }

    /** Lets the engine go (when the activity is gone for good). */
    fun release() {
        tts.shutdown()
    }

    private companion object {
        const val TAG = "Voice"

        /** A little slower than normal: clearer for a young child. */
        const val RATE = 0.85f
    }
}
