package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns

/**
 * Plays user-selected background music (MP3 / audio file picked via Android's document picker)
 * with clean lifecycle pause/resume and sound-toggle support.
 */
class MusicPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var currentUriString: String? = null
    private var soundEnabled: Boolean = true
    private var isPausedByLifecycle: Boolean = false

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        val mp = mediaPlayer ?: return
        runCatching {
            if (!enabled && mp.isPlaying) {
                mp.pause()
            } else if (enabled && !isPausedByLifecycle && !mp.isPlaying) {
                mp.start()
            }
        }
    }

    fun playUri(uriString: String?) {
        if (uriString.isNullOrBlank()) {
            stopAndRelease()
            currentUriString = null
            return
        }
        if (uriString == currentUriString && mediaPlayer != null) {
            setSoundEnabled(soundEnabled)
            return
        }
        stopAndRelease()
        currentUriString = uriString
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(appContext, uri)
                isLooping = true
                setVolume(0.45f, 0.45f)
                setOnPreparedListener { player ->
                    if (soundEnabled && !isPausedByLifecycle) {
                        runCatching { player.start() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopAndRelease()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }
    }

    fun onPause() {
        isPausedByLifecycle = true
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun onResume() {
        isPausedByLifecycle = false
        if (soundEnabled) {
            runCatching {
                val mp = mediaPlayer
                if (mp != null && !mp.isPlaying) {
                    mp.start()
                }
            }
        }
    }

    fun stopAndRelease() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    companion object {
        fun resolveDisplayName(context: Context, uri: Uri): String {
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
            }
            return uri.lastPathSegment?.substringAfterLast('/') ?: "Custom Song"
        }
    }
}
