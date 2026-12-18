package org.odclcslkrpb5k.wisewizard.adapters

import android.content.res.AssetManager
import android.util.Log
import java.io.IOException
import org.odclcslkrpb5k.wisewizard.core.Outcome
import org.odclcslkrpb5k.wisewizard.core.svg.Drawing
import org.odclcslkrpb5k.wisewizard.core.svg.Svg

/**
 * The game's art, read from the app's assets (ER-3: the only code that opens them) and turned into
 * drawings. A piece that cannot be opened or read is an error naming it, logged; never a crash.
 * Disk thread only.
 */
class ArtFiles(private val assets: AssetManager) {
    fun load(name: String): Outcome<Drawing, String> {
        val text =
            try {
                assets.open("art/$name.svg").bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                Log.w(TAG, "art $name unreadable: ${e.javaClass.simpleName}")
                return Outcome.Err("$name: ${e.javaClass.simpleName}")
            }
        val drawing = Svg.read(text)
        if (drawing is Outcome.Err) Log.w(TAG, "art $name does not read: ${drawing.error}")
        return drawing
    }

    private companion object {
        const val TAG = "ArtFiles"
    }
}
