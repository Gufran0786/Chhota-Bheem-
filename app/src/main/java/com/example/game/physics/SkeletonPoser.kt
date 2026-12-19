package com.example.game.physics

import com.example.game.model.FighterPose
import com.example.game.model.MoveCatalog
import com.example.game.model.MoveId
import com.example.game.model.Vec2
import com.example.game.model.WeaponType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates fluid, anatomically grounded martial-arts skeletal poses for every move phase.
 * All coordinates are in fighter-local meters (origin at feet center, +X forward, +Y up).
 */
object SkeletonPoser {

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
    private fun lerp(a: Vec2, b: Vec2, t: Float) = Vec2(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

    private fun easeOutCubic(t: Float): Float {
        val u = 1f - t.coerceIn(0f, 1f)
        return 1f - u * u * u
    }

    private fun easeInOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = (b - a) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return a + diff * t
    }

    fun lerpPose(a: FighterPose, b: FighterPose, t: Float): FighterPose {
        val k = t.coerceIn(0f, 1f)
        return FighterPose(
            pelvis = lerp(a.pelvis, b.pelvis, k),
            chest = lerp(a.chest, b.chest, k),
            neck = lerp(a.neck, b.neck, k),
            head = lerp(a.head, b.head, k),
            lShoulder = lerp(a.lShoulder, b.lShoulder, k),
            lElbow = lerp(a.lElbow, b.lElbow, k),
            lHand = lerp(a.lHand, b.lHand, k),
            rShoulder = lerp(a.rShoulder, b.rShoulder, k),
            rElbow = lerp(a.rElbow, b.rElbow, k),
            rHand = lerp(a.rHand, b.rHand, k),
            lHip = lerp(a.lHip, b.lHip, k),
            lKnee = lerp(a.lKnee, b.lKnee, k),
            lFoot = lerp(a.lFoot, b.lFoot, k),
            rHip = lerp(a.rHip, b.rHip, k),
            rKnee = lerp(a.rKnee, b.rKnee, k),
            rFoot = lerp(a.rFoot, b.rFoot, k),
            weaponAngleDeg = lerpAngle(a.weaponAngleDeg, b.weaponAngleDeg, k),
            offWeaponAngleDeg = lerpAngle(a.offWeaponAngleDeg, b.offWeaponAngleDeg, k),
            torsoLean = lerp(a.torsoLean, b.torsoLean, k)
        )
    }

    private fun rotateAround(p: Vec2, pivot: Vec2, rad: Float): Vec2 {
        val s = sin(rad)
        val c = cos(rad)
        val dx = p.x - pivot.x
        val dy = p.y - pivot.y
        return Vec2(pivot.x + dx * c - dy * s, pivot.y + dx * s + dy * c)
    }

    private fun rotatePose(pose: FighterPose, pivot: Vec2, deg: Float): FighterPose {
        val r = Math.toRadians(deg.toDouble()).toFloat()
        return pose.copy(
            pelvis = rotateAround(pose.pelvis, pivot, r),
            chest = rotateAround(pose.chest, pivot, r),
            neck = rotateAround(pose.neck, pivot, r),
            head = rotateAround(pose.head, pivot, r),
            lShoulder = rotateAround(pose.lShoulder, pivot, r),
            lElbow = rotateAround(pose.lElbow, pivot, r),
            lHand = rotateAround(pose.lHand, pivot, r),
            rShoulder = rotateAround(pose.rShoulder, pivot, r),
            rElbow = rotateAround(pose.rElbow, pivot, r),
            rHand = rotateAround(pose.rHand, pivot, r),
            lHip = rotateAround(pose.lHip, pivot, r),
            lKnee = rotateAround(pose.lKnee, pivot, r),
            lFoot = rotateAround(pose.lFoot, pivot, r),
            rHip = rotateAround(pose.rHip, pivot, r),
            rKnee = rotateAround(pose.rKnee, pivot, r),
            rFoot = rotateAround(pose.rFoot, pivot, r),
            weaponAngleDeg = pose.weaponAngleDeg + deg,
            offWeaponAngleDeg = pose.offWeaponAngleDeg + deg
        )
    }

    fun idleStance(time: Float, weapon: WeaponType): FighterPose {
        val breathe = sin(time * 3.4f)
        val bob = breathe * 0.032f
        val sway = sin(time * 1.7f) * 0.025f
        val wAngle = when (weapon) {
            WeaponType.KATANA -> -42f + breathe * 4f
            WeaponType.BO_STAFF -> 22f + breathe * 3f
            WeaponType.TWIN_SAI -> -25f + breathe * 3f
            WeaponType.FISTS -> 68f
        }
        return FighterPose(
            pelvis = Vec2(sway, 0.92f + bob),
            chest = Vec2(0.06f + sway * 1.2f, 1.38f + bob * 1.2f),
            neck = Vec2(0.09f + sway * 1.2f, 1.54f + bob * 1.3f),
            head = Vec2(0.11f + sway * 1.2f, 1.74f + bob * 1.3f),
            lShoulder = Vec2(-0.02f + sway, 1.41f + bob * 1.1f),
            lElbow = Vec2(0.10f + sway, 1.18f + bob),
            lHand = Vec2(0.32f + sway, 1.26f + bob * 1.3f),
            rShoulder = Vec2(0.14f + sway, 1.41f + bob * 1.1f),
            rElbow = Vec2(0.28f + sway, 1.19f + bob),
            rHand = Vec2(0.46f + sway, 1.38f + bob * 1.4f),
            lHip = Vec2(-0.07f + sway, 0.90f + bob),
            lKnee = Vec2(-0.26f + sway * 0.4f, 0.48f + bob * 0.3f),
            lFoot = Vec2(-0.38f, 0.03f),
            rHip = Vec2(0.09f + sway, 0.90f + bob),
            rKnee = Vec2(0.29f + sway * 0.4f, 0.48f + bob * 0.3f),
            rFoot = Vec2(0.34f, 0.03f),
            weaponAngleDeg = wAngle,
            offWeaponAngleDeg = 148f - breathe * 4f
        )
    }

    private fun walkCycle(phase: Float, forward: Boolean, weapon: WeaponType): FighterPose {
        val dir = if (forward) 1f else -1f
        val p = phase * 2f * PI.toFloat() * dir
        val stepA = sin(p)
        val liftA = cos(p).coerceAtLeast(0f) * 0.14f
        val stepB = sin(p + PI.toFloat())
        val liftB = cos(p + PI.toFloat()).coerceAtLeast(0f) * 0.14f
        val bob = kotlin.math.abs(cos(p)) * 0.055f
        val lean = if (forward) 0.11f else -0.06f
        val wAngle = when (weapon) {
            WeaponType.KATANA -> -50f + stepA * 10f
            WeaponType.BO_STAFF -> 18f + stepA * 8f
            WeaponType.TWIN_SAI -> -20f + stepA * 12f
            WeaponType.FISTS -> 68f
        }
        return FighterPose(
            pelvis = Vec2(0f, 0.91f + bob),
            chest = Vec2(lean, 1.38f + bob),
            neck = Vec2(lean + 0.03f, 1.54f + bob),
            head = Vec2(lean + 0.05f, 1.74f + bob),
            lShoulder = Vec2(lean - 0.08f, 1.40f + bob),
            lElbow = Vec2(lean + 0.05f - stepA * 0.12f, 1.18f + bob),
            lHand = Vec2(lean + 0.28f - stepA * 0.14f, 1.29f + bob),
            rShoulder = Vec2(lean + 0.08f, 1.40f + bob),
            rElbow = Vec2(lean + 0.24f + stepA * 0.10f, 1.18f + bob),
            rHand = Vec2(lean + 0.44f + stepA * 0.12f, 1.36f + bob),
            lHip = Vec2(-0.06f, 0.89f + bob),
            lKnee = Vec2(stepB * 0.24f + 0.04f, 0.46f + liftB * 0.7f),
            lFoot = Vec2(stepB * 0.40f - 0.05f, 0.03f + liftB),
            rHip = Vec2(0.06f, 0.89f + bob),
            rKnee = Vec2(stepA * 0.24f + 0.06f, 0.46f + liftA * 0.7f),
            rFoot = Vec2(stepA * 0.40f + 0.05f, 0.03f + liftA),
            weaponAngleDeg = wAngle,
            offWeaponAngleDeg = 148f - stepA * 10f
        )
    }

    private fun crouchPose(weapon: WeaponType): FighterPose = FighterPose(
        pelvis = Vec2(-0.05f, 0.56f),
        chest = Vec2(0.16f, 0.98f),
        neck = Vec2(0.22f, 1.12f),
        head = Vec2(0.26f, 1.30f),
        lShoulder = Vec2(0.08f, 1.00f),
        lElbow = Vec2(0.20f, 0.82f),
        lHand = Vec2(0.42f, 0.94f),
        rShoulder = Vec2(0.24f, 1.00f),
        rElbow = Vec2(0.36f, 0.82f),
        rHand = Vec2(0.54f, 0.96f),
        lHip = Vec2(-0.10f, 0.56f),
        lKnee = Vec2(-0.28f, 0.36f),
        lFoot = Vec2(-0.36f, 0.03f),
        rHip = Vec2(0.04f, 0.55f),
        rKnee = Vec2(0.34f, 0.38f),
        rFoot = Vec2(0.30f, 0.03f),
        weaponAngleDeg = if (weapon == WeaponType.BO_STAFF) 12f else -12f,
        offWeaponAngleDeg = 160f
    )

    private fun guardPose(weapon: WeaponType): FighterPose = FighterPose(
        pelvis = Vec2(-0.08f, 0.88f),
        chest = Vec2(-0.02f, 1.35f),
        neck = Vec2(0.01f, 1.51f),
        head = Vec2(0.02f, 1.69f),
        lShoulder = Vec2(-0.08f, 1.38f),
        lElbow = Vec2(0.16f, 1.24f),
        lHand = Vec2(0.34f, 1.52f),
        rShoulder = Vec2(0.06f, 1.38f),
        rElbow = Vec2(0.26f, 1.22f),
        rHand = Vec2(0.38f, 1.50f),
        lHip = Vec2(-0.12f, 0.86f),
        lKnee = Vec2(-0.28f, 0.45f),
        lFoot = Vec2(-0.42f, 0.03f),
        rHip = Vec2(0.04f, 0.86f),
        rKnee = Vec2(0.24f, 0.47f),
        rFoot = Vec2(0.30f, 0.03f),
        weaponAngleDeg = when (weapon) {
            WeaponType.KATANA -> 106f
            WeaponType.BO_STAFF -> 98f
            WeaponType.TWIN_SAI -> 92f
            WeaponType.FISTS -> 95f
        },
        offWeaponAngleDeg = 104f
    )

    private fun jumpPose(): FighterPose = FighterPose(
        pelvis = Vec2(0f, 0.94f),
        chest = Vec2(0.08f, 1.40f),
        neck = Vec2(0.12f, 1.56f),
        head = Vec2(0.14f, 1.76f),
        lShoulder = Vec2(0f, 1.42f),
        lElbow = Vec2(-0.20f, 1.28f),
        lHand = Vec2(-0.06f, 1.54f),
        rShoulder = Vec2(0.16f, 1.42f),
        rElbow = Vec2(0.32f, 1.30f),
        rHand = Vec2(0.46f, 1.52f),
        lHip = Vec2(-0.06f, 0.92f),
        lKnee = Vec2(-0.14f, 0.56f),
        lFoot = Vec2(-0.34f, 0.28f),
        rHip = Vec2(0.08f, 0.92f),
        rKnee = Vec2(0.32f, 0.68f),
        rFoot = Vec2(0.18f, 0.34f),
        weaponAngleDeg = -55f,
        offWeaponAngleDeg = 140f
    )

    private fun attackPhase(t: Float, startup: Float, active: Float, recovery: Float): Pair<Int, Float> {
        return when {
            t < startup -> 0 to easeInOut(t / startup.coerceAtLeast(0.001f))
            t < startup + active -> 1 to easeOutCubic((t - startup) / active.coerceAtLeast(0.001f))
            else -> 2 to easeInOut((t - startup - active) / recovery.coerceAtLeast(0.001f))
        }
    }

    fun evaluatePose(
        move: MoveId,
        moveTime: Float,
        worldTime: Float,
        weapon: WeaponType
    ): FighterPose {
        val base = idleStance(worldTime, weapon)
        val spec = MoveCatalog[move]

        return when (move) {
            MoveId.IDLE -> base
            MoveId.WALK_FWD -> walkCycle(worldTime * 1.45f, true, weapon)
            MoveId.WALK_BACK -> walkCycle(worldTime * 1.25f, false, weapon)
            MoveId.CROUCH -> crouchPose(weapon)
            MoveId.BLOCK -> guardPose(weapon)
            MoveId.JUMP -> jumpPose()
            MoveId.FLIP_FWD -> {
                val p = (moveTime / 0.52f).coerceIn(0f, 1f)
                rotatePose(crouchPose(weapon).copy(pelvis = Vec2(0f, 0.85f), head = Vec2(0.12f, 1.48f)), Vec2(0f, 0.90f), -p * 360f)
            }
            MoveId.FLIP_BACK -> {
                val p = (moveTime / 0.50f).coerceIn(0f, 1f)
                rotatePose(crouchPose(weapon).copy(pelvis = Vec2(0f, 0.85f), head = Vec2(0.12f, 1.48f)), Vec2(0f, 0.90f), p * 360f)
            }
            MoveId.ROLL_FWD -> {
                val p = (moveTime / 0.38f).coerceIn(0f, 1f)
                rotatePose(crouchPose(weapon), Vec2(0f, 0.54f), -p * 360f)
            }
            MoveId.ROLL_BACK -> {
                val p = (moveTime / 0.38f).coerceIn(0f, 1f)
                rotatePose(crouchPose(weapon), Vec2(0f, 0.54f), p * 360f)
            }
            MoveId.PUNCH_1 -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    chest = Vec2(-0.04f, 1.38f),
                    rElbow = Vec2(-0.18f, 1.34f),
                    rHand = Vec2(-0.12f, 1.54f),
                    weaponAngleDeg = 135f
                )
                val strike = base.copy(
                    pelvis = Vec2(0.16f, 0.90f),
                    chest = Vec2(0.32f, 1.37f),
                    neck = Vec2(0.36f, 1.52f),
                    head = Vec2(0.38f, 1.72f),
                    rShoulder = Vec2(0.34f, 1.41f),
                    rElbow = Vec2(0.64f, 1.42f),
                    rHand = Vec2(0.94f, 1.46f),
                    lElbow = Vec2(0.08f, 1.18f),
                    lHand = Vec2(0.24f, 1.24f),
                    rKnee = Vec2(0.46f, 0.48f),
                    rFoot = Vec2(0.56f, 0.03f),
                    lKnee = Vec2(-0.22f, 0.46f),
                    lFoot = Vec2(-0.46f, 0.03f),
                    weaponAngleDeg = 8f,
                    offWeaponAngleDeg = 160f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.PUNCH_2 -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    chest = Vec2(-0.06f, 1.36f),
                    lElbow = Vec2(-0.24f, 1.24f),
                    lHand = Vec2(-0.16f, 1.38f),
                    rHand = Vec2(0.28f, 1.40f),
                    weaponAngleDeg = 148f
                )
                val strike = base.copy(
                    pelvis = Vec2(0.18f, 0.88f),
                    chest = Vec2(0.36f, 1.34f),
                    neck = Vec2(0.40f, 1.49f),
                    head = Vec2(0.42f, 1.68f),
                    lShoulder = Vec2(0.38f, 1.36f),
                    lElbow = Vec2(0.68f, 1.34f),
                    lHand = Vec2(0.98f, 1.32f),
                    rElbow = Vec2(0.10f, 1.24f),
                    rHand = Vec2(-0.06f, 1.30f),
                    rKnee = Vec2(0.50f, 0.48f),
                    rFoot = Vec2(0.60f, 0.03f),
                    lKnee = Vec2(-0.20f, 0.45f),
                    lFoot = Vec2(-0.48f, 0.03f),
                    weaponAngleDeg = 165f,
                    offWeaponAngleDeg = -6f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.PUNCH_3, MoveId.HEAVY_SLASH -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    pelvis = Vec2(-0.10f, 0.90f),
                    chest = Vec2(-0.14f, 1.39f),
                    head = Vec2(-0.10f, 1.75f),
                    rShoulder = Vec2(-0.08f, 1.44f),
                    rElbow = Vec2(-0.16f, 1.68f),
                    rHand = Vec2(-0.22f, 1.92f),
                    lHand = Vec2(-0.12f, 1.84f),
                    weaponAngleDeg = 152f
                )
                val strike = base.copy(
                    pelvis = Vec2(0.24f, 0.84f),
                    chest = Vec2(0.42f, 1.24f),
                    neck = Vec2(0.48f, 1.38f),
                    head = Vec2(0.52f, 1.56f),
                    rShoulder = Vec2(0.44f, 1.26f),
                    rElbow = Vec2(0.74f, 1.20f),
                    rHand = Vec2(1.00f, 1.12f),
                    lShoulder = Vec2(0.32f, 1.26f),
                    lElbow = Vec2(0.56f, 1.22f),
                    lHand = Vec2(0.78f, 1.18f),
                    rKnee = Vec2(0.56f, 0.44f),
                    rFoot = Vec2(0.68f, 0.03f),
                    lKnee = Vec2(-0.16f, 0.42f),
                    lFoot = Vec2(-0.56f, 0.03f),
                    weaponAngleDeg = -28f,
                    offWeaponAngleDeg = -34f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.UPPERCUT -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = crouchPose(weapon).copy(
                    rElbow = Vec2(0.10f, 0.68f),
                    rHand = Vec2(0.24f, 0.48f),
                    weaponAngleDeg = -75f
                )
                val strike = base.copy(
                    pelvis = Vec2(0.12f, 1.06f),
                    chest = Vec2(0.18f, 1.56f),
                    neck = Vec2(0.20f, 1.72f),
                    head = Vec2(0.20f, 1.92f),
                    rShoulder = Vec2(0.20f, 1.60f),
                    rElbow = Vec2(0.40f, 1.88f),
                    rHand = Vec2(0.52f, 2.18f),
                    lElbow = Vec2(-0.04f, 1.32f),
                    lHand = Vec2(0.08f, 1.12f),
                    rKnee = Vec2(0.32f, 0.56f),
                    rFoot = Vec2(0.26f, 0.06f),
                    lKnee = Vec2(-0.16f, 0.54f),
                    lFoot = Vec2(-0.28f, 0.03f),
                    weaponAngleDeg = 76f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.AIR_SLASH -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = jumpPose().copy(rHand = Vec2(-0.10f, 1.92f), weaponAngleDeg = 140f)
                val strike = jumpPose().copy(
                    chest = Vec2(0.28f, 1.34f),
                    rElbow = Vec2(0.58f, 1.24f),
                    rHand = Vec2(0.88f, 1.10f),
                    weaponAngleDeg = -34f
                )
                when (phase) {
                    0 -> lerpPose(jumpPose(), wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, jumpPose(), k)
                }
            }
            MoveId.KICK_1 -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    pelvis = Vec2(-0.06f, 0.94f),
                    rKnee = Vec2(0.34f, 1.02f),
                    rFoot = Vec2(0.18f, 0.68f)
                )
                val strike = base.copy(
                    pelvis = Vec2(-0.08f, 0.96f),
                    chest = Vec2(-0.24f, 1.38f),
                    neck = Vec2(-0.28f, 1.54f),
                    head = Vec2(-0.28f, 1.73f),
                    lHand = Vec2(0.16f, 1.34f),
                    rHand = Vec2(-0.34f, 1.24f),
                    lHip = Vec2(-0.12f, 0.92f),
                    lKnee = Vec2(-0.14f, 0.48f),
                    lFoot = Vec2(-0.18f, 0.03f),
                    rHip = Vec2(0.06f, 0.96f),
                    rKnee = Vec2(0.56f, 1.04f),
                    rFoot = Vec2(1.06f, 1.08f),
                    weaponAngleDeg = -110f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.KICK_2 -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    pelvis = Vec2(-0.06f, 0.96f),
                    chest = Vec2(-0.26f, 1.34f),
                    rKnee = Vec2(0.28f, 1.18f),
                    rFoot = Vec2(0.06f, 0.88f)
                )
                val strike = base.copy(
                    pelvis = Vec2(-0.10f, 0.98f),
                    chest = Vec2(-0.36f, 1.30f),
                    neck = Vec2(-0.42f, 1.44f),
                    head = Vec2(-0.44f, 1.62f),
                    lHand = Vec2(0.04f, 1.20f),
                    rHand = Vec2(-0.46f, 1.12f),
                    lHip = Vec2(-0.14f, 0.92f),
                    lKnee = Vec2(-0.16f, 0.48f),
                    lFoot = Vec2(-0.22f, 0.03f),
                    rHip = Vec2(0.06f, 1.02f),
                    rKnee = Vec2(0.52f, 1.34f),
                    rFoot = Vec2(0.98f, 1.68f),
                    weaponAngleDeg = -132f
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.PUSH_KICK -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = base.copy(
                    chest = Vec2(-0.24f, 1.36f),
                    rKnee = Vec2(0.24f, 1.12f),
                    rFoot = Vec2(0.08f, 0.84f)
                )
                val strike = base.copy(
                    pelvis = Vec2(0.04f, 0.92f),
                    chest = Vec2(-0.22f, 1.34f),
                    head = Vec2(-0.28f, 1.70f),
                    lFoot = Vec2(-0.28f, 0.03f),
                    lKnee = Vec2(-0.12f, 0.48f),
                    rHip = Vec2(0.14f, 0.96f),
                    rKnee = Vec2(0.66f, 1.02f),
                    rFoot = Vec2(1.18f, 1.10f),
                    rHand = Vec2(-0.28f, 1.26f),
                    lHand = Vec2(0.18f, 1.24f)
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, base, k)
                }
            }
            MoveId.SWEEP -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val wind = crouchPose(weapon).copy(
                    pelvis = Vec2(-0.12f, 0.44f),
                    lHand = Vec2(-0.34f, 0.08f),
                    rHand = Vec2(0.14f, 0.36f)
                )
                val strike = crouchPose(weapon).copy(
                    pelvis = Vec2(-0.08f, 0.36f),
                    chest = Vec2(-0.26f, 0.72f),
                    neck = Vec2(-0.30f, 0.86f),
                    head = Vec2(-0.30f, 1.04f),
                    lShoulder = Vec2(-0.32f, 0.68f),
                    lElbow = Vec2(-0.42f, 0.36f),
                    lHand = Vec2(-0.46f, 0.04f),
                    rHand = Vec2(0.08f, 0.56f),
                    lHip = Vec2(-0.10f, 0.36f),
                    lKnee = Vec2(-0.22f, 0.24f),
                    lFoot = Vec2(-0.10f, 0.03f),
                    rHip = Vec2(0.06f, 0.34f),
                    rKnee = Vec2(0.56f, 0.18f),
                    rFoot = Vec2(1.10f, 0.09f)
                )
                when (phase) {
                    0 -> lerpPose(base, wind, k)
                    1 -> lerpPose(wind, strike, k)
                    else -> lerpPose(strike, crouchPose(weapon), k)
                }
            }
            MoveId.FLYING_KICK -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val strike = FighterPose(
                    pelvis = Vec2(0f, 0.94f),
                    chest = Vec2(-0.38f, 1.18f),
                    neck = Vec2(-0.48f, 1.28f),
                    head = Vec2(-0.56f, 1.44f),
                    lShoulder = Vec2(-0.44f, 1.16f),
                    lElbow = Vec2(-0.62f, 1.02f),
                    lHand = Vec2(-0.42f, 0.92f),
                    rShoulder = Vec2(-0.30f, 1.20f),
                    rElbow = Vec2(-0.12f, 1.08f),
                    rHand = Vec2(0.16f, 1.18f),
                    lHip = Vec2(-0.06f, 0.90f),
                    lKnee = Vec2(0.24f, 0.68f),
                    lFoot = Vec2(-0.02f, 0.42f),
                    rHip = Vec2(0.12f, 0.94f),
                    rKnee = Vec2(0.64f, 0.96f),
                    rFoot = Vec2(1.14f, 0.92f),
                    weaponAngleDeg = -140f
                )
                when (phase) {
                    0 -> lerpPose(jumpPose(), strike, k)
                    1 -> strike
                    else -> lerpPose(strike, jumpPose(), k)
                }
            }
            MoveId.THROW_SLAM -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val grab = base.copy(
                    chest = Vec2(0.28f, 1.28f),
                    lElbow = Vec2(0.50f, 1.28f),
                    lHand = Vec2(0.76f, 1.38f),
                    rElbow = Vec2(0.52f, 1.24f),
                    rHand = Vec2(0.78f, 1.36f)
                )
                val slam = base.copy(
                    pelvis = Vec2(0.06f, 0.78f),
                    chest = Vec2(-0.26f, 1.24f),
                    head = Vec2(-0.34f, 1.56f),
                    lHand = Vec2(-0.56f, 1.58f),
                    rHand = Vec2(-0.48f, 1.66f),
                    rKnee = Vec2(0.46f, 0.42f),
                    rFoot = Vec2(0.56f, 0.03f)
                )
                when (phase) {
                    0 -> lerpPose(base, grab, k)
                    1 -> lerpPose(grab, slam, k)
                    else -> lerpPose(slam, base, k)
                }
            }
            MoveId.SHADOW_DASH -> {
                val (phase, k) = attackPhase(moveTime, spec!!.startup, spec.active, spec.recovery)
                val coil = crouchPose(weapon).copy(
                    pelvis = Vec2(-0.18f, 0.62f),
                    chest = Vec2(0.18f, 0.96f),
                    rElbow = Vec2(-0.22f, 0.92f),
                    rHand = Vec2(-0.34f, 0.98f),
                    weaponAngleDeg = 175f
                )
                val rush = base.copy(
                    pelvis = Vec2(0.24f, 0.78f),
                    chest = Vec2(0.58f, 1.06f),
                    neck = Vec2(0.68f, 1.18f),
                    head = Vec2(0.76f, 1.34f),
                    rShoulder = Vec2(0.60f, 1.08f),
                    rElbow = Vec2(0.88f, 1.06f),
                    rHand = Vec2(1.16f, 1.04f),
                    lElbow = Vec2(0.26f, 0.96f),
                    lHand = Vec2(-0.08f, 1.02f),
                    lKnee = Vec2(-0.24f, 0.46f),
                    lFoot = Vec2(-0.66f, 0.04f),
                    rKnee = Vec2(0.54f, 0.42f),
                    rFoot = Vec2(0.72f, 0.03f),
                    weaponAngleDeg = 0f
                )
                when (phase) {
                    0 -> lerpPose(base, coil, k)
                    1 -> lerpPose(coil, rush, k)
                    else -> lerpPose(rush, base, k)
                }
            }
            MoveId.HIT_STUN_HIGH -> base.copy(
                pelvis = Vec2(-0.10f, 0.88f),
                chest = Vec2(-0.28f, 1.32f),
                neck = Vec2(-0.38f, 1.46f),
                head = Vec2(-0.46f, 1.64f),
                lHand = Vec2(-0.04f, 1.24f),
                rHand = Vec2(0.06f, 1.16f),
                lFoot = Vec2(-0.46f, 0.03f),
                rFoot = Vec2(0.22f, 0.04f),
                weaponAngleDeg = -135f
            )
            MoveId.HIT_STUN_LOW -> base.copy(
                pelvis = Vec2(-0.14f, 0.78f),
                chest = Vec2(0.14f, 1.16f),
                neck = Vec2(0.20f, 1.28f),
                head = Vec2(0.26f, 1.44f),
                lHand = Vec2(0.24f, 0.92f),
                rHand = Vec2(0.28f, 0.90f),
                weaponAngleDeg = -75f
            )
            MoveId.KNOCKDOWN -> FighterPose(
                pelvis = Vec2(-0.06f, 0.22f),
                chest = Vec2(-0.48f, 0.20f),
                neck = Vec2(-0.62f, 0.24f),
                head = Vec2(-0.78f, 0.28f),
                lShoulder = Vec2(-0.50f, 0.22f),
                lElbow = Vec2(-0.72f, 0.14f),
                lHand = Vec2(-0.92f, 0.10f),
                rShoulder = Vec2(-0.46f, 0.20f),
                rElbow = Vec2(-0.32f, 0.09f),
                rHand = Vec2(-0.08f, 0.08f),
                lHip = Vec2(-0.06f, 0.22f),
                lKnee = Vec2(0.30f, 0.24f),
                lFoot = Vec2(0.68f, 0.10f),
                rHip = Vec2(-0.02f, 0.20f),
                rKnee = Vec2(0.34f, 0.18f),
                rFoot = Vec2(0.76f, 0.06f),
                weaponAngleDeg = -168f
            )
            MoveId.GET_UP -> {
                val p = easeInOut((moveTime / 0.42f).coerceIn(0f, 1f))
                lerpPose(evaluatePose(MoveId.KNOCKDOWN, 0f, worldTime, weapon), base, p)
            }
            MoveId.VICTORY -> {
                val salute = base.copy(
                    pelvis = Vec2(0f, 0.95f),
                    chest = Vec2(0.02f, 1.44f),
                    head = Vec2(0.04f, 1.80f),
                    lElbow = Vec2(-0.14f, 1.24f),
                    lHand = Vec2(0.18f, 1.38f),
                    rShoulder = Vec2(0.14f, 1.46f),
                    rElbow = Vec2(0.28f, 1.66f),
                    rHand = Vec2(0.18f, 1.88f),
                    lKnee = Vec2(-0.16f, 0.48f),
                    lFoot = Vec2(-0.26f, 0.03f),
                    rKnee = Vec2(0.18f, 0.48f),
                    rFoot = Vec2(0.26f, 0.03f),
                    weaponAngleDeg = 94f
                )
                lerpPose(base, salute, easeOutCubic((moveTime / 0.55f).coerceIn(0f, 1f)))
            }
        }
    }

    fun getWeaponTipLocal(pose: FighterPose, weapon: WeaponType): Pair<Vec2, Vec2> {
        val hand = pose.rHand
        val rad = Math.toRadians(pose.weaponAngleDeg.toDouble()).toFloat()
        val dx = cos(rad)
        val dy = sin(rad)
        return when (weapon) {
            WeaponType.FISTS -> hand to (hand + Vec2(dx * 0.14f, dy * 0.14f))
            WeaponType.KATANA -> (hand - Vec2(dx * 0.14f, dy * 0.14f)) to (hand + Vec2(dx * 1.12f, dy * 1.12f))
            WeaponType.BO_STAFF -> (hand - Vec2(dx * 0.72f, dy * 0.72f)) to (hand + Vec2(dx * 1.18f, dy * 1.18f))
            WeaponType.TWIN_SAI -> hand to (hand + Vec2(dx * 0.56f, dy * 0.56f))
        }
    }
}
