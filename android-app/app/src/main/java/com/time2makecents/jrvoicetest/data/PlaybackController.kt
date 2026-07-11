package com.time2makecents.jrvoicetest.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

class PlaybackController(
    private val context: Context,
) {
    private var mediaPlayer: MediaPlayer? = null
    private var tempFile: File? = null

    fun play(wavBytes: ByteArray, onError: (String) -> Unit, onComplete: () -> Unit) {
        stop()
        val file = File.createTempFile("jr-tts-", ".wav", context.cacheDir)
        file.writeBytes(wavBytes)
        tempFile = file
        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            player.setDataSource(file.absolutePath)
            player.setOnCompletionListener {
                stop()
                onComplete()
            }
            player.setOnErrorListener { _, _, _ ->
                stop()
                onError("Playback failed")
                true
            }
            player.prepare()
            player.start()
        } catch (exc: Exception) {
            stop()
            onError(exc.message ?: "Playback failed")
        }
    }

    fun stop() {
        mediaPlayer?.runCatching {
            stop()
            reset()
            release()
        }
        mediaPlayer = null
        tempFile?.delete()
        tempFile = null
    }
}
