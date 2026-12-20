package com.example.game.adventure

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ui.FfActionIcon
import com.example.game.ui.FreeFireSymbol
import com.example.game.ui.GlossyPillButton
import com.example.game.ui.OutlinedArcadeText
import kotlin.math.roundToInt

enum class HudControlId(
    val displayName: String,
    val baseSizeDp: Float
) {
    JOYSTICK("JOYSTICK", 134f),
    BURST("BURST", 56f),
    BLOCK("BLOCK", 58f),
    DASH("DASH", 58f),
    KICK("KICK", 68f),
    PUNCH("PUNCH", 74f),
    JUMP("JUMP", 78f)
}

data class HudButtonConfig(
    val xFrac: Float,
    val yFrac: Float,
    val scale: Float = 1f,
    val alpha: Float = 1f
)

data class CustomHudLayout(
    val controls: Map<HudControlId, HudButtonConfig> = DEFAULT_CONTROLS
) {
    fun get(id: HudControlId): HudButtonConfig =
        controls[id] ?: DEFAULT_CONTROLS[id] ?: HudButtonConfig(0.5f, 0.5f)

    fun withUpdated(id: HudControlId, update: (HudButtonConfig) -> HudButtonConfig): CustomHudLayout {
        val next = controls.toMutableMap()
        val cur = get(id)
        val updated = update(cur)
        next[id] = HudButtonConfig(
            xFrac = updated.xFrac.coerceIn(0.06f, 0.94f),
            yFrac = updated.yFrac.coerceIn(0.16f, 0.91f),
            scale = updated.scale.coerceIn(0.70f, 1.45f),
            alpha = updated.alpha.coerceIn(0.35f, 1.0f)
        )
        return CustomHudLayout(next)
    }

    companion object {
        val DEFAULT_CONTROLS: Map<HudControlId, HudButtonConfig> = mapOf(
            HudControlId.JOYSTICK to HudButtonConfig(xFrac = 0.12f, yFrac = 0.77f, scale = 1.0f, alpha = 1.0f),
            HudControlId.BURST to HudButtonConfig(xFrac = 0.69f, yFrac = 0.57f, scale = 1.0f, alpha = 1.0f),
            HudControlId.BLOCK to HudButtonConfig(xFrac = 0.79f, yFrac = 0.57f, scale = 1.0f, alpha = 1.0f),
            HudControlId.DASH to HudButtonConfig(xFrac = 0.89f, yFrac = 0.57f, scale = 1.0f, alpha = 1.0f),
            HudControlId.KICK to HudButtonConfig(xFrac = 0.69f, yFrac = 0.80f, scale = 1.0f, alpha = 1.0f),
            HudControlId.PUNCH to HudButtonConfig(xFrac = 0.79f, yFrac = 0.79f, scale = 1.0f, alpha = 1.0f),
            HudControlId.JUMP to HudButtonConfig(xFrac = 0.90f, yFrac = 0.78f, scale = 1.0f, alpha = 1.0f)
        )
    }
}

@Composable
fun CustomHudEditorOverlay(
    initialLayout: CustomHudLayout,
    backdropRes: Int,
    onSave: (CustomHudLayout) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCancel)

    var draft by remember(initialLayout) { mutableStateOf(initialLayout) }
    var selectedId by remember { mutableStateOf(HudControlId.PUNCH) }
    val selectedCfg = draft.get(selectedId)

    Box(modifier = modifier.fillMaxSize()) {
        // Preview backdrop so user sees controls over real arena colors
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66060C18))
        )

        // Draggable HUD canvas area
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val density = LocalDensity.current
            val wPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            // Subtle alignment grid lines for clean layout placement
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 8
                val rows = 5
                for (c in 1 until cols) {
                    val x = size.width * c / cols
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (r in 1 until rows) {
                    val y = size.height * r / rows
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            HudControlId.entries.forEach { id ->
                val cfg = draft.get(id)
                val scaledDp = (id.baseSizeDp * cfg.scale).coerceAtLeast(48f).dp
                val sizePx = with(density) { scaledDp.toPx() }
                val isSelected = selectedId == id

                val offsetX = (wPx * cfg.xFrac - sizePx * 0.5f).roundToInt()
                val offsetY = (hPx * cfg.yFrac - sizePx * 0.5f).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .size(scaledDp)
                        .testTag("hud_editor_item_${id.name.lowercase()}")
                        .pointerInput(id) {
                            detectTapGestures { selectedId = id }
                        }
                        .pointerInput(id, wPx, hPx) {
                            detectDragGestures(
                                onDragStart = { selectedId = id },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    draft = draft.withUpdated(id) { cur ->
                                        cur.copy(
                                            xFrac = cur.xFrac + dragAmount.x / wPx,
                                            yFrac = cur.yFrac + dragAmount.y / hPx
                                        )
                                    }
                                }
                            )
                        }
                        .then(
                            if (isSelected) {
                                Modifier.border(3.dp, Color(0xFFFFEA66), CircleShape)
                            } else {
                                Modifier.border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            }
                        )
                        .padding(3.dp)
                        .alpha(cfg.alpha),
                    contentAlignment = Alignment.Center
                ) {
                    HudPreviewControlVisual(id = id, sizeDp = scaledDp - 6.dp)
                }
            }

            // Compact Top Floating Inspector + Save / Reset / Cancel Bar
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp, start = 12.dp, end = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE6101E38))
                    .border(2.dp, Color(0xFFFFD84D), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        OutlinedArcadeText(
                            text = "CUSTOM HUD: ${selectedId.displayName}",
                            fontSize = 13.sp,
                            fillColor = Color(0xFFFFEA8A),
                            strokeWidth = 4f
                        )
                        Text(
                            text = "Drag any button to move • Tap to resize",
                            color = Color(0xFFD6E4FF),
                            fontSize = 9.5.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlossyPillButton(
                            heightDp = 36.dp,
                            topColor = Color(0xFF90A4AE),
                            bottomColor = Color(0xFF546E7A),
                            lipColor = Color(0xFF37474F),
                            borderColor = Color(0xFF1C262B),
                            cornerDp = 10.dp,
                            horizontalPadding = 10.dp,
                            testTag = "btn_hud_reset",
                            onClick = { draft = CustomHudLayout() }
                        ) {
                            Text("RESET", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        GlossyPillButton(
                            heightDp = 36.dp,
                            topColor = Color(0xFFFF7043),
                            bottomColor = Color(0xFFD92616),
                            lipColor = Color(0xFF871107),
                            borderColor = Color(0xFF4D0802),
                            cornerDp = 10.dp,
                            horizontalPadding = 10.dp,
                            testTag = "btn_hud_cancel",
                            onClick = onCancel
                        ) {
                            Text("CANCEL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        GlossyPillButton(
                            heightDp = 36.dp,
                            topColor = Color(0xFF7BE85A),
                            bottomColor = Color(0xFF289C2A),
                            lipColor = Color(0xFF155E17),
                            borderColor = Color(0xFF0E3D0F),
                            cornerDp = 10.dp,
                            horizontalPadding = 12.dp,
                            testTag = "btn_hud_save",
                            onClick = { onSave(draft) }
                        ) {
                            Text("SAVE", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SIZE ${(selectedCfg.scale * 100).roundToInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.width(68.dp)
                        )
                        Slider(
                            value = selectedCfg.scale,
                            onValueChange = { v ->
                                draft = draft.withUpdated(selectedId) { it.copy(scale = v) }
                            },
                            valueRange = 0.70f..1.45f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFEA66),
                                activeTrackColor = Color(0xFFFFC107)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ALPHA ${(selectedCfg.alpha * 100).roundToInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.width(74.dp)
                        )
                        Slider(
                            value = selectedCfg.alpha,
                            onValueChange = { v ->
                                draft = draft.withUpdated(selectedId) { it.copy(alpha = v) }
                            },
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF64D2FF),
                                activeTrackColor = Color(0xFF1975C9)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudPreviewControlVisual(
    id: HudControlId,
    sizeDp: Dp
) {
    if (id == HudControlId.JOYSTICK) {
        Canvas(modifier = Modifier.size(sizeDp)) {
            val r = size.minDimension * 0.45f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Color(0x880B3259), r, c)
            drawCircle(Color(0xCC64D2FF), r, c, style = Stroke(3.dp.toPx()))
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF72DAFF), Color(0xFF1A78D9))),
                radius = r * 0.38f,
                center = c
            )
            drawCircle(Color.White, r * 0.38f, c, style = Stroke(2.dp.toPx()))
        }
        return
    }

    val (symbol, topCol, botCol) = when (id) {
        HudControlId.BURST -> Triple(FfActionIcon.BURST, Color(0xFFFFEE58), Color(0xFFFF7A00))
        HudControlId.BLOCK -> Triple(FfActionIcon.BLOCK, Color(0xFF52E5D6), Color(0xFF0097A7))
        HudControlId.DASH -> Triple(FfActionIcon.DASH, Color(0xFF64D2FF), Color(0xFF1572D9))
        HudControlId.KICK -> Triple(FfActionIcon.KICK, Color(0xFFFF7043), Color(0xFFD92616))
        HudControlId.PUNCH -> Triple(FfActionIcon.PUNCH, Color(0xFFFFE74C), Color(0xFFFF9800))
        HudControlId.JUMP -> Triple(FfActionIcon.JUMP, Color(0xFF7BE85A), Color(0xFF289C2A))
        HudControlId.JOYSTICK -> Triple(FfActionIcon.PUNCH, Color.Gray, Color.DarkGray)
    }

    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topCol, botCol)))
            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        FreeFireSymbol(icon = symbol, tint = Color.White, sizeDp = (sizeDp.value * 0.50f).dp)
    }
}
