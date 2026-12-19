package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

enum class FfActionIcon {
    PUNCH,
    KICK,
    JUMP,
    DASH,
    BLOCK,
    BURST,
    THROW
}

/**
 * Crisp high-contrast vector symbols styled like Free Fire's iconic circular HUD buttons
 * so every action button reads instantaneously during fast action combat.
 */
@Composable
fun FreeFireSymbol(
    icon: FfActionIcon,
    tint: Color,
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        when (icon) {
            FfActionIcon.PUNCH -> drawFistSymbol(w, h, tint)
            FfActionIcon.KICK -> drawKickSymbol(w, h, tint)
            FfActionIcon.JUMP -> drawJumpRunnerSymbol(w, h, tint)
            FfActionIcon.DASH -> drawDashSprintSymbol(w, h, tint)
            FfActionIcon.BLOCK -> drawHexShieldSymbol(w, h, tint)
            FfActionIcon.BURST -> drawPowerBurstSymbol(w, h, tint)
            FfActionIcon.THROW -> drawThrowSymbol(w, h, tint)
        }
    }
}

private fun DrawScope.drawFistSymbol(w: Float, h: Float, tint: Color) {
    // Bold Free Fire–style clenched fist + kinetic punch lines
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.24f, h * 0.30f),
        size = Size(w * 0.56f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    // Knuckle dividers
    for (i in 1..3) {
        val x = w * (0.24f + i * 0.14f)
        drawLine(
            color = Color(0xCC1B0F06),
            start = Offset(x, h * 0.31f),
            end = Offset(x, h * 0.52f),
            strokeWidth = w * 0.032f,
            cap = StrokeCap.Round
        )
    }
    // Thumb bar folded underneath
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.18f, h * 0.54f),
        size = Size(w * 0.38f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
    )
    // Wrist cuff
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.32f, h * 0.72f),
        size = Size(w * 0.36f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Speed impact rays around knuckles
    drawLine(tint, Offset(w * 0.10f, h * 0.22f), Offset(w * 0.22f, h * 0.28f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.52f, h * 0.10f), Offset(w * 0.52f, h * 0.23f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.88f, h * 0.22f), Offset(w * 0.77f, h * 0.29f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
}

private fun DrawScope.drawKickSymbol(w: Float, h: Float, tint: Color) {
    // High-impact martial arts kick leg + crescent slash trail
    val leg = Path().apply {
        moveTo(w * 0.14f, h * 0.78f)
        lineTo(w * 0.36f, h * 0.44f)
        lineTo(w * 0.68f, h * 0.26f)
        lineTo(w * 0.86f, h * 0.36f)
        lineTo(w * 0.76f, h * 0.48f)
        lineTo(w * 0.60f, h * 0.41f)
        lineTo(w * 0.36f, h * 0.56f)
        lineTo(w * 0.24f, h * 0.84f)
        close()
    }
    drawPath(leg, color = tint)
    // Flying shoe toe burst arc
    drawArc(
        color = tint,
        startAngle = -65f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(w * 0.30f, h * 0.08f),
        size = Size(w * 0.62f, h * 0.62f),
        style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
    )
    drawLine(tint.copy(alpha = 0.78f), Offset(w * 0.42f, h * 0.70f), Offset(w * 0.74f, h * 0.62f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
}

private fun DrawScope.drawJumpRunnerSymbol(w: Float, h: Float, tint: Color) {
    // Iconic Free Fire leaping jump silhouette + upward chevron
    drawCircle(color = tint, radius = w * 0.105f, center = Offset(w * 0.56f, h * 0.24f))
    val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val body = Path().apply {
        // Spine
        moveTo(w * 0.52f, h * 0.36f)
        lineTo(w * 0.42f, h * 0.58f)
        // Front knee lifted high
        lineTo(w * 0.66f, h * 0.56f)
        lineTo(w * 0.74f, h * 0.76f)
        // Back trailing leg
        moveTo(w * 0.42f, h * 0.58f)
        lineTo(w * 0.20f, h * 0.70f)
        lineTo(w * 0.14f, h * 0.84f)
        // Arms raised upward
        moveTo(w * 0.50f, h * 0.42f)
        lineTo(w * 0.76f, h * 0.30f)
        moveTo(w * 0.48f, h * 0.44f)
        lineTo(w * 0.24f, h * 0.46f)
    }
    drawPath(body, color = tint, style = stroke)
    // Crisp upward jump chevron at top-left
    val arrow = Path().apply {
        moveTo(w * 0.18f, h * 0.26f)
        lineTo(w * 0.30f, h * 0.12f)
        lineTo(w * 0.42f, h * 0.26f)
    }
    drawPath(arrow, color = tint.copy(alpha = 0.9f), style = Stroke(width = w * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawDashSprintSymbol(w: Float, h: Float, tint: Color) {
    // Free Fire sprint/dash silhouette leaning aggressively forward with speed lines
    drawCircle(color = tint, radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.22f))
    val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val runner = Path().apply {
        moveTo(w * 0.60f, h * 0.35f)
        lineTo(w * 0.46f, h * 0.58f)
        lineTo(w * 0.72f, h * 0.64f)
        lineTo(w * 0.82f, h * 0.82f)
        moveTo(w * 0.46f, h * 0.58f)
        lineTo(w * 0.28f, h * 0.80f)
        moveTo(w * 0.56f, h * 0.41f)
        lineTo(w * 0.84f, h * 0.46f)
        moveTo(w * 0.54f, h * 0.42f)
        lineTo(w * 0.28f, h * 0.44f)
    }
    drawPath(runner, color = tint, style = stroke)
    // Crisp triple speed trails
    drawLine(tint.copy(alpha = 0.85f), Offset(w * 0.08f, h * 0.34f), Offset(w * 0.24f, h * 0.34f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.85f), Offset(w * 0.06f, h * 0.52f), Offset(w * 0.26f, h * 0.52f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.85f), Offset(w * 0.10f, h * 0.68f), Offset(w * 0.24f, h * 0.68f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
}

private fun DrawScope.drawHexShieldSymbol(w: Float, h: Float, tint: Color) {
    // Tactical Free Fire armor/gloo shield crest
    val shield = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        lineTo(w * 0.84f, h * 0.24f)
        lineTo(w * 0.80f, h * 0.58f)
        quadraticTo(w * 0.72f, h * 0.78f, w * 0.50f, h * 0.90f)
        quadraticTo(w * 0.28f, h * 0.78f, w * 0.20f, h * 0.58f)
        lineTo(w * 0.16f, h * 0.24f)
        close()
    }
    drawPath(shield, color = tint.copy(alpha = 0.26f))
    drawPath(shield, color = tint, style = Stroke(width = w * 0.085f, join = StrokeJoin.Round))
    // Inner tactical cross-chevron emblem
    val inner = Path().apply {
        moveTo(w * 0.34f, h * 0.44f)
        lineTo(w * 0.50f, h * 0.60f)
        lineTo(w * 0.66f, h * 0.44f)
        moveTo(w * 0.50f, h * 0.24f)
        lineTo(w * 0.50f, h * 0.72f)
    }
    drawPath(inner, color = tint, style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawPowerBurstSymbol(w: Float, h: Float, tint: Color) {
    // Explosive Free Fire active-skill flame + lightning bolt emblem
    val bolt = Path().apply {
        moveTo(w * 0.58f, h * 0.10f)
        lineTo(w * 0.28f, h * 0.54f)
        lineTo(w * 0.50f, h * 0.54f)
        lineTo(w * 0.42f, h * 0.90f)
        lineTo(w * 0.74f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.44f)
        close()
    }
    drawPath(bolt, color = tint)
    // Radiating skill pulse lines
    drawLine(tint.copy(alpha = 0.78f), Offset(w * 0.16f, h * 0.28f), Offset(w * 0.28f, h * 0.36f), strokeWidth = w * 0.052f, cap = StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.78f), Offset(w * 0.84f, h * 0.28f), Offset(w * 0.72f, h * 0.36f), strokeWidth = w * 0.052f, cap = StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.78f), Offset(w * 0.14f, h * 0.68f), Offset(w * 0.27f, h * 0.64f), strokeWidth = w * 0.052f, cap = StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.78f), Offset(w * 0.86f, h * 0.68f), Offset(w * 0.73f, h * 0.64f), strokeWidth = w * 0.052f, cap = StrokeCap.Round)
}

private fun DrawScope.drawThrowSymbol(w: Float, h: Float, tint: Color) {
    val st = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawArc(
        color = tint,
        startAngle = 200f,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = Size(w * 0.64f, h * 0.64f),
        style = st
    )
    val tip = Path().apply {
        moveTo(w * 0.68f, h * 0.20f)
        lineTo(w * 0.84f, h * 0.28f)
        lineTo(w * 0.74f, h * 0.44f)
    }
    drawPath(tip, color = tint, style = st)
}
