package com.example.game.model

import androidx.annotation.DrawableRes
import com.example.R

enum class WeaponType(
    val displayName: String,
    val reachBonus: Float,
    val damageScale: Float,
    val speedScale: Float,
    val isBlade: Boolean
) {
    FISTS("Fists", 0f, 0.92f, 1.18f, false),
    KATANA("Katana", 0.92f, 1.16f, 0.98f, true),
    BO_STAFF("Bo Staff", 1.18f, 1.02f, 1.04f, false),
    TWIN_SAI("Twin Sai", 0.42f, 1.04f, 1.24f, true)
}

enum class ArenaId(
    val displayName: String,
    @DrawableRes val drawableRes: Int,
    val rimColorHex: Long,
    val accentHex: Long,
    val hasWetReflection: Boolean,
    val groundYRatio: Float
) {
    CLIFF("Sunlit Cliff", R.drawable.img_arena_sunlit_cliff_1797672131511, 0xFFFFE5B4, 0xFFFFB703, false, 0.805f),
    BAMBOO("Bamboo Dusk", R.drawable.img_arena_bamboo_1797664739651, 0xFFFFD89B, 0xFFE6B655, false, 0.855f),
    CRIMSON("Crimson Shrine", R.drawable.img_arena_crimson_1797664738908, 0xFFFF9C88, 0xFFFF5E42, true, 0.855f),
    STORM("Lantern Bridge", R.drawable.img_arena_storm_1797664738033, 0xFFB8E2FF, 0xFF64D8FF, false, 0.865f)
}

enum class Difficulty(
    val displayName: String,
    val reactionDelay: Float,
    val blockChance: Float,
    val aggression: Float,
    val enemyHpScale: Float
) {
    NOVICE("Novice", 0.56f, 0.16f, 0.48f, 0.88f),
    MASTER("Master", 0.34f, 0.34f, 0.72f, 1.05f),
    SHADOW("Shadow", 0.18f, 0.52f, 0.92f, 1.22f)
}

enum class HeadgearStyle {
    HEADBAND,
    NINJA_HOOD,
    RONIN_HAT,
    KABUTO_HORNS,
    TOP_KNOT
}

enum class CharacterStyle {
    BHEEM,
    RIVAL
}

data class HeroProfile(
    val id: String,
    val name: String,
    val title: String,
    val style: CharacterStyle,
    val maxHp: Float,
    val fistDamage: Float? = null,
    val kickDamage: Float? = null,
    val defaultWeapon: WeaponType = WeaponType.FISTS,
    val locksWeapon: Boolean = true,
    val headgear: HeadgearStyle = HeadgearStyle.HEADBAND,
    val heightFeet: Float = 5.5f,
    val bodyScale: Float = 1.0f,
    val stanceBodyFraction: Float = 1.0f,
    val accentHex: Long = 0xFFFFB703,
    val spriteFacesRight: Boolean = true,
    @DrawableRes val stanceSpriteRes: Int,
    @DrawableRes val punchSpriteRes: Int,
    @DrawableRes val kickSpriteRes: Int,
    @DrawableRes val portraitRes: Int,
    val unlockCostCoins: Int = 0
)

val PlayableHeroes = listOf(
    HeroProfile(
        id = "bheem",
        name = "BHEEM",
        title = "Mighty Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 200f,
        fistDamage = 10f,
        kickDamage = 15f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 4.0f,
        bodyScale = 0.74f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFFFFB703,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_bheem_stance,
        punchSpriteRes = R.drawable.sprite_bheem_punch,
        kickSpriteRes = R.drawable.sprite_bheem_kick,
        portraitRes = R.drawable.sprite_bheem_stance,
        unlockCostCoins = 0
    ),
    HeroProfile(
        id = "chutki",
        name = "CHUTKI",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 4.0f,
        bodyScale = 0.74f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFFCE93D8,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_chutki_stance,
        punchSpriteRes = R.drawable.sprite_chutki_stance,
        kickSpriteRes = R.drawable.sprite_chutki_stance,
        portraitRes = R.drawable.sprite_chutki_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "kaliya",
        name = "KALIYA",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 5.0f,
        bodyScale = 0.925f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFFFFB74D,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_kaliya_stance,
        punchSpriteRes = R.drawable.sprite_kaliya_stance,
        kickSpriteRes = R.drawable.sprite_kaliya_stance,
        portraitRes = R.drawable.sprite_kaliya_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "soldier",
        name = "SOLDIER",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.BO_STAFF,
        locksWeapon = true,
        heightFeet = 6.0f,
        bodyScale = 1.11f,
        stanceBodyFraction = 0.90f,
        accentHex = 0xFF90A4AE,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_soldier_stance,
        punchSpriteRes = R.drawable.sprite_soldier_stance,
        kickSpriteRes = R.drawable.sprite_soldier_stance,
        portraitRes = R.drawable.sprite_soldier_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "dholu_bholu",
        name = "DHOLU & BHOLU",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 3.0f,
        bodyScale = 0.555f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFF81C784,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_dholu_bholu_stance,
        punchSpriteRes = R.drawable.sprite_dholu_bholu_stance,
        kickSpriteRes = R.drawable.sprite_dholu_bholu_stance,
        portraitRes = R.drawable.sprite_dholu_bholu_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "raju",
        name = "RAJU",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 3.0f,
        bodyScale = 0.555f,
        stanceBodyFraction = 0.93f,
        accentHex = 0xFF64B5F6,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_raju_stance,
        punchSpriteRes = R.drawable.sprite_raju_stance,
        kickSpriteRes = R.drawable.sprite_raju_stance,
        portraitRes = R.drawable.sprite_raju_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "jaggu",
        name = "JAGGU",
        title = "Hero",
        style = CharacterStyle.BHEEM,
        maxHp = 50f,
        fistDamage = 5f,
        kickDamage = 5f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 3.0f,
        bodyScale = 0.555f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFF7986CB,
        spriteFacesRight = true,
        stanceSpriteRes = R.drawable.sprite_jaggu_stance,
        punchSpriteRes = R.drawable.sprite_jaggu_stance,
        kickSpriteRes = R.drawable.sprite_jaggu_stance,
        portraitRes = R.drawable.sprite_jaggu_stance,
        unlockCostCoins = 20
    ),
    HeroProfile(
        id = "ryu",
        name = "KENSHI",
        title = "Crimson Fighter",
        style = CharacterStyle.RIVAL,
        maxHp = 150f,
        fistDamage = 12f,
        kickDamage = 16f,
        defaultWeapon = WeaponType.FISTS,
        locksWeapon = true,
        heightFeet = 5.8f,
        bodyScale = 1.07f,
        stanceBodyFraction = 1.0f,
        accentHex = 0xFFFF5E42,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_rival_stance,
        punchSpriteRes = R.drawable.sprite_rival_attack,
        kickSpriteRes = R.drawable.sprite_rival_attack,
        portraitRes = R.drawable.sprite_rival_stance,
        unlockCostCoins = 0
    )
)

data class OpponentProfile(
    val index: Int,
    val name: String,
    val title: String,
    val weapon: WeaponType,
    val headgear: HeadgearStyle,
    val arena: ArenaId,
    val bodyScale: Float,
    val accentHex: Long,
    val style: CharacterStyle = CharacterStyle.RIVAL,
    val heightFeet: Float = 5.8f,
    val stanceBodyFraction: Float = 1.0f,
    val maxHp: Float = 150f,
    val fistDamage: Float? = null,
    val kickDamage: Float? = null,
    val weaponDamage: Float? = null,
    val locksStats: Boolean = false,
    val spriteFacesRight: Boolean = false,
    @DrawableRes val stanceSpriteRes: Int = R.drawable.sprite_rival_stance,
    @DrawableRes val punchSpriteRes: Int = R.drawable.sprite_rival_attack,
    @DrawableRes val kickSpriteRes: Int = R.drawable.sprite_rival_attack,
    @DrawableRes val portraitRes: Int = R.drawable.sprite_rival_stance,
    val tintHex: Long? = null
)

val DojoOpponents = listOf(
    OpponentProfile(
        index = 0,
        name = "DAANAV",
        title = "Blade Villain",
        weapon = WeaponType.BO_STAFF,
        headgear = HeadgearStyle.KABUTO_HORNS,
        arena = ArenaId.CLIFF,
        bodyScale = 1.11f,
        accentHex = 0xFFB8C92A,
        style = CharacterStyle.RIVAL,
        heightFeet = 6.0f,
        stanceBodyFraction = 0.803f,
        maxHp = 20f,
        fistDamage = 10f,
        kickDamage = 10f,
        weaponDamage = 10f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_daanav_stance,
        punchSpriteRes = R.drawable.sprite_daanav_attack,
        kickSpriteRes = R.drawable.sprite_daanav_attack,
        portraitRes = R.drawable.sprite_daanav_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 1,
        name = "KIRMADA",
        title = "First Boss",
        weapon = WeaponType.BO_STAFF,
        headgear = HeadgearStyle.KABUTO_HORNS,
        arena = ArenaId.CRIMSON,
        bodyScale = 1.665f,
        accentHex = 0xFFFFEA00,
        style = CharacterStyle.RIVAL,
        heightFeet = 9.0f,
        stanceBodyFraction = 0.834f,
        maxHp = 150f,
        fistDamage = 15f,
        kickDamage = 15f,
        weaponDamage = 15f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_kirmada_stance,
        punchSpriteRes = R.drawable.sprite_kirmada_attack,
        kickSpriteRes = R.drawable.sprite_kirmada_attack,
        portraitRes = R.drawable.sprite_kirmada_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 2,
        name = "ZOMBIE",
        title = "Pataliputra Undead",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.STORM,
        bodyScale = 1.0175f,
        accentHex = 0xFF4DD0E1,
        style = CharacterStyle.RIVAL,
        heightFeet = 5.5f,
        stanceBodyFraction = 1.0f,
        maxHp = 20f,
        fistDamage = 10f,
        kickDamage = 10f,
        weaponDamage = 10f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_zombie_stance,
        punchSpriteRes = R.drawable.sprite_zombie_attack,
        kickSpriteRes = R.drawable.sprite_zombie_attack,
        portraitRes = R.drawable.sprite_zombie_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 3,
        name = "KIRMADA (SOUL)",
        title = "Pataliputra Boss",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.CRIMSON,
        bodyScale = 1.2025f,
        accentHex = 0xFFCE93D8,
        style = CharacterStyle.RIVAL,
        heightFeet = 6.5f,
        stanceBodyFraction = 1.0f,
        maxHp = 200f,
        fistDamage = 20f,
        kickDamage = 20f,
        weaponDamage = 20f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_kirmada_soul_stance,
        punchSpriteRes = R.drawable.sprite_kirmada_soul_attack,
        kickSpriteRes = R.drawable.sprite_kirmada_soul_attack,
        portraitRes = R.drawable.sprite_kirmada_soul_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 4,
        name = "BLUE ALIEN",
        title = "Blaster Trooper",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.CLIFF,
        bodyScale = 0.6475f,
        accentHex = 0xFF40C4FF,
        style = CharacterStyle.RIVAL,
        heightFeet = 3.5f,
        stanceBodyFraction = 1.0f,
        maxHp = 25f,
        fistDamage = 12f,
        kickDamage = 12f,
        weaponDamage = 12f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_alien_blue,
        punchSpriteRes = R.drawable.sprite_alien_blue,
        kickSpriteRes = R.drawable.sprite_alien_blue,
        portraitRes = R.drawable.sprite_alien_blue,
        tintHex = null
    ),
    OpponentProfile(
        index = 5,
        name = "RED ALIEN",
        title = "Crimson Gunner",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.CRIMSON,
        bodyScale = 0.74f,
        accentHex = 0xFFFF5252,
        style = CharacterStyle.RIVAL,
        heightFeet = 4.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 25f,
        fistDamage = 12f,
        kickDamage = 12f,
        weaponDamage = 12f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_alien_red,
        punchSpriteRes = R.drawable.sprite_alien_red,
        kickSpriteRes = R.drawable.sprite_alien_red,
        portraitRes = R.drawable.sprite_alien_red,
        tintHex = null
    ),
    OpponentProfile(
        index = 6,
        name = "GREEN ALIEN",
        title = "Scout Sniper",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.BAMBOO,
        bodyScale = 0.74f,
        accentHex = 0xFF69F0AE,
        style = CharacterStyle.RIVAL,
        heightFeet = 4.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 25f,
        fistDamage = 12f,
        kickDamage = 12f,
        weaponDamage = 12f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_alien_green,
        punchSpriteRes = R.drawable.sprite_alien_green,
        kickSpriteRes = R.drawable.sprite_alien_green,
        portraitRes = R.drawable.sprite_alien_green,
        tintHex = null
    ),
    OpponentProfile(
        index = 7,
        name = "KYTO",
        title = "Alien Commander",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.CRIMSON,
        bodyScale = 0.925f,
        accentHex = 0xFFFF6D00,
        style = CharacterStyle.RIVAL,
        heightFeet = 5.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 200f,
        fistDamage = 15f,
        kickDamage = 15f,
        weaponDamage = 15f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_kyto,
        punchSpriteRes = R.drawable.sprite_kyto,
        kickSpriteRes = R.drawable.sprite_kyto,
        portraitRes = R.drawable.sprite_kyto,
        tintHex = null
    ),
    OpponentProfile(
        index = 8,
        name = "PETRA'S SOLDIER",
        title = "Sword Guard",
        weapon = WeaponType.KATANA,
        headgear = HeadgearStyle.HEADBAND,
        arena = ArenaId.CRIMSON,
        bodyScale = 1.11f,
        accentHex = 0xFFD4A359,
        style = CharacterStyle.RIVAL,
        heightFeet = 6.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 20f,
        fistDamage = 10f,
        kickDamage = 10f,
        weaponDamage = 10f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_petra_soldier_stance,
        punchSpriteRes = R.drawable.sprite_petra_soldier_attack,
        kickSpriteRes = R.drawable.sprite_petra_soldier_attack,
        portraitRes = R.drawable.sprite_petra_soldier_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 9,
        name = "BAZIR (PETRA)",
        title = "Petra Schemer",
        weapon = WeaponType.FISTS,
        headgear = HeadgearStyle.TOP_KNOT,
        arena = ArenaId.CRIMSON,
        bodyScale = 1.11f,
        accentHex = 0xFFFF9800,
        style = CharacterStyle.RIVAL,
        heightFeet = 6.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 30f,
        fistDamage = 12f,
        kickDamage = 12f,
        weaponDamage = 12f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_bazir_stance,
        punchSpriteRes = R.drawable.sprite_bazir_attack,
        kickSpriteRes = R.drawable.sprite_bazir_attack,
        portraitRes = R.drawable.sprite_bazir_stance,
        tintHex = null
    ),
    OpponentProfile(
        index = 10,
        name = "KALA HATH",
        title = "Petra Boss",
        weapon = WeaponType.KATANA,
        headgear = HeadgearStyle.HEADBAND,
        arena = ArenaId.CRIMSON,
        bodyScale = 1.11f,
        accentHex = 0xFFFF5E42,
        style = CharacterStyle.RIVAL,
        heightFeet = 6.0f,
        stanceBodyFraction = 1.0f,
        maxHp = 200f,
        fistDamage = 16f,
        kickDamage = 16f,
        weaponDamage = 16f,
        locksStats = true,
        spriteFacesRight = false,
        stanceSpriteRes = R.drawable.sprite_kala_hath_stance,
        punchSpriteRes = R.drawable.sprite_kala_hath_attack,
        kickSpriteRes = R.drawable.sprite_kala_hath_attack,
        portraitRes = R.drawable.sprite_kala_hath_stance,
        tintHex = null
    ),
    OpponentProfile(11, "KENSHI", "Crimson Fist", WeaponType.FISTS, HeadgearStyle.HEADBAND, ArenaId.CLIFF, 1.07f, 0xFFFF5E42, heightFeet = 5.8f, maxHp = 140f),
    OpponentProfile(12, "YUKI", "Storm Striker", WeaponType.FISTS, HeadgearStyle.TOP_KNOT, ArenaId.STORM, 1.04f, 0xFF45D9E8, heightFeet = 5.6f, maxHp = 165f, tintHex = 0xFF9DE6FF),
    OpponentProfile(13, "KURO", "Jade Fang", WeaponType.FISTS, HeadgearStyle.NINJA_HOOD, ArenaId.BAMBOO, 1.06f, 0xFF5EE8A8, heightFeet = 5.7f, maxHp = 180f, tintHex = 0xFFA5F0C5),
    OpponentProfile(14, "RYUJI", "Flame Ronin", WeaponType.FISTS, HeadgearStyle.RONIN_HAT, ArenaId.CRIMSON, 1.09f, 0xFFFF8844, heightFeet = 5.9f, maxHp = 195f, tintHex = 0xFFFFBFA0),
    OpponentProfile(15, "SHOGUN", "Golden Titan", WeaponType.FISTS, HeadgearStyle.KABUTO_HORNS, ArenaId.CLIFF, 1.17f, 0xFFFFD523, heightFeet = 6.3f, maxHp = 220f, tintHex = 0xFFFFE59D)
)

enum class MoveId(val isAttack: Boolean, val isAerial: Boolean = false) {
    IDLE(false),
    WALK_FWD(false),
    WALK_BACK(false),
    CROUCH(false),
    JUMP(false, true),
    FLIP_FWD(false, true),
    FLIP_BACK(false, true),
    ROLL_FWD(false),
    ROLL_BACK(false),
    BLOCK(false),
    PUNCH_1(true),
    PUNCH_2(true),
    PUNCH_3(true),
    HEAVY_SLASH(true),
    UPPERCUT(true),
    AIR_SLASH(true, true),
    KICK_1(true),
    KICK_2(true),
    PUSH_KICK(true),
    SWEEP(true),
    FLYING_KICK(true, true),
    THROW_SLAM(true),
    SHADOW_DASH(true),
    HIT_STUN_HIGH(false),
    HIT_STUN_LOW(false),
    KNOCKDOWN(false),
    GET_UP(false),
    VICTORY(false)
}

enum class HitZone { HIGH, MID, LOW }
enum class LimbSource { LEAD_HAND, REAR_HAND, WEAPON_TIP, LEAD_FOOT, REAR_FOOT, BODY }

data class MoveSpec(
    val id: MoveId,
    val startup: Float,
    val active: Float,
    val recovery: Float,
    val damage: Float,
    val hitZone: HitZone,
    val limb: LimbSource,
    val hitRadius: Float,
    val lungeVelX: Float = 0f,
    val lungeVelY: Float = 0f,
    val knockbackX: Float = 2.6f,
    val knockbackY: Float = 0f,
    val hitstopSec: Float = 0.045f,
    val screenShake: Float = 6f,
    val knocksDown: Boolean = false,
    val blockChipRatio: Float = 0.14f,
    val energyGain: Float = 11f,
    val chainNext: MoveId? = null,
    val isHeavy: Boolean = false
) {
    val totalDuration: Float get() = startup + active + recovery
}

object MoveCatalog {
    private val map = mapOf(
        MoveId.PUNCH_1 to MoveSpec(
            id = MoveId.PUNCH_1, startup = 0.09f, active = 0.12f, recovery = 0.14f,
            damage = 10f, hitZone = HitZone.HIGH, limb = LimbSource.WEAPON_TIP, hitRadius = 0.56f,
            lungeVelX = 2.2f, knockbackX = 2.1f, hitstopSec = 0.042f, screenShake = 5.5f,
            energyGain = 10f, chainNext = MoveId.PUNCH_2
        ),
        MoveId.PUNCH_2 to MoveSpec(
            id = MoveId.PUNCH_2, startup = 0.10f, active = 0.13f, recovery = 0.16f,
            damage = 12f, hitZone = HitZone.MID, limb = LimbSource.REAR_HAND, hitRadius = 0.58f,
            lungeVelX = 2.8f, knockbackX = 3.0f, hitstopSec = 0.050f, screenShake = 7.5f,
            energyGain = 12f, chainNext = MoveId.PUNCH_3
        ),
        MoveId.PUNCH_3 to MoveSpec(
            id = MoveId.PUNCH_3, startup = 0.14f, active = 0.15f, recovery = 0.22f,
            damage = 16f, hitZone = HitZone.HIGH, limb = LimbSource.WEAPON_TIP, hitRadius = 0.62f,
            lungeVelX = 4.2f, knockbackX = 5.6f, knockbackY = 2.8f, hitstopSec = 0.078f, screenShake = 12f,
            knocksDown = true, energyGain = 16f, isHeavy = true
        ),
        MoveId.HEAVY_SLASH to MoveSpec(
            id = MoveId.HEAVY_SLASH, startup = 0.18f, active = 0.16f, recovery = 0.25f,
            damage = 18f, hitZone = HitZone.HIGH, limb = LimbSource.WEAPON_TIP, hitRadius = 0.65f,
            lungeVelX = 4.4f, knockbackX = 6.2f, knockbackY = 2.4f, hitstopSec = 0.085f, screenShake = 14f,
            knocksDown = true, energyGain = 18f, isHeavy = true
        ),
        MoveId.UPPERCUT to MoveSpec(
            id = MoveId.UPPERCUT, startup = 0.14f, active = 0.14f, recovery = 0.24f,
            damage = 16f, hitZone = HitZone.HIGH, limb = LimbSource.WEAPON_TIP, hitRadius = 0.58f,
            lungeVelX = 2.4f, knockbackX = 2.8f, knockbackY = 6.8f, hitstopSec = 0.076f, screenShake = 12f,
            knocksDown = true, energyGain = 15f, isHeavy = true
        ),
        MoveId.AIR_SLASH to MoveSpec(
            id = MoveId.AIR_SLASH, startup = 0.10f, active = 0.18f, recovery = 0.14f,
            damage = 14f, hitZone = HitZone.HIGH, limb = LimbSource.WEAPON_TIP, hitRadius = 0.60f,
            lungeVelX = 3.0f, knockbackX = 3.8f, knockbackY = 1.8f, hitstopSec = 0.056f, screenShake = 8.5f,
            energyGain = 13f, isHeavy = true
        ),
        MoveId.KICK_1 to MoveSpec(
            id = MoveId.KICK_1, startup = 0.11f, active = 0.14f, recovery = 0.18f,
            damage = 15f, hitZone = HitZone.MID, limb = LimbSource.LEAD_FOOT, hitRadius = 0.62f,
            lungeVelX = 2.4f, knockbackX = 3.6f, hitstopSec = 0.056f, screenShake = 8f,
            energyGain = 12f, chainNext = MoveId.KICK_2, isHeavy = true
        ),
        MoveId.KICK_2 to MoveSpec(
            id = MoveId.KICK_2, startup = 0.14f, active = 0.15f, recovery = 0.22f,
            damage = 15f, hitZone = HitZone.HIGH, limb = LimbSource.REAR_FOOT, hitRadius = 0.64f,
            lungeVelX = 3.2f, knockbackX = 5.4f, knockbackY = 2.4f, hitstopSec = 0.070f, screenShake = 11f,
            knocksDown = true, energyGain = 15f, isHeavy = true
        ),
        MoveId.PUSH_KICK to MoveSpec(
            id = MoveId.PUSH_KICK, startup = 0.13f, active = 0.15f, recovery = 0.20f,
            damage = 15f, hitZone = HitZone.MID, limb = LimbSource.LEAD_FOOT, hitRadius = 0.64f,
            lungeVelX = 3.8f, knockbackX = 7.4f, knockbackY = 2.1f, hitstopSec = 0.068f, screenShake = 10f,
            energyGain = 14f, isHeavy = true
        ),
        MoveId.SWEEP to MoveSpec(
            id = MoveId.SWEEP, startup = 0.13f, active = 0.15f, recovery = 0.24f,
            damage = 15f, hitZone = HitZone.LOW, limb = LimbSource.REAR_FOOT, hitRadius = 0.62f,
            lungeVelX = 3.1f, knockbackX = 2.8f, knockbackY = 4.6f, hitstopSec = 0.064f, screenShake = 9.5f,
            knocksDown = true, energyGain = 13f, isHeavy = true
        ),
        MoveId.FLYING_KICK to MoveSpec(
            id = MoveId.FLYING_KICK, startup = 0.10f, active = 0.24f, recovery = 0.16f,
            damage = 15f, hitZone = HitZone.HIGH, limb = LimbSource.LEAD_FOOT, hitRadius = 0.64f,
            lungeVelX = 5.6f, knockbackX = 5.8f, knockbackY = 2.6f, hitstopSec = 0.068f, screenShake = 11f,
            knocksDown = true, energyGain = 14f, isHeavy = true
        ),
        MoveId.THROW_SLAM to MoveSpec(
            id = MoveId.THROW_SLAM, startup = 0.12f, active = 0.18f, recovery = 0.28f,
            damage = 20f, hitZone = HitZone.MID, limb = LimbSource.BODY, hitRadius = 0.78f,
            lungeVelX = 1.4f, knockbackX = 6.2f, knockbackY = 5.2f, hitstopSec = 0.090f, screenShake = 14f,
            knocksDown = true, blockChipRatio = 1f, energyGain = 20f, isHeavy = true
        ),
        MoveId.SHADOW_DASH to MoveSpec(
            id = MoveId.SHADOW_DASH, startup = 0.09f, active = 0.28f, recovery = 0.18f,
            damage = 30f, hitZone = HitZone.MID, limb = LimbSource.WEAPON_TIP, hitRadius = 0.72f,
            lungeVelX = 12.2f, knockbackX = 8.4f, knockbackY = 4.9f, hitstopSec = 0.11f, screenShake = 18f,
            knocksDown = true, blockChipRatio = 0.35f, energyGain = 0f, isHeavy = true
        )
    )

    operator fun get(id: MoveId): MoveSpec? = map[id]
}

enum class InputAction {
    PUNCH,
    KICK,
    ROLL_LEFT,
    ROLL_RIGHT,
    SHADOW,
    THROW
}

data class Vec2(val x: Float = 0f, val y: Float = 0f) {
    operator fun plus(o: Vec2) = Vec2(x + o.x, y + o.y)
    operator fun minus(o: Vec2) = Vec2(x - o.x, y - o.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    fun length(): Float = kotlin.math.sqrt(x * x + y * y)
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-5f) Vec2(x / len, y / len) else Vec2(0f, 0f)
    }
}

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val colorHex: Long,
    val kind: ParticleKind
)

enum class ParticleKind { SPARK, DUST, INK, PETAL, ENERGY }

data class ShockwaveRing(
    var x: Float,
    var y: Float,
    var life: Float,
    val maxLife: Float,
    val maxRadius: Float,
    val colorHex: Long
)

data class FloatingCallout(
    var x: Float,
    var y: Float,
    var text: String,
    var life: Float,
    val maxLife: Float,
    val colorHex: Long,
    val scale: Float = 1f
)

data class TrailSample(
    val p1: Vec2,
    val p2: Vec2,
    val age: Float,
    val maxAge: Float,
    val colorHex: Long
)

data class AfterimageSample(
    val worldX: Float,
    val worldY: Float,
    val facing: Float,
    val pose: FighterPose,
    val age: Float,
    val maxAge: Float,
    val colorHex: Long
)

data class FighterPose(
    val pelvis: Vec2 = Vec2(0f, 0.96f),
    val chest: Vec2 = Vec2(0.05f, 1.44f),
    val neck: Vec2 = Vec2(0.08f, 1.60f),
    val head: Vec2 = Vec2(0.10f, 1.80f),
    val lShoulder: Vec2 = Vec2(-0.02f, 1.48f),
    val lElbow: Vec2 = Vec2(-0.18f, 1.24f),
    val lHand: Vec2 = Vec2(0.12f, 1.32f),
    val rShoulder: Vec2 = Vec2(0.12f, 1.47f),
    val rElbow: Vec2 = Vec2(0.32f, 1.25f),
    val rHand: Vec2 = Vec2(0.46f, 1.42f),
    val lHip: Vec2 = Vec2(-0.06f, 0.94f),
    val lKnee: Vec2 = Vec2(-0.24f, 0.50f),
    val lFoot: Vec2 = Vec2(-0.34f, 0.04f),
    val rHip: Vec2 = Vec2(0.08f, 0.94f),
    val rKnee: Vec2 = Vec2(0.26f, 0.50f),
    val rFoot: Vec2 = Vec2(0.32f, 0.04f),
    val weaponAngleDeg: Float = -35f,
    val offWeaponAngleDeg: Float = 140f,
    val torsoLean: Float = 0f
)

enum class GameMode {
    MENU,
    ROUND_INTRO,
    FIGHTING,
    ROUND_OVER,
    PAUSED,
    MATCH_OVER
}

enum class MatchWinner {
    NONE,
    PLAYER,
    ENEMY,
    DRAW
}

data class GameHudSnapshot(
    val mode: GameMode = GameMode.MENU,
    val selectedHeroId: String = "bheem",
    val selectedArena: ArenaId = ArenaId.CLIFF,
    val selectedWeapon: WeaponType = WeaponType.FISTS,
    val selectedDifficulty: Difficulty = Difficulty.MASTER,
    val opponentIndex: Int = 0,
    val playerName: String = "BHEEM",
    val playerTitle: String = "Mighty Hero",
    val playerLocksWeapon: Boolean = true,
    @DrawableRes val playerPortraitRes: Int? = R.drawable.sprite_bheem_stance,
    val playerHpCurrent: Int = 200,
    val playerHpMax: Int = 200,
    val playerScore: Int = 0,
    val enemyName: String = "DAANAV",
    val enemyTitle: String = "Blade Villain",
    @DrawableRes val enemyPortraitRes: Int? = R.drawable.sprite_daanav_stance,
    val enemyHpCurrent: Int = 20,
    val enemyHpMax: Int = 20,
    val enemyScore: Int = 0,
    val playerHp: Float = 1f,
    val playerTrailHp: Float = 1f,
    val enemyHp: Float = 1f,
    val enemyTrailHp: Float = 1f,
    val playerEnergy: Float = 0f,
    val enemyEnergy: Float = 0f,
    val playerRoundsWon: Int = 0,
    val enemyRoundsWon: Int = 0,
    val roundNumber: Int = 1,
    val roundTimer: Int = 99,
    val playerCombo: Int = 0,
    val enemyCombo: Int = 0,
    val maxCombo: Int = 0,
    val headHits: Int = 0,
    val totalWins: Int = 0,
    val bestCombo: Int = 0,
    val unlockedStage: Int = 0,
    val bannerTitle: String = "",
    val bannerSubtitle: String = "",
    val winner: MatchWinner = MatchWinner.NONE,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val nearThrowRange: Boolean = false,
    val unlockedHeroIds: Set<String> = setOf("bheem", "ryu"),
    val totalCoins: Int = 0
)
