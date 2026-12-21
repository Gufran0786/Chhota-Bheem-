package com.example.game.engine

import com.example.game.audio.SoundEngine
import com.example.game.data.GamePreferences
import com.example.game.model.AfterimageSample
import com.example.game.model.ArenaId
import com.example.game.model.CharacterStyle
import com.example.game.model.Difficulty
import com.example.game.model.DojoOpponents
import com.example.game.model.FighterPose
import com.example.game.model.FloatingCallout
import com.example.game.model.GameHudSnapshot
import com.example.game.model.GameMode
import com.example.game.model.HeadgearStyle
import com.example.game.model.HeroProfile
import com.example.game.model.HitZone
import com.example.game.model.InputAction
import com.example.game.model.LimbSource
import com.example.game.model.MatchWinner
import com.example.game.model.MoveCatalog
import com.example.game.model.MoveId
import com.example.game.model.OpponentProfile
import com.example.game.model.Particle
import com.example.game.model.ParticleKind
import com.example.game.model.PlayableHeroes
import com.example.game.model.ShockwaveRing
import com.example.game.model.TrailSample
import com.example.game.model.Vec2
import com.example.game.model.WeaponType
import com.example.game.physics.SkeletonPoser
import com.example.game.physics.VerletRagdoll
import com.example.game.physics.VerletScarf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class FighterEntity(
    val isPlayer: Boolean,
    var weapon: WeaponType,
    var headgear: HeadgearStyle,
    var bodyScale: Float,
    var accentHex: Long,
    var style: CharacterStyle = CharacterStyle.BHEEM,
    var spriteFacesRight: Boolean = true,
    var stanceSpriteRes: Int? = null,
    var punchSpriteRes: Int? = null,
    var kickSpriteRes: Int? = null,
    var tintHex: Long? = null,
    var stanceBodyFraction: Float = 1.0f,
    var fistDamageOverride: Float? = null,
    var kickDamageOverride: Float? = null,
    var weaponDamageOverride: Float? = null
) {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var facing: Float = 1f // +1 right, -1 left
    var grounded: Boolean = true

    var hp: Float = 100f
    var maxHp: Float = 100f
    var trailHp: Float = 100f
    var energy: Float = 0f

    var move: MoveId = MoveId.IDLE
    var moveTime: Float = 0f
    var moveHitConfirmed: Boolean = false
    var stunTimer: Float = 0f
    var knockdownTimer: Float = 0f
    var invulnTimer: Float = 0f
    var flashTimer: Float = 0f
    var comboCount: Int = 0
    var comboResetTimer: Float = 0f
    var queuedAction: InputAction? = null
    var queuedActionTimer: Float = 0f
    var afterimageCooldown: Float = 0f
    var lastTrailTip: Vec2? = null
    var lastTrailBase: Vec2? = null

    // Rich CGI animation timers (KO ground fall/bounce, block shield flare, guard counter, landing squash)
    var isKoDown: Boolean = false
    var koFallProgress: Float = 0f
    var koHasBounced: Boolean = false
    var blockImpactTimer: Float = 0f
    var blockCounterReadyTimer: Float = 0f
    var landSquashTimer: Float = 0f
    var kdHasBounced: Boolean = false

    var pose: FighterPose = SkeletonPoser.idleStance(0f, weapon)
    val scarf = VerletScarf(nodeCount = 9, segLen = 0.088f)
    val ragdoll = VerletRagdoll()

    // AI state
    var aiThinkTimer: Float = 0.25f
    var aiMoveX: Float = 0f
    var aiMoveY: Float = 0f
    var aiBlocking: Boolean = false

    fun resetForRound(startX: Float, startFacing: Float, hpAmount: Float) {
        x = startX
        y = 0f
        vx = 0f
        vy = 0f
        facing = startFacing
        grounded = true
        maxHp = hpAmount
        hp = hpAmount
        trailHp = hpAmount
        energy = (energy * 0.45f).coerceIn(0f, 100f)
        move = MoveId.IDLE
        moveTime = 0f
        moveHitConfirmed = false
        stunTimer = 0f
        knockdownTimer = 0f
        invulnTimer = 0f
        flashTimer = 0f
        comboCount = 0
        comboResetTimer = 0f
        queuedAction = null
        queuedActionTimer = 0f
        lastTrailTip = null
        lastTrailBase = null
        isKoDown = false
        koFallProgress = 0f
        koHasBounced = false
        blockImpactTimer = 0f
        blockCounterReadyTimer = 0f
        landSquashTimer = 0f
        kdHasBounced = false
        ragdoll.deactivate()
        pose = SkeletonPoser.idleStance(0f, weapon)
        scarf.reset(toWorld(pose.neck), facing)
        aiThinkTimer = 0.25f
        aiMoveX = 0f
        aiMoveY = 0f
        aiBlocking = false
    }

    fun toWorld(local: Vec2): Vec2 = Vec2(x + local.x * facing * bodyScale, y + local.y * bodyScale)
}

class CombatEngine(
    private val prefs: GamePreferences,
    private val sound: SoundEngine,
    private val onHaptic: (heavy: Boolean) -> Unit
) {
    companion object {
        const val ARENA_HALF_WIDTH = 5.45f
        private const val FIXED_DT = 1f / 120f
        private const val GRAVITY = -23.5f
        private const val PLAYER_WALK_FWD = 3.85f
        private const val PLAYER_WALK_BACK = 3.05f
        private const val JUMP_VEL = 9.45f
        private const val BODY_MIN_DIST = 0.72f
        private const val INPUT_BUFFER_TIME = 0.16f
    }

    private val rng = Random(System.currentTimeMillis())

    var mode: GameMode = GameMode.MENU
        private set
    var selectedHeroId: String = prefs.selectedHeroId
        private set
    val currentHero: HeroProfile
        get() {
            val savedId = prefs.selectedHeroId
            val candidate = PlayableHeroes.firstOrNull { it.id == savedId }
            return if (candidate != null && prefs.isHeroUnlocked(candidate.id)) candidate
            else PlayableHeroes.first()
        }

    var selectedArena: ArenaId = prefs.selectedArena
        private set
    var selectedWeapon: WeaponType = prefs.selectedWeapon
        private set
    var selectedDifficulty: Difficulty = prefs.selectedDifficulty
        private set
    var opponentIndex: Int = prefs.unlockedStage.coerceIn(0, DojoOpponents.lastIndex)
        private set

    val currentOpponent: OpponentProfile
        get() = DojoOpponents[opponentIndex.coerceIn(0, DojoOpponents.lastIndex)]

    val player = FighterEntity(
        isPlayer = true,
        weapon = if (currentHero.locksWeapon) currentHero.defaultWeapon else selectedWeapon,
        headgear = currentHero.headgear,
        bodyScale = currentHero.bodyScale,
        accentHex = currentHero.accentHex,
        style = currentHero.style,
        spriteFacesRight = currentHero.spriteFacesRight,
        stanceSpriteRes = currentHero.stanceSpriteRes,
        punchSpriteRes = currentHero.punchSpriteRes,
        kickSpriteRes = currentHero.kickSpriteRes,
        tintHex = null,
        stanceBodyFraction = currentHero.stanceBodyFraction,
        fistDamageOverride = currentHero.fistDamage,
        kickDamageOverride = currentHero.kickDamage
    )
    val enemy = FighterEntity(
        isPlayer = false,
        weapon = currentOpponent.weapon,
        headgear = currentOpponent.headgear,
        bodyScale = currentOpponent.bodyScale,
        accentHex = currentOpponent.accentHex,
        style = currentOpponent.style,
        spriteFacesRight = currentOpponent.spriteFacesRight,
        stanceSpriteRes = currentOpponent.stanceSpriteRes,
        punchSpriteRes = currentOpponent.punchSpriteRes,
        kickSpriteRes = currentOpponent.kickSpriteRes,
        tintHex = currentOpponent.tintHex,
        stanceBodyFraction = currentOpponent.stanceBodyFraction,
        fistDamageOverride = currentOpponent.fistDamage,
        kickDamageOverride = currentOpponent.kickDamage,
        weaponDamageOverride = currentOpponent.weaponDamage
    )

    val particles = ArrayList<Particle>(140)
    val shockwaves = ArrayList<ShockwaveRing>(16)
    val callouts = ArrayList<FloatingCallout>(12)
    val trails = ArrayList<TrailSample>(64)
    val afterimages = ArrayList<AfterimageSample>(24)
    val ambientPetals = ArrayList<Particle>(32)

    // Camera state (in world meters)
    var camX: Float = 0f
        private set
    var camY: Float = 1.15f
        private set
    var camZoom: Float = 0.96f
        private set
    var shakeMag: Float = 0f
        private set
    var shakeOffsetX: Float = 0f
        private set
    var shakeOffsetY: Float = 0f
        private set
    var worldTime: Float = 0f
        private set
    var screenFlashAlpha: Float = 0f
        private set

    // Input state from UI controls
    @Volatile
    var joyX: Float = 0f
    @Volatile
    var joyY: Float = 0f
    @Volatile
    var blockHeld: Boolean = false

    // Round & match state
    private var accumulator = 0f
    private var hitstopTimer = 0f
    private var timeScale = 1f
    private var modeTimer = 0f
    private var roundTimerSec = 99f
    private var roundNumber = 1
    private var playerRoundsWon = 0
    private var enemyRoundsWon = 0
    private var playerScore = 0
    private var enemyScore = 0
    private var matchMaxCombo = 0
    private var matchHeadHits = 0
    private var bannerTitle = ""
    private var bannerSubtitle = ""
    private var winner = MatchWinner.NONE
    private var hudPublishTimer = 0f
    private var lastFrameTick = 0

    // Public observable HUD state (published ~20Hz or immediately on discrete changes)
    private val _hudState = MutableStateFlow(buildSnapshot())
    val hudState: StateFlow<GameHudSnapshot> = _hudState.asStateFlow()

    // Frame invalidation counter & thread-safe callout snapshots for 3D overlay
    @Volatile
    var renderTick: Long = 0L
        private set
    @Volatile
    var calloutSnapshots: List<FloatingCallout> = emptyList()
        private set

    init {
        sound.enabled = prefs.soundEnabled
        seedAmbientPetals()
        setupAmbientMenuDuel()
        publishHud()
    }

    private fun seedAmbientPetals() {
        ambientPetals.clear()
        val color = when (selectedArena) {
            ArenaId.CLIFF -> 0xFFFFF2CC
            ArenaId.BAMBOO -> 0xFFB5C784
            ArenaId.CRIMSON -> 0xFFF7C5C8
            ArenaId.STORM -> 0xFFD9ECFF
            ArenaId.DHOLAKPUR -> 0xFFFFF3C4
            ArenaId.PATLIPUTRA -> 0xFFA8DCD4
            ArenaId.PETRA -> 0xFFFFDDA0
            ArenaId.MAYANAGARI -> 0xFFFF9AE6
            ArenaId.SHAOLIN -> 0xFFFFCCD5
            ArenaId.KATHMANDU -> 0xFFEAF6FF
            ArenaId.HANUMAN -> 0xFFE0FFF2
            ArenaId.DAMYAN -> 0xFFFFDF88
            ArenaId.RISE_KIRMADA -> 0xFFFFB48A
        }
        repeat(24) {
            ambientPetals.add(
                Particle(
                    x = rng.nextFloat() * 14f - 7f,
                    y = rng.nextFloat() * 5.2f + 0.3f,
                    vx = -(0.55f + rng.nextFloat() * 0.65f),
                    vy = -(0.28f + rng.nextFloat() * 0.38f),
                    life = 10f,
                    maxLife = 10f,
                    size = 0.045f + rng.nextFloat() * 0.04f,
                    colorHex = color,
                    kind = ParticleKind.PETAL
                )
            )
        }
    }

    private fun applyHeroToPlayer(hero: HeroProfile) {
        player.style = hero.style
        player.spriteFacesRight = hero.spriteFacesRight
        player.stanceSpriteRes = hero.stanceSpriteRes
        player.punchSpriteRes = hero.punchSpriteRes
        player.kickSpriteRes = hero.kickSpriteRes
        player.tintHex = null
        player.stanceBodyFraction = hero.stanceBodyFraction
        player.headgear = hero.headgear
        player.bodyScale = hero.bodyScale
        player.accentHex = hero.accentHex
        player.fistDamageOverride = hero.fistDamage
        player.kickDamageOverride = hero.kickDamage
        player.weaponDamageOverride = null
        player.weapon = if (hero.locksWeapon) hero.defaultWeapon else selectedWeapon
    }

    private fun applyOpponentToEnemy(opp: OpponentProfile) {
        enemy.style = opp.style
        enemy.spriteFacesRight = opp.spriteFacesRight
        enemy.stanceSpriteRes = opp.stanceSpriteRes
        enemy.punchSpriteRes = opp.punchSpriteRes
        enemy.kickSpriteRes = opp.kickSpriteRes
        enemy.tintHex = opp.tintHex
        enemy.stanceBodyFraction = opp.stanceBodyFraction
        enemy.headgear = opp.headgear
        enemy.bodyScale = opp.bodyScale
        enemy.accentHex = opp.accentHex
        enemy.fistDamageOverride = opp.fistDamage
        enemy.kickDamageOverride = opp.kickDamage
        enemy.weaponDamageOverride = opp.weaponDamage
        enemy.weapon = opp.weapon
    }

    private fun effectiveHeroMaxHp(hero: HeroProfile): Float =
        hero.maxHp + prefs.getHeroBonusHp(hero.id).toFloat()

    private fun setupAmbientMenuDuel() {
        mode = GameMode.MENU
        val hero = currentHero
        val opp = currentOpponent
        applyHeroToPlayer(hero)
        applyOpponentToEnemy(opp)
        player.resetForRound(-2.1f, 1f, effectiveHeroMaxHp(hero))
        enemy.resetForRound(2.1f, -1f, opp.maxHp)
        clearEffects()
        timeScale = 1f
        hitstopTimer = 0f
    }

    private fun clearEffects() {
        particles.clear()
        shockwaves.clear()
        callouts.clear()
        trails.clear()
        afterimages.clear()
        screenFlashAlpha = 0f
        shakeMag = 0f
    }

    fun selectHero(heroId: String) {
        val hero = PlayableHeroes.firstOrNull { it.id == heroId } ?: return
        if (!prefs.isHeroUnlocked(hero.id)) {
            if (prefs.totalCoins < hero.unlockCostCoins) return
            prefs.totalCoins -= hero.unlockCostCoins
            prefs.unlockHero(hero.id)
            sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.78f)
            onHaptic(false)
        }
        selectedHeroId = hero.id
        prefs.selectedHeroId = hero.id
        applyHeroToPlayer(hero)
        if (mode == GameMode.MENU) {
            setupAmbientMenuDuel()
        }
        publishHud()
    }

    fun syncSelectedHeroFromPrefs() {
        val hero = currentHero
        selectedHeroId = hero.id
        applyHeroToPlayer(hero)
        if (mode == GameMode.MENU) {
            setupAmbientMenuDuel()
        }
        publishHud()
    }

    fun selectWeapon(weapon: WeaponType) {
        selectedWeapon = weapon
        prefs.selectedWeapon = weapon
        if (!currentHero.locksWeapon) {
            player.weapon = weapon
        }
        publishHud()
    }

    fun selectArena(arena: ArenaId) {
        selectedArena = arena
        prefs.selectedArena = arena
        seedAmbientPetals()
        publishHud()
    }

    fun selectDifficulty(difficulty: Difficulty) {
        selectedDifficulty = difficulty
        prefs.selectedDifficulty = difficulty
        publishHud()
    }

    fun selectOpponent(index: Int) {
        opponentIndex = index.coerceIn(0, DojoOpponents.lastIndex)
        val opp = currentOpponent
        selectedArena = opp.arena
        prefs.selectedArena = opp.arena
        applyOpponentToEnemy(opp)
        seedAmbientPetals()
        if (mode == GameMode.MENU) {
            setupAmbientMenuDuel()
        }
        publishHud()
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

    fun startNewMatch(oppIdx: Int = opponentIndex) {
        opponentIndex = oppIdx.coerceIn(0, DojoOpponents.lastIndex)
        applyHeroToPlayer(currentHero)
        applyOpponentToEnemy(currentOpponent)
        player.energy = 0f
        enemy.energy = 0f
        roundNumber = 1
        playerRoundsWon = 0
        enemyRoundsWon = 0
        playerScore = 0
        enemyScore = 0
        matchMaxCombo = 0
        matchHeadHits = 0
        winner = MatchWinner.NONE
        startRound()
    }

    fun startNextOpponentMatch() {
        val nextIdx = if (opponentIndex < DojoOpponents.lastIndex) opponentIndex + 1 else 0
        val opp = DojoOpponents[nextIdx]
        selectedArena = opp.arena
        prefs.selectedArena = opp.arena
        seedAmbientPetals()
        startNewMatch(nextIdx)
    }

    fun restartCurrentRound() {
        startNewMatch(opponentIndex)
    }

    private fun startRound() {
        val hero = currentHero
        val opp = currentOpponent
        val enemyHp = if (opp.locksStats) {
            opp.maxHp
        } else {
            opp.maxHp * selectedDifficulty.enemyHpScale * (1f + opponentIndex * 0.06f)
        }
        player.resetForRound(-2.35f, 1f, effectiveHeroMaxHp(hero))
        enemy.resetForRound(2.35f, -1f, enemyHp)
        roundTimerSec = 99f
        clearEffects()
        hitstopTimer = 0f
        timeScale = 1f
        mode = GameMode.ROUND_INTRO
        modeTimer = 1.65f
        bannerTitle = "ROUND $roundNumber"
        bannerSubtitle = currentOpponent.name
        sound.play(SoundEngine.Sfx.ROUND_GONG, 0.72f)
        publishHud()
    }

    fun pauseGame() {
        if (mode == GameMode.FIGHTING || mode == GameMode.ROUND_INTRO) {
            mode = GameMode.PAUSED
            joyX = 0f
            joyY = 0f
            blockHeld = false
            publishHud()
        }
    }

    fun resumeGame() {
        if (mode == GameMode.PAUSED) {
            mode = GameMode.FIGHTING
            publishHud()
        }
    }

    fun returnToMenu() {
        joyX = 0f
        joyY = 0f
        blockHeld = false
        setupAmbientMenuDuel()
        publishHud()
    }

    fun triggerAction(action: InputAction) {
        if (mode != GameMode.FIGHTING) return
        if (action == InputAction.ROLL_LEFT) {
            tryStartRoll(player, -1f)
            return
        }
        if (action == InputAction.ROLL_RIGHT) {
            tryStartRoll(player, 1f)
            return
        }
        if (!tryExecuteAction(player, action)) {
            player.queuedAction = action
            player.queuedActionTimer = INPUT_BUFFER_TIME
        }
    }

    fun updateFrame(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        if (mode == GameMode.PAUSED) return

        // Update screen shake & flash in real time
        shakeMag = max(0f, shakeMag - dt * 36f)
        if (shakeMag > 0.1f) {
            shakeOffsetX = (rng.nextFloat() * 2f - 1f) * shakeMag
            shakeOffsetY = (rng.nextFloat() * 2f - 1f) * shakeMag
        } else {
            shakeOffsetX = 0f
            shakeOffsetY = 0f
        }
        screenFlashAlpha = max(0f, screenFlashAlpha - dt * 3.8f)

        // Real-time round intro/outro timers
        if (mode == GameMode.ROUND_INTRO) {
            modeTimer -= dt
            if (modeTimer <= 0.55f && bannerTitle != "FIGHT!") {
                bannerTitle = "FIGHT!"
                bannerSubtitle = ""
                publishHud()
            }
            if (modeTimer <= 0f) {
                mode = GameMode.FIGHTING
                bannerTitle = ""
                publishHud()
            }
        } else if (mode == GameMode.ROUND_OVER) {
            modeTimer -= dt
            timeScale = (timeScale + dt * 0.45f).coerceAtMost(1f)
            if (modeTimer <= 0f) {
                if (playerRoundsWon >= 2 || enemyRoundsWon >= 2) {
                    finalizeMatch()
                } else {
                    roundNumber++
                    startRound()
                }
            }
        }

        // Hitstop freezes physics briefly for juicy impact weight!
        if (hitstopTimer > 0f) {
            hitstopTimer = max(0f, hitstopTimer - dt)
            updateAmbientPetals(dt * 0.3f)
            renderTick++
            return
        }

        accumulator += dt * timeScale
        var steps = 0
        while (accumulator >= FIXED_DT && steps < 6) {
            stepPhysics(FIXED_DT)
            accumulator -= FIXED_DT
            steps++
        }

        hudPublishTimer += dt
        if (hudPublishTimer >= 0.045f) {
            hudPublishTimer = 0f
            publishHud()
        }
        lastFrameTick++
        renderTick++
    }

    private fun finalizeMatch() {
        mode = GameMode.MATCH_OVER
        winner = when {
            playerRoundsWon > enemyRoundsWon -> MatchWinner.PLAYER
            enemyRoundsWon > playerRoundsWon -> MatchWinner.ENEMY
            else -> MatchWinner.DRAW
        }
        if (winner == MatchWinner.PLAYER) {
            prefs.totalWins = prefs.totalWins + 1
            if (opponentIndex >= prefs.unlockedStage && opponentIndex < DojoOpponents.lastIndex) {
                prefs.unlockedStage = opponentIndex + 1
            }
            sound.play(SoundEngine.Sfx.VICTORY_CHIME, 0.85f)
            bannerTitle = "VICTORY"
            bannerSubtitle = "${currentOpponent.name} DEFEATED"
        } else if (winner == MatchWinner.ENEMY) {
            sound.play(SoundEngine.Sfx.DEFEAT_CHORD, 0.80f)
            bannerTitle = "DEFEATED"
            bannerSubtitle = "TRAIN & STRIKE AGAIN"
        } else {
            bannerTitle = "DRAW"
            bannerSubtitle = "HONORABLE STALEMATE"
        }
        if (matchMaxCombo > prefs.bestCombo) {
            prefs.bestCombo = matchMaxCombo
        }
        publishHud()
    }

    private fun stepPhysics(dt: Float) {
        worldTime += dt

        // Update trailing damage bars smoothly
        player.trailHp = moveTrailHp(player.trailHp, player.hp, dt)
        enemy.trailHp = moveTrailHp(enemy.trailHp, enemy.hp, dt)

        // Update ambient petals
        updateAmbientPetals(dt)

        if (mode == GameMode.MENU) {
            // Live AI sparring on the sunlit title screen
            updateAi(player, enemy, dt, ambient = true)
            updateAi(enemy, player, dt, ambient = true)
            // Keep both alive during ambient menu duel
            if (player.hp < player.maxHp * 0.35f) player.hp = player.maxHp
            if (enemy.hp < enemy.maxHp * 0.35f) enemy.hp = enemy.maxHp
        } else if (mode == GameMode.FIGHTING) {
            roundTimerSec = max(0f, roundTimerSec - dt)
            if (roundTimerSec <= 0f) {
                resolveTimeUp()
                return
            }
            updatePlayerControl(dt)
            updateAi(enemy, player, dt, ambient = false)
        } else {
            // Idle during intro / round over / match over
            player.aiMoveX = 0f
            player.aiMoveY = 0f
        }

        // Step fighters
        stepFighter(player, enemy, dt)
        stepFighter(enemy, player, dt)

        // Separate overlapping fighters
        separateFighters()

        // Combat collision checks
        if (mode == GameMode.FIGHTING || mode == GameMode.MENU) {
            checkAttackCollision(player, enemy)
            checkAttackCollision(enemy, player)
        }

        // Update effects
        updateParticles(dt)
        updateShockwaves(dt)
        updateCallouts(dt)
        updateTrails(dt)
        updateAfterimages(dt)

        // Smooth dynamic camera
        val midX = ((player.x + enemy.x) * 0.5f).coerceIn(-ARENA_HALF_WIDTH * 0.42f, ARENA_HALF_WIDTH * 0.42f)
        val dist = abs(player.x - enemy.x)
        val giantZoomOffset = if (enemy.bodyScale >= 1.5f) -0.14f else 0f
        val targetZoom = when {
            mode == GameMode.ROUND_OVER && timeScale < 0.8f -> (1.18f + giantZoomOffset).coerceAtLeast(0.95f)
            dist < 2.2f -> (1.04f + giantZoomOffset).coerceAtLeast(0.84f)
            dist < 4.2f -> (0.94f + giantZoomOffset).coerceAtLeast(0.76f)
            else -> (0.86f + giantZoomOffset).coerceAtLeast(0.72f)
        }
        val targetY = 1.12f + max(player.y, enemy.y) * 0.25f
        val camLerp = 1f - kotlin.math.exp(-7.5f * dt)
        camX += (midX - camX) * camLerp
        camY += (targetY - camY) * camLerp
        camZoom += (targetZoom - camZoom) * camLerp
    }

    private fun moveTrailHp(current: Float, target: Float, dt: Float): Float {
        return if (current > target) max(target, current - 36f * dt) else target
    }

    private fun updatePlayerControl(dt: Float) {
        if (player.queuedAction != null) {
            player.queuedActionTimer -= dt
            if (player.queuedActionTimer <= 0f) {
                player.queuedAction = null
            } else if (tryExecuteAction(player, player.queuedAction!!)) {
                player.queuedAction = null
            }
        }

        if (player.ragdoll.active || player.stunTimer > 0f || player.knockdownTimer > 0f) return
        if (player.move.isAttack || player.move == MoveId.ROLL_FWD || player.move == MoveId.ROLL_BACK || player.move == MoveId.GET_UP) return

        val jx = joyX
        val jy = joyY
        val movingForward = jx * player.facing > 0.26f
        val movingBack = jx * player.facing < -0.26f

        if (player.grounded) {
            when {
                blockHeld -> {
                    player.move = MoveId.BLOCK
                    player.vx *= 0.72f
                }
                jy > 0.58f -> {
                    player.vy = JUMP_VEL
                    player.grounded = false
                    player.moveTime = 0f
                    player.vx = jx * 4.4f
                    player.move = when {
                        movingForward -> MoveId.FLIP_FWD
                        movingBack -> MoveId.FLIP_BACK
                        else -> MoveId.JUMP
                    }
                    spawnDustBurst(player.x, 0.04f, 6)
                    sound.play(SoundEngine.Sfx.WHOOSH_LIGHT, 0.45f)
                }
                jy < -0.52f -> {
                    player.move = MoveId.CROUCH
                    player.vx *= 0.78f
                }
                movingBack -> {
                    // Holding back smoothly blocks if opponent is attacking nearby, otherwise walks back
                    val dist = abs(enemy.x - player.x)
                    val enemyThreat = enemy.move.isAttack && dist < 3.6f
                    if (enemyThreat) {
                        player.move = MoveId.BLOCK
                        player.vx *= 0.75f
                    } else {
                        player.move = MoveId.WALK_BACK
                        player.vx = -player.facing * PLAYER_WALK_BACK
                    }
                }
                movingForward -> {
                    player.move = MoveId.WALK_FWD
                    player.vx = player.facing * PLAYER_WALK_FWD
                }
                else -> {
                    player.move = MoveId.IDLE
                    player.vx *= 0.74f
                }
            }
        }
    }

    private fun tryStartRoll(f: FighterEntity, worldDir: Float) {
        if (f.ragdoll.active || f.stunTimer > 0f || f.knockdownTimer > 0f || !f.grounded) return
        if (f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK || f.move == MoveId.SHADOW_DASH) return
        val isFwd = worldDir * f.facing >= 0f
        f.move = if (isFwd) MoveId.ROLL_FWD else MoveId.ROLL_BACK
        f.moveTime = 0f
        f.invulnTimer = 0.28f
        f.vx = worldDir * 7.6f
        spawnDustBurst(f.x, 0.04f, 7)
        if (mode == GameMode.FIGHTING) sound.play(SoundEngine.Sfx.ROLL, 0.7f)
    }

    private fun tryExecuteAction(f: FighterEntity, action: InputAction): Boolean {
        if (f.ragdoll.active || f.stunTimer > 0f || f.knockdownTimer > 0f) return false
        if (f.move == MoveId.GET_UP || f.move == MoveId.THROW_SLAM || f.move == MoveId.SHADOW_DASH) return false

        val inAir = !f.grounded
        val opp = if (f.isPlayer) enemy else player
        val dist = abs(opp.x - f.x)
        val inputX = if (f.isPlayer) joyX else f.aiMoveX
        val inputY = if (f.isPlayer) joyY else f.aiMoveY
        val fwd = inputX * f.facing > 0.35f
        val back = inputX * f.facing < -0.35f
        val down = inputY < -0.45f

        if (action == InputAction.SHADOW) {
            if (f.energy >= 100f && f.grounded) {
                f.energy = 0f
                startMove(f, MoveId.SHADOW_DASH)
                f.invulnTimer = 0.22f
                screenFlashAlpha = 0.24f
                if (mode == GameMode.FIGHTING) sound.play(SoundEngine.Sfx.SHADOW_DASH, 0.95f)
                spawnCallout(f.x, f.y + 2.15f, "SHADOW!", 0xFF45D9E8, 1.2f)
                return true
            }
            return false
        }

        if (action == InputAction.THROW) {
            if (f.grounded && dist < 1.38f && !opp.ragdoll.active && opp.knockdownTimer <= 0f) {
                startMove(f, MoveId.THROW_SLAM)
                return true
            }
            // Fall through to punch if out of throw range
            return startContextualPunch(f, inAir, fwd, back, down)
        }

        // Allow chaining combos near end of active / start of recovery!
        if (f.move.isAttack) {
            val spec = MoveCatalog[f.move] ?: return false
            val canChain = f.moveTime >= (spec.startup + spec.active * 0.65f)
            if (!canChain) return false
            val chain = spec.chainNext
            if (action == InputAction.PUNCH && (f.move == MoveId.PUNCH_1 || f.move == MoveId.PUNCH_2) && chain != null) {
                startMove(f, chain)
                return true
            }
            if (action == InputAction.KICK && f.move == MoveId.KICK_1 && chain != null) {
                startMove(f, chain)
                return true
            }
            if (action == InputAction.KICK && (f.move == MoveId.PUNCH_1 || f.move == MoveId.PUNCH_2)) {
                startMove(f, MoveId.PUSH_KICK)
                return true
            }
            return false
        }

        // Block Counter strike! Pressing Punch right after blocking launches a snappy counter punch!
        if (action == InputAction.PUNCH && f.blockCounterReadyTimer > 0f && f.grounded) {
            f.blockCounterReadyTimer = 0f
            startMove(f, MoveId.PUNCH_3)
            spawnCallout(f.x, f.y + 1.85f * f.bodyScale, "COUNTER!", 0xFFFFE066, 1.15f)
            shockwaves.add(ShockwaveRing(f.x + f.facing * 0.4f, f.y + 1.1f * f.bodyScale, 0f, 0.25f, 1.1f, 0xFFFFE066))
            return true
        }

        return when (action) {
            InputAction.PUNCH -> startContextualPunch(f, inAir, fwd, back, down)
            InputAction.KICK -> startContextualKick(f, inAir, fwd, down)
            else -> false
        }
    }

    private fun startContextualPunch(f: FighterEntity, inAir: Boolean, fwd: Boolean, back: Boolean, down: Boolean): Boolean {
        val nextMove = when {
            inAir -> MoveId.AIR_SLASH
            down -> MoveId.UPPERCUT
            back -> MoveId.HEAVY_SLASH
            fwd && abs((if (f.isPlayer) enemy else player).x - f.x) < 1.15f -> MoveId.THROW_SLAM
            else -> MoveId.PUNCH_1
        }
        startMove(f, nextMove)
        return true
    }

    private fun startContextualKick(f: FighterEntity, inAir: Boolean, fwd: Boolean, down: Boolean): Boolean {
        val nextMove = when {
            inAir -> MoveId.FLYING_KICK
            down -> MoveId.SWEEP
            fwd -> MoveId.PUSH_KICK
            else -> MoveId.KICK_1
        }
        startMove(f, nextMove)
        return true
    }

    private fun startMove(f: FighterEntity, id: MoveId) {
        f.move = id
        f.moveTime = 0f
        f.moveHitConfirmed = false
        f.lastTrailTip = null
        f.lastTrailBase = null
        val spec = MoveCatalog[id]
        if (spec != null) {
            f.vx = f.facing * spec.lungeVelX
            if (mode == GameMode.FIGHTING) {
                if (spec.isHeavy) sound.play(SoundEngine.Sfx.WHOOSH_HEAVY, 0.72f)
                else sound.play(SoundEngine.Sfx.WHOOSH_LIGHT, 0.6f)
            }
        }
    }

    private fun stepFighter(f: FighterEntity, other: FighterEntity, dt: Float) {
        if (f.flashTimer > 0f) f.flashTimer = max(0f, f.flashTimer - dt)
        if (f.invulnTimer > 0f) f.invulnTimer = max(0f, f.invulnTimer - dt)
        if (f.blockImpactTimer > 0f) f.blockImpactTimer = max(0f, f.blockImpactTimer - dt)
        if (f.blockCounterReadyTimer > 0f) f.blockCounterReadyTimer = max(0f, f.blockCounterReadyTimer - dt)
        if (f.landSquashTimer > 0f) f.landSquashTimer = max(0f, f.landSquashTimer - dt)
        if (f.comboResetTimer > 0f) {
            f.comboResetTimer -= dt
            if (f.comboResetTimer <= 0f) f.comboCount = 0
        }

        // Dramatic K.O. ground launch, bounce, and stay-flat-on-the-ground physics!
        if (f.isKoDown) {
            f.move = MoveId.KNOCKDOWN
            f.moveTime += dt
            f.koFallProgress = (f.koFallProgress + dt * 1.9f).coerceAtMost(1f)
            if (!f.grounded || f.vy > 0f) {
                f.vy += GRAVITY * dt
                f.y += f.vy * dt
            }
            f.x += f.vx * dt
            f.vx *= if (f.grounded) 0.84f else 0.992f
            if (f.y <= 0f) {
                f.y = 0f
                if (!f.koHasBounced) {
                    f.koHasBounced = true
                    f.vy = 2.65f
                    f.vx *= 0.42f
                    f.grounded = false
                    spawnDustBurst(f.x, 0.05f, 16)
                    shakeMag = max(shakeMag, 12f)
                    if (mode == GameMode.ROUND_OVER) sound.play(SoundEngine.Sfx.HIT_HEAVY, 0.72f)
                } else {
                    f.vy = 0f
                    f.grounded = true
                }
            }
            f.x = f.x.coerceIn(-ARENA_HALF_WIDTH, ARENA_HALF_WIDTH)
            return
        }

        // Ragdoll fallback if ever activated elsewhere
        if (f.ragdoll.active) {
            f.ragdoll.step(dt, ARENA_HALF_WIDTH)
            val pelvis = f.ragdoll.pelvisWorld
            f.x = pelvis.x
            f.y = 0f
            f.pose = f.ragdoll.toLocalPose(f.x, f.y, f.facing, f.bodyScale)
            f.scarf.step(f.ragdoll.headWorld, f.facing, worldTime, dt, extraWindX = -f.vx * 0.6f)
            return
        }

        // Move timer & state transitions
        f.moveTime += dt

        if (f.stunTimer > 0f) {
            f.stunTimer = max(0f, f.stunTimer - dt)
            if (f.stunTimer <= 0f && f.knockdownTimer <= 0f && f.grounded) {
                f.move = MoveId.IDLE
                f.moveTime = 0f
            }
        } else if (f.knockdownTimer > 0f) {
            f.knockdownTimer = max(0f, f.knockdownTimer - dt)
            if (f.knockdownTimer <= 0f && f.hp > 0f) {
                f.move = MoveId.GET_UP
                f.moveTime = 0f
                f.invulnTimer = 0.35f
                f.kdHasBounced = false
                spawnDustBurst(f.x, 0.04f, 6)
            }
        } else if (f.move == MoveId.GET_UP && f.moveTime >= 0.44f) {
            f.move = MoveId.IDLE
            f.moveTime = 0f
            f.landSquashTimer = 0.14f
        } else if ((f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK) && f.moveTime >= 0.38f) {
            f.move = MoveId.IDLE
            f.moveTime = 0f
            f.vx *= 0.35f
        } else if (f.move.isAttack) {
            val spec = MoveCatalog[f.move]
            val speed = if (f.move == MoveId.PUNCH_1 || f.move == MoveId.PUNCH_2 || f.move == MoveId.PUNCH_3 || f.move == MoveId.HEAVY_SLASH) f.weapon.speedScale else 1f
            if (spec != null && f.moveTime * speed >= spec.totalDuration) {
                f.move = if (f.grounded) MoveId.IDLE else MoveId.JUMP
                f.moveTime = 0f
                f.lastTrailTip = null
            }
        }

        // Auto-face opponent when neutral
        if (f.grounded && !f.move.isAttack && f.move != MoveId.ROLL_FWD && f.move != MoveId.ROLL_BACK && f.stunTimer <= 0f && f.knockdownTimer <= 0f) {
            if (other.x > f.x + 0.08f) f.facing = 1f
            else if (other.x < f.x - 0.08f) f.facing = -1f
        }

        // Physics integration
        val prevY = f.y
        if (!f.grounded || f.vy > 0f) {
            f.vy += GRAVITY * dt
            f.y += f.vy * dt
        }
        f.x += f.vx * dt

        // Friction & drag
        val friction = when {
            !f.grounded -> 0.996f
            f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK -> 0.965f
            f.move == MoveId.SHADOW_DASH -> 0.955f
            f.move == MoveId.WALK_FWD || f.move == MoveId.WALK_BACK -> 0.92f
            f.move == MoveId.KNOCKDOWN -> 0.86f
            else -> 0.87f
        }
        f.vx *= friction

        // Ground landing
        if (f.y <= 0f) {
            f.y = 0f
            if (!f.grounded && f.vy < -3.2f) {
                spawnDustBurst(f.x, 0.04f, if (f.knockdownTimer > 0f) 11 else 7)
                f.landSquashTimer = 0.16f
                if (f.knockdownTimer > 0f && !f.kdHasBounced) {
                    f.kdHasBounced = true
                    f.vy = 2.0f
                    f.grounded = false
                    shakeMag = max(shakeMag, 6.5f)
                    if (mode == GameMode.FIGHTING) sound.play(SoundEngine.Sfx.HIT_LIGHT, 0.55f)
                    return
                }
            }
            f.vy = 0f
            f.grounded = true
            if (f.move == MoveId.JUMP || f.move == MoveId.FLIP_FWD || f.move == MoveId.FLIP_BACK || f.move == MoveId.AIR_SLASH || f.move == MoveId.FLYING_KICK) {
                f.move = if (f.knockdownTimer > 0f) MoveId.KNOCKDOWN else MoveId.IDLE
                f.moveTime = 0f
            }
        }

        // Arena boundary walls
        if (f.x < -ARENA_HALF_WIDTH) {
            f.x = -ARENA_HALF_WIDTH
            if (f.vx < -3.2f) f.vx = -f.vx * 0.42f else f.vx = 0f
        } else if (f.x > ARENA_HALF_WIDTH) {
            f.x = ARENA_HALF_WIDTH
            if (f.vx > 3.2f) f.vx = -f.vx * 0.42f else f.vx = 0f
        }

        // Evaluate smooth skeletal pose
        val effectiveMoveTime = if (f.move.isAttack && f.weapon != WeaponType.FISTS) f.moveTime * f.weapon.speedScale else f.moveTime
        val targetPose = SkeletonPoser.evaluatePose(f.move, effectiveMoveTime, worldTime, f.weapon)
        val blendRate = when {
            f.move.isAttack -> 28f
            f.stunTimer > 0f -> 24f
            f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK -> 32f
            else -> 16f
        }
        val blend = (1f - kotlin.math.exp(-blendRate * dt)).coerceIn(0f, 1f)
        f.pose = SkeletonPoser.lerpPose(f.pose, targetPose, blend)

        // Step flowing scarf physics
        val scarfAnchor = f.toWorld(f.pose.neck)
        f.scarf.step(scarfAnchor, f.facing, worldTime, dt, extraWindX = -f.vx * 0.52f)

        // Emit weapon / limb trails & Shadow Dash afterimages
        if (f.move.isAttack) {
            val spec = MoveCatalog[f.move]
            if (spec != null && effectiveMoveTime >= spec.startup * 0.65f && effectiveMoveTime <= spec.startup + spec.active + 0.04f) {
                val (baseLocal, tipLocal) = when (spec.limb) {
                    LimbSource.WEAPON_TIP -> SkeletonPoser.getWeaponTipLocal(f.pose, f.weapon)
                    LimbSource.LEAD_HAND -> f.pose.lElbow to f.pose.lHand
                    LimbSource.REAR_HAND -> f.pose.rElbow to f.pose.rHand
                    LimbSource.LEAD_FOOT, LimbSource.REAR_FOOT -> f.pose.rKnee to f.pose.rFoot
                    LimbSource.BODY -> f.pose.pelvis to f.pose.chest
                }
                val baseW = f.toWorld(baseLocal)
                val tipW = f.toWorld(tipLocal)
                val prevTip = f.lastTrailTip
                val prevBase = f.lastTrailBase
                if (prevTip != null && prevBase != null) {
                    val col = when {
                        f.move == MoveId.SHADOW_DASH -> 0xFF45D9E8
                        f.isPlayer -> 0xFFFFD885
                        else -> f.accentHex
                    }
                    trails.add(TrailSample(prevTip, tipW, 0f, if (spec.isHeavy) 0.16f else 0.11f, col))
                }
                f.lastTrailTip = tipW
                f.lastTrailBase = baseW
            }
        }

        // Shadow Dash & Roll afterimages
        if (f.move == MoveId.SHADOW_DASH || f.move == MoveId.FLIP_FWD || f.move == MoveId.FLIP_BACK) {
            f.afterimageCooldown -= dt
            if (f.afterimageCooldown <= 0f) {
                f.afterimageCooldown = if (f.move == MoveId.SHADOW_DASH) 0.028f else 0.06f
                afterimages.add(
                    AfterimageSample(
                        worldX = f.x,
                        worldY = f.y,
                        facing = f.facing,
                        pose = f.pose,
                        age = 0f,
                        maxAge = if (f.move == MoveId.SHADOW_DASH) 0.24f else 0.16f,
                        colorHex = if (f.move == MoveId.SHADOW_DASH) 0xFF45D9E8 else 0xFF141012
                    )
                )
            }
        }

        // Subtle landing puff safety
        if (prevY > 0.02f && f.y == 0f) {
            spawnDustBurst(f.x, 0.02f, 4)
        }
    }

    private fun separateFighters() {
        if (player.ragdoll.active || enemy.ragdoll.active) return
        if (player.move == MoveId.ROLL_FWD || player.move == MoveId.ROLL_BACK ||
            enemy.move == MoveId.ROLL_FWD || enemy.move == MoveId.ROLL_BACK ||
            player.move == MoveId.SHADOW_DASH || enemy.move == MoveId.SHADOW_DASH
        ) return

        val verticalGap = abs(player.y - enemy.y)
        if (verticalGap > 1.25f) return

        val dx = enemy.x - player.x
        val absDx = abs(dx)
        if (absDx < BODY_MIN_DIST) {
            val push = (BODY_MIN_DIST - absDx) * 0.5f
            val dir = if (dx >= 0f) 1f else -1f
            player.x = (player.x - dir * push).coerceIn(-ARENA_HALF_WIDTH, ARENA_HALF_WIDTH)
            enemy.x = (enemy.x + dir * push).coerceIn(-ARENA_HALF_WIDTH, ARENA_HALF_WIDTH)
        }
    }

    private fun checkAttackCollision(attacker: FighterEntity, defender: FighterEntity) {
        if (!attacker.move.isAttack || attacker.moveHitConfirmed || attacker.ragdoll.active) return
        if (defender.ragdoll.active || defender.invulnTimer > 0f || defender.knockdownTimer > 0f) return

        val spec = MoveCatalog[attacker.move] ?: return
        val speed = if (attacker.weapon != WeaponType.FISTS) attacker.weapon.speedScale else 1f
        val t = attacker.moveTime * speed
        if (t < spec.startup || t > spec.startup + spec.active) return

        // Compute world strike segment
        val (pBase, pTip) = when (spec.limb) {
            LimbSource.WEAPON_TIP -> {
                val (b, tip) = SkeletonPoser.getWeaponTipLocal(attacker.pose, attacker.weapon)
                attacker.toWorld(b) to attacker.toWorld(tip)
            }
            LimbSource.LEAD_HAND -> attacker.toWorld(attacker.pose.lElbow) to attacker.toWorld(attacker.pose.lHand)
            LimbSource.REAR_HAND -> attacker.toWorld(attacker.pose.rElbow) to attacker.toWorld(attacker.pose.rHand)
            LimbSource.LEAD_FOOT -> attacker.toWorld(attacker.pose.lKnee) to attacker.toWorld(attacker.pose.lFoot)
            LimbSource.REAR_FOOT -> attacker.toWorld(attacker.pose.rKnee) to attacker.toWorld(attacker.pose.rFoot)
            LimbSource.BODY -> attacker.toWorld(attacker.pose.pelvis) to attacker.toWorld(attacker.pose.chest)
        }

        // Check weapon clash if defender is also actively attacking with blade/staff
        if (defender.move.isAttack && !defender.moveHitConfirmed) {
            val dSpec = MoveCatalog[defender.move]
            if (dSpec != null) {
                val dT = defender.moveTime * (if (defender.weapon != WeaponType.FISTS) defender.weapon.speedScale else 1f)
                if (dT >= dSpec.startup * 0.7f && dT <= dSpec.startup + dSpec.active) {
                    val (_, dTipLocal) = SkeletonPoser.getWeaponTipLocal(defender.pose, defender.weapon)
                    val dTip = defender.toWorld(dTipLocal)
                    if ((pTip - dTip).length() < 0.72f) {
                        attacker.moveHitConfirmed = true
                        defender.moveHitConfirmed = true
                        attacker.vx = -attacker.facing * 3.8f
                        defender.vx = -defender.facing * 3.8f
                        val cx = (pTip.x + dTip.x) * 0.5f
                        val cy = (pTip.y + dTip.y) * 0.5f
                        spawnSparks(cx, cy, 18, 0xFFFFF0A8, heavy = true)
                        shockwaves.add(ShockwaveRing(cx, cy, 0f, 0.28f, 1.3f, 0xFFFFE082))
                        spawnCallout(cx, cy + 0.45f, "CLASH!", 0xFFFFE082, 1.05f)
                        hitstopTimer = 0.068f
                        shakeMag = max(shakeMag, 9f)
                        if (mode == GameMode.FIGHTING) {
                            sound.play(SoundEngine.Sfx.BLADE_CLASH, 0.9f)
                            onHaptic(true)
                        }
                        return
                    }
                }
            }
        }

        // Defender hurtboxes
        val headW = defender.toWorld(defender.pose.head)
        val chestW = defender.toWorld(defender.pose.chest)
        val pelvisW = defender.toWorld(defender.pose.pelvis)
        val kneeW = defender.toWorld(defender.pose.rKnee)

        // Tall-villain & weapon-laser hit accuracy (ensures 9 ft Kirmada & 6 ft Daanav hit 4 ft Bheem cleanly!)
        val isKirmadaLaser = attacker.stanceSpriteRes == com.example.R.drawable.sprite_kirmada_stance &&
            spec.limb == LimbSource.WEAPON_TIP
        val dxToTarget = defender.x - attacker.x
        val facingTarget = dxToTarget * attacker.facing >= -0.35f
        val distX = abs(dxToTarget)
        val verticalDiff = abs((defender.y + defender.bodyScale * 0.85f) - (attacker.y + attacker.bodyScale * 0.85f))
        val laserHit = isKirmadaLaser && facingTarget && distX <= 7.2f &&
            (defender.y - attacker.y) <= 3.2f
        val tallMeleeHit = !attacker.isPlayer && facingTarget && !isKirmadaLaser &&
            attacker.bodyScale > defender.bodyScale + 0.15f &&
            distX <= (if (attacker.weapon != WeaponType.FISTS) 2.55f else 2.05f * (attacker.bodyScale / 1.15f).coerceIn(1f, 1.38f)) &&
            abs(defender.y - attacker.y) <= 1.85f

        val headHit = distPointToSegment(headW, pBase, pTip) <= (0.24f + spec.hitRadius * 0.62f)
        val bodyHit = distPointToSegment(chestW, pBase, pTip) <= (0.28f + spec.hitRadius * 0.68f) ||
            distPointToSegment(pelvisW, pBase, pTip) <= (0.27f + spec.hitRadius * 0.65f) ||
            laserHit || tallMeleeHit
        val legHit = distPointToSegment(kneeW, pBase, pTip) <= (0.26f + spec.hitRadius * 0.65f)

        // Realistic height dodging: crouch dodges high, jump dodges low sweep
        val dodgedHigh = spec.hitZone == HitZone.HIGH && defender.move == MoveId.CROUCH && !headHit && !laserHit
        val dodgedLow = spec.hitZone == HitZone.LOW && !defender.grounded && defender.y > 0.34f
        if (dodgedHigh || dodgedLow) return

        if (!headHit && !bodyHit && !legHit) return

        attacker.moveHitConfirmed = true
        val impactPoint = when {
            headHit -> headW
            bodyHit -> chestW
            else -> kneeW
        }

        val isBlocked = (defender.move == MoveId.BLOCK ||
            (defender.move == MoveId.WALK_BACK && spec.hitZone != HitZone.LOW)) &&
            spec.id != MoveId.THROW_SLAM &&
            !defender.stunTimer.let { it > 0f }

        val isKickMove = spec.id == MoveId.KICK_1 || spec.id == MoveId.KICK_2 ||
            spec.id == MoveId.PUSH_KICK || spec.id == MoveId.SWEEP || spec.id == MoveId.FLYING_KICK
        val isFistMove = spec.id == MoveId.PUNCH_1 || spec.id == MoveId.PUNCH_2 ||
            spec.id == MoveId.PUNCH_3 || spec.id == MoveId.HEAVY_SLASH ||
            spec.id == MoveId.UPPERCUT || spec.id == MoveId.AIR_SLASH

        val customBaseDmg = when {
            attacker.weaponDamageOverride != null && attacker.weapon != WeaponType.FISTS -> attacker.weaponDamageOverride
            isKickMove && attacker.kickDamageOverride != null -> attacker.kickDamageOverride
            isFistMove && attacker.fistDamageOverride != null -> attacker.fistDamageOverride
            attacker.weaponDamageOverride != null -> attacker.weaponDamageOverride
            else -> null
        }

        val dmgScale = if (customBaseDmg == null && spec.limb == LimbSource.WEAPON_TIP) attacker.weapon.damageScale else 1f
        val headBonus = if (customBaseDmg == null && headHit && !isBlocked) 1.32f else 1f
        val baseDmg = (customBaseDmg ?: spec.damage) * dmgScale * headBonus

        if (isBlocked) {
            val chip = baseDmg * spec.blockChipRatio
            defender.hp = max(1f, defender.hp - chip)
            defender.vx = attacker.facing * (spec.knockbackX * 0.62f)
            defender.blockImpactTimer = 0.28f
            defender.blockCounterReadyTimer = 0.68f
            defender.energy = min(100f, defender.energy + 8f)
            attacker.energy = min(100f, attacker.energy + 5f)
            spawnSparks(impactPoint.x, impactPoint.y, 14, 0xFFFFF0B3, heavy = false)
            shockwaves.add(ShockwaveRing(impactPoint.x, impactPoint.y, 0f, 0.24f, 0.88f, 0xFF9DF2FF))
            if (mode == GameMode.FIGHTING) {
                spawnCallout(impactPoint.x, impactPoint.y + 0.42f, "BLOCK!", 0xFFBCEEFF, 0.95f)
            }
            hitstopTimer = spec.hitstopSec * 0.72f
            shakeMag = max(shakeMag, spec.screenShake * 0.48f)
            if (mode == GameMode.FIGHTING) {
                sound.play(SoundEngine.Sfx.BLOCK, 0.82f)
                onHaptic(false)
            }
            return
        }

        // Clean hit!
        val wasCounter = defender.move.isAttack
        val finalDmg = if (customBaseDmg != null) baseDmg else baseDmg * (if (wasCounter) 1.18f else 1f)
        defender.hp = max(0f, defender.hp - finalDmg)
        defender.flashTimer = 0.14f

        attacker.energy = min(100f, attacker.energy + spec.energyGain)
        defender.energy = min(100f, defender.energy + spec.energyGain * 0.78f)
        attacker.comboCount++
        attacker.comboResetTimer = 1.85f
        if (mode == GameMode.FIGHTING) {
            val hitPts = (if (isKickMove || spec.isHeavy) 150 else 100) + (attacker.comboCount - 1).coerceAtLeast(0) * 50
            if (attacker.isPlayer) playerScore += hitPts else enemyScore += hitPts
        }
        if (attacker.isPlayer) {
            if (attacker.comboCount > matchMaxCombo) matchMaxCombo = attacker.comboCount
            if (headHit) matchHeadHits++
        }

        val isFatal = mode == GameMode.FIGHTING && defender.hp <= 0f
        val launchX = attacker.facing * spec.knockbackX * (if (isFatal) 1.45f else 1f)
        val launchY = if (isFatal) max(5.2f, spec.knockbackY * 1.35f) else spec.knockbackY

        if (isFatal) {
            // Dramatic K.O. launch -> hard ground slam -> bounce -> stay FLAT DOWN on the ground!
            defender.isKoDown = true
            defender.koFallProgress = 0f
            defender.koHasBounced = false
            defender.move = MoveId.KNOCKDOWN
            defender.moveTime = 0f
            defender.knockdownTimer = 99f
            defender.stunTimer = 0f
            defender.vx = launchX * 1.05f
            defender.vy = max(5.8f, launchY * 1.05f)
            defender.grounded = false
            spawnSparks(impactPoint.x, impactPoint.y, 34, 0xFFFF5E42, heavy = true)
            shockwaves.add(ShockwaveRing(impactPoint.x, impactPoint.y, 0f, 0.48f, 2.1f, 0xFFFFD97D))
            screenFlashAlpha = 0.45f
            hitstopTimer = 0.13f
            shakeMag = 22f
            timeScale = 0.28f
            sound.play(SoundEngine.Sfx.KO_BOOM, 1f)
            onHaptic(true)
            resolveRoundKo(winnerIsPlayer = attacker.isPlayer)
            return
        }

        defender.vx = launchX
        if (launchY > 0.5f) {
            defender.vy = launchY
            defender.grounded = false
        }

        if (spec.knocksDown) {
            defender.move = MoveId.KNOCKDOWN
            defender.moveTime = 0f
            defender.knockdownTimer = 0.72f
            defender.stunTimer = 0f
        } else {
            defender.move = if (spec.hitZone == HitZone.LOW) MoveId.HIT_STUN_LOW else MoveId.HIT_STUN_HIGH
            defender.moveTime = 0f
            defender.stunTimer = if (spec.isHeavy) 0.36f else 0.24f
        }

        val sparkCol = when {
            attacker.move == MoveId.SHADOW_DASH -> 0xFF45D9E8
            headHit -> 0xFFFF5E42
            spec.isHeavy -> 0xFFFFC15E
            else -> 0xFFFBE1A6
        }
        spawnSparks(impactPoint.x, impactPoint.y, if (spec.isHeavy) 20 else 12, sparkCol, heavy = spec.isHeavy)
        if (spec.isHeavy || headHit) {
            shockwaves.add(ShockwaveRing(impactPoint.x, impactPoint.y, 0f, 0.28f, 1.05f, sparkCol))
        }

        val calloutText = when {
            wasCounter && customBaseDmg == null -> "COUNTER!"
            headHit && customBaseDmg == null -> "HEAD HIT!"
            spec.id == MoveId.THROW_SLAM -> "SLAM!"
            else -> "-${finalDmg.toInt()}"
        }
        if (mode == GameMode.FIGHTING) {
            spawnCallout(impactPoint.x, impactPoint.y + 0.44f, calloutText, sparkCol, if (headHit || isKickMove) 1.15f else 1.0f)
        }

        hitstopTimer = spec.hitstopSec
        shakeMag = max(shakeMag, spec.screenShake)
        if (mode == GameMode.FIGHTING) {
            when {
                headHit -> sound.play(SoundEngine.Sfx.HIT_HEAD, 0.92f)
                spec.isHeavy -> sound.play(SoundEngine.Sfx.HIT_HEAVY, 0.88f)
                else -> sound.play(SoundEngine.Sfx.HIT_LIGHT, 0.75f)
            }
            onHaptic(spec.isHeavy || headHit)
        }
        publishHud()
    }

    private fun resolveRoundKo(winnerIsPlayer: Boolean) {
        mode = GameMode.ROUND_OVER
        modeTimer = 2.65f
        val victor = if (winnerIsPlayer) player else enemy
        victor.move = MoveId.VICTORY
        victor.moveTime = 0f
        if (winnerIsPlayer) {
            playerRoundsWon++
            playerScore += 2500
            bannerTitle = if (player.hp >= player.maxHp * 0.98f) "PERFECT!" else "K.O.!"
            bannerSubtitle = "${currentHero.name} WINS"
        } else {
            enemyRoundsWon++
            enemyScore += 2500
            bannerTitle = "K.O.!"
            bannerSubtitle = "${currentOpponent.name} WINS"
        }
        publishHud()
    }

    private fun resolveTimeUp() {
        mode = GameMode.ROUND_OVER
        modeTimer = 2.2f
        sound.play(SoundEngine.Sfx.ROUND_GONG, 0.85f)
        val pRatio = player.hp / player.maxHp
        val eRatio = enemy.hp / enemy.maxHp
        when {
            pRatio >= eRatio -> {
                playerRoundsWon++
                player.move = MoveId.VICTORY
                player.moveTime = 0f
                bannerTitle = "TIME UP"
                bannerSubtitle = "ROUND TO SHADOW"
            }
            else -> {
                enemyRoundsWon++
                enemy.move = MoveId.VICTORY
                enemy.moveTime = 0f
                bannerTitle = "TIME UP"
                bannerSubtitle = "ROUND TO ${currentOpponent.name}"
            }
        }
        publishHud()
    }

    private fun updateAi(ai: FighterEntity, target: FighterEntity, dt: Float, ambient: Boolean) {
        if (ai.ragdoll.active || ai.stunTimer > 0f || ai.knockdownTimer > 0f || ai.move == MoveId.GET_UP) return

        val diff = if (ambient) Difficulty.MASTER else selectedDifficulty
        val dx = target.x - ai.x
        val dist = abs(dx)
        val dir = if (dx >= 0f) 1f else -1f
        val isKirmadaAi = ai.stanceSpriteRes == com.example.R.drawable.sprite_kirmada_stance
        val idealRange = if (isKirmadaAi) 3.85f else (1.65f + ai.weapon.reachBonus * 0.85f)

        ai.aiThinkTimer -= dt
        if (ai.aiThinkTimer <= 0f) {
            ai.aiThinkTimer = diff.reactionDelay * (0.72f + rng.nextFloat() * 0.56f)
            ai.aiBlocking = false
            ai.aiMoveX = 0f
            ai.aiMoveY = 0f

            // Defensive reaction against incoming attacks
            if (target.move.isAttack && dist < 3.1f && rng.nextFloat() < diff.blockChance) {
                ai.aiBlocking = true
                ai.aiMoveX = -ai.facing
            } else if (!ambient && ai.energy >= 100f && dist < 4.5f && rng.nextFloat() < 0.45f) {
                tryExecuteAction(ai, InputAction.SHADOW)
                return
            } else if (dist > idealRange + 0.55f) {
                // Close distance smoothly
                if (rng.nextFloat() < 0.22f && ai.grounded) {
                    ai.aiMoveX = dir
                    tryStartRoll(ai, dir)
                    return
                }
                ai.aiMoveX = dir
            } else if (dist < 1.1f && rng.nextFloat() < 0.28f) {
                // Either throw or back-roll for space
                if (rng.nextFloat() < 0.42f && !ambient) {
                    tryExecuteAction(ai, InputAction.THROW)
                } else {
                    tryStartRoll(ai, -dir)
                }
                return
            } else {
                // Engage with varied martial-arts attacks
                val aggro = if (ambient) 0.62f else diff.aggression
                if (rng.nextFloat() < aggro) {
                    val roll = rng.nextFloat()
                    when {
                        roll < 0.34f -> {
                            ai.aiMoveX = 0f
                            ai.aiMoveY = 0f
                            tryExecuteAction(ai, InputAction.PUNCH)
                        }
                        roll < 0.54f -> {
                            ai.aiMoveX = dir
                            ai.aiMoveY = 0f
                            tryExecuteAction(ai, InputAction.KICK)
                        }
                        roll < 0.70f -> {
                            ai.aiMoveX = 0f
                            ai.aiMoveY = -0.8f
                            tryExecuteAction(ai, InputAction.KICK) // Sweep!
                        }
                        roll < 0.84f -> {
                            ai.aiMoveX = -dir
                            ai.aiMoveY = 0f
                            tryExecuteAction(ai, InputAction.PUNCH) // Heavy slash!
                        }
                        else -> {
                            ai.aiMoveX = dir
                            ai.vy = JUMP_VEL * 0.96f
                            ai.grounded = false
                            ai.move = MoveId.FLIP_FWD
                            ai.moveTime = 0f
                            ai.vx = dir * 4.6f
                        }
                    }
                } else {
                    ai.aiMoveX = if (rng.nextFloat() < 0.5f) -dir else dir * 0.5f
                }
            }
        }

        // Apply movement if neutral
        if (!ai.move.isAttack && ai.move != MoveId.ROLL_FWD && ai.move != MoveId.ROLL_BACK && ai.grounded) {
            if (ai.aiBlocking) {
                ai.move = MoveId.BLOCK
                ai.vx *= 0.76f
            } else if (ai.aiMoveX * ai.facing > 0.25f) {
                ai.move = MoveId.WALK_FWD
                ai.vx = ai.facing * (PLAYER_WALK_FWD * 0.92f)
            } else if (ai.aiMoveX * ai.facing < -0.25f) {
                ai.move = MoveId.WALK_BACK
                ai.vx = -ai.facing * (PLAYER_WALK_BACK * 0.86f)
            } else {
                ai.move = MoveId.IDLE
                ai.vx *= 0.75f
            }
        }
    }

    private fun spawnSparks(x: Float, y: Float, count: Int, colorHex: Long, heavy: Boolean) {
        repeat(count) {
            val ang = rng.nextFloat() * 2f * PI.toFloat()
            val spd = (2.6f + rng.nextFloat() * (if (heavy) 8.4f else 5.2f))
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd + 1.2f,
                    life = 0.24f + rng.nextFloat() * 0.22f,
                    maxLife = 0.46f,
                    size = if (heavy) 0.045f + rng.nextFloat() * 0.04f else 0.03f + rng.nextFloat() * 0.025f,
                    colorHex = if (it % 4 == 0) 0xFFFFFFFF else colorHex,
                    kind = ParticleKind.SPARK
                )
            )
        }
        // Dark ink droplets for Shadow Fight visual punch
        repeat(count / 3) {
            val ang = rng.nextFloat() * 2f * PI.toFloat()
            val spd = 1.8f + rng.nextFloat() * 4.5f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd + 0.8f,
                    life = 0.35f + rng.nextFloat() * 0.25f,
                    maxLife = 0.6f,
                    size = 0.045f + rng.nextFloat() * 0.045f,
                    colorHex = 0xFF0A0809,
                    kind = ParticleKind.INK
                )
            )
        }
    }

    private fun spawnDustBurst(x: Float, y: Float, count: Int) {
        repeat(count) {
            particles.add(
                Particle(
                    x = x + (rng.nextFloat() * 0.45f - 0.22f),
                    y = y + rng.nextFloat() * 0.08f,
                    vx = (rng.nextFloat() * 2f - 1f) * 2.2f,
                    vy = 0.4f + rng.nextFloat() * 1.1f,
                    life = 0.34f + rng.nextFloat() * 0.26f,
                    maxLife = 0.6f,
                    size = 0.09f + rng.nextFloat() * 0.09f,
                    colorHex = 0xFFD9CBB8,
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
            if (p.life <= 0f) {
                particles.removeAt(i)
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                when (p.kind) {
                    ParticleKind.SPARK -> {
                        p.vy -= 14f * dt
                        p.vx *= 0.96f
                    }
                    ParticleKind.INK -> {
                        p.vy -= 16f * dt
                        p.vx *= 0.95f
                    }
                    ParticleKind.DUST -> {
                        p.vx *= 0.92f
                        p.vy *= 0.94f
                    }
                    else -> Unit
                }
            }
            i--
        }
    }

    private fun updateAmbientPetals(dt: Float) {
        for (p in ambientPetals) {
            p.x += (p.vx + sin(worldTime * 1.8f + p.size * 80f) * 0.35f) * dt
            p.y += p.vy * dt
            if (p.y < -0.1f || p.x < -7.5f) {
                p.x = 7.2f + rng.nextFloat() * 1.5f
                p.y = 3.2f + rng.nextFloat() * 2.8f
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
            c.y += 0.65f * dt
            if (c.life <= 0f) callouts.removeAt(i)
            i--
        }
        calloutSnapshots = if (callouts.isEmpty()) emptyList() else callouts.map { it.copy() }
    }

    private fun updateTrails(dt: Float) {
        var i = trails.size - 1
        while (i >= 0) {
            val t = trails[i]
            val nextAge = t.age + dt
            if (nextAge >= t.maxAge) trails.removeAt(i)
            else trails[i] = t.copy(age = nextAge)
            i--
        }
    }

    private fun updateAfterimages(dt: Float) {
        var i = afterimages.size - 1
        while (i >= 0) {
            val a = afterimages[i]
            val nextAge = a.age + dt
            if (nextAge >= a.maxAge) afterimages.removeAt(i)
            else afterimages[i] = a.copy(age = nextAge)
            i--
        }
    }

    private fun distPointToSegment(p: Vec2, a: Vec2, b: Vec2): Float {
        val ab = b - a
        val lenSq = ab.x * ab.x + ab.y * ab.y
        if (lenSq < 1e-5f) return (p - a).length()
        val ap = p - a
        val t = ((ap.x * ab.x + ap.y * ab.y) / lenSq).coerceIn(0f, 1f)
        val closest = Vec2(a.x + ab.x * t, a.y + ab.y * t)
        return (p - closest).length()
    }

    private fun buildSnapshot(): GameHudSnapshot {
        val hero = currentHero
        val opp = currentOpponent
        val dist = abs(player.x - enemy.x)
        return GameHudSnapshot(
            mode = mode,
            selectedHeroId = hero.id,
            selectedArena = selectedArena,
            selectedWeapon = player.weapon,
            selectedDifficulty = selectedDifficulty,
            opponentIndex = opponentIndex,
            playerName = hero.name,
            playerTitle = hero.title,
            playerLocksWeapon = hero.locksWeapon,
            playerPortraitRes = hero.portraitRes,
            playerHpCurrent = kotlin.math.ceil(player.hp).toInt().coerceAtLeast(0),
            playerHpMax = kotlin.math.round(player.maxHp).toInt().coerceAtLeast(1),
            playerScore = playerScore,
            enemyName = opp.name,
            enemyTitle = opp.title,
            enemyPortraitRes = opp.portraitRes,
            enemyHpCurrent = kotlin.math.ceil(enemy.hp).toInt().coerceAtLeast(0),
            enemyHpMax = kotlin.math.round(enemy.maxHp).toInt().coerceAtLeast(1),
            enemyScore = enemyScore,
            playerHp = (player.hp / player.maxHp).coerceIn(0f, 1f),
            playerTrailHp = (player.trailHp / player.maxHp).coerceIn(0f, 1f),
            enemyHp = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f),
            enemyTrailHp = (enemy.trailHp / enemy.maxHp).coerceIn(0f, 1f),
            playerEnergy = (player.energy / 100f).coerceIn(0f, 1f),
            enemyEnergy = (enemy.energy / 100f).coerceIn(0f, 1f),
            playerRoundsWon = playerRoundsWon,
            enemyRoundsWon = enemyRoundsWon,
            roundNumber = roundNumber,
            roundTimer = kotlin.math.ceil(roundTimerSec).toInt().coerceIn(0, 99),
            playerCombo = player.comboCount,
            enemyCombo = enemy.comboCount,
            maxCombo = matchMaxCombo,
            headHits = matchHeadHits,
            totalWins = prefs.totalWins,
            bestCombo = prefs.bestCombo,
            unlockedStage = prefs.unlockedStage,
            bannerTitle = bannerTitle,
            bannerSubtitle = bannerSubtitle,
            winner = winner,
            soundEnabled = prefs.soundEnabled,
            hapticsEnabled = prefs.hapticsEnabled,
            nearThrowRange = mode == GameMode.FIGHTING && dist < 1.38f,
            unlockedHeroIds = prefs.unlockedHeroIds,
            totalCoins = prefs.totalCoins
        )
    }

    private fun publishHud() {
        _hudState.value = buildSnapshot()
    }
}
