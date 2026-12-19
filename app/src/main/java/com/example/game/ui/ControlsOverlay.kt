package com.example.game.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.InputAction
import com.example.game.model.WeaponType
import com.example.ui.theme.BoneCream
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.InkVoid
import com.example.ui.theme.PaleGold
import com.example.ui.theme.ShadowEnergyCyan
import com.example.ui.theme.Vermilion
import kotlin.math.sqrt

@Composable
fun ControlsOverlay(
    selectedWeapon: WeaponType,
    playerEnergy: Float,
    nearThrowRange: Boolean,
    onJoystickChange: (x: Float, y: Float) -> Unit,
    onAction: (InputAction) -> Unit,
    onSmartRoll: () -> Unit,
    onBlockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val shadowReady = playerEnergy >= 1f

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Left: Glossy colorful virtual joystick
        VirtualJoystick(
            onMove = onJoystickChange,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 8.dp, start = 6.dp)
        )

        // Right: Colorful glossy 3D action buttons — ZERO text, bold symbols only!
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 4.dp, end = 6.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top utility row: Burst + Block + Roll
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyActionCircleButton(
                    symbol = FfActionIcon.BURST,
                    sizeDp = 58.dp,
                    topColor = if (shadowReady) Color(0xFFFFEE58) else Color(0xFFBA68C8),
                    bottomColor = if (shadowReady) Color(0xFFFF7A00) else Color(0xFF6A1B9A),
                    lipColor = if (shadowReady) Color(0xFFA84300) else Color(0xFF3E0B5C),
                    borderColor = if (shadowReady) Color(0xFF5D2600) else Color(0xFF28063D),
                    iconTint = Color.White,
                    chargeProgress = playerEnergy,
                    testTag = "btn_shadow",
                    contentDesc = stringResource(R.string.label_control_shadow),
                    onPress = { onAction(InputAction.SHADOW) }
                )

                GlossyActionCircleButton(
                    symbol = FfActionIcon.BLOCK,
                    sizeDp = 60.dp,
                    topColor = Color(0xFF52E5D6),
                    bottomColor = Color(0xFF0097A7),
                    lipColor = Color(0xFF005B66),
                    borderColor = Color(0xFF003B42),
                    iconTint = Color.White,
                    testTag = "btn_block",
                    contentDesc = stringResource(R.string.label_control_block),
                    onHoldChange = onBlockChange
                )

                GlossyActionCircleButton(
                    symbol = FfActionIcon.DASH,
                    sizeDp = 58.dp,
                    topColor = Color(0xFF64D2FF),
                    bottomColor = Color(0xFF1572D9),
                    lipColor = Color(0xFF0A4185),
                    borderColor = Color(0xFF062854),
                    iconTint = Color.White,
                    testTag = "btn_roll",
                    contentDesc = stringResource(R.string.label_control_dodge),
                    onPress = onSmartRoll
                )
            }

            // Primary Combat Row: Kick + Punch/Throw
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                GlossyActionCircleButton(
                    symbol = FfActionIcon.KICK,
                    sizeDp = 74.dp,
                    topColor = Color(0xFFFF7043),
                    bottomColor = Color(0xFFD92616),
                    lipColor = Color(0xFF871107),
                    borderColor = Color(0xFF4D0802),
                    iconTint = Color.White,
                    testTag = "btn_kick",
                    contentDesc = stringResource(R.string.label_control_kick),
                    onPress = { onAction(InputAction.KICK) }
                )

                GlossyActionCircleButton(
                    symbol = if (nearThrowRange) FfActionIcon.THROW else FfActionIcon.PUNCH,
                    sizeDp = 84.dp,
                    topColor = if (nearThrowRange) Color(0xFF4CE8FF) else Color(0xFFFFE74C),
                    bottomColor = if (nearThrowRange) Color(0xFF0088B8) else Color(0xFFFF9800),
                    lipColor = if (nearThrowRange) Color(0xFF004F6B) else Color(0xFFB35C00),
                    borderColor = if (nearThrowRange) Color(0xFF003245) else Color(0xFF6E3500),
                    iconTint = Color.White,
                    testTag = "btn_punch",
                    contentDesc = stringResource(R.string.label_control_punch),
                    onPress = {
                        onAction(if (nearThrowRange) InputAction.THROW else InputAction.PUNCH)
                    }
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerSize = 138.dp
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }
    val desc = stringResource(R.string.label_joystick)

    Box(
        modifier = modifier
            .size(outerSize)
            .testTag("virtual_joystick")
            .semantics { contentDescription = desc }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.width * 0.36f

                    fun update(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = sqrt(dx * dx + dy * dy)
                        val clamped = if (dist > maxRadius) {
                            Offset(dx / dist * maxRadius, dy / dist * maxRadius)
                        } else {
                            Offset(dx, dy)
                        }
                        knobOffset = clamped
                        onMove(
                            (clamped.x / maxRadius).coerceIn(-1f, 1f),
                            (-clamped.y / maxRadius).coerceIn(-1f, 1f)
                        )
                    }

                    update(down.position)
                    down.consume()

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            if (change.pressed) {
                                update(change.position)
                                change.consume()
                            } else {
                                break
                            }
                        } else {
                            break
                        }
                    } while (true)

                    active = false
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.46f
            val c = Offset(size.width / 2f, size.height / 2f)

            // Glossy translucent sky-blue arcade ring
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
                style = Stroke(width = 3.dp.toPx())
            )
            // Glossy curved inner highlight
            drawArc(
                color = Color(0x55FFFFFF),
                startAngle = 205f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.88f, c.y - r * 0.88f),
                size = androidx.compose.ui.geometry.Size(r * 1.76f, r * 1.76f),
                style = Stroke(width = 3.dp.toPx())
            )
            // Inner glossy golden-blue thumb knob
            val knobCenter = c + knobOffset
            drawCircle(
                color = Color(0xFF0A325C),
                radius = r * 0.40f,
                center = Offset(knobCenter.x, knobCenter.y + 3.dp.toPx())
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = if (active) {
                        listOf(Color(0xFFFFEE58), Color(0xFFFF9800))
                    } else {
                        listOf(Color(0xFF72DAFF), Color(0xFF1A78D9))
                    },
                    startY = knobCenter.y - r * 0.40f,
                    endY = knobCenter.y + r * 0.40f
                ),
                radius = r * 0.40f,
                center = knobCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = r * 0.16f,
                center = Offset(knobCenter.x - r * 0.10f, knobCenter.y - r * 0.14f)
            )
            drawCircle(
                color = Color.White,
                radius = r * 0.40f,
                center = knobCenter,
                style = Stroke(width = 2.4.dp.toPx())
            )
        }
    }
}
