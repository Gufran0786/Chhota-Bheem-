package com.example.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.ArenaId
import com.example.game.model.Difficulty
import com.example.game.model.DojoOpponents
import com.example.game.model.GameHudSnapshot
import com.example.game.model.HeroProfile
import com.example.game.model.MatchWinner
import com.example.game.model.OpponentProfile
import com.example.game.model.PlayableHeroes
import com.example.game.model.WeaponType
import com.example.ui.theme.AshMuted
import com.example.ui.theme.BoneCream
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CharcoalPanel
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.InkVoid
import com.example.ui.theme.PaleGold
import com.example.ui.theme.RimHairline
import com.example.ui.theme.Vermilion

@Composable
fun MainMenuOverlay(
    hud: GameHudSnapshot,
    onFight: () -> Unit,
    onSelectHero: (String) -> Unit,
    onSelectWeapon: (WeaponType) -> Unit,
    onSelectArena: (ArenaId) -> Unit,
    onSelectOpponent: (Int) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onBackToAdventure: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x3808182C), Color.Transparent, Color.Transparent, Color(0xC2090C12))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Top-right Audio, Haptics & Back-to-Adventure controls
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .testTag("btn_back_to_adventure")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CharcoalPanel)
                    .border(1.dp, BurnishedGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onBackToAdventure)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to stage map",
                    tint = BurnishedGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "STAGES",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = PaleGold
                )
            }

            if (hud.totalWins > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(CharcoalPanel)
                        .border(1.dp, RimHairline, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${hud.totalWins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PaleGold
                    )
                }
            }

            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier
                    .testTag("btn_toggle_haptics")
                    .clip(CircleShape)
                    .background(CharcoalPanel)
                    .border(1.dp, RimHairline, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = stringResource(R.string.desc_settings_haptics),
                    tint = if (hud.hapticsEnabled) BurnishedGold else AshMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .testTag("btn_toggle_sound")
                    .clip(CircleShape)
                    .background(CharcoalPanel)
                    .border(1.dp, RimHairline, CircleShape)
            ) {
                Icon(
                    imageVector = if (hud.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (hud.soundEnabled) stringResource(R.string.action_sound_on) else stringResource(R.string.action_sound_off),
                    tint = if (hud.soundEnabled) BurnishedGold else AshMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Top-left Title Lockup
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(
                text = stringResource(R.string.title_shadow_blade),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 34.sp,
                    letterSpacing = 5.sp
                ),
                color = PaleGold
            )
            Text(
                text = stringResource(R.string.subtitle_dojo),
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                color = Vermilion
            )
        }

        // Bottom Loadout Controls + FIGHT CTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Playable Hero Roster
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_hero),
                        style = MaterialTheme.typography.labelSmall,
                        color = AshMuted,
                        modifier = Modifier.width(56.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PlayableHeroes) { hero ->
                            val isUnlocked = hero.id in hud.unlockedHeroIds
                            HeroCardChip(
                                hero = hero,
                                unlocked = isUnlocked,
                                canAfford = hud.totalCoins >= hero.unlockCostCoins,
                                selected = hud.selectedHeroId == hero.id,
                                onClick = {
                                    if (isUnlocked || hud.totalCoins >= hero.unlockCostCoins) {
                                        onSelectHero(hero.id)
                                    }
                                }
                            )
                        }
                    }
                }

                // Villains / Opponents Ladder
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_opponent),
                        style = MaterialTheme.typography.labelSmall,
                        color = AshMuted,
                        modifier = Modifier.width(56.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DojoOpponents) { opp ->
                            VillainCardChip(
                                opp = opp,
                                selected = hud.opponentIndex == opp.index,
                                onClick = { onSelectOpponent(opp.index) }
                            )
                        }
                    }
                }

                // Arena + Difficulty (+ Weapon only when hero supports switching weapons)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hud.playerLocksWeapon) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            WeaponType.entries.forEach { w ->
                                CompactChoiceChip(
                                    text = w.displayName,
                                    selected = hud.selectedWeapon == w,
                                    accent = BurnishedGold,
                                    testTag = "weapon_${w.name.lowercase()}",
                                    onClick = { onSelectWeapon(w) }
                                )
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(ArenaId.entries) { arena ->
                            CompactChoiceChip(
                                text = arena.displayName,
                                selected = hud.selectedArena == arena,
                                accent = Color(arena.accentHex),
                                testTag = "arena_${arena.name.lowercase()}",
                                onClick = { onSelectArena(arena) }
                            )
                        }
                        items(Difficulty.entries) { diff ->
                            CompactChoiceChip(
                                text = diff.displayName,
                                selected = hud.selectedDifficulty == diff,
                                accent = Vermilion,
                                testTag = "diff_${diff.name.lowercase()}",
                                onClick = { onSelectDifficulty(diff) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(horizontalAlignment = Alignment.End) {
                Button(
                    onClick = onFight,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE63917),
                        contentColor = Color(0xFFFFF3B0)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .testTag("btn_fight")
                        .size(width = 166.dp, height = 58.dp)
                        .border(2.5.dp, Color(0xFFFFD84D), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_fight),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = CinzelFontFamily,
                            fontSize = 20.sp,
                            letterSpacing = 2.5.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.label_hint_controls),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    color = BoneCream.copy(alpha = 0.62f)
                )
            }
        }
    }
}

@Composable
private fun HeroCardChip(
    hero: HeroProfile,
    unlocked: Boolean,
    canAfford: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(hero.accentHex)
    val statsLine = if (unlocked) {
        buildString {
            append(if (hero.heightFeet % 1f == 0f) "${hero.heightFeet.toInt()}ft" else "${hero.heightFeet}ft")
            append(" • ${hero.maxHp.toInt()} HP")
            val f = hero.fistDamage?.toInt()
            val k = hero.kickDamage?.toInt()
            if (f != null && k != null) {
                if (f == k) append(" • ${f}DMG") else append(" • ${f}F/${k}K")
            }
        }
    } else {
        "Unlock ${hero.unlockCostCoins} Coins"
    }
    Row(
        modifier = Modifier
            .testTag("hero_${hero.id}")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else CharcoalPanel)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else BoneCream.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = unlocked || canAfford, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xEE1F1612))
                .border(1.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = hero.portraitRes),
                contentDescription = hero.name,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                alpha = if (unlocked) 1f else 0.45f,
                modifier = Modifier.fillMaxSize()
            )
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = BurnishedGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column {
            Text(
                text = hero.name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (selected) PaleGold else if (unlocked) BoneCream else AshMuted
            )
            Text(
                text = statsLine,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = when {
                    selected -> PaleGold.copy(alpha = 0.85f)
                    !unlocked && canAfford -> BurnishedGold
                    else -> AshMuted
                }
            )
        }
    }
}

@Composable
private fun VillainCardChip(
    opp: OpponentProfile,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(opp.accentHex)
    val statsLine = buildString {
        append(if (opp.heightFeet % 1f == 0f) "${opp.heightFeet.toInt()}ft" else "${opp.heightFeet}ft")
        append(" • ${opp.maxHp.toInt()} HP")
        if (opp.weaponDamage != null) append(" • ${opp.weaponDamage.toInt()}W")
    }
    Row(
        modifier = Modifier
            .testTag("opp_${opp.index}")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else CharcoalPanel)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else BoneCream.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xEE1F1612))
                .border(1.dp, accent, CircleShape)
        ) {
            Image(
                painter = painterResource(id = opp.portraitRes),
                contentDescription = opp.name,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column {
            Text(
                text = opp.name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (selected) PaleGold else BoneCream
            )
            Text(
                text = statsLine,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (selected) PaleGold.copy(alpha = 0.85f) else AshMuted
            )
        }
    }
}

@Composable
private fun CompactChoiceChip(
    text: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else CharcoalPanel)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else BoneCream.copy(alpha = 0.22f),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (selected) PaleGold else BoneCream.copy(alpha = 0.78f),
            maxLines = 1
        )
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xBB0A0809)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xEE141012))
                .border(1.5.dp, BurnishedGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.label_paused),
                style = MaterialTheme.typography.displayMedium,
                color = PaleGold
            )

            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = InkVoid),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_resume")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.titleMedium)
            }

            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_restart")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = BoneCream, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.titleMedium, color = BoneCream)
            }

            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_menu")
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = AshMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_dojo), style = MaterialTheme.typography.titleMedium, color = AshMuted)
            }
        }
    }
}

@Composable
fun MatchOverOverlay(
    hud: GameHudSnapshot,
    onNextOpponent: () -> Unit,
    onRematch: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isWin = hud.winner == MatchWinner.PLAYER

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xA60A0809)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xEE141012))
                .border(2.dp, if (isWin) BurnishedGold else Vermilion, RoundedCornerShape(16.dp))
                .padding(horizontal = 32.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hud.bannerTitle.ifEmpty {
                    if (isWin) stringResource(R.string.label_victory) else stringResource(R.string.label_defeat)
                },
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp, letterSpacing = 4.sp),
                color = if (isWin) PaleGold else Vermilion,
                textAlign = TextAlign.Center
            )
            Text(
                text = hud.bannerSubtitle,
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                color = BoneCream.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResultStat(label = stringResource(R.string.label_stats_combo), value = "${hud.maxCombo}")
                ResultStat(label = stringResource(R.string.label_stats_heads), value = "${hud.headHits}")
                ResultStat(label = stringResource(R.string.label_stats_wins), value = "${hud.totalWins}")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onMenu,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_result_dojo")
                ) {
                    Text(stringResource(R.string.action_dojo), color = BoneCream, style = MaterialTheme.typography.titleSmall)
                }

                OutlinedButton(
                    onClick = onRematch,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_result_rematch")
                ) {
                    Text(stringResource(R.string.action_restart), color = PaleGold, style = MaterialTheme.typography.titleSmall)
                }

                if (isWin) {
                    Button(
                        onClick = onNextOpponent,
                        colors = ButtonDefaults.buttonColors(containerColor = Vermilion, contentColor = PaleGold),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("btn_next_duel")
                    ) {
                        Text(stringResource(R.string.action_next_opponent), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
            color = PaleGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AshMuted
        )
    }
}
