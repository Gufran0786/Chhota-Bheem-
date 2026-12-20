package com.example.game.data

import android.content.Context
import com.example.game.model.ArenaId
import com.example.game.model.Difficulty
import com.example.game.model.WeaponType

class GamePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("shadow_blade_prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.getBoolean(KEY_SHAOLIN_TEAMMATES_SEEDED, false)) {
            val curActive = prefs.getStringSet(KEY_ACTIVE_TEAMMATES, null) ?: DEFAULT_ACTIVE_TEAMMATES
            val seeded = (curActive + setOf("ming", "keechak", "mannu")).toSet()
            prefs.edit()
                .putStringSet(KEY_ACTIVE_TEAMMATES, seeded)
                .putBoolean(KEY_SHAOLIN_TEAMMATES_SEEDED, true)
                .apply()
        }
    }

    var selectedHeroId: String
        get() = prefs.getString(KEY_HERO_ID, "bheem") ?: "bheem"
        set(value) = prefs.edit().putString(KEY_HERO_ID, value).apply()

    var selectedWeapon: WeaponType
        get() = runCatching {
            WeaponType.valueOf(prefs.getString(KEY_WEAPON, WeaponType.FISTS.name) ?: WeaponType.FISTS.name)
        }.getOrDefault(WeaponType.FISTS)
        set(value) = prefs.edit().putString(KEY_WEAPON, value.name).apply()

    var selectedArena: ArenaId
        get() = runCatching {
            ArenaId.valueOf(prefs.getString(KEY_ARENA, ArenaId.CLIFF.name) ?: ArenaId.CLIFF.name)
        }.getOrDefault(ArenaId.CLIFF)
        set(value) = prefs.edit().putString(KEY_ARENA, value.name).apply()

    var selectedDifficulty: Difficulty
        get() = runCatching {
            Difficulty.valueOf(prefs.getString(KEY_DIFFICULTY, Difficulty.MASTER.name) ?: Difficulty.MASTER.name)
        }.getOrDefault(Difficulty.MASTER)
        set(value) = prefs.edit().putString(KEY_DIFFICULTY, value.name).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var totalWins: Int
        get() = prefs.getInt(KEY_TOTAL_WINS, 0)
        set(value) = prefs.edit().putInt(KEY_TOTAL_WINS, value).apply()

    var bestCombo: Int
        get() = prefs.getInt(KEY_BEST_COMBO, 0)
        set(value) = prefs.edit().putInt(KEY_BEST_COMBO, value).apply()

    var unlockedStage: Int
        get() = prefs.getInt(KEY_UNLOCKED_STAGE, 0)
        set(value) = prefs.edit().putInt(KEY_UNLOCKED_STAGE, value).apply()

    var selectedStageId: String
        get() = prefs.getString(KEY_SELECTED_STAGE_ID, "krishna") ?: "krishna"
        set(value) = prefs.edit().putString(KEY_SELECTED_STAGE_ID, value).apply()

    var adventureUnlockedLevel: Int
        get() = prefs.getInt(KEY_ADVENTURE_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_ADVENTURE_UNLOCKED, value.coerceIn(1, 20)).apply()

    var patliputraUnlockedLevel: Int
        get() = prefs.getInt(KEY_PATLIPUTRA_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_PATLIPUTRA_UNLOCKED, value.coerceIn(1, 20)).apply()

    var aliensUnlockedLevel: Int
        get() = prefs.getInt(KEY_ALIENS_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_ALIENS_UNLOCKED, value.coerceIn(1, 20)).apply()

    var petraUnlockedLevel: Int
        get() = prefs.getInt(KEY_PETRA_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_PETRA_UNLOCKED, value.coerceIn(1, 20)).apply()

    var mayanagariUnlockedLevel: Int
        get() = prefs.getInt(KEY_MAYANAGARI_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_MAYANAGARI_UNLOCKED, value.coerceIn(1, 20)).apply()

    var shaolinUnlockedLevel: Int
        get() = prefs.getInt(KEY_SHAOLIN_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_SHAOLIN_UNLOCKED, value.coerceIn(1, 20)).apply()

    fun getUnlockedLevelForStage(stageId: String): Int = when (stageId) {
        "patliputra" -> patliputraUnlockedLevel
        "aliens" -> aliensUnlockedLevel
        "petra" -> petraUnlockedLevel
        "mayanagari" -> mayanagariUnlockedLevel
        "shaolin" -> shaolinUnlockedLevel
        else -> adventureUnlockedLevel
    }

    fun setUnlockedLevelForStage(stageId: String, level: Int) {
        when (stageId) {
            "patliputra" -> patliputraUnlockedLevel = level
            "aliens" -> aliensUnlockedLevel = level
            "petra" -> petraUnlockedLevel = level
            "mayanagari" -> mayanagariUnlockedLevel = level
            "shaolin" -> shaolinUnlockedLevel = level
            else -> adventureUnlockedLevel = level
        }
    }

    var totalCoins: Int
        get() = prefs.getInt(KEY_TOTAL_COINS, 0).coerceAtLeast(0)
        set(value) = prefs.edit().putInt(KEY_TOTAL_COINS, value.coerceAtLeast(0)).apply()

    var burstStartOwned: Boolean
        get() = prefs.getBoolean(KEY_BURST_START, false)
        set(value) = prefs.edit().putBoolean(KEY_BURST_START, value).apply()

    var shieldStartOwned: Boolean
        get() = prefs.getBoolean(KEY_SHIELD_START, false)
        set(value) = prefs.edit().putBoolean(KEY_SHIELD_START, value).apply()

    var unlockedHeroIds: Set<String>
        get() {
            val saved = prefs.getStringSet(KEY_UNLOCKED_HEROES, null)
            return if (saved == null) DEFAULT_UNLOCKED_HEROES else (saved + DEFAULT_UNLOCKED_HEROES)
        }
        set(value) {
            prefs.edit().putStringSet(KEY_UNLOCKED_HEROES, (value + DEFAULT_UNLOCKED_HEROES).toSet()).apply()
        }

    var activeTeammateIds: Set<String>
        get() {
            val saved = prefs.getStringSet(KEY_ACTIVE_TEAMMATES, null)
            return saved ?: DEFAULT_ACTIVE_TEAMMATES
        }
        set(value) {
            prefs.edit().putStringSet(KEY_ACTIVE_TEAMMATES, value.toSet()).apply()
        }

    fun isHeroUnlocked(heroId: String): Boolean = heroId in unlockedHeroIds

    fun unlockHero(heroId: String) {
        unlockedHeroIds = unlockedHeroIds + heroId
        if (heroId != "bheem" && heroId != "ryu") {
            activeTeammateIds = activeTeammateIds + heroId
        }
    }

    fun toggleTeammate(heroId: String) {
        if (heroId == "bheem" || heroId == "ryu") return
        val cur = activeTeammateIds
        activeTeammateIds = if (heroId in cur) cur - heroId else cur + heroId
    }

    companion object {
        private val DEFAULT_UNLOCKED_HEROES = setOf("bheem", "ryu", "chutki", "raju", "ming", "keechak", "mannu")
        private val DEFAULT_ACTIVE_TEAMMATES = setOf("chutki", "raju", "ming", "keechak", "mannu")
        private const val KEY_HERO_ID = "hero_id"
        private const val KEY_WEAPON = "weapon"
        private const val KEY_ARENA = "arena"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_TOTAL_WINS = "total_wins"
        private const val KEY_BEST_COMBO = "best_combo"
        private const val KEY_UNLOCKED_STAGE = "unlocked_stage"
        private const val KEY_SELECTED_STAGE_ID = "selected_stage_id"
        private const val KEY_ADVENTURE_UNLOCKED = "adventure_unlocked_level"
        private const val KEY_PATLIPUTRA_UNLOCKED = "patliputra_unlocked_level"
        private const val KEY_ALIENS_UNLOCKED = "aliens_unlocked_level"
        private const val KEY_PETRA_UNLOCKED = "petra_unlocked_level"
        private const val KEY_MAYANAGARI_UNLOCKED = "mayanagari_unlocked_level"
        private const val KEY_SHAOLIN_UNLOCKED = "shaolin_unlocked_level"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_BURST_START = "burst_start_owned"
        private const val KEY_SHIELD_START = "shield_start_owned"
        private const val KEY_UNLOCKED_HEROES = "unlocked_heroes"
        private const val KEY_ACTIVE_TEAMMATES = "active_teammates"
        private const val KEY_SHAOLIN_TEAMMATES_SEEDED = "shaolin_teammates_seeded_v1"
    }
}
