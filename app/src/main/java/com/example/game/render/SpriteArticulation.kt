package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Defines waist/hip and leg split coordinates (normalized 0..1 of bitmap dimensions)
 * so any 3D CGI character stance sprite can animate realistic alternating leg strides
 * (running, walking, and action jump tuck) without breaking apart torso or weapons.
 */
data class SpriteLegRig(
    val hipYFraction: Float,
    val legSplitXFraction: Float,
    val upperKeepLeftXFraction: Float = 0f,
    val strideDeg: Float = 22f,
    val liftFraction: Float = 0.085f,
    val upperOverlapY: Float = 0.06f,
    val legOverlapX: Float = 0.055f,
    val hipOffsetX: Float = 0.10f
)

object SpriteRigCatalog {
    val BHEEM = SpriteLegRig(
        hipYFraction = 0.56f,
        legSplitXFraction = 0.49f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 22f,
        liftFraction = 0.095f,
        upperOverlapY = 0.075f,
        legOverlapX = 0.07f,
        hipOffsetX = 0.10f
    )

    val DAANAV = SpriteLegRig(
        hipYFraction = 0.65f,
        legSplitXFraction = 0.51f,
        // Keeps Daanav's tall wooden polearm shaft rigidly attached to his hand while both legs stride!
        upperKeepLeftXFraction = 0.17f,
        strideDeg = 21f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.045f,
        hipOffsetX = 0.11f
    )

    val RIVAL = SpriteLegRig(
        hipYFraction = 0.55f,
        legSplitXFraction = 0.49f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 24f,
        liftFraction = 0.10f,
        upperOverlapY = 0.06f,
        legOverlapX = 0.05f,
        hipOffsetX = 0.10f
    )

    val KIRMADA = SpriteLegRig(
        hipYFraction = 0.65f,
        legSplitXFraction = 0.54f,
        // Keeps Kirmada's wooden skull-axe shaft solidly attached to his hand during running!
        upperKeepLeftXFraction = 0.25f,
        strideDeg = 20f,
        liftFraction = 0.08f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.11f
    )

    val CHUTKI = SpriteLegRig(
        hipYFraction = 0.78f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.045f,
        hipOffsetX = 0.10f
    )

    val KALIYA = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.48f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.06f,
        legOverlapX = 0.05f,
        hipOffsetX = 0.12f
    )

    val SOLDIER = SpriteLegRig(
        hipYFraction = 0.73f,
        legSplitXFraction = 0.57f,
        // Keeps Soldier's tall vertical spear shaft attached while both legs stride!
        upperKeepLeftXFraction = 0.14f,
        strideDeg = 20f,
        liftFraction = 0.08f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.11f
    )

    val DHOLU_BHOLU = SpriteLegRig(
        hipYFraction = 0.68f,
        legSplitXFraction = 0.49f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 16f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.03f,
        hipOffsetX = 0.21f
    )

    val RAJU = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.47f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 22f,
        liftFraction = 0.09f,
        upperOverlapY = 0.06f,
        legOverlapX = 0.05f,
        hipOffsetX = 0.11f
    )

    val JAGGU = SpriteLegRig(
        hipYFraction = 0.77f,
        legSplitXFraction = 0.51f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 22f,
        liftFraction = 0.09f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.045f,
        hipOffsetX = 0.09f
    )

    val MING = SpriteLegRig(
        hipYFraction = 0.70f,
        legSplitXFraction = 0.48f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.045f,
        hipOffsetX = 0.12f
    )

    val KEECHAK = SpriteLegRig(
        hipYFraction = 0.70f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 19f,
        liftFraction = 0.08f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.12f
    )

    val MANNU = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 21f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.045f,
        hipOffsetX = 0.12f
    )

    val ZOMBIE = SpriteLegRig(
        hipYFraction = 0.59f,
        legSplitXFraction = 0.61f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 21f,
        liftFraction = 0.09f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.085f
    )

    val KIRMADA_SOUL = SpriteLegRig(
        hipYFraction = 0.85f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.13f
    )

    val ALIEN_STOCKY = SpriteLegRig(
        hipYFraction = 0.73f,
        legSplitXFraction = 0.59f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.11f
    )

    val ALIEN_SLENDER = SpriteLegRig(
        hipYFraction = 0.76f,
        legSplitXFraction = 0.56f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 22f,
        liftFraction = 0.09f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.10f
    )

    val KYTO = SpriteLegRig(
        hipYFraction = 0.76f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 22f,
        liftFraction = 0.09f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.03f,
        hipOffsetX = 0.095f
    )

    val PETRA_SOLDIER = SpriteLegRig(
        hipYFraction = 0.81f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.14f
    )

    val BAZIR = SpriteLegRig(
        hipYFraction = 0.855f,
        legSplitXFraction = 0.62f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 17f,
        liftFraction = 0.07f,
        upperOverlapY = 0.045f,
        legOverlapX = 0.03f,
        hipOffsetX = 0.12f
    )

    val KALA_HATH = SpriteLegRig(
        hipYFraction = 0.84f,
        legSplitXFraction = 0.54f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.035f,
        hipOffsetX = 0.13f
    )

    val MAYANDRI = SpriteLegRig(
        hipYFraction = 0.78f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.08f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.11f
    )

    val BLACK_PANTHER = SpriteLegRig(
        hipYFraction = 0.65f,
        legSplitXFraction = 0.48f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 24f,
        liftFraction = 0.09f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.15f
    )

    val KAIFU_SOLDIER = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.57f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 21f,
        liftFraction = 0.09f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.12f
    )

    val MASKED_SOLDIER = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.56f,
        // Keeps Masked Soldier's vertical Bhala polearm shaft rigidly attached to his hand while legs stride!
        upperKeepLeftXFraction = 0.22f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.11f
    )

    val KAIFU = SpriteLegRig(
        hipYFraction = 0.73f,
        legSplitXFraction = 0.54f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 19f,
        liftFraction = 0.08f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.14f
    )

    val LEOPARD = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.13f
    )

    val CHEF_LEOPARD = SpriteLegRig(
        hipYFraction = 0.73f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 19f,
        liftFraction = 0.08f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.13f
    )

    val AGNAMAAN = SpriteLegRig(
        hipYFraction = 0.70f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.16f
    )

    val MAKKHICHOOS = SpriteLegRig(
        hipYFraction = 0.79f,
        legSplitXFraction = 0.52f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.14f
    )

    val BAD_WITCH = SpriteLegRig(
        hipYFraction = 0.68f,
        legSplitXFraction = 0.44f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 20f,
        liftFraction = 0.08f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.12f
    )

    val ICE_DEVIL = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 18f,
        liftFraction = 0.075f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.16f
    )

    val KAAL_SAINIK = SpriteLegRig(
        hipYFraction = 0.78f,
        legSplitXFraction = 0.54f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 16f,
        liftFraction = 0.065f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.12f
    )

    val SKANDI = SpriteLegRig(
        hipYFraction = 0.78f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 15f,
        liftFraction = 0.06f,
        upperOverlapY = 0.05f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.12f
    )

    val DAMYAN = SpriteLegRig(
        hipYFraction = 0.76f,
        legSplitXFraction = 0.50f,
        // Keeps Damyan's golden cobra-crystal staff rigidly unbroken
        upperKeepLeftXFraction = 0.24f,
        strideDeg = 4f,
        liftFraction = 0.01f,
        upperOverlapY = 0.08f,
        legOverlapX = 0.12f,
        hipOffsetX = 0.08f
    )

    val VAMBIRE_GHOST = SpriteLegRig(
        hipYFraction = 0.72f,
        legSplitXFraction = 0.56f,
        // Keeps Vambire Ghost's serrated halberd polearm shaft unbroken while both boots stride
        upperKeepLeftXFraction = 0.28f,
        strideDeg = 20f,
        liftFraction = 0.085f,
        upperOverlapY = 0.055f,
        legOverlapX = 0.04f,
        hipOffsetX = 0.14f
    )

    val KIRMADA_VAMPIRE = SpriteLegRig(
        hipYFraction = 0.76f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 4f,
        liftFraction = 0.01f,
        upperOverlapY = 0.08f,
        legOverlapX = 0.12f,
        hipOffsetX = 0.10f
    )

    val DEFAULT = SpriteLegRig(
        hipYFraction = 0.58f,
        legSplitXFraction = 0.50f,
        upperKeepLeftXFraction = 0f,
        strideDeg = 21f,
        liftFraction = 0.085f,
        upperOverlapY = 0.06f,
        legOverlapX = 0.05f,
        hipOffsetX = 0.10f
    )

    fun forSpriteRes(spriteRes: Int?): SpriteLegRig = when (spriteRes) {
        R.drawable.sprite_bheem_stance -> BHEEM
        R.drawable.sprite_chutki_stance -> CHUTKI
        R.drawable.sprite_kaliya_stance -> KALIYA
        R.drawable.sprite_soldier_stance -> SOLDIER
        R.drawable.sprite_dholu_bholu_stance -> DHOLU_BHOLU
        R.drawable.sprite_raju_stance -> RAJU
        R.drawable.sprite_jaggu_stance -> JAGGU
        R.drawable.sprite_ming_stance -> MING
        R.drawable.sprite_keechak_stance -> KEECHAK
        R.drawable.sprite_mannu_stance -> MANNU
        R.drawable.sprite_daanav_stance -> DAANAV
        R.drawable.sprite_zombie_stance -> ZOMBIE
        R.drawable.sprite_kirmada_soul_stance -> KIRMADA_SOUL
        R.drawable.sprite_alien_blue, R.drawable.sprite_alien_red -> ALIEN_STOCKY
        R.drawable.sprite_alien_green -> ALIEN_SLENDER
        R.drawable.sprite_kyto -> KYTO
        R.drawable.sprite_petra_soldier_stance -> PETRA_SOLDIER
        R.drawable.sprite_bazir_stance -> BAZIR
        R.drawable.sprite_kala_hath_stance -> KALA_HATH
        R.drawable.sprite_mayandri_stance -> MAYANDRI
        R.drawable.sprite_black_panther -> BLACK_PANTHER
        R.drawable.sprite_kaifu_soldier_stance -> KAIFU_SOLDIER
        R.drawable.sprite_masked_soldier_stance -> MASKED_SOLDIER
        R.drawable.sprite_kaifu_stance -> KAIFU
        R.drawable.sprite_leopard_stance -> LEOPARD
        R.drawable.sprite_chef_leopard_stance -> CHEF_LEOPARD
        R.drawable.sprite_agnamaan_stance -> AGNAMAAN
        R.drawable.sprite_makkhichoos_stance -> MAKKHICHOOS
        R.drawable.sprite_bad_witch_stance -> BAD_WITCH
        R.drawable.sprite_ice_devil_stance -> ICE_DEVIL
        R.drawable.sprite_kaal_sainik_stance -> KAAL_SAINIK
        R.drawable.sprite_skandi_stance -> SKANDI
        R.drawable.sprite_damyan_stance -> DAMYAN
        R.drawable.sprite_vambire_ghost_stance -> VAMBIRE_GHOST
        R.drawable.sprite_kirmada_vampire_stance -> KIRMADA_VAMPIRE
        R.drawable.sprite_kirmada_stance -> KIRMADA
        R.drawable.sprite_rival_stance -> RIVAL
        else -> DEFAULT
    }
}

/**
 * Draws a sprite in local space centered at (0, 0) spanning [-drawW/2..+drawW/2] x [-drawH/2..+drawH/2]
 * with independently articulated left & right legs swinging forward and backward around their hip pivots.
 *
 * Works smoothly for running, walking, and mid-air action jumps on all characters!
 */
fun DrawScope.drawArticulatedLegsSprite(
    bmp: ImageBitmap,
    rig: SpriteLegRig,
    drawW: Float,
    drawH: Float,
    stridePhase: Float,
    strideIntensity: Float, // 0..1 (1f = full sprint, 0.68f = walk)
    isJumping: Boolean,
    jumpVy: Float,
    facesRightNaturally: Boolean,
    colorFilter: ColorFilter? = null,
    alpha: Float = 1f
) {
    val srcW = bmp.width
    val srcH = bmp.height
    if (srcW <= 2 || srcH <= 2) return

    val leftDst = -drawW * 0.5f
    val topDst = -drawH * 0.5f
    val pxToDstX = drawW / srcW.toFloat()
    val pxToDstY = drawH / srcH.toFloat()

    val hipSrcY = (srcH * rig.hipYFraction).roundToInt().coerceIn(2, srcH - 4)
    val upperBottomSrcY = (srcH * (rig.hipYFraction + rig.upperOverlapY)).roundToInt().coerceIn(hipSrcY, srcH)
    val splitSrcX = (srcW * rig.legSplitXFraction).roundToInt().coerceIn(4, srcW - 4)
    val keepLeftSrcX = (srcW * rig.upperKeepLeftXFraction).roundToInt().coerceIn(0, splitSrcX - 2)
    val legOverlapPx = (srcW * rig.legOverlapX).roundToInt().coerceAtLeast(2)

    val legLeftStartSrcX = keepLeftSrcX
    val legLeftEndSrcX = (splitSrcX + legOverlapPx).coerceAtMost(srcW)
    val legRightStartSrcX = (splitSrcX - legOverlapPx).coerceAtLeast(keepLeftSrcX)
    val legRightEndSrcX = srcW

    // Compute alternating hip swing angles (degrees) and smooth passing-frame foot lifts
    val maxSwing = rig.strideDeg * strideIntensity.coerceIn(0f, 1.15f)
    val legLiftPx = drawH * rig.liftFraction * strideIntensity.coerceIn(0f, 1.15f)

    val leftAngle: Float
    val rightAngle: Float
    val leftLift: Float
    val rightLift: Float
    val torsoBobAngle: Float

    if (isJumping) {
        // Heroic split-leg airborne pose: front knee lifts forward, back leg trails behind!
        val airFactor = (0.65f + (abs(jumpVy) * 0.045f)).coerceIn(0.65f, 1.0f)
        val dir = if (facesRightNaturally) 1f else -1f
        leftAngle = dir * 18f * airFactor
        rightAngle = -dir * 20f * airFactor
        leftLift = if (facesRightNaturally) drawH * 0.025f else drawH * 0.065f
        rightLift = if (facesRightNaturally) drawH * 0.065f else drawH * 0.025f
        torsoBobAngle = 0f
    } else {
        // Opposite-phase scissor stride so both feet alternate forward & backward visibly!
        val s = sin(stridePhase)
        val c = cos(stridePhase)
        leftAngle = s * maxSwing
        rightAngle = -s * maxSwing
        // Lift the swinging leg slightly off the ground as it passes forward
        leftLift = max(0f, c) * legLiftPx
        rightLift = max(0f, -c) * legLiftPx
        torsoBobAngle = s * 2.8f * strideIntensity
    }

    val hipDstY = topDst + hipSrcY * pxToDstY
    val leftHipDstX = leftDst + (splitSrcX - srcW * rig.hipOffsetX) * pxToDstX
    val rightHipDstX = leftDst + (splitSrcX + srcW * rig.hipOffsetX) * pxToDstX

    // Slight depth shade on the trailing leg for crisp 3D separation
    val backLegFilter = colorFilter ?: ColorFilter.tint(Color(0x1E0A0604), BlendMode.SrcAtop)
    val leftIsBack = leftAngle > rightAngle

    fun drawLegSlice(
        startSrcX: Int,
        endSrcX: Int,
        pivotX: Float,
        angleDeg: Float,
        liftY: Float,
        filter: ColorFilter?
    ) {
        val sliceW = (endSrcX - startSrcX).coerceAtLeast(1)
        val sliceH = (srcH - hipSrcY).coerceAtLeast(1)
        val dLeft = leftDst + startSrcX * pxToDstX
        val dTop = hipDstY - liftY
        val dW = sliceW * pxToDstX
        val dH = sliceH * pxToDstY
        withTransform({
            rotate(degrees = angleDeg, pivot = Offset(pivotX, hipDstY - liftY * 0.35f))
        }) {
            drawImage(
                image = bmp,
                srcOffset = IntOffset(startSrcX, hipSrcY),
                srcSize = IntSize(sliceW, sliceH),
                dstOffset = IntOffset(dLeft.roundToInt(), dTop.roundToInt()),
                dstSize = IntSize(dW.roundToInt().coerceAtLeast(1), dH.roundToInt().coerceAtLeast(1)),
                alpha = alpha,
                colorFilter = filter
            )
        }
    }

    // 1. Draw trailing leg first (underneath)
    if (leftIsBack) {
        drawLegSlice(legLeftStartSrcX, legLeftEndSrcX, leftHipDstX, leftAngle, leftLift, backLegFilter)
        drawLegSlice(legRightStartSrcX, legRightEndSrcX, rightHipDstX, rightAngle, rightLift, colorFilter)
    } else {
        drawLegSlice(legRightStartSrcX, legRightEndSrcX, rightHipDstX, rightAngle, rightLift, backLegFilter)
        drawLegSlice(legLeftStartSrcX, legLeftEndSrcX, leftHipDstX, leftAngle, leftLift, colorFilter)
    }

    // 2. Draw upper body (head, torso, arms & waist overlap strip) with subtle counter-twist!
    withTransform({
        rotate(degrees = torsoBobAngle, pivot = Offset(leftDst + splitSrcX * pxToDstX, hipDstY))
    }) {
        drawImage(
            image = bmp,
            srcOffset = IntOffset(0, 0),
            srcSize = IntSize(srcW, upperBottomSrcY),
            dstOffset = IntOffset(leftDst.roundToInt(), topDst.roundToInt()),
            dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), (upperBottomSrcY * pxToDstY).roundToInt().coerceAtLeast(1)),
            alpha = alpha,
            colorFilter = colorFilter
        )

        // 3. Keep weapon shaft (e.g. Daanav polearm) unbroken from top to bottom attached to hand!
        if (keepLeftSrcX > 0) {
            val lowerH = (srcH - upperBottomSrcY).coerceAtLeast(0)
            if (lowerH > 0) {
                drawImage(
                    image = bmp,
                    srcOffset = IntOffset(0, upperBottomSrcY),
                    srcSize = IntSize(keepLeftSrcX, lowerH),
                    dstOffset = IntOffset(leftDst.roundToInt(), (topDst + upperBottomSrcY * pxToDstY).roundToInt()),
                    dstSize = IntSize(
                        (keepLeftSrcX * pxToDstX).roundToInt().coerceAtLeast(1),
                        (lowerH * pxToDstY).roundToInt().coerceAtLeast(1)
                    ),
                    alpha = alpha,
                    colorFilter = colorFilter
                )
            }
        }
    }
}

/**
 * Animates distinct Kick, Sweep, Punch, Uppercut, and Spear Thrust poses for characters
 * whose attack uses a stance/single sprite bitmap, articulating legs and torso around the hip.
 */
fun DrawScope.drawArticulatedAttackSprite(
    bmp: ImageBitmap,
    rig: SpriteLegRig,
    drawW: Float,
    drawH: Float,
    attackProgress: Float, // 0..1
    isKick: Boolean,
    isSweep: Boolean = false,
    isUppercut: Boolean = false,
    isSpear: Boolean = false,
    isAlternateCombo: Boolean = false,
    facesRightNaturally: Boolean,
    colorFilter: ColorFilter? = null,
    alpha: Float = 1f
) {
    val srcW = bmp.width
    val srcH = bmp.height
    if (srcW <= 2 || srcH <= 2) return

    val leftDst = -drawW * 0.5f
    val topDst = -drawH * 0.5f
    val pxToDstX = drawW / srcW.toFloat()
    val pxToDstY = drawH / srcH.toFloat()

    val hipSrcY = (srcH * rig.hipYFraction).roundToInt().coerceIn(2, srcH - 4)
    val upperBottomSrcY = (srcH * (rig.hipYFraction + rig.upperOverlapY)).roundToInt().coerceIn(hipSrcY, srcH)
    val splitSrcX = (srcW * rig.legSplitXFraction).roundToInt().coerceIn(4, srcW - 4)
    val keepLeftSrcX = (srcW * rig.upperKeepLeftXFraction).roundToInt().coerceIn(0, splitSrcX - 2)
    val legOverlapPx = (srcW * rig.legOverlapX).roundToInt().coerceAtLeast(2)

    val legLeftStartSrcX = keepLeftSrcX
    val legLeftEndSrcX = (splitSrcX + legOverlapPx).coerceAtMost(srcW)
    val legRightStartSrcX = (splitSrcX - legOverlapPx).coerceAtLeast(keepLeftSrcX)
    val legRightEndSrcX = srcW

    // Smooth windup (0..0.20) -> explosive snap (0.20..0.62) -> crisp recoil (0.62..1.0)
    val p = attackProgress.coerceIn(0f, 1f)
    val strike = when {
        p < 0.20f -> -(p / 0.20f) * 0.25f
        p < 0.55f -> ((p - 0.20f) / 0.35f).coerceIn(0f, 1f)
        else -> (1f - (p - 0.55f) / 0.45f).coerceIn(0f, 1f)
    }

    // +1 means front is +x (right side of bitmap); -1 means front is -x (left side of bitmap)
    val dir = if (facesRightNaturally) 1f else -1f

    val frontLegAngle: Float
    val backLegAngle: Float
    val frontLift: Float
    val torsoLeanAngle: Float
    val torsoShiftX: Float
    val torsoShiftY: Float

    when {
        isSweep -> {
            frontLegAngle = -dir * (56f * strike)
            backLegAngle = dir * (28f * max(0f, strike))
            frontLift = drawH * 0.04f * max(0f, strike)
            torsoLeanAngle = -dir * (18f * max(0f, strike))
            torsoShiftX = dir * drawW * 0.05f * max(0f, strike)
            torsoShiftY = drawH * 0.08f * max(0f, strike)
        }
        isKick -> {
            val kickPeak = if (isAlternateCombo) 84f else 72f
            frontLegAngle = -dir * (kickPeak * strike)
            backLegAngle = dir * (24f * max(0f, strike))
            frontLift = drawH * (if (isAlternateCombo) 0.13f else 0.10f) * max(0f, strike)
            torsoLeanAngle = -dir * (16f * max(0f, strike))
            torsoShiftX = dir * drawW * 0.03f * max(0f, strike)
            torsoShiftY = -drawH * 0.02f * max(0f, strike)
        }
        isUppercut -> {
            frontLegAngle = -dir * (22f * max(0f, strike))
            backLegAngle = dir * (20f * max(0f, strike))
            frontLift = drawH * 0.04f * max(0f, strike)
            torsoLeanAngle = -dir * (10f * max(0f, strike))
            torsoShiftX = dir * drawW * 0.06f * max(0f, strike)
            torsoShiftY = -drawH * 0.06f * max(0f, strike)
        }
        isSpear -> {
            frontLegAngle = -dir * (26f * max(0f, strike))
            backLegAngle = dir * (28f * max(0f, strike))
            frontLift = 0f
            torsoLeanAngle = dir * (16f * strike)
            torsoShiftX = dir * drawW * 0.09f * strike
            torsoShiftY = 0f
        }
        else -> {
            // Punch 1 / Punch 2 / Punch 3
            val leanPeak = if (isAlternateCombo) 19f else 14f
            frontLegAngle = -dir * (22f * max(0f, strike))
            backLegAngle = dir * (24f * max(0f, strike))
            frontLift = 0f
            torsoLeanAngle = dir * (leanPeak * strike)
            torsoShiftX = dir * drawW * (if (isAlternateCombo) 0.09f else 0.07f) * strike
            torsoShiftY = -drawH * 0.015f * max(0f, strike)
        }
    }

    val leftAngle = if (facesRightNaturally) backLegAngle else frontLegAngle
    val rightAngle = if (facesRightNaturally) frontLegAngle else backLegAngle
    val leftLift = if (facesRightNaturally) 0f else frontLift
    val rightLift = if (facesRightNaturally) frontLift else 0f

    val hipDstY = topDst + hipSrcY * pxToDstY
    val leftHipDstX = leftDst + (splitSrcX - srcW * rig.hipOffsetX) * pxToDstX
    val rightHipDstX = leftDst + (splitSrcX + srcW * rig.hipOffsetX) * pxToDstX
    val backLegFilter = colorFilter ?: ColorFilter.tint(Color(0x1E0A0604), BlendMode.SrcAtop)

    fun drawLegSlice(
        startSrcX: Int,
        endSrcX: Int,
        pivotX: Float,
        angleDeg: Float,
        liftY: Float,
        filter: ColorFilter?
    ) {
        val sliceW = (endSrcX - startSrcX).coerceAtLeast(1)
        val sliceH = (srcH - hipSrcY).coerceAtLeast(1)
        val dLeft = leftDst + startSrcX * pxToDstX
        val dTop = hipDstY - liftY
        val dW = sliceW * pxToDstX
        val dH = sliceH * pxToDstY
        withTransform({
            rotate(degrees = angleDeg, pivot = Offset(pivotX, hipDstY - liftY * 0.35f))
        }) {
            drawImage(
                image = bmp,
                srcOffset = IntOffset(startSrcX, hipSrcY),
                srcSize = IntSize(sliceW, sliceH),
                dstOffset = IntOffset(dLeft.roundToInt(), dTop.roundToInt()),
                dstSize = IntSize(dW.roundToInt().coerceAtLeast(1), dH.roundToInt().coerceAtLeast(1)),
                alpha = alpha,
                colorFilter = filter
            )
        }
    }

    // 1. Back leg braced first, then kicking/stepping front leg on top
    if (facesRightNaturally) {
        drawLegSlice(legLeftStartSrcX, legLeftEndSrcX, leftHipDstX, leftAngle, leftLift, backLegFilter)
        drawLegSlice(legRightStartSrcX, legRightEndSrcX, rightHipDstX, rightAngle, rightLift, colorFilter)
    } else {
        drawLegSlice(legRightStartSrcX, legRightEndSrcX, rightHipDstX, rightAngle, rightLift, backLegFilter)
        drawLegSlice(legLeftStartSrcX, legLeftEndSrcX, leftHipDstX, leftAngle, leftLift, colorFilter)
    }

    // 2. Upper body lunges or leans for kick balance
    withTransform({
        translate(left = torsoShiftX, top = torsoShiftY)
        rotate(degrees = torsoLeanAngle, pivot = Offset(leftDst + splitSrcX * pxToDstX, hipDstY))
    }) {
        drawImage(
            image = bmp,
            srcOffset = IntOffset(0, 0),
            srcSize = IntSize(srcW, upperBottomSrcY),
            dstOffset = IntOffset(leftDst.roundToInt(), topDst.roundToInt()),
            dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), (upperBottomSrcY * pxToDstY).roundToInt().coerceAtLeast(1)),
            alpha = alpha,
            colorFilter = colorFilter
        )

        if (keepLeftSrcX > 0) {
            val lowerH = (srcH - upperBottomSrcY).coerceAtLeast(0)
            if (lowerH > 0) {
                drawImage(
                    image = bmp,
                    srcOffset = IntOffset(0, upperBottomSrcY),
                    srcSize = IntSize(keepLeftSrcX, lowerH),
                    dstOffset = IntOffset(leftDst.roundToInt(), (topDst + upperBottomSrcY * pxToDstY).roundToInt()),
                    dstSize = IntSize(
                        (keepLeftSrcX * pxToDstX).roundToInt().coerceAtLeast(1),
                        (lowerH * pxToDstY).roundToInt().coerceAtLeast(1)
                    ),
                    alpha = alpha,
                    colorFilter = colorFilter
                )
            }
        }
    }
}

