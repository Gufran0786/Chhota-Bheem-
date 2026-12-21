package com.example.game.adventure

import com.example.game.audio.SoundEngine
import com.example.game.data.GamePreferences
import com.example.game.model.FloatingCallout
import com.example.game.model.HeroProfile
import com.example.game.model.InputAction
import com.example.game.model.MoveId
import com.example.game.model.Particle
import com.example.game.model.ParticleKind
import com.example.game.model.PlayableHeroes
import com.example.game.model.ShockwaveRing
import com.example.game.model.WeaponType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * 120Hz fixed-timestep Ninja Arashi-style side-scrolling action-platformer engine
 * for Stage: "Chhota Bheem aur Krishna" (5 Levels).
 *
 * Features:
 * - Bheem (4 ft, 200 HP, Fist = 10 HP, Kick = 15 HP) running, crouching, double-jumping,
 *   dashing/rolling, blocking with curved shield + counter punch, and Shadow Burst!
 * - Hill Climb Racing-style collectible Gold Coins & glowing Laddoos (1 Laddoo = +10 HP)!
 * - 6 ft Daanav enemies (20 HP, Weapon = 10 HP) with patrol AI, polearm attacks,
 *   blocking sparks, and dramatic K.O. launch -> bounce -> stay FLAT down on the ground!
 * - Level 5 Boss Arena Finale (placeholder Boss ready to swap when Boss image arrives).
 */
data class CompanionEntity(
    val heroId: String,
    val name: String,
    val portraitRes: Int,
    val stanceSpriteRes: Int,
    val bodyScale: Float,
    val stanceBodyFraction: Float,
    val fistDamage: Float,
    val kickDamage: Float,
    val usesSpear: Boolean,
    val spriteFacesRight: Boolean,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var grounded: Boolean,
    var facing: Float,
    var move: MoveId,
    var moveTime: Float,
    var attackCooldown: Float,
    var stridePhase: Float = 0f,
    var useKickNext: Boolean = false
)

class AdventureEngine(
    private val prefs: GamePreferences,
    private val sound: SoundEngine,
    private val onHaptic: (heavy: Boolean) -> Unit
) {
    companion object {
        private const val FIXED_DT = 1f / 120f
        private const val GRAVITY = -25.5f
        private const val RUN_SPEED = 5.4f
        private const val JUMP_VEL = 10.6f
        private const val DOUBLE_JUMP_VEL = 9.8f
        private const val DASH_VEL = 11.4f
        private const val COYOTE_TIME = 0.12f
        private const val JUMP_BUFFER_TIME = 0.14f
        private const val PLAYER_PICKUP_RADIUS = 0.96f
    }

    private val rng = Random(System.currentTimeMillis())

    var screen: AdventureScreenState = AdventureScreenState.STAGE_MAP
        private set

    var currentStageId: String = AdventureStages.byId(prefs.selectedStageId).id
        private set

    var currentLevel: AdventureLevelDef = AdventureStages.level(currentStageId, 1)
        private set

    val selectedHero: HeroProfile
        get() {
            val savedId = prefs.selectedHeroId
            val candidate = PlayableHeroes.firstOrNull { it.id == savedId }
            return if (candidate != null && prefs.isHeroUnlocked(candidate.id)) candidate
            else PlayableHeroes.first()
        }

    private fun effectiveMaxHp(hero: HeroProfile): Float =
        hero.maxHp + prefs.getHeroBonusHp(hero.id).toFloat()

    // Player Hero state
    var px: Float = 1.6f
    var py: Float = 0f
    var pvx: Float = 0f
    var pvy: Float = 0f
    var pFacing: Float = 1f
    var pGrounded: Boolean = true
    var pMaxHp: Float = effectiveMaxHp(selectedHero)
    var pHp: Float = pMaxHp
    var pTrailHp: Float = pMaxHp
    var pEnergy: Float = 0f
    var pMove: MoveId = MoveId.IDLE
    var pMoveTime: Float = 0f
    var pMoveDuration: Float = 0.36f
    var pAttackHitIds = HashSet<Int>()
    var pStunTimer: Float = 0f
    var pInvulnTimer: Float = 0f
    var pFlashTimer: Float = 0f
    var pBlockImpactTimer: Float = 0f
    var pBlockCounterTimer: Float = 0f
    var pLandSquashTimer: Float = 0f
    var pCombo: Int = 0
    var pComboResetTimer: Float = 0f
    var pIsKoDown: Boolean = false
    var pKoFallProgress: Float = 0f
    var pKoHasBounced: Boolean = false
    var pHealGlowTimer: Float = 0f
    private var coyoteTimer = 0f
    private var jumpBufferTimer = 0f
    private var jumpsRemaining = 2
    private var lastSafeX = 1.6f
    private var lastSafeY = 0f
    private var spikeCooldown = 0f

    // Level entities & Companion Teammates
    val enemies = ArrayList<AdventureEnemy>(10)
    val companions = ArrayList<CompanionEntity>(6)
    val collectibles = ArrayList<CollectibleEntity>(64)
    val particles = ArrayList<Particle>(140)
    val shockwaves = ArrayList<ShockwaveRing>(18)
    val callouts = ArrayList<FloatingCallout>(20)
    val ambientLeaves = ArrayList<Particle>(26)
    val laserBeams = ArrayList<LaserBeamEffect>(8)
    val purpleOrbs = ArrayList<PurpleOrbProjectile>(8)
    val alienBullets = ArrayList<AlienBulletProjectile>(16)

    // Camera state
    var camX: Float = 5.4f
        private set
    var camY: Float = 1.55f
        private set
    var shakeMag: Float = 0f
        private set
    var shakeOffsetX: Float = 0f
        private set
    var shakeOffsetY: Float = 0f
        private set
    var screenFlashAlpha: Float = 0f
        private set
    var worldTime: Float = 0f
        private set

    // Input controls from UI
    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f
    @Volatile var blockHeld: Boolean = false

    // Progression counters
    private var coinsCollected = 0
    private var levelTotalCoins = 0
    private var laddoosEaten = 0
    private var daanavsDefeated = 0
    private var score = 0
    private var bossArenaLocked = false
    private var bossDefeated = false
    private var accumulator = 0f
    private var hitstopTimer = 0f
    private var hudPublishTimer = 0f
    private var koOverlayDelay = 0f
    private var pFootDustTimer = 0f
    private var barrierCalloutCooldown = 0f
    private var useAltKickNext = false

    var renderTick: Long = 0L
        private set

    private val _hudState = MutableStateFlow(buildSnapshot())
    val hudState: StateFlow<AdventureHudSnapshot> = _hudState.asStateFlow()

    init {
        sound.enabled = prefs.soundEnabled
        seedAmbientLeaves()
        val maxLvl = AdventureStages.levelsFor(currentStageId).size
        loadLevel(prefs.getUnlockedLevelForStage(currentStageId).coerceIn(1, maxLvl), startPlaying = false)
    }

    private fun seedAmbientLeaves() {
        ambientLeaves.clear()
        val particleColor = when (currentStageId) {
            STAGE_ID_PATLIPUTRA -> 0xFFB0E2DC
            STAGE_ID_PETRA -> 0xFFFFDCA0
            STAGE_ID_MAYANAGARI -> 0xFFFF9CE8
            STAGE_ID_SHAOLIN -> 0xFFFFCBD4
            STAGE_ID_KATHMANDU -> 0xFFEAF6FF
            STAGE_ID_HANUMAN -> 0xFFE0FFF2
            STAGE_ID_DAMYAN -> 0xFFFFDF88
            STAGE_ID_RISE_KIRMADA -> 0xFFFFB48A
            else -> 0xFFFFF3CC
        }
        repeat(24) {
            ambientLeaves.add(
                Particle(
                    x = rng.nextFloat() * 18f - 4f,
                    y = rng.nextFloat() * 6.5f + 0.5f,
                    vx = -(0.5f + rng.nextFloat() * 0.7f),
                    vy = -(0.22f + rng.nextFloat() * 0.35f),
                    life = 10f,
                    maxLife = 10f,
                    size = 0.045f + rng.nextFloat() * 0.035f,
                    colorHex = particleColor,
                    kind = ParticleKind.PETAL
                )
            )
        }
    }

    fun startLevel(levelNumber: Int) {
        val maxLvl = AdventureStages.levelsFor(currentStageId).size
        loadLevel(levelNumber.coerceIn(1, maxLvl), startPlaying = true)
    }

    fun restartLevel() {
        loadLevel(currentLevel.levelNumber, startPlaying = true)
    }

    fun startNextLevel() {
        val maxLvl = AdventureStages.levelsFor(currentStageId).size
        val next = (currentLevel.levelNumber + 1).coerceAtMost(maxLvl)
        loadLevel(next, startPlaying = true)
    }

    fun openStageMap() {
        moveInputX = 0f
        moveInputY = 0f
        blockHeld = false
        screen = AdventureScreenState.STAGE_MAP
        publishHud()
    }

    fun openStageSelect() {
        moveInputX = 0f
        moveInputY = 0f
        blockHeld = false
        screen = AdventureScreenState.STAGE_SELECT
        publishHud()
    }

    fun selectStage(stageId: String) {
        val resolved = AdventureStages.byId(stageId)
        currentStageId = resolved.id
        prefs.selectedStageId = resolved.id
        val unlocked = prefs.getUnlockedLevelForStage(resolved.id).coerceIn(1, resolved.levels.size)
        loadLevel(unlocked, startPlaying = false)
        openLevelSelect()
    }

    fun openLevelSelect() {
        moveInputX = 0f
        moveInputY = 0f
        blockHeld = false
        screen = AdventureScreenState.LEVEL_SELECT
        publishHud()
    }

    fun pause() {
        if (screen == AdventureScreenState.PLAYING) {
            screen = AdventureScreenState.PAUSED
            moveInputX = 0f
            moveInputY = 0f
            blockHeld = false
            publishHud()
        }
    }

    fun resume() {
        if (screen == AdventureScreenState.PAUSED) {
            screen = AdventureScreenState.PLAYING
            publishHud()
        }
    }

    fun toggleSound() {
        val next = !prefs.soundEnabled
        prefs.soundEnabled = next
        sound.enabled = next
        publishHud()
    }

    fun toggleHaptics() {
        prefs.hapticsEnabled = !prefs.hapticsEnabled
        publishHud()
    }

    fun buyBurstStart(): Boolean {
        if (prefs.burstStartOwned || prefs.totalCoins < 20) return false
        prefs.totalCoins -= 20
        prefs.burstStartOwned = true
        sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.7f)
        onHaptic(false)
        publishHud()
        return true
    }

    fun buyShieldStart(): Boolean {
        if (prefs.shieldStartOwned || prefs.totalCoins < 30) return false
        prefs.totalCoins -= 30
        prefs.shieldStartOwned = true
        sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.7f)
        onHaptic(false)
        publishHud()
        return true
    }

    fun upgradeHeroHp(heroId: String): Boolean {
        val hero = PlayableHeroes.firstOrNull { it.id == heroId } ?: return false
        if (prefs.totalCoins < 1000) return false
        prefs.totalCoins -= 1000
        prefs.addHeroBonusHp(hero.id, 10)
        if (selectedHero.id == hero.id) {
            val nextMax = effectiveMaxHp(hero)
            pMaxHp = nextMax
            if (screen != AdventureScreenState.PLAYING) {
                pHp = nextMax
                pTrailHp = nextMax
            } else {
                pHp = min(nextMax, pHp + 10f)
                pTrailHp = max(pTrailHp, pHp)
            }
        }
        sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.78f)
        onHaptic(false)
        publishHud()
        return true
    }

    fun unlockOrSelectHero(heroId: String): Boolean {
        val hero = PlayableHeroes.firstOrNull { it.id == heroId } ?: return false
        if (!prefs.isHeroUnlocked(hero.id)) {
            if (prefs.totalCoins < hero.unlockCostCoins) return false
            prefs.totalCoins -= hero.unlockCostCoins
            prefs.unlockHero(hero.id)
            sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.78f)
            onHaptic(false)
        } else {
            sound.play(SoundEngine.Sfx.COIN_PICKUP, 0.48f)
        }
        prefs.selectedHeroId = hero.id
        val nextMax = effectiveMaxHp(hero)
        pMaxHp = nextMax
        if (screen != AdventureScreenState.PLAYING) {
            pHp = nextMax
            pTrailHp = nextMax
        }
        publishHud()
        return true
    }

    fun toggleTeammate(heroId: String): Boolean {
        val hero = PlayableHeroes.firstOrNull { it.id == heroId } ?: return false
        if (hero.id == "bheem" || hero.id == "ryu") return false
        if (!prefs.isHeroUnlocked(hero.id)) {
            if (prefs.totalCoins < hero.unlockCostCoins) return false
            prefs.totalCoins -= hero.unlockCostCoins
            prefs.unlockHero(hero.id)
            sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.78f)
            onHaptic(false)
        } else {
            prefs.toggleTeammate(hero.id)
            sound.play(SoundEngine.Sfx.COIN_PICKUP, 0.48f)
        }
        // Keep Bheem as main controlled hero when assembling teammates!
        prefs.selectedHeroId = "bheem"
        val bheem = PlayableHeroes.first()
        val nextMax = effectiveMaxHp(bheem)
        pMaxHp = nextMax
        if (screen != AdventureScreenState.PLAYING) {
            pHp = nextMax
            pTrailHp = nextMax
        }
        publishHud()
        return true
    }

    fun setAllTeammatesEnabled(enabled: Boolean) {
        if (enabled) {
            val allUnlocked = PlayableHeroes
                .filter { it.id != "bheem" && it.id != "ryu" && prefs.isHeroUnlocked(it.id) }
                .map { it.id }
                .toSet()
            prefs.activeTeammateIds = allUnlocked
            sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.65f)
        } else {
            prefs.activeTeammateIds = emptySet()
            sound.play(SoundEngine.Sfx.COIN_PICKUP, 0.45f)
        }
        publishHud()
    }

    fun refreshFromPreferences() {
        val hero = selectedHero
        val nextMax = effectiveMaxHp(hero)
        pMaxHp = nextMax
        if (screen != AdventureScreenState.PLAYING) {
            pHp = nextMax
            pTrailHp = nextMax
        }
        publishHud()
    }

    private fun loadLevel(levelNumber: Int, startPlaying: Boolean) {
        currentLevel = AdventureStages.level(currentStageId, levelNumber)
        seedAmbientLeaves()
        val hero = selectedHero
        val nextMax = effectiveMaxHp(hero)
        px = 1.6f
        py = 0f
        pvx = 0f
        pvy = 0f
        pFacing = 1f
        pGrounded = true
        pMaxHp = nextMax
        pHp = nextMax
        pTrailHp = nextMax
        val consumeBurst = startPlaying && prefs.burstStartOwned
        val consumeShield = startPlaying && prefs.shieldStartOwned
        if (consumeBurst) prefs.burstStartOwned = false
        if (consumeShield) prefs.shieldStartOwned = false
        pEnergy = if (consumeBurst) 100f else 0f
        pMove = MoveId.IDLE
        pMoveTime = 0f
        pMoveDuration = 0.36f
        pAttackHitIds.clear()
        pStunTimer = 0f
        pInvulnTimer = if (consumeShield) 4.0f else 0f
        pFlashTimer = 0f
        pBlockImpactTimer = 0f
        pBlockCounterTimer = 0f
        pLandSquashTimer = 0f
        pCombo = 0
        pComboResetTimer = 0f
        pIsKoDown = false
        pKoFallProgress = 0f
        pKoHasBounced = false
        pHealGlowTimer = 0f
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        jumpsRemaining = 2
        lastSafeX = 1.6f
        lastSafeY = 0f
        spikeCooldown = 0f
        barrierCalloutCooldown = 0f
        koOverlayDelay = 0f
        bossArenaLocked = false
        bossDefeated = false
        moveInputX = 0f
        moveInputY = 0f
        blockHeld = false
        hitstopTimer = 0f
        shakeMag = 0f
        screenFlashAlpha = 0f

        enemies.clear()
        currentLevel.enemySpawns.forEachIndexed { idx, sp ->
            val kind = sp.enemyKind
            val (bScale, stanceFrac, wDmg) = when (kind) {
                EnemyKind.KYTO -> Triple(KYTO_BODY_SCALE, KYTO_STANCE_BODY_FRACTION, KYTO_GUN_DMG)
                EnemyKind.KIRMADA_SOUL -> Triple(KIRMADA_SOUL_BODY_SCALE, KIRMADA_SOUL_STANCE_BODY_FRACTION, KIRMADA_SOUL_HIT_DMG)
                EnemyKind.KIRMADA -> Triple(KIRMADA_BODY_SCALE, KIRMADA_STANCE_BODY_FRACTION, KIRMADA_WEAPON_DMG)
                EnemyKind.ZOMBIE -> Triple(ZOMBIE_BODY_SCALE, ZOMBIE_STANCE_BODY_FRACTION, ZOMBIE_HIT_DMG)
                EnemyKind.ALIEN_BLUE, EnemyKind.ALIEN_RED, EnemyKind.ALIEN_GREEN ->
                    Triple(sp.bodyScaleOverride ?: ALIEN_BODY_SCALE_TALL, ALIEN_STANCE_BODY_FRACTION, ALIEN_GUN_DMG)
                EnemyKind.PETRA_SOLDIER ->
                    Triple(PETRA_SOLDIER_BODY_SCALE, PETRA_SOLDIER_STANCE_BODY_FRACTION, PETRA_SOLDIER_SWORD_DMG)
                EnemyKind.BAZIR ->
                    Triple(BAZIR_BODY_SCALE, BAZIR_STANCE_BODY_FRACTION, BAZIR_HIT_DMG)
                EnemyKind.KALA_HATH ->
                    Triple(KALA_HATH_BODY_SCALE, KALA_HATH_STANCE_BODY_FRACTION, KALA_HATH_HIT_DMG)
                EnemyKind.MAYANDRI ->
                    Triple(MAYANDRI_BODY_SCALE, MAYANDRI_STANCE_BODY_FRACTION, MAYANDRI_HIT_DMG)
                EnemyKind.BLACK_PANTHER ->
                    Triple(BLACK_PANTHER_BODY_SCALE, 1.0f, BLACK_PANTHER_HIT_DMG)
                EnemyKind.KAIFU_SOLDIER ->
                    Triple(KAIFU_SOLDIER_BODY_SCALE, KAIFU_SOLDIER_STANCE_BODY_FRACTION, KAIFU_SOLDIER_HIT_DMG)
                EnemyKind.MASKED_SOLDIER ->
                    Triple(sp.bodyScaleOverride ?: MASKED_SOLDIER_BODY_SCALE, MASKED_SOLDIER_STANCE_BODY_FRACTION, MASKED_SOLDIER_HIT_DMG)
                EnemyKind.KAIFU ->
                    Triple(KAIFU_BODY_SCALE, KAIFU_STANCE_BODY_FRACTION, KAIFU_HIT_DMG)
                EnemyKind.LEOPARD ->
                    Triple(sp.bodyScaleOverride ?: LEOPARD_BODY_SCALE, LEOPARD_STANCE_BODY_FRACTION, if (sp.isBoss) KATHMANDU_BOSS_HIT_DMG else LEOPARD_HIT_DMG)
                EnemyKind.CHEF_LEOPARD ->
                    Triple(sp.bodyScaleOverride ?: CHEF_LEOPARD_BODY_SCALE, CHEF_LEOPARD_STANCE_BODY_FRACTION, if (sp.isBoss) KATHMANDU_BOSS_HIT_DMG else CHEF_LEOPARD_HIT_DMG)
                EnemyKind.AGNAMAAN ->
                    Triple(sp.bodyScaleOverride ?: AGNAMAAN_BODY_SCALE, AGNAMAAN_STANCE_BODY_FRACTION, AGNAMAAN_HIT_DMG)
                EnemyKind.MAKKHICHOOS ->
                    Triple(sp.bodyScaleOverride ?: MAKKHICHOOS_BODY_SCALE, MAKKHICHOOS_STANCE_BODY_FRACTION, if (sp.isBoss) HANUMAN_BOSS_HIT_DMG else MAKKHICHOOS_HIT_DMG)
                EnemyKind.BAD_WITCH ->
                    Triple(sp.bodyScaleOverride ?: BAD_WITCH_BODY_SCALE, BAD_WITCH_STANCE_BODY_FRACTION, if (sp.isBoss) HANUMAN_BOSS_HIT_DMG else BAD_WITCH_HIT_DMG)
                EnemyKind.ICE_DEVIL ->
                    Triple(sp.bodyScaleOverride ?: ICE_DEVIL_BODY_SCALE, ICE_DEVIL_STANCE_BODY_FRACTION, ICE_DEVIL_HIT_DMG)
                EnemyKind.KAAL_SAINIK ->
                    Triple(sp.bodyScaleOverride ?: KAAL_SAINIK_BODY_SCALE, KAAL_SAINIK_STANCE_BODY_FRACTION, if (sp.isBoss) DAMYAN_BOSS_HIT_DMG else KAAL_SAINIK_HIT_DMG)
                EnemyKind.SKANDI ->
                    Triple(sp.bodyScaleOverride ?: SKANDI_BODY_SCALE, SKANDI_STANCE_BODY_FRACTION, if (sp.isBoss) DAMYAN_BOSS_HIT_DMG else SKANDI_HIT_DMG)
                EnemyKind.DAMYAN ->
                    Triple(sp.bodyScaleOverride ?: DAMYAN_BODY_SCALE, DAMYAN_STANCE_BODY_FRACTION, DAMYAN_LASER_DMG)
                EnemyKind.VAMBIRE_GHOST ->
                    Triple(sp.bodyScaleOverride ?: VAMBIRE_GHOST_BODY_SCALE, VAMBIRE_GHOST_STANCE_BODY_FRACTION, if (sp.isBoss) RISE_KIRMADA_BOSS_HIT_DMG else VAMBIRE_GHOST_HIT_DMG)
                EnemyKind.KIRMADA_VAMPIRE ->
                    Triple(sp.bodyScaleOverride ?: KIRMADA_VAMPIRE_BODY_SCALE, KIRMADA_VAMPIRE_STANCE_BODY_FRACTION, KIRMADA_VAMPIRE_HIT_DMG)
                EnemyKind.DAANAV -> Triple(DAANAV_BODY_SCALE, DAANAV_STANCE_BODY_FRACTION, DAANAV_WEAPON_DMG)
            }
            enemies.add(
                AdventureEnemy(
                    id = idx + 1,
                    x = sp.x,
                    y = sp.y,
                    patrolMinX = (sp.x - sp.patrolRange).coerceAtLeast(1.5f),
                    patrolMaxX = (sp.x + sp.patrolRange).coerceAtMost(currentLevel.lengthX - 1.2f),
                    isBoss = sp.isBoss,
                    name = sp.name,
                    enemyKind = kind,
                    bodyScale = bScale,
                    stanceBodyFraction = stanceFrac,
                    hp = sp.hp,
                    maxHp = sp.hp,
                    trailHp = sp.hp,
                    weaponDamage = wDmg
                )
            )
        }

        collectibles.clear()
        var coinTotal = 0
        currentLevel.collectibles.forEachIndexed { idx, c ->
            if (c.kind == CollectibleKind.COIN) coinTotal++
            collectibles.add(
                CollectibleEntity(
                    id = idx + 1,
                    x = c.x,
                    y = c.y,
                    kind = c.kind,
                    bobPhase = idx * 0.55f
                )
            )
        }
        levelTotalCoins = coinTotal
        coinsCollected = 0
        laddoosEaten = 0
        daanavsDefeated = 0
        score = 0

        companions.clear()
        val activeIds = prefs.activeTeammateIds
        val teamHeroes = PlayableHeroes.filter {
            it.id != hero.id && it.id != "ryu" && it.id in activeIds && prefs.isHeroUnlocked(it.id)
        }
        teamHeroes.forEachIndexed { idx, th ->
            companions.add(
                CompanionEntity(
                    heroId = th.id,
                    name = th.name,
                    portraitRes = th.portraitRes,
                    stanceSpriteRes = th.stanceSpriteRes,
                    bodyScale = th.bodyScale,
                    stanceBodyFraction = th.stanceBodyFraction,
                    fistDamage = th.fistDamage ?: 15f,
                    kickDamage = th.kickDamage ?: 15f,
                    usesSpear = th.defaultWeapon == WeaponType.BO_STAFF,
                    spriteFacesRight = th.spriteFacesRight,
                    x = (px - (idx + 1) * 1.15f).coerceAtLeast(0.4f),
                    y = 0f,
                    vx = 0f,
                    vy = 0f,
                    grounded = true,
                    facing = 1f,
                    move = MoveId.IDLE,
                    moveTime = 0f,
                    attackCooldown = 0f,
                    stridePhase = idx * 0.9f,
                    useKickNext = idx % 2 == 1
                )
            )
        }

        particles.clear()
        shockwaves.clear()
        callouts.clear()
        laserBeams.clear()
        purpleOrbs.clear()
        alienBullets.clear()

        camX = 5.4f
        camY = 1.55f
        screen = if (startPlaying) AdventureScreenState.PLAYING else AdventureScreenState.STAGE_MAP
        if (startPlaying) {
            sound.play(SoundEngine.Sfx.ROUND_GONG, 0.55f)
        }
        publishHud()
    }

    fun triggerJump() {
        if (screen != AdventureScreenState.PLAYING || pIsKoDown) return
        jumpBufferTimer = JUMP_BUFFER_TIME
    }

    fun triggerDash() {
        if (screen != AdventureScreenState.PLAYING || pIsKoDown || pStunTimer > 0f) return
        if (pMove == MoveId.ROLL_FWD || pMove == MoveId.SHADOW_DASH) return
        pMove = MoveId.ROLL_FWD
        pMoveTime = 0f
        pMoveDuration = 0.34f
        pInvulnTimer = 0.34f
        val dir = if (abs(moveInputX) > 0.2f) (if (moveInputX >= 0f) 1f else -1f) else pFacing
        pFacing = dir
        pvx = dir * DASH_VEL
        spawnDustBurst(px, py + 0.04f, 8)
        sound.play(SoundEngine.Sfx.ROLL, 0.72f)
    }

    fun triggerAction(action: InputAction) {
        if (screen != AdventureScreenState.PLAYING || pIsKoDown || pStunTimer > 0f) return
        when (action) {
            InputAction.PUNCH -> {
                if (pBlockCounterTimer > 0f) {
                    pBlockCounterTimer = 0f
                    startPlayerAttack(MoveId.PUNCH_3, duration = 0.34f, lunge = 4.4f)
                    spawnCallout(px, py + 1.45f, "COUNTER!", 0xFFFFE066, 1.15f)
                    shockwaves.add(ShockwaveRing(px + pFacing * 0.45f, py + 0.85f, 0f, 0.26f, 1.1f, 0xFFFFE066))
                } else if (!pGrounded) {
                    startPlayerAttack(MoveId.AIR_SLASH, duration = 0.32f, lunge = 3.2f)
                } else if (moveInputY < -0.48f) {
                    startPlayerAttack(MoveId.UPPERCUT, duration = 0.36f, lunge = 2.6f)
                } else {
                    val next = when {
                        pMove == MoveId.PUNCH_1 && pMoveTime > 0.12f -> MoveId.PUNCH_2
                        pMove == MoveId.PUNCH_2 && pMoveTime > 0.12f -> MoveId.PUNCH_3
                        else -> MoveId.PUNCH_1
                    }
                    startPlayerAttack(next, duration = 0.31f, lunge = 2.8f)
                }
            }
            InputAction.KICK -> {
                if (!pGrounded) {
                    startPlayerAttack(MoveId.FLYING_KICK, duration = 0.38f, lunge = 5.4f)
                } else if (moveInputY < -0.48f) {
                    startPlayerAttack(MoveId.SWEEP, duration = 0.38f, lunge = 3.4f)
                } else {
                    useAltKickNext = !useAltKickNext
                    val kickMove = if (useAltKickNext) MoveId.KICK_2 else MoveId.KICK_1
                    startPlayerAttack(kickMove, duration = 0.36f, lunge = 3.2f)
                }
            }
            InputAction.SHADOW -> {
                if (pEnergy >= 100f) {
                    pEnergy = 0f
                    pInvulnTimer = 0.48f
                    startPlayerAttack(MoveId.SHADOW_DASH, duration = 0.42f, lunge = 11.8f)
                    screenFlashAlpha = 0.26f
                    sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.92f)
                    spawnCallout(px, py + 1.65f, "LADDOO POWER!", 0xFFFFE066, 1.18f)
                }
            }
            else -> Unit
        }
    }

    private fun startPlayerAttack(moveId: MoveId, duration: Float, lunge: Float) {
        pMove = moveId
        pMoveTime = 0f
        pMoveDuration = duration
        pAttackHitIds.clear()
        pvx = pFacing * lunge
        sound.play(
            if (moveId == MoveId.KICK_1 || moveId == MoveId.KICK_2 || moveId == MoveId.FLYING_KICK || moveId == MoveId.PUNCH_3)
                SoundEngine.Sfx.WHOOSH_HEAVY else SoundEngine.Sfx.WHOOSH_LIGHT,
            0.66f
        )
    }

    fun updateFrame(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        if (screen == AdventureScreenState.PAUSED) return

        // Camera shake & flash decay
        shakeMag = max(0f, shakeMag - dt * 36f)
        if (shakeMag > 0.1f) {
            shakeOffsetX = (rng.nextFloat() * 2f - 1f) * shakeMag
            shakeOffsetY = (rng.nextFloat() * 2f - 1f) * shakeMag
        } else {
            shakeOffsetX = 0f
            shakeOffsetY = 0f
        }
        screenFlashAlpha = max(0f, screenFlashAlpha - dt * 3.5f)

        if (hitstopTimer > 0f) {
            hitstopTimer = max(0f, hitstopTimer - dt)
            updateAmbientLeaves(dt * 0.35f)
            renderTick++
            return
        }

        accumulator += dt
        var steps = 0
        while (accumulator >= FIXED_DT && steps < 6) {
            stepSimulation(FIXED_DT)
            accumulator -= FIXED_DT
            steps++
        }

        hudPublishTimer += dt
        if (hudPublishTimer >= 0.05f) {
            hudPublishTimer = 0f
            publishHud()
        }
        renderTick++
    }

    private fun stepSimulation(dt: Float) {
        worldTime += dt
        updateAmbientLeaves(dt)

        // Gentle idle breathing on Home / Stage Select / Level Select screens
        if (screen == AdventureScreenState.STAGE_MAP ||
            screen == AdventureScreenState.STAGE_SELECT ||
            screen == AdventureScreenState.LEVEL_SELECT
        ) {
            updateParticles(dt)
            return
        }

        pTrailHp = if (pTrailHp > pHp) max(pHp, pTrailHp - 42f * dt) else pHp

        // Step Bheem
        stepPlayer(dt)
        stepCompanions(dt)

        // Step Collectibles (Coins & Laddoos!)
        if (screen == AdventureScreenState.PLAYING) {
            checkCollectibles()
        }

        // Step Enemies (6 ft Daanavs & Level 5 Boss!)
        for (e in enemies) {
            stepEnemy(e, dt)
        }

        // Check Finish Gate! Every villain (common & boss) must be defeated first.
        if (screen == AdventureScreenState.PLAYING) {
            val allEnemiesDefeated = enemies.all { it.isKoDown }
            val bossAllowsExit = allEnemiesDefeated && (!currentLevel.isBossLevel || bossDefeated)
            if (bossAllowsExit && px >= currentLevel.lengthX - 0.85f) {
                completeLevel()
            }
        }

        // Delay Game Over overlay slightly so user sees Bheem fall & bounce flat on the grass!
        if (pIsKoDown && screen == AdventureScreenState.PLAYING) {
            koOverlayDelay += dt
            if (koOverlayDelay >= 1.55f) {
                screen = AdventureScreenState.GAME_OVER
                sound.play(SoundEngine.Sfx.DEFEAT_CHORD, 0.82f)
                publishHud()
            }
        }

        updateParticles(dt)
        updateShockwaves(dt)
        updateCallouts(dt)
        updateLaserBeams(dt)
        updatePurpleOrbs(dt)
        updateAlienBullets(dt)

        // Smooth zoomed-out camera tracking with generous forward look-ahead
        val minCamX = if (bossArenaLocked) currentLevel.lengthX - 12.6f else 5.2f
        val maxCamX = currentLevel.lengthX - 4.2f
        val targetCamX = if (bossArenaLocked) {
            (currentLevel.lengthX - 7.8f).coerceIn(minCamX, maxCamX)
        } else {
            (px + pFacing * 2.65f).coerceIn(minCamX, maxCamX.coerceAtLeast(minCamX))
        }
        val targetCamY = 1.55f + (py * 0.38f).coerceIn(0f, 1.8f)
        val camLerp = 1f - exp(-6.8f * dt)
        camX += (targetCamX - camX) * camLerp
        camY += (targetCamY - camY) * camLerp
    }

    private fun stepPlayer(dt: Float) {
        if (pFlashTimer > 0f) pFlashTimer = max(0f, pFlashTimer - dt)
        if (pInvulnTimer > 0f) pInvulnTimer = max(0f, pInvulnTimer - dt)
        if (pBlockImpactTimer > 0f) pBlockImpactTimer = max(0f, pBlockImpactTimer - dt)
        if (pBlockCounterTimer > 0f) pBlockCounterTimer = max(0f, pBlockCounterTimer - dt)
        if (pLandSquashTimer > 0f) pLandSquashTimer = max(0f, pLandSquashTimer - dt)
        if (pHealGlowTimer > 0f) pHealGlowTimer = max(0f, pHealGlowTimer - dt)
        if (spikeCooldown > 0f) spikeCooldown = max(0f, spikeCooldown - dt)
        if (barrierCalloutCooldown > 0f) barrierCalloutCooldown = max(0f, barrierCalloutCooldown - dt)
        if (coyoteTimer > 0f) coyoteTimer = max(0f, coyoteTimer - dt)
        if (jumpBufferTimer > 0f) jumpBufferTimer = max(0f, jumpBufferTimer - dt)
        if (pComboResetTimer > 0f) {
            pComboResetTimer -= dt
            if (pComboResetTimer <= 0f) pCombo = 0
        }

        // Bheem K.O. ground launch, bounce & flat down
        if (pIsKoDown) {
            pMove = MoveId.KNOCKDOWN
            pMoveTime += dt
            pKoFallProgress = (pKoFallProgress + dt * 1.9f).coerceAtMost(1f)
            if (!pGrounded || pvy > 0f) {
                pvy += GRAVITY * dt
                py += pvy * dt
            }
            px += pvx * dt
            pvx *= if (pGrounded) 0.84f else 0.992f
            val floorY = surfaceYAt(px, py)
            if (floorY != null && py <= floorY) {
                py = floorY
                if (!pKoHasBounced) {
                    pKoHasBounced = true
                    pvy = 2.6f
                    pvx *= 0.42f
                    pGrounded = false
                    spawnDustBurst(px, py + 0.05f, 14)
                    shakeMag = max(shakeMag, 10f)
                } else {
                    pvy = 0f
                    pGrounded = true
                }
            }
            return
        }

        if (screen != AdventureScreenState.PLAYING) {
            pMove = if (screen == AdventureScreenState.LEVEL_CLEAR || screen == AdventureScreenState.STAGE_COMPLETE) {
                MoveId.VICTORY
            } else MoveId.IDLE
            return
        }

        pMoveTime += dt

        // State recovery timers
        if (pStunTimer > 0f) {
            pStunTimer = max(0f, pStunTimer - dt)
            if (pStunTimer <= 0f && pGrounded) {
                pMove = MoveId.IDLE
                pMoveTime = 0f
            }
        } else if (pMove == MoveId.ROLL_FWD && pMoveTime >= pMoveDuration) {
            pMove = if (pGrounded) MoveId.IDLE else MoveId.JUMP
            pMoveTime = 0f
            pvx *= 0.45f
        } else if (pMove.isAttack && pMoveTime >= pMoveDuration) {
            pMove = if (pGrounded) MoveId.IDLE else MoveId.JUMP
            pMoveTime = 0f
        }

        // Player movement input
        val lockedAction = pStunTimer > 0f || pMove.isAttack || pMove == MoveId.ROLL_FWD
        if (!lockedAction) {
            when {
                blockHeld && pGrounded -> {
                    pMove = MoveId.BLOCK
                    pvx *= 0.72f
                }
                moveInputY < -0.58f && pGrounded -> {
                    pMove = MoveId.CROUCH
                    pvx *= 0.75f
                }
                abs(moveInputX) > 0.16f -> {
                    pFacing = if (moveInputX >= 0f) 1f else -1f
                    pvx = pFacing * RUN_SPEED * abs(moveInputX).coerceIn(0.45f, 1f)
                    if (pGrounded) {
                        pMove = MoveId.WALK_FWD
                        pFootDustTimer -= dt
                        if (pFootDustTimer <= 0f) {
                            pFootDustTimer = 0.22f
                            spawnDustBurst(px - pFacing * 0.22f, py + 0.03f, 2)
                        }
                    }
                }
                else -> {
                    pvx *= if (pGrounded) 0.76f else 0.96f
                    if (pGrounded) pMove = MoveId.IDLE
                }
            }
        } else if (pMove == MoveId.ROLL_FWD) {
            pvx *= 0.965f
        } else if (pMove.isAttack) {
            pvx *= 0.92f
            // Active hit window checks against all Daanavs!
            if (pMoveTime >= pMoveDuration * 0.18f && pMoveTime <= pMoveDuration * 0.74f) {
                checkPlayerAttackHits()
            }
        }

        // Coyote-time & Double Jump!
        if (jumpBufferTimer > 0f && pStunTimer <= 0f) {
            if (pGrounded || coyoteTimer > 0f) {
                pvy = JUMP_VEL
                pGrounded = false
                coyoteTimer = 0f
                jumpBufferTimer = 0f
                jumpsRemaining = 1
                pMove = MoveId.JUMP
                pMoveTime = 0f
                spawnDustBurst(px, py + 0.04f, 6)
                sound.play(SoundEngine.Sfx.JUMP, 0.65f)
            } else if (jumpsRemaining > 0) {
                pvy = DOUBLE_JUMP_VEL
                jumpBufferTimer = 0f
                jumpsRemaining = 0
                pMove = MoveId.FLIP_FWD
                pMoveTime = 0f
                spawnDustBurst(px, py + 0.04f, 8)
                shockwaves.add(ShockwaveRing(px, py + 0.08f, 0f, 0.24f, 0.78f, 0xFFFFE57F))
                sound.play(SoundEngine.Sfx.JUMP, 0.78f)
            }
        }

        // Gravity & platform collision
        val prevY = py
        pvy += GRAVITY * dt
        py += pvy * dt
        px += pvx * dt

        // World bounds + Villain Progression Barrier (must fight & defeat every villain before advancing!)
        val leftWall = if (bossArenaLocked) currentLevel.lengthX - 12.2f else 0.8f
        val rightWall = if (currentLevel.isBossLevel && !bossDefeated) currentLevel.lengthX - 1.4f else currentLevel.lengthX + 0.8f
        val blockingEnemy = enemies.filter { !it.isKoDown }.minByOrNull { it.x }
        val villainBarrierX = when {
            blockingEnemy == null -> rightWall
            blockingEnemy.isBoss -> rightWall
            else -> (blockingEnemy.x + 1.55f).coerceAtMost(rightWall)
        }
        val clampedMaxX = min(rightWall, villainBarrierX)
        if (px > clampedMaxX) {
            px = clampedMaxX
            if (pvx > 0f) pvx = 0f
            if (blockingEnemy != null && !blockingEnemy.isBoss && barrierCalloutCooldown <= 0f) {
                spawnCallout(px, py + 1.55f, "DEFEAT ${blockingEnemy.name}!", 0xFFFF7043, 1.02f)
                barrierCalloutCooldown = 1.25f
            }
        }
        px = px.coerceIn(leftWall, clampedMaxX.coerceAtLeast(leftWall))

        // Check Boss Arena trigger on Level 5
        if (currentLevel.isBossLevel && !bossArenaLocked && !bossDefeated && px >= currentLevel.lengthX - 11.4f) {
            bossArenaLocked = true
            sound.play(SoundEngine.Sfx.ROUND_GONG, 0.85f)
            spawnCallout(px + 2.5f, py + 2.6f, "BOSS FIGHT!", 0xFFFF5E42, 1.35f)
            publishHud()
        }

        // Land on elevated platforms or ground (skipping over pit gaps!)
        val landedY = findLandingSurface(px, prevY, py, pvy)
        if (landedY != null) {
            if (!pGrounded && pvy < -4.2f) {
                pLandSquashTimer = 0.16f
                spawnDustBurst(px, landedY + 0.04f, 7)
            }
            py = landedY
            pvy = 0f
            pGrounded = true
            coyoteTimer = COYOTE_TIME
            jumpsRemaining = 2
            lastSafeX = px
            lastSafeY = landedY
            if (pMove == MoveId.JUMP || pMove == MoveId.FLIP_FWD || pMove == MoveId.AIR_SLASH || pMove == MoveId.FLYING_KICK) {
                pMove = MoveId.IDLE
                pMoveTime = 0f
            }
        } else {
            if (pGrounded) {
                pGrounded = false
                coyoteTimer = COYOTE_TIME
            }
        }

        // Check spike traps!
        if (py <= 0.25f && spikeCooldown <= 0f && pInvulnTimer <= 0f) {
            for (sp in currentLevel.spikes) {
                if (px > sp.x + 0.15f && px < sp.x + sp.width - 0.15f) {
                    applyDamageToPlayer(10f, knockDir = -pFacing, fromSpike = true)
                    spikeCooldown = 0.9f
                    pvy = 5.4f
                    pGrounded = false
                    break
                }
            }
        }

        // Pit fall recovery (deals 15 HP hazard dmg & returns Bheem safely to last ledge)
        if (py < -3.8f) {
            pHp = max(0f, pHp - 15f)
            pFlashTimer = 0.2f
            sound.play(SoundEngine.Sfx.HIT_HEAVY, 0.75f)
            spawnCallout(lastSafeX, lastSafeY + 1.5f, "-15 FALL!", 0xFFFF5E42, 1.05f)
            if (pHp <= 0f) {
                triggerPlayerKo(-1f)
            } else {
                px = (lastSafeX - 0.8f).coerceAtLeast(1.0f)
                py = lastSafeY + 0.4f
                pvx = 0f
                pvy = 0f
                pInvulnTimer = 1.0f
            }
            publishHud()
        }
    }

    private fun findLandingSurface(x: Float, prevY: Float, nextY: Float, vy: Float): Float? {
        if (vy > 0f) return null
        // Check elevated stone platforms first (one-way top landing)
        for (plat in currentLevel.platforms) {
            if (x >= plat.x - 0.28f && x <= plat.x + plat.width + 0.28f) {
                if (prevY >= plat.y - 0.14f && nextY <= plat.y) {
                    return plat.y
                }
            }
        }
        // Main ground surface (unless over a pit gap!)
        val overPit = currentLevel.pits.any { x > it.startX + 0.15f && x < it.endX - 0.15f }
        if (!overPit && nextY <= 0f) {
            return 0f
        }
        return null
    }

    private fun surfaceYAt(x: Float, y: Float): Float? {
        for (plat in currentLevel.platforms) {
            if (x >= plat.x - 0.2f && x <= plat.x + plat.width + 0.2f && y >= plat.y - 0.2f) {
                return plat.y
            }
        }
        val overPit = currentLevel.pits.any { x > it.startX + 0.15f && x < it.endX - 0.15f }
        return if (!overPit) 0f else null
    }

    private fun checkCollectibles() {
        for (c in collectibles) {
            if (c.collected) {
                if (c.collectAnim < 1f) c.collectAnim = (c.collectAnim + FIXED_DT * 4f).coerceAtMost(1f)
                continue
            }
            val dx = c.x - px
            val dy = c.y - (py + 0.72f)
            if (dx * dx + dy * dy <= PLAYER_PICKUP_RADIUS * PLAYER_PICKUP_RADIUS) {
                c.collected = true
                c.collectAnim = 0f
                when (c.kind) {
                    CollectibleKind.COIN -> {
                        coinsCollected++
                        prefs.totalCoins += 1
                        score += 50
                        spawnSparks(c.x, c.y, 7, 0xFFFFE042, heavy = false)
                        spawnCallout(c.x, c.y + 0.45f, "+1", 0xFFFFE866, 0.85f)
                        sound.play(SoundEngine.Sfx.COIN_PICKUP, 0.58f)
                    }
                    CollectibleKind.LADDOO -> {
                        laddoosEaten++
                        val prevHp = pHp
                        pHp = min(pMaxHp, pHp + LADDOO_HEAL_HP)
                        val gained = (pHp - prevHp).toInt()
                        pHealGlowTimer = 0.75f
                        pEnergy = min(100f, pEnergy + 22f)
                        score += 150
                        spawnSparks(c.x, c.y, 14, 0xFFFFA726, heavy = false)
                        shockwaves.add(ShockwaveRing(px, py + 0.75f, 0f, 0.34f, 1.0f, 0xFF7BFF9B))
                        val label = if (gained > 0) "+${gained} HP" else "+10 HP MAX"
                        spawnCallout(c.x, c.y + 0.58f, label, 0xFF7BFF9B, 1.05f)
                        sound.play(SoundEngine.Sfx.LADDOO_EAT, 0.78f)
                        onHaptic(false)
                    }
                }
                publishHud()
            }
        }
    }

    private fun checkPlayerAttackHits() {
        val hero = selectedHero
        val fistDmg = hero.fistDamage ?: BHEEM_FIST_DMG
        val kickDmg = hero.kickDamage ?: BHEEM_KICK_DMG
        val isKick = pMove == MoveId.KICK_1 || pMove == MoveId.KICK_2 || pMove == MoveId.SWEEP || pMove == MoveId.FLYING_KICK
        val dmg = when {
            pMove == MoveId.SHADOW_DASH -> max(15f, kickDmg * 2f)
            isKick -> kickDmg
            else -> fistDmg
        }
        val reach = if (pMove == MoveId.SHADOW_DASH) 2.2f else if (isKick) 1.95f else 1.72f

        for (e in enemies) {
            if (e.isKoDown || e.id in pAttackHitIds) continue
            val dx = e.x - px
            val inFront = dx * pFacing >= -0.35f && abs(dx) <= reach
            val dy = abs((e.y + 0.9f) - (py + 0.65f))
            if (inFront && dy <= 1.55f) {
                pAttackHitIds.add(e.id)
                val impactX = (px + e.x) * 0.5f
                val impactY = e.y + 0.95f

                // If enemy raised its guard block shield, absorb most damage & spark!
                if (e.move == MoveId.BLOCK && pMove != MoveId.SHADOW_DASH && pMove != MoveId.PUNCH_3) {
                    e.blockImpactTimer = 0.28f
                    e.vx = pFacing * 2.8f
                    spawnSparks(impactX, impactY, 12, 0xFF9DF2FF, heavy = false)
                    shockwaves.add(ShockwaveRing(impactX, impactY, 0f, 0.22f, 0.85f, 0xFF9DF2FF))
                    spawnCallout(e.x, e.y + 1.85f * e.bodyScale, "BLOCKED!", 0xFFBCEEFF, 0.95f)
                    sound.play(SoundEngine.Sfx.BLOCK, 0.80f)
                    onHaptic(false)
                    continue
                }

                e.hp = max(0f, e.hp - dmg)
                e.flashTimer = 0.14f
                e.stunTimer = if (e.isBoss) 0.18f else 0.30f
                e.vx = pFacing * (if (isKick || pMove == MoveId.SHADOW_DASH) 5.2f else 3.2f)
                e.blockTimer = 0f
                // Small chance Boss/Daanav braces to block next hit after recovery
                if (!e.isKoDown && e.hp > 0f && rng.nextFloat() < (if (e.isBoss) 0.30f else 0.20f)) {
                    e.blockTimer = 0.42f
                }
                pEnergy = min(100f, pEnergy + (if (isKick) 14f else 10f))
                pCombo++
                pComboResetTimer = 2.0f
                score += dmg.toInt() * 10

                val sparkCol = if (isKick) 0xFFFF9100 else 0xFFFFE57F
                spawnSparks(impactX, impactY, if (isKick) 18 else 12, sparkCol, heavy = isKick)
                shockwaves.add(ShockwaveRing(impactX, impactY, 0f, 0.24f, if (isKick) 1.0f else 0.7f, sparkCol))
                spawnCallout(e.x, e.y + 1.9f * e.bodyScale, "-${dmg.toInt()}", sparkCol, if (isKick) 1.15f else 1.0f)

                hitstopTimer = if (isKick) 0.052f else 0.036f
                shakeMag = max(shakeMag, if (isKick) 8.5f else 5.5f)
                sound.play(if (isKick) SoundEngine.Sfx.HIT_HEAVY else SoundEngine.Sfx.HIT_LIGHT, 0.85f)
                onHaptic(isKick)

                if (e.enemyKind == EnemyKind.KIRMADA_SOUL && e.hp > 0f && e.hp < KIRMADA_SOUL_TRANSFORM_HP && !e.transformedToKirmada) {
                    transformKirmadaSoulToKirmada(e)
                }
                if (e.enemyKind == EnemyKind.MAYANDRI && e.hp > 0f && e.hp < 250f && !e.transformedToKirmada) {
                    transformMayandriToBlackPanther(e)
                }

                if (e.hp <= 0f) {
                    // Dramatic K.O. launch -> ground bounce -> stay flat on the grass!
                    e.isKoDown = true
                    e.koFallProgress = 0f
                    e.koHasBounced = false
                    e.move = MoveId.KNOCKDOWN
                    e.moveTime = 0f
                    e.vx = pFacing * 6.4f
                    e.vy = 5.4f
                    e.grounded = false
                    daanavsDefeated++
                    score += if (e.isBoss) 2500 else 300
                    spawnSparks(impactX, impactY, 26, 0xFFFF5E42, heavy = true)
                    spawnCallout(e.x, e.y + 2.2f * e.bodyScale, if (e.isBoss) "BOSS K.O.!" else "K.O.!", 0xFFFFE042, 1.28f)
                    sound.play(SoundEngine.Sfx.KO_BOOM, 0.92f)
                    onHaptic(true)
                    if (e.isBoss) {
                        bossDefeated = enemies.none { it.isBoss && !it.isKoDown }
                        screenFlashAlpha = 0.42f
                    }
                }
                publishHud()
            }
        }
    }

    private fun applyDamageToEnemyFromCompanion(e: AdventureEnemy, dmg: Float, attackerFacing: Float) {
        if (e.isKoDown) return
        val impactY = e.y + 0.95f
        e.hp = max(0f, e.hp - dmg)
        e.flashTimer = 0.12f
        e.stunTimer = if (e.isBoss) 0.08f else 0.18f
        e.vx = attackerFacing * 2.2f
        score += dmg.toInt() * 10
        spawnSparks(e.x, impactY, 9, 0xFFFFE57F, heavy = false)
        shockwaves.add(ShockwaveRing(e.x, impactY, 0f, 0.20f, 0.6f, 0xFFFFE57F))
        spawnCallout(e.x, e.y + 1.65f * e.bodyScale, "-${dmg.toInt()}", 0xFFFFE57F, 0.92f)
        sound.play(SoundEngine.Sfx.HIT_LIGHT, 0.52f)

        if (e.enemyKind == EnemyKind.KIRMADA_SOUL && e.hp > 0f && e.hp < KIRMADA_SOUL_TRANSFORM_HP && !e.transformedToKirmada) {
            transformKirmadaSoulToKirmada(e)
        }
        if (e.enemyKind == EnemyKind.MAYANDRI && e.hp > 0f && e.hp < 250f && !e.transformedToKirmada) {
            transformMayandriToBlackPanther(e)
        }

        if (e.hp <= 0f) {
            e.isKoDown = true
            e.koFallProgress = 0f
            e.koHasBounced = false
            e.move = MoveId.KNOCKDOWN
            e.moveTime = 0f
            e.vx = attackerFacing * 6.0f
            e.vy = 5.2f
            e.grounded = false
            daanavsDefeated++
            score += if (e.isBoss) 2500 else 300
            spawnSparks(e.x, impactY, 24, 0xFFFF5E42, heavy = true)
            spawnCallout(e.x, e.y + 2.2f * e.bodyScale, if (e.isBoss) "BOSS K.O.!" else "K.O.!", 0xFFFFE042, 1.24f)
            sound.play(SoundEngine.Sfx.KO_BOOM, 0.85f)
            onHaptic(true)
            if (e.isBoss) {
                bossDefeated = enemies.none { it.isBoss && !it.isKoDown }
                screenFlashAlpha = 0.42f
            }
        }
        publishHud()
    }

    private fun stepEnemy(e: AdventureEnemy, dt: Float) {
        if (e.flashTimer > 0f) e.flashTimer = max(0f, e.flashTimer - dt)
        if (e.transformAnimTimer > 0f) e.transformAnimTimer = max(0f, e.transformAnimTimer - dt)
        if (e.blockImpactTimer > 0f) e.blockImpactTimer = max(0f, e.blockImpactTimer - dt)
        if (e.landSquashTimer > 0f) e.landSquashTimer = max(0f, e.landSquashTimer - dt)
        if (e.attackCooldown > 0f) e.attackCooldown = max(0f, e.attackCooldown - dt)
        if (e.leapCooldown > 0f) e.leapCooldown = max(0f, e.leapCooldown - dt)
        e.trailHp = if (e.trailHp > e.hp) max(e.hp, e.trailHp - 28f * dt) else e.hp

        // Dramatic K.O. fall, bounce, and stay FLAT down on the ground!
        if (e.isKoDown) {
            e.deadTimer += dt
            e.isRunning = false
            e.koFallProgress = (e.koFallProgress + dt * 1.95f).coerceAtMost(1f)
            if (!e.grounded || e.vy > 0f) {
                e.vy += GRAVITY * dt
                e.y += e.vy * dt
            }
            e.x += e.vx * dt
            e.vx *= if (e.grounded) 0.84f else 0.992f
            val floorY = surfaceYAt(e.x, e.y) ?: 0f
            if (e.y <= floorY) {
                e.y = floorY
                if (!e.koHasBounced) {
                    e.koHasBounced = true
                    e.vy = 2.5f
                    e.vx *= 0.4f
                    e.grounded = false
                    spawnDustBurst(e.x, e.y + 0.05f, 12)
                    shakeMag = max(shakeMag, 8f)
                } else {
                    e.vy = 0f
                    e.grounded = true
                }
            }
            return
        }

        if (screen != AdventureScreenState.PLAYING) {
            e.isRunning = false
            return
        }

        e.moveTime += dt
        if (e.stunTimer > 0f) {
            e.stunTimer = max(0f, e.stunTimer - dt)
            e.isRunning = false
            e.x += e.vx * dt
            e.vx *= 0.88f
            e.move = MoveId.HIT_STUN_HIGH
            return
        }

        // Guard block recovery window (queued after taking a hit)
        if (e.blockTimer > 0f && e.grounded && !e.move.isAttack && e.move != MoveId.ROLL_FWD) {
            e.blockTimer = max(0f, e.blockTimer - dt)
            e.isRunning = false
            e.move = MoveId.BLOCK
            e.vx *= 0.78f
            e.x += e.vx * dt
            e.facing = if (px >= e.x) 1f else -1f
            return
        }

        val dx = px - e.x
        val dist = abs(dx)
        val chaseRange = when {
            e.isBoss -> 14.5f
            e.enemyKind.isAlien() -> 11.2f
            else -> 7.8f
        }
        val isMeleeBoss = e.enemyKind == EnemyKind.KALA_HATH ||
            e.enemyKind == EnemyKind.BLACK_PANTHER ||
            e.enemyKind == EnemyKind.KAIFU ||
            e.enemyKind == EnemyKind.AGNAMAAN ||
            e.enemyKind == EnemyKind.ICE_DEVIL ||
            e.enemyKind == EnemyKind.KIRMADA_VAMPIRE ||
            (e.isBoss && (e.enemyKind == EnemyKind.MASKED_SOLDIER || e.enemyKind == EnemyKind.BAD_WITCH || e.enemyKind == EnemyKind.MAKKHICHOOS || e.enemyKind == EnemyKind.SKANDI || e.enemyKind == EnemyKind.KAAL_SAINIK || e.enemyKind == EnemyKind.VAMBIRE_GHOST))
        val attackRange = when {
            isMeleeBoss -> 2.85f
            e.isBoss -> 8.4f
            e.enemyKind.isAlien() -> 6.6f
            e.enemyKind == EnemyKind.MASKED_SOLDIER || e.enemyKind == EnemyKind.VAMBIRE_GHOST -> 2.85f
            else -> 2.45f
        }

        when {
            e.move == MoveId.ROLL_FWD -> {
                // Fast dashing lunge with dust trail (Boss & agile Daanav!)
                e.isRunning = true
                e.x += e.vx * dt
                e.vx *= 0.96f
                if (e.moveTime >= 0.34f) {
                    e.move = if (e.grounded) MoveId.IDLE else MoveId.JUMP
                    e.moveTime = 0f
                    if (dist <= attackRange + 0.4f) {
                        e.facing = if (px >= e.x) 1f else -1f
                        e.move = MoveId.PUNCH_1
                        e.attackHitDone = false
                        e.vx = e.facing * 2.8f
                        sound.play(SoundEngine.Sfx.WHOOSH_HEAVY, 0.62f)
                    }
                }
            }
            e.move.isAttack -> {
                e.isRunning = false
                // Track target direction through early wind-up so villain never swings away from its target
                val bossWindup = 0.09f
                if (e.moveTime < (if (e.isBoss) bossWindup else 0.20f) && abs(dx) > 0.08f) {
                    e.facing = if (dx >= 0f) 1f else -1f
                }
                e.x += e.vx * dt
                e.vx *= 0.91f
                if (e.isBoss) {
                    if (e.enemyKind == EnemyKind.KYTO) {
                        // Kyto Boss (5 ft, 200 HP) fires 3 plasma shots AT ONCE (triple shoot, 15 HP dmg each)!
                        if (!e.attackHitDone && e.moveTime >= bossWindup) {
                            e.attackHitDone = true
                            val bossBaseH = 2.15f * e.bodyScale
                            val originX = e.x + e.facing * (bossBaseH * 0.38f)
                            val originY = e.y + bossBaseH * 0.64f
                            val playerMidY = if (pMove == MoveId.CROUCH) py + 0.45f else py + 0.88f

                            val aimDx = (px - originX).let { raw ->
                                if (e.facing > 0f) raw.coerceAtLeast(0.75f) else raw.coerceAtMost(-0.75f)
                            }
                            val aimDy = playerMidY - originY
                            val distLen = kotlin.math.sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.01f)
                            val dirX = aimDx / distLen
                            val dirY = aimDy / distLen
                            val shotSpeed = 12.2f
                            val angleOffsets = floatArrayOf(-0.20f, 0f, 0.20f)
                            val boltColors = longArrayOf(0xFF76FF03, 0xFFFF6D00, 0xFF76FF03)

                            for (sIdx in 0..2) {
                                val rad = angleOffsets[sIdx]
                                val cs = cos(rad)
                                val sn = sin(rad)
                                val rvx = dirX * cs - dirY * sn
                                val rvy = dirX * sn + dirY * cs
                                alienBullets.add(
                                    AlienBulletProjectile(
                                        x = originX,
                                        y = originY + (sIdx - 1) * 0.11f,
                                        vx = rvx * shotSpeed,
                                        vy = rvy * shotSpeed,
                                        life = 1.65f,
                                        maxLife = 1.65f,
                                        damage = e.weaponDamage,
                                        colorHex = boltColors[sIdx]
                                    )
                                )
                            }
                            e.vx = -e.facing * 1.9f
                            spawnSparks(originX, originY, 16, 0xFF76FF03, heavy = true)
                            spawnSparks(originX, originY, 10, 0xFFFF6D00, heavy = true)
                            shockwaves.add(ShockwaveRing(originX, originY, 0f, 0.24f, 0.95f, 0xFF76FF03))
                            spawnCallout(originX, originY + 0.50f, "TRIPLE SHOT!", 0xFFFF6D00, 1.04f)
                            shakeMag = max(shakeMag, 8.0f)
                            sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.72f)
                        }
                    } else if (e.enemyKind == EnemyKind.KIRMADA_SOUL || e.enemyKind == EnemyKind.MAYANDRI) {
                        // Kirmada (Soul) & Mayandri throw glowing purple energy orbs ("gola") at 20 HP dmg!
                        if (!e.attackHitDone && e.moveTime >= bossWindup) {
                            e.attackHitDone = true
                            val bossBaseH = 2.15f * e.bodyScale
                            val originX = e.x + e.facing * (bossBaseH * 0.56f)
                            val originY = e.y + bossBaseH * 0.54f
                            val playerMidY = if (pMove == MoveId.CROUCH) py + 0.48f else py + 0.88f

                            val aimDx = (px - originX).let { raw ->
                                if (e.facing > 0f) raw.coerceAtLeast(0.75f) else raw.coerceAtMost(-0.75f)
                            }
                            val aimDy = (playerMidY - originY)
                            val distLen = kotlin.math.sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.01f)
                            val orbSpeed = 9.8f
                            purpleOrbs.add(
                                PurpleOrbProjectile(
                                    x = originX,
                                    y = originY,
                                    vx = (aimDx / distLen) * orbSpeed,
                                    vy = (aimDy / distLen) * orbSpeed,
                                    life = 1.75f,
                                    maxLife = 1.75f,
                                    damage = e.weaponDamage,
                                    facing = e.facing
                                )
                            )
                            spawnSparks(originX, originY, 16, 0xFFD54FFF, heavy = true)
                            shockwaves.add(ShockwaveRing(originX, originY, 0f, 0.28f, 1.05f, 0xFFD54FFF))
                            spawnCallout(originX, originY + 0.52f, "PURPLE ORB!", 0xFFE082FF, 1.0f)
                            shakeMag = max(shakeMag, 7.5f)
                            sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.80f)
                        }
                    } else if (e.enemyKind == EnemyKind.BLACK_PANTHER || e.enemyKind == EnemyKind.KALA_HATH || e.enemyKind == EnemyKind.KAIFU || e.enemyKind == EnemyKind.AGNAMAAN || e.enemyKind == EnemyKind.ICE_DEVIL || e.enemyKind == EnemyKind.KIRMADA_VAMPIRE || e.enemyKind == EnemyKind.MASKED_SOLDIER || e.enemyKind == EnemyKind.BAD_WITCH || e.enemyKind == EnemyKind.MAKKHICHOOS || e.enemyKind == EnemyKind.SKANDI || e.enemyKind == EnemyKind.KAAL_SAINIK || e.enemyKind == EnemyKind.VAMBIRE_GHOST) {
                        // Black Panther claw leap, Kala Hath sword/fist, Kaifu Ninja, & Agnamaan ferocious claw strikes!
                        if (!e.attackHitDone && e.moveTime >= bossWindup && e.moveTime <= 0.30f) {
                            val inFrontOrClose = dx * e.facing >= -0.55f
                            if (inFrontOrClose && dist <= 3.15f && abs(py - e.y) <= 1.95f) {
                                e.attackHitDone = true
                                applyDamageToPlayer(e.weaponDamage, knockDir = e.facing, fromSpike = false)
                            }
                        }
                    } else if (e.enemyKind == EnemyKind.DAMYAN) {
                        // Damyan (9 ft) fires a target-locked blazing GREEN LASER BEAM from the crystal staff in his hand!
                        if (!e.attackHitDone && e.moveTime >= bossWindup) {
                            e.attackHitDone = true
                            val bossBaseH = 2.15f * e.bodyScale
                            val originX = e.x + e.facing * (bossBaseH * 0.30f)
                            val originY = e.y + bossBaseH * 0.818f
                            val playerMidY = if (pMove == MoveId.CROUCH) py + 0.48f else py + 0.88f

                            val closeRange = abs(px - e.x) <= bossBaseH * 0.90f && abs(py - e.y) <= 2.6f
                            val aimDx = (px - originX).let { raw ->
                                if (e.facing > 0f) raw.coerceAtLeast(0.8f) else raw.coerceAtMost(-0.8f)
                            }
                            val aimDy = (playerMidY - originY)
                            val rayLen = kotlin.math.sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.01f)
                            val dirX = aimDx / rayLen
                            val dirY = aimDy / rayLen
                            val beamReach = (rayLen + 1.5f).coerceIn(2.6f, 11.0f)
                            val endX = originX + dirX * beamReach
                            val endY = (originY + dirY * beamReach).coerceAtLeast(0.18f)

                            laserBeams.add(
                                LaserBeamEffect(
                                    originX = originX,
                                    originY = originY,
                                    endX = endX,
                                    endY = endY,
                                    life = 0.38f,
                                    maxLife = 0.38f,
                                    facing = e.facing,
                                    colorHex = 0xFF00E676,
                                    outerColorHex = 0xAA00B248,
                                    sparkColorHex = 0xFFB9F6CA
                                )
                            )
                            spawnSparks(originX, originY, 18, 0xFF00E676, heavy = true)
                            shockwaves.add(ShockwaveRing(originX, originY, 0f, 0.28f, 1.25f, 0xFF00E676))
                            spawnCallout(originX, originY + 0.52f, "GREEN LASER!", 0xFF69F0AE, 1.04f)
                            shakeMag = max(shakeMag, 9.5f)
                            sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.86f)

                            val segX = endX - originX
                            val segY = endY - originY
                            val segLenSq = (segX * segX + segY * segY).coerceAtLeast(0.0001f)
                            val tProj = (((px - originX) * segX + (playerMidY - originY) * segY) / segLenSq).coerceIn(0f, 1f)
                            val closestX = originX + segX * tProj
                            val closestY = originY + segY * tProj
                            val distToBeam = kotlin.math.hypot(px - closestX, playerMidY - closestY)
                            if (closeRange || distToBeam <= 0.98f) {
                                spawnSparks(px, playerMidY, 16, 0xFF00E676, heavy = true)
                                applyDamageToPlayer(e.weaponDamage, knockDir = e.facing, fromSpike = false)
                            }
                        }
                    } else {
                        // Kirmada unleashes a target-locked blazing yellow LASER BEAM from his skull axe!
                        if (!e.attackHitDone && e.moveTime >= bossWindup) {
                            e.attackHitDone = true
                            val bossBaseH = 2.15f * e.bodyScale
                            val originX = e.x + e.facing * (bossBaseH * 0.85f)
                            val originY = e.y + (bossBaseH * 0.777f) / 0.85f
                            val playerMidY = if (pMove == MoveId.CROUCH) py + 0.48f else py + 0.88f

                            val closeRange = abs(px - e.x) <= bossBaseH * 0.95f && abs(py - e.y) <= 2.6f
                            val aimDx = (px - originX).let { raw ->
                                if (e.facing > 0f) raw.coerceAtLeast(0.8f) else raw.coerceAtMost(-0.8f)
                            }
                            val aimDy = (playerMidY - originY)
                            val rayLen = kotlin.math.sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.01f)
                            val dirX = aimDx / rayLen
                            val dirY = aimDy / rayLen
                            val beamReach = (rayLen + 1.4f).coerceIn(2.4f, 10.5f)
                            val endX = originX + dirX * beamReach
                            val endY = (originY + dirY * beamReach).coerceAtLeast(0.18f)

                            laserBeams.add(LaserBeamEffect(originX, originY, endX, endY, 0.36f, 0.36f, e.facing))
                            spawnSparks(originX, originY, 16, 0xFFFFEA00, heavy = true)
                            shockwaves.add(ShockwaveRing(originX, originY, 0f, 0.26f, 1.15f, 0xFFFFEA00))
                            spawnCallout(originX, originY + 0.5f, "LASER!", 0xFFFFEA00, 1.02f)
                            shakeMag = max(shakeMag, 9.5f)
                            sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.85f)

                            val segX = endX - originX
                            val segY = endY - originY
                            val segLenSq = (segX * segX + segY * segY).coerceAtLeast(0.0001f)
                            val tProj = (((px - originX) * segX + (playerMidY - originY) * segY) / segLenSq).coerceIn(0f, 1f)
                            val closestX = originX + segX * tProj
                            val closestY = originY + segY * tProj
                            val distToBeam = kotlin.math.hypot(px - closestX, playerMidY - closestY)
                            if (closeRange || distToBeam <= 0.98f) {
                                spawnSparks(px, playerMidY, 14, 0xFFFFEA00, heavy = true)
                                applyDamageToPlayer(e.weaponDamage, knockDir = e.facing, fromSpike = false)
                            }
                        }
                    }
                } else if (e.enemyKind.isAlien()) {
                    // Alien fires an aimed plasma blaster shot from the gun in its hand (12 HP dmg)!
                    if (!e.attackHitDone && e.moveTime >= 0.16f) {
                        e.attackHitDone = true
                        val alienBaseH = 2.15f * e.bodyScale
                        val originX = e.x + e.facing * (alienBaseH * 0.55f)
                        val originY = e.y + alienBaseH * 0.50f
                        val playerMidY = if (pMove == MoveId.CROUCH) py + 0.45f else py + 0.86f
                        val aimDx = (px - originX).let { raw ->
                            if (e.facing > 0f) raw.coerceAtLeast(0.65f) else raw.coerceAtMost(-0.65f)
                        }
                        val aimDy = playerMidY - originY
                        val aimLen = kotlin.math.sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.01f)
                        val bulletSpeed = 11.2f
                        val boltColor = when (e.enemyKind) {
                            EnemyKind.ALIEN_BLUE -> 0xFF40C4FF
                            EnemyKind.ALIEN_RED -> 0xFFFF5252
                            else -> 0xFF69F0AE
                        }
                        alienBullets.add(
                            AlienBulletProjectile(
                                x = originX,
                                y = originY,
                                vx = (aimDx / aimLen) * bulletSpeed,
                                vy = (aimDy / aimLen) * bulletSpeed,
                                life = 1.45f,
                                maxLife = 1.45f,
                                damage = e.weaponDamage,
                                colorHex = boltColor
                            )
                        )
                        e.vx = -e.facing * 1.4f
                        spawnSparks(originX, originY, 8, boltColor, heavy = false)
                        shockwaves.add(ShockwaveRing(originX, originY, 0f, 0.18f, 0.48f, boltColor))
                        sound.play(SoundEngine.Sfx.WHOOSH_LIGHT, 0.72f)
                    }
                } else {
                    // Daanav / Zombie / Petra Soldier / Bazir / Kaifu's Soldier (fist & kick) / Masked Soldier (Bhala spear) melee strike!
                    if (!e.attackHitDone && e.moveTime >= 0.22f && e.moveTime <= 0.50f) {
                        val inFrontOrClose = dx * e.facing >= -0.45f
                        val meleeReach = if (e.enemyKind == EnemyKind.MASKED_SOLDIER) 2.90f else 2.75f
                        if (inFrontOrClose && dist <= meleeReach && abs(py - e.y) <= 1.85f) {
                            e.attackHitDone = true
                            applyDamageToPlayer(e.weaponDamage, knockDir = e.facing, fromSpike = false)
                        }
                    }
                }
                val atkEnd = when {
                    e.isBoss -> 0.34f
                    e.enemyKind.isAlien() -> 0.58f
                    else -> 0.66f
                }
                if (e.moveTime >= atkEnd) {
                    e.move = if (e.grounded) MoveId.IDLE else MoveId.JUMP
                    e.moveTime = 0f
                    e.attackCooldown = if (e.isBoss) 0.25f else if (e.enemyKind.isAlien()) 1.15f else 1.05f
                }
            }
            dist < chaseRange && (!e.isBoss || bossArenaLocked) -> {
                e.alertActive = true
                e.facing = if (dx >= 0f) 1f else -1f

                // Jump/leap move when player jumps above or mid-range ambush!
                val shouldLeapToPlayer = e.grounded && e.leapCooldown <= 0f &&
                    ((py - e.y > 0.95f && dist < 4.5f) || (dist in 3.2f..5.0f && rng.nextFloat() < (if (e.isBoss) 0.018f else 0.008f)))
                val shouldDash = e.grounded && e.leapCooldown <= 0f && e.isBoss && dist in 4.2f..7.2f && rng.nextFloat() < 0.016f

                when {
                    shouldDash -> {
                        e.move = MoveId.ROLL_FWD
                        e.moveTime = 0f
                        e.vx = e.facing * (if (e.enemyKind == EnemyKind.BLACK_PANTHER) 10.4f else 8.6f)
                        e.leapCooldown = 2.0f
                        spawnDustBurst(e.x, e.y + 0.05f, 8)
                        sound.play(SoundEngine.Sfx.ROLL, 0.70f)
                    }
                    shouldLeapToPlayer -> {
                        e.vy = if (e.isBoss) 9.8f else 8.6f
                        e.vx = e.facing * (if (e.isBoss) 4.8f else 3.8f)
                        e.grounded = false
                        e.move = if (e.isBoss) MoveId.FLIP_FWD else MoveId.JUMP
                        e.moveTime = 0f
                        e.leapCooldown = if (e.isBoss) 1.8f else 3.0f
                        spawnDustBurst(e.x, e.y + 0.05f, 6)
                        sound.play(SoundEngine.Sfx.JUMP, 0.55f)
                    }
                    dist <= attackRange - 0.12f && e.attackCooldown <= 0f && e.grounded -> {
                        e.move = when {
                            !e.isBoss && e.enemyKind.isAlien() -> MoveId.PUNCH_1
                            e.enemyKind == EnemyKind.KAIFU ->
                                when (rng.nextInt(4)) {
                                    0 -> MoveId.KICK_1
                                    1 -> MoveId.KICK_2
                                    2 -> MoveId.PUNCH_2
                                    else -> MoveId.PUNCH_1
                                }
                            e.enemyKind == EnemyKind.KAIFU_SOLDIER ->
                                when (rng.nextInt(3)) {
                                    0 -> MoveId.KICK_1
                                    1 -> MoveId.PUNCH_2
                                    else -> MoveId.PUNCH_1
                                }
                            e.enemyKind == EnemyKind.MASKED_SOLDIER ->
                                if (rng.nextFloat() < 0.55f) MoveId.HEAVY_SLASH else MoveId.KICK_1
                            e.enemyKind == EnemyKind.LEOPARD ->
                                when (rng.nextInt(3)) {
                                    0 -> MoveId.KICK_1
                                    1 -> MoveId.PUNCH_2
                                    else -> MoveId.PUNCH_1
                                }
                            e.enemyKind == EnemyKind.CHEF_LEOPARD ->
                                if (rng.nextFloat() < 0.65f) MoveId.HEAVY_SLASH else MoveId.KICK_1
                            e.enemyKind == EnemyKind.AGNAMAAN ->
                                when (rng.nextInt(3)) {
                                    0 -> MoveId.HEAVY_SLASH // Ferocious double-claw swipe
                                    1 -> MoveId.PUNCH_2     // Cross claw rake
                                    else -> MoveId.PUNCH_1  // Lead claw slash
                                }
                            e.enemyKind == EnemyKind.MAKKHICHOOS ->
                                if (rng.nextFloat() < 0.7f) MoveId.HEAVY_SLASH else MoveId.PUNCH_1 // Double-headed battle axe chop
                            e.enemyKind == EnemyKind.BAD_WITCH ->
                                if (rng.nextFloat() < 0.65f) MoveId.HEAVY_SLASH else MoveId.PUNCH_2 // Cobra staff sweep
                            e.enemyKind == EnemyKind.ICE_DEVIL ->
                                when (rng.nextInt(3)) {
                                    0 -> MoveId.HEAVY_SLASH // Six-weapon fiery cleave
                                    1 -> MoveId.PUNCH_2     // Fiery mace/axe slam
                                    else -> MoveId.PUNCH_1  // Spear/trident thrust
                                }
                            e.enemyKind == EnemyKind.KAAL_SAINIK ->
                                if (rng.nextFloat() < 0.65f) MoveId.HEAVY_SLASH else MoveId.PUNCH_1 // Cobra staff strike
                            e.enemyKind == EnemyKind.SKANDI ->
                                if (rng.nextFloat() < 0.70f) MoveId.HEAVY_SLASH else MoveId.PUNCH_2 // Serpent orb staff sweep
                            e.enemyKind == EnemyKind.VAMBIRE_GHOST ->
                                if (rng.nextFloat() < 0.70f) MoveId.HEAVY_SLASH else MoveId.PUNCH_1 // Serrated halberd strike
                            e.enemyKind == EnemyKind.KIRMADA_VAMPIRE ->
                                when (rng.nextInt(3)) {
                                    0 -> MoveId.HEAVY_SLASH // Vampire winged slam
                                    1 -> MoveId.PUNCH_2     // Swoop cross claw
                                    else -> MoveId.PUNCH_1  // Demon fang strike
                                }
                            rng.nextFloat() < 0.42f -> if (rng.nextBoolean()) MoveId.KICK_1 else MoveId.KICK_2
                            else -> if (rng.nextBoolean()) MoveId.PUNCH_2 else MoveId.PUNCH_1
                        }
                        e.moveTime = 0f
                        e.attackHitDone = false
                        e.vx = if (!e.isBoss && e.enemyKind.isAlien()) 0f else e.facing * (if (isMeleeBoss) 3.8f else 2.5f)
                        e.isRunning = false
                        sound.play(SoundEngine.Sfx.WHOOSH_HEAVY, 0.55f)
                    }
                    dist > attackRange - 0.25f -> {
                        val spd = when {
                            e.enemyKind == EnemyKind.BLACK_PANTHER -> 5.4f
                            e.enemyKind == EnemyKind.AGNAMAAN -> 4.7f
                            e.enemyKind == EnemyKind.KAIFU -> 4.6f
                            e.enemyKind == EnemyKind.ICE_DEVIL -> 4.3f
                            e.isBoss -> 3.9f
                            else -> 2.75f
                        }
                        e.vx = e.facing * spd
                        e.x += e.vx * dt
                        e.isRunning = true
                        e.stridePhase += dt * (if (e.isBoss) 13.5f else 12.8f)
                        if (e.grounded) e.move = MoveId.WALK_FWD
                    }
                    else -> {
                        e.vx *= 0.78f
                        e.isRunning = false
                        if (e.grounded) e.move = MoveId.IDLE
                    }
                }
            }
            else -> {
                // Calm patrol walk between patrolMinX and patrolMaxX
                val spd = 1.2f
                e.vx = e.facing * spd
                e.x += e.vx * dt
                e.isRunning = false
                e.stridePhase += dt * 7.8f
                if (e.grounded) e.move = MoveId.WALK_FWD
                if (e.x <= e.patrolMinX) {
                    e.x = e.patrolMinX
                    e.facing = 1f
                } else if (e.x >= e.patrolMaxX) {
                    e.x = e.patrolMaxX
                    e.facing = -1f
                }
            }
        }

        // Apply horizontal drift while airborne & gravity physics
        if (!e.grounded) {
            e.x += e.vx * dt * 0.75f
            e.vy += GRAVITY * dt
            e.y += e.vy * dt
        }

        // Keep enemies within patrol arena zone (don't fall into pit traps)
        e.x = e.x.coerceIn(e.patrolMinX - 2.2f, (e.patrolMaxX + 2.2f).coerceAtMost(currentLevel.lengthX - 1.2f))
        val floor = surfaceYAt(e.x, e.y)
        if (floor != null && e.y <= floor && e.vy <= 0f) {
            if (!e.grounded && e.vy < -3.6f) {
                e.landSquashTimer = 0.16f
                spawnDustBurst(e.x, floor + 0.04f, 6)
            }
            e.y = floor
            e.vy = 0f
            e.grounded = true
            if (e.move == MoveId.JUMP || e.move == MoveId.FLIP_FWD) {
                e.move = MoveId.IDLE
                e.moveTime = 0f
            }
        }
    }

    private fun applyDamageToPlayer(dmg: Float, knockDir: Float, fromSpike: Boolean) {
        if (pIsKoDown || pInvulnTimer > 0f) return

        // Blocked by Bheem's shield!
        if (!fromSpike && pMove == MoveId.BLOCK) {
            pBlockImpactTimer = 0.28f
            pBlockCounterTimer = 0.72f
            pEnergy = min(100f, pEnergy + 12f)
            pvx = knockDir * 3.4f
            spawnSparks(px + pFacing * 0.45f, py + 0.85f, 14, 0xFF9DF2FF, heavy = false)
            shockwaves.add(ShockwaveRing(px + pFacing * 0.45f, py + 0.85f, 0f, 0.24f, 0.9f, 0xFF9DF2FF))
            spawnCallout(px, py + 1.45f, "BLOCK!", 0xFFBCEEFF, 0.98f)
            sound.play(SoundEngine.Sfx.BLOCK, 0.85f)
            onHaptic(false)
            return
        }

        pHp = max(0f, pHp - dmg)
        pFlashTimer = 0.16f
        pStunTimer = 0.26f
        pMove = MoveId.HIT_STUN_HIGH
        pMoveTime = 0f
        pvx = knockDir * 4.4f
        pInvulnTimer = 0.42f
        pCombo = 0
        spawnSparks(px, py + 0.85f, 14, 0xFFFF5E42, heavy = true)
        spawnCallout(px, py + 1.5f, "-${dmg.toInt()}", 0xFFFF5E42, 1.08f)
        shakeMag = max(shakeMag, 9.5f)
        sound.play(SoundEngine.Sfx.HIT_HEAVY, 0.82f)
        onHaptic(true)

        if (pHp <= 0f) {
            triggerPlayerKo(knockDir)
        }
        publishHud()
    }

    private fun triggerPlayerKo(knockDir: Float) {
        pIsKoDown = true
        pKoFallProgress = 0f
        pKoHasBounced = false
        pMove = MoveId.KNOCKDOWN
        pMoveTime = 0f
        pvx = knockDir * 5.2f
        pvy = 5.4f
        pGrounded = false
        koOverlayDelay = 0f
        screenFlashAlpha = 0.4f
        sound.play(SoundEngine.Sfx.KO_BOOM, 1f)
    }

    private fun completeLevel() {
        val maxLvl = AdventureStages.levelsFor(currentStageId).size
        val nextUnlock = (currentLevel.levelNumber + 1).coerceAtMost(maxLvl)
        if (nextUnlock > prefs.getUnlockedLevelForStage(currentStageId)) {
            prefs.setUnlockedLevelForStage(currentStageId, nextUnlock)
        }
        sound.play(SoundEngine.Sfx.LEVEL_CLEAR, 0.92f)
        screenFlashAlpha = 0.35f
        screen = if (currentLevel.levelNumber >= maxLvl) {
            AdventureScreenState.STAGE_COMPLETE
        } else {
            AdventureScreenState.LEVEL_CLEAR
        }
        publishHud()
    }

    private fun spawnSparks(x: Float, y: Float, count: Int, colorHex: Long, heavy: Boolean) {
        repeat(count) {
            val ang = rng.nextFloat() * 2f * PI.toFloat()
            val spd = 2.2f + rng.nextFloat() * (if (heavy) 7.2f else 4.8f)
            particles.add(
                Particle(
                    x = x, y = y,
                    vx = cos(ang) * spd, vy = sin(ang) * spd + 1.1f,
                    life = 0.25f + rng.nextFloat() * 0.20f, maxLife = 0.45f,
                    size = if (heavy) 0.045f + rng.nextFloat() * 0.03f else 0.032f + rng.nextFloat() * 0.02f,
                    colorHex = if (it % 4 == 0) 0xFFFFFFFF else colorHex,
                    kind = ParticleKind.SPARK
                )
            )
        }
    }

    private fun spawnDustBurst(x: Float, y: Float, count: Int) {
        repeat(count) {
            particles.add(
                Particle(
                    x = x + (rng.nextFloat() * 0.5f - 0.25f),
                    y = y + rng.nextFloat() * 0.08f,
                    vx = (rng.nextFloat() * 2f - 1f) * 2.0f,
                    vy = 0.4f + rng.nextFloat() * 1.1f,
                    life = 0.32f + rng.nextFloat() * 0.24f,
                    maxLife = 0.56f,
                    size = 0.09f + rng.nextFloat() * 0.08f,
                    colorHex = 0xFFE3D3B3,
                    kind = ParticleKind.DUST
                )
            )
        }
    }

    private fun spawnCallout(x: Float, y: Float, text: String, colorHex: Long, scale: Float) {
        callouts.add(FloatingCallout(x, y, text, 0.72f, 0.72f, colorHex, scale))
    }

    private fun updateParticles(dt: Float) {
        var i = particles.size - 1
        while (i >= 0) {
            val p = particles[i]
            p.life -= dt
            if (p.life <= 0f) particles.removeAt(i)
            else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                if (p.kind == ParticleKind.SPARK) p.vy -= 14f * dt
            }
            i--
        }
    }

    private fun stepCompanions(dt: Float) {
        if (screen != AdventureScreenState.PLAYING) {
            for (c in companions) {
                c.move = MoveId.IDLE
            }
            return
        }
        companions.forEachIndexed { idx, c ->
            c.attackCooldown = max(0f, c.attackCooldown - dt)
            c.moveTime += dt

            val nearbyEnemy = enemies
                .filter { !it.isKoDown && (!it.isBoss || bossArenaLocked) && abs(it.x - c.x) <= 3.6f && abs(it.y - c.y) <= 2.2f }
                .minByOrNull { abs(it.x - c.x) }

            val blockingEnemy = enemies.filter { !it.isKoDown }.minByOrNull { it.x }
            val barrierLimit = when {
                blockingEnemy == null -> currentLevel.lengthX + 0.5f
                blockingEnemy.isBoss -> currentLevel.lengthX - 1.1f
                else -> (blockingEnemy.x + 1.55f).coerceAtMost(currentLevel.lengthX + 0.5f)
            }
            val formationX = (px - pFacing * (1.15f + idx * 0.92f)).coerceIn(
                if (bossArenaLocked) currentLevel.lengthX - 12.0f else 0.5f,
                barrierLimit
            )

            if (nearbyEnemy != null && abs(nearbyEnemy.x - px) <= 6.2f) {
                val distToEnemy = abs(nearbyEnemy.x - c.x)
                val attackReach = if (c.usesSpear) 2.45f else 1.88f
                val chaseStopDist = if (c.usesSpear) 1.95f else 1.45f
                c.facing = if (nearbyEnemy.x >= c.x) 1f else -1f
                if (distToEnemy <= attackReach && c.attackCooldown <= 0f) {
                    if (c.usesSpear) {
                        c.move = MoveId.HEAVY_SLASH
                        c.moveTime = 0f
                        c.attackCooldown = 0.78f
                        c.vx = c.facing * 2.5f
                        sound.play(SoundEngine.Sfx.WHOOSH_HEAVY, 0.56f)
                        applyDamageToEnemyFromCompanion(nearbyEnemy, c.fistDamage, c.facing)
                    } else {
                        val isKick = c.useKickNext
                        c.useKickNext = !isKick
                        c.move = if (isKick) {
                            if ((idx + rng.nextInt(2)) % 2 == 0) MoveId.KICK_1 else MoveId.KICK_2
                        } else {
                            if ((idx + rng.nextInt(2)) % 2 == 0) MoveId.PUNCH_1 else MoveId.PUNCH_2
                        }
                        c.moveTime = 0f
                        c.attackCooldown = 0.75f
                        c.vx = c.facing * (if (isKick) 2.3f else 2.0f)
                        sound.play(
                            if (isKick) SoundEngine.Sfx.WHOOSH_HEAVY else SoundEngine.Sfx.WHOOSH_LIGHT,
                            0.52f
                        )
                        applyDamageToEnemyFromCompanion(
                            nearbyEnemy,
                            if (isKick) c.kickDamage else c.fistDamage,
                            c.facing
                        )
                    }
                } else if (distToEnemy > chaseStopDist && (!c.move.isAttack || c.moveTime >= 0.28f)) {
                    c.vx = c.facing * RUN_SPEED * 0.95f
                    c.x += c.vx * dt
                    c.stridePhase += dt * 13.5f
                    if (c.grounded) c.move = MoveId.WALK_FWD
                } else if (c.move.isAttack && c.moveTime >= 0.30f) {
                    c.move = if (c.grounded) MoveId.IDLE else MoveId.JUMP
                    c.moveTime = 0f
                }
            } else {
                val dx = formationX - c.x
                if (c.move.isAttack && c.moveTime >= 0.30f) {
                    c.move = if (c.grounded) MoveId.IDLE else MoveId.JUMP
                    c.moveTime = 0f
                }
                if (!c.move.isAttack) {
                    if (abs(dx) > 0.22f) {
                        c.facing = if (dx >= 0f) 1f else -1f
                        val catchUpSpeed = if (abs(dx) > 4.0f) RUN_SPEED * 1.25f else RUN_SPEED * 0.96f
                        c.vx = c.facing * catchUpSpeed
                        c.x += c.vx * dt
                        c.stridePhase += dt * 13.8f
                        if (c.grounded) c.move = MoveId.WALK_FWD
                    } else {
                        c.vx *= 0.78f
                        if (c.grounded) {
                            c.move = MoveId.IDLE
                            c.facing = pFacing
                        }
                    }
                }
            }

            // Smart companion jumping: jump over pit traps ahead or leap up when Bheem jumps!
            val pitAhead = currentLevel.pits.any { pit ->
                val lookX = c.x + c.facing * 0.75f
                lookX >= pit.startX - 0.15f && lookX <= pit.endX + 0.15f
            }
            val needHighJump = py - c.y > 0.75f && abs(px - c.x) < 3.6f && !pGrounded
            if (c.grounded && (pitAhead || needHighJump)) {
                c.vy = JUMP_VEL * 0.96f
                c.grounded = false
                c.move = MoveId.JUMP
                c.moveTime = 0f
            }

            val prevY = c.y
            c.vy += GRAVITY * dt
            c.y += c.vy * dt
            val landedY = findLandingSurface(c.x, prevY, c.y, c.vy)
            if (landedY != null) {
                c.y = landedY
                c.vy = 0f
                c.grounded = true
                if (c.move == MoveId.JUMP) {
                    c.move = MoveId.IDLE
                    c.moveTime = 0f
                }
            } else if (c.y <= -3.2f) {
                // Warp safely beside Bheem if caught in a chasm
                c.x = (px - pFacing * 0.9f).coerceAtLeast(0.8f)
                c.y = py + 0.35f
                c.vy = 0f
                c.grounded = false
            } else {
                c.grounded = false
            }
        }
    }

    private fun updateAmbientLeaves(dt: Float) {
        for (p in ambientLeaves) {
            p.x += (p.vx + sin(worldTime * 1.8f + p.size * 70f) * 0.3f) * dt
            p.y += p.vy * dt
            if (p.y < -0.2f || p.x < -8f) {
                p.x = camX + 9f + rng.nextFloat() * 4f
                p.y = 3.6f + rng.nextFloat() * 3.0f
            }
        }
    }

    private fun updateShockwaves(dt: Float) {
        var i = shockwaves.size - 1
        while (i >= 0) {
            val s = shockwaves[i]
            s.life += dt
            if (s.life >= s.maxLife) shockwaves.removeAt(i)
            i--
        }
    }

    private fun updateCallouts(dt: Float) {
        var i = callouts.size - 1
        while (i >= 0) {
            val c = callouts[i]
            c.life -= dt
            c.y += 0.72f * dt
            if (c.life <= 0f) callouts.removeAt(i)
            i--
        }
    }

    private fun updateLaserBeams(dt: Float) {
        var i = laserBeams.size - 1
        while (i >= 0) {
            val b = laserBeams[i]
            b.life -= dt
            if (b.life <= 0f) laserBeams.removeAt(i)
            i--
        }
    }

    private fun updatePurpleOrbs(dt: Float) {
        val playerMidY = if (pMove == MoveId.CROUCH) py + 0.45f else py + 0.88f
        var i = purpleOrbs.size - 1
        while (i >= 0) {
            val orb = purpleOrbs[i]
            orb.life -= dt
            orb.x += orb.vx * dt
            orb.y += orb.vy * dt
            if (rng.nextFloat() < 0.55f) {
                particles.add(
                    Particle(
                        x = orb.x + (rng.nextFloat() - 0.5f) * 0.2f,
                        y = orb.y + (rng.nextFloat() - 0.5f) * 0.2f,
                        vx = -orb.vx * 0.16f + (rng.nextFloat() - 0.5f) * 1.4f,
                        vy = (rng.nextFloat() - 0.5f) * 1.4f,
                        life = 0.22f,
                        maxLife = 0.22f,
                        size = 0.045f,
                        colorHex = if (rng.nextFloat() < 0.5f) 0xFFD54FFF else 0xFF9C27B0,
                        kind = ParticleKind.SPARK
                    )
                )
            }
            val hitPlayer = !pIsKoDown && abs(orb.x - px) <= 0.78f && abs(orb.y - playerMidY) <= 0.88f
            if (hitPlayer) {
                spawnSparks(orb.x, orb.y, 18, 0xFFD54FFF, heavy = true)
                shockwaves.add(ShockwaveRing(orb.x, orb.y, 0f, 0.30f, 1.1f, 0xFFD54FFF))
                applyDamageToPlayer(orb.damage, knockDir = if (orb.vx >= 0f) 1f else -1f, fromSpike = false)
                purpleOrbs.removeAt(i)
            } else if (orb.life <= 0f || orb.y <= 0.04f) {
                spawnSparks(orb.x, orb.y.coerceAtLeast(0.08f), 10, 0xFFD54FFF, heavy = false)
                purpleOrbs.removeAt(i)
            }
            i--
        }
    }

    private fun updateAlienBullets(dt: Float) {
        val playerMidY = if (pMove == MoveId.CROUCH) py + 0.45f else py + 0.86f
        var i = alienBullets.size - 1
        while (i >= 0) {
            val b = alienBullets[i]
            b.life -= dt
            b.x += b.vx * dt
            b.y += b.vy * dt
            if (rng.nextFloat() < 0.35f) {
                particles.add(
                    Particle(
                        x = b.x,
                        y = b.y,
                        vx = -b.vx * 0.12f,
                        vy = (rng.nextFloat() - 0.5f) * 0.9f,
                        life = 0.16f,
                        maxLife = 0.16f,
                        size = 0.032f,
                        colorHex = b.colorHex,
                        kind = ParticleKind.SPARK
                    )
                )
            }
            val hitPlayer = !pIsKoDown && abs(b.x - px) <= 0.70f && abs(b.y - playerMidY) <= 0.82f
            if (hitPlayer) {
                spawnSparks(b.x, b.y, 14, b.colorHex, heavy = true)
                shockwaves.add(ShockwaveRing(b.x, b.y, 0f, 0.22f, 0.75f, b.colorHex))
                applyDamageToPlayer(b.damage, knockDir = if (b.vx >= 0f) 1f else -1f, fromSpike = false)
                alienBullets.removeAt(i)
            } else if (b.life <= 0f || b.y <= 0.05f) {
                spawnSparks(b.x, b.y.coerceAtLeast(0.08f), 6, b.colorHex, heavy = false)
                alienBullets.removeAt(i)
            }
            i--
        }
    }

    private fun transformKirmadaSoulToKirmada(e: AdventureEnemy) {
        e.transformedToKirmada = true
        e.enemyKind = EnemyKind.KIRMADA
        e.name = "KIRMADA"
        e.bodyScale = KIRMADA_BODY_SCALE
        e.stanceBodyFraction = KIRMADA_STANCE_BODY_FRACTION
        // Keep same remaining HP (< 100), same 200 maxHp, and same 20 HP hit damage!
        e.transformAnimTimer = 0.70f
        e.flashTimer = 0.32f
        e.stunTimer = 0.42f
        e.vx = 0f
        e.move = MoveId.IDLE
        e.moveTime = 0f
        e.attackCooldown = 0.70f
        e.blockTimer = 0f

        val centerY = e.y + 1.55f * e.bodyScale
        spawnSparks(e.x, centerY, 32, 0xFFD54FFF, heavy = true)
        spawnSparks(e.x, centerY, 24, 0xFFFFEA00, heavy = true)
        shockwaves.add(ShockwaveRing(e.x, centerY, 0f, 0.46f, 2.4f, 0xFFD54FFF))
        shockwaves.add(ShockwaveRing(e.x, centerY, 0f, 0.38f, 1.8f, 0xFFFFEA00))
        spawnCallout(e.x, e.y + 2.45f * e.bodyScale, "KIRMADA AWAKENS!", 0xFFFFEA00, 1.32f)
        screenFlashAlpha = 0.48f
        shakeMag = max(shakeMag, 14f)
        sound.play(SoundEngine.Sfx.ROUND_GONG, 0.95f)
        sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.85f)
        onHaptic(true)
    }

    private fun transformMayandriToBlackPanther(e: AdventureEnemy) {
        e.transformedToKirmada = true
        e.enemyKind = EnemyKind.BLACK_PANTHER
        e.name = "BLACK PANTHER"
        e.bodyScale = BLACK_PANTHER_BODY_SCALE
        e.stanceBodyFraction = 1.0f
        e.weaponDamage = BLACK_PANTHER_HIT_DMG
        e.transformAnimTimer = 0.70f
        e.flashTimer = 0.32f
        e.stunTimer = 0.35f
        e.vx = 0f
        e.move = MoveId.IDLE
        e.moveTime = 0f
        e.attackCooldown = 0.25f
        e.blockTimer = 0f

        val centerY = e.y + 1.35f * e.bodyScale
        spawnSparks(e.x, centerY, 30, 0xFFD54FFF, heavy = true)
        spawnSparks(e.x, centerY, 20, 0xFF333333, heavy = true)
        shockwaves.add(ShockwaveRing(e.x, centerY, 0f, 0.44f, 2.2f, 0xFFD54FFF))
        spawnCallout(e.x, e.y + 2.25f * e.bodyScale, "BLACK PANTHER!", 0xFFE040FB, 1.30f)
        screenFlashAlpha = 0.45f
        shakeMag = max(shakeMag, 13f)
        sound.play(SoundEngine.Sfx.ROUND_GONG, 0.90f)
        sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.85f)
        onHaptic(true)
    }

    private fun buildSnapshot(): AdventureHudSnapshot {
        val hero = selectedHero
        val stage = AdventureStages.byId(currentStageId)
        val safeMaxHp = pMaxHp.coerceAtLeast(1f)
        val bosses = enemies.filter { it.isBoss }
        val primaryBoss = bosses.firstOrNull { !it.isKoDown } ?: bosses.firstOrNull()
        val secondaryBoss = if (bosses.size > 1) {
            bosses.filter { it.id != primaryBoss?.id }.firstOrNull { !it.isKoDown }
        } else null
        return AdventureHudSnapshot(
            screen = screen,
            stageId = stage.id,
            stageName = stage.name,
            stagePosterRes = stage.posterRes,
            selectedHeroId = hero.id,
            heroName = hero.name,
            heroPortraitRes = hero.portraitRes,
            unlockedHeroIds = prefs.unlockedHeroIds,
            activeTeammateIds = prefs.activeTeammateIds,
            heroBonusHpMap = prefs.getAllHeroBonusHp(),
            levelNumber = currentLevel.levelNumber,
            levelTitle = currentLevel.title,
            levelSubtitle = currentLevel.subtitle,
            unlockedLevel = prefs.getUnlockedLevelForStage(stage.id),
            arena = currentLevel.arena,
            hpCurrent = kotlin.math.ceil(pHp).toInt().coerceAtLeast(0),
            hpMax = safeMaxHp.toInt(),
            hpRatio = (pHp / safeMaxHp).coerceIn(0f, 1f),
            trailHpRatio = (pTrailHp / safeMaxHp).coerceIn(0f, 1f),
            energyRatio = (pEnergy / 100f).coerceIn(0f, 1f),
            coinsCollected = coinsCollected,
            levelTotalCoins = levelTotalCoins,
            totalSavedCoins = prefs.totalCoins,
            burstStartOwned = prefs.burstStartOwned,
            shieldStartOwned = prefs.shieldStartOwned,
            laddoosEaten = laddoosEaten,
            daanavsDefeated = daanavsDefeated,
            daanavsTotal = enemies.size,
            progressRatio = (px / currentLevel.lengthX).coerceIn(0f, 1f),
            comboCount = pCombo,
            score = score,
            isBossLevel = currentLevel.isBossLevel,
            bossActive = bossArenaLocked && primaryBoss != null && !primaryBoss.isKoDown,
            bossName = primaryBoss?.name ?: "KIRMADA",
            bossHpCurrent = kotlin.math.ceil(primaryBoss?.hp ?: 0f).toInt().coerceAtLeast(0),
            bossHpMax = (primaryBoss?.maxHp ?: KIRMADA_MAX_HP).toInt(),
            bossHpRatio = if (primaryBoss != null && primaryBoss.maxHp > 0f) (primaryBoss.hp / primaryBoss.maxHp).coerceIn(0f, 1f) else 0f,
            secondBossActive = bossArenaLocked && secondaryBoss != null && !secondaryBoss.isKoDown,
            secondBossName = secondaryBoss?.name ?: "",
            secondBossHpCurrent = kotlin.math.ceil(secondaryBoss?.hp ?: 0f).toInt().coerceAtLeast(0),
            secondBossHpMax = (secondaryBoss?.maxHp ?: KIRMADA_MAX_HP).toInt(),
            secondBossHpRatio = if (secondaryBoss != null && secondaryBoss.maxHp > 0f) (secondaryBoss.hp / secondaryBoss.maxHp).coerceIn(0f, 1f) else 0f,
            bossDefeated = bossDefeated,
            soundEnabled = prefs.soundEnabled,
            hapticsEnabled = prefs.hapticsEnabled
        )
    }

    private fun publishHud() {
        _hudState.value = buildSnapshot()
    }
}
