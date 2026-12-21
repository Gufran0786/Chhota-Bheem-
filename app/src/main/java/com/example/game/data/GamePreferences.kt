package com.example.game.data

import android.content.Context
import com.example.game.model.ArenaId
import com.example.game.model.Difficulty
import com.example.game.model.WeaponType

class GamePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("shadow_blade_prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.getBoolean(KEY_LOCK_ALL_TEAMMATES_V2, false)) {
            val savedHero = prefs.getString(KEY_HERO_ID, "bheem") ?: "bheem"
            val editor = prefs.edit()
                .putStringSet(KEY_UNLOCKED_HEROES, DEFAULT_UNLOCKED_HEROES)
                .putStringSet(KEY_ACTIVE_TEAMMATES, emptySet())
                .putBoolean(KEY_LOCK_ALL_TEAMMATES_V2, true)
            if (savedHero !in DEFAULT_UNLOCKED_HEROES) {
                editor.putString(KEY_HERO_ID, "bheem")
            }
            editor.apply()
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

    var kathmanduUnlockedLevel: Int
        get() = prefs.getInt(KEY_KATHMANDU_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_KATHMANDU_UNLOCKED, value.coerceIn(1, 20)).apply()

    var hanumanUnlockedLevel: Int
        get() = prefs.getInt(KEY_HANUMAN_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_HANUMAN_UNLOCKED, value.coerceIn(1, 20)).apply()

    var damyanUnlockedLevel: Int
        get() = prefs.getInt(KEY_DAMYAN_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_DAMYAN_UNLOCKED, value.coerceIn(1, 20)).apply()

    var riseKirmadaUnlockedLevel: Int
        get() = prefs.getInt(KEY_RISE_KIRMADA_UNLOCKED, 1).coerceIn(1, 20)
        set(value) = prefs.edit().putInt(KEY_RISE_KIRMADA_UNLOCKED, value.coerceIn(1, 20)).apply()

    fun getUnlockedLevelForStage(stageId: String): Int = when (stageId) {
        "patliputra" -> patliputraUnlockedLevel
        "aliens" -> aliensUnlockedLevel
        "petra" -> petraUnlockedLevel
        "mayanagari" -> mayanagariUnlockedLevel
        "shaolin" -> shaolinUnlockedLevel
        "kathmandu" -> kathmanduUnlockedLevel
        "hanuman" -> hanumanUnlockedLevel
        "damyan" -> damyanUnlockedLevel
        "rise_kirmada" -> riseKirmadaUnlockedLevel
        else -> adventureUnlockedLevel
    }

    fun setUnlockedLevelForStage(stageId: String, level: Int) {
        when (stageId) {
            "patliputra" -> patliputraUnlockedLevel = level
            "aliens" -> aliensUnlockedLevel = level
            "petra" -> petraUnlockedLevel = level
            "mayanagari" -> mayanagariUnlockedLevel = level
            "shaolin" -> shaolinUnlockedLevel = level
            "kathmandu" -> kathmanduUnlockedLevel = level
            "hanuman" -> hanumanUnlockedLevel = level
            "damyan" -> damyanUnlockedLevel = level
            "rise_kirmada" -> riseKirmadaUnlockedLevel = level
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

    fun getHeroBonusHp(heroId: String): Int =
        prefs.getInt(KEY_HERO_BONUS_HP_PREFIX + heroId, 0).coerceAtLeast(0)

    fun addHeroBonusHp(heroId: String, amount: Int = 10) {
        val next = getHeroBonusHp(heroId) + amount
        prefs.edit().putInt(KEY_HERO_BONUS_HP_PREFIX + heroId, next).apply()
    }

    fun getAllHeroBonusHp(): Map<String, Int> =
        com.example.game.model.PlayableHeroes
            .filter { it.id != "ryu" }
            .associate { it.id to getHeroBonusHp(it.id) }

    var customMusicUri: String?
        get() = prefs.getString(KEY_CUSTOM_MUSIC_URI, null)
        set(value) = prefs.edit().putString(KEY_CUSTOM_MUSIC_URI, value).apply()

    var customMusicName: String?
        get() = prefs.getString(KEY_CUSTOM_MUSIC_NAME, null)
        set(value) = prefs.edit().putString(KEY_CUSTOM_MUSIC_NAME, value).apply()

    fun getCustomHudLayout(): com.example.game.adventure.CustomHudLayout {
        val map = com.example.game.adventure.HudControlId.entries.associateWith { id ->
            val raw = prefs.getString(KEY_CUSTOM_HUD_PREFIX + id.name, null)
            val fallback = com.example.game.adventure.CustomHudLayout.DEFAULT_CONTROLS.getValue(id)
            if (raw.isNullOrBlank()) {
                fallback
            } else {
                val parts = raw.split(',')
                if (parts.size == 4) {
                    com.example.game.adventure.HudButtonConfig(
                        xFrac = (parts[0].toFloatOrNull() ?: fallback.xFrac).coerceIn(0.06f, 0.94f),
                        yFrac = (parts[1].toFloatOrNull() ?: fallback.yFrac).coerceIn(0.16f, 0.91f),
                        scale = (parts[2].toFloatOrNull() ?: fallback.scale).coerceIn(0.70f, 1.45f),
                        alpha = (parts[3].toFloatOrNull() ?: fallback.alpha).coerceIn(0.35f, 1.0f)
                    )
                } else {
                    fallback
                }
            }
        }
        return com.example.game.adventure.CustomHudLayout(map)
    }

    fun saveCustomHudLayout(layout: com.example.game.adventure.CustomHudLayout) {
        val editor = prefs.edit()
        com.example.game.adventure.HudControlId.entries.forEach { id ->
            val cfg = layout.get(id)
            editor.putString(
                KEY_CUSTOM_HUD_PREFIX + id.name,
                "${cfg.xFrac},${cfg.yFrac},${cfg.scale},${cfg.alpha}"
            )
        }
        editor.apply()
    }

    companion object {
        private val DEFAULT_UNLOCKED_HEROES = setOf("bheem", "ryu")
        private val DEFAULT_ACTIVE_TEAMMATES = emptySet<String>()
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
        private const val KEY_KATHMANDU_UNLOCKED = "kathmandu_unlocked_level"
        private const val KEY_HANUMAN_UNLOCKED = "hanuman_unlocked_level"
        private const val KEY_DAMYAN_UNLOCKED = "damyan_unlocked_level"
        private const val KEY_RISE_KIRMADA_UNLOCKED = "rise_kirmada_unlocked_level"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_BURST_START = "burst_start_owned"
        private const val KEY_SHIELD_START = "shield_start_owned"
        private const val KEY_UNLOCKED_HEROES = "unlocked_heroes"
        private const val KEY_ACTIVE_TEAMMATES = "active_teammates"
        private const val KEY_LOCK_ALL_TEAMMATES_V2 = "lock_all_teammates_v2"
        private const val KEY_HERO_BONUS_HP_PREFIX = "hero_bonus_hp_"
        private const val KEY_CUSTOM_HUD_PREFIX = "custom_hud_"
        private const val KEY_CUSTOM_MUSIC_URI = "custom_music_uri"
        private const val KEY_CUSTOM_MUSIC_NAME = "custom_music_name"
    }
}
