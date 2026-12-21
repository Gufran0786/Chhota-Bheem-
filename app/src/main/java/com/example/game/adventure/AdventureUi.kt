package com.example.game.adventure

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.InputAction
import com.example.game.ui.FfActionIcon
import com.example.game.ui.GlossyActionCircleButton
import com.example.game.ui.GlossyCircleButton
import com.example.game.ui.GlossyPillButton
import com.example.game.ui.OutlinedArcadeText
import com.example.game.ui.StarDollarCoin
import com.example.ui.theme.AshMuted
import com.example.ui.theme.BoneCream
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.InkVoid
import com.example.ui.theme.PaleGold
import com.example.ui.theme.ShadowEnergyCyan
import com.example.ui.theme.Vermilion
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sqrt

private enum class HomeModal {
    NONE,
    SHOP,
    CHARACTER,
    ABILITY,
    SETTINGS
}

@Composable
fun AdventureStageMapOverlay(
    hud: AdventureHudSnapshot,
    onPlayLevel: (Int) -> Unit,
    onOpenStages: () -> Unit = {},
    onOpenDuelMode: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onBuyBurstStart: () -> Boolean = { false },
    onBuyShieldStart: () -> Boolean = { false },
    onSelectOrUnlockHero: (String) -> Boolean = { false },
    onToggleTeammate: (String) -> Boolean = { false },
    onSetAllTeammates: (Boolean) -> Unit = {},
    onUpgradeHeroHp: (String) -> Boolean = { false },
    customMusicName: String? = null,
    onOpenCustomHud: () -> Unit = {},
    onPickCustomSong: () -> Unit = {},
    onClearCustomSong: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stageLevels = AdventureStages.levelsFor(hud.stageId)
    var selectedLevel by remember(hud.stageId, hud.unlockedLevel) {
        mutableIntStateOf(hud.unlockedLevel.coerceIn(1, stageLevels.size))
    }
    var activeModal by remember { mutableStateOf(HomeModal.NONE) }

    Box(modifier = modifier.fillMaxSize()) {
        // Exact unmodified Home Screen image provided by user (zero visual changes!)
        Image(
            painter = painterResource(id = R.drawable.img_home_exact),
            contentDescription = "Chhota Bheem Home Screen",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Exact aligned invisible touch hotspots over every baked-in button of the image
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val w = maxWidth
            val h = maxHeight

            // Live collected coin count seamlessly replacing baked-in "1000" inside the coin pill
            val coinText = "${hud.totalSavedCoins}"
            val coinFontSp = when {
                coinText.length >= 6 -> 12.sp
                coinText.length == 5 -> 14.sp
                coinText.length == 4 -> 16.sp
                else -> 18.sp
            }
            Box(
                modifier = Modifier
                    .offset(x = w * 0.236f, y = h * 0.048f)
                    .size(width = w * 0.122f, height = h * 0.066f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFFB38E02),
                                0.45f to Color(0xFF916F04),
                                0.80f to Color(0xFF664802),
                                1.0f to Color(0xFF816003)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                OutlinedArcadeText(
                    text = coinText,
                    fontSize = coinFontSp,
                    fillColor = Color(0xFFFFF6B3),
                    strokeColor = Color(0xFF3E2400),
                    strokeWidth = 5f,
                    fontWeight = FontWeight.Black
                )
            }

            // Top-Left: Blue "Back" button -> Opens Level Selector (or closes active modal)
            HomeHotspot(
                xFrac = 0.020f, yFrac = 0.015f, wFrac = 0.140f, hFrac = 0.270f,
                parentW = w, parentH = h,
                testTag = "btn_home_back", contentDesc = "Back",
                onClick = { activeModal = if (activeModal != HomeModal.NONE) HomeModal.NONE else HomeModal.ABILITY }
            )

            // Top-Left: Golden Coin Counter + Green '+' -> Opens Shop modal
            HomeHotspot(
                xFrac = 0.162f, yFrac = 0.022f, wFrac = 0.258f, hFrac = 0.130f,
                parentW = w, parentH = h,
                testTag = "btn_coin_plus", contentDesc = "Coins Shop",
                onClick = { activeModal = HomeModal.SHOP }
            )

            // Top-Right: Teal "Setting" button -> Opens Settings modal
            HomeHotspot(
                xFrac = 0.840f, yFrac = 0.015f, wFrac = 0.145f, hFrac = 0.270f,
                parentW = w, parentH = h,
                testTag = "btn_home_setting", contentDesc = "Setting",
                onClick = { activeModal = HomeModal.SETTINGS }
            )

            // Bottom-Left: Green "Shop" pill
            HomeHotspot(
                xFrac = 0.022f, yFrac = 0.855f, wFrac = 0.132f, hFrac = 0.128f,
                parentW = w, parentH = h,
                testTag = "btn_home_shop", contentDesc = "Shop",
                onClick = { activeModal = HomeModal.SHOP }
            )

            // Bottom-Left: Green "Character" pill
            HomeHotspot(
                xFrac = 0.160f, yFrac = 0.855f, wFrac = 0.168f, hFrac = 0.128f,
                parentW = w, parentH = h,
                testTag = "btn_home_character", contentDesc = "Character",
                onClick = { activeModal = HomeModal.CHARACTER }
            )

            // Bottom-Left: Green "Ability" pill
            HomeHotspot(
                xFrac = 0.334f, yFrac = 0.855f, wFrac = 0.146f, hFrac = 0.128f,
                parentW = w, parentH = h,
                testTag = "btn_home_ability", contentDesc = "Ability",
                onClick = { activeModal = HomeModal.ABILITY }
            )

            // Bottom-Right: Giant Yellow "PLAY" button -> Opens Stage Select screen
            HomeHotspot(
                xFrac = 0.652f, yFrac = 0.778f, wFrac = 0.322f, hFrac = 0.205f,
                parentW = w, parentH = h,
                testTag = "btn_play_level", contentDesc = "Play",
                onClick = { onOpenStages() }
            )
        }

        // Interactive Glossy Modals for Shop / Character / Ability (Levels) / Setting
        if (activeModal != HomeModal.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA6060912))
                    .clickable { activeModal = HomeModal.NONE },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(0.84f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1F3B6E), Color(0xFF0E1D3B))
                            )
                        )
                        .border(3.dp, Color(0xFFFFD84D), RoundedCornerShape(22.dp))
                        .clickable(enabled = false) {}
                        .padding(18.dp)
                ) {
                    when (activeModal) {
                        HomeModal.SHOP -> ShopModalContent(
                            hud = hud,
                            onBuyBurst = onBuyBurstStart,
                            onBuyShield = onBuyShieldStart,
                            onUpgradeHeroHp = onUpgradeHeroHp,
                            onClose = { activeModal = HomeModal.NONE }
                        )
                        HomeModal.CHARACTER -> CharacterModalContent(
                            hud = hud,
                            onHeroAction = onSelectOrUnlockHero,
                            onToggleTeammate = onToggleTeammate,
                            onSetAllTeammates = onSetAllTeammates,
                            onOpenDuel = {
                                activeModal = HomeModal.NONE
                                onOpenDuelMode()
                            },
                            onClose = { activeModal = HomeModal.NONE }
                        )
                        HomeModal.ABILITY -> AbilityLevelsModalContent(
                            hud = hud,
                            selectedLevel = selectedLevel,
                            onSelectLevel = { selectedLevel = it },
                            onPlaySelected = {
                                activeModal = HomeModal.NONE
                                onPlayLevel(selectedLevel)
                            },
                            onClose = { activeModal = HomeModal.NONE }
                        )
                        HomeModal.SETTINGS -> SettingsModalContent(
                            hud = hud,
                            customMusicName = customMusicName,
                            onToggleSound = onToggleSound,
                            onToggleHaptics = onToggleHaptics,
                            onOpenCustomHud = {
                                activeModal = HomeModal.NONE
                                onOpenCustomHud()
                            },
                            onPickCustomSong = onPickCustomSong,
                            onClearCustomSong = onClearCustomSong,
                            onOpenDuel = {
                                activeModal = HomeModal.NONE
                                onOpenDuelMode()
                            },
                            onClose = { activeModal = HomeModal.NONE }
                        )
                        HomeModal.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
fun AdventureStageSelectOverlay(
    onSelectStage: (String) -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stages = AdventureStages.all
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()
    val canScrollLeft by remember { derivedStateOf { listState.canScrollBackward } }
    val canScrollRight by remember { derivedStateOf { listState.canScrollForward } }
    val firstVisibleIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }

    Box(modifier = modifier.fillMaxSize()) {
        // Blurred sunlit Dholakpur horizon backdrop so every uniform stage poster stands out vividly
        Image(
            painter = painterResource(id = R.drawable.img_arena_sunlit_cliff_1797672131511),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(16.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x990A1C33), Color(0x880B2A3C), Color(0xCC06111F))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header: Iconic "Stages :-" title + Swipe indicator + Back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedArcadeText(
                        text = "Stages :-",
                        fontSize = 26.sp,
                        fillColor = Color.White,
                        strokeColor = Color(0xFFFF1E5A),
                        strokeWidth = 7f,
                        fontWeight = FontWeight.Black
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x990B1A2E))
                            .border(1.2.dp, Color(0xAAFFE082), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = Color(0xFFFFEA8A),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SWIPE LEFT / RIGHT",
                            color = Color(0xFFFFF5C0),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFFFFEA8A),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                GlossyCircleButton(
                    sizeDp = 48.dp,
                    topColor = Color(0xFF63C3FF),
                    bottomColor = Color(0xFF1975C9),
                    lipColor = Color(0xFF0C4887),
                    borderColor = Color(0xFF072B52),
                    testTag = "btn_stages_back",
                    contentDesc = "Back",
                    onClick = onBackHome
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Middle: Swipeable LazyRow with ALL Stage Posters arranged in the EXACT SAME SIZE!
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val posterHeight = (maxHeight - 56.dp).coerceIn(115.dp, 260.dp)
                val cardWidth = posterHeight * 0.70f

                LazyRow(
                    state = listState,
                    flingBehavior = snapBehavior,
                    contentPadding = PaddingValues(horizontal = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(stages, key = { _, st -> st.id }) { _, stage ->
                        val accentColor = when (stage.id) {
                            STAGE_ID_KRISHNA -> Color(0xFFFFD84D)
                            STAGE_ID_PATLIPUTRA -> Color(0xFFFFE082)
                            STAGE_ID_ALIENS -> Color(0xFF76FF03)
                            STAGE_ID_PETRA -> Color(0xFFD4A359)
                            STAGE_ID_MAYANAGARI -> Color(0xFFE040FB)
                            STAGE_ID_SHAOLIN -> Color(0xFFFFB74D)
                            STAGE_ID_KATHMANDU -> Color(0xFF90CAF9)
                            STAGE_ID_HANUMAN -> Color(0xFF69F0AE)
                            STAGE_ID_DAMYAN -> Color(0xFFFFCA28)
                            STAGE_ID_RISE_KIRMADA -> Color(0xFFFF7043)
                            else -> Color(0xFFFFD84D)
                        }
                        StageCarouselCard(
                            stage = stage,
                            cardWidth = cardWidth,
                            posterHeight = posterHeight,
                            accentColor = accentColor,
                            onClick = { onSelectStage(stage.id) }
                        )
                    }
                }

                // Left quick-swipe arrow button when scrolled right
                if (canScrollLeft) {
                    GlossyCircleButton(
                        sizeDp = 44.dp,
                        topColor = Color(0xCC2C4F82),
                        bottomColor = Color(0xCC12284B),
                        lipColor = Color(0xFF0A162B),
                        borderColor = Color(0xAAFFE082),
                        testTag = "btn_stages_scroll_left",
                        contentDesc = "Previous Stage",
                        onClick = {
                            scope.launch {
                                listState.animateScrollToItem((firstVisibleIndex - 1).coerceAtLeast(0))
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Right quick-swipe arrow button when more stages exist to the right
                if (canScrollRight) {
                    GlossyCircleButton(
                        sizeDp = 44.dp,
                        topColor = Color(0xCC2C4F82),
                        bottomColor = Color(0xCC12284B),
                        lipColor = Color(0xFF0A162B),
                        borderColor = Color(0xAAFFE082),
                        testTag = "btn_stages_scroll_right",
                        contentDesc = "Next Stage",
                        onClick = {
                            scope.launch {
                                listState.animateScrollToItem((firstVisibleIndex + 1).coerceAtMost(stages.lastIndex))
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Bottom: Interactive page dots for quick jumping across all 5 stages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                stages.forEachIndexed { idx, stage ->
                    val isFocused = idx == firstVisibleIndex
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                scope.launch { listState.animateScrollToItem(idx) }
                            }
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (isFocused) 24.dp else 10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isFocused) Color(0xFFFFD84D) else Color(0x66FFFFFF))
                                .border(
                                    width = 1.dp,
                                    color = if (isFocused) Color(0xFFFF1E5A) else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageCarouselCard(
    stage: StageDef,
    cardWidth: Dp,
    posterHeight: Dp,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(cardWidth + 14.dp)
            .minimumInteractiveComponentSize()
            .testTag("btn_stage_${stage.id}")
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = cardWidth, height = posterHeight)
                .shadow(10.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .border(2.5.dp, accentColor, RoundedCornerShape(10.dp))
                .background(Color(0xFF0E1D3B))
        ) {
            Image(
                painter = painterResource(id = stage.posterRes),
                contentDescription = stage.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Stage number badge in top-left corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xDD0D1628))
                    .border(1.2.dp, accentColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${stage.number}",
                    color = accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            OutlinedArcadeText(
                text = "${stage.number}.${stage.name}",
                fontSize = 10.5.sp,
                fillColor = Color.White,
                strokeColor = Color(0xFFFF1E5A),
                strokeWidth = 5f,
                fontWeight = FontWeight.Black,
                maxLines = 3,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AdventureLevelSelectOverlay(
    hud: AdventureHudSnapshot,
    onPlayLevel: (Int) -> Unit,
    onBackToStages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stageLevels = AdventureStages.levelsFor(hud.stageId)
    val maxLvl = stageLevels.size
    var selectedLevel by remember(hud.stageId, hud.unlockedLevel) {
        mutableIntStateOf(hud.unlockedLevel.coerceIn(1, maxLvl))
    }
    val chosenDef = AdventureStages.level(hud.stageId, selectedLevel)
    val chosenEnemyCount = chosenDef.enemySpawns.count { !it.isBoss }

    Box(modifier = modifier.fillMaxSize()) {
        // Matching stage poster backdrop with rich scrim so glossy tiles pop
        Image(
            painter = painterResource(id = hud.stagePosterRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xC2091A33), Color(0xD80A1426))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Header: Back + Stage Title + Live Coins
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlossyCircleButton(
                    sizeDp = 44.dp,
                    topColor = Color(0xFF63C3FF),
                    bottomColor = Color(0xFF1975C9),
                    lipColor = Color(0xFF0C4887),
                    borderColor = Color(0xFF072B52),
                    testTag = "btn_levels_back",
                    contentDesc = "Back to Stages",
                    onClick = onBackToStages
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedArcadeText(
                        text = hud.stageName,
                        fontSize = if (hud.stageName.length > 28) 15.sp else 20.sp,
                        fillColor = Color(0xFFFFEA70),
                        strokeColor = Color(0xFF1A1002),
                        strokeWidth = 6f,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$maxLvl PROGRESSIVE LEVELS",
                        color = Color(0xFFD6E8FF),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }

                HudStatPill {
                    StarDollarCoin(sizeDp = 20.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    OutlinedArcadeText(
                        text = "${hud.totalSavedCoins}",
                        fontSize = 14.sp,
                        fillColor = Color(0xFFFFF59D),
                        strokeColor = Color(0xFF3E2400),
                        strokeWidth = 4f
                    )
                }
            }

            // Scrollable 5-column glossy grid for Levels 1..20
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItems(stageLevels, key = { it.levelNumber }) { lvl ->
                    val unlocked = lvl.levelNumber <= hud.unlockedLevel
                    val cleared = lvl.levelNumber < hud.unlockedLevel
                    val selected = lvl.levelNumber == selectedLevel
                    ProgressiveLevelTile(
                        lvl = lvl,
                        unlocked = unlocked,
                        cleared = cleared,
                        selected = selected,
                        onClick = {
                            if (unlocked) {
                                if (selected) {
                                    onPlayLevel(lvl.levelNumber)
                                } else {
                                    selectedLevel = lvl.levelNumber
                                }
                            }
                        }
                    )
                }
            }

            // Bottom Selected Level Bar + Glossy PLAY button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xE01A3463), Color(0xE80C1B38))))
                    .border(2.dp, Color(0xFFFFD84D), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val isAlienStage = hud.stageId == STAGE_ID_ALIENS
                    val isPetraStage = hud.stageId == STAGE_ID_PETRA
                    val isMayanagariStage = hud.stageId == STAGE_ID_MAYANAGARI
                    val isShaolinStage = hud.stageId == STAGE_ID_SHAOLIN
                    val isKathmanduStage = hud.stageId == STAGE_ID_KATHMANDU
                    val isHanumanStage = hud.stageId == STAGE_ID_HANUMAN
                    val isDamyanStage = hud.stageId == STAGE_ID_DAMYAN
                    val isRiseKirmadaStage = hud.stageId == STAGE_ID_RISE_KIRMADA
                    val isKytoBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.KYTO }
                    val isPetraBoss = chosenDef.isBossLevel && isPetraStage
                    val isShaolinBoss = chosenDef.isBossLevel && isShaolinStage
                    val isKathmanduBoss = chosenDef.isBossLevel && isKathmanduStage
                    val isHanumanBoss = chosenDef.isBossLevel && isHanumanStage
                    val isDamyanBoss = chosenDef.isBossLevel && isDamyanStage
                    val isRiseKirmadaBoss = chosenDef.isBossLevel && isRiseKirmadaStage
                    val isDualMayanagariBoss = isMayanagariStage && chosenDef.isBossLevel
                    val isSoulBoss = !isAlienStage && !isPetraStage && !isMayanagariStage && !isShaolinStage && !isKathmanduStage && !isHanumanStage && !isDamyanStage && !isRiseKirmadaStage && chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.KIRMADA_SOUL }
                    val isKalaHathBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.KALA_HATH }
                    val isKaifuBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.KAIFU }
                    val isAgnamaanBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.AGNAMAAN }
                    val isIceDevilBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.ICE_DEVIL }
                    val isDamyanSerpentBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.DAMYAN }
                    val isKirmadaVampireBoss = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.KIRMADA_VAMPIRE }
                    OutlinedArcadeText(
                        text = when {
                            isDualMayanagariBoss -> "LVL 20 • DUAL BOSS: MAYANDRI & KIRMADA"
                            isKirmadaVampireBoss -> "LVL 20 • FINAL BOSS: KIRMADA (VAMPIRE)"
                            isDamyanSerpentBoss -> "LVL 20 • FINAL BOSS: DAMYAN"
                            isIceDevilBoss -> "LVL 20 • FINAL BOSS: ICE DEVIL"
                            isAgnamaanBoss -> "LVL 20 • FINAL BOSS: AGNAMAAN"
                            isKaifuBoss -> "LVL 20 • FINAL BOSS: KAIFU"
                            isKalaHathBoss -> "LVL 20 • FINAL BOSS: KALA HATH"
                            isKytoBoss -> "LVL 20 • FINAL BOSS: KYTO"
                            isDamyanBoss -> "LVL 20 • FINAL BOSS: SKANDI"
                            isRiseKirmadaBoss -> "LVL 20 • FINAL BOSS: VAMBIRE GHOST"
                            isHanumanBoss -> "LVL 20 • FINAL BOSS: BAD WITCH"
                            isKathmanduBoss -> "LVL 20 • FINAL BOSS: KATHMANDU BOSS"
                            isPetraBoss -> "LVL 20 • FINAL BOSS: PETRA BOSS ARENA"
                            isShaolinBoss -> "LVL 20 • FINAL BOSS: SHAOLIN BOSS ARENA"
                            isSoulBoss -> "LVL 20 • FINAL BOSS: KIRMADA (SOUL)"
                            chosenDef.isBossLevel -> "LVL 20 • FINAL BOSS: KIRMADA"
                            else -> "LVL ${chosenDef.levelNumber} • ${chosenDef.title}"
                        },
                        fontSize = 15.sp,
                        fillColor = when {
                            isDualMayanagariBoss -> Color(0xFFF3B5FF)
                            isKirmadaVampireBoss -> Color(0xFFFF5252)
                            isDamyanSerpentBoss -> Color(0xFF69F0AE)
                            isIceDevilBoss -> Color(0xFFFFAB40)
                            isAgnamaanBoss -> Color(0xFFFF8A80)
                            isKaifuBoss -> Color(0xFFFF8A65)
                            isKytoBoss -> Color(0xFFB9F6CA)
                            isDamyanBoss -> Color(0xFFFFD54F)
                            isRiseKirmadaBoss -> Color(0xFFFFAB91)
                            isHanumanBoss -> Color(0xFFF8BBD0)
                            isKathmanduBoss -> Color(0xFFBBDEFB)
                            isPetraBoss || isShaolinBoss -> Color(0xFFFFE0B2)
                            isSoulBoss -> Color(0xFFE1BEE7)
                            chosenDef.isBossLevel -> Color(0xFFFFB4A2)
                            else -> Color(0xFFFFEA8A)
                        },
                        strokeWidth = 4f
                    )
                    val hasPetraSoldiers = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.PETRA_SOLDIER }
                    val hasBazir = chosenDef.enemySpawns.any { it.enemyKind == EnemyKind.BAZIR }
                    val hasKaifuSoldiers = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.KAIFU_SOLDIER }
                    val hasMaskedSoldiers = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.MASKED_SOLDIER }
                    val hasLeopards = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.LEOPARD }
                    val hasChefLeopards = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.CHEF_LEOPARD }
                    val hasMakkhichoos = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.MAKKHICHOOS }
                    val hasBadWitch = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.BAD_WITCH }
                    val hasKaalSainik = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.KAAL_SAINIK }
                    val hasSkandi = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.SKANDI }
                    val hasVambireGhosts = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.VAMBIRE_GHOST }
                    val hasZombies = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.ZOMBIE }
                    val hasDaanavs = chosenDef.enemySpawns.any { !it.isBoss && it.enemyKind == EnemyKind.DAANAV }
                    val enemyPlural = when {
                        hasVambireGhosts && hasZombies && hasDaanavs -> "Danavs, Zombies & Vambire Ghosts"
                        hasVambireGhosts -> "Vambire Ghosts"
                        hasKaalSainik && hasSkandi -> "Kaal Sainik & Skandi"
                        hasSkandi -> "Skandi"
                        hasKaalSainik -> "Kaal Sainik"
                        hasMakkhichoos && hasBadWitch -> "Makkhichoos & Bad Witches"
                        hasBadWitch -> "Bad Witches"
                        hasMakkhichoos -> "Makkhichoos"
                        hasLeopards && hasChefLeopards -> "Leopards & Chef Leopards"
                        hasChefLeopards -> "Chef Leopards"
                        hasLeopards -> "Leopards"
                        hasKaifuSoldiers && hasMaskedSoldiers -> "Kaifu's & Masked Soldiers"
                        hasMaskedSoldiers -> "Masked Soldiers"
                        hasKaifuSoldiers -> "Kaifu's Soldiers"
                        hasPetraSoldiers && hasBazir -> "Soldiers & Bazir"
                        hasBazir -> "Bazir (Petra)"
                        hasPetraSoldiers -> "Petra's Soldiers"
                        chosenDef.enemySpawns.any { it.enemyKind.isAlien() } -> "Aliens"
                        hasZombies && hasDaanavs -> "Zombies & Daanavs"
                        hasZombies -> "Zombies"
                        else -> "Daanavs"
                    }
                    Text(
                        text = when {
                            isDualMayanagariBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Mayandri (500 HP) & Kirmada (500 HP)"
                            isKirmadaVampireBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kirmada (Vampire) (9 ft • 500 HP • Winged Demon)"
                            isDamyanSerpentBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Damyan (9 ft • 500 HP • Green Laser)"
                            isIceDevilBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Ice Devil (8 ft • 500 HP • 6 Weapons)"
                            isAgnamaanBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Agnamaan (500 HP • Claws)"
                            isKaifuBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kaifu (500 HP • Punch & Kick)"
                            isKalaHathBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kala Hath (500 HP • Sword & Fists)"
                            isKytoBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kyto (500 HP • Triple Gun)"
                            isDamyanBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Skandi (500 HP • Serpent Staff)"
                            isRiseKirmadaBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Vambire Ghost (500 HP)"
                            isHanumanBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Bad Witch (500 HP • Cobra Staff)"
                            isKathmanduBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kathmandu Boss (500 HP)"
                            isPetraBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Petra Boss Arena (500 HP)"
                            isShaolinBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Shaolin Boss Arena (500 HP)"
                            isSoulBoss -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kirmada (Soul) (500 HP)"
                            chosenDef.isBossLevel -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural + Kirmada (500 HP)"
                            else -> "${chosenDef.lengthX.toInt()}m Run • $chosenEnemyCount $enemyPlural • ${chosenDef.pits.size} Pits • ${chosenDef.spikes.size} Spikes"
                        },
                        color = Color(0xFFD6E4FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                GlossyPillButton(
                    heightDp = 42.dp,
                    topColor = Color(0xFFFFF266),
                    bottomColor = Color(0xFFFFC107),
                    lipColor = Color(0xFFD48000),
                    borderColor = Color(0xFF945100),
                    cornerDp = 12.dp,
                    horizontalPadding = 22.dp,
                    testTag = "btn_play_selected_level",
                    onClick = { onPlayLevel(selectedLevel) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Level $selectedLevel",
                            tint = Color(0xFF7A3E00),
                            modifier = Modifier.size(22.dp)
                        )
                        OutlinedArcadeText(
                            text = "PLAY",
                            fontSize = 16.sp,
                            fillColor = Color(0xFF9C5100),
                            strokeColor = Color(0xFFFFF8B0),
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressiveLevelTile(
    lvl: AdventureLevelDef,
    unlocked: Boolean,
    cleared: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val topCol: Color
    val botCol: Color
    val lipCol: Color
    val borderCol: Color
    when {
        lvl.isBossLevel && unlocked -> {
            topCol = Color(0xFFFF7043)
            botCol = Color(0xFFC62828)
            lipCol = Color(0xFF6E0E0E)
            borderCol = if (selected) Color(0xFFFFF176) else Color(0xFFFFD54F)
        }
        cleared -> {
            topCol = Color(0xFF7BE85A)
            botCol = Color(0xFF289C2A)
            lipCol = Color(0xFF155E17)
            borderCol = if (selected) Color(0xFFFFF176) else Color(0xFF0E3D0F)
        }
        unlocked -> {
            topCol = Color(0xFFFFEE58)
            botCol = Color(0xFFFFA000)
            lipCol = Color(0xFFB35C00)
            borderCol = if (selected) Color.White else Color(0xFF7A3D00)
        }
        lvl.isBossLevel -> {
            topCol = Color(0xFF6B3A3A)
            botCol = Color(0xFF3E1F1F)
            lipCol = Color(0xFF241010)
            borderCol = Color(0x66FF8A65)
        }
        else -> {
            topCol = Color(0xFF546E7A)
            botCol = Color(0xFF37474F)
            lipCol = Color(0xFF1C262B)
            borderCol = Color(0x44FFFFFF)
        }
    }

    Box(
        modifier = Modifier
            .testTag("level_grid_tile_${lvl.levelNumber}")
            .minimumInteractiveComponentSize()
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(lipCol)
            .border(if (selected) 3.dp else 2.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.verticalGradient(listOf(topCol, botCol)))
        ) {
            // Top glossy specular highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(10.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = if (unlocked) 0.36f else 0.14f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    when {
                        lvl.isBossLevel -> Icon(
                            imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = "Boss Level",
                            tint = if (unlocked) Color(0xFFFFF59D) else Color(0xCCFFFFFF),
                            modifier = Modifier.size(16.dp)
                        )
                        cleared -> Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Cleared",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        !unlocked -> Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xCCCFD8DC),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    OutlinedArcadeText(
                        text = if (lvl.isBossLevel) "BOSS" else "${lvl.levelNumber}",
                        fontSize = if (lvl.isBossLevel) 14.sp else 18.sp,
                        fillColor = if (unlocked) Color.White else Color(0xFFCFD8DC),
                        strokeColor = if (unlocked) Color(0xFF1A1002) else Color(0xFF1C262B),
                        strokeWidth = 4f
                    )
                }
                val hasMayandri = lvl.enemySpawns.any { it.enemyKind == EnemyKind.MAYANDRI }
                val hasKirmada = lvl.enemySpawns.any { it.enemyKind == EnemyKind.KIRMADA }
                Text(
                    text = when {
                        hasMayandri && hasKirmada -> "DUAL BOSS"
                        hasMayandri -> "MAYANDRI"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.AGNAMAAN } -> "AGNAMAAN"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.ICE_DEVIL } -> "ICE DEVIL"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.DAMYAN } -> "DAMYAN"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.KIRMADA_VAMPIRE } -> "VAMPIRE"
                        lvl.enemySpawns.any { it.isBoss && it.enemyKind == EnemyKind.VAMBIRE_GHOST } -> "VAMBIRE"
                        lvl.enemySpawns.any { it.isBoss && it.enemyKind == EnemyKind.SKANDI } -> "SKANDI"
                        lvl.enemySpawns.any { it.isBoss && it.enemyKind == EnemyKind.BAD_WITCH } -> "BAD WITCH"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.KAIFU } -> "KAIFU"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.KALA_HATH } -> "KALA HATH"
                        lvl.enemySpawns.firstOrNull { it.isBoss }?.name == "KATHMANDU BOSS" -> "NEPAL BOSS"
                        lvl.enemySpawns.firstOrNull { it.isBoss }?.name == "SHAOLIN BOSS" -> "SHAOLIN BOSS"
                        lvl.enemySpawns.firstOrNull { it.isBoss }?.name == "PETRA BOSS" -> "PETRA BOSS"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.KYTO } -> "KYTO"
                        lvl.enemySpawns.any { it.enemyKind == EnemyKind.KIRMADA_SOUL } -> "SOUL BOSS"
                        lvl.isBossLevel -> "KIRMADA"
                        else -> "${lvl.lengthX.toInt()}m"
                    },
                    color = if (unlocked) Color(0xFFFFFDE7) else Color(0xB3CFD8DC),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HomeHotspot(
    xFrac: Float,
    yFrac: Float,
    wFrac: Float,
    hFrac: Float,
    parentW: Dp,
    parentH: Dp,
    testTag: String,
    contentDesc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = parentW * xFrac, y = parentH * yFrac)
            .minimumInteractiveComponentSize()
            .size(
                width = (parentW * wFrac).coerceAtLeast(48.dp),
                height = (parentH * hFrac).coerceAtLeast(48.dp)
            )
            .testTag(testTag)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    )
}

@Composable
private fun ModalHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedArcadeText(text = title, fontSize = 22.sp, fillColor = Color(0xFFFFEA70), strokeColor = Color(0xFF141824), strokeWidth = 6f)
        GlossyCircleButton(
            sizeDp = 38.dp,
            topColor = Color(0xFFFF7043),
            bottomColor = Color(0xFFD92616),
            lipColor = Color(0xFF871107),
            borderColor = Color(0xFF4D0802),
            onClick = onClose
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ShopModalContent(
    hud: AdventureHudSnapshot,
    onBuyBurst: () -> Boolean,
    onBuyShield: () -> Boolean,
    onUpgradeHeroHp: (String) -> Boolean,
    onClose: () -> Unit
) {
    val upgradeableHeroes = remember {
        com.example.game.model.PlayableHeroes.filter { it.id != "ryu" }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ModalHeader("SHOP", onClose)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StarDollarCoin(sizeDp = 24.dp)
            OutlinedArcadeText("${hud.totalSavedCoins} Coins", fontSize = 16.sp, fillColor = Color(0xFFFFF59D), strokeWidth = 4f)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 240.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopItemCard(
                    title = "FULL BURST",
                    subtitle = "Start next level 100% charged",
                    price = 20,
                    owned = hud.burstStartOwned,
                    canAfford = hud.totalSavedCoins >= 20,
                    icon = Icons.Default.Bolt,
                    accent = Color(0xFFFFB300),
                    onBuy = { onBuyBurst() },
                    modifier = Modifier.weight(1f)
                )
                ShopItemCard(
                    title = "SHIELD AURA",
                    subtitle = "4s golden guard at level start",
                    price = 30,
                    owned = hud.shieldStartOwned,
                    canAfford = hud.totalSavedCoins >= 30,
                    icon = Icons.Default.Shield,
                    accent = Color(0xFF4EE3D4),
                    onBuy = { onBuyShield() },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "HERO HP UPGRADES (1000 $ = +10 HP)",
                color = Color(0xFFFFEA8A),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                upgradeableHeroes.forEach { hero ->
                    val bonusHp = hud.heroBonusHpMap[hero.id] ?: 0
                    val totalHp = hero.maxHp.toInt() + bonusHp
                    val canAfford = hud.totalSavedCoins >= 1000
                    val unlocked = hero.id in hud.unlockedHeroIds
                    val accent = Color(hero.accentHex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC11203B))
                            .border(1.5.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xDD1A2D46))
                                .border(1.5.dp, accent, CircleShape)
                                .padding(2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = hero.portraitRes),
                                contentDescription = hero.name,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = hero.name,
                                    color = accent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                                if (!unlocked) {
                                    Text(
                                        text = "LOCKED",
                                        color = Color(0xFFB0BEC5),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "HP",
                                    tint = Color(0xFFFF6E6E),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (bonusHp > 0) "$totalHp HP (+$bonusHp)" else "$totalHp HP",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        GlossyPillButton(
                            heightDp = 44.dp,
                            topColor = if (canAfford) Color(0xFF7BE85A) else Color(0xFF78909C),
                            bottomColor = if (canAfford) Color(0xFF289C2A) else Color(0xFF455A64),
                            lipColor = if (canAfford) Color(0xFF155E17) else Color(0xFF263238),
                            borderColor = Color(0xFF0E1A2B),
                            cornerDp = 10.dp,
                            horizontalPadding = 10.dp,
                            testTag = "btn_shop_hp_${hero.id}",
                            onClick = { if (canAfford) onUpgradeHeroHp(hero.id) }
                        ) {
                            Text(
                                text = "+10 HP • 1000 $",
                                color = if (canAfford) Color.White else Color(0xFFCFD8DC),
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    title: String,
    subtitle: String,
    price: Int,
    owned: Boolean,
    canAfford: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xCC11203B))
            .border(2.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(34.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Text(subtitle, color = Color(0xFFD6E4FF), fontSize = 10.sp, textAlign = TextAlign.Center)
        GlossyPillButton(
            heightDp = 34.dp,
            topColor = if (owned) Color(0xFF81C784) else if (canAfford) Color(0xFFFFE74C) else Color(0xFF78909C),
            bottomColor = if (owned) Color(0xFF388E3C) else if (canAfford) Color(0xFFFF9800) else Color(0xFF455A64),
            lipColor = if (owned) Color(0xFF1B5E20) else if (canAfford) Color(0xFFB35C00) else Color(0xFF263238),
            borderColor = Color(0xFF141824),
            cornerDp = 10.dp,
            horizontalPadding = 12.dp,
            onClick = { if (!owned && canAfford) onBuy() }
        ) {
            Text(
                text = if (owned) "READY!" else "$price $",
                color = Color(0xFF18100A),
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CharacterModalContent(
    hud: AdventureHudSnapshot,
    onHeroAction: (String) -> Boolean,
    onToggleTeammate: (String) -> Boolean,
    onSetAllTeammates: (Boolean) -> Unit,
    onOpenDuel: () -> Unit,
    onClose: () -> Unit
) {
    // Hero Category (Dholakpur team: Bheem + 6 lockable Heroes that can join as teammates!)
    val heroRoster = remember {
        com.example.game.model.PlayableHeroes.filter { it.id != "ryu" }
    }
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        ModalHeader("CHARACTERS & TEAMMATES", onClose)

        // Category Header + Team Controls + Live Coin Balance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TEAMMATES WITH BHEEM: ${hud.activeTeammateIds.size}",
                color = Color(0xFFFFEA8A),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlossyPillButton(
                    heightDp = 28.dp,
                    topColor = Color(0xFF7BE85A),
                    bottomColor = Color(0xFF289C2A),
                    lipColor = Color(0xFF155E17),
                    borderColor = Color(0xFF0E3D0F),
                    cornerDp = 8.dp,
                    horizontalPadding = 8.dp,
                    testTag = "btn_team_all_on",
                    onClick = { onSetAllTeammates(true) }
                ) {
                    Text("ALL ON", color = Color.White, fontWeight = FontWeight.Black, fontSize = 9.5.sp)
                }
                GlossyPillButton(
                    heightDp = 28.dp,
                    topColor = Color(0xFF90A4AE),
                    bottomColor = Color(0xFF546E7A),
                    lipColor = Color(0xFF37474F),
                    borderColor = Color(0xFF1C262B),
                    cornerDp = 8.dp,
                    horizontalPadding = 8.dp,
                    testTag = "btn_team_solo",
                    onClick = { onSetAllTeammates(false) }
                ) {
                    Text("SOLO", color = Color.White, fontWeight = FontWeight.Black, fontSize = 9.5.sp)
                }
                HudStatPill {
                    StarDollarCoin(sizeDp = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedArcadeText(
                        text = "${hud.totalSavedCoins}",
                        fontSize = 12.sp,
                        fillColor = Color(0xFFFFF59D),
                        strokeColor = Color(0xFF3E2400),
                        strokeWidth = 4f
                    )
                }
            }
        }

        // Scrollable Hero Category cards
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(heroRoster, key = { it.id }) { hero ->
                val isUnlocked = hero.id in hud.unlockedHeroIds
                val isSelected = hud.selectedHeroId == hero.id
                val isTeammateActive = hero.id in hud.activeTeammateIds
                val canAfford = hud.totalSavedCoins >= hero.unlockCostCoins
                HeroRosterCard(
                    hero = hero,
                    bonusHp = hud.heroBonusHpMap[hero.id] ?: 0,
                    isUnlocked = isUnlocked,
                    isSelected = isSelected,
                    isTeammateActive = isTeammateActive,
                    canAfford = canAfford,
                    onClick = { onHeroAction(hero.id) },
                    onToggleTeammate = { onToggleTeammate(hero.id) }
                )
            }
        }

        // Villain Category + 1v1 Duel shortcut
        Text(
            text = "VILLAINS",
            color = Color(0xFFFFB4A2),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    RosterChip("DAANAV", "6 ft • 100HP • 20W", R.drawable.sprite_daanav_stance, Color(0xFFA2D729), Modifier.width(106.dp))
                }
                item {
                    RosterChip("ZOMBIE", "5.5 ft • 100HP • 20D", R.drawable.sprite_zombie_stance, Color(0xFF4DD0E1), Modifier.width(106.dp))
                }
                item {
                    RosterChip("BLUE ALIEN", "3.5ft • 100HP • 20D", R.drawable.sprite_alien_blue, Color(0xFF40C4FF), Modifier.width(106.dp))
                }
                item {
                    RosterChip("RED ALIEN", "4 ft • 100HP • 20D", R.drawable.sprite_alien_red, Color(0xFFFF5252), Modifier.width(106.dp))
                }
                item {
                    RosterChip("GREEN ALIEN", "4 ft • 100HP • 20D", R.drawable.sprite_alien_green, Color(0xFF69F0AE), Modifier.width(106.dp))
                }
                item {
                    RosterChip("KYTO", "5 ft • 500HP • 50D", R.drawable.sprite_kyto, Color(0xFFFF6D00), Modifier.width(108.dp))
                }
                item {
                    RosterChip("PETRA'S SOLDIER", "5 ft • 100HP • 20W", R.drawable.sprite_petra_soldier_stance, Color(0xFFD4A359), Modifier.width(114.dp))
                }
                item {
                    RosterChip("BAZIR (PETRA)", "6 ft • 100HP • 20D", R.drawable.sprite_bazir_stance, Color(0xFFFF9800), Modifier.width(114.dp))
                }
                item {
                    RosterChip("KALA HATH", "6 ft • 500HP • 50D", R.drawable.sprite_kala_hath_stance, Color(0xFFFF5E42), Modifier.width(114.dp))
                }
                item {
                    RosterChip("MAYANDRI", "5 ft • 500HP • 50D", R.drawable.sprite_mayandri_stance, Color(0xFFE040FB), Modifier.width(110.dp))
                }
                item {
                    RosterChip("BLACK PANTHER", "4 ft • Beast • 50D", R.drawable.sprite_black_panther, Color(0xFFD500F9), Modifier.width(114.dp))
                }
                item {
                    RosterChip("KAIFU'S SOLDIER", "5 ft • 100HP • 20D", R.drawable.sprite_kaifu_soldier_stance, Color(0xFFEF5350), Modifier.width(118.dp))
                }
                item {
                    RosterChip("MASKED SOLDIER", "5 ft • 100HP • 20W", R.drawable.sprite_masked_soldier_stance, Color(0xFFFFB74D), Modifier.width(118.dp))
                }
                item {
                    RosterChip("KAIFU", "6 ft • 500HP • 50D", R.drawable.sprite_kaifu_stance, Color(0xFFD32F2F), Modifier.width(114.dp))
                }
                item {
                    RosterChip("LEOPARD", "5 ft • 100HP • 20D", R.drawable.sprite_leopard_stance, Color(0xFF90CAF9), Modifier.width(114.dp))
                }
                item {
                    RosterChip("CHEF LEOPARD", "5 ft • 100HP • 20W", R.drawable.sprite_chef_leopard_stance, Color(0xFFFFCA28), Modifier.width(118.dp))
                }
                item {
                    RosterChip("AGNAMAAN", "6.5ft • 500HP • Claws", R.drawable.sprite_agnamaan_stance, Color(0xFFD50000), Modifier.width(118.dp))
                }
                item {
                    RosterChip("MAKKHICHOOS", "3 ft • 100HP • 20W", R.drawable.sprite_makkhichoos_stance, Color(0xFF5C6BC0), Modifier.width(118.dp))
                }
                item {
                    RosterChip("BAD WITCH", "5 ft • 100HP • 20W", R.drawable.sprite_bad_witch_stance, Color(0xFFC2185B), Modifier.width(114.dp))
                }
                item {
                    RosterChip("ICE DEVIL", "8 ft • 500HP • 6 Wpn", R.drawable.sprite_ice_devil_stance, Color(0xFFFF6D00), Modifier.width(118.dp))
                }
                item {
                    RosterChip("KAAL SAINIK", "5 ft • 100HP • 20W", R.drawable.sprite_kaal_sainik_stance, Color(0xFF26C6DA), Modifier.width(118.dp))
                }
                item {
                    RosterChip("SKANDI", "5 ft • 100HP • 20W", R.drawable.sprite_skandi_stance, Color(0xFFE53935), Modifier.width(114.dp))
                }
                item {
                    RosterChip("DAMYAN", "9 ft • 500HP • Laser", R.drawable.sprite_damyan_stance, Color(0xFF00E676), Modifier.width(118.dp))
                }
                item {
                    RosterChip("VAMBIRE GHOST", "5 ft • 100HP • 20W", R.drawable.sprite_vambire_ghost_stance, Color(0xFFFF7043), Modifier.width(120.dp))
                }
                item {
                    RosterChip("KIRMADA VAMPIRE", "9 ft • 500HP • Wings", R.drawable.sprite_kirmada_vampire_stance, Color(0xFFFF1744), Modifier.width(128.dp))
                }
                item {
                    RosterChip("KIRMADA SOUL", "6.5ft • 500HP • 50D", R.drawable.sprite_kirmada_soul_stance, Color(0xFFCE93D8), Modifier.width(114.dp))
                }
                item {
                    RosterChip("KIRMADA", "9 ft • 500HP • 50W", R.drawable.sprite_kirmada_stance, Color(0xFFFF5E42), Modifier.width(106.dp))
                }
            }
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = Color(0xFFFF7043),
                bottomColor = Color(0xFFD92616),
                lipColor = Color(0xFF871107),
                borderColor = Color(0xFF4D0802),
                cornerDp = 12.dp,
                horizontalPadding = 10.dp,
                onClick = onOpenDuel
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.SportsKabaddi, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    OutlinedArcadeText("DUEL", fontSize = 12.sp, strokeWidth = 5f)
                }
            }
        }
    }
}

@Composable
private fun HeroRosterCard(
    hero: com.example.game.model.HeroProfile,
    bonusHp: Int,
    isUnlocked: Boolean,
    isSelected: Boolean,
    isTeammateActive: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    onToggleTeammate: () -> Unit
) {
    val accent = Color(hero.accentHex)
    val hLabel = if (hero.heightFeet % 1f == 0f) "${hero.heightFeet.toInt()} ft" else "${hero.heightFeet} ft"
    val fDmg = (hero.fistDamage ?: 15f).toInt()
    val kDmg = (hero.kickDamage ?: 15f).toInt()
    val dmgLabel = if (fDmg == kDmg) "DMG $fDmg" else "F$fDmg/K$kDmg"
    val totalHp = hero.maxHp.toInt() + bonusHp

    Column(
        modifier = Modifier
            .testTag("hero_modal_card_${hero.id}")
            .width(114.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) Color(0xEE2B4478) else Color(0xCC11203B))
            .border(if (isSelected) 2.5.dp else 1.5.dp, if (isSelected) Color(0xFFFFE042) else accent, RoundedCornerShape(14.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(modifier = Modifier.height(44.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = hero.portraitRes),
                contentDescription = hero.name,
                contentScale = ContentScale.Fit,
                alpha = if (isUnlocked) 1f else 0.52f,
                modifier = Modifier.fillMaxSize()
            )
            if (!isUnlocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color(0xCC0D1424))
                        .padding(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color(0xFFFFD84D),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Text(
            text = hero.name,
            color = if (isUnlocked) accent else Color(0xFFB0BEC5),
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            maxLines = 1
        )
        Text(
            text = "$hLabel • ${totalHp}HP • $dmgLabel",
            color = Color.White,
            fontSize = 8.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        GlossyPillButton(
            heightDp = 28.dp,
            topColor = when {
                isSelected -> Color(0xFF7BE85A)
                isUnlocked -> Color(0xFF63C3FF)
                canAfford -> Color(0xFFFFEE58)
                else -> Color(0xFF78909C)
            },
            bottomColor = when {
                isSelected -> Color(0xFF289C2A)
                isUnlocked -> Color(0xFF1975C9)
                canAfford -> Color(0xFFFF9800)
                else -> Color(0xFF455A64)
            },
            lipColor = when {
                isSelected -> Color(0xFF155E17)
                isUnlocked -> Color(0xFF0C4887)
                canAfford -> Color(0xFFB35C00)
                else -> Color(0xFF263238)
            },
            borderColor = Color(0xFF0B1320),
            cornerDp = 8.dp,
            horizontalPadding = 6.dp,
            testTag = "btn_hero_action_${hero.id}",
            onClick = {
                if (isUnlocked || canAfford) onClick()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isUnlocked) {
                Text(
                    text = if (isSelected) "CONTROLLED" else "CONTROL",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.5.sp
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(11.dp))
                    Text(
                        text = "${hero.unlockCostCoins} $",
                        color = Color(0xFF2B1800),
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (isUnlocked && !isSelected) {
            GlossyPillButton(
                heightDp = 26.dp,
                topColor = if (isTeammateActive) Color(0xFFFFEA70) else Color(0xFF546E7A),
                bottomColor = if (isTeammateActive) Color(0xFFFFA000) else Color(0xFF37474F),
                lipColor = if (isTeammateActive) Color(0xFFB35C00) else Color(0xFF1C262B),
                borderColor = Color(0xFF0B1320),
                cornerDp = 8.dp,
                horizontalPadding = 6.dp,
                testTag = "btn_teammate_toggle_${hero.id}",
                onClick = onToggleTeammate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isTeammateActive) "TEAMMATE ON" else "TEAM OFF",
                    color = if (isTeammateActive) Color(0xFF2B1800) else Color(0xFFCFD8DC),
                    fontWeight = FontWeight.Black,
                    fontSize = 8.5.sp
                )
            }
        }
    }
}

@Composable
private fun RosterChip(name: String, stats: String, spriteRes: Int, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xCC11203B))
            .border(1.5.dp, accent, RoundedCornerShape(12.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = spriteRes),
            contentDescription = name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(42.dp).fillMaxWidth()
        )
        Text(name, color = accent, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
        Text(stats, color = Color.White, fontSize = 8.5.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun AbilityLevelsModalContent(
    hud: AdventureHudSnapshot,
    selectedLevel: Int,
    onSelectLevel: (Int) -> Unit,
    onPlaySelected: () -> Unit,
    onClose: () -> Unit
) {
    val stageLevels = AdventureStages.levelsFor(hud.stageId)
    val chosenDef = AdventureStages.level(hud.stageId, selectedLevel)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ModalHeader(hud.stageName.uppercase(), onClose)
        Text(
            text = "LEVEL ${chosenDef.levelNumber}: ${chosenDef.title} • ${chosenDef.subtitle}",
            color = Color(0xFFFFEA8A),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(stageLevels) { lvl ->
                val unlocked = lvl.levelNumber <= hud.unlockedLevel
                val cleared = lvl.levelNumber < hud.unlockedLevel
                LevelNodeCard(
                    lvl = lvl,
                    unlocked = unlocked,
                    cleared = cleared,
                    selected = lvl.levelNumber == selectedLevel,
                    onClick = { if (unlocked) onSelectLevel(lvl.levelNumber) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Moves: Punch (25) • Kick (35) • Jump • Dash • Shield • Burst",
                color = Color(0xFFD6E4FF),
                fontSize = 10.sp
            )
            GlossyPillButton(
                heightDp = 38.dp,
                topColor = Color(0xFFFFF266),
                bottomColor = Color(0xFFFFC107),
                lipColor = Color(0xFFD48000),
                borderColor = Color(0xFF945100),
                cornerDp = 12.dp,
                horizontalPadding = 16.dp,
                onClick = onPlaySelected
            ) {
                OutlinedArcadeText("PLAY $selectedLevel", fontSize = 14.sp, fillColor = Color(0xFF9C5100), strokeColor = Color(0xFFFFF8B0), strokeWidth = 3f)
            }
        }
    }
}

@Composable
private fun SettingsModalContent(
    hud: AdventureHudSnapshot,
    customMusicName: String?,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenCustomHud: () -> Unit,
    onPickCustomSong: () -> Unit,
    onClearCustomSong: () -> Unit,
    onOpenDuel: () -> Unit,
    onClose: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ModalHeader("SETTINGS", onClose)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = if (hud.soundEnabled) Color(0xFF7BE85A) else Color(0xFF90A4AE),
                bottomColor = if (hud.soundEnabled) Color(0xFF289C2A) else Color(0xFF546E7A),
                lipColor = if (hud.soundEnabled) Color(0xFF155E17) else Color(0xFF37474F),
                borderColor = Color(0xFF0B1320),
                cornerDp = 12.dp,
                onClick = onToggleSound,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (hud.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Sound",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    OutlinedArcadeText(if (hud.soundEnabled) "SOUND ON" else "SOUND OFF", fontSize = 12.5.sp, strokeWidth = 5f)
                }
            }
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = if (hud.hapticsEnabled) Color(0xFF63C3FF) else Color(0xFF90A4AE),
                bottomColor = if (hud.hapticsEnabled) Color(0xFF1975C9) else Color(0xFF546E7A),
                lipColor = if (hud.hapticsEnabled) Color(0xFF0C4887) else Color(0xFF37474F),
                borderColor = Color(0xFF0B1320),
                cornerDp = 12.dp,
                onClick = onToggleHaptics,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Vibration, contentDescription = "Vibration", tint = Color.White, modifier = Modifier.size(20.dp))
                    OutlinedArcadeText(if (hud.hapticsEnabled) "VIBE ON" else "VIBE OFF", fontSize = 12.5.sp, strokeWidth = 5f)
                }
            }
        }

        // Custom HUD & 1v1 Duel Mode row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = Color(0xFFFFE74C),
                bottomColor = Color(0xFFFF9800),
                lipColor = Color(0xFFB35C00),
                borderColor = Color(0xFF5D2D00),
                cornerDp = 12.dp,
                onClick = onOpenCustomHud,
                testTag = "btn_open_custom_hud",
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = "Custom HUD", tint = Color(0xFF3A1E00), modifier = Modifier.size(19.dp))
                    OutlinedArcadeText(
                        text = "CUSTOM HUD",
                        fontSize = 12.5.sp,
                        fillColor = Color(0xFF3E2000),
                        strokeColor = Color(0xFFFFF8B0),
                        strokeWidth = 3f
                    )
                }
            }
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = Color(0xFFFF7043),
                bottomColor = Color(0xFFD92616),
                lipColor = Color(0xFF871107),
                borderColor = Color(0xFF4D0802),
                cornerDp = 12.dp,
                onClick = onOpenDuel,
                testTag = "btn_open_duel",
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.SportsKabaddi, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                    OutlinedArcadeText("1V1 DUEL", fontSize = 12.5.sp, strokeWidth = 5f)
                }
            }
        }

        // Custom Song picker row (Audio file from device)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = Color(0xFFCE93D8),
                bottomColor = Color(0xFF8E24AA),
                lipColor = Color(0xFF4A148C),
                borderColor = Color(0xFF28064D),
                cornerDp = 12.dp,
                onClick = onPickCustomSong,
                testTag = "btn_pick_custom_song",
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.MusicNote, contentDescription = "Pick Song", tint = Color.White, modifier = Modifier.size(19.dp))
                    OutlinedArcadeText(
                        text = if (customMusicName.isNullOrBlank()) "BHEEM THEME" else customMusicName.take(18),
                        fontSize = 12.sp,
                        strokeWidth = 4.5f
                    )
                }
            }
            if (!customMusicName.isNullOrBlank()) {
                GlossyCircleButton(
                    sizeDp = 42.dp,
                    topColor = Color(0xFFFF7043),
                    bottomColor = Color(0xFFD92616),
                    lipColor = Color(0xFF871107),
                    borderColor = Color(0xFF4D0802),
                    testTag = "btn_clear_custom_song",
                    contentDesc = "Remove Custom Song",
                    onClick = onClearCustomSong
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove Song", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun LevelNodeCard(
    lvl: AdventureLevelDef,
    unlocked: Boolean,
    cleared: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderCol = when {
        selected -> Color(0xFFFFE042)
        lvl.isBossLevel && unlocked -> Vermilion
        unlocked -> BurnishedGold.copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.22f)
    }
    Column(
        modifier = Modifier
            .testTag("level_card_${lvl.levelNumber}")
            .minimumInteractiveComponentSize()
            .width(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected -> Color(0xEE5C3409)
                    lvl.isBossLevel -> Color(0xDD4D1111)
                    unlocked -> Color(0xDD1A3059)
                    else -> Color(0x99101622)
                }
            )
            .border(if (selected) 2.5.dp else 1.5.dp, borderCol, RoundedCornerShape(12.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!unlocked) {
                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = AshMuted, modifier = Modifier.size(14.dp))
            } else if (cleared) {
                Icon(Icons.Default.Check, contentDescription = "Cleared", tint = Color(0xFF7BFF9B), modifier = Modifier.size(14.dp))
            } else if (lvl.isBossLevel) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Boss", tint = Color(0xFFFFD84D), modifier = Modifier.size(14.dp))
            }
            Text(
                text = if (lvl.isBossLevel) "BOSS" else "LVL ${lvl.levelNumber}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (unlocked) Color(0xFFFFEA8A) else AshMuted
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = lvl.title,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = if (unlocked) BoneCream else AshMuted.copy(alpha = 0.65f),
            maxLines = 1
        )
    }
}

@Composable
fun AdventureHud(
    hud: AdventureHudSnapshot,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Bheem portrait + 200/200 Golden HP Bar + Energy Strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xDD1A2D46))
                        .border(2.2.dp, Color(0xFFFFD600), CircleShape)
                        .padding(2.dp)
                ) {
                    Image(
                        painter = painterResource(id = hud.heroPortraitRes),
                        contentDescription = hud.heroName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedArcadeText(hud.heroName, fontSize = 14.sp, fillColor = Color(0xFFFFEA8A), strokeWidth = 5f)
                        OutlinedArcadeText("${hud.hpCurrent}/${hud.hpMax}", fontSize = 12.sp, fillColor = Color.White, strokeWidth = 4f)
                    }
                    Box(
                        modifier = Modifier
                            .width(156.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xDD420D08))
                            .border(1.8.dp, Color(0xFFFDFBF0), RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hud.trailHpRatio)
                                .fillMaxHeight()
                                .background(Color(0xFFD92818))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hud.hpRatio)
                                .fillMaxHeight()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFFF885), Color(0xFFFFD800), Color(0xFFFFA000))
                                    )
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xAA160C08))
                            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hud.energyRatio)
                                .fillMaxHeight()
                                .background(if (hud.energyRatio >= 1f) Color(0xFFFF9800) else ShadowEnergyCyan)
                        )
                    }
                }
            }

            // Center: Level Progress Bar OR Level 20 Boss (and Dual Boss) HP Bars!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                if (hud.bossActive) {
                    val isMysticForm = hud.bossName.contains("SOUL") || hud.bossName.contains("MAYANDRI") || hud.bossName.contains("PANTHER")
                    val dualBoss = hud.secondBossActive
                    OutlinedArcadeText(
                        text = "${hud.bossName} (${hud.bossHpCurrent}/${hud.bossHpMax})",
                        fontSize = if (dualBoss) 11.sp else 13.sp,
                        fillColor = if (isMysticForm) Color(0xFFE1BEE7) else Color(0xFFFFB4A2),
                        strokeWidth = 4.5f
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(196.dp)
                            .height(if (dualBoss) 11.dp else 15.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isMysticForm) Color(0xEE22082E) else Color(0xEE2B0909))
                            .border(2.dp, if (isMysticForm) Color(0xFFE040FB) else Color(0xFFFFD600), RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hud.bossHpRatio)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isMysticForm) {
                                            listOf(Color(0xFF7B1FA2), Color(0xFFE040FB))
                                        } else {
                                            listOf(Color(0xFFFF5E42), Color(0xFFFFD800))
                                        }
                                    )
                                )
                        )
                    }
                    if (dualBoss) {
                        Spacer(modifier = Modifier.height(3.dp))
                        val isSecondMystic = hud.secondBossName.contains("MAYANDRI") || hud.secondBossName.contains("PANTHER") || hud.secondBossName.contains("SOUL")
                        OutlinedArcadeText(
                            text = "${hud.secondBossName} (${hud.secondBossHpCurrent}/${hud.secondBossHpMax})",
                            fontSize = 11.sp,
                            fillColor = if (isSecondMystic) Color(0xFFE1BEE7) else Color(0xFFFFB4A2),
                            strokeWidth = 4.5f
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(196.dp)
                                .height(11.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (isSecondMystic) Color(0xEE22082E) else Color(0xEE2B0909))
                                .border(2.dp, if (isSecondMystic) Color(0xFFE040FB) else Color(0xFFFFD600), RoundedCornerShape(7.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hud.secondBossHpRatio)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (isSecondMystic) {
                                                listOf(Color(0xFF7B1FA2), Color(0xFFE040FB))
                                            } else {
                                                listOf(Color(0xFFFF5E42), Color(0xFFFFD800))
                                            }
                                        )
                                    )
                            )
                        }
                    }
                } else {
                    OutlinedArcadeText("LVL ${hud.levelNumber} • ${hud.levelTitle}", fontSize = 11.sp, fillColor = Color(0xFFFFEA8A), strokeWidth = 4f)
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .width(150.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xBB160C08))
                                .border(1.2.dp, Color(0xFFFFE066), RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hud.progressRatio)
                                    .fillMaxHeight()
                                    .background(Color(0xFFFFD600))
                            )
                        }
                        Icon(Icons.Default.Flag, contentDescription = "Goal", tint = Color(0xFFFFD84D), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Right: Matching '$' Gold Coin Counter, Laddoos, KO, Glossy Teal Pause Button (ZERO text on button!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HudStatPill {
                    CoinDotIcon(sizeDp = 18.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${hud.coinsCollected}", color = Color(0xFFFFEA8A), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                HudStatPill {
                    LaddooDotIcon(sizeDp = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${hud.laddoosEaten}", color = Color(0xFF8CFFAD), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                HudStatPill {
                    Text(
                        "${hud.daanavsDefeated}/${hud.daanavsTotal}",
                        color = Color(0xFFFFB4A2),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
                GlossyCircleButton(
                    sizeDp = 42.dp,
                    topColor = Color(0xFF4EE3D4),
                    bottomColor = Color(0xFF0A8FA8),
                    lipColor = Color(0xFF065B6E),
                    borderColor = Color(0xFF043845),
                    testTag = "btn_adv_pause",
                    contentDesc = "Pause",
                    onClick = onPause
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }

        // Combo Badge
        AnimatedVisibility(
            visible = hud.comboCount >= 2 && hud.screen == AdventureScreenState.PLAYING,
            enter = scaleIn(spring(stiffness = 650f, dampingRatio = 0.55f)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp, bottom = 100.dp)
        ) {
            OutlinedArcadeText("${hud.comboCount} HITS!", fontSize = 24.sp, fillColor = Color(0xFFFFEA8A), strokeWidth = 6f)
        }
    }
}

@Composable
private fun HudStatPill(content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xDD382206), Color(0xEE180D04))))
            .border(1.5.dp, Color(0xFFFFD84D), RoundedCornerShape(16.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) { content() }
}

@Composable
fun CoinDotIcon(sizeDp: Dp) {
    StarDollarCoin(sizeDp = sizeDp)
}

@Composable
fun LaddooDotIcon(sizeDp: Dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        drawCircle(
            brush = Brush.radialGradient(colors = listOf(Color(0xFFFFCA3A), Color(0xFFE65100))),
            radius = size.minDimension * 0.48f
        )
        drawCircle(
            color = Color(0xFF4CAF50),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.58f, size.height * 0.28f)
        )
    }
}

@Composable
fun AdventureControlsOverlay(
    energyRatio: Float,
    hudLayout: CustomHudLayout = CustomHudLayout(),
    onMoveChange: (Float, Float) -> Unit,
    onJump: () -> Unit,
    onDash: () -> Unit,
    onBlockChange: (Boolean) -> Unit,
    onAction: (InputAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val burstReady = energyRatio >= 1f
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val density = LocalDensity.current
        val wPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        @Composable
        fun place(id: HudControlId, content: @Composable (Dp) -> Unit) {
            val cfg = hudLayout.get(id)
            val scaledDp = (id.baseSizeDp * cfg.scale).coerceAtLeast(48f).dp
            val sizePx = with(density) { scaledDp.toPx() }
            val ox = (wPx * cfg.xFrac - sizePx * 0.5f).roundToInt()
            val oy = (hPx * cfg.yFrac - sizePx * 0.5f).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(ox, oy) }
                    .alpha(cfg.alpha)
            ) {
                content(scaledDp)
            }
        }

        // Left: Glossy Colorful Joystick
        place(HudControlId.JOYSTICK) { sz ->
            AdventureJoystick(
                onMove = onMoveChange,
                sizeDp = sz
            )
        }

        // Right / Custom-Positioned Glossy 3D Action Buttons
        place(HudControlId.BURST) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.BURST,
                sizeDp = sz,
                topColor = if (burstReady) Color(0xFFFFEE58) else Color(0xFFBA68C8),
                bottomColor = if (burstReady) Color(0xFFFF7A00) else Color(0xFF6A1B9A),
                lipColor = if (burstReady) Color(0xFFA84300) else Color(0xFF3E0B5C),
                borderColor = if (burstReady) Color(0xFF5D2600) else Color(0xFF28063D),
                iconTint = Color.White,
                chargeProgress = energyRatio,
                testTag = "btn_adv_burst",
                contentDesc = "Burst",
                onPress = { onAction(InputAction.SHADOW) }
            )
        }
        place(HudControlId.BLOCK) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.BLOCK,
                sizeDp = sz,
                topColor = Color(0xFF52E5D6),
                bottomColor = Color(0xFF0097A7),
                lipColor = Color(0xFF005B66),
                borderColor = Color(0xFF003B42),
                iconTint = Color.White,
                testTag = "btn_adv_block",
                contentDesc = "Block",
                onHoldChange = onBlockChange
            )
        }
        place(HudControlId.DASH) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.DASH,
                sizeDp = sz,
                topColor = Color(0xFF64D2FF),
                bottomColor = Color(0xFF1572D9),
                lipColor = Color(0xFF0A4185),
                borderColor = Color(0xFF062854),
                iconTint = Color.White,
                testTag = "btn_adv_dash",
                contentDesc = "Dash",
                onPress = onDash
            )
        }
        place(HudControlId.KICK) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.KICK,
                sizeDp = sz,
                topColor = Color(0xFFFF7043),
                bottomColor = Color(0xFFD92616),
                lipColor = Color(0xFF871107),
                borderColor = Color(0xFF4D0802),
                iconTint = Color.White,
                testTag = "btn_adv_kick",
                contentDesc = "Kick",
                onPress = { onAction(InputAction.KICK) }
            )
        }
        place(HudControlId.PUNCH) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.PUNCH,
                sizeDp = sz,
                topColor = Color(0xFFFFE74C),
                bottomColor = Color(0xFFFF9800),
                lipColor = Color(0xFFB35C00),
                borderColor = Color(0xFF6E3500),
                iconTint = Color.White,
                testTag = "btn_adv_punch",
                contentDesc = "Punch",
                onPress = { onAction(InputAction.PUNCH) }
            )
        }
        place(HudControlId.JUMP) { sz ->
            GlossyActionCircleButton(
                symbol = FfActionIcon.JUMP,
                sizeDp = sz,
                topColor = Color(0xFF7BE85A),
                bottomColor = Color(0xFF289C2A),
                lipColor = Color(0xFF155E17),
                borderColor = Color(0xFF0E3D0F),
                iconTint = Color.White,
                testTag = "btn_adv_jump",
                contentDesc = "Jump",
                onPress = onJump
            )
        }
    }
}

@Composable
private fun AdventureJoystick(
    onMove: (Float, Float) -> Unit,
    sizeDp: Dp = 134.dp,
    modifier: Modifier = Modifier
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(sizeDp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.width * 0.36f
                    fun upd(p: Offset) {
                        val dx = p.x - c.x
                        val dy = p.y - c.y
                        val d = sqrt(dx * dx + dy * dy)
                        val cl = if (d > maxR) Offset(dx / d * maxR, dy / d * maxR) else Offset(dx, dy)
                        knob = cl
                        onMove((cl.x / maxR).coerceIn(-1f, 1f), (-cl.y / maxR).coerceIn(-1f, 1f))
                    }
                    upd(down.position)
                    down.consume()
                    do {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == down.id }
                        if (ch != null && ch.pressed) { upd(ch.position); ch.consume() } else break
                    } while (true)
                    active = false; knob = Offset.Zero; onMove(0f, 0f)
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.45f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x552E8BD9), Color(0x880B3259)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            drawCircle(
                color = if (active) Color(0xFFFFE566) else Color(0xCC64D2FF),
                radius = r,
                center = c,
                style = Stroke(3.dp.toPx())
            )
            drawArc(
                color = Color(0x55FFFFFF),
                startAngle = 205f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.88f, c.y - r * 0.88f),
                size = Size(r * 1.76f, r * 1.76f),
                style = Stroke(3.dp.toPx())
            )
            val kc = c + knob
            drawCircle(Color(0xFF0A325C), r * 0.38f, Offset(kc.x, kc.y + 3.dp.toPx()))
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = if (active) listOf(Color(0xFFFFEE58), Color(0xFFFF9800)) else listOf(Color(0xFF72DAFF), Color(0xFF1A78D9)),
                    startY = kc.y - r * 0.38f,
                    endY = kc.y + r * 0.38f
                ),
                radius = r * 0.38f,
                center = kc
            )
            drawCircle(Color.White.copy(alpha = 0.72f), r * 0.14f, Offset(kc.x - r * 0.09f, kc.y - r * 0.13f))
            drawCircle(Color.White, r * 0.38f, kc, style = Stroke(2.4.dp.toPx()))
        }
    }
}

@Composable
fun AdventureResultOverlay(
    hud: AdventureHudSnapshot,
    onNextLevel: () -> Unit,
    onRetry: () -> Unit,
    onStageMap: () -> Unit
) {
    val isClear = hud.screen == AdventureScreenState.LEVEL_CLEAR || hud.screen == AdventureScreenState.STAGE_COMPLETE
    val title = when (hud.screen) {
        AdventureScreenState.STAGE_COMPLETE -> "STAGE COMPLETE!"
        AdventureScreenState.LEVEL_CLEAR -> "LEVEL ${hud.levelNumber} CLEAR!"
        else -> "K.O. — TRY AGAIN"
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xB00A0809)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1F3B6E), Color(0xFF0E1D3B))))
                .border(3.dp, if (isClear) Color(0xFFFFD600) else Vermilion, RoundedCornerShape(20.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedArcadeText(
                text = title,
                fontSize = 24.sp,
                fillColor = if (isClear) Color(0xFFFFEA8A) else Color(0xFFFF7043),
                strokeWidth = 6f
            )
            Text(
                text = hud.stageName,
                style = MaterialTheme.typography.labelLarge,
                color = BoneCream.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ResultMetric("COINS", "${hud.coinsCollected}/${hud.levelTotalCoins}")
                ResultMetric("LADDOOS", "${hud.laddoosEaten}")
                ResultMetric("K.O.", "${hud.daanavsDefeated}/${hud.daanavsTotal}")
            }
            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlossyPillButton(
                    heightDp = 42.dp,
                    topColor = Color(0xFF63C3FF),
                    bottomColor = Color(0xFF1975C9),
                    lipColor = Color(0xFF0C4887),
                    borderColor = Color(0xFF072B52),
                    onClick = onStageMap,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                GlossyPillButton(
                    heightDp = 42.dp,
                    topColor = Color(0xFFFF7043),
                    bottomColor = Color(0xFFD92616),
                    lipColor = Color(0xFF871107),
                    borderColor = Color(0xFF4D0802),
                    onClick = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                if (hud.screen == AdventureScreenState.LEVEL_CLEAR) {
                    GlossyPillButton(
                        heightDp = 42.dp,
                        topColor = Color(0xFFFFF266),
                        bottomColor = Color(0xFFFFC107),
                        lipColor = Color(0xFFD48000),
                        borderColor = Color(0xFF945100),
                        onClick = onNextLevel,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        OutlinedArcadeText("NEXT", fontSize = 15.sp, fillColor = Color(0xFF9C5100), strokeColor = Color(0xFFFFF8B0), strokeWidth = 3f)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedArcadeText(value, fontSize = 20.sp, fillColor = Color(0xFFFFEA8A), strokeWidth = 5f)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD6E4FF))
    }
}

@Composable
fun AdventurePauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onStageMap: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xBB0A0809)), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1F3B6E), Color(0xFF0E1D3B))))
                .border(2.5.dp, Color(0xFFFFD84D), RoundedCornerShape(20.dp))
                .padding(horizontal = 26.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedArcadeText("PAUSED", fontSize = 24.sp, fillColor = Color(0xFFFFEA8A), strokeWidth = 6f)
            GlossyPillButton(
                heightDp = 44.dp,
                topColor = Color(0xFFFFF266),
                bottomColor = Color(0xFFFFC107),
                lipColor = Color(0xFFD48000),
                borderColor = Color(0xFF945100),
                onClick = onResume,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedArcadeText("RESUME", fontSize = 16.sp, fillColor = Color(0xFF9C5100), strokeColor = Color(0xFFFFF8B0), strokeWidth = 3f)
            }
            GlossyPillButton(
                heightDp = 42.dp,
                topColor = Color(0xFF7BE85A),
                bottomColor = Color(0xFF289C2A),
                lipColor = Color(0xFF155E17),
                borderColor = Color(0xFF0E3D0F),
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedArcadeText("RESTART", fontSize = 15.sp, strokeWidth = 5f)
            }
            GlossyPillButton(
                heightDp = 42.dp,
                topColor = Color(0xFF63C3FF),
                bottomColor = Color(0xFF1975C9),
                lipColor = Color(0xFF0C4887),
                borderColor = Color(0xFF072B52),
                onClick = onStageMap,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedArcadeText("HOME", fontSize = 15.sp, strokeWidth = 5f)
            }
        }
    }
}
