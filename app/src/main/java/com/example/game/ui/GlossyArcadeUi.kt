package com.example.game.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shiny golden `$` star coin matching the user's home screen mockup design.
 */
@Composable
fun StarDollarCoin(
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.48f
        val c = Offset(w * 0.5f, h * 0.5f)

        // Subtle outer warm shadow / rim
        drawCircle(
            color = Color(0xFF8C4900),
            radius = r,
            center = Offset(c.x, c.y + r * 0.06f)
        )
        // Outer golden-orange bezel ring
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFD83B), Color(0xFFDF8200), Color(0xFF9E5200))
            ),
            radius = r,
            center = c
        )
        // Bright sunny yellow-gold inner coin face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFA91), Color(0xFFFFD000), Color(0xFFFF9500)),
                center = Offset(c.x - r * 0.22f, c.y - r * 0.28f),
                radius = r * 1.18f
            ),
            radius = r * 0.80f,
            center = c
        )
        // Inner embossed ring highlight
        drawCircle(
            color = Color(0x88B85C00),
            radius = r * 0.72f,
            center = c,
            style = Stroke(width = (r * 0.08f).coerceAtLeast(1.2f))
        )
        // Glossy top-left curved sheen
        drawArc(
            color = Color(0x99FFFFFF),
            startAngle = 200f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.68f, c.y - r * 0.68f),
            size = Size(r * 1.36f, r * 1.36f),
            style = Stroke(width = (r * 0.11f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )

        // Bold embossed '$' sign centered on the coin
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textSize = r * 1.18f
        }
        val fm = paint.fontMetrics
        val baseline = c.y - (fm.ascent + fm.descent) * 0.5f
        drawIntoCanvas { canvas ->
            // Deep amber drop shadow
            paint.color = android.graphics.Color.argb(230, 148, 72, 0)
            canvas.nativeCanvas.drawText("$", c.x, baseline + r * 0.08f, paint)
            // Warm bright cream-gold front fill
            paint.color = android.graphics.Color.rgb(255, 246, 138)
            canvas.nativeCanvas.drawText("$", c.x, baseline, paint)
            // Crisp dark-amber outline
            paint.style = android.graphics.Paint.Style.STROKE
            paint.strokeWidth = (r * 0.07f).coerceAtLeast(1f)
            paint.color = android.graphics.Color.argb(200, 172, 86, 0)
            canvas.nativeCanvas.drawText("$", c.x, baseline, paint)
        }

        // 4-point sparkling star glint on bottom-right rim
        val sx = c.x + r * 0.58f
        val sy = c.y + r * 0.48f
        val sr = r * 0.34f
        val star = Path().apply {
            moveTo(sx, sy - sr)
            quadraticTo(sx + sr * 0.16f, sy - sr * 0.16f, sx + sr, sy)
            quadraticTo(sx + sr * 0.16f, sy + sr * 0.16f, sx, sy + sr)
            quadraticTo(sx - sr * 0.16f, sy + sr * 0.16f, sx - sr, sy)
            quadraticTo(sx - sr * 0.16f, sy - sr * 0.16f, sx, sy - sr)
            close()
        }
        drawPath(star, color = Color(0xFFFFFFFF))
    }
}

/**
 * Bold cartoon-arcade text with thick dark outline for crisp readability over vibrant backgrounds.
 */
@Composable
fun OutlinedArcadeText(
    text: String,
    fontSize: TextUnit,
    fillColor: Color = Color.White,
    strokeColor: Color = Color(0xFF141824),
    strokeWidth: Float = 8f,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start,
    modifier: Modifier = Modifier
) {
    val style = remember(fontSize, fontWeight, textAlign) {
        TextStyle(
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = 0.5.sp,
            textAlign = textAlign
        )
    }
    Box(modifier = modifier) {
        // Outline text layer using drawText with Stroke
        Text(
            text = text,
            style = style.copy(
                color = strokeColor,
                drawStyle = Stroke(
                    width = strokeWidth,
                    miter = 6f,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            ),
            maxLines = maxLines
        )
        // Bright foreground fill layer
        Text(
            text = text,
            style = style.copy(color = fillColor),
            maxLines = maxLines
        )
    }
}

/**
 * Glossy colorful 3D circular button with bottom extrusion lip & top specular highlight.
 */
@Composable
fun GlossyCircleButton(
    sizeDp: Dp,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColor: Color = Color(0xFF0A243D),
    onClick: () -> Unit,
    testTag: String? = null,
    contentDesc: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.52f),
        label = "glossy_circle_scale"
    )
    val lipHeight = (sizeDp.value * 0.10f).coerceIn(3f, 6f).dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = sizeDp, height = sizeDp + lipHeight)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc } else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D bottom extrusion lip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(sizeDp)
                .clip(CircleShape)
                .background(lipColor)
                .border(2.2.dp, borderColor, CircleShape)
        )
        // Top glossy candy face
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = if (pressed) lipHeight * 0.55f else 0.dp)
                .size(sizeDp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(2.2.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Glossy curved specular highlight on top half
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x99FFFFFF), Color(0x00FFFFFF))
                    ),
                    topLeft = Offset(size.width * 0.16f, size.height * 0.06f),
                    size = Size(size.width * 0.68f, size.height * 0.34f)
                )
            }
            content()
        }
    }
}

/**
 * Glossy colorful 3D rounded pill button matching Shop / Character / Ability / PLAY in the mockup.
 */
@Composable
fun GlossyPillButton(
    heightDp: Dp,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColor: Color,
    cornerDp: Dp = 14.dp,
    onClick: () -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.52f),
        label = "glossy_pill_scale"
    )
    val lipHeight = (heightDp.value * 0.12f).coerceIn(4f, 8f).dp
    val shape = RoundedCornerShape(cornerDp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(heightDp + lipHeight)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D bottom lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(lipColor)
                .border(2.2.dp, borderColor, shape)
        )
        // Main candy pill face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = lipHeight)
                .offset(y = if (pressed) lipHeight * 0.5f else 0.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(2.2.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            // Top glossy sheen bar
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x88FFFFFF), Color(0x00FFFFFF))
                    ),
                    topLeft = Offset(size.width * 0.05f, size.height * 0.07f),
                    size = Size(size.width * 0.90f, size.height * 0.38f),
                    cornerRadius = CornerRadius(cornerDp.toPx() * 0.7f, cornerDp.toPx() * 0.7f)
                )
            }
            Box(
                modifier = Modifier.padding(horizontal = horizontalPadding),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

/**
 * Colorful glossy 3D circular IN-GAME ACTION BUTTON with bold Free Fire symbol and ZERO TEXT!
 */
@Composable
fun GlossyActionCircleButton(
    symbol: FfActionIcon,
    sizeDp: Dp,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColor: Color = Color(0xFF141822),
    iconTint: Color = Color.White,
    chargeProgress: Float? = null,
    testTag: String? = null,
    contentDesc: String? = null,
    onPress: (() -> Unit)? = null,
    onHoldChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.87f else 1f,
        animationSpec = spring(stiffness = 780f, dampingRatio = 0.52f),
        label = "glossy_act_scale"
    )
    val lipHeight = (sizeDp.value * 0.09f).coerceIn(3f, 6f).dp
    val iconSize = (sizeDp.value * 0.52f).dp

    Box(
        modifier = modifier
            .size(width = sizeDp, height = sizeDp + lipHeight)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc } else Modifier)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPress?.invoke()
                    onHoldChange?.invoke(true)
                    down.consume()
                    do {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == down.id }
                        if (ch == null || !ch.pressed) break
                    } while (true)
                    pressed = false
                    onHoldChange?.invoke(false)
                }
            }
    ) {
        // Dark drop shadow / 3D lip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(sizeDp)
                .clip(CircleShape)
                .background(lipColor)
                .border(2.4.dp, borderColor, CircleShape)
        )
        // Bright glossy circular button face
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = if (pressed) lipHeight * 0.65f else 0.dp)
                .size(sizeDp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(
                    width = if (pressed) 3.dp else 2.4.dp,
                    color = if (pressed) Color.White else borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Curved glossy white highlight sheen
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x99FFFFFF), Color(0x00FFFFFF))
                    ),
                    topLeft = Offset(size.width * 0.16f, size.height * 0.06f),
                    size = Size(size.width * 0.68f, size.height * 0.34f)
                )
                // Optional circular energy charge arc (for BURST — zero text!)
                if (chargeProgress != null && chargeProgress < 1f) {
                    drawArc(
                        color = Color(0xFFFFF176),
                        startAngle = -90f,
                        sweepAngle = 360f * chargeProgress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            // Subtle dark shadow behind icon for extra pop
            Box(modifier = Modifier.offset(y = 1.5.dp)) {
                FreeFireSymbol(icon = symbol, tint = Color(0x55000000), sizeDp = iconSize)
            }
            FreeFireSymbol(icon = symbol, tint = iconTint, sizeDp = iconSize)
        }
    }
}
