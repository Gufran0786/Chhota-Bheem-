package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.adventure.AdventureControlsOverlay
import com.example.game.adventure.AdventureHud
import com.example.game.adventure.AdventureLevelSelectOverlay
import com.example.game.adventure.AdventurePauseOverlay
import com.example.game.adventure.AdventureRenderer.renderAdventure
import com.example.game.adventure.AdventureResultOverlay
import com.example.game.adventure.AdventureScreenState
import com.example.game.adventure.AdventureStageMapOverlay
import com.example.game.adventure.AdventureStageSelectOverlay
import com.example.game.model.ArenaId
import com.example.game.model.DojoOpponents
import com.example.game.model.GameMode
import com.example.game.model.InputAction
import com.example.game.model.PlayableHeroes
import com.example.game.render.ArcadeCgiRenderer.renderScene
import com.example.ui.theme.InkVoid

private enum class AppTopMode {
    ADVENTURE,
    DUEL
}

@Composable
fun ShadowBladeApp(
    viewModel: GameViewModel = viewModel()
) {
    val engine = viewModel.engine
    val advEngine = viewModel.adventureEngine
    val hud by engine.hudState.collectAsStateWithLifecycle()
    val advHud by advEngine.hudState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val resources = LocalContext.current.resources

    // Default directly to Ninja Arashi–style "Chhota Bheem aur Krishna" 5-Level Stage!
    var topMode by remember { mutableStateOf(AppTopMode.ADVENTURE) }

    // Preload all unique 3D CGI fighter pose sprites + arena backdrops once into GPU memory
    val sprites: Map<Int, ImageBitmap> = remember(resources) {
        val ids = buildSet {
            PlayableHeroes.forEach { h ->
                add(h.stanceSpriteRes)
                add(h.punchSpriteRes)
                add(h.kickSpriteRes)
                add(h.portraitRes)
            }
            DojoOpponents.forEach { o ->
                add(o.stanceSpriteRes)
                add(o.punchSpriteRes)
                add(o.kickSpriteRes)
                add(o.portraitRes)
            }
        }
        ids.associateWith { resId -> ImageBitmap.imageResource(resources, resId) }
    }

    val arenaBitmaps: Map<Int, ImageBitmap> = remember(resources) {
        ArenaId.entries.associate { it.drawableRes to ImageBitmap.imageResource(resources, it.drawableRes) }
    }

    // Auto-pause active gameplay when app backgrounds
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine.pauseGame()
                advEngine.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Drive active engine smoothly at display refresh rate
    var frameCounter by remember { mutableLongStateOf(0L) }
    LaunchedEffect(topMode) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 1f / 60f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                if (topMode == AppTopMode.ADVENTURE) {
                    advEngine.updateFrame(dt)
                    frameCounter = advEngine.renderTick
                } else {
                    engine.updateFrame(dt)
                    frameCounter = engine.renderTick
                }
            }
        }
    }

    // Back button behavior per active mode
    BackHandler(enabled = topMode == AppTopMode.DUEL || advHud.screen != AdventureScreenState.STAGE_MAP) {
        if (topMode == AppTopMode.ADVENTURE) {
            when (advHud.screen) {
                AdventureScreenState.LEVEL_SELECT -> advEngine.openStageSelect()
                AdventureScreenState.STAGE_SELECT -> advEngine.openStageMap()
                AdventureScreenState.PLAYING -> advEngine.pause()
                AdventureScreenState.PAUSED -> advEngine.resume()
                AdventureScreenState.LEVEL_CLEAR, AdventureScreenState.GAME_OVER, AdventureScreenState.STAGE_COMPLETE -> advEngine.openLevelSelect()
                AdventureScreenState.STAGE_MAP -> Unit
            }
        } else {
            when (hud.mode) {
                GameMode.FIGHTING, GameMode.ROUND_INTRO -> engine.pauseGame()
                GameMode.PAUSED -> engine.resumeGame()
                GameMode.MATCH_OVER, GameMode.ROUND_OVER -> engine.returnToMenu()
                GameMode.MENU -> topMode = AppTopMode.ADVENTURE
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkVoid)
    ) {
        if (topMode == AppTopMode.ADVENTURE) {
            // Side-scrolling sunlit Ninja Arashi world ("Chhota Bheem aur Krishna" — 5 Levels!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION")
                frameCounter
                renderAdventure(
                    engine = advEngine,
                    sprites = sprites,
                    backdropBmp = arenaBitmaps[advHud.arena.drawableRes]
                )
            }

            when (advHud.screen) {
                AdventureScreenState.STAGE_MAP -> {
                    AdventureStageMapOverlay(
                        hud = advHud,
                        onPlayLevel = { lvl -> advEngine.startLevel(lvl) },
                        onOpenStages = { advEngine.openStageSelect() },
                        onOpenDuelMode = {
                            engine.syncSelectedHeroFromPrefs()
                            engine.returnToMenu()
                            topMode = AppTopMode.DUEL
                        },
                        onToggleSound = { advEngine.toggleSound() },
                        onToggleHaptics = { advEngine.toggleHaptics() },
                        onBuyBurstStart = { advEngine.buyBurstStart() },
                        onBuyShieldStart = { advEngine.buyShieldStart() },
                        onSelectOrUnlockHero = { id -> advEngine.unlockOrSelectHero(id) },
                        onToggleTeammate = { id -> advEngine.toggleTeammate(id) },
                        onSetAllTeammates = { en -> advEngine.setAllTeammatesEnabled(en) }
                    )
                }
                AdventureScreenState.STAGE_SELECT -> {
                    AdventureStageSelectOverlay(
                        onSelectStage = { stageId -> advEngine.selectStage(stageId) },
                        onBackHome = { advEngine.openStageMap() }
                    )
                }
                AdventureScreenState.LEVEL_SELECT -> {
                    AdventureLevelSelectOverlay(
                        hud = advHud,
                        onPlayLevel = { lvl -> advEngine.startLevel(lvl) },
                        onBackToStages = { advEngine.openStageSelect() }
                    )
                }
                AdventureScreenState.PLAYING -> {
                    AdventureHud(hud = advHud, onPause = { advEngine.pause() })
                    AdventureControlsOverlay(
                        energyRatio = advHud.energyRatio,
                        onMoveChange = { x, y ->
                            advEngine.moveInputX = x
                            advEngine.moveInputY = y
                        },
                        onJump = { advEngine.triggerJump() },
                        onDash = { advEngine.triggerDash() },
                        onBlockChange = { held -> advEngine.blockHeld = held },
                        onAction = { a -> advEngine.triggerAction(a) }
                    )
                }
                AdventureScreenState.PAUSED -> {
                    AdventureHud(hud = advHud, onPause = { advEngine.resume() })
                    AdventurePauseOverlay(
                        onResume = { advEngine.resume() },
                        onRestart = { advEngine.restartLevel() },
                        onStageMap = { advEngine.openStageMap() }
                    )
                }
                AdventureScreenState.LEVEL_CLEAR,
                AdventureScreenState.GAME_OVER,
                AdventureScreenState.STAGE_COMPLETE -> {
                    AdventureHud(hud = advHud, onPause = {})
                    AdventureResultOverlay(
                        hud = advHud,
                        onNextLevel = { advEngine.startNextLevel() },
                        onRetry = { advEngine.restartLevel() },
                        onStageMap = { advEngine.openLevelSelect() }
                    )
                }
            }
        } else {
            // Classic 1v1 Arcade Duel Mode (accessible via "1V1 DUEL" button!)
            Image(
                painter = painterResource(id = hud.selectedArena.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        @Suppress("UNUSED_EXPRESSION")
                        frameCounter
                        val zoom = (1.06f + (engine.camZoom - 1.0f) * 0.16f).coerceIn(1.04f, 1.18f)
                        scaleX = zoom
                        scaleY = zoom
                        translationX = (-engine.camX * 22f + engine.shakeOffsetX * 0.35f)
                        translationY = (engine.shakeOffsetY * 0.25f)
                    }
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION")
                frameCounter
                renderScene(engine, sprites)
            }

            when (hud.mode) {
                GameMode.MENU -> {
                    MainMenuOverlay(
                        hud = hud,
                        onFight = { engine.startNewMatch() },
                        onSelectHero = { id -> engine.selectHero(id) },
                        onSelectWeapon = { w -> engine.selectWeapon(w) },
                        onSelectArena = { a -> engine.selectArena(a) },
                        onSelectOpponent = { i -> engine.selectOpponent(i) },
                        onSelectDifficulty = { d -> engine.selectDifficulty(d) },
                        onToggleSound = { engine.toggleSound() },
                        onToggleHaptics = { engine.toggleHaptics() },
                        onBackToAdventure = {
                            advEngine.refreshFromPreferences()
                            advEngine.openStageMap()
                            topMode = AppTopMode.ADVENTURE
                        }
                    )
                }
                GameMode.ROUND_INTRO, GameMode.FIGHTING, GameMode.ROUND_OVER -> {
                    CombatHud(hud = hud, onPause = { engine.pauseGame() })
                    if (hud.mode == GameMode.FIGHTING) {
                        ControlsOverlay(
                            selectedWeapon = hud.selectedWeapon,
                            playerEnergy = hud.playerEnergy,
                            nearThrowRange = hud.nearThrowRange,
                            onJoystickChange = { x, y ->
                                engine.joyX = x
                                engine.joyY = y
                            },
                            onAction = { a -> engine.triggerAction(a) },
                            onSmartRoll = {
                                val dir = when {
                                    engine.joyX > 0.25f -> 1f
                                    engine.joyX < -0.25f -> -1f
                                    else -> -engine.player.facing
                                }
                                engine.triggerAction(
                                    if (dir >= 0f) InputAction.ROLL_RIGHT else InputAction.ROLL_LEFT
                                )
                            },
                            onBlockChange = { held -> engine.blockHeld = held }
                        )
                    }
                }
                GameMode.PAUSED -> {
                    CombatHud(hud = hud, onPause = { engine.resumeGame() })
                    PauseOverlay(
                        onResume = { engine.resumeGame() },
                        onRestart = { engine.restartCurrentRound() },
                        onMenu = { engine.returnToMenu() }
                    )
                }
                GameMode.MATCH_OVER -> {
                    CombatHud(hud = hud, onPause = {})
                    MatchOverOverlay(
                        hud = hud,
                        onNextOpponent = { engine.startNextOpponentMatch() },
                        onRematch = { engine.restartCurrentRound() },
                        onMenu = { engine.returnToMenu() }
                    )
                }
            }
        }
    }
}
