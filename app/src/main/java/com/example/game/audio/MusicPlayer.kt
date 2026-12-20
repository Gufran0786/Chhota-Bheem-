package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.RawRes

/**
 * Plays looping background music (bundled Chhota Bheem theme by default, or a user-picked
 * audio file via Android's document picker) with clean lifecycle pause/resume and sound-toggle support.
 */
class MusicPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var currentUriString: String? = null
    private var currentRawResId: Int? = null
    private var isPrepared: Boolean = false
    private var soundEnabled: Boolean = true
    private var isPausedByLifecycle: Boolean = false

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        runCatching {
            if (!enabled && mp.isPlaying) {
                mp.pause()
            } else if (enabled && !isPausedByLifecycle && !mp.isPlaying) {
                mp.start()
            }
        }
    }

    fun playUriOrDefault(uriString: String?, @RawRes defaultResId: Int) {
        if (uriString.isNullOrBlank()) {
            playRaw(defaultResId)
            return
        }
        playUri(uriString, fallbackRawResId = defaultResId)
    }

    fun playRaw(@RawRes resId: Int) {
        if (currentRawResId == resId && currentUriString == null && mediaPlayer != null) {
            setSoundEnabled(soundEnabled)
            return
        }
        stopAndRelease()
        currentRawResId = resId
        currentUriString = null

        val afd = runCatching { appContext.resources.openRawResourceFd(resId) }.getOrNull() ?: return
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(buildAudioAttributes())
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(BGM_VOLUME, BGM_VOLUME)
                setOnPreparedListener { player ->
                    isPrepared = true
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
        }.onFailure {
            stopAndRelease()
        }
        runCatching { afd.close() }
    }

    fun playUri(uriString: String?, @RawRes fallbackRawResId: Int? = null) {
        if (uriString.isNullOrBlank()) {
            if (fallbackRawResId != null) {
                playRaw(fallbackRawResId)
            } else {
                stopAndRelease()
                currentUriString = null
                currentRawResId = null
            }
            return
        }
        if (uriString == currentUriString && mediaPlayer != null) {
            setSoundEnabled(soundEnabled)
            return
        }
        stopAndRelease()
        currentUriString = uriString
        currentRawResId = null
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
        if (uri == null) {
            if (fallbackRawResId != null) playRaw(fallbackRawResId)
            return
        }
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(buildAudioAttributes())
                setDataSource(appContext, uri)
                isLooping = true
                setVolume(BGM_VOLUME, BGM_VOLUME)
                setOnPreparedListener { player ->
                    isPrepared = true
                    if (soundEnabled && !isPausedByLifecycle) {
                        runCatching { player.start() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopAndRelease()
                    if (fallbackRawResId != null) {
                        playRaw(fallbackRawResId)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            stopAndRelease()
            if (fallbackRawResId != null) {
                playRaw(fallbackRawResId)
            }
        }
    }

    private fun buildAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

    fun onPause() {
        isPausedByLifecycle = true
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
            }
        }
    }

    fun onResume() {
        isPausedByLifecycle = false
        val mp = mediaPlayer ?: return
        if (soundEnabled && isPrepared) {
            runCatching {
                if (!mp.isPlaying) {
                    mp.start()
                }
            }
        }
    }

    fun stopAndRelease() {
        isPrepared = false
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    companion object {
        private const val BGM_VOLUME = 0.45f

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
