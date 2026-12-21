package com.example.game.adventure

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.game.model.MoveId
import com.example.game.model.ParticleKind
import com.example.game.render.SpriteRigCatalog
import com.example.game.render.drawArticulatedAttackSprite
import com.example.game.render.drawArticulatedLegsSprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Side-scrolling sunlit 2.5D CGI Renderer for "Chhota Bheem aur Krishna"!
 * Draws:
 * - Seamless parallax tiled arena backdrop (alternating mirrored tiles -> zero seams!)
 * - Sculpted foreground grassy cliff terrain with pit ravines, stone platforms, & spikes
 * - Glossy 3D-flipping Hill Climb Racing Gold Coins & Motichoor Laddoos (+10 HP heal glow)
 * - Majestic glowing Golden Finish Gate at end of every level
 * - Height-calibrated 3D CGI sprites: 4 ft Bheem & 6 ft Daanav (plus Boss Aura on Level 5!)
 *   with punch speed-lines, crescent kick arcs, curved guard block shield, & flat K.O. fall!
 */
object AdventureRenderer {

    private val calloutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    fun DrawScope.renderAdventure(
        engine: AdventureEngine,
        sprites: Map<Int, ImageBitmap>,
        backdropBmp: ImageBitmap?
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return

        // Zoomed-out framing so 4 ft Bheem, 6 ft Daanav (plus tall polearm), Boss & platforms fit cleanly
        val ppm = (h * 0.145f).coerceAtLeast(32f)
        val groundY = h * 0.82f + engine.shakeOffsetY
        val camCenterX = w * 0.5f + engine.shakeOffsetX

        fun worldToScreen(wx: Float, wy: Float): Offset = Offset(
            x = camCenterX + (wx - engine.camX) * ppm,
            y = groundY - (wy - (engine.camY - 1.55f)) * ppm * 0.85f
        )

        // 1. Seamless parallax-scrolling sunlit arena backdrop (mirrored alternate tiles)
        if (backdropBmp != null) {
            val scale = h / backdropBmp.height.toFloat()
            val tileW = (backdropBmp.width * scale).coerceAtLeast(w * 0.55f)
            val scrollPx = engine.camX * ppm * 0.22f
            val baseIdx = floor(scrollPx / tileW).toInt()
            val offsetX = -(scrollPx - baseIdx * tileW)
            for (k in -1..3) {
                val tx = offsetX + k * tileW
                if (tx > w + tileW || tx + tileW < -tileW) continue
                val mirror = (baseIdx + k) % 2 != 0
                withTransform({
                    if (mirror) scale(-1f, 1f, pivot = Offset(tx + tileW * 0.5f, h * 0.5f))
                }) {
                    drawImage(
                        image = backdropBmp,
                        dstOffset = IntOffset(tx.roundToInt(), 0),
                        dstSize = IntSize(tileW.roundToInt() + 2, h.roundToInt())
                    )
                }
            }
        }

        val level = engine.currentLevel
        val stageId = engine.currentStageId

        // Stage-matched atmospheric haze so foreground fighters & UI pop cleanly over every movie scene
        val mistTop = when (stageId) {
            STAGE_ID_PATLIPUTRA -> Color(0x22205A5A)
            STAGE_ID_PETRA -> Color(0x1CFFE0A0)
            STAGE_ID_MAYANAGARI -> Color(0x229C27B0)
            STAGE_ID_SHAOLIN -> Color(0x18FFF1C4)
            STAGE_ID_KATHMANDU -> Color(0x1AD9ECFF)
            STAGE_ID_HANUMAN -> Color(0x1AD4FFF4)
            STAGE_ID_DAMYAN -> Color(0x20FFE082)
            STAGE_ID_RISE_KIRMADA -> Color(0x2EFF5722)
            else -> Color(0x14FFE599)
        }
        val mistBottom = when (stageId) {
            STAGE_ID_PATLIPUTRA -> Color(0x520E211F)
            STAGE_ID_PETRA -> Color(0x2B4E2A0B)
            STAGE_ID_MAYANAGARI -> Color(0x452A0826)
            STAGE_ID_SHAOLIN -> Color(0x281B2418)
            STAGE_ID_KATHMANDU -> Color(0x2E162233)
            STAGE_ID_HANUMAN -> Color(0x26122922)
            STAGE_ID_DAMYAN -> Color(0x2C4A2B05)
            STAGE_ID_RISE_KIRMADA -> Color(0x453B0E05)
            else -> Color(0x241B1208)
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(mistTop, Color.Transparent, mistBottom)
            ),
            size = size
        )

        // 2. Stage-themed ground paths split cleanly by pit gaps
        val minVisX = engine.camX - (w * 0.65f) / ppm
        val maxVisX = engine.camX + (w * 0.65f) / ppm
        val pits = level.pits.sortedBy { it.startX }
        var segStart = -6f
        for (pit in pits) {
            if (pit.startX > segStart) {
                drawGroundSegment(stageId, segStart, pit.startX, groundY, h, ppm, engine.worldTime, ::worldToScreen, minVisX, maxVisX)
            }
            // Stage-matched chasm haze inside pit
            val pL = worldToScreen(pit.startX, 0f).x
            val pR = worldToScreen(pit.endX, 0f).x
            if (pR >= 0f && pL <= w) {
                val pitTop = when (stageId) {
                    STAGE_ID_PATLIPUTRA -> Color(0xAA17312E)
                    STAGE_ID_PETRA -> Color(0xAA3B1E08)
                    STAGE_ID_MAYANAGARI -> Color(0xBB3A0B30)
                    STAGE_ID_SHAOLIN -> Color(0xAA18241C)
                    STAGE_ID_KATHMANDU -> Color(0xAA162638)
                    STAGE_ID_HANUMAN -> Color(0xAA123029)
                    STAGE_ID_DAMYAN -> Color(0xAA4D2C06)
                    STAGE_ID_RISE_KIRMADA -> Color(0xBB4A1208)
                    else -> Color(0xAA0C0A09)
                }
                val pitBot = when (stageId) {
                    STAGE_ID_MAYANAGARI -> Color(0xF0120312)
                    STAGE_ID_PATLIPUTRA -> Color(0xF0081110)
                    STAGE_ID_RISE_KIRMADA -> Color(0xF01A0503)
                    else -> Color(0xEE070506)
                }
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(pitTop, pitBot),
                        startY = groundY,
                        endY = h
                    ),
                    topLeft = Offset(pL, groundY),
                    size = Size((pR - pL).coerceAtLeast(1f), h - groundY)
                )
            }
            segStart = pit.endX
        }
        drawGroundSegment(stageId, segStart, level.lengthX + 12f, groundY, h, ppm, engine.worldTime, ::worldToScreen, minVisX, maxVisX)

        // 3. Elevated platforms matched to each stage's architecture!
        val platBodyColors = when (stageId) {
            STAGE_ID_PATLIPUTRA -> listOf(Color(0xFF565E59), Color(0xFF333936), Color(0xFF1A1E1C))
            STAGE_ID_PETRA -> listOf(Color(0xFFD98E4C), Color(0xFFA85E2B), Color(0xFF6B3616))
            STAGE_ID_MAYANAGARI -> listOf(Color(0xFF75284A), Color(0xFF47142E), Color(0xFF210716))
            STAGE_ID_SHAOLIN -> listOf(Color(0xFFA8A08C), Color(0xFF706958), Color(0xFF3D392E))
            STAGE_ID_KATHMANDU -> listOf(Color(0xFF8E9AA8), Color(0xFF5A6673), Color(0xFF313A45))
            STAGE_ID_HANUMAN -> listOf(Color(0xFF6B807B), Color(0xFF455952), Color(0xFF23302B))
            STAGE_ID_DAMYAN -> listOf(Color(0xFFD9A338), Color(0xFFAA711A), Color(0xFF613B09))
            STAGE_ID_RISE_KIRMADA -> listOf(Color(0xFF8C462A), Color(0xFF5A2715), Color(0xFF2E1208))
            else -> listOf(Color(0xFF8C6239), Color(0xFF5B3B1E), Color(0xFF362110))
        }
        val platCapColors = when (stageId) {
            STAGE_ID_PATLIPUTRA -> listOf(Color(0xFF6B8E78), Color(0xFF3B5748))
            STAGE_ID_PETRA -> listOf(Color(0xFFFAD188), Color(0xFFD89444))
            STAGE_ID_MAYANAGARI -> listOf(Color(0xFFE040FB), Color(0xFF8E24AA))
            STAGE_ID_SHAOLIN -> listOf(Color(0xFF4CAF50), Color(0xFF216E45))
            STAGE_ID_KATHMANDU -> listOf(Color(0xFFF2F7FC), Color(0xFFB6C8D9))
            STAGE_ID_HANUMAN -> listOf(Color(0xFF7BE063), Color(0xFF368E3F))
            STAGE_ID_DAMYAN -> listOf(Color(0xFFFFE57F), Color(0xFFFFB300))
            STAGE_ID_RISE_KIRMADA -> listOf(Color(0xFFD68932), Color(0xFF7D5D1E))
            else -> listOf(Color(0xFF9BE640), Color(0xFF4E9A1F))
        }
        for (plat in level.platforms) {
            if (plat.x + plat.width < minVisX || plat.x > maxVisX) continue
            val tl = worldToScreen(plat.x, plat.y)
            val br = worldToScreen(plat.x + plat.width, plat.y - plat.height)
            val pw = (br.x - tl.x).coerceAtLeast(8f)
            val ph = (br.y - tl.y).coerceAtLeast(14f)
            // Drop shadow under ledge
            drawRoundRect(
                color = Color(0x66000000),
                topLeft = Offset(tl.x + 4f, tl.y + 8f),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Stage-matched stone/mud/timber base body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = platBodyColors,
                    startY = tl.y,
                    endY = tl.y + ph
                ),
                topLeft = Offset(tl.x, tl.y),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Stage-matched top cap (grass / moss / sand / mystic rune / jade pagoda tile)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = platCapColors,
                    startY = tl.y - 3f,
                    endY = tl.y + ph * 0.40f
                ),
                topLeft = Offset(tl.x - 2f, tl.y - 2f),
                size = Size(pw + 4f, ph * 0.40f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            // Crisp snow drift patches across Stage 8 grassy-snowy platforms
            if (stageId == STAGE_ID_HANUMAN) {
                drawRoundRect(
                    color = Color(0xE6F2FAFF),
                    topLeft = Offset(tl.x + 2f, tl.y - 2f),
                    size = Size(pw * 0.44f, ph * 0.32f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawOval(
                    color = Color(0xCCF2FAFF),
                    topLeft = Offset(tl.x + pw * 0.58f, tl.y - 2f),
                    size = Size(pw * 0.34f, ph * 0.28f)
                )
            }
            // Crisp detail seams on Mayanagari, Shaolin, Patliputra, Kathmandu & Damyan golden ledges
            if (stageId == STAGE_ID_SHAOLIN || stageId == STAGE_ID_MAYANAGARI || stageId == STAGE_ID_PATLIPUTRA || stageId == STAGE_ID_KATHMANDU || stageId == STAGE_ID_DAMYAN || stageId == STAGE_ID_RISE_KIRMADA) {
                val trimColor = when (stageId) {
                    STAGE_ID_SHAOLIN -> Color(0xFF9E2A2B)
                    STAGE_ID_MAYANAGARI -> Color(0xAAFF9CE8)
                    STAGE_ID_KATHMANDU -> Color(0xFFD49A2A)
                    STAGE_ID_DAMYAN -> Color(0xEEFFF59D)
                    STAGE_ID_RISE_KIRMADA -> Color(0xCCFF8A65)
                    else -> Color(0x66111614)
                }
                drawLine(
                    color = trimColor,
                    start = Offset(tl.x + 4f, tl.y + ph * 0.42f),
                    end = Offset(tl.x + pw - 4f, tl.y + ph * 0.42f),
                    strokeWidth = 2.5f
                )
            }
        }

        // 4. Metallic Danger Spike Traps
        for (sp in level.spikes) {
            if (sp.x + sp.width < minVisX || sp.x > maxVisX) continue
            val l = worldToScreen(sp.x, 0f)
            val r = worldToScreen(sp.x + sp.width, 0f)
            val count = 4
            val sw = (r.x - l.x) / count
            val sh = ppm * 0.44f
            for (i in 0 until count) {
                val bx = l.x + i * sw
                val spikePath = Path().apply {
                    moveTo(bx, l.y)
                    lineTo(bx + sw * 0.5f, l.y - sh)
                    lineTo(bx + sw, l.y)
                    close()
                }
                drawPath(
                    path = spikePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF5F7FA), Color(0xFF8D99AE), Color(0xFF3A3F47)),
                        startY = l.y - sh,
                        endY = l.y
                    )
                )
            }
        }

        // 5. Majestic Glowing Finish Gate at destination! Unlocks only after ALL villains & bosses are defeated.
        val gateX = level.lengthX
        val allEnemiesDefeated = engine.enemies.all { it.isKoDown }
        if (gateX in (minVisX - 3f)..(maxVisX + 3f)) {
            drawFinishGate(
                gateX,
                ::worldToScreen,
                ppm,
                engine.worldTime,
                unlocked = allEnemiesDefeated && (!level.isBossLevel || engine.hudState.value.bossDefeated)
            )
        }

        // 5.5. Subtle Glowing Encounter Barrier ahead of next living villain when player approaches
        val blockingEnemy = engine.enemies.filter { !it.isKoDown }.minByOrNull { it.x }
        if (blockingEnemy != null && !blockingEnemy.isBoss) {
            val barrierX = (blockingEnemy.x + 1.55f).coerceAtMost(level.lengthX - 0.8f)
            if (barrierX in (minVisX - 2f)..(maxVisX + 2f) && abs(engine.px - barrierX) <= 5.5f) {
                val bBot = worldToScreen(barrierX, 0f)
                val bTop = worldToScreen(barrierX, 2.75f)
                val pulse = 0.55f + 0.45f * sin(engine.worldTime * 8f)
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xAAFF7043).copy(alpha = 0.42f * pulse), Color(0xCCFF5252).copy(alpha = 0.58f * pulse)),
                        startY = bTop.y,
                        endY = bBot.y
                    ),
                    start = bTop,
                    end = bBot,
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 6. Hill Climb Racing Gold Coins & Healing Motichoor Laddoos (1 Laddoo = +10 HP)!
        for (c in engine.collectibles) {
            if (c.collected && c.collectAnim >= 1f) continue
            if (c.x < minVisX - 1f || c.x > maxVisX + 1f) continue
            val bob = sin(engine.worldTime * 4.4f + c.bobPhase) * 0.11f
            val lift = if (c.collected) c.collectAnim * 0.9f else 0f
            val alpha = if (c.collected) (1f - c.collectAnim).coerceIn(0f, 1f) else 1f
            val pos = worldToScreen(c.x, c.y + bob + lift)
            when (c.kind) {
                CollectibleKind.COIN -> drawSpinningCoin(pos, ppm * 0.25f, engine.worldTime * 3.8f + c.bobPhase, alpha)
                CollectibleKind.LADDOO -> drawMotichoorLaddoo(pos, ppm * 0.29f, engine.worldTime + c.bobPhase, alpha)
            }
        }

        // 7. Ambient breeze leaves
        for (p in engine.ambientLeaves) {
            val sp = worldToScreen(p.x, p.y)
            drawCircle(color = Color(p.colorHex).copy(alpha = 0.42f), radius = (p.size * ppm * 0.65f).coerceAtLeast(2f), center = sp)
        }

        // 8. Enemies (6 ft Daanavs, 5.5 ft Zombies, 6.5 ft Kirmada Soul & 9 ft Boss KIRMADA!) — draw KO'd ones underneath living ones
        val daanavStance = sprites[R.drawable.sprite_daanav_stance]
        val daanavAttack = sprites[R.drawable.sprite_daanav_attack]
        val zombieStance = sprites[R.drawable.sprite_zombie_stance]
        val zombieAttack = sprites[R.drawable.sprite_zombie_attack]
        val alienBlue = sprites[R.drawable.sprite_alien_blue]
        val alienRed = sprites[R.drawable.sprite_alien_red]
        val alienGreen = sprites[R.drawable.sprite_alien_green]
        val petraSoldierStance = sprites[R.drawable.sprite_petra_soldier_stance]
        val petraSoldierAttack = sprites[R.drawable.sprite_petra_soldier_attack]
        val bazirStance = sprites[R.drawable.sprite_bazir_stance]
        val bazirAttack = sprites[R.drawable.sprite_bazir_attack]
        val kalaHathStance = sprites[R.drawable.sprite_kala_hath_stance]
        val kalaHathAttack = sprites[R.drawable.sprite_kala_hath_attack]
        val mayandriStance = sprites[R.drawable.sprite_mayandri_stance]
        val mayandriAttack = sprites[R.drawable.sprite_mayandri_attack]
        val blackPantherBmp = sprites[R.drawable.sprite_black_panther]
        val kaifuSoldierStance = sprites[R.drawable.sprite_kaifu_soldier_stance]
        val kaifuSoldierAttack = sprites[R.drawable.sprite_kaifu_soldier_attack]
        val maskedSoldierStance = sprites[R.drawable.sprite_masked_soldier_stance]
        val maskedSoldierAttack = sprites[R.drawable.sprite_masked_soldier_attack]
        val kaifuStance = sprites[R.drawable.sprite_kaifu_stance]
        val kaifuPunch = sprites[R.drawable.sprite_kaifu_punch]
        val kaifuKick = sprites[R.drawable.sprite_kaifu_kick]
        val leopardStance = sprites[R.drawable.sprite_leopard_stance]
        val chefLeopardStance = sprites[R.drawable.sprite_chef_leopard_stance]
        val agnamaanStance = sprites[R.drawable.sprite_agnamaan_stance]
        val makkhichoosStance = sprites[R.drawable.sprite_makkhichoos_stance]
        val badWitchStance = sprites[R.drawable.sprite_bad_witch_stance]
        val iceDevilStance = sprites[R.drawable.sprite_ice_devil_stance]
        val kaalSainikStance = sprites[R.drawable.sprite_kaal_sainik_stance]
        val skandiStance = sprites[R.drawable.sprite_skandi_stance]
        val damyanStance = sprites[R.drawable.sprite_damyan_stance]
        val vambireGhostStance = sprites[R.drawable.sprite_vambire_ghost_stance]
        val kirmadaVampireStance = sprites[R.drawable.sprite_kirmada_vampire_stance]
        val kytoBmp = sprites[R.drawable.sprite_kyto]
        val kirmadaSoulStance = sprites[R.drawable.sprite_kirmada_soul_stance]
        val kirmadaSoulAttack = sprites[R.drawable.sprite_kirmada_soul_attack]
        val kirmadaStance = sprites[R.drawable.sprite_kirmada_stance]
        val kirmadaAttack = sprites[R.drawable.sprite_kirmada_attack]
        for (e in engine.enemies.sortedByDescending { it.isKoDown }) {
            if (e.x < minVisX - 4f || e.x > maxVisX + 4f) continue
            val isAtk = e.move.isAttack && !e.isKoDown
            val isKickMove = e.move == MoveId.KICK_1 || e.move == MoveId.KICK_2 ||
                e.move == MoveId.FLYING_KICK || e.move == MoveId.SWEEP
            val bmp = when (e.enemyKind) {
                EnemyKind.KYTO -> kytoBmp
                EnemyKind.KIRMADA_SOUL -> if (isAtk) kirmadaSoulAttack else kirmadaSoulStance
                EnemyKind.KIRMADA -> if (isAtk) kirmadaAttack else kirmadaStance
                EnemyKind.MAYANDRI -> if (isAtk) mayandriAttack else mayandriStance
                EnemyKind.BLACK_PANTHER -> blackPantherBmp
                EnemyKind.KAIFU_SOLDIER -> if (isAtk && !isKickMove) kaifuSoldierAttack else kaifuSoldierStance
                EnemyKind.MASKED_SOLDIER -> if (isAtk && !isKickMove) maskedSoldierAttack else maskedSoldierStance
                EnemyKind.KAIFU -> when {
                    !isAtk -> kaifuStance
                    isKickMove -> kaifuKick
                    else -> kaifuPunch
                }
                EnemyKind.LEOPARD -> leopardStance
                EnemyKind.CHEF_LEOPARD -> chefLeopardStance
                EnemyKind.AGNAMAAN -> agnamaanStance
                EnemyKind.MAKKHICHOOS -> makkhichoosStance
                EnemyKind.BAD_WITCH -> badWitchStance
                EnemyKind.ICE_DEVIL -> iceDevilStance
                EnemyKind.KAAL_SAINIK -> kaalSainikStance
                EnemyKind.SKANDI -> skandiStance
                EnemyKind.DAMYAN -> damyanStance
                EnemyKind.VAMBIRE_GHOST -> vambireGhostStance
                EnemyKind.KIRMADA_VAMPIRE -> kirmadaVampireStance
                EnemyKind.PETRA_SOLDIER -> if (isAtk && !isKickMove) petraSoldierAttack else petraSoldierStance
                EnemyKind.BAZIR -> if (isAtk && !isKickMove) bazirAttack else bazirStance
                EnemyKind.KALA_HATH -> if (isAtk && !isKickMove) kalaHathAttack else kalaHathStance
                EnemyKind.ZOMBIE -> if (isAtk && !isKickMove) zombieAttack else zombieStance
                EnemyKind.ALIEN_BLUE -> alienBlue
                EnemyKind.ALIEN_RED -> alienRed
                EnemyKind.ALIEN_GREEN -> alienGreen
                EnemyKind.DAANAV -> if (isAtk && !isKickMove) daanavAttack else daanavStance
            } ?: continue
            val useStanceShape = !isAtk || isKickMove && e.enemyKind != EnemyKind.KAIFU ||
                e.enemyKind == EnemyKind.LEOPARD || e.enemyKind == EnemyKind.CHEF_LEOPARD ||
                e.enemyKind == EnemyKind.AGNAMAAN ||
                e.enemyKind == EnemyKind.MAKKHICHOOS || e.enemyKind == EnemyKind.BAD_WITCH ||
                e.enemyKind == EnemyKind.ICE_DEVIL ||
                e.enemyKind == EnemyKind.KAAL_SAINIK || e.enemyKind == EnemyKind.SKANDI ||
                e.enemyKind == EnemyKind.DAMYAN || e.enemyKind == EnemyKind.VAMBIRE_GHOST ||
                e.enemyKind == EnemyKind.KIRMADA_VAMPIRE ||
                e.enemyKind == EnemyKind.KYTO || e.enemyKind == EnemyKind.BLACK_PANTHER || e.enemyKind.isAlien()
            drawEnemyFighter(e, bmp, useStanceShape, engine.worldTime, ::worldToScreen, ppm)
        }

        // 8.8. Teammate Companions (all unlocked active Dholakpur heroes fighting alongside Bheem)
        for (comp in engine.companions) {
            if (comp.x < minVisX - 3f || comp.x > maxVisX + 3f) continue
            sprites[comp.stanceSpriteRes]?.let { cBmp ->
                drawCompanion(comp, cBmp, engine.worldTime, ::worldToScreen, ppm)
            }
        }

        // 9. Active Player Hero (4 ft Bheem / Chutki / 5 ft Kaliya / 6 ft Soldier / 3 ft Dholu & Bholu, Raju, Jaggu!)
        val hero = engine.selectedHero
        val heroRes = when {
            engine.pIsKoDown -> hero.stanceSpriteRes
            engine.pMove == MoveId.KICK_1 || engine.pMove == MoveId.KICK_2 ||
                engine.pMove == MoveId.SWEEP || engine.pMove == MoveId.FLYING_KICK -> hero.kickSpriteRes
            engine.pMove.isAttack -> hero.punchSpriteRes
            else -> hero.stanceSpriteRes
        }
        sprites[heroRes]?.let { hBmp ->
            drawBheem(engine, hBmp, heroRes == hero.stanceSpriteRes, ::worldToScreen, ppm)
        }

        // 9.5. Blazing Laser Beams (Kirmada YELLOW skull-axe laser & Damyan GREEN crystal-staff laser!)
        for (beam in engine.laserBeams) {
            val ratio = (beam.life / beam.maxLife).coerceIn(0f, 1f)
            val startPt = worldToScreen(beam.originX, beam.originY)
            val endPt = worldToScreen(beam.endX, beam.endY)
            val pulse = 0.85f + 0.15f * sin(engine.worldTime * 68f)
            val mainCol = Color(beam.colorHex)
            val outerCol = Color(beam.outerColorHex)
            val sparkCol = Color(beam.sparkColorHex)
            // Blazing muzzle charge orb at the weapon tip
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), mainCol, outerCol.copy(alpha = 0f)),
                    center = startPt,
                    radius = (ppm * 0.65f * ratio * pulse).coerceAtLeast(10f)
                ),
                radius = (ppm * 0.65f * ratio * pulse).coerceAtLeast(10f),
                center = startPt
            )
            // Outer glow beam
            drawLine(
                color = outerCol.copy(alpha = ratio * 0.88f),
                start = startPt, end = endPt,
                strokeWidth = (38f * ratio * pulse).coerceAtLeast(8f),
                cap = StrokeCap.Round
            )
            // Mid electric plasma beam
            drawLine(
                color = mainCol.copy(alpha = ratio),
                start = startPt, end = endPt,
                strokeWidth = (19f * ratio * pulse).coerceAtLeast(4f),
                cap = StrokeCap.Round
            )
            // Incandescent white-hot inner laser core
            drawLine(
                color = Color.White.copy(alpha = ratio),
                start = startPt, end = endPt,
                strokeWidth = (7f * ratio).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            // Crackling energy sparks along the laser beam
            val segs = 6
            val zigPath = Path()
            for (s in 0..segs) {
                val frac = s / segs.toFloat()
                val pxBeam = startPt.x + (endPt.x - startPt.x) * frac
                val pyBeam = startPt.y + (endPt.y - startPt.y) * frac
                val jitter = if (s == 0 || s == segs) 0f else sin(engine.worldTime * 90f + s * 2.1f) * 14f * ratio
                if (s == 0) zigPath.moveTo(pxBeam, pyBeam + jitter) else zigPath.lineTo(pxBeam, pyBeam + jitter)
            }
            drawPath(
                path = zigPath,
                color = sparkCol.copy(alpha = ratio * 0.86f),
                style = Stroke(width = 3.4f)
            )
        }

        // 9.6. Kirmada (Soul) flying crackling PURPLE Energy Orbs ("gola")!
        for (orb in engine.purpleOrbs) {
            val centerPt = worldToScreen(orb.x, orb.y)
            val pulse = 0.88f + 0.14f * sin(engine.worldTime * 54f)
            val orbR = (ppm * 0.34f * pulse).coerceAtLeast(14f)
            // Outer mystic violet glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xBBCE42FF), Color(0x667B1FA2), Color.Transparent),
                    center = centerPt,
                    radius = orbR * 2.2f
                ),
                radius = orbR * 2.2f,
                center = centerPt
            )
            // Plasma purple-magenta sphere core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFF3B5FF), Color(0xFFAA00FF), Color(0xFF4A0072)),
                    center = centerPt,
                    radius = orbR
                ),
                radius = orbR,
                center = centerPt
            )
            // Crackling electric lightning ring inside orb
            drawCircle(
                color = Color(0xFFFFD8FF).copy(alpha = 0.9f),
                radius = orbR * 0.84f,
                center = centerPt,
                style = Stroke(width = 3.2f)
            )
        }

        // 9.7. Alien flying Blaster Gun Laser Bolts!
        for (bolt in engine.alienBullets) {
            val headPt = worldToScreen(bolt.x, bolt.y)
            val tailPt = worldToScreen(bolt.x - bolt.vx * 0.048f, bolt.y - bolt.vy * 0.048f)
            val boltCol = Color(bolt.colorHex)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, boltCol.copy(alpha = 0.78f), Color.Transparent),
                    center = headPt,
                    radius = (ppm * 0.28f).coerceAtLeast(10f)
                ),
                radius = (ppm * 0.28f).coerceAtLeast(10f),
                center = headPt
            )
            drawLine(
                color = boltCol.copy(alpha = 0.55f),
                start = tailPt,
                end = headPt,
                strokeWidth = 15f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = boltCol,
                start = tailPt,
                end = headPt,
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = tailPt,
                end = headPt,
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
        }

        // 10. Shockwaves & Sparks/Dust
        for (sw in engine.shockwaves) {
            val progress = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            val radius = (sw.maxRadius * progress * ppm).coerceAtLeast(4f)
            drawCircle(
                color = Color(sw.colorHex).copy(alpha = (1f - progress) * 0.88f),
                radius = radius,
                center = worldToScreen(sw.x, sw.y),
                style = Stroke(width = 8f * (1f - progress) + 2f)
            )
        }
        for (p in engine.particles) {
            val sp = worldToScreen(p.x, p.y)
            val ratio = (p.life / p.maxLife).coerceIn(0f, 1f)
            when (p.kind) {
                ParticleKind.SPARK -> {
                    val tail = worldToScreen(p.x - p.vx * 0.03f, p.y - p.vy * 0.03f)
                    drawLine(
                        color = Color(p.colorHex).copy(alpha = ratio),
                        start = tail, end = sp,
                        strokeWidth = (p.size * ppm * 1.4f).coerceAtLeast(2f),
                        cap = StrokeCap.Round
                    )
                }
                ParticleKind.DUST -> {
                    drawCircle(
                        color = Color(0xFFE3D3B3).copy(alpha = ratio * 0.42f),
                        radius = (p.size * ppm * (2.0f - ratio * 0.5f)).coerceAtLeast(4f),
                        center = sp
                    )
                }
                else -> Unit
            }
        }

        // 11. Floating callouts (+1, +10 HP, -10, -15, BLOCK!, COUNTER!, K.O.!)
        for (c in engine.callouts) {
            val sp = worldToScreen(c.x, c.y)
            val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
            calloutPaint.textSize = (ppm * 0.30f * c.scale).coerceIn(22f, 50f)
            calloutPaint.style = Paint.Style.STROKE
            calloutPaint.strokeWidth = 6f
            calloutPaint.strokeJoin = Paint.Join.ROUND
            calloutPaint.color = android.graphics.Color.argb((alpha * 235).toInt(), 20, 8, 4)
            drawContext.canvas.nativeCanvas.drawText(c.text, sp.x, sp.y, calloutPaint)
            calloutPaint.style = Paint.Style.FILL
            val rc = Color(c.colorHex)
            calloutPaint.color = android.graphics.Color.argb(
                (alpha * 255).toInt(),
                (rc.red * 255).toInt(), (rc.green * 255).toInt(), (rc.blue * 255).toInt()
            )
            drawContext.canvas.nativeCanvas.drawText(c.text, sp.x, sp.y, calloutPaint)
        }

        // Flash overlay on K.O. / Shadow Burst / Level Clear
        if (engine.screenFlashAlpha > 0.01f) {
            drawRect(color = Color(0xFFFFF3DC).copy(alpha = engine.screenFlashAlpha * 0.5f), size = size)
        }
    }

    private fun DrawScope.drawGroundSegment(
        stageId: String,
        startX: Float,
        endX: Float,
        groundY: Float,
        h: Float,
        ppm: Float,
        worldTime: Float,
        worldToScreen: (Float, Float) -> Offset,
        minVisX: Float,
        maxVisX: Float
    ) {
        if (endX < minVisX || startX > maxVisX) return
        val visStart = maxOf(startX, minVisX - 2f)
        val visEnd = minOf(endX, maxVisX + 2f)
        val sx = worldToScreen(visStart, 0f).x
        val ex = worldToScreen(visEnd, 0f).x
        val gw = (ex - sx).coerceAtLeast(1f)
        val groundH = (h - groundY).coerceAtLeast(1f)

        // Stage-matched soil/rock cliff base & walking surface band
        val baseColors = when (stageId) {
            STAGE_ID_PATLIPUTRA -> listOf(Color(0xFF49524D), Color(0xFF282E2B), Color(0xFF121614))
            STAGE_ID_PETRA -> listOf(Color(0xFFD98F44), Color(0xFFA65A26), Color(0xFF633012))
            STAGE_ID_MAYANAGARI -> listOf(Color(0xFF692144), Color(0xFF3E1028), Color(0xFF1B0512))
            STAGE_ID_SHAOLIN -> listOf(Color(0xFF8C8470), Color(0xFF565143), Color(0xFF2D2A22))
            STAGE_ID_KATHMANDU -> listOf(Color(0xFF6B7785), Color(0xFF424D5A), Color(0xFF222933))
            STAGE_ID_HANUMAN -> listOf(Color(0xFF5C736B), Color(0xFF394D46), Color(0xFF1E2B26))
            STAGE_ID_DAMYAN -> listOf(Color(0xFFDDA13E), Color(0xFFA76D1D), Color(0xFF5E390B))
            STAGE_ID_RISE_KIRMADA -> listOf(Color(0xFF9C4D28), Color(0xFF5F2612), Color(0xFF2B0E06)) // Red-sunset Dholakpur earth
            else -> listOf(Color(0xFF9C6D3B), Color(0xFF6B4523), Color(0xFF3B230F)) // Dholakpur warm village earth
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = baseColors,
                startY = groundY,
                endY = h
            ),
            topLeft = Offset(sx, groundY),
            size = Size(gw, groundH)
        )

        // Stage-matched top walking surface + architectural details repeating smoothly in world space
        val tileStep = 1.6f
        val firstTile = floor(visStart / tileStep).toInt()
        val lastTile = floor(visEnd / tileStep).toInt() + 1

        when (stageId) {
            STAGE_ID_PATLIPUTRA -> {
                // Haunted graveyard stone & dead moss path + distant misty tombstones
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF708278), Color(0xFF42524B), Color(0xFF232C28)),
                        startY = groundY - 4f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 4f),
                    size = Size(gw, 32f)
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Cracked graveyard stone slabs
                    drawRoundRect(
                        color = if (i % 2 == 0) Color(0xFF58635E) else Color(0xFF4A544F),
                        topLeft = Offset(px + 2f, groundY + 1f),
                        size = Size((tw - 6f).coerceAtLeast(8f), 14f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Tilted graveyard headstone silhouette peeking along the back rim
                    if (abs(i) % 3 == 1 && wx > startX + 0.8f && wx < endX - 0.8f) {
                        val hStone = ppm * (0.36f + (abs(i) % 2) * 0.14f)
                        val wStone = ppm * 0.24f
                        val tilt = if (i % 2 == 0) -0.09f else 0.08f
                        withTransform({ rotate(tilt * 57.3f, pivot = Offset(px + tw * 0.4f, groundY - 2f)) }) {
                            drawRoundRect(
                                color = Color(0xCC3C4A47),
                                topLeft = Offset(px + tw * 0.4f - wStone * 0.5f, groundY - hStone),
                                size = Size(wStone, hStone + 2f),
                                cornerRadius = CornerRadius(wStone * 0.45f, wStone * 0.45f)
                            )
                        }
                    }
                    // Ghostly Patliputra iron lantern post every 5 tiles
                    if (abs(i) % 5 == 3 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val lx = px + tw * 0.72f
                        val lH = ppm * 0.62f
                        drawRect(color = Color(0xCC263238), topLeft = Offset(lx - 3f, groundY - lH), size = Size(6f, lH))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xBB64FFDA), Color.Transparent),
                                center = Offset(lx, groundY - lH),
                                radius = 16f
                            ),
                            radius = 16f,
                            center = Offset(lx, groundY - lH)
                        )
                        drawCircle(color = Color(0xFFE0F2F1), radius = 4f, center = Offset(lx, groundY - lH))
                    }
                    // Subtle pale graveyard mist drift over ground
                    val mistAlpha = 0.14f + 0.06f * sin(worldTime * 1.8f + i)
                    drawOval(
                        color = Color(0xFFB5DDD6).copy(alpha = mistAlpha),
                        topLeft = Offset(px - 10f, groundY - 12f),
                        size = Size(tw * 0.8f, 20f)
                    )
                }
            }
            STAGE_ID_PETRA -> {
                // Rippled golden desert sand path + carved rose-sandstone blocks & ancient canyon pillars
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFAD38B), Color(0xFFE0A150), Color(0xFFB56E30)),
                        startY = groundY - 5f,
                        endY = groundY + 30f
                    ),
                    topLeft = Offset(sx, groundY - 5f),
                    size = Size(gw, 35f)
                )
                drawLine(
                    color = Color(0xCCFFEAB3),
                    start = Offset(sx, groundY - 3f),
                    end = Offset(ex, groundY - 3f),
                    strokeWidth = 3f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Sweeping golden dune highlight ridges
                    val waveY = groundY + 6f + (if (i % 2 == 0) 3f else -1f)
                    drawLine(
                        color = Color(0x66FFF2CC),
                        start = Offset(px + 4f, waveY),
                        end = Offset(px + tw * 0.72f, waveY + 2f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    // Embedded warm sandstone pebbles/blocks
                    drawRoundRect(
                        color = Color(0x889E5221),
                        topLeft = Offset(px + tw * 0.25f, groundY + 20f + (abs(i) % 3) * 8f),
                        size = Size(tw * 0.36f, 12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Carved Nabataean sandstone pillar/bollard every 5 tiles
                    if (abs(i) % 5 == 2 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val pillarX = px + tw * 0.5f
                        val pH = ppm * 0.52f
                        drawRoundRect(
                            color = Color(0xCCBF6A32),
                            topLeft = Offset(pillarX - 9f, groundY - pH),
                            size = Size(18f, pH),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRoundRect(
                            color = Color(0xDDEEB169),
                            topLeft = Offset(pillarX - 12f, groundY - pH - 5f),
                            size = Size(24f, 8f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
            STAGE_ID_MAYANAGARI -> {
                // Mystic carved crimson-violet temple flagstones + glowing magenta rune seam & crystal braziers
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF9C3666), Color(0xFF5C1B3B), Color(0xFF2E0B20)),
                        startY = groundY - 4f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 4f),
                    size = Size(gw, 32f)
                )
                val runeGlow = 0.65f + 0.35f * sin(worldTime * 3.2f)
                drawLine(
                    color = Color(0xFFE040FB).copy(alpha = 0.72f * runeGlow),
                    start = Offset(sx, groundY - 2f),
                    end = Offset(ex, groundY - 2f),
                    strokeWidth = 3.5f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Ornate temple stone slab divisions
                    drawRoundRect(
                        color = if (i % 2 == 0) Color(0xFF812854) else Color(0xFF6B1E46),
                        topLeft = Offset(px + 2f, groundY + 2f),
                        size = Size((tw - 5f).coerceAtLeast(8f), 16f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    // Glowing diamond rune mark on every other tile
                    if (abs(i) % 2 == 0) {
                        val cx = px + tw * 0.5f
                        val cy = groundY + 28f
                        drawCircle(
                            color = Color(0xFFE040FB).copy(alpha = 0.48f * runeGlow),
                            radius = 5.5f,
                            center = Offset(cx, cy)
                        )
                    }
                    // Mystic glowing crystal brazier every 5 tiles
                    if (abs(i) % 5 == 1 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val bx = px + tw * 0.5f
                        val bH = ppm * 0.46f
                        drawRect(color = Color(0xDD3E1028), topLeft = Offset(bx - 7f, groundY - bH), size = Size(14f, bH))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xBBFF80AB), Color.Transparent),
                                center = Offset(bx, groundY - bH - 4f),
                                radius = 17f
                            ),
                            radius = 17f,
                            center = Offset(bx, groundY - bH - 4f)
                        )
                        drawCircle(color = Color(0xFFF3E5F5), radius = 4.5f, center = Offset(bx, groundY - bH - 4f))
                    }
                }
            }
            STAGE_ID_SHAOLIN -> {
                // Ancient Chinese courtyard flagstone path + jade moss seams & crimson lantern posts
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFC7BFA8), Color(0xFF918975), Color(0xFF575245)),
                        startY = groundY - 4f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 4f),
                    size = Size(gw, 32f)
                )
                // Jade moss trim along top rim
                drawLine(
                    color = Color(0xCC4CAF50),
                    start = Offset(sx, groundY - 2f),
                    end = Offset(ex, groundY - 2f),
                    strokeWidth = 3.5f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    drawRoundRect(
                        color = if (i % 2 == 0) Color(0xFFD1CAB4) else Color(0xFFB3AB94),
                        topLeft = Offset(px + 2f, groundY + 2f),
                        size = Size((tw - 6f).coerceAtLeast(8f), 16f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Subtle green moss tufts between stones
                    drawCircle(
                        color = Color(0xAA4E9A4E),
                        radius = 4f,
                        center = Offset(px + tw - 2f, groundY + 6f)
                    )
                    // Crimson wooden Shaolin courtyard post with glowing hanging red-gold lantern every 4 tiles
                    if (abs(i) % 4 == 2 && wx > startX + 0.9f && wx < endX - 0.9f) {
                        val postH = ppm * 0.62f
                        val postX = px + tw * 0.5f
                        drawRect(
                            color = Color(0xCC8E2424),
                            topLeft = Offset(postX - 4f, groundY - postH),
                            size = Size(8f, postH)
                        )
                        drawRoundRect(
                            color = Color(0xE0C62828),
                            topLeft = Offset(postX - 8f, groundY - postH - 5f),
                            size = Size(16f, 7f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                        val sway = sin(worldTime * 2.5f + i) * 3f
                        val lanX = postX + 12f + sway
                        val lanY = groundY - postH + 10f
                        drawLine(color = Color(0xCC6D4C41), start = Offset(postX + 4f, groundY - postH + 1f), end = Offset(lanX, lanY - 5f), strokeWidth = 2f)
                        drawCircle(color = Color(0x66FFB300), radius = 14f, center = Offset(lanX, lanY))
                        drawOval(color = Color(0xFFE53935), topLeft = Offset(lanX - 6f, lanY - 7f), size = Size(12f, 14f))
                        drawOval(color = Color(0xFFFFD54F), topLeft = Offset(lanX - 3f, lanY - 4f), size = Size(6f, 8f))
                    }
                }
            }
            STAGE_ID_KATHMANDU -> {
                // Nepal Himalayan mountain flagstone path with crisp snow-frost rim & swaying prayer-flag posts
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFAAB8C7), Color(0xFF728091), Color(0xFF46515E)),
                        startY = groundY - 4f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 4f),
                    size = Size(gw, 32f)
                )
                // Snow-frost highlight rim
                drawLine(
                    color = Color(0xDDEEF7FF),
                    start = Offset(sx, groundY - 2f),
                    end = Offset(ex, groundY - 2f),
                    strokeWidth = 4f
                )
                val flagColors = listOf(
                    Color(0xFF1E88E5), // Blue (sky)
                    Color(0xFFF5F8FA), // White (wind)
                    Color(0xFFE53935), // Red (fire)
                    Color(0xFF43A047), // Green (water)
                    Color(0xFFFDD835)  // Yellow (earth)
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Chiseled Himalayan slate flagstones
                    drawRoundRect(
                        color = if (i % 2 == 0) Color(0xFF8C9AA8) else Color(0xFF768594),
                        topLeft = Offset(px + 2f, groundY + 2f),
                        size = Size((tw - 6f).coerceAtLeast(8f), 16f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Light snow patch along stone seam
                    if (abs(i) % 2 == 0) {
                        drawOval(
                            color = Color(0xCCEEF6FF),
                            topLeft = Offset(px + tw * 0.14f, groundY - 3f),
                            size = Size(tw * 0.36f, 7f)
                        )
                    }
                    // Timber post with colorful swaying Tibetan/Nepali prayer flags every 5 tiles
                    if (abs(i) % 5 == 2 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val postH = ppm * 0.72f
                        val postX = px + tw * 0.5f
                        drawRect(
                            color = Color(0xCC5D4037),
                            topLeft = Offset(postX - 3f, groundY - postH),
                            size = Size(6f, postH)
                        )
                        val sway = sin(worldTime * 3.1f + i) * 4f
                        for (fIdx in flagColors.indices) {
                            val fx = postX + 4f + fIdx * 10f
                            val fy = groundY - postH + 6f + fIdx * 1.5f + sway * (fIdx * 0.18f)
                            drawRect(
                                color = flagColors[fIdx].copy(alpha = 0.86f),
                                topLeft = Offset(fx, fy),
                                size = Size(8f, 11f)
                            )
                        }
                    }
                }
            }
            STAGE_ID_HANUMAN -> {
                // "Chhota Bheem aur Hanuman": half snowy/icy, half lush emerald grassy mountain meadow path!
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7AD957), Color(0xFF439E3B), Color(0xFF29662A)),
                        startY = groundY - 5f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 5f),
                    size = Size(gw, 33f)
                )
                // Soft frosty mist line along upper edge
                drawLine(
                    color = Color(0xCCF0FBFF),
                    start = Offset(sx, groundY - 3f),
                    end = Offset(ex, groundY - 3f),
                    strokeWidth = 3.5f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    val isSnowTile = (abs(i) % 2 == 0)
                    if (isSnowTile) {
                        // Crisp snow drift slab over the emerald grass
                        drawRoundRect(
                            color = Color(0xEEF3FAFF),
                            topLeft = Offset(px - 2f, groundY - 4f),
                            size = Size(tw * 0.88f, 18f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Icy cyan underside shadow
                        drawRoundRect(
                            color = Color(0x99B3E5FC),
                            topLeft = Offset(px + 2f, groundY + 9f),
                            size = Size(tw * 0.80f, 6f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    } else {
                        // Lush green grass turf tufts & alpine stepping stone
                        drawRoundRect(
                            color = Color(0xFF5FB841),
                            topLeft = Offset(px + 2f, groundY - 2f),
                            size = Size((tw - 6f).coerceAtLeast(8f), 14f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawOval(
                            color = Color(0xFFB2D4E0),
                            topLeft = Offset(px + tw * 0.25f, groundY + 6f),
                            size = Size(tw * 0.42f, 10f)
                        )
                        // Bright grass blades peeking up beside the snow
                        drawLine(
                            color = Color(0xFF9DF059),
                            start = Offset(px + tw * 0.16f, groundY + 1f),
                            end = Offset(px + tw * 0.12f, groundY - 9f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF81C784),
                            start = Offset(px + tw * 0.21f, groundY + 2f),
                            end = Offset(px + tw * 0.26f, groundY - 7f),
                            strokeWidth = 2.6f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Tiny sparkling ice crystal or alpine wildflower every 3 tiles
                    if (abs(i) % 3 == 1 && wx > startX + 0.8f && wx < endX - 0.8f) {
                        val decoX = px + tw * 0.68f
                        drawCircle(
                            color = if (isSnowTile) Color(0xCC80DEEA) else Color(0xEEFFEE58),
                            radius = 4f,
                            center = Offset(decoX, groundY - 5f)
                        )
                    }
                }
            }
            STAGE_ID_DAMYAN -> {
                // "Chhota Bheem and Curse of Damyan": golden desert sand path with gilded sandstone blocks & green serpent lamps!
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFAD375), Color(0xFFDDA036), Color(0xFF9D6419)),
                        startY = groundY - 4f,
                        endY = groundY + 30f
                    ),
                    topLeft = Offset(sx, groundY - 4f),
                    size = Size(gw, 34f)
                )
                // Sun-bleached shimmering golden sand crest
                drawLine(
                    color = Color(0xEEFFF3C0),
                    start = Offset(sx, groundY - 2f),
                    end = Offset(ex, groundY - 2f),
                    strokeWidth = 3.5f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Rippled golden sand dune mounds blended with gilded sandstone tiles
                    if (abs(i) % 2 == 0) {
                        drawRoundRect(
                            color = Color(0xFFE7B64C),
                            topLeft = Offset(px + 2f, groundY + 1f),
                            size = Size((tw - 6f).coerceAtLeast(8f), 15f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawLine(
                            color = Color(0xCCFFF19B),
                            start = Offset(px + 8f, groundY + 3f),
                            end = Offset(px + tw - 10f, groundY + 3f),
                            strokeWidth = 2f
                        )
                    } else {
                        drawOval(
                            color = Color(0xCCFCE38A),
                            topLeft = Offset(px - 2f, groundY - 3f),
                            size = Size(tw * 0.92f, 12f)
                        )
                    }
                    // Tiny turquoise palace tile sparkle every 4 tiles
                    if (abs(i) % 4 == 2 && wx > startX + 0.8f && wx < endX - 0.8f) {
                        drawCircle(
                            color = Color(0xBB26C6DA),
                            radius = 3.5f,
                            center = Offset(px + tw * 0.5f, groundY + 11f)
                        )
                    }
                    // Ornate golden desert bollard with glowing emerald Damyan serpent-orb lamp every 6 tiles
                    if (abs(i) % 6 == 3 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val lx = px + tw * 0.5f
                        val lH = ppm * 0.56f
                        drawRoundRect(
                            color = Color(0xDDD49A2A),
                            topLeft = Offset(lx - 6f, groundY - lH),
                            size = Size(12f, lH),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xAA00E676), Color.Transparent),
                                center = Offset(lx, groundY - lH - 5f),
                                radius = 15f
                            ),
                            radius = 15f,
                            center = Offset(lx, groundY - lH - 5f)
                        )
                        drawCircle(color = Color(0xFFB9F6CA), radius = 4f, center = Offset(lx, groundY - lH - 5f))
                    }
                }
            }
            STAGE_ID_RISE_KIRMADA -> {
                // Stage 10 "Chhota Bheem aur Krishna Rise of Kirmada": Red-sunset lit Dholakpur Village dirt path, dusk grass, wooden fence & glowing torches!
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFD68652), Color(0xFFA6522C), Color(0xFF682D16)),
                        startY = groundY - 2f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 2f),
                    size = Size(gw, 30f)
                )
                // Warm crimson-amber sunset rimmed grass border along back of Dholakpur dirt path
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFD4882E), Color(0xFF70581D), Color(0xFF362E11)),
                        startY = groundY - 6f,
                        endY = groundY + 9f
                    ),
                    topLeft = Offset(sx, groundY - 6f),
                    size = Size(gw, 15f)
                )
                // Fiery sunset rim highlight line
                drawLine(
                    color = Color(0xCCFFAB70),
                    start = Offset(sx, groundY - 2f),
                    end = Offset(ex, groundY - 2f),
                    strokeWidth = 3f
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Sunset-lit dirt road pebbles & wagon rut highlight
                    drawOval(
                        color = if (i % 2 == 0) Color(0x77E89C68) else Color(0x667D381C),
                        topLeft = Offset(px + tw * 0.18f, groundY + 13f + (abs(i) % 2) * 5f),
                        size = Size(tw * 0.28f, 9f)
                    )
                    drawLine(
                        color = Color(0x55FFCC99),
                        start = Offset(px + 6f, groundY + 12f),
                        end = Offset(px + tw * 0.65f, groundY + 12f),
                        strokeWidth = 2f
                    )
                    // Dusk grass tufts & orange-red marigold flowers
                    if (abs(i) % 2 == 0) {
                        drawCircle(
                            color = Color(0xFF966E24),
                            radius = 5.5f,
                            center = Offset(px + tw * 0.65f, groundY - 5f)
                        )
                    }
                    if (abs(i) % 3 == 1 && wx > startX + 0.8f && wx < endX - 0.8f) {
                        drawCircle(
                            color = if (abs(i) % 2 == 0) Color(0xFFFF7043) else Color(0xFFFFCA28),
                            radius = 3.5f,
                            center = Offset(px + tw * 0.34f, groundY - 6f)
                        )
                    }
                    // Dholakpur wooden fence post with glowing amber sunset torch every 5 tiles
                    if (abs(i) % 5 == 2 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val fx = px + tw * 0.5f
                        val fH = ppm * 0.50f
                        drawRoundRect(
                            color = Color(0xEE5C2812),
                            topLeft = Offset(fx - 5.5f, groundY - fH),
                            size = Size(11f, fH),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        val flicker = 0.88f + 0.14f * sin(worldTime * 9f + i)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xAAFF7043), Color.Transparent),
                                center = Offset(fx, groundY - fH - 5f),
                                radius = 18f * flicker
                            ),
                            radius = 18f * flicker,
                            center = Offset(fx, groundY - fH - 5f)
                        )
                        drawCircle(color = Color(0xFFFFF176), radius = 4f * flicker, center = Offset(fx, groundY - fH - 5f))
                    }
                }
            }
            else -> {
                // Dholakpur Village (Stage 1 & Stage 3): warm sunlit dirt lane bordered by lush green grass, pebbles & wooden fence!
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFE6BA7A), Color(0xFFC48C4F), Color(0xFF915D2E)),
                        startY = groundY - 2f,
                        endY = groundY + 28f
                    ),
                    topLeft = Offset(sx, groundY - 2f),
                    size = Size(gw, 30f)
                )
                // Bright sunlit lush village grass edge along top back of the dirt lane
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF9BE640), Color(0xFF56A822), Color(0xFF337514)),
                        startY = groundY - 6f,
                        endY = groundY + 9f
                    ),
                    topLeft = Offset(sx, groundY - 6f),
                    size = Size(gw, 15f)
                )
                for (i in firstTile..lastTile) {
                    val wx = i * tileStep
                    val px = worldToScreen(wx, 0f).x
                    val tw = tileStep * ppm
                    // Sunlit village stepping pebbles & wagon rut highlight along the Dholakpur dirt road
                    drawOval(
                        color = if (i % 2 == 0) Color(0x77D9B282) else Color(0x66A87542),
                        topLeft = Offset(px + tw * 0.18f, groundY + 13f + (abs(i) % 2) * 5f),
                        size = Size(tw * 0.28f, 9f)
                    )
                    drawLine(
                        color = Color(0x44FFF0CC),
                        start = Offset(px + 6f, groundY + 12f),
                        end = Offset(px + tw * 0.65f, groundY + 12f),
                        strokeWidth = 2f
                    )
                    // Small cheerful green grass tufts & wildflowers along the village edge
                    if (abs(i) % 2 == 0) {
                        drawCircle(
                            color = Color(0xFF8EDB39),
                            radius = 5.5f,
                            center = Offset(px + tw * 0.65f, groundY - 5f)
                        )
                    }
                    if (abs(i) % 3 == 1 && wx > startX + 0.8f && wx < endX - 0.8f) {
                        drawCircle(
                            color = if (abs(i) % 2 == 0) Color(0xFFFFEE58) else Color(0xFFFF80AB),
                            radius = 3.5f,
                            center = Offset(px + tw * 0.34f, groundY - 6f)
                        )
                    }
                    // Rustic wooden Dholakpur fence post every 5 tiles
                    if (abs(i) % 5 == 2 && wx > startX + 1.0f && wx < endX - 1.0f) {
                        val fx = px + tw * 0.5f
                        val fH = ppm * 0.42f
                        drawRoundRect(
                            color = Color(0xCC6D4C2D),
                            topLeft = Offset(fx - 4f, groundY - fH),
                            size = Size(8f, fH),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }

    private fun DrawScope.drawSpinningCoin(
        center: Offset,
        radius: Float,
        phase: Float,
        alpha: Float
    ) {
        val flip = abs(cos(phase)).coerceAtLeast(0.18f)
        val rx = radius * flip
        val ry = radius
        // Soft golden halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFE042).copy(alpha = 0.45f * alpha), Color.Transparent),
                center = center,
                radius = radius * 1.85f
            ),
            radius = radius * 1.85f,
            center = center
        )
        // Outer metallic amber-gold rim matching mockup design
        drawOval(
            color = Color(0xFF944C00).copy(alpha = alpha),
            topLeft = Offset(center.x - rx - 2f, center.y - ry - 1.2f),
            size = Size((rx + 2f) * 2f, (ry + 1.2f) * 2f)
        )
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFDE4A), Color(0xFFE08500), Color(0xFFA65400))
            ),
            topLeft = Offset(center.x - rx - 1.2f, center.y - ry - 1.2f),
            size = Size((rx + 1.2f) * 2f, (ry + 1.2f) * 2f),
            alpha = alpha
        )
        // Bright sunny yellow-gold inner coin face
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFA9C), Color(0xFFFFD000), Color(0xFFFF9500)),
                center = Offset(center.x - rx * 0.25f, center.y - ry * 0.28f),
                radius = radius * 1.2f
            ),
            topLeft = Offset(center.x - rx * 0.80f, center.y - ry * 0.80f),
            size = Size(rx * 1.60f, ry * 1.60f),
            alpha = alpha
        )
        // Inner embossed ring & bold '$' sign + gleaming 4-point star glint
        if (flip > 0.30f) {
            drawOval(
                color = Color(0x99B85C00).copy(alpha = alpha),
                topLeft = Offset(center.x - rx * 0.68f, center.y - ry * 0.68f),
                size = Size(rx * 1.36f, ry * 1.36f),
                style = Stroke(width = 1.8f)
            )
            // Glossy top-left highlight arc
            drawArc(
                color = Color(0xAAFFFFFF).copy(alpha = alpha),
                startAngle = 200f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(center.x - rx * 0.66f, center.y - ry * 0.66f),
                size = Size(rx * 1.32f, ry * 1.32f),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
            // Embossed '$' sign scaled horizontally with spin flip
            val cCanvas = drawContext.canvas.nativeCanvas
            cCanvas.save()
            cCanvas.translate(center.x, center.y)
            cCanvas.scale(flip.coerceIn(0.35f, 1f), 1f)
            calloutPaint.textSize = (radius * 1.22f).coerceAtLeast(10f)
            calloutPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val fm = calloutPaint.fontMetrics
            val base = -(fm.ascent + fm.descent) * 0.5f
            calloutPaint.style = Paint.Style.FILL
            calloutPaint.color = android.graphics.Color.argb((alpha * 225).toInt(), 150, 74, 0)
            cCanvas.drawText("$", 0f, base + radius * 0.08f, calloutPaint)
            calloutPaint.color = android.graphics.Color.argb((alpha * 255).toInt(), 255, 246, 138)
            cCanvas.drawText("$", 0f, base, calloutPaint)
            calloutPaint.style = Paint.Style.STROKE
            calloutPaint.strokeWidth = 1.4f
            calloutPaint.color = android.graphics.Color.argb((alpha * 195).toInt(), 172, 86, 0)
            cCanvas.drawText("$", 0f, base, calloutPaint)
            cCanvas.restore()
            calloutPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)

            // 4-point sparkling star glint on rim
            val sx = center.x + rx * 0.58f
            val sy = center.y + ry * 0.44f
            val sr = radius * 0.34f * (0.75f + 0.25f * sin(phase * 2.5f))
            val star = Path().apply {
                moveTo(sx, sy - sr)
                quadraticTo(sx + sr * 0.16f, sy - sr * 0.16f, sx + sr, sy)
                quadraticTo(sx + sr * 0.16f, sy + sr * 0.16f, sx, sy + sr)
                quadraticTo(sx - sr * 0.16f, sy + sr * 0.16f, sx - sr, sy)
                quadraticTo(sx - sr * 0.16f, sy - sr * 0.16f, sx, sy - sr)
                close()
            }
            drawPath(star, color = Color.White.copy(alpha = alpha))
        }
    }

    private fun DrawScope.drawMotichoorLaddoo(
        center: Offset,
        radius: Float,
        time: Float,
        alpha: Float
    ) {
        val pulse = 0.9f + 0.14f * sin(time * 5.2f)
        // Warm green-gold healing aura (signals +10 HP!)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x777BFF9B).copy(alpha = 0.55f * alpha), Color(0x44FFB703), Color.Transparent),
                center = center,
                radius = radius * 2.1f * pulse
            ),
            radius = radius * 2.1f * pulse,
            center = center
        )
        // Spherical orange-gold Motichoor Laddoo body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFCA3A), Color(0xFFFF7F11), Color(0xFFC44200)),
                center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
                radius = radius * 1.4f
            ),
            radius = radius,
            center = center,
            alpha = alpha
        )
        // Grainy boondi texture bumps for realistic Indian Laddoo look!
        val dots = listOf(
            Offset(-0.42f, -0.15f), Offset(0.18f, -0.45f), Offset(0.45f, -0.05f),
            Offset(-0.22f, 0.38f), Offset(0.28f, 0.42f), Offset(0.02f, 0.08f),
            Offset(-0.46f, 0.26f), Offset(0.40f, -0.35f)
        )
        for (d in dots) {
            drawCircle(
                color = Color(0xCCFFE082).copy(alpha = alpha * 0.72f),
                radius = radius * 0.17f,
                center = Offset(center.x + d.x * radius, center.y + d.y * radius)
            )
        }
        // Tiny green pistachio fleck + bright glossy sheen
        drawCircle(
            color = Color(0xFF3E9C35).copy(alpha = alpha),
            radius = radius * 0.13f,
            center = Offset(center.x + radius * 0.14f, center.y - radius * 0.38f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f * alpha),
            radius = radius * 0.2f,
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f)
        )
    }

    private fun DrawScope.drawFinishGate(
        gateX: Float,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float,
        t: Float,
        unlocked: Boolean
    ) {
        val base = worldToScreen(gateX, 0f)
        val gateW = ppm * 1.9f
        val gateH = ppm * 3.1f
        val portalCol = if (unlocked) Color(0xFFFFD84D) else Color(0xFFFF5E42)
        val pulse = 0.75f + 0.25f * sin(t * 4.5f)
        // Radiant beam inside archway
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, portalCol.copy(alpha = 0.52f * pulse), portalCol.copy(alpha = 0.28f))
            ),
            topLeft = Offset(base.x - gateW * 0.38f, base.y - gateH * 0.92f),
            size = Size(gateW * 0.76f, gateH * 0.92f)
        )
        // Golden temple pillars
        for (side in listOf(-1f, 1f)) {
            val px = base.x + side * gateW * 0.44f - 10f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF6B3E16), Color(0xFFD69A28), Color(0xFF4F2B0D)),
                    startX = px, endX = px + 20f
                ),
                topLeft = Offset(px, base.y - gateH),
                size = Size(20f, gateH),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        // Ornate curved temple top lintel
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF2A8), Color(0xFFE09119), Color(0xFF6B3E16)),
                startY = base.y - gateH - 22f, endY = base.y - gateH + 10f
            ),
            topLeft = Offset(base.x - gateW * 0.6f, base.y - gateH - 20f),
            size = Size(gateW * 1.2f, 28f),
            cornerRadius = CornerRadius(10f, 10f)
        )
    }

    private data class CharacterMotionPose(
        val rotDeg: Float = 0f,
        val scaleX: Float = 1f,
        val scaleY: Float = 1f,
        val offX: Float = 0f,
        val offY: Float = 0f,
        val fallT: Float = 0f,
        val showGhosts: Boolean = false,
        val ghostCount: Int = 1,
        val showDust: Boolean = false
    )

    private fun computeCharacterMotion(
        move: MoveId,
        moveTime: Float,
        moveDuration: Float,
        facing: Float,
        vy: Float,
        isRunning: Boolean,
        stridePhase: Float,
        bodyScale: Float,
        blockImpactTimer: Float,
        landSquashTimer: Float,
        isKoDown: Boolean,
        koFallProgress: Float,
        koHasBounced: Boolean,
        ppm: Float,
        worldTime: Float
    ): CharacterMotionPose {
        var rotDeg = 0f
        var scaleX = 1f
        var scaleY = 1f
        var offX = 0f
        var offY = 0f
        var fallT = 0f
        var showGhosts = false
        var ghostCount = 1
        var showDust = false

        val isKick = move == MoveId.KICK_1 || move == MoveId.KICK_2 || move == MoveId.SWEEP || move == MoveId.FLYING_KICK

        when {
            isKoDown -> {
                val p = koFallProgress.coerceIn(0f, 1f)
                val eased = 1f - (1f - p) * (1f - p) * (1f - p)
                val wob = if (koHasBounced) {
                    sin((p - 0.55f).coerceAtLeast(0f) * 14f * PI).toFloat() * 7f * exp(-(p - 0.55f).coerceAtLeast(0f) * 6f)
                } else 0f
                rotDeg = -facing * (18f + 72f * eased + wob).coerceIn(0f, 98f)
                fallT = eased
            }
            move == MoveId.WALK_FWD -> {
                val cycle = sin(stridePhase)
                val step = abs(cycle)
                if (isRunning) {
                    rotDeg = facing * (11.5f + cycle * 2.8f)
                    offY = -step * 0.145f * ppm * bodyScale
                    scaleY = 0.96f + step * 0.08f
                    scaleX = 1.03f - step * 0.04f
                    showDust = step < 0.2f
                } else {
                    rotDeg = facing * (5.5f + cycle * 1.6f)
                    offY = -step * 0.08f * ppm * bodyScale
                    scaleY = 0.98f + step * 0.04f
                }
            }
            move == MoveId.CROUCH -> {
                scaleY = 0.66f
                scaleX = 1.18f
                rotDeg = facing * 8f
            }
            move == MoveId.BLOCK -> {
                val r = (blockImpactTimer / 0.28f).coerceIn(0f, 1f)
                val vib = if (r > 0f) sin(worldTime * 75f) * 0.03f * ppm * r else 0f
                rotDeg = -facing * (9.5f + 7f * r)
                offX = -facing * 0.09f * ppm * r + vib
                scaleY = 0.91f + 0.04f * r
                scaleX = 1.05f - 0.04f * r
            }
            move == MoveId.FLIP_FWD -> {
                rotDeg = facing * ((moveTime / 0.48f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.86f
                scaleX = 0.94f
                showGhosts = true
                ghostCount = 2
            }
            move == MoveId.ROLL_FWD -> {
                rotDeg = facing * ((moveTime / 0.34f).coerceIn(0f, 1f) * 360f)
                scaleY = 0.72f
                scaleX = 0.96f
                showGhosts = true
                ghostCount = 2
            }
            move == MoveId.JUMP -> {
                val rising = vy > 0.5f
                rotDeg = facing * (vy * -1.8f).coerceIn(-16f, 16f)
                scaleY = if (rising) 1.11f else 0.96f
                scaleX = if (rising) 0.92f else 1.05f
            }
            move == MoveId.HIT_STUN_HIGH -> {
                val jolt = sin(worldTime * 68f) * 0.03f * ppm
                rotDeg = -facing * 19f
                offX = -facing * 0.13f * ppm + jolt
                scaleX = 0.94f
            }
            move == MoveId.VICTORY -> {
                val b = abs(sin(worldTime * 5f))
                offY = -b * 0.12f * ppm * bodyScale
                scaleY = 1.03f + b * 0.05f
            }
            move.isAttack -> {
                val p = (moveTime / moveDuration.coerceAtLeast(0.08f)).coerceIn(0f, 1f)
                if (p < 0.22f) {
                    val wp = p / 0.22f
                    offX = -facing * 0.11f * ppm * wp
                    rotDeg = -facing * 8f * wp
                    scaleX = 1f - 0.06f * wp
                    scaleY = 1f - 0.05f * wp
                } else {
                    val burst = (1f - ((p - 0.22f) / 0.78f)).coerceIn(0f, 1f)
                    offX = facing * 0.26f * ppm * bodyScale * burst
                    scaleX = 1.09f
                    scaleY = if (move == MoveId.SWEEP) 0.74f else 0.96f
                    rotDeg = when (move) {
                        MoveId.UPPERCUT -> -facing * 14f * burst
                        MoveId.SWEEP -> facing * 15f
                        MoveId.FLYING_KICK -> facing * 19f
                        else -> if (isKick) -facing * 11f * burst else facing * 9f * burst
                    }
                    if (isKick && move != MoveId.SWEEP) offY = -0.14f * ppm * bodyScale * burst
                    if (move == MoveId.UPPERCUT) offY = -0.17f * ppm * bodyScale * burst
                    showGhosts = true
                    ghostCount = if (move == MoveId.SHADOW_DASH) 3 else 1
                }
            }
            else -> {
                val br = sin(worldTime * 4f)
                scaleY = 1f + br * 0.025f
                scaleX = 1f - br * 0.012f
            }
        }

        if (landSquashTimer > 0f && !isKoDown) {
            val sq = (landSquashTimer / 0.16f).coerceIn(0f, 1f)
            scaleY *= 1f - 0.15f * sq
            scaleX *= 1f + 0.12f * sq
        }

        return CharacterMotionPose(rotDeg, scaleX, scaleY, offX, offY, fallT, showGhosts, ghostCount, showDust)
    }

    private fun DrawScope.drawBheem(
        engine: AdventureEngine,
        bmp: ImageBitmap,
        isStance: Boolean,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float
    ) {
        val hero = engine.selectedHero
        val bodyScale = hero.bodyScale
        val baseH = (2.15f * ppm * bodyScale).coerceAtLeast(36f)
        val drawH = if (isStance) baseH / hero.stanceBodyFraction.coerceIn(0.55f, 1.2f) else baseH
        val aspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
        val drawW = drawH * aspect
        val foot = worldToScreen(engine.px, engine.py)
        val groundFoot = worldToScreen(engine.px, 0f)

        // Contact shadow
        val shScale = (1f - engine.py * 0.2f).coerceIn(0.28f, 1f)
        val sw = (if (engine.pIsKoDown) 2.2f else 1.45f) * ppm * shScale * bodyScale
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA0C0A06), Color.Transparent),
                center = Offset(foot.x, groundFoot.y),
                radius = sw * 0.5f
            ),
            topLeft = Offset(foot.x - sw * 0.5f, groundFoot.y - 8f),
            size = Size(sw, 16f)
        )

        val motion = computeCharacterMotion(
            move = engine.pMove,
            moveTime = engine.pMoveTime,
            moveDuration = engine.pMoveDuration,
            facing = engine.pFacing,
            vy = engine.pvy,
            isRunning = engine.pMove == MoveId.WALK_FWD,
            stridePhase = engine.worldTime * 14.5f,
            bodyScale = bodyScale,
            blockImpactTimer = engine.pBlockImpactTimer,
            landSquashTimer = engine.pLandSquashTimer,
            isKoDown = engine.pIsKoDown,
            koFallProgress = engine.pKoFallProgress,
            koHasBounced = engine.pKoHasBounced,
            ppm = ppm,
            worldTime = engine.worldTime
        )
        val isKick = engine.pMove == MoveId.KICK_1 || engine.pMove == MoveId.KICK_2 ||
            engine.pMove == MoveId.SWEEP || engine.pMove == MoveId.FLYING_KICK
        val showAtkFx = engine.pMove.isAttack && engine.pMoveTime >= engine.pMoveDuration * 0.16f && engine.pMoveTime <= engine.pMoveDuration * 0.72f

        val flip = if (hero.spriteFacesRight) {
            if (engine.pFacing >= 0f) 1f else -1f
        } else {
            if (engine.pFacing >= 0f) -1f else 1f
        }
        val pivot = Offset(foot.x + motion.offX, foot.y + motion.offY)
        val drawTopY = (pivot.y - drawH * 0.5f) + ((pivot.y - baseH * 0.15f) - (pivot.y - drawH * 0.5f)) * motion.fallT

        // Golden Laddoo Heal Glow!
        if (engine.pHealGlowTimer > 0f) {
            val hpAlpha = (engine.pHealGlowTimer / 0.75f).coerceIn(0f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x887BFF9B).copy(alpha = hpAlpha * 0.75f), Color.Transparent),
                    center = Offset(pivot.x, drawTopY),
                    radius = baseH * 0.72f
                ),
                radius = baseH * 0.72f,
                center = Offset(pivot.x, drawTopY)
            )
        }

        // Block Counter Ready pulsing gold ring
        if (engine.pBlockCounterTimer > 0f && !engine.pIsKoDown) {
            val cp = (engine.pBlockCounterTimer / 0.72f).coerceIn(0f, 1f)
            drawCircle(
                color = Color(0xFFFFE066).copy(alpha = cp * 0.8f),
                radius = baseH * 0.5f,
                center = Offset(pivot.x, drawTopY),
                style = Stroke(width = 4.5f)
            )
        }

        val isSpin = engine.pMove == MoveId.FLIP_FWD || engine.pMove == MoveId.ROLL_FWD
        val rotPivot = if (isSpin) Offset.Zero else Offset(0f, drawH * 0.5f * (1f - motion.fallT))

        // Speed afterimages behind dash, double-jump flip & explosive strikes!
        if (motion.showGhosts && !engine.pIsKoDown) {
            for (g in 1..motion.ghostCount) {
                withTransform({
                    translate(left = pivot.x - engine.pFacing * g * 0.24f * ppm * bodyScale, top = drawTopY)
                    rotate(degrees = motion.rotDeg, pivot = rotPivot)
                    scale(scaleX = flip * motion.scaleX, scaleY = motion.scaleY, pivot = Offset(0f, drawH * 0.5f))
                }) {
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                        dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                        alpha = (if (engine.pMove == MoveId.SHADOW_DASH) 0.36f else 0.24f) / g
                    )
                }
            }
        }

        val colorFilter: ColorFilter? = when {
            engine.pFlashTimer > 0f -> ColorFilter.tint(Color(0x99FFE6CC), BlendMode.SrcAtop)
            engine.pIsKoDown -> ColorFilter.tint(Color(0x36140E0C), BlendMode.SrcAtop)
            else -> null
        }

        val useHeroLegs = !engine.pIsKoDown && (engine.pMove == MoveId.WALK_FWD || engine.pMove == MoveId.JUMP)
        val useArticulatedHeroAttack = !engine.pIsKoDown && engine.pMove.isAttack && isStance
        withTransform({
            translate(left = pivot.x, top = drawTopY)
            rotate(degrees = motion.rotDeg, pivot = rotPivot)
            scale(scaleX = flip * motion.scaleX, scaleY = motion.scaleY, pivot = Offset(0f, drawH * 0.5f))
        }) {
            when {
                useHeroLegs -> drawArticulatedLegsSprite(
                    bmp = bmp,
                    rig = SpriteRigCatalog.forSpriteRes(hero.stanceSpriteRes),
                    drawW = drawW,
                    drawH = drawH,
                    stridePhase = engine.worldTime * 14.5f,
                    strideIntensity = 1.0f,
                    isJumping = engine.pMove == MoveId.JUMP,
                    jumpVy = engine.pvy,
                    facesRightNaturally = hero.spriteFacesRight,
                    colorFilter = colorFilter
                )
                useArticulatedHeroAttack -> drawArticulatedAttackSprite(
                    bmp = bmp,
                    rig = SpriteRigCatalog.forSpriteRes(hero.stanceSpriteRes),
                    drawW = drawW,
                    drawH = drawH,
                    attackProgress = (engine.pMoveTime / engine.pMoveDuration.coerceAtLeast(0.08f)).coerceIn(0f, 1f),
                    isKick = isKick,
                    isSweep = engine.pMove == MoveId.SWEEP,
                    isUppercut = engine.pMove == MoveId.UPPERCUT,
                    isSpear = hero.defaultWeapon == com.example.game.model.WeaponType.BO_STAFF || engine.pMove == MoveId.HEAVY_SLASH,
                    isAlternateCombo = engine.pMove == MoveId.PUNCH_2 || engine.pMove == MoveId.PUNCH_3 || engine.pMove == MoveId.KICK_2,
                    facesRightNaturally = hero.spriteFacesRight,
                    colorFilter = colorFilter
                )
                else -> drawImage(
                    image = bmp,
                    dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    colorFilter = colorFilter
                )
            }
        }

        // Subtle running dust puff
        if (motion.showDust) {
            drawCircle(
                color = Color(0x66E3D3B3),
                radius = 0.14f * ppm * bodyScale,
                center = Offset(foot.x - engine.pFacing * 0.24f * ppm, foot.y - 4f)
            )
        }

        // Punch/Kick slash arc
        if (showAtkFx) {
            val arcCol = if (isKick) Color(0xFFFF8822) else Color(0xFFFFD84D)
            val arcR = baseH * 0.48f
            val arcCx = pivot.x + engine.pFacing * baseH * 0.28f
            val arcCy = pivot.y - baseH * 0.52f
            drawArc(
                color = arcCol.copy(alpha = 0.84f),
                startAngle = if (engine.pFacing > 0f) -60f else 120f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(arcCx - arcR, arcCy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 11f, cap = StrokeCap.Round)
            )
        }

        // Curved energy Block Shield!
        if (engine.pMove == MoveId.BLOCK || engine.pBlockImpactTimer > 0f) {
            drawBlockShield(pivot, engine.pFacing, baseH, engine.pBlockImpactTimer)
        }
    }

    private fun DrawScope.drawBlockShield(pivot: Offset, facing: Float, baseH: Float, impactTimer: Float) {
        val impact = (impactTimer / 0.28f).coerceIn(0f, 1f)
        val shR = baseH * (0.50f + impact * 0.14f)
        val shCx = pivot.x + facing * baseH * 0.22f
        val shCy = pivot.y - baseH * 0.50f
        val sAng = if (facing > 0f) -68f else 112f
        drawArc(
            color = (if (impact > 0.1f) Color(0xFFFFF5B3) else Color(0xFF8BE9FD)).copy(alpha = 0.52f + impact * 0.42f),
            startAngle = sAng, sweepAngle = 136f, useCenter = false,
            topLeft = Offset(shCx - shR, shCy - shR), size = Size(shR * 2f, shR * 2f),
            style = Stroke(width = 9f + impact * 9f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.85f),
            startAngle = sAng + 8f, sweepAngle = 120f, useCenter = false,
            topLeft = Offset(shCx - shR, shCy - shR), size = Size(shR * 2f, shR * 2f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
    }

    private fun DrawScope.drawEnemyFighter(
        e: AdventureEnemy,
        bmp: ImageBitmap,
        isStance: Boolean,
        t: Float,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float
    ) {
        val baseH = (2.15f * ppm * e.bodyScale).coerceAtLeast(46f)
        val drawH = if (isStance || e.isKoDown) baseH / e.stanceBodyFraction.coerceIn(0.6f, 1.1f) else baseH
        val aspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
        val drawW = drawH * aspect
        val foot = worldToScreen(e.x, e.y)
        val groundFoot = worldToScreen(e.x, 0f)

        // Contact shadow follows jump height
        val shScale = (1f - e.y * 0.18f).coerceIn(0.28f, 1f)
        val sw = (if (e.isKoDown) 2.25f else 1.45f) * ppm * e.bodyScale * shScale
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA0C0A06), Color.Transparent),
                center = Offset(foot.x, groundFoot.y), radius = sw * 0.5f
            ),
            topLeft = Offset(foot.x - sw * 0.5f, groundFoot.y - 8f),
            size = Size(sw, 16f)
        )

        val motion = computeCharacterMotion(
            move = e.move,
            moveTime = e.moveTime,
            moveDuration = 0.66f,
            facing = e.facing,
            vy = e.vy,
            isRunning = e.isRunning,
            stridePhase = e.stridePhase + e.id,
            bodyScale = e.bodyScale,
            blockImpactTimer = e.blockImpactTimer,
            landSquashTimer = e.landSquashTimer,
            isKoDown = e.isKoDown,
            koFallProgress = e.koFallProgress,
            koHasBounced = e.koHasBounced,
            ppm = ppm,
            worldTime = t + e.id
        )

        // Mystic purple aura for Kirmada (Soul) OR golden skull-axe aura for Kirmada (+ transform burst)!
        val isWingedVampire = e.enemyKind == EnemyKind.KIRMADA_VAMPIRE && !e.isKoDown
        val hoverOffsetY = if (isWingedVampire) -(0.22f + 0.14f * sin(t * 4.2f)) * ppm else 0f
        val flapScaleX = if (isWingedVampire) 1f + 0.045f * sin(t * 4.2f) else 1f
        val flapScaleY = if (isWingedVampire) 1f - 0.025f * sin(t * 4.2f) else 1f
        val pivot = Offset(foot.x + motion.offX, foot.y + motion.offY + hoverOffsetY)
        val drawTopY = (pivot.y - drawH * 0.5f) + ((pivot.y - baseH * 0.15f) - (pivot.y - drawH * 0.5f)) * motion.fallT
        if (e.isBoss && !e.isKoDown) {
            val pulse = 0.85f + 0.15f * sin(t * 7f)
            val auraColors = when (e.enemyKind) {
                EnemyKind.KYTO -> listOf(Color(0x6676FF03), Color(0x33FF6D00), Color.Transparent)
                EnemyKind.KIRMADA_SOUL, EnemyKind.MAYANDRI -> listOf(Color(0x66CE42FF), Color(0x337B1FA2), Color.Transparent)
                EnemyKind.BLACK_PANTHER -> listOf(Color(0x779C27B0), Color(0x44FF1744), Color.Transparent)
                EnemyKind.KAIFU -> listOf(Color(0x66D32F2F), Color(0x33FFB300), Color.Transparent)
                EnemyKind.CHEF_LEOPARD, EnemyKind.LEOPARD -> listOf(Color(0x6690CAF9), Color(0x33FFCA28), Color.Transparent)
                EnemyKind.AGNAMAAN -> listOf(Color(0x70D50000), Color(0x38880E4F), Color.Transparent)
                EnemyKind.BAD_WITCH -> listOf(Color(0x70C2185B), Color(0x38FFD54F), Color.Transparent)
                EnemyKind.MAKKHICHOOS -> listOf(Color(0x665C6BC0), Color(0x3390CAF9), Color.Transparent)
                EnemyKind.ICE_DEVIL -> listOf(Color(0x70FF6D00), Color(0x384FC3F7), Color.Transparent)
                EnemyKind.SKANDI -> listOf(Color(0x70E53935), Color(0x3826C6DA), Color.Transparent)
                EnemyKind.KAAL_SAINIK -> listOf(Color(0x6626C6DA), Color(0x331B5E20), Color.Transparent)
                EnemyKind.DAMYAN -> listOf(Color(0x7500E676), Color(0x3DFFD54F), Color.Transparent)
                EnemyKind.VAMBIRE_GHOST -> listOf(Color(0x75FF5722), Color(0x3DFFD54F), Color.Transparent)
                EnemyKind.KIRMADA_VAMPIRE -> listOf(Color(0x80FF1744), Color(0x42FFD54F), Color.Transparent)
                else -> listOf(Color(0x55FFEA00), Color(0x28FF5E00), Color.Transparent)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = auraColors,
                    center = Offset(pivot.x, drawTopY),
                    radius = baseH * 0.72f * pulse
                ),
                radius = baseH * 0.72f * pulse,
                center = Offset(pivot.x, drawTopY)
            )
            if (e.transformAnimTimer > 0f) {
                val tr = (e.transformAnimTimer / 0.70f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFFD54FFF).copy(alpha = tr * 0.85f),
                    radius = baseH * (0.45f + (1f - tr) * 0.65f),
                    center = Offset(pivot.x, drawTopY),
                    style = Stroke(width = 8f * tr + 2f)
                )
            }
        }

        // Kirmada & Daanav sprites naturally face LEFT (-1), so flip horizontally when facing RIGHT (+1)
        val flip = if (e.facing >= 0f) -1f else 1f
        val isSpin = e.move == MoveId.FLIP_FWD || e.move == MoveId.ROLL_FWD
        val rotPivot = if (isSpin) Offset.Zero else Offset(0f, drawH * 0.5f * (1f - motion.fallT))

        // Speed ghosts for Boss dashes, leaps & enemy swings!
        if (motion.showGhosts && !e.isKoDown) {
            for (g in 1..motion.ghostCount) {
                withTransform({
                    translate(left = pivot.x - e.facing * g * 0.24f * ppm * e.bodyScale, top = drawTopY)
                    rotate(degrees = motion.rotDeg, pivot = rotPivot)
                    scale(scaleX = flip * motion.scaleX, scaleY = motion.scaleY, pivot = Offset(0f, drawH * 0.5f))
                }) {
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                        dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                        alpha = 0.22f / g
                    )
                }
            }
        }

        val colorFilter: ColorFilter? = when {
            e.flashTimer > 0f -> ColorFilter.tint(Color(0x99FFE6CC), BlendMode.SrcAtop)
            e.isKoDown -> ColorFilter.tint(Color(0x36140E0C), BlendMode.SrcAtop)
            else -> null
        }

        val enemyRig = when (e.enemyKind) {
            EnemyKind.KIRMADA_SOUL -> SpriteRigCatalog.KIRMADA_SOUL
            EnemyKind.KIRMADA -> SpriteRigCatalog.KIRMADA
            EnemyKind.MAYANDRI -> SpriteRigCatalog.MAYANDRI
            EnemyKind.BLACK_PANTHER -> SpriteRigCatalog.BLACK_PANTHER
            EnemyKind.KAIFU_SOLDIER -> SpriteRigCatalog.KAIFU_SOLDIER
            EnemyKind.MASKED_SOLDIER -> SpriteRigCatalog.MASKED_SOLDIER
            EnemyKind.KAIFU -> SpriteRigCatalog.KAIFU
            EnemyKind.LEOPARD -> SpriteRigCatalog.LEOPARD
            EnemyKind.CHEF_LEOPARD -> SpriteRigCatalog.CHEF_LEOPARD
            EnemyKind.AGNAMAAN -> SpriteRigCatalog.AGNAMAAN
            EnemyKind.MAKKHICHOOS -> SpriteRigCatalog.MAKKHICHOOS
            EnemyKind.BAD_WITCH -> SpriteRigCatalog.BAD_WITCH
            EnemyKind.ICE_DEVIL -> SpriteRigCatalog.ICE_DEVIL
            EnemyKind.KAAL_SAINIK -> SpriteRigCatalog.KAAL_SAINIK
            EnemyKind.SKANDI -> SpriteRigCatalog.SKANDI
            EnemyKind.DAMYAN -> SpriteRigCatalog.DAMYAN
            EnemyKind.VAMBIRE_GHOST -> SpriteRigCatalog.VAMBIRE_GHOST
            EnemyKind.KIRMADA_VAMPIRE -> SpriteRigCatalog.KIRMADA_VAMPIRE
            EnemyKind.ZOMBIE -> SpriteRigCatalog.ZOMBIE
            EnemyKind.ALIEN_BLUE, EnemyKind.ALIEN_RED -> SpriteRigCatalog.ALIEN_STOCKY
            EnemyKind.ALIEN_GREEN -> SpriteRigCatalog.ALIEN_SLENDER
            EnemyKind.KYTO -> SpriteRigCatalog.KYTO
            EnemyKind.PETRA_SOLDIER -> SpriteRigCatalog.PETRA_SOLDIER
            EnemyKind.BAZIR -> SpriteRigCatalog.BAZIR
            EnemyKind.KALA_HATH -> SpriteRigCatalog.KALA_HATH
            EnemyKind.DAANAV -> SpriteRigCatalog.DAANAV
        }
        // Damyan (coiled tail) & Kirmada (Vampire) (giant wings & curling tail) render whole so silhouettes stay unbroken
        val keepWholeSprite = e.enemyKind == EnemyKind.DAMYAN || e.enemyKind == EnemyKind.KIRMADA_VAMPIRE
        val useEnemyLegs = !e.isKoDown && !keepWholeSprite && (e.move == MoveId.WALK_FWD || e.move == MoveId.JUMP)
        val isEnemyKick = e.move == MoveId.KICK_1 || e.move == MoveId.KICK_2 || e.move == MoveId.SWEEP || e.move == MoveId.FLYING_KICK
        val useArticulatedEnemyAttack = !e.isKoDown && !keepWholeSprite && e.move.isAttack && isStance
        val enemyAtkEnd = if (e.isBoss) 0.34f else if (e.enemyKind.isAlien()) 0.58f else 0.66f
        withTransform({
            translate(left = pivot.x, top = drawTopY)
            rotate(degrees = motion.rotDeg, pivot = rotPivot)
            scale(scaleX = flip * motion.scaleX * flapScaleX, scaleY = motion.scaleY * flapScaleY, pivot = Offset(0f, drawH * 0.5f))
        }) {
            when {
                useEnemyLegs -> drawArticulatedLegsSprite(
                    bmp = bmp,
                    rig = enemyRig,
                    drawW = drawW,
                    drawH = drawH,
                    stridePhase = e.stridePhase + e.id,
                    strideIntensity = if (e.isRunning) 1.0f else 0.72f,
                    isJumping = e.move == MoveId.JUMP,
                    jumpVy = e.vy,
                    facesRightNaturally = false,
                    colorFilter = colorFilter
                )
                useArticulatedEnemyAttack -> drawArticulatedAttackSprite(
                    bmp = bmp,
                    rig = enemyRig,
                    drawW = drawW,
                    drawH = drawH,
                    attackProgress = (e.moveTime / enemyAtkEnd).coerceIn(0f, 1f),
                    isKick = isEnemyKick,
                    isSweep = e.move == MoveId.SWEEP,
                    isSpear = e.move == MoveId.HEAVY_SLASH,
                    isAlternateCombo = e.move == MoveId.KICK_2 || e.move == MoveId.PUNCH_2,
                    facesRightNaturally = false,
                    colorFilter = colorFilter
                )
                else -> drawImage(
                    image = bmp,
                    dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    colorFilter = colorFilter
                )
            }
        }

        // Running dust puff under chasing Daanavs / Boss
        if (motion.showDust) {
            drawCircle(
                color = Color(0x55E3D3B3),
                radius = 0.14f * ppm * e.bodyScale,
                center = Offset(foot.x - e.facing * 0.22f * ppm, foot.y - 4f)
            )
        }

        // Curved enemy Block Shield when Daanav or Boss braces to guard!
        if ((e.move == MoveId.BLOCK || e.blockImpactTimer > 0f) && !e.isKoDown) {
            drawBlockShield(pivot, e.facing, baseH, e.blockImpactTimer)
        }

        // Floating compact HP bar above living Daanavs (not bosses — bosses use top HUD bar!)
        if (!e.isKoDown && !e.isBoss && e.hp < e.maxHp) {
            val bw = ppm * 1.15f
            val bh = 9f
            val bx = pivot.x - bw * 0.5f
            val by = foot.y - baseH - 16f
            drawRoundRect(color = Color(0xCC180A06), topLeft = Offset(bx - 2f, by - 2f), size = Size(bw + 4f, bh + 4f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(color = Color(0xFFFFD800), topLeft = Offset(bx, by), size = Size(bw * (e.hp / e.maxHp).coerceIn(0f, 1f), bh), cornerRadius = CornerRadius(3f, 3f))
        }

        // Purple orb charge at Kirmada (Soul) hands, yellow laser charge at Kirmada skull-axe, or melee slash arc!
        if (e.move.isAttack && !e.isKoDown) {
            if (e.isBoss && e.enemyKind == EnemyKind.KYTO && e.moveTime in 0.08f..0.40f) {
                val tipX = pivot.x + e.facing * baseH * 0.38f
                val tipY = pivot.y - baseH * 0.64f
                val cp = if (e.moveTime < 0.20f) (e.moveTime / 0.20f).coerceIn(0f, 1f) else (1f - (e.moveTime - 0.20f) / 0.20f).coerceIn(0.2f, 1f)
                for (bOff in listOf(-0.08f, 0f, 0.08f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color(0xFF76FF03), Color(0x00FF6D00)),
                            center = Offset(tipX, tipY + baseH * bOff),
                            radius = baseH * 0.20f * cp
                        ),
                        radius = baseH * 0.20f * cp,
                        center = Offset(tipX, tipY + baseH * bOff)
                    )
                }
            } else if (e.isBoss && (e.enemyKind == EnemyKind.KIRMADA_SOUL || e.enemyKind == EnemyKind.MAYANDRI) && e.moveTime in 0.02f..0.28f) {
                val cp = (e.moveTime / 0.24f).coerceIn(0f, 1f)
                val tipX = pivot.x + e.facing * baseH * 0.56f
                val tipY = pivot.y - baseH * 0.54f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFE040FB), Color(0x006A1B9A)),
                        center = Offset(tipX, tipY),
                        radius = baseH * (0.14f + 0.24f * cp)
                    ),
                    radius = baseH * (0.14f + 0.24f * cp),
                    center = Offset(tipX, tipY)
                )
            } else if (e.isBoss && e.enemyKind == EnemyKind.DAMYAN && e.moveTime in 0.02f..0.28f) {
                // Emerald-green crystal staff charge flare before Damyan fires his green laser!
                val cp = (e.moveTime / 0.22f).coerceIn(0f, 1f)
                val tipX = pivot.x + e.facing * baseH * 0.30f
                val tipY = pivot.y - baseH * 0.818f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFF00E676), Color(0x0000B248)),
                        center = Offset(tipX, tipY),
                        radius = baseH * (0.15f + 0.26f * cp)
                    ),
                    radius = baseH * (0.15f + 0.26f * cp),
                    center = Offset(tipX, tipY)
                )
            } else if (e.isBoss && e.enemyKind == EnemyKind.KIRMADA && e.moveTime in 0.02f..0.28f) {
                val cp = (e.moveTime / 0.22f).coerceIn(0f, 1f)
                val tipX = pivot.x + e.facing * baseH * 0.85f
                val tipY = pivot.y - baseH * 0.777f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFFFEA00), Color(0x00FFAA00)),
                        center = Offset(tipX, tipY),
                        radius = baseH * (0.16f + 0.28f * cp)
                    ),
                    radius = baseH * (0.16f + 0.28f * cp),
                    center = Offset(tipX, tipY)
                )
            } else if (e.isBoss && e.enemyKind == EnemyKind.AGNAMAAN && e.moveTime in 0.06f..0.34f) {
                // Fierce triple glowing crimson-gold claw slash streaks from Agnamaan's paws!
                val alpha = (1f - (e.moveTime - 0.06f) / 0.28f).coerceIn(0.2f, 1f)
                val cx = pivot.x + e.facing * baseH * 0.44f
                val cy = pivot.y - baseH * 0.56f
                val dir = e.facing
                for (clawIdx in -1..1) {
                    val yShift = clawIdx * baseH * 0.12f
                    val startPt = Offset(cx - dir * baseH * 0.22f, cy - baseH * 0.20f + yShift)
                    val endPt = Offset(cx + dir * baseH * 0.28f, cy + baseH * 0.18f + yShift)
                    drawLine(
                        color = Color(0xFFFF1744).copy(alpha = alpha),
                        start = startPt,
                        end = endPt,
                        strokeWidth = 10f * alpha + 2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFEA8A).copy(alpha = alpha * 0.9f),
                        start = startPt,
                        end = endPt,
                        strokeWidth = 4f * alpha + 1f,
                        cap = StrokeCap.Round
                    )
                }
            } else if (e.isBoss && e.enemyKind == EnemyKind.ICE_DEVIL && e.moveTime in 0.06f..0.36f) {
                // Multi-weapon fiery molten-orange & gold slash arcs from Ice Devil's 6 blazing weapons!
                val alpha = (1f - (e.moveTime - 0.06f) / 0.30f).coerceIn(0.2f, 1f)
                val startAng = if (e.facing > 0f) -76f else 104f
                for (arcIdx in 0..2) {
                    val expand = arcIdx * baseH * 0.09f
                    val col = when (arcIdx) {
                        0 -> Color(0xFFFF3D00) // Fiery crimson-orange
                        1 -> Color(0xFFFFAB00) // Molten gold
                        else -> Color(0xFFFFF59D) // White-hot edge
                    }
                    drawArc(
                        color = col.copy(alpha = alpha),
                        startAngle = startAng + arcIdx * 10f,
                        sweepAngle = 148f - arcIdx * 18f,
                        useCenter = false,
                        topLeft = Offset(pivot.x - baseH * 0.62f - expand * 0.5f, pivot.y - baseH * 0.96f - expand * 0.35f),
                        size = Size(baseH * 1.24f + expand, baseH * 0.92f + expand * 0.6f),
                        style = Stroke(width = (13f - arcIdx * 3f) * alpha + 2f, cap = StrokeCap.Round)
                    )
                }
            } else if (e.isBoss && e.enemyKind == EnemyKind.KIRMADA_VAMPIRE && e.moveTime in 0.06f..0.36f) {
                // Triple crimson & golden-fire vampire wing-claw slash arcs!
                val alpha = (1f - (e.moveTime - 0.06f) / 0.30f).coerceIn(0.2f, 1f)
                val startAng = if (e.facing > 0f) -78f else 102f
                for (arcIdx in 0..2) {
                    val expand = arcIdx * baseH * 0.095f
                    val col = when (arcIdx) {
                        0 -> Color(0xFFFF1744) // Deep crimson blood flare
                        1 -> Color(0xFFFF9100) // Sunset fire-orange edge
                        else -> Color(0xFFFFF59D) // White-gold highlight
                    }
                    drawArc(
                        color = col.copy(alpha = alpha),
                        startAngle = startAng + arcIdx * 9f,
                        sweepAngle = 152f - arcIdx * 16f,
                        useCenter = false,
                        topLeft = Offset(pivot.x - baseH * 0.66f - expand * 0.5f, pivot.y - baseH * 0.98f - expand * 0.35f),
                        size = Size(baseH * 1.32f + expand, baseH * 0.94f + expand * 0.6f),
                        style = Stroke(width = (14f - arcIdx * 3f) * alpha + 2f, cap = StrokeCap.Round)
                    )
                }
            } else if (e.isBoss && (e.enemyKind == EnemyKind.BLACK_PANTHER || e.enemyKind == EnemyKind.KALA_HATH || e.enemyKind == EnemyKind.KAIFU || e.enemyKind == EnemyKind.MASKED_SOLDIER || e.enemyKind == EnemyKind.BAD_WITCH || e.enemyKind == EnemyKind.MAKKHICHOOS || e.enemyKind == EnemyKind.SKANDI || e.enemyKind == EnemyKind.KAAL_SAINIK || e.enemyKind == EnemyKind.VAMBIRE_GHOST) && e.moveTime in 0.06f..0.34f) {
                val alpha = (1f - (e.moveTime - 0.06f) / 0.28f).coerceIn(0.2f, 1f)
                val arcCol = when (e.enemyKind) {
                    EnemyKind.BLACK_PANTHER -> Color(0xFFE040FB)
                    EnemyKind.KAIFU -> Color(0xFFFF3D00)
                    EnemyKind.MASKED_SOLDIER -> Color(0xFFFFB74D)
                    EnemyKind.BAD_WITCH -> Color(0xFFFFD54F) // Golden cobra staff strike
                    EnemyKind.MAKKHICHOOS -> Color(0xFFB3E5FC) // Frosty steel axe chop
                    EnemyKind.SKANDI, EnemyKind.KAAL_SAINIK -> Color(0xFF26C6DA) // Glowing cyan serpent orb staff
                    EnemyKind.VAMBIRE_GHOST -> Color(0xFFFF7043) // Fiery crimson-steel halberd cleave
                    else -> Color(0xFFFF5E42)
                }
                drawArc(
                    color = arcCol.copy(alpha = alpha),
                    startAngle = if (e.facing > 0f) -68f else 112f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(pivot.x - baseH * 0.58f, pivot.y - baseH * 0.94f),
                    size = Size(baseH * 1.16f, baseH * 0.88f),
                    style = Stroke(width = 12f * alpha, cap = StrokeCap.Round)
                )
            } else if (!e.isBoss && e.enemyKind.isAlien() && e.moveTime in 0.08f..0.34f) {
                val tipX = pivot.x + e.facing * baseH * 0.56f
                val tipY = pivot.y - baseH * 0.50f
                val muzzleCol = when (e.enemyKind) {
                    EnemyKind.ALIEN_BLUE -> Color(0xFF40C4FF)
                    EnemyKind.ALIEN_RED -> Color(0xFFFF5252)
                    else -> Color(0xFF69F0AE)
                }
                val pulse = (1f - (e.moveTime - 0.08f) / 0.26f).coerceIn(0.2f, 1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, muzzleCol, Color.Transparent),
                        center = Offset(tipX, tipY),
                        radius = baseH * 0.26f * pulse
                    ),
                    radius = baseH * 0.26f * pulse,
                    center = Offset(tipX, tipY)
                )
            } else if (!e.isBoss && !e.enemyKind.isAlien() && e.moveTime in 0.18f..0.50f) {
                val alpha = (1f - (e.moveTime - 0.18f) / 0.32f).coerceIn(0.15f, 1f)
                val arcColor = when (e.enemyKind) {
                    EnemyKind.ZOMBIE -> Color(0xEE7CFFEA)
                    EnemyKind.PETRA_SOLDIER -> Color(0xEEE2F1FF)
                    EnemyKind.BAZIR -> Color(0xEEFFAB40)
                    EnemyKind.KALA_HATH -> Color(0xFFFF5E42)
                    EnemyKind.KAIFU_SOLDIER -> Color(0xEEEF5350)
                    EnemyKind.MASKED_SOLDIER -> Color(0xEEFFB74D)
                    EnemyKind.LEOPARD -> Color(0xEEB3E5FC)
                    EnemyKind.CHEF_LEOPARD -> Color(0xEEFFE082)
                    EnemyKind.MAKKHICHOOS -> Color(0xEEE1F5FE) // Double-headed steel battle axe arc
                    EnemyKind.BAD_WITCH -> Color(0xEEFFD54F) // Golden cobra staff sweep arc
                    EnemyKind.KAAL_SAINIK, EnemyKind.SKANDI -> Color(0xEE26C6DA) // Cyan serpent orb staff arc
                    EnemyKind.VAMBIRE_GHOST -> Color(0xEEFF8A65) // Serrated halberd slash arc
                    else -> Color(0xEEFFF5D1)
                }
                drawArc(
                    color = arcColor.copy(alpha = alpha),
                    startAngle = if (e.facing > 0f) -65f else 115f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(pivot.x - baseH * 0.55f, pivot.y - baseH * 0.96f),
                    size = Size(baseH * 1.1f, baseH * 0.9f),
                    style = Stroke(width = 11f * alpha, cap = StrokeCap.Round)
                )
            }
        }
    }

    private fun DrawScope.drawCompanion(
        comp: CompanionEntity,
        bmp: ImageBitmap,
        worldTime: Float,
        worldToScreen: (Float, Float) -> Offset,
        ppm: Float
    ) {
        val bodyScale = comp.bodyScale
        val baseH = (2.15f * ppm * bodyScale).coerceAtLeast(36f)
        val drawH = baseH / comp.stanceBodyFraction.coerceIn(0.55f, 1.2f)
        val aspect = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
        val drawW = drawH * aspect
        val foot = worldToScreen(comp.x, comp.y)
        val groundFoot = worldToScreen(comp.x, 0f)

        val shScale = (1f - comp.y * 0.2f).coerceIn(0.28f, 1f)
        val sw = 1.38f * ppm * shScale * bodyScale
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA0C0A06), Color.Transparent),
                center = Offset(foot.x, groundFoot.y),
                radius = sw * 0.5f
            ),
            topLeft = Offset(foot.x - sw * 0.5f, groundFoot.y - 6f),
            size = Size(sw, 12f)
        )

        val motion = computeCharacterMotion(
            move = comp.move,
            moveTime = comp.moveTime,
            moveDuration = 0.34f,
            facing = comp.facing,
            vy = comp.vy,
            isRunning = comp.move == MoveId.WALK_FWD,
            stridePhase = comp.stridePhase,
            bodyScale = bodyScale,
            blockImpactTimer = 0f,
            landSquashTimer = 0f,
            isKoDown = false,
            koFallProgress = 0f,
            koHasBounced = false,
            ppm = ppm,
            worldTime = worldTime + comp.heroId.hashCode() * 0.1f
        )

        val flip = if (comp.spriteFacesRight) {
            if (comp.facing >= 0f) 1f else -1f
        } else {
            if (comp.facing >= 0f) -1f else 1f
        }
        val pivot = Offset(foot.x + motion.offX, foot.y + motion.offY)
        val drawTopY = pivot.y - drawH * 0.5f
        val rotPivot = Offset(0f, drawH * 0.5f)
        val useCompLegs = comp.move == MoveId.WALK_FWD || comp.move == MoveId.JUMP
        val compIsKick = comp.move == MoveId.KICK_1 || comp.move == MoveId.KICK_2

        withTransform({
            translate(left = pivot.x, top = drawTopY)
            rotate(degrees = motion.rotDeg, pivot = rotPivot)
            scale(scaleX = flip * motion.scaleX, scaleY = motion.scaleY, pivot = Offset(0f, drawH * 0.5f))
        }) {
            when {
                useCompLegs -> drawArticulatedLegsSprite(
                    bmp = bmp,
                    rig = SpriteRigCatalog.forSpriteRes(comp.stanceSpriteRes),
                    drawW = drawW,
                    drawH = drawH,
                    stridePhase = comp.stridePhase,
                    strideIntensity = 1.0f,
                    isJumping = comp.move == MoveId.JUMP,
                    jumpVy = comp.vy,
                    facesRightNaturally = comp.spriteFacesRight
                )
                comp.move.isAttack -> drawArticulatedAttackSprite(
                    bmp = bmp,
                    rig = SpriteRigCatalog.forSpriteRes(comp.stanceSpriteRes),
                    drawW = drawW,
                    drawH = drawH,
                    attackProgress = (comp.moveTime / 0.34f).coerceIn(0f, 1f),
                    isKick = compIsKick,
                    isSpear = comp.usesSpear || comp.move == MoveId.HEAVY_SLASH,
                    isAlternateCombo = comp.move == MoveId.KICK_2 || comp.move == MoveId.PUNCH_2,
                    facesRightNaturally = comp.spriteFacesRight
                )
                else -> drawImage(
                    image = bmp,
                    dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt())
                )
            }
        }

        // Companion attack VFX: Bhala spear thrust/cleave for Soldier, Kick/Punch arcs for all other teammates
        if (comp.move.isAttack && comp.moveTime in 0.05f..0.30f) {
            if (comp.usesSpear || comp.move == MoveId.HEAVY_SLASH) {
                val spearArcR = baseH * 0.60f
                val spearCx = pivot.x + comp.facing * baseH * 0.36f
                val spearCy = pivot.y - baseH * 0.56f
                drawArc(
                    color = Color(0xFFE0F7FA).copy(alpha = 0.9f),
                    startAngle = if (comp.facing > 0f) -65f else 115f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(spearCx - spearArcR, spearCy - spearArcR),
                    size = Size(spearArcR * 2f, spearArcR * 2f),
                    style = Stroke(width = 11f, cap = StrokeCap.Round)
                )
                drawLine(
                    color = Color(0xFFFFD54F).copy(alpha = 0.92f),
                    start = Offset(pivot.x + comp.facing * baseH * 0.12f, spearCy + baseH * 0.06f),
                    end = Offset(pivot.x + comp.facing * baseH * 0.96f, spearCy - baseH * 0.05f),
                    strokeWidth = 7f,
                    cap = StrokeCap.Round
                )
            } else if (compIsKick) {
                val arcR = baseH * 0.50f
                val arcCx = pivot.x + comp.facing * baseH * 0.30f
                val arcCy = pivot.y - baseH * 0.38f
                drawArc(
                    color = Color(0xFFFF9100).copy(alpha = 0.88f),
                    startAngle = if (comp.facing > 0f) -70f else 110f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(arcCx - arcR, arcCy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            } else {
                val arcR = baseH * 0.44f
                val arcCx = pivot.x + comp.facing * baseH * 0.28f
                val arcCy = pivot.y - baseH * 0.52f
                drawArc(
                    color = Color(0xFFFFD84D).copy(alpha = 0.85f),
                    startAngle = if (comp.facing > 0f) -55f else 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(arcCx - arcR, arcCy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 9f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
