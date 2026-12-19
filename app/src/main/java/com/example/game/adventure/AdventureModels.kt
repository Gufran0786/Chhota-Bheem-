package com.example.game.adventure

import com.example.game.model.ArenaId
import com.example.game.model.MoveId

const val STAGE_NAME_KRISHNA = "Chhota Bheem aur Krishna"
const val LADDOO_HEAL_HP = 10f
const val BHEEM_HEIGHT_FEET = 4.0f
const val BHEEM_BODY_SCALE = 0.74f
const val BHEEM_MAX_HP = 200f
const val BHEEM_FIST_DMG = 10f
const val BHEEM_KICK_DMG = 15f
const val DAANAV_HEIGHT_FEET = 6.0f
const val DAANAV_BODY_SCALE = 1.11f
const val DAANAV_STANCE_BODY_FRACTION = 0.803f
const val DAANAV_MAX_HP = 20f
const val DAANAV_WEAPON_DMG = 10f
const val KIRMADA_HEIGHT_FEET = 9.0f
const val KIRMADA_BODY_SCALE = 1.665f
const val KIRMADA_STANCE_BODY_FRACTION = 0.834f
const val KIRMADA_MAX_HP = 150f
const val KIRMADA_WEAPON_DMG = 15f

data class LaserBeamEffect(
    val originX: Float,
    val originY: Float,
    val endX: Float,
    val endY: Float,
    var life: Float,
    val maxLife: Float,
    val facing: Float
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
    val hp: Float = DAANAV_MAX_HP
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
    val name: String = "DAANAV",
    val bodyScale: Float = if (isBoss) 1.32f else DAANAV_BODY_SCALE,
    val stanceBodyFraction: Float = DAANAV_STANCE_BODY_FRACTION,
    var hp: Float = DAANAV_MAX_HP,
    val maxHp: Float = DAANAV_MAX_HP,
    val weaponDamage: Float = DAANAV_WEAPON_DMG,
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
    val stageName: String = STAGE_NAME_KRISHNA,
    val selectedHeroId: String = "bheem",
    val heroName: String = "BHEEM",
    val heroPortraitRes: Int = com.example.R.drawable.sprite_bheem_stance,
    val unlockedHeroIds: Set<String> = setOf("bheem", "ryu"),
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
        // Strictly longer every single level: Lvl 1 = 44m -> Lvl 20 = 139m!
        val lengthX = 44f + (lvl - 1) * 5.0f
        val arena = when {
            isBoss -> ArenaId.CRIMSON
            lvl <= 5 -> if (lvl % 2 == 1) ArenaId.CLIFF else ArenaId.BAMBOO
            lvl <= 10 -> if (lvl % 2 == 1) ArenaId.BAMBOO else ArenaId.STORM
            lvl <= 15 -> if (lvl % 2 == 1) ArenaId.STORM else ArenaId.CLIFF
            else -> if (lvl % 2 == 1) ArenaId.CRIMSON else ArenaId.STORM
        }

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
        val maxPits = (1 + (lvl - 1) / 3).coerceAtMost(8)
        val maxSpikes = (1 + (lvl - 1) / 2).coerceAtMost(9)
        val targetEnemies = if (isBoss) 8 else (2 + ((lvl - 1) * 11) / 18).coerceIn(2, 13)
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
            // Level 20 Finale: High side ledges + Laddoos + 9 ft First Boss KIRMADA (150 HP, 15 HP yellow laser)!
            val arenaStart = lengthX - 18.5f
            platforms.add(PlatformDef(x = arenaStart + 1.5f, y = 2.25f, width = 3.0f))
            platforms.add(PlatformDef(x = lengthX - 6.8f, y = 2.25f, width = 3.0f))
            collectibles.add(CollectibleSpawn(arenaStart + 3.0f, 3.05f, CollectibleKind.LADDOO))
            collectibles.add(CollectibleSpawn(lengthX - 5.3f, 3.05f, CollectibleKind.LADDOO))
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
            "FINAL BOSS • Defeat Kirmada (150 HP)!"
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
