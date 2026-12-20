package com.example.game.render

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.engine.CombatEngine
import com.example.game.engine.FighterEntity
import com.example.game.model.MoveCatalog
import com.example.game.model.MoveId
import com.example.game.model.ParticleKind
import com.example.game.model.WeaponType
import com.example.game.render.SpriteRigCatalog
import com.example.game.render.drawArticulatedAttackSprite
import com.example.game.render.drawArticulatedLegsSprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * High-impact 2.5D CGI Arcade Fighting Game renderer!
 * Renders height-calibrated sunlit 3D CGI sprites (4 ft Bheem vs 6 ft Daanav & adult rivals)
 * with realistic physics-driven animations:
 *  - K.O. launch, tumble, ground bounce, and flat lying-down pose flush on the grass
 *  - 3-phase Punch & Kick (wind-up coil -> explosive lunge + slash arcs/speed lines -> recoil)
 *  - Low Crouch (down) & Get-Up rise with dust plumes
 *  - Braced Block stance with curved energy guard shield, impact flare, & counter glow
 *  - Dynamic contact shadows that follow airborne height and stretch under flat fallen fighters
 */
object ArcadeCgiRenderer {

    private val calloutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    fun DrawScope.renderScene(
        engine: CombatEngine,
        sprites: Map<Int, ImageBitmap>
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return

        val arena = engine.selectedArena
        val basePpm = (h * 0.185f).coerceAtLeast(38f)
        val ppm = basePpm * engine.camZoom
        val groundY = h * arena.groundYRatio + engine.shakeOffsetY
        val centerX = w * 0.5f + engine.shakeOffsetX

        fun worldToScreen(wx: Float, wy: Float): Offset = Offset(
            x = centerX + (wx - engine.camX) * ppm,
            y = groundY - wy * ppm
        )

        // Subtle warm sunlight glow behind fighters for heroic depth
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(arena.rimColorHex).copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w * 0.5f, groundY - h * 0.28f),
                radius = h * 0.62f
            ),
            size = size
        )

        // Soft drifting sunlit breeze dust/leaves
        for (p in engine.ambientPetals) {
            val sp = worldToScreen(p.x, p.y)
            drawCircle(
                color = Color(p.colorHex).copy(alpha = 0.45f),
                radius = (p.size * ppm * 0.7f).coerceAtLeast(2f),
                center = sp
            )
        }

        // Ground contact shadows beneath both fighters
        drawGroundShadow(engine.player, ::worldToScreen, ppm)
        drawGroundShadow(engine.enemy, ::worldToScreen, ppm)

        // Draw knocked-down/KO fighter underneath standing victor; attacking fighter on top!
        val first: FighterEntity
        val second: FighterEntity
        when {
            engine.player.isKoDown || engine.player.move == MoveId.KNOCKDOWN -> {
                first = engine.player; second = engine.enemy
            }
            engine.enemy.isKoDown || engine.enemy.move == MoveId.KNOCKDOWN -> {
                first = engine.enemy; second = engine.player
            }
            engine.player.move.isAttack -> {
                first = engine.enemy; second = engine.player
            }
            else -> {
                first = engine.player; second = engine.enemy
            }
        }
        drawCgiFighter(first, engine, sprites, ::worldToScreen, ppm)
        drawCgiFighter(second, engine, sprites, ::worldToScreen, ppm)

        // Dynamic fiery combat trails / punch arcs
        for (t in engine.trails) {
            val alpha = (1f - t.age / t.maxAge).coerceIn(0f, 1f)
            val s1 = worldToScreen(t.p1.x, t.p1.y)
            val s2 = worldToScreen(t.p2.x, t.p2.y)
            drawLine(
                color = Color(t.colorHex).copy(alpha = alpha * 0.85f),
                start = s1,
                end = s2,
                strokeWidth = (0.12f * ppm * alpha).coerceAtLeast(2.5f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = alpha * 0.6f),
                start = s1,
                end = s2,
                strokeWidth = (0.042f * ppm * alpha).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
        }

        // Expanding glowing impact shockwave rings
        for (sw in engine.shockwaves) {
            val progress = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            val radius = (sw.maxRadius * progress * ppm).coerceAtLeast(4f)
            val alpha = (1f - progress) * 0.9f
            val sc = worldToScreen(sw.x, sw.y)
            drawCircle(
                color = Color(sw.colorHex).copy(alpha = alpha),
                radius = radius,
                center = sc,
                style = Stroke(width = (10f * (1f - progress) + 2f))
            )
        }

        // Sparks, fiery embers, and cliffside ground dust clouds
        for (p in engine.particles) {
            val sp = worldToScreen(p.x, p.y)
            val ratio = (p.life / p.maxLife).coerceIn(0f, 1f)
            when (p.kind) {
                ParticleKind.SPARK -> {
                    val tail = worldToScreen(p.x - p.vx * 0.03f, p.y - p.vy * 0.03f)
                    drawLine(
                        color = Color(p.colorHex).copy(alpha = ratio),
                        start = tail,
                        end = sp,
                        strokeWidth = (p.size * ppm * 1.4f).coerceAtLeast(2f),
                        cap = StrokeCap.Round
                    )
                }
                ParticleKind.INK -> {
                    drawCircle(
                        color = Color(0xFFFF7A2E).copy(alpha = ratio * 0.85f),
                        radius = (p.size * ppm * (0.4f + ratio * 0.6f)).coerceAtLeast(2f),
                        center = sp
                    )
                }
                ParticleKind.DUST -> {
                    drawCircle(
                        color = Color(0xFFE3D3B3).copy(alpha = ratio * 0.42f),
                        radius = (p.size * ppm * (2.2f - ratio * 0.6f)).coerceAtLeast(4f),
                        center = sp
                    )
                }
                else -> Unit
            }
        }

        // Crisp floating combat damage numbers (-10, -15, BLOCK!, COUNTER!, SHADOW!)
        for (c in engine.calloutSnapshots) {
            val sp = worldToScreen(c.x, c.y)
            val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
            val sizePx = (ppm * 0.25f * c.scale).coerceIn(24f, 56f)
            calloutPaint.textSize = sizePx
            calloutPaint.style = Paint.Style.STROKE
            calloutPaint.strokeWidth = 6f
            calloutPaint.strokeJoin = Paint.Join.ROUND
            calloutPaint.color = android.graphics.Color.argb((alpha * 235).toInt(), 24, 10, 4)
            drawContext.canvas.nativeCanvas.drawText(c.text, sp.x, sp.y, calloutPaint)
            calloutPaint.style = Paint.Style.FILL
            val rawCol = Color(c.colorHex)
            calloutPaint.color = android.graphics.Color.argb(
                (alpha * 255).toInt(),
                (rawCol.red * 255).toInt(),
                (rawCol.green * 255).toInt(),
                (rawCol.blue * 255).toInt()
            )
            drawContext.canvas.nativeCanvas.drawText(c.text, sp.x, sp.y, calloutPaint)
        }

        // Impact flash on KO / Shadow Burst
        if (engine.screenFlashAlpha > 0.01f) {
            drawRect(
                color = Color(0xFFFFF3DC).copy(alpha = engine.screenFlashAlpha * 0.52f),
                size = size
            )
        }
    }

    private fun DrawScope.drawGroundShadow(
        f: FighterEntity,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float
    ) {
        val center = worldToScreen(f.x, 0f)
        val isDown = f.isKoDown || f.move == MoveId.KNOCKDOWN
        val heightFactor = (1f - f.y * 0.22f).coerceIn(0.28f, 1f)
        val sw = (if (isDown) 2.25f else 1.48f) * ppm * heightFactor * f.bodyScale
        val sh = (if (isDown) 0.22f else 0.18f) * ppm * heightFactor
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xBB0C0A06), Color.Transparent),
                center = Offset(center.x, center.y),
                radius = sw * 0.52f
            ),
            topLeft = Offset(center.x - sw * 0.5f, center.y - sh * 0.5f),
            size = Size(sw, sh)
        )
    }

    private fun DrawScope.drawCgiFighter(
        f: FighterEntity,
        engine: CombatEngine,
        sprites: Map<Int, ImageBitmap>,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float
    ) {
        val isDownState = f.isKoDown || f.move == MoveId.KNOCKDOWN
        val isKick = !isDownState && (
            f.move == MoveId.KICK_1 || f.move == MoveId.KICK_2 ||
                f.move == MoveId.PUSH_KICK || f.move == MoveId.SWEEP || f.move == MoveId.FLYING_KICK
            )
        val isPunch = !isDownState && (
            f.move == MoveId.PUNCH_1 || f.move == MoveId.PUNCH_2 ||
                f.move == MoveId.PUNCH_3 || f.move == MoveId.HEAVY_SLASH ||
                f.move == MoveId.UPPERCUT || f.move == MoveId.AIR_SLASH ||
                f.move == MoveId.THROW_SLAM || f.move == MoveId.SHADOW_DASH
            )

        val chosenRes = when {
            isDownState || f.move == MoveId.GET_UP -> f.stanceSpriteRes
            isKick -> f.kickSpriteRes
            isPunch -> f.punchSpriteRes
            else -> f.stanceSpriteRes
        }
        val bmp = chosenRes?.let { sprites[it] } ?: return

        // Accurate relative character height (e.g., 4 ft Bheem = 0.74 vs 6 ft Daanav = 1.11)!
        val baseH = (2.05f * ppm * f.bodyScale).coerceAtLeast(44f)
        // Compensate stance sprite when a tall weapon sticks above the head (keeps Daanav's head at exact 6 ft!)
        val isStance = chosenRes == f.stanceSpriteRes
        val drawH = if (isStance) baseH / f.stanceBodyFraction.coerceIn(0.5f, 1.2f) else baseH
        val aspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
        val drawW = drawH * aspect

        val t = engine.worldTime
        val isWalk = f.move == MoveId.WALK_FWD || f.move == MoveId.WALK_BACK
        val moveSpec = MoveCatalog[f.move]

        var rotDeg = 0f
        var scaleX = 1f
        var scaleY = 1f
        var extraOffsetX = 0f
        var extraOffsetY = 0f
        var fallT = 0f // 0 = standing, 1 = completely flat horizontal on ground
        var showPunchFx = false
        var showKickFx = false
        var attackFxProgress = 0f

        when {
            f.isKoDown -> {
                // Smooth dramatic launch -> back-flip tumble -> ground slam bounce -> flat on grass!
                val p = f.koFallProgress.coerceIn(0f, 1f)
                val eased = 1f - (1f - p) * (1f - p) * (1f - p)
                val bounceWobble = if (f.koHasBounced) {
                    val settle = (p - 0.55f).coerceAtLeast(0f) * 14f
                    sin(settle * PI).toFloat() * 7f * exp(-settle * 0.45f)
                } else {
                    0f
                }
                val angle = (18f + 72f * eased + bounceWobble).coerceIn(0f, 98f)
                rotDeg = -f.facing * angle
                fallT = eased
            }
            f.move == MoveId.KNOCKDOWN -> {
                // Non-fatal knockdown (sweep/uppercut/heavy slash) — falls flat, pauses, then gets up!
                val p = (f.moveTime / 0.28f).coerceIn(0f, 1f)
                val eased = 1f - (1f - p) * (1f - p)
                val wobble = if (f.kdHasBounced) sin(f.moveTime * 22f) * 5f * (1f - p) else 0f
                rotDeg = -f.facing * (90f * eased + wobble)
                fallT = eased
            }
            f.move == MoveId.GET_UP -> {
                // Push back up off the ground with spring bounce!
                val p = (f.moveTime / 0.44f).coerceIn(0f, 1f)
                val rise = p * p * (3f - 2f * p)
                rotDeg = -f.facing * (90f * (1f - rise))
                fallT = 1f - rise
                scaleY = 0.94f + 0.08f * sin(p * PI).toFloat()
            }
            f.move == MoveId.IDLE -> {
                val breathe = sin(t * 3.8f + (if (f.isPlayer) 0f else 1.5f))
                scaleY = 1f + breathe * 0.024f
                scaleX = 1f - breathe * 0.012f
            }
            f.move == MoveId.WALK_FWD -> {
                val cycle = sin(t * 14.2f + (if (f.isPlayer) 0f else 1.3f))
                val step = abs(cycle)
                rotDeg = f.facing * (9.5f + cycle * 2.5f)
                extraOffsetY = -step * 0.135f * ppm * f.bodyScale
                scaleY = 0.96f + step * 0.08f
                scaleX = 1.03f - step * 0.04f
            }
            f.move == MoveId.WALK_BACK -> {
                val cycle = sin(t * 11.4f + (if (f.isPlayer) 0f else 1.3f))
                val step = abs(cycle)
                rotDeg = -f.facing * (6.8f - cycle * 2.0f)
                extraOffsetY = -step * 0.095f * ppm * f.bodyScale
                scaleY = 0.97f + step * 0.05f
                scaleX = 1.02f - step * 0.03f
            }
            f.move == MoveId.CROUCH -> {
                // Crisp low duck/down stance with feet glued firmly on grass
                scaleY = 0.66f
                scaleX = 1.18f
                rotDeg = f.facing * 8.0f
            }
            f.move == MoveId.BLOCK -> {
                val recoil = (f.blockImpactTimer / 0.28f).coerceIn(0f, 1f)
                val vib = if (recoil > 0f) sin(t * 78f) * 0.035f * ppm * recoil else 0f
                rotDeg = -f.facing * (9.5f + 7f * recoil)
                extraOffsetX = -f.facing * (0.08f * ppm * recoil) + vib
                scaleX = 1.05f - 0.05f * recoil
                scaleY = 0.91f + 0.04f * recoil
            }
            f.move == MoveId.JUMP -> {
                val rising = f.vy > 0.5f
                rotDeg = f.facing * (f.vy * -1.8f).coerceIn(-16f, 16f)
                scaleY = if (rising) 1.10f else 0.96f
                scaleX = if (rising) 0.92f else 1.05f
            }
            f.move == MoveId.FLIP_FWD -> {
                rotDeg = f.facing * ((f.moveTime / 0.50f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.86f
                scaleX = 0.94f
            }
            f.move == MoveId.FLIP_BACK -> {
                rotDeg = -f.facing * ((f.moveTime / 0.48f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.86f
                scaleX = 0.94f
            }
            f.move == MoveId.ROLL_FWD -> {
                rotDeg = f.facing * ((f.moveTime / 0.38f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.72f
                scaleX = 0.96f
            }
            f.move == MoveId.ROLL_BACK -> {
                rotDeg = -f.facing * ((f.moveTime / 0.38f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.72f
                scaleX = 0.96f
            }
            f.move == MoveId.HIT_STUN_HIGH || f.move == MoveId.HIT_STUN_LOW -> {
                val jolt = sin(t * 68f) * 0.035f * ppm
                val crouchHit = f.move == MoveId.HIT_STUN_LOW
                rotDeg = -f.facing * (if (crouchHit) 12f else 20f)
                extraOffsetX = -f.facing * 0.12f * ppm + jolt
                scaleX = 0.94f
                scaleY = if (crouchHit) 0.88f else 0.96f
            }
            f.move == MoveId.VICTORY -> {
                val bounce = abs(sin(t * 4.6f))
                scaleY = 1.02f + bounce * 0.04f
                scaleX = 1.01f - bounce * 0.02f
                extraOffsetY = -bounce * 0.07f * ppm * f.bodyScale
            }
            else -> {
                if (moveSpec != null && f.move.isAttack) {
                    val speed = if (f.weapon != WeaponType.FISTS) f.weapon.speedScale else 1f
                    val p = ((f.moveTime * speed) / moveSpec.totalDuration).coerceIn(0f, 1f)
                    val sFrac = (moveSpec.startup / moveSpec.totalDuration).coerceIn(0.16f, 0.42f)
                    val aEnd = ((moveSpec.startup + moveSpec.active) / moveSpec.totalDuration).coerceIn(sFrac + 0.18f, 0.80f)

                    if (p < sFrac) {
                        // Phase 1: Wind-up coil!
                        val wp = p / sFrac
                        extraOffsetX = -f.facing * (0.11f * ppm * wp)
                        rotDeg = -f.facing * (8f * wp)
                        scaleX = 1f - 0.06f * wp
                        scaleY = 1f - 0.05f * wp
                    } else if (p < aEnd) {
                        // Phase 2: Explosive active strike!
                        val ap = (p - sFrac) / (aEnd - sFrac)
                        attackFxProgress = ap
                        val burst = 1f - ap * 0.25f
                        extraOffsetX = f.facing * (0.28f * ppm * f.bodyScale * burst)
                        scaleX = 1.09f * (if (f.move == MoveId.UPPERCUT) 0.96f else 1f)
                        scaleY = if (f.move == MoveId.SWEEP) 0.72f else 0.96f
                        rotDeg = when (f.move) {
                            MoveId.UPPERCUT -> -f.facing * 14f * burst
                            MoveId.SWEEP -> f.facing * 16f
                            MoveId.FLYING_KICK -> f.facing * 20f
                            else -> if (isKick) -f.facing * 11f * burst else f.facing * 9f * burst
                        }
                        if (isKick) {
                            extraOffsetY = if (f.move == MoveId.SWEEP) 0f else -0.14f * ppm * f.bodyScale * burst
                            showKickFx = true
                        } else {
                            if (f.move == MoveId.UPPERCUT) extraOffsetY = -0.18f * ppm * f.bodyScale * burst
                            showPunchFx = true
                        }
                    } else {
                        // Phase 3: Crisp recovery back to neutral stance!
                        val rp = 1f - ((p - aEnd) / (1f - aEnd)).coerceIn(0f, 1f)
                        extraOffsetX = f.facing * (0.20f * ppm * f.bodyScale * rp)
                        rotDeg = (if (isKick) -f.facing * 7f else f.facing * 6f) * rp
                        scaleX = 1f + 0.04f * rp
                    }
                }
            }
        }

        // Landing compression squash-and-stretch when touching the cliff grass
        if (f.landSquashTimer > 0f && !isDownState) {
            val sq = (f.landSquashTimer / 0.16f).coerceIn(0f, 1f)
            scaleY *= (1f - 0.13f * sq)
            scaleX *= (1f + 0.10f * sq)
        }

        // Flip horizontal if sprite's natural facing differs from fighter facing
        val flipSign = if (f.spriteFacesRight) {
            if (f.facing >= 0f) 1f else -1f
        } else {
            if (f.facing >= 0f) -1f else 1f
        }

        val footPos = worldToScreen(f.x, f.y)
        val pivot = Offset(footPos.x + extraOffsetX, footPos.y + extraOffsetY)

        // Smooth vertical anchor shift so a flat 90° lying fighter rests flush on the grass (NOT floating/sunk!)
        val standingTop = pivot.y - drawH * 0.5f
        val lyingBodyThickness = baseH * 0.30f
        val lyingTop = pivot.y - lyingBodyThickness * 0.48f
        val drawTopY = standingTop + (lyingTop - standingTop) * fallT

        // Subtle glowing aura behind fighter when Shadow Burst is 100% charged or celebrating victory
        val centerBody = Offset(pivot.x, drawTopY)
        if ((f.energy >= 100f || f.move == MoveId.VICTORY) && !isDownState) {
            val pulse = 0.78f + sin(t * 9f).toFloat() * 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFB703), Color(0x28FF5E00), Color.Transparent),
                    center = centerBody,
                    radius = baseH * 0.62f * pulse
                ),
                radius = baseH * 0.62f * pulse,
                center = centerBody
            )
        }

        // Pulsing golden ring when Block Counter strike is primed!
        if (f.blockCounterReadyTimer > 0f && !isDownState) {
            val cp = (f.blockCounterReadyTimer / 0.68f).coerceIn(0f, 1f)
            drawCircle(
                color = Color(0xFFFFE066).copy(alpha = cp * 0.78f),
                radius = baseH * (0.44f + (1f - cp) * 0.14f),
                center = centerBody,
                style = Stroke(width = 4.5f)
            )
        }

        // Motion ghosts behind explosive lunges, shadow dashes, flips & rolls!
        if (f.move == MoveId.SHADOW_DASH || f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK ||
            f.move == MoveId.FLIP_FWD || f.move == MoveId.FLIP_BACK || showPunchFx || showKickFx
        ) {
            val ghostCount = if (f.move == MoveId.SHADOW_DASH) 3 else 1
            for (g in 1..ghostCount) {
                withTransform({
                    translate(left = pivot.x - f.facing * g * 0.24f * ppm * f.bodyScale, top = drawTopY)
                    rotate(degrees = rotDeg, pivot = Offset(0f, drawH * 0.5f * (1f - fallT)))
                    scale(scaleX = flipSign * scaleX, scaleY = scaleY, pivot = Offset(0f, drawH * 0.5f))
                }) {
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                        dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                        alpha = (if (f.move == MoveId.SHADOW_DASH) 0.34f else 0.22f) / g
                    )
                }
            }
        }

        // Tint on hit flash, subtle dimming when KO'd flat, or rival color variant
        val colorFilter: ColorFilter? = when {
            f.flashTimer > 0f -> ColorFilter.tint(Color(0x99FFE6CC), BlendMode.SrcAtop)
            f.isKoDown -> ColorFilter.tint(Color(0x36140E0C), BlendMode.SrcAtop)
            f.tintHex != null -> ColorFilter.tint(Color(f.tintHex!!).copy(alpha = 0.28f), BlendMode.SrcAtop)
            else -> null
        }

        // Blend rotation pivot from feet (standing) to body center (tumble/flip/roll/lying flat)
        val isMidAirSpin = f.move == MoveId.FLIP_FWD || f.move == MoveId.FLIP_BACK ||
            f.move == MoveId.ROLL_FWD || f.move == MoveId.ROLL_BACK
        val rotPivot = if (isMidAirSpin) Offset.Zero else Offset(0f, drawH * 0.5f * (1f - fallT))

        // Main Hyper-Detailed Height-Calibrated 3D CGI Sprite (with articulated running/jumping legs!)
        val useArticulatedLegs = isStance && !isDownState &&
            (f.move == MoveId.WALK_FWD || f.move == MoveId.WALK_BACK || f.move == MoveId.JUMP)
        val useArticulatedAttack = isStance && !isDownState && f.move.isAttack
        withTransform({
            translate(left = pivot.x, top = drawTopY)
            rotate(degrees = rotDeg, pivot = rotPivot)
            scale(scaleX = flipSign * scaleX, scaleY = scaleY, pivot = Offset(0f, drawH * 0.5f))
        }) {
            when {
                useArticulatedLegs -> {
                    val strideFreq = if (f.move == MoveId.WALK_FWD) 14.2f else -11.4f
                    drawArticulatedLegsSprite(
                        bmp = bmp,
                        rig = SpriteRigCatalog.forSpriteRes(chosenRes),
                        drawW = drawW,
                        drawH = drawH,
                        stridePhase = t * strideFreq + (if (f.isPlayer) 0f else 1.3f),
                        strideIntensity = if (f.move == MoveId.WALK_FWD) 1.0f else 0.74f,
                        isJumping = f.move == MoveId.JUMP,
                        jumpVy = f.vy,
                        facesRightNaturally = f.spriteFacesRight,
                        colorFilter = colorFilter
                    )
                }
                useArticulatedAttack -> {
                    val spec = com.example.game.model.MoveCatalog.get(f.move)
                    val isKickMove = f.move == MoveId.KICK_1 || f.move == MoveId.KICK_2 ||
                        f.move == MoveId.SWEEP || f.move == MoveId.FLYING_KICK
                    drawArticulatedAttackSprite(
                        bmp = bmp,
                        rig = SpriteRigCatalog.forSpriteRes(chosenRes),
                        drawW = drawW,
                        drawH = drawH,
                        attackProgress = (f.moveTime / (spec?.totalDuration ?: 0.36f).coerceAtLeast(0.08f)).coerceIn(0f, 1f),
                        isKick = isKickMove,
                        isSweep = f.move == MoveId.SWEEP,
                        isUppercut = f.move == MoveId.UPPERCUT,
                        isSpear = f.weapon == com.example.game.model.WeaponType.BO_STAFF || f.move == MoveId.HEAVY_SLASH,
                        isAlternateCombo = f.move == MoveId.PUNCH_2 || f.move == MoveId.PUNCH_3 || f.move == MoveId.KICK_2,
                        facesRightNaturally = f.spriteFacesRight,
                        colorFilter = colorFilter
                    )
                }
                else -> drawImage(
                    image = bmp,
                    dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    colorFilter = colorFilter
                )
            }
        }

        // Explosive Punch wind-cone / speed streaks!
        if (showPunchFx) {
            val alpha = (1f - attackFxProgress).coerceIn(0.15f, 1f)
            val handX = pivot.x + f.facing * baseH * 0.42f
            val handY = pivot.y - baseH * (if (f.move == MoveId.UPPERCUT) 0.72f else 0.56f)
            val accentCol = if (f.isPlayer) Color(0xFFFFD84D) else Color(f.accentHex)
            // Horizontal speed streaks
            for (i in -1..1) {
                val yy = handY + i * baseH * 0.10f
                drawLine(
                    color = accentCol.copy(alpha = alpha * 0.78f),
                    start = Offset(handX - f.facing * baseH * 0.34f, yy),
                    end = Offset(handX + f.facing * baseH * 0.16f, yy),
                    strokeWidth = (if (i == 0) 6f else 3f) * alpha,
                    cap = StrokeCap.Round
                )
            }
            // Weapon slash crescent OR Kirmada blazing yellow laser beam!
            val isKirmadaLaser = f.stanceSpriteRes == com.example.R.drawable.sprite_kirmada_stance
            if (isKirmadaLaser) {
                val originX = pivot.x + f.facing * baseH * 0.85f
                val originY = pivot.y - baseH * 0.777f
                val target = if (f.isPlayer) engine.enemy else engine.player
                val targetChest = worldToScreen(target.x, target.y + (2.15f * target.bodyScale * 0.45f) / 0.85f)
                val endX = targetChest.x
                val endY = targetChest.y
                // Charge orb at yellow skull axe tip
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFF04D), Color(0x00FFAA00)),
                        center = Offset(originX, originY),
                        radius = baseH * 0.28f * alpha
                    ),
                    radius = baseH * 0.28f * alpha,
                    center = Offset(originX, originY)
                )
                drawLine(Color(0x77FFAE00).copy(alpha = alpha * 0.85f), Offset(originX, originY), Offset(endX, endY), strokeWidth = 34f * alpha, cap = StrokeCap.Round)
                drawLine(Color(0xFFFFEA00).copy(alpha = alpha), Offset(originX, originY), Offset(endX, endY), strokeWidth = 17f * alpha, cap = StrokeCap.Round)
                drawLine(Color(0xFFFFFFFF).copy(alpha = alpha), Offset(originX, originY), Offset(endX, endY), strokeWidth = 6.5f * alpha, cap = StrokeCap.Round)
                // Impact burst flare directly on target!
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFFFEA00), Color(0x00FF9800)),
                        center = targetChest,
                        radius = (ppm * 0.52f * alpha).coerceAtLeast(10f)
                    ),
                    radius = (ppm * 0.52f * alpha).coerceAtLeast(10f),
                    center = targetChest
                )
            } else if (f.weapon != WeaponType.FISTS) {
                drawArc(
                    color = Color(0xEEFFF5D1).copy(alpha = alpha),
                    startAngle = if (f.facing > 0f) -65f else 115f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(pivot.x - baseH * 0.15f, pivot.y - baseH * 1.0f),
                    size = Size(baseH * 1.15f, baseH * 0.92f),
                    style = Stroke(width = 14f * alpha, cap = StrokeCap.Round)
                )
            }
        }

        // Soaring Crescent Kick Arc!
        if (showKickFx) {
            val alpha = (1f - attackFxProgress).coerceIn(0.18f, 1f)
            val kickCol = if (f.isPlayer) Color(0xFFFF8822) else Color(f.accentHex)
            val arcW = baseH * 0.95f
            val arcH = if (f.move == MoveId.SWEEP) baseH * 0.35f else baseH * 0.78f
            val arcTop = if (f.move == MoveId.SWEEP) pivot.y - baseH * 0.32f else pivot.y - baseH * 0.88f
            val arcLeft = if (f.facing > 0f) pivot.x - arcW * 0.25f else pivot.x - arcW * 0.75f
            drawArc(
                color = kickCol.copy(alpha = alpha * 0.85f),
                startAngle = if (f.facing > 0f) -55f else 130f,
                sweepAngle = if (f.facing > 0f) 115f else -115f,
                useCenter = false,
                topLeft = Offset(arcLeft, arcTop),
                size = Size(arcW, arcH),
                style = Stroke(width = 16f * alpha, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White.copy(alpha = alpha * 0.72f),
                startAngle = if (f.facing > 0f) -40f else 140f,
                sweepAngle = if (f.facing > 0f) 85f else -85f,
                useCenter = false,
                topLeft = Offset(arcLeft, arcTop),
                size = Size(arcW, arcH),
                style = Stroke(width = 5f * alpha, cap = StrokeCap.Round)
            )
        }

        // Curved Multi-Layered Block Shield & Guard Impact Ripple!
        if (f.move == MoveId.BLOCK || f.blockImpactTimer > 0f) {
            val impact = (f.blockImpactTimer / 0.28f).coerceIn(0f, 1f)
            val shRadius = baseH * (0.48f + impact * 0.14f)
            val shCx = pivot.x + f.facing * baseH * 0.20f
            val shCy = pivot.y - baseH * 0.50f
            val shieldCol = if (impact > 0.1f) Color(0xFFFFF5B3) else Color(0xFF8BE9FD)
            val startAng = if (f.facing > 0f) -68f else 112f
            // Outer glow arc
            drawArc(
                color = shieldCol.copy(alpha = 0.45f + impact * 0.45f),
                startAngle = startAng,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(shCx - shRadius, shCy - shRadius),
                size = Size(shRadius * 2f, shRadius * 2f),
                style = Stroke(width = (10f + impact * 12f), cap = StrokeCap.Round)
            )
            // Crisp bright inner shield rim
            drawArc(
                color = Color.White.copy(alpha = 0.75f + impact * 0.25f),
                startAngle = startAng + 8f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(shCx - shRadius, shCy - shRadius),
                size = Size(shRadius * 2f, shRadius * 2f),
                style = Stroke(width = 3.5f + impact * 3f, cap = StrokeCap.Round)
            )
        }

        // Footstep dust hint for brisk walks
        if (isWalk && sin(t * 20f) > 0.90f) {
            drawCircle(
                color = Color(0x55E3D3B3),
                radius = 0.15f * ppm * f.bodyScale,
                center = Offset(footPos.x - f.facing * 0.22f * ppm * f.bodyScale, footPos.y - 0.04f * ppm)
            )
        }
    }
}
