package com.example.game.adventure

import com.example.game.model.ArenaId
import com.example.game.model.MoveId

const val STAGE_ID_KRISHNA = "krishna"
const val STAGE_NAME_KRISHNA = "Chhota Bheem aur Krishna"
const val STAGE_ID_PATLIPUTRA = "patliputra"
const val STAGE_NAME_PATLIPUTRA = "Chhota Bheem aur Krishna patliputra city of dead"
const val STAGE_ID_ALIENS = "aliens"
const val STAGE_NAME_ALIENS = "Chhota Bheem Vs Aliens"
const val STAGE_ID_PETRA = "petra"
const val STAGE_NAME_PETRA = "Chhota Bheem Journey to Petra"
const val STAGE_ID_MAYANAGARI = "mayanagari"
const val STAGE_NAME_MAYANAGARI = "Chhota Bheem aur Krishna in Mayanagari"
const val STAGE_ID_SHAOLIN = "shaolin"
const val STAGE_NAME_SHAOLIN = "Chhota Bheem Master Of Shaolin"
const val STAGE_ID_KATHMANDU = "kathmandu"
const val STAGE_NAME_KATHMANDU = "Chhota Bheem Dholakpur to Kathmandu"
const val STAGE_ID_HANUMAN = "hanuman"
const val STAGE_NAME_HANUMAN = "Chhota Bheem aur Hanuman"
const val STAGE_ID_DAMYAN = "damyan"
const val STAGE_NAME_DAMYAN = "Chhota Bheem and Curse of Damyan"
const val STAGE_ID_RISE_KIRMADA = "rise_kirmada"
const val STAGE_NAME_RISE_KIRMADA = "Chhota Bheem aur Krishna Rise of Kirmada"
const val LADDOO_HEAL_HP = 10f
const val BHEEM_HEIGHT_FEET = 4.0f
const val BHEEM_BODY_SCALE = 0.74f
const val BHEEM_MAX_HP = 200f
const val BHEEM_FIST_DMG = 25f
const val BHEEM_KICK_DMG = 35f
const val DAANAV_HEIGHT_FEET = 6.0f
const val DAANAV_BODY_SCALE = 1.11f
const val DAANAV_STANCE_BODY_FRACTION = 0.803f
const val DAANAV_MAX_HP = 100f
const val DAANAV_WEAPON_DMG = 20f
const val ZOMBIE_HEIGHT_FEET = 5.5f
const val ZOMBIE_BODY_SCALE = 1.0175f
const val ZOMBIE_STANCE_BODY_FRACTION = 1.0f
const val ZOMBIE_MAX_HP = 100f
const val ZOMBIE_HIT_DMG = 20f
const val ALIEN_TALL_HEIGHT_FEET = 4.0f
const val ALIEN_SHORT_HEIGHT_FEET = 3.5f
const val ALIEN_BODY_SCALE_TALL = 0.74f
const val ALIEN_BODY_SCALE_SHORT = 0.6475f
const val ALIEN_STANCE_BODY_FRACTION = 1.0f
const val ALIEN_MAX_HP = 100f
const val ALIEN_GUN_DMG = 20f
const val KYTO_HEIGHT_FEET = 5.0f
const val KYTO_BODY_SCALE = 0.925f
const val KYTO_STANCE_BODY_FRACTION = 1.0f
const val KYTO_MAX_HP = 500f
const val KYTO_GUN_DMG = 50f
const val PETRA_SOLDIER_HEIGHT_FEET = 5.0f
const val PETRA_SOLDIER_BODY_SCALE = 0.925f
const val PETRA_SOLDIER_STANCE_BODY_FRACTION = 1.0f
const val PETRA_SOLDIER_MAX_HP = 100f
const val PETRA_SOLDIER_SWORD_DMG = 20f
const val BAZIR_HEIGHT_FEET = 6.0f
const val BAZIR_BODY_SCALE = 1.11f
const val BAZIR_STANCE_BODY_FRACTION = 1.0f
const val BAZIR_MAX_HP = 100f
const val BAZIR_HIT_DMG = 20f
const val KALA_HATH_HEIGHT_FEET = 6.0f
const val KALA_HATH_BODY_SCALE = 1.11f
const val KALA_HATH_STANCE_BODY_FRACTION = 1.0f
const val KALA_HATH_MAX_HP = 500f
const val KALA_HATH_HIT_DMG = 50f
const val KIRMADA_SOUL_HEIGHT_FEET = 6.5f
const val KIRMADA_SOUL_BODY_SCALE = 1.2025f
const val KIRMADA_SOUL_STANCE_BODY_FRACTION = 1.0f
const val KIRMADA_SOUL_MAX_HP = 500f
const val KIRMADA_SOUL_HIT_DMG = 50f
const val KIRMADA_SOUL_TRANSFORM_HP = 250f
const val KIRMADA_HEIGHT_FEET = 9.0f
const val KIRMADA_BODY_SCALE = 1.665f
const val KIRMADA_STANCE_BODY_FRACTION = 0.834f
const val KIRMADA_MAX_HP = 500f
const val KIRMADA_WEAPON_DMG = 50f
const val MAYANDRI_HEIGHT_FEET = 5.0f
const val MAYANDRI_BODY_SCALE = 0.925f
const val MAYANDRI_STANCE_BODY_FRACTION = 1.0f
const val MAYANDRI_MAX_HP = 500f
const val MAYANDRI_HIT_DMG = 50f
const val BLACK_PANTHER_HEIGHT_FEET = 4.0f
const val BLACK_PANTHER_BODY_SCALE = 0.85f
const val BLACK_PANTHER_MAX_HP = 500f
const val BLACK_PANTHER_HIT_DMG = 50f
const val KAIFU_SOLDIER_HEIGHT_FEET = 5.0f
const val KAIFU_SOLDIER_BODY_SCALE = 0.925f
const val KAIFU_SOLDIER_STANCE_BODY_FRACTION = 1.0f
const val KAIFU_SOLDIER_MAX_HP = 100f
const val KAIFU_SOLDIER_HIT_DMG = 20f
const val MASKED_SOLDIER_HEIGHT_FEET = 5.0f
const val MASKED_SOLDIER_BODY_SCALE = 0.925f
const val MASKED_SOLDIER_STANCE_BODY_FRACTION = 0.94f
const val MASKED_SOLDIER_MAX_HP = 100f
const val MASKED_SOLDIER_HIT_DMG = 20f
const val KAIFU_HEIGHT_FEET = 6.0f
const val KAIFU_BODY_SCALE = 1.11f
const val KAIFU_STANCE_BODY_FRACTION = 1.0f
const val KAIFU_MAX_HP = 500f
const val KAIFU_HIT_DMG = 50f
const val LEOPARD_HEIGHT_FEET = 5.0f
const val LEOPARD_BODY_SCALE = 0.925f
const val LEOPARD_STANCE_BODY_FRACTION = 1.0f
const val LEOPARD_MAX_HP = 100f
const val LEOPARD_HIT_DMG = 20f
const val CHEF_LEOPARD_HEIGHT_FEET = 5.0f
const val CHEF_LEOPARD_BODY_SCALE = 0.925f
const val CHEF_LEOPARD_STANCE_BODY_FRACTION = 1.0f
const val CHEF_LEOPARD_MAX_HP = 100f
const val CHEF_LEOPARD_HIT_DMG = 20f
const val KATHMANDU_BOSS_MAX_HP = 500f
const val KATHMANDU_BOSS_HIT_DMG = 50f
const val AGNAMAAN_HEIGHT_FEET = 6.5f
const val AGNAMAAN_BODY_SCALE = 1.2025f
const val AGNAMAAN_STANCE_BODY_FRACTION = 1.0f
const val AGNAMAAN_MAX_HP = 500f
const val AGNAMAAN_HIT_DMG = 50f
const val MAKKHICHOOS_HEIGHT_FEET = 3.0f
const val MAKKHICHOOS_BODY_SCALE = 0.555f
const val MAKKHICHOOS_STANCE_BODY_FRACTION = 1.0f
const val MAKKHICHOOS_MAX_HP = 100f
const val MAKKHICHOOS_HIT_DMG = 20f
const val BAD_WITCH_HEIGHT_FEET = 5.0f
const val BAD_WITCH_BODY_SCALE = 0.925f
const val BAD_WITCH_STANCE_BODY_FRACTION = 1.0f
const val BAD_WITCH_MAX_HP = 100f
const val BAD_WITCH_HIT_DMG = 20f
const val HANUMAN_BOSS_MAX_HP = 500f
const val HANUMAN_BOSS_HIT_DMG = 50f
const val ICE_DEVIL_HEIGHT_FEET = 8.0f
const val ICE_DEVIL_BODY_SCALE = 1.48f
const val ICE_DEVIL_STANCE_BODY_FRACTION = 1.0f
const val ICE_DEVIL_MAX_HP = 500f
const val ICE_DEVIL_HIT_DMG = 50f
const val KAAL_SAINIK_HEIGHT_FEET = 5.0f
const val KAAL_SAINIK_BODY_SCALE = 0.925f
const val KAAL_SAINIK_STANCE_BODY_FRACTION = 1.0f
const val KAAL_SAINIK_MAX_HP = 100f
const val KAAL_SAINIK_HIT_DMG = 20f
const val SKANDI_HEIGHT_FEET = 5.0f
const val SKANDI_BODY_SCALE = 0.925f
const val SKANDI_STANCE_BODY_FRACTION = 1.0f
const val SKANDI_MAX_HP = 100f
const val SKANDI_HIT_DMG = 20f
const val DAMYAN_BOSS_MAX_HP = 500f
const val DAMYAN_BOSS_HIT_DMG = 50f
const val DAMYAN_HEIGHT_FEET = 9.0f
const val DAMYAN_BODY_SCALE = 1.665f
const val DAMYAN_STANCE_BODY_FRACTION = 1.0f
const val DAMYAN_MAX_HP = 500f
const val DAMYAN_LASER_DMG = 50f
const val VAMBIRE_GHOST_HEIGHT_FEET = 5.0f
const val VAMBIRE_GHOST_BODY_SCALE = 0.925f
const val VAMBIRE_GHOST_STANCE_BODY_FRACTION = 1.0f
const val VAMBIRE_GHOST_MAX_HP = 100f
const val VAMBIRE_GHOST_HIT_DMG = 20f
const val RISE_KIRMADA_BOSS_MAX_HP = 500f
const val RISE_KIRMADA_BOSS_HIT_DMG = 50f
const val KIRMADA_VAMPIRE_HEIGHT_FEET = 9.0f
const val KIRMADA_VAMPIRE_BODY_SCALE = 1.665f
const val KIRMADA_VAMPIRE_STANCE_BODY_FRACTION = 1.0f
const val KIRMADA_VAMPIRE_MAX_HP = 500f
const val KIRMADA_VAMPIRE_HIT_DMG = 50f

enum class EnemyKind {
    DAANAV,
    ZOMBIE,
    ALIEN_BLUE,
    ALIEN_RED,
    ALIEN_GREEN,
    KYTO,
    PETRA_SOLDIER,
    BAZIR,
    KALA_HATH,
    MAYANDRI,
    BLACK_PANTHER,
    KAIFU_SOLDIER,
    MASKED_SOLDIER,
    KAIFU,
    LEOPARD,
    CHEF_LEOPARD,
    AGNAMAAN,
    MAKKHICHOOS,
    BAD_WITCH,
    ICE_DEVIL,
    KAAL_SAINIK,
    SKANDI,
    DAMYAN,
    VAMBIRE_GHOST,
    KIRMADA_VAMPIRE,
    KIRMADA_SOUL,
    KIRMADA
}

fun EnemyKind.isAlien(): Boolean =
    this == EnemyKind.ALIEN_BLUE || this == EnemyKind.ALIEN_RED || this == EnemyKind.ALIEN_GREEN

data class LaserBeamEffect(
    val originX: Float,
    val originY: Float,
    val endX: Float,
    val endY: Float,
    var life: Float,
    val maxLife: Float,
    val facing: Float,
    val colorHex: Long = 0xFFFFEA00,
    val outerColorHex: Long = 0x99FFB300,
    val sparkColorHex: Long = 0xFFFFFF9D
)

data class PurpleOrbProjectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val damage: Float,
    val facing: Float
)

data class AlienBulletProjectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val damage: Float,
    val colorHex: Long
)

enum class AdventureScreenState {
    STAGE_MAP,      // Home screen (exact img_home_exact)
    STAGE_SELECT,   // Stage picker (exact img_stages_exact)
    LEVEL_SELECT,   // 1..20 level grid for "Chhota Bheem aur Krishna"
    PLAYING,
    PAUSED,
    LEVEL_CLEAR,
    GAME_OVER,
    STAGE_COMPLETE
}

enum class CollectibleKind {
    COIN,
    LADDOO
}

data class PlatformDef(
    val x: Float,      // left edge in world meters
    val y: Float,      // top surface height above ground (0f = main ground)
    val width: Float,
    val height: Float = 0.36f
)

data class PitGap(
    val startX: Float,
    val endX: Float
)

data class SpikeTrap(
    val x: Float,      // left edge
    val width: Float = 1.0f
)

data class EnemySpawn(
    val x: Float,
    val y: Float = 0f,
    val patrolRange: Float = 3.2f,
    val isBoss: Boolean = false,
    val name: String = "DAANAV",
    val hp: Float = DAANAV_MAX_HP,
    val enemyKind: EnemyKind = if (isBoss) EnemyKind.KIRMADA else EnemyKind.DAANAV,
    val bodyScaleOverride: Float? = null
)

data class CollectibleSpawn(
    val x: Float,
    val y: Float,
    val kind: CollectibleKind
)

data class CollectibleEntity(
    val id: Int,
    val x: Float,
    val y: Float,
    val kind: CollectibleKind,
    var collected: Boolean = false,
    var collectAnim: Float = 0f,
    val bobPhase: Float = 0f
)

data class AdventureEnemy(
    val id: Int,
    var x: Float,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facing: Float = -1f,
    var grounded: Boolean = true,
    val patrolMinX: Float,
    val patrolMaxX: Float,
    val isBoss: Boolean = false,
    var name: String = "DAANAV",
    var enemyKind: EnemyKind = if (isBoss) EnemyKind.KIRMADA else EnemyKind.DAANAV,
    var bodyScale: Float = if (isBoss) KIRMADA_BODY_SCALE else DAANAV_BODY_SCALE,
    var stanceBodyFraction: Float = DAANAV_STANCE_BODY_FRACTION,
    var hp: Float = DAANAV_MAX_HP,
    val maxHp: Float = DAANAV_MAX_HP,
    var weaponDamage: Float = DAANAV_WEAPON_DMG,
    var transformedToKirmada: Boolean = false,
    var transformAnimTimer: Float = 0f,
    var trailHp: Float = DAANAV_MAX_HP,
    var move: MoveId = MoveId.IDLE,
    var moveTime: Float = 0f,
    var attackHitDone: Boolean = false,
    var attackCooldown: Float = 0.6f,
    var stunTimer: Float = 0f,
    var flashTimer: Float = 0f,
    var blockImpactTimer: Float = 0f,
    var isKoDown: Boolean = false,
    var koFallProgress: Float = 0f,
    var koHasBounced: Boolean = false,
    var deadTimer: Float = 0f,
    var alertActive: Boolean = false,
    var aiThinkTimer: Float = 0.25f,
    var isRunning: Boolean = false,
    var landSquashTimer: Float = 0f,
    var blockTimer: Float = 0f,
    var leapCooldown: Float = 1.6f,
    var dashTimer: Float = 0f,
    var stridePhase: Float = 0f
)

data class AdventureLevelDef(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val arena: ArenaId,
    val lengthX: Float,
    val isBossLevel: Boolean = false,
    val bossTitle: String = "",
    val platforms: List<PlatformDef>,
    val pits: List<PitGap>,
    val spikes: List<SpikeTrap>,
    val enemySpawns: List<EnemySpawn>,
    val collectibles: List<CollectibleSpawn>
)

data class AdventureHudSnapshot(
    val screen: AdventureScreenState = AdventureScreenState.STAGE_MAP,
    val stageId: String = STAGE_ID_KRISHNA,
    val stageName: String = STAGE_NAME_KRISHNA,
    val stagePosterRes: Int = com.example.R.drawable.img_stages_exact,
    val selectedHeroId: String = "bheem",
    val heroName: String = "BHEEM",
    val heroPortraitRes: Int = com.example.R.drawable.sprite_bheem_stance,
    val unlockedHeroIds: Set<String> = setOf("bheem", "ryu"),
    val activeTeammateIds: Set<String> = emptySet(),
    val heroBonusHpMap: Map<String, Int> = emptyMap(),
    val levelNumber: Int = 1,
    val levelTitle: String = "SUNLIT TRAIL",
    val levelSubtitle: String = "Beat the Daanavs & reach the Gate",
    val unlockedLevel: Int = 1,
    val arena: ArenaId = ArenaId.CLIFF,
    val hpCurrent: Int = BHEEM_MAX_HP.toInt(),
    val hpMax: Int = BHEEM_MAX_HP.toInt(),
    val hpRatio: Float = 1f,
    val trailHpRatio: Float = 1f,
    val energyRatio: Float = 0f,
    val coinsCollected: Int = 0,
    val levelTotalCoins: Int = 0,
    val totalSavedCoins: Int = 0,
    val burstStartOwned: Boolean = false,
    val shieldStartOwned: Boolean = false,
    val laddoosEaten: Int = 0,
    val daanavsDefeated: Int = 0,
    val daanavsTotal: Int = 0,
    val progressRatio: Float = 0f,
    val comboCount: Int = 0,
    val score: Int = 0,
    val isBossLevel: Boolean = false,
    val bossActive: Boolean = false,
    val bossName: String = "KIRMADA",
    val bossHpCurrent: Int = 0,
    val bossHpMax: Int = KIRMADA_MAX_HP.toInt(),
    val bossHpRatio: Float = 1f,
    val secondBossActive: Boolean = false,
    val secondBossName: String = "",
    val secondBossHpCurrent: Int = 0,
    val secondBossHpMax: Int = KIRMADA_MAX_HP.toInt(),
    val secondBossHpRatio: Float = 0f,
    val bossDefeated: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

/**
 * Hand-crafted 5-level adventure stage: "Chhota Bheem aur Krishna"
 * Features Hill Climb Racing-style coin arcs, healing Motichoor Laddoos (1 Laddoo = +10 HP),
 * Daanav polearm encounters along the route, Ninja Arashi platforms/gaps/spikes,
 * and a Level 5 Boss Arena ready for the user's Boss Villain artwork.
 */
object KrishnaStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "SUNLIT TRAIL", "BANYAN RIDGE", "RIVER CROSSING", "BAMBOO PASS", "DAANAV OUTPOST",
        "MISTY RAVINE", "THUNDER BRIDGE", "TEMPLE STEPS", "GOLDEN VALLEY", "SHADOW CANYON",
        "STORM WATCH", "IRON GATE", "FIERY PATH", "CRIMSON ARCH", "DEMON COURTYARD",
        "SKY LEDGES", "DARK BRIDGE", "ROYAL RAMPART", "WARLORD HALL", "KRISHNA'S FORT"
    )

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        // Expanded progressive distances: Lvl 1 = 88m -> Lvl 20 = 240m!
        val lengthX = 88f + (lvl - 1) * 8.0f
        val arena = ArenaId.DHOLAKPUR

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        // Reserve final 20m on Level 20 for Kirmada's Boss Arena
        val routeEnd = if (isBoss) lengthX - 20f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.8f).toInt().coerceAtLeast(3)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        // Difficulty ramps smoothly from Level 1 to Level 20
        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 14 else (5 + (lvl - 1)).coerceIn(5, 24)
        val pitWidth = (2.15f + (lvl - 1) * 0.048f).coerceAtMost(3.05f)
        val spikeWidth = (0.88f + (lvl - 1) * 0.012f).coerceAtMost(1.12f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.35f, 1.85f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 7 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.05f, width = 2.6f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.85f, width = 3.2f))
                        collectibles.add(CollectibleSpawn(baseX + 2.4f, 2.55f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(EnemySpawn(x = (midX + 2.3f).coerceAtMost(routeEnd - 1.5f), patrolRange = 1.9f))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.68f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.4f - (lvl / 12f) * 0.5f).coerceAtLeast(2.7f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.2f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (1.8f + (lvl * 0.06f)).coerceAtMost(2.8f)
                        enemies.add(EnemySpawn(x = midX + 0.8f, patrolRange = patrol))
                        enemiesPlaced++
                    }
                }
            }
        }

        // Fill remaining Daanavs safely on non-pit segments for higher levels
        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.92f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.6f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(EnemySpawn(x = candX, patrolRange = 2.1f))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            // Level 20 Finale: High side ledges + Laddoos + 9 ft Boss KIRMADA (500 HP, 50 HP yellow laser)!
            val arenaStart = lengthX - 18.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            enemies.add(
                EnemySpawn(
                    x = lengthX - 7.5f,
                    patrolRange = 4.6f,
                    isBoss = true,
                    name = "KIRMADA",
                    hp = KIRMADA_MAX_HP
                )
            )
        }

        val daanavCount = enemies.count { !it.isBoss }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Defeat Kirmada (500 HP)!"
        } else {
            "${lengthX.toInt()}m Run • Defeat $daanavCount Daanavs"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "KIRMADA — FIRST BOSS" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }

    fun level(number: Int): AdventureLevelDef =
        levels.firstOrNull { it.levelNumber == number } ?: levels.first()
}

/**
 * Stage 2: "Chhota Bheem aur Krishna patliputra city of dead" (20 Progressive Levels)
 * Longer haunted Pataliputra ruins route (50m -> 164m), stormy/crimson arenas,
 * denser pit ravines, spikes, Daanav squads, and Level 20 Boss KIRMADA (150 HP)!
 */
object PatliputraStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "HAUNTED OUTSKIRTS", "ASHOKA ROAD", "CURSED RUINS", "BONE ARCHWAY", "SHADOW BAZAAR",
        "CRYPT GATES", "SULPHUR RIDGE", "ANCIENT MOAT", "PHANTOM BRIDGE", "OBSIDIAN WATCH",
        "CATACOMB STEPS", "GARGOYLE PASS", "FORBIDDEN TEMPLE", "CRIMSON CITADEL", "TOMB OF KINGS",
        "GHOSTLY RAMPART", "ETERNAL ECLIPSE", "DEAD CITY WALL", "THRONE OF DOOM", "PATALIPUTRA CITADEL"
    )

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        // Expanded Patliputra route: Lvl 1 = 96m -> Lvl 20 = 257.5m!
        val lengthX = 96f + (lvl - 1) * 8.5f
        val arena = ArenaId.PATLIPUTRA

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.5f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 15 else (6 + (lvl - 1)).coerceIn(6, 25)
        val pitWidth = (2.25f + (lvl - 1) * 0.048f).coerceAtMost(3.15f)
        val spikeWidth = (0.92f + (lvl - 1) * 0.012f).coerceAtMost(1.16f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 1) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 6 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.90f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.60f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(
                            EnemySpawn(
                                x = (midX + 2.3f).coerceAtMost(routeEnd - 1.5f),
                                patrolRange = 2.1f,
                                name = "ZOMBIE",
                                hp = ZOMBIE_MAX_HP,
                                enemyKind = EnemyKind.ZOMBIE
                            )
                        )
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.72f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.3f - (lvl / 12f) * 0.5f).coerceAtLeast(2.6f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.0f + (lvl * 0.06f)).coerceAtMost(3.0f)
                        enemies.add(
                            EnemySpawn(
                                x = midX + 0.8f,
                                patrolRange = patrol,
                                name = "ZOMBIE",
                                hp = ZOMBIE_MAX_HP,
                                enemyKind = EnemyKind.ZOMBIE
                            )
                        )
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(
                    EnemySpawn(
                        x = candX,
                        patrolRange = 2.3f,
                        name = "ZOMBIE",
                        hp = ZOMBIE_MAX_HP,
                        enemyKind = EnemyKind.ZOMBIE
                    )
                )
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            enemies.add(
                EnemySpawn(
                    x = lengthX - 7.5f,
                    patrolRange = 4.8f,
                    isBoss = true,
                    name = "KIRMADA (SOUL)",
                    hp = KIRMADA_SOUL_MAX_HP,
                    enemyKind = EnemyKind.KIRMADA_SOUL
                )
            )
        }

        val zombieCount = enemies.count { !it.isBoss }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Defeat Kirmada (Soul) (500 HP)!"
        } else {
            "${lengthX.toInt()}m Run • Defeat $zombieCount Zombies"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "KIRMADA (SOUL) — PATALIPUTRA BOSS" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 3: "Chhota Bheem Vs Aliens" (20 Progressive Levels)
 * Longer sunlit & twilight sci-fi battlefield (54m -> 177.5m) with Blue, Red & Green
 * gun-wielding Aliens (25 HP, 12 HP Blaster shot, 4.0 ft & 3.5 ft heights),
 * plus Level 20 Boss Arena Finale ready for the Alien Boss character!
 */
object AliensStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "CRICKET FIELD", "UFO LANDING", "ORBITAL OUTPOST", "LASER MEADOW", "SAUCER TRAIL",
        "PLASMA RIDGE", "STARLIGHT BRIDGE", "BLASTER BAZAAR", "NEBULA PASS", "METEOR CANYON",
        "WARP VALLEY", "ION FORTRESS", "HYPER ARCHWAY", "ALIEN BARRACKS", "COSMIC STEPS",
        "GALAXY RAMPART", "ECLIPSE CRATER", "STARSHIP DECK", "MOTHERSHIP GATE", "ALIEN MOTHERSHIP"
    )

    private fun spawnAlien(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val kind = when (slotIndex % 3) {
            0 -> EnemyKind.ALIEN_BLUE
            1 -> EnemyKind.ALIEN_RED
            else -> EnemyKind.ALIEN_GREEN
        }
        val name = when (kind) {
            EnemyKind.ALIEN_BLUE -> "BLUE ALIEN"
            EnemyKind.ALIEN_RED -> "RED ALIEN"
            else -> "GREEN ALIEN"
        }
        // Mix 4.0 ft and 3.5 ft heights cleanly across the Alien squads
        val scale = if (slotIndex % 2 == 0) ALIEN_BODY_SCALE_TALL else ALIEN_BODY_SCALE_SHORT
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = name,
            hp = ALIEN_MAX_HP,
            enemyKind = kind,
            bodyScaleOverride = scale
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        // Expanded Aliens route: Lvl 1 = 102m -> Lvl 20 = 273m
        val lengthX = 102f + (lvl - 1) * 9.0f
        val arena = ArenaId.DHOLAKPUR

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.5f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 16 else (6 + (lvl - 1)).coerceIn(6, 26)
        val pitWidth = (2.25f + (lvl - 1) * 0.05f).coerceAtMost(3.2f)
        val spikeWidth = (0.92f + (lvl - 1) * 0.012f).coerceAtMost(1.18f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 2) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 6 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.90f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.60f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnAlien((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.2f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.72f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.3f - (lvl / 12f) * 0.5f).coerceAtLeast(2.6f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnAlien(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnAlien(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            enemies.add(
                EnemySpawn(
                    x = lengthX - 7.5f,
                    patrolRange = 4.8f,
                    isBoss = true,
                    name = "KYTO",
                    hp = KYTO_MAX_HP,
                    enemyKind = EnemyKind.KYTO
                )
            )
        }

        val alienCount = enemies.count { !it.isBoss }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Defeat Kyto (500 HP)!"
        } else {
            "${lengthX.toInt()}m Run • Defeat $alienCount Aliens"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "KYTO — ALIEN COMMANDER" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 4: "Chhota Bheem Journey to Petra" (20 Progressive Levels)
 * Desert canyon & ancient Petra ruins route (58m -> 191m), tougher pit ravines,
 * spikes, sword-wielding Petra's Soldier squads (20 HP, 10 HP Sword dmg),
 * plus Level 20 Boss Arena ready for Petra's Boss character!
 */
object PetraStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "SUNBAKED DUNES", "SIQ CANYON", "CARAVAN TRAIL", "SANDSTONE ARCH", "OASIS WATCH",
        "MIRAGE PASS", "RED ROCK RIDGE", "ANCIENT TREASURY", "DESERT BAZAAR", "SCORPION GORGE",
        "SOLDIER OUTPOST", "PILLAR TERRACE", "SUNKEN TEMPLE", "CRIMSON RAVINE", "TOMB STAIRWAY",
        "WARRIOR CITADEL", "ECLIPSE CANYON", "ROYAL SANCTUM", "GUARDIAN HALL", "PETRA'S THRONE"
    )

    private fun spawnPetraSoldier(x: Float, patrolRange: Float): EnemySpawn = EnemySpawn(
        x = x,
        patrolRange = patrolRange,
        name = "PETRA'S SOLDIER",
        hp = PETRA_SOLDIER_MAX_HP,
        enemyKind = EnemyKind.PETRA_SOLDIER
    )

    private fun spawnBazir(x: Float, patrolRange: Float): EnemySpawn = EnemySpawn(
        x = x,
        patrolRange = patrolRange,
        name = "BAZIR (PETRA)",
        hp = BAZIR_MAX_HP,
        enemyKind = EnemyKind.BAZIR
    )

    private fun spawnPetraEnemy(x: Float, patrolRange: Float, slotIndex: Int, lvl: Int): EnemySpawn =
        if ((slotIndex % 3 == 1) || (lvl >= 12 && slotIndex % 2 == 1)) {
            spawnBazir(x, patrolRange)
        } else {
            spawnPetraSoldier(x, patrolRange)
        }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        // Expanded Petra route: Lvl 1 = 108m -> Lvl 20 = 288.5m!
        val lengthX = 108f + (lvl - 1) * 9.5f
        val arena = ArenaId.PETRA

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.4f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 16 else (7 + (lvl - 1)).coerceIn(7, 26)
        val pitWidth = (2.30f + (lvl - 1) * 0.05f).coerceAtMost(3.25f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 3) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnPetraEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.3f, enemiesPlaced, lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnPetraEnemy(midX + 0.8f, patrol, enemiesPlaced, lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnPetraEnemy(candX, 2.4f, enemiesPlaced, lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            enemies.add(
                EnemySpawn(
                    x = lengthX - 7.5f,
                    patrolRange = 4.8f,
                    isBoss = true,
                    name = "KALA HATH",
                    hp = KALA_HATH_MAX_HP,
                    enemyKind = EnemyKind.KALA_HATH
                )
            )
        }

        val soldierCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.PETRA_SOLDIER }
        val bazirCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.BAZIR }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Defeat Kala Hath (500 HP)!"
        } else if (bazirCount > 0) {
            "${lengthX.toInt()}m Run • $soldierCount Soldiers & $bazirCount Bazir"
        } else {
            "${lengthX.toInt()}m Run • Defeat $soldierCount Petra's Soldiers"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "PETRA BOSS ARENA" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 5: "Chhota Bheem aur Krishna in Mayanagari" (20 Progressive Levels)
 * Features haunted Mayanagari ruins, Zombies & Daanavs, and Level 20 Dual Bosses:
 * MAYANDRI (200 HP, purple magic orbs & Black Panther transformation) AND KIRMADA (150 HP)!
 */
object MayanagariStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "MAYANAGARI GATES", "JUNGLE TEMPLE", "RUINED COURTYARD", "STONE ALTAR", "MYSTIC PALACE",
        "SERPENT RAVINE", "OBSIDIAN STAIRS", "SHADOW THRONE", "GOLDEN PYRAMID", "WHISPERING WOODS",
        "DARK CORRIDOR", "ANCIENT VAULT", "CURSED CHAMBER", "BLOODSTONE RIDGE", "PHANTOM HALL",
        "ECLIPSE TERRACE", "ROYAL SANCTUM", "DEMON FORTRESS", "SORCERESS LAIR", "MAYANAGARI FINALE"
    )

    private fun spawnMayanagariEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val isZombie = (slotIndex % 2 == 0)
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = if (isZombie) "ZOMBIE" else "DAANAV",
            hp = if (isZombie) ZOMBIE_MAX_HP else DAANAV_MAX_HP,
            enemyKind = if (isZombie) EnemyKind.ZOMBIE else EnemyKind.DAANAV
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 114f + (lvl - 1) * 10.0f
        val arena = ArenaId.MAYANAGARI

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 17 else (7 + (lvl - 1)).coerceIn(7, 27)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 4) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnMayanagariEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.3f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnMayanagariEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnMayanagariEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Dual Bosses: Mayandri (500 HP) AND Kirmada (500 HP)!
            enemies.add(
                EnemySpawn(
                    x = lengthX - 8.5f,
                    patrolRange = 3.8f,
                    isBoss = true,
                    name = "MAYANDRI",
                    hp = MAYANDRI_MAX_HP,
                    enemyKind = EnemyKind.MAYANDRI
                )
            )
            enemies.add(
                EnemySpawn(
                    x = lengthX - 5.2f,
                    patrolRange = 3.8f,
                    isBoss = true,
                    name = "KIRMADA",
                    hp = KIRMADA_MAX_HP,
                    enemyKind = EnemyKind.KIRMADA
                )
            )
        }

        val enemyCount = enemies.count { !it.isBoss }
        val subtitle = if (isBoss) {
            "DUAL BOSSES • Mayandri (500 HP) & Kirmada (500 HP)!"
        } else {
            "${lengthX.toInt()}m Run • Defeat $enemyCount Zombies & Daanavs"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "MAYANAGARI DUAL BOSS ARENA" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 6: "Chhota Bheem Master Of Shaolin" (20 Progressive Levels)
 * Features Kaifu's Soldiers (5 ft, 30 HP, 17 dmg, unarmed fist & kick) and
 * Masked Soldiers (5 ft, 30 HP, 17 dmg, Bhala spear polearm), plus a Level 20 Boss Arena placeholder.
 */
object ShaolinStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "SHAOLIN GATES", "BAMBOO COURTYARD", "DRAGON STAIRS", "LOTUS PAVILION", "MONASTERY WALL",
        "MISTY PAGODA", "IRON BELL TOWER", "CRIMSON BRIDGE", "MASTER HALL", "TIGER TERRACE",
        "LANTERN PATH", "RED ARCHWAY", "TRAINING YARD", "STONE LION GATE", "CLOUD TEMPLE",
        "WARRIOR SANCTUM", "SCROLL VAULT", "EMPEROR STEPS", "FORBIDDEN KEEP", "SHAOLIN BOSS ARENA"
    )

    private fun spawnShaolinEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val isMasked = (slotIndex % 2 == 1)
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = if (isMasked) "MASKED SOLDIER" else "KAIFU'S SOLDIER",
            hp = if (isMasked) MASKED_SOLDIER_MAX_HP else KAIFU_SOLDIER_MAX_HP,
            enemyKind = if (isMasked) EnemyKind.MASKED_SOLDIER else EnemyKind.KAIFU_SOLDIER
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 120f + (lvl - 1) * 10.5f
        val arena = ArenaId.SHAOLIN

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 18 else (8 + (lvl - 1)).coerceIn(8, 28)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 5) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnShaolinEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.3f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnShaolinEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnShaolinEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Stage 6 Boss: KAIFU (6 ft, 500 HP, 25 HP dmg, Martial Arts Ninja Punch & Kick!)
            enemies.add(
                EnemySpawn(
                    x = lengthX - 6.8f,
                    patrolRange = 4.2f,
                    isBoss = true,
                    name = "KAIFU",
                    hp = KAIFU_MAX_HP,
                    enemyKind = EnemyKind.KAIFU
                )
            )
        }

        val commonCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.KAIFU_SOLDIER }
        val maskedCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.MASKED_SOLDIER }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Kaifu (500 HP • Martial Arts Ninja)"
        } else {
            "${lengthX.toInt()}m Run • $commonCount Kaifu's & $maskedCount Masked Soldiers"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "KAIFU'S SHAOLIN ARENA" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * 20-level progressive Stage 7: "Chhota Bheem Dholakpur to Kathmandu".
 * Himalayan Nepal mountain path featuring 5 ft unarmed Leopards and sickle-wielding Chef Leopards.
 * Level 20 includes a 500 HP Kathmandu Boss placeholder ready to swap when the boss sprite arrives.
 */
object KathmanduStageCatalog {

    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY + peakExtraY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "KATHMANDU GATEWAY", "HIMALAYAN PASS", "STUPA STEPS", "PRAYER BRIDGE", "SNOW RIDGE",
        "PAGODA SQUARE", "YAK TRAIL", "CLOUD VALLEY", "MOUNTAIN SHRINE", "DURBAR COURTYARD",
        "ICE CLIFFS", "TEMPLE BELLS", "FLAG TERRACE", "LEOPARD LAIR", "HIGH MONASTERY",
        "ALPINE FOREST", "MISTY OVERLOOK", "GOLDEN SPIRE", "SUMMIT PATH", "KATHMANDU BOSS ARENA"
    )

    private fun spawnKathmanduEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val isChef = (slotIndex % 2 == 1)
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = if (isChef) "CHEF LEOPARD" else "LEOPARD",
            hp = if (isChef) CHEF_LEOPARD_MAX_HP else LEOPARD_MAX_HP,
            enemyKind = if (isChef) EnemyKind.CHEF_LEOPARD else EnemyKind.LEOPARD
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 126f + (lvl - 1) * 10.5f
        val arena = ArenaId.KATHMANDU

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 18 else (9 + (lvl - 1)).coerceIn(9, 28)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 6) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnKathmanduEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.4f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnKathmanduEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnKathmanduEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Stage 7 Boss: AGNAMAAN (6.5 ft, 500 HP, 50 HP dmg, fights with ferocious claws!)
            enemies.add(
                EnemySpawn(
                    x = lengthX - 6.8f,
                    patrolRange = 4.2f,
                    isBoss = true,
                    name = "AGNAMAAN",
                    hp = AGNAMAAN_MAX_HP,
                    enemyKind = EnemyKind.AGNAMAAN
                )
            )
        }

        val leopardCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.LEOPARD }
        val chefCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.CHEF_LEOPARD }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Agnamaan (500 HP • Claw King)"
        } else {
            "${lengthX.toInt()}m Run • $leopardCount Leopards & $chefCount Chef Leopards"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "AGNAMAAN'S LAIR" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 8: "Chhota Bheem aur Hanuman" — Snowy & grassy Himalayan meadows!
 * Common villains: 3 ft Makkhichoos (100 HP, 20 dmg double-headed battle axe) and
 * 5 ft Bad Witch (100 HP, 20 dmg golden cobra magic staff).
 */
object HanumanStageCatalog {
    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "SNOWY MEADOW", "FROSTED TRAIL", "EMERALD GLACIER", "PINE RIDGE", "WITCH'S CROSSING",
        "CRYSTAL BROOK", "MOSSY SNOWFIELD", "AXE OUTPOST", "MISTY ALPINE", "COBRA HOLLOW",
        "ICEGRASS PASS", "SUNLIT DRIFT", "TEMPLE STEPS", "FROZEN GARDEN", "STORM GROVE",
        "SACRED LEDGE", "SNOWBLOSSOM WAY", "EMERALD PEAK", "SORCERESS GATE", "HANUMAN BOSS ARENA"
    )

    private fun spawnHanumanEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val isWitch = (slotIndex % 2 == 1)
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = if (isWitch) "BAD WITCH" else "MAKKHICHOOS",
            hp = if (isWitch) BAD_WITCH_MAX_HP else MAKKHICHOOS_MAX_HP,
            enemyKind = if (isWitch) EnemyKind.BAD_WITCH else EnemyKind.MAKKHICHOOS
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 128f + (lvl - 1) * 10.5f
        val arena = ArenaId.HANUMAN

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 18 else (9 + (lvl - 1)).coerceIn(9, 28)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 7) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnHanumanEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.4f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnHanumanEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnHanumanEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Level 20 Finale: 8 ft Six-Armed Boss ICE DEVIL (500 HP, 50 dmg, 6 glowing weapons!)
            enemies.add(
                EnemySpawn(
                    x = lengthX - 6.8f,
                    patrolRange = 4.2f,
                    isBoss = true,
                    name = "ICE DEVIL",
                    hp = ICE_DEVIL_MAX_HP,
                    enemyKind = EnemyKind.ICE_DEVIL
                )
            )
        }

        val makkhiCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.MAKKHICHOOS }
        val witchCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.BAD_WITCH }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Ice Devil (8 ft • 500 HP • 6 Weapons)"
        } else {
            "${lengthX.toInt()}m Run • $makkhiCount Makkhichoos & $witchCount Bad Witches"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "ICE DEVIL'S CITADEL" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 9: "Chhota Bheem and Curse of Damyan" — Golden desert city with golden houses & tall minaret palace!
 * Common villains: 5 ft Kaal Sainik (100 HP, 20 dmg cobra staff) and 5 ft Skandi (red turban, 100 HP, 20 dmg cobra staff).
 */
object DamyanStageCatalog {
    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "GOLDEN DUNES", "MINARET GATE", "SANDSTONE LANE", "SERPENT BAZAAR", "SKANDI'S WATCH",
        "SUNLIT COURTYARD", "GILDED ARCHWAY", "MIRAGE BRIDGE", "PALACE STEPS", "CURSED ALLEY",
        "TURBAN PASS", "AMBER TERRACE", "COBRA PILLARS", "ROYAL MARKET", "GOLDEN SPIRE",
        "DESERT RAMPART", "DUSK CITADEL", "INNER SANCTUM", "SORCERER HALL", "DAMYAN BOSS ARENA"
    )

    private fun spawnDamyanEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn {
        val isSkandi = (slotIndex % 2 == 1)
        return EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = if (isSkandi) "SKANDI" else "KAAL SAINIK",
            hp = if (isSkandi) SKANDI_MAX_HP else KAAL_SAINIK_MAX_HP,
            enemyKind = if (isSkandi) EnemyKind.SKANDI else EnemyKind.KAAL_SAINIK
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 130f + (lvl - 1) * 10.5f
        val arena = ArenaId.DAMYAN

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 18 else (9 + (lvl - 1)).coerceIn(9, 28)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 8) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnDamyanEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.4f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnDamyanEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnDamyanEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Level 20 Finale: 9 ft Serpent Sorcerer Boss DAMYAN (500 HP, 50 dmg green laser beam!)
            enemies.add(
                EnemySpawn(
                    x = lengthX - 6.8f,
                    patrolRange = 4.2f,
                    isBoss = true,
                    name = "DAMYAN",
                    hp = DAMYAN_MAX_HP,
                    enemyKind = EnemyKind.DAMYAN
                )
            )
        }

        val sainikCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.KAAL_SAINIK }
        val skandiCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.SKANDI }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Damyan (9 ft • 500 HP • Green Laser)"
        } else {
            "${lengthX.toInt()}m Run • $sainikCount Kaal Sainik & $skandiCount Skandi"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "CURSED MINARET PALACE" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

/**
 * Stage 10: "Chhota Bheem aur Krishna Rise of Kirmada" — Red sunset over Dholakpur Village!
 * Common villains: Danav (6 ft, 100 HP, 20 dmg), Zombie (5.5 ft, 100 HP, 20 dmg), and
 * Vambire Ghost (5 ft, 100 HP, 20 dmg serrated halberd soldier).
 */
object RiseOfKirmadaStageCatalog {
    private fun coinArc(startX: Float, baseY: Float, peakExtraY: Float, count: Int, spacing: Float): List<CollectibleSpawn> {
        if (count <= 1) return listOf(CollectibleSpawn(startX, baseY, CollectibleKind.COIN))
        return List(count) { i ->
            val t = i.toFloat() / (count - 1).toFloat()
            val arc = 4f * t * (1f - t)
            CollectibleSpawn(
                x = startX + i * spacing,
                y = baseY + peakExtraY * arc,
                kind = CollectibleKind.COIN
            )
        }
    }

    private fun coinLine(startX: Float, y: Float, count: Int, spacing: Float = 1.05f): List<CollectibleSpawn> =
        List(count) { i -> CollectibleSpawn(startX + i * spacing, y, CollectibleKind.COIN) }

    private val levelTitles = listOf(
        "CRIMSON SUNSET", "DHOLAKPUR GATE", "BLOOD SKY LANE", "DAANAV AMBUSH", "UNDEAD MARCH",
        "HALBERD WATCH", "EMBERS TRAIL", "DUSK COURTYARD", "BANYAN SHADOW", "VAMBIRE PASS",
        "FIERY BRIDGE", "ZOMBIE OUTPOST", "SCARLET RIDGE", "VILLAGE SQUARE", "CRESCENT HELMS",
        "TWILIGHT FORT", "RED HORIZON", "DARK GARRISON", "SUNSET CITADEL", "RISE OF KIRMADA"
    )

    private fun spawnRiseEnemy(x: Float, patrolRange: Float, slotIndex: Int): EnemySpawn = when (slotIndex % 3) {
        0 -> EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = "VAMBIRE GHOST",
            hp = VAMBIRE_GHOST_MAX_HP,
            enemyKind = EnemyKind.VAMBIRE_GHOST
        )
        1 -> EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = "DAANAV",
            hp = DAANAV_MAX_HP,
            enemyKind = EnemyKind.DAANAV
        )
        else -> EnemySpawn(
            x = x,
            patrolRange = patrolRange,
            name = "ZOMBIE",
            hp = ZOMBIE_MAX_HP,
            enemyKind = EnemyKind.ZOMBIE
        )
    }

    private fun buildProgressiveLevel(lvl: Int): AdventureLevelDef {
        val isBoss = (lvl == 20)
        val lengthX = 132f + (lvl - 1) * 10.5f
        val arena = ArenaId.RISE_KIRMADA

        val platforms = ArrayList<PlatformDef>()
        val pits = ArrayList<PitGap>()
        val spikes = ArrayList<SpikeTrap>()
        val enemies = ArrayList<EnemySpawn>()
        val collectibles = ArrayList<CollectibleSpawn>()

        val routeEnd = if (isBoss) lengthX - 22f else lengthX - 6.0f
        val chunkCount = ((routeEnd - 6.0f) / 7.2f).toInt().coerceAtLeast(4)
        val chunkSpan = (routeEnd - 6.0f) / chunkCount

        val maxPits = (2 + (lvl - 1) / 2).coerceAtMost(14)
        val maxSpikes = (2 + (lvl - 1) / 2).coerceAtMost(16)
        val targetEnemies = if (isBoss) 18 else (9 + (lvl - 1)).coerceIn(9, 28)
        val pitWidth = (2.35f + (lvl - 1) * 0.05f).coerceAtMost(3.3f)
        val spikeWidth = (0.95f + (lvl - 1) * 0.012f).coerceAtMost(1.22f)

        var pitsPlaced = 0
        var spikesPlaced = 0
        var enemiesPlaced = 0

        for (i in 0 until chunkCount) {
            val baseX = 6.0f + i * chunkSpan
            val midX = baseX + chunkSpan * 0.5f

            val mod = (i + lvl + 9) % 4
            when {
                mod == 1 && pitsPlaced < maxPits && i > 0 && i < chunkCount - 1 -> {
                    val pStart = midX - pitWidth * 0.5f
                    val pEnd = pStart + pitWidth
                    pits.add(PitGap(pStart, pEnd))
                    pitsPlaced++
                    collectibles.addAll(coinArc(pStart - 0.5f, 1.38f, 1.9f, 5, (pitWidth + 1.0f) / 4f))
                    if (lvl >= 5 && pitsPlaced % 2 == 0) {
                        platforms.add(PlatformDef(x = pStart - 0.2f, y = 2.08f, width = 2.5f))
                    }
                }
                mod == 2 && spikesPlaced < maxSpikes && i > 0 -> {
                    spikes.add(SpikeTrap(x = midX - spikeWidth * 0.5f, width = spikeWidth))
                    spikesPlaced++
                    if (i % 2 == 0) {
                        platforms.add(PlatformDef(x = baseX + 0.8f, y = 1.92f, width = 3.1f))
                        collectibles.add(CollectibleSpawn(baseX + 2.35f, 2.62f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        enemies.add(spawnRiseEnemy((midX + 2.3f).coerceAtMost(routeEnd - 1.5f), 2.4f, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
                else -> {
                    val platY = 1.74f + ((i + lvl) % 3) * 0.26f
                    val platW = (3.25f - (lvl / 12f) * 0.5f).coerceAtLeast(2.55f)
                    platforms.add(PlatformDef(x = baseX + 0.9f, y = platY, width = platW))
                    if (i % 2 == 0) {
                        collectibles.addAll(coinLine(baseX + 1.15f, platY + 0.72f, 4, 0.82f))
                    } else {
                        collectibles.add(CollectibleSpawn(baseX + 0.9f + platW * 0.5f, platY + 0.78f, CollectibleKind.LADDOO))
                    }
                    if (enemiesPlaced < targetEnemies) {
                        val patrol = (2.1f + (lvl * 0.06f)).coerceAtMost(3.2f)
                        enemies.add(spawnRiseEnemy(midX + 0.8f, patrol, enemiesPlaced + lvl))
                        enemiesPlaced++
                    }
                }
            }
        }

        var fillIdx = 0
        while (enemiesPlaced < targetEnemies && fillIdx < chunkCount) {
            val candX = 9.0f + fillIdx * (chunkSpan * 0.90f)
            val safeFromPit = pits.none { candX in (it.startX - 1.2f)..(it.endX + 1.2f) }
            val safeFromOther = enemies.none { kotlin.math.abs(candX - it.x) < 2.5f }
            if (candX < routeEnd - 1.5f && safeFromPit && safeFromOther) {
                enemies.add(spawnRiseEnemy(candX, 2.4f, enemiesPlaced + lvl))
                enemiesPlaced++
            }
            fillIdx++
        }

        if (collectibles.count { it.kind == CollectibleKind.LADDOO } < 2) {
            collectibles.add(CollectibleSpawn(lengthX * 0.35f, 0.82f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX * 0.72f, 0.82f, CollectibleKind.LADDOO))
        }

        if (isBoss) {
            val arenaStart = lengthX - 19.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(arenaStart + 7.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 10.5f, 0.90f, CollectibleKind.LADDOO))
            collectibles.addAll(coinArc(arenaStart + 5.6f, 2.85f, 1.25f, 5, 1.15f))
            // Level 20 Finale: 9 ft Winged Demon Boss KIRMADA (VAMPIRE) (500 HP, 50 dmg!)
            enemies.add(
                EnemySpawn(
                    x = lengthX - 6.8f,
                    patrolRange = 4.2f,
                    isBoss = true,
                    name = "KIRMADA (VAMPIRE)",
                    hp = KIRMADA_VAMPIRE_MAX_HP,
                    enemyKind = EnemyKind.KIRMADA_VAMPIRE
                )
            )
        }

        val vambireCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.VAMBIRE_GHOST }
        val daanavCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.DAANAV }
        val zombieCount = enemies.count { !it.isBoss && it.enemyKind == EnemyKind.ZOMBIE }
        val subtitle = if (isBoss) {
            "FINAL BOSS • Kirmada (Vampire) (9 ft • 500 HP • Winged Demon)"
        } else {
            "${lengthX.toInt()}m Run • $daanavCount Danav, $zombieCount Zombie & $vambireCount Vambire Ghost"
        }

        return AdventureLevelDef(
            levelNumber = lvl,
            title = levelTitles.getOrElse(lvl - 1) { "STAGE $lvl" },
            subtitle = subtitle,
            arena = arena,
            lengthX = lengthX,
            isBossLevel = isBoss,
            bossTitle = if (isBoss) "RISE OF KIRMADA ARENA" else "",
            platforms = platforms,
            pits = pits,
            spikes = spikes,
            enemySpawns = enemies,
            collectibles = collectibles
        )
    }

    val levels: List<AdventureLevelDef> = (1..20).map { buildProgressiveLevel(it) }
}

data class StageDef(
    val id: String,
    val number: Int,
    val name: String,
    val posterRes: Int,
    val levels: List<AdventureLevelDef>
)

object AdventureStages {
    val all: List<StageDef> = listOf(
        StageDef(
            id = STAGE_ID_KRISHNA,
            number = 1,
            name = STAGE_NAME_KRISHNA,
            posterRes = com.example.R.drawable.img_stage_krishna,
            levels = KrishnaStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_PATLIPUTRA,
            number = 2,
            name = STAGE_NAME_PATLIPUTRA,
            posterRes = com.example.R.drawable.img_stage_patliputra,
            levels = PatliputraStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_ALIENS,
            number = 3,
            name = STAGE_NAME_ALIENS,
            posterRes = com.example.R.drawable.img_stage_aliens,
            levels = AliensStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_PETRA,
            number = 4,
            name = STAGE_NAME_PETRA,
            posterRes = com.example.R.drawable.img_stage_petra,
            levels = PetraStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_MAYANAGARI,
            number = 5,
            name = STAGE_NAME_MAYANAGARI,
            posterRes = com.example.R.drawable.img_stage_mayanagari,
            levels = MayanagariStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_SHAOLIN,
            number = 6,
            name = STAGE_NAME_SHAOLIN,
            posterRes = com.example.R.drawable.img_stage_shaolin,
            levels = ShaolinStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_KATHMANDU,
            number = 7,
            name = STAGE_NAME_KATHMANDU,
            posterRes = com.example.R.drawable.img_stage_kathmandu,
            levels = KathmanduStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_HANUMAN,
            number = 8,
            name = STAGE_NAME_HANUMAN,
            posterRes = com.example.R.drawable.img_stage_hanuman,
            levels = HanumanStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_DAMYAN,
            number = 9,
            name = STAGE_NAME_DAMYAN,
            posterRes = com.example.R.drawable.img_stage_damyan,
            levels = DamyanStageCatalog.levels
        ),
        StageDef(
            id = STAGE_ID_RISE_KIRMADA,
            number = 10,
            name = STAGE_NAME_RISE_KIRMADA,
            posterRes = com.example.R.drawable.img_stage_rise_kirmada,
            levels = RiseOfKirmadaStageCatalog.levels
        )
    )

    fun byId(stageId: String): StageDef =
        all.firstOrNull { it.id == stageId } ?: all.first()

    fun levelsFor(stageId: String): List<AdventureLevelDef> = byId(stageId).levels

    fun level(stageId: String, number: Int): AdventureLevelDef {
        val list = levelsFor(stageId)
        return list.firstOrNull { it.levelNumber == number } ?: list.first()
    }
}
