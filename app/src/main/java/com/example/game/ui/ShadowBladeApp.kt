package com.example.game.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.game.adventure.CustomHudEditorOverlay
import com.example.game.audio.MusicPlayer
import com.example.game.model.ArenaId
import com.example.game.model.DojoOpponents
import com.example.game.model.GameMode
import com.example.game.model.InputAction
import com.example.game.model.PlayableHeroes
import com.example.game.render.ArcadeCgiRenderer.renderScene
import com.example.ui.theme.InkVoid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
    val context = LocalContext.current
    val resources = context.resources

    // Default directly to Ninja Arashi–style "Chhota Bheem aur Krishna" 5-Level Stage!
    var topMode by remember { mutableStateOf(AppTopMode.ADVENTURE) }
    var customHudLayout by remember { mutableStateOf(viewModel.getCustomHudLayout()) }
    var showCustomHudEditor by remember { mutableStateOf(false) }
    var customMusicName by remember { mutableStateOf(viewModel.customMusicName) }

    val songPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = MusicPlayer.resolveDisplayName(context, uri)
            customMusicName = displayName
            viewModel.setCustomMusic(uri.toString(), displayName)
        }
    }

    // Decode all 3D CGI fighter pose sprites + arena backdrops asynchronously on IO thread
    // so MainActivity never blocks the UI thread or misses SurfaceSyncGroup's 1000ms deadline.
    var sprites by remember(resources) { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }
    var arenaBitmaps by remember(resources) { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }

    LaunchedEffect(resources) {
        val allSpriteIds = buildSet {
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
        val activeArenaRes = advHud.arena.drawableRes
        val priorityArena = withContext(Dispatchers.IO) {
            mapOf(activeArenaRes to ImageBitmap.imageResource(resources, activeArenaRes))
        }
        arenaBitmaps = priorityArena

        val decodedSprites = withContext(Dispatchers.IO) {
            allSpriteIds.associateWith { resId -> ImageBitmap.imageResource(resources, resId) }
        }
        sprites = decodedSprites

        val allArenas = withContext(Dispatchers.IO) {
            ArenaId.entries.associate { arena ->
                arena.drawableRes to (priorityArena[arena.drawableRes] ?: ImageBitmap.imageResource(resources, arena.drawableRes))
            }
        }
        arenaBitmaps = allArenas
    }

    // Auto-pause active gameplay & background song when app backgrounds
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine.pauseGame()
                advEngine.pause()
                viewModel.musicPlayer.onPause()
            } else if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.musicPlayer.onResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isAdventureMenuOccluded = topMode == AppTopMode.ADVENTURE && (
        advHud.screen == AdventureScreenState.STAGE_MAP ||
            advHud.screen == AdventureScreenState.STAGE_SELECT ||
            advHud.screen == AdventureScreenState.LEVEL_SELECT
        )

    // Drive active engine smoothly at display refresh rate when gameplay or 1v1 Duel is visible
    var frameCounter by remember { mutableLongStateOf(0L) }
    LaunchedEffect(topMode, isAdventureMenuOccluded) {
        if (isAdventureMenuOccluded) return@LaunchedEffect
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
            if (!isAdventureMenuOccluded) {
                // Side-scrolling sunlit Ninja Arashi world
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION")
                    frameCounter
                    renderAdventure(
                        engine = advEngine,
                        sprites = sprites,
                        backdropBmp = arenaBitmaps[advHud.arena.drawableRes]
                    )
                }
            }

            when {
                showCustomHudEditor -> {
                    CustomHudEditorOverlay(
                        initialLayout = customHudLayout,
                        backdropRes = advHud.arena.drawableRes,
                        onSave = { updated ->
                            customHudLayout = updated
                            viewModel.saveCustomHudLayout(updated)
                            showCustomHudEditor = false
                        },
                        onCancel = { showCustomHudEditor = false }
                    )
                }
                advHud.screen == AdventureScreenState.STAGE_MAP -> {
                    AdventureStageMapOverlay(
                        hud = advHud,
                        onPlayLevel = { lvl -> advEngine.startLevel(lvl) },
                        onOpenStages = { advEngine.openStageSelect() },
                        onOpenDuelMode = {
                            engine.syncSelectedHeroFromPrefs()
                            engine.returnToMenu()
                            topMode = AppTopMode.DUEL
                        },
                        onToggleSound = {
                            advEngine.toggleSound()
                            viewModel.syncMusicSound()
                        },
                        onToggleHaptics = { advEngine.toggleHaptics() },
                        onBuyBurstStart = { advEngine.buyBurstStart() },
                        onBuyShieldStart = { advEngine.buyShieldStart() },
                        onSelectOrUnlockHero = { id -> advEngine.unlockOrSelectHero(id) },
                        onToggleTeammate = { id -> advEngine.toggleTeammate(id) },
                        onSetAllTeammates = { en -> advEngine.setAllTeammatesEnabled(en) },
                        onUpgradeHeroHp = { id -> advEngine.upgradeHeroHp(id) },
                        customMusicName = customMusicName,
                        onOpenCustomHud = { showCustomHudEditor = true },
                        onPickCustomSong = { songPickerLauncher.launch(arrayOf("audio/*")) },
                        onClearCustomSong = {
                            customMusicName = null
                            viewModel.setCustomMusic(null, null)
                        }
                    )
                }
                advHud.screen == AdventureScreenState.STAGE_SELECT -> {
                    AdventureStageSelectOverlay(
                        onSelectStage = { stageId -> advEngine.selectStage(stageId) },
                        onBackHome = { advEngine.openStageMap() }
                    )
                }
                advHud.screen == AdventureScreenState.LEVEL_SELECT -> {
                    AdventureLevelSelectOverlay(
                        hud = advHud,
                        onPlayLevel = { lvl -> advEngine.startLevel(lvl) },
                        onBackToStages = { advEngine.openStageSelect() }
                    )
                }
                advHud.screen == AdventureScreenState.PLAYING -> {
                    AdventureHud(hud = advHud, onPause = { advEngine.pause() })
                    AdventureControlsOverlay(
                        energyRatio = advHud.energyRatio,
                        hudLayout = customHudLayout,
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
                advHud.screen == AdventureScreenState.PAUSED -> {
                    AdventureHud(hud = advHud, onPause = { advEngine.resume() })
                    AdventurePauseOverlay(
                        onResume = { advEngine.resume() },
                        onRestart = { advEngine.restartLevel() },
                        onStageMap = { advEngine.openStageMap() }
                    )
                }
                advHud.screen == AdventureScreenState.LEVEL_CLEAR ||
                    advHud.screen == AdventureScreenState.GAME_OVER ||
                    advHud.screen == AdventureScreenState.STAGE_COMPLETE -> {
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
                        onToggleSound = {
                            engine.toggleSound()
                            viewModel.syncMusicSound()
                        },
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
