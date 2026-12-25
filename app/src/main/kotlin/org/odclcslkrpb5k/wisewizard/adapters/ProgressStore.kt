package org.odclcslkrpb5k.wisewizard.adapters

import android.util.AtomicFile
import android.util.Log
import androidx.core.util.tryWrite
import java.io.File
import java.io.IOException
import org.odclcslkrpb5k.wisewizard.core.Adventure
import org.odclcslkrpb5k.wisewizard.core.Outcome
import org.odclcslkrpb5k.wisewizard.core.SaveCodec

/**
 * Her progress on disk (ER-3: the only code that touches the file), in `progress/`, which Auto
 * Backup carries. Written atomically: a write finishes or leaves the old file. One that cannot be
 * read is set aside, not written over, and a new adventure begins. Disk thread only.
 */
class ProgressStore(filesDir: File) {
    private val dir = File(filesDir, "progress")
    private val file = AtomicFile(File(dir, "adventure.txt"))

    fun load(): Adventure {
        if (!file.baseFile.exists()) return Adventure()
        val text =
            try {
                file.readFully().decodeToString()
            } catch (e: IOException) {
                Log.w(TAG, "progress unreadable: ${e.javaClass.simpleName}")
                return Adventure()
            }
        return when (val a = SaveCodec.decode(text)) {
            is Outcome.Ok -> a.value
            is Outcome.Err -> {
                val aside = file.baseFile.renameTo(File(dir, "adventure.bad"))
                Log.w(TAG, "progress does not decode: ${a.error} (set aside: $aside)")
                Adventure()
            }
        }
    }

    fun save(adventure: Adventure) {
        try {
            if (!dir.isDirectory && !dir.mkdirs()) throw IOException("mkdirs")
            file.tryWrite { it.write(SaveCodec.encode(adventure).encodeToByteArray()) }
        } catch (e: IOException) {
            Log.w(TAG, "progress not saved: ${e.javaClass.simpleName}")
        }
    }

    private companion object {
        const val TAG = "ProgressStore"
    }
}
