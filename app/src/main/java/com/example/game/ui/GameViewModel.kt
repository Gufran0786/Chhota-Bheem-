package com.example.game.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import com.example.game.adventure.AdventureEngine
import com.example.game.audio.SoundEngine
import com.example.game.data.GamePreferences
import com.example.game.engine.CombatEngine

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application)
    val soundEngine = SoundEngine()

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    val engine = CombatEngine(
        prefs = prefs,
        sound = soundEngine,
        onHaptic = ::performHaptic
    )

    val adventureEngine = AdventureEngine(
        prefs = prefs,
        sound = soundEngine,
        onHaptic = ::performHaptic
    )

    private fun performHaptic(heavy: Boolean) {
        if (!prefs.hapticsEnabled) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ms = if (heavy) 38L else 18L
                val amp = if (heavy) 210 else 110
                v.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(if (heavy) 35L else 16L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
