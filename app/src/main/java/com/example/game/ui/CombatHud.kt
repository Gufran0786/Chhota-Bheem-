package com.example.game.ui

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.GameHudSnapshot
import com.example.game.model.GameMode
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PaleGold
import com.example.ui.theme.ShadowEnergyCyan
import com.example.ui.theme.ShadowEnergyDeep

@Composable
fun CombatHud(
    hud: GameHudSnapshot,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Classic Street Fighter Arcade Top Bar: 1P score + yellow HP bar + fiery KO/99 + yellow HP bar + 2P score
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 1P (Player / Bheem) Side
            ArcadeFighterBar(
                tag = "1P",
                score = hud.playerScore,
                name = hud.playerName,
                hpCurrent = hud.playerHpCurrent,
                hpMax = hud.playerHpMax,
                hp = hud.playerHp,
                trailHp = hud.playerTrailHp,
                energy = hud.playerEnergy,
                roundsWon = hud.playerRoundsWon,
                isLeftSide = true,
                portraitRes = hud.playerPortraitRes,
                modifier = Modifier.weight(1f)
            )

            // Center KO Badge + Glowing 99 Timer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 14.dp)
            ) {
                OutlinedArcadeText(
                    text = "KO",
                    textSizeSp = 24f,
                    fillTop = android.graphics.Color.WHITE,
                    fillBottom = android.graphics.Color.rgb(255, 232, 195),
                    strokeColor = android.graphics.Color.rgb(58, 12, 32),
                    strokeWidthPx = 7f,
                    skewX = -0.06f,
                    widthDp = 50.dp,
                    heightDp = 26.dp
                )
                OutlinedArcadeText(
                    text = hud.roundTimer.toString().padStart(2, '0'),
                    textSizeSp = 26f,
                    fillTop = if (hud.roundTimer <= 10) android.graphics.Color.rgb(255, 190, 90)
                    else android.graphics.Color.rgb(255, 212, 102),
                    fillBottom = if (hud.roundTimer <= 10) android.graphics.Color.rgb(255, 58, 28)
                    else android.graphics.Color.rgb(235, 108, 24),
                    strokeColor = android.graphics.Color.rgb(42, 14, 6),
                    strokeWidthPx = 6f,
                    skewX = 0f,
                    widthDp = 48.dp,
                    heightDp = 26.dp
                )
            }

            // 2P (Opponent) Side
            ArcadeFighterBar(
                tag = "2P",
                score = hud.enemyScore,
                name = hud.enemyName,
                hpCurrent = hud.enemyHpCurrent,
                hpMax = hud.enemyHpMax,
                hp = hud.enemyHp,
                trailHp = hud.enemyTrailHp,
                energy = hud.enemyEnergy,
                roundsWon = hud.enemyRoundsWon,
                isLeftSide = false,
                portraitRes = hud.enemyPortraitRes,
                modifier = Modifier.weight(1f)
            )

            // Pause button (keeps full 48dp accessible touch target)
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .testTag("btn_pause")
                    .clip(CircleShape)
                    .background(Color(0x99180D08))
                    .border(1.5.dp, Color(0xFFFFD866).copy(alpha = 0.72f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = stringResource(R.string.action_pause),
                    tint = Color(0xFFFFE57F),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Player Combo Counter (fiery arcade outline)
        AnimatedVisibility(
            visible = hud.playerCombo >= 2 && hud.mode == GameMode.FIGHTING,
            enter = scaleIn(spring(stiffness = 650f, dampingRatio = 0.55f)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp, bottom = 104.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                OutlinedArcadeText(
                    text = "${hud.playerCombo}",
                    textSizeSp = 40f,
                    fillTop = android.graphics.Color.rgb(255, 245, 165),
                    fillBottom = android.graphics.Color.rgb(255, 130, 18),
                    strokeColor = android.graphics.Color.rgb(88, 12, 6),
                    strokeWidthPx = 8f,
                    skewX = -0.14f,
                    align = Paint.Align.LEFT,
                    widthDp = 76.dp,
                    heightDp = 42.dp
                )
                OutlinedArcadeText(
                    text = "HITS!",
                    textSizeSp = 15f,
                    fillTop = android.graphics.Color.rgb(255, 232, 145),
                    fillBottom = android.graphics.Color.rgb(235, 58, 16),
                    strokeColor = android.graphics.Color.rgb(55, 8, 4),
                    strokeWidthPx = 5f,
                    skewX = -0.12f,
                    align = Paint.Align.LEFT,
                    widthDp = 70.dp,
                    heightDp = 20.dp
                )
            }
        }

        // Fiery Burning Arcade Splash Banner (FIGHT! / K.O.! / ROUND 1 / PERFECT!)
        AnimatedVisibility(
            visible = hud.bannerTitle.isNotEmpty() && (hud.mode == GameMode.ROUND_INTRO || hud.mode == GameMode.ROUND_OVER),
            enter = scaleIn(spring(stiffness = 420f, dampingRatio = 0.58f)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 24.dp)
        ) {
            FieryArcadeBanner(
                title = hud.bannerTitle,
                subtitle = hud.bannerSubtitle
            )
        }
    }
}

@Composable
private fun ArcadeFighterBar(
    tag: String,
    score: Int,
    name: String,
    hpCurrent: Int,
    hpMax: Int,
    hp: Float,
    trailHp: Float,
    energy: Float,
    roundsWon: Int,
    isLeftSide: Boolean,
    @DrawableRes portraitRes: Int?,
    modifier: Modifier = Modifier
) {
    val scoreText = score.coerceAtLeast(0).toString().padStart(6, '0')
    Column(
        modifier = modifier,
        horizontalAlignment = if (isLeftSide) Alignment.Start else Alignment.End
    ) {
        // Row 1: "1P 000000" / "2P 000000" + Round win diamonds
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLeftSide) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedArcadeText(
                        text = tag,
                        textSizeSp = 15f,
                        fillTop = android.graphics.Color.rgb(255, 224, 130),
                        fillBottom = android.graphics.Color.rgb(235, 118, 28),
                        strokeColor = android.graphics.Color.rgb(42, 16, 6),
                        strokeWidthPx = 4.5f,
                        skewX = 0f,
                        align = Paint.Align.LEFT,
                        widthDp = 26.dp,
                        heightDp = 18.dp
                    )
                    OutlinedArcadeText(
                        text = scoreText,
                        textSizeSp = 15f,
                        fillTop = android.graphics.Color.rgb(255, 232, 145),
                        fillBottom = android.graphics.Color.rgb(240, 128, 32),
                        strokeColor = android.graphics.Color.rgb(42, 16, 6),
                        strokeWidthPx = 4.5f,
                        skewX = 0f,
                        align = Paint.Align.LEFT,
                        widthDp = 76.dp,
                        heightDp = 18.dp
                    )
                }
                RoundDiamonds(
                    wins = roundsWon,
                    activeColor = Color(0xFFFFD600),
                    modifier = Modifier.padding(end = 4.dp)
                )
            } else {
                RoundDiamonds(
                    wins = roundsWon,
                    activeColor = Color(0xFFFF5E42),
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedArcadeText(
                        text = tag,
                        textSizeSp = 15f,
                        fillTop = android.graphics.Color.rgb(255, 224, 130),
                        fillBottom = android.graphics.Color.rgb(235, 118, 28),
                        strokeColor = android.graphics.Color.rgb(42, 16, 6),
                        strokeWidthPx = 4.5f,
                        skewX = 0f,
                        align = Paint.Align.RIGHT,
                        widthDp = 26.dp,
                        heightDp = 18.dp
                    )
                    OutlinedArcadeText(
                        text = scoreText,
                        textSizeSp = 15f,
                        fillTop = android.graphics.Color.rgb(255, 232, 145),
                        fillBottom = android.graphics.Color.rgb(240, 128, 32),
                        strokeColor = android.graphics.Color.rgb(42, 16, 6),
                        strokeWidthPx = 4.5f,
                        skewX = 0f,
                        align = Paint.Align.RIGHT,
                        widthDp = 76.dp,
                        heightDp = 18.dp
                    )
                }
            }
        }

        // Row 2: Bright Golden-Yellow Arcade Health Bar with crisp white border bevel & red damage drain
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xDD420D08))
                .border(2.dp, Color(0xFFFDFBF0), RoundedCornerShape(3.dp))
        ) {
            // Delayed crimson damage trail bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(trailHp.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .align(if (isLeftSide) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF6E40), Color(0xFFD92818))
                        )
                    )
            )
            // Active golden-yellow glowing HP bar (drains inward toward center KO badge!)
            Box(
                modifier = Modifier
                    .fillMaxWidth(hp.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .align(if (isLeftSide) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFF885),
                                Color(0xFFFFD800),
                                Color(0xFFFFA800)
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Row 3: Compact 3D CGI Portrait + Outlined Name + Exact HP Readout + Thin Shadow Energy Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isLeftSide) Arrangement.Start else Arrangement.End
        ) {
            if (isLeftSide) {
                if (portraitRes != null) {
                    PortraitBadge(resId = portraitRes, borderColor = Color(0xFFFFD600))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Column(horizontalAlignment = Alignment.Start) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedArcadeText(
                            text = name,
                            textSizeSp = 15f,
                            fillTop = android.graphics.Color.rgb(255, 240, 175),
                            fillBottom = android.graphics.Color.rgb(245, 165, 42),
                            strokeColor = android.graphics.Color.rgb(38, 14, 6),
                            strokeWidthPx = 4.5f,
                            skewX = -0.05f,
                            align = Paint.Align.LEFT,
                            widthDp = 82.dp,
                            heightDp = 18.dp
                        )
                        OutlinedArcadeText(
                            text = "$hpCurrent/$hpMax",
                            textSizeSp = 12f,
                            fillTop = android.graphics.Color.WHITE,
                            fillBottom = android.graphics.Color.rgb(255, 224, 130),
                            strokeColor = android.graphics.Color.rgb(32, 12, 6),
                            strokeWidthPx = 4f,
                            skewX = 0f,
                            align = Paint.Align.LEFT,
                            widthDp = 64.dp,
                            heightDp = 15.dp
                        )
                    }
                    EnergyStrip(energy = energy, isLeftSide = true)
                }
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedArcadeText(
                            text = "$hpCurrent/$hpMax",
                            textSizeSp = 12f,
                            fillTop = android.graphics.Color.WHITE,
                            fillBottom = android.graphics.Color.rgb(255, 224, 130),
                            strokeColor = android.graphics.Color.rgb(32, 12, 6),
                            strokeWidthPx = 4f,
                            skewX = 0f,
                            align = Paint.Align.RIGHT,
                            widthDp = 64.dp,
                            heightDp = 15.dp
                        )
                        OutlinedArcadeText(
                            text = name,
                            textSizeSp = 15f,
                            fillTop = android.graphics.Color.rgb(255, 240, 175),
                            fillBottom = android.graphics.Color.rgb(245, 165, 42),
                            strokeColor = android.graphics.Color.rgb(38, 14, 6),
                            strokeWidthPx = 4.5f,
                            skewX = -0.05f,
                            align = Paint.Align.RIGHT,
                            widthDp = 82.dp,
                            heightDp = 18.dp
                        )
                    }
                    EnergyStrip(energy = energy, isLeftSide = false)
                }
                if (portraitRes != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    PortraitBadge(resId = portraitRes, borderColor = Color(0xFFFF5E42))
                }
            }
        }
    }
}

@Composable
private fun EnergyStrip(energy: Float, isLeftSide: Boolean) {
    Box(
        modifier = Modifier
            .width(126.dp)
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xAA160C08))
            .border(0.75.dp, Color(0xAAFFFFFF), RoundedCornerShape(3.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(energy.coerceIn(0f, 1f))
                .fillMaxHeight()
                .align(if (isLeftSide) Alignment.CenterStart else Alignment.CenterEnd)
                .background(
                    Brush.horizontalGradient(
                        colors = if (energy >= 1f) listOf(Color(0xFFFFF59D), Color(0xFFFF9800))
                        else listOf(ShadowEnergyDeep, ShadowEnergyCyan)
                    )
                )
        )
    }
}

@Composable
private fun FieryArcadeBanner(
    title: String,
    subtitle: String
) {
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .width(420.dp)
                .height(94.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val isActionSplash = title == "FIGHT!" || title == "K.O.!" || title == "PERFECT!"

            // Subtle fiery wind streaks radiating horizontally behind FIGHT! / K.O.!
            if (isActionSplash) {
                for (i in 0..5) {
                    val yy = h * (0.24f + i * 0.11f)
                    val spread = w * (0.44f - kotlin.math.abs(i - 2.5f) * 0.04f)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color(0x99FF5722), Color(0xAAFFEB3B), Color(0x99FF5722), Color.Transparent)
                        ),
                        start = Offset(cx - spread, yy + 6f),
                        end = Offset(cx + spread, yy - 6f),
                        strokeWidth = if (i % 2 == 0) 6f else 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            val textSizePx = (h * 0.78f).coerceIn(58f, 118f)
            paint.textSize = textSizePx
            paint.textSkewX = -0.18f
            val baseY = h * 0.74f

            // Layer 1: Deep crimson outer flame glow
            paint.style = Paint.Style.STROKE
            paint.strokeJoin = Paint.Join.ROUND
            paint.strokeWidth = textSizePx * 0.24f
            paint.shader = null
            paint.color = android.graphics.Color.argb(175, 130, 12, 6)
            drawContext.canvas.nativeCanvas.drawText(title, cx + 2f, baseY + 4f, paint)

            // Layer 2: Crisp dark maroon/black arcade border
            paint.strokeWidth = textSizePx * 0.12f
            paint.color = android.graphics.Color.rgb(68, 8, 4)
            drawContext.canvas.nativeCanvas.drawText(title, cx, baseY, paint)

            // Layer 3: Fiery orange -> cream-gold vertical gradient fill
            paint.style = Paint.Style.FILL
            paint.shader = LinearGradient(
                0f,
                baseY - textSizePx * 0.85f,
                0f,
                baseY + 4f,
                intArrayOf(
                    android.graphics.Color.rgb(255, 250, 190),
                    android.graphics.Color.rgb(255, 186, 36),
                    android.graphics.Color.rgb(255, 78, 12),
                    android.graphics.Color.rgb(205, 26, 8)
                ),
                floatArrayOf(0f, 0.36f, 0.74f, 1f),
                Shader.TileMode.CLAMP
            )
            drawContext.canvas.nativeCanvas.drawText(title, cx, baseY, paint)

            // Layer 4: Thin bright white-gold inner edge spark
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.2f
            paint.color = android.graphics.Color.argb(210, 255, 248, 210)
            drawContext.canvas.nativeCanvas.drawText(title, cx, baseY, paint)

            if (subtitle.isNotEmpty()) {
                subPaint.textSize = (h * 0.22f).coerceIn(18f, 34f)
                subPaint.letterSpacing = 0.16f
                val subY = h * 0.96f
                subPaint.style = Paint.Style.STROKE
                subPaint.strokeWidth = 6f
                subPaint.color = android.graphics.Color.rgb(32, 10, 6)
                drawContext.canvas.nativeCanvas.drawText(subtitle, cx, subY, subPaint)
                subPaint.style = Paint.Style.FILL
                subPaint.color = android.graphics.Color.rgb(255, 242, 196)
                drawContext.canvas.nativeCanvas.drawText(subtitle, cx, subY, subPaint)
            }
        }
    }
}

@Composable
private fun OutlinedArcadeText(
    text: String,
    textSizeSp: Float,
    fillTop: Int,
    fillBottom: Int,
    strokeColor: Int,
    strokeWidthPx: Float,
    skewX: Float,
    widthDp: Dp,
    heightDp: Dp,
    align: Paint.Align = Paint.Align.CENTER
) {
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            strokeJoin = Paint.Join.ROUND
        }
    }
    Canvas(modifier = Modifier.size(width = widthDp, height = heightDp)) {
        val density = this.density
        val sizePx = textSizeSp * density
        paint.textSize = sizePx
        paint.textAlign = align
        paint.textSkewX = skewX
        val x = when (align) {
            Paint.Align.LEFT -> 3f
            Paint.Align.RIGHT -> size.width - 3f
            else -> size.width * 0.5f
        }
        val fm = paint.fontMetrics
        val baseline = size.height * 0.5f - (fm.ascent + fm.descent) * 0.5f

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidthPx
        paint.shader = null
        paint.color = strokeColor
        drawContext.canvas.nativeCanvas.drawText(text, x, baseline, paint)

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f,
            baseline + fm.ascent,
            0f,
            baseline + fm.descent,
            fillTop,
            fillBottom,
            Shader.TileMode.CLAMP
        )
        drawContext.canvas.nativeCanvas.drawText(text, x, baseline, paint)
    }
}

@Composable
private fun PortraitBadge(
    @DrawableRes resId: Int,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(0xDD1A2D46))
            .border(1.5.dp, borderColor, CircleShape)
            .padding(1.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = stringResource(R.string.desc_hero_portrait),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
private fun RoundDiamonds(
    wins: Int,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        repeat(2) { idx ->
            val filled = idx < wins
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .rotate(45f)
                    .background(if (filled) activeColor else Color(0x99180D08))
                    .border(1.2.dp, if (filled) PaleGold else BurnishedGold.copy(alpha = 0.7f))
            )
        }
    }
}
