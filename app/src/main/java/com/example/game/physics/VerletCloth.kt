package com.example.game.physics

import com.example.game.model.FighterPose
import com.example.game.model.Vec2
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Multi-node Verlet chain for flowing headbands, scarf tails, and ribbon sashes.
 */
class VerletScarf(private val nodeCount: Int = 9, private val segLen: Float = 0.088f) {
    val nodes = Array(nodeCount) { Vec2(0f, 1.8f) }
    private val prev = Array(nodeCount) { Vec2(0f, 1.8f) }

    fun reset(anchor: Vec2, facing: Float) {
        for (i in 0 until nodeCount) {
            val p = Vec2(anchor.x - facing * i * segLen * 0.8f, anchor.y - i * segLen * 0.25f)
            nodes[i] = p
            prev[i] = p
        }
    }

    fun step(anchor: Vec2, facing: Float, time: Float, dt: Float, extraWindX: Float = 0f) {
        nodes[0] = anchor
        prev[0] = anchor
        val damping = 0.91f
        val gravity = -4.2f
        val dt2 = dt * dt

        for (i in 1 until nodeCount) {
            val cur = nodes[i]
            val old = prev[i]
            val vx = (cur.x - old.x) * damping
            val vy = (cur.y - old.y) * damping
            val flutter = sin(time * 9.5f - i * 0.9f) * 3.8f
            val windX = (-facing * 3.1f) + extraWindX + sin(time * 3.2f + i * 0.5f) * 1.4f
            prev[i] = cur
            nodes[i] = Vec2(
                cur.x + vx + windX * dt2,
                cur.y + vy + (gravity + flutter * 0.45f) * dt2
            )
        }

        repeat(4) {
            nodes[0] = anchor
            for (i in 0 until nodeCount - 1) {
                val a = nodes[i]
                val b = nodes[i + 1]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1e-5f)
                val diff = (dist - segLen) / dist
                if (i == 0) {
                    nodes[i + 1] = Vec2(b.x - dx * diff, b.y - dy * diff)
                } else {
                    nodes[i] = Vec2(a.x + dx * diff * 0.5f, a.y + dy * diff * 0.5f)
                    nodes[i + 1] = Vec2(b.x - dx * diff * 0.5f, b.y - dy * diff * 0.5f)
                }
            }
            for (i in 1 until nodeCount) {
                if (nodes[i].y < 0.03f) {
                    nodes[i] = Vec2(nodes[i].x, 0.03f)
                }
            }
        }
    }
}

/**
 * Full 11-node Verlet constraint ragdoll skeleton for realistic KO collapses and floor bounces.
 */
class VerletRagdoll {
    private data class Bone(val a: Int, val b: Int, val length: Float, val stiffness: Float = 1f)

    // 0: pelvis, 1: chest, 2: head, 3: lElbow, 4: lHand, 5: rElbow, 6: rHand,
    // 7: lKnee, 8: lFoot, 9: rKnee, 10: rFoot
    private val nodes = Array(11) { Vec2() }
    private val prev = Array(11) { Vec2() }
    private val bones = ArrayList<Bone>(14)
    var active: Boolean = false
        private set

    fun activate(
        worldX: Float,
        worldY: Float,
        facing: Float,
        scale: Float,
        pose: FighterPose,
        impulseX: Float,
        impulseY: Float
    ) {
        fun toWorld(v: Vec2) = Vec2(worldX + v.x * facing * scale, worldY + v.y * scale)
        val pts = arrayOf(
            toWorld(pose.pelvis),
            toWorld(pose.chest),
            toWorld(pose.head),
            toWorld(pose.lElbow),
            toWorld(pose.lHand),
            toWorld(pose.rElbow),
            toWorld(pose.rHand),
            toWorld(pose.lKnee),
            toWorld(pose.lFoot),
            toWorld(pose.rKnee),
            toWorld(pose.rFoot)
        )
        val dtSeed = 1f / 120f
        for (i in nodes.indices) {
            nodes[i] = pts[i]
            val headSpin = if (i == 2) 1.32f else if (i == 1) 1.15f else if (i == 0) 0.92f else 0.78f
            val liftBias = if (i == 2 || i == 1) 1.25f else 0.9f
            val vx = impulseX * headSpin
            val vy = impulseY * liftBias
            prev[i] = Vec2(pts[i].x - vx * dtSeed, pts[i].y - vy * dtSeed)
        }

        bones.clear()
        fun addBone(a: Int, b: Int, stiffness: Float = 1f) {
            val d = (pts[b] - pts[a]).length().coerceAtLeast(0.12f)
            bones.add(Bone(a, b, d, stiffness))
        }
        addBone(0, 1, 1.0f)   // spine
        addBone(1, 2, 1.0f)   // neck-head
        addBone(1, 3, 0.95f)  // l upper arm
        addBone(3, 4, 0.95f)  // l forearm
        addBone(1, 5, 0.95f)  // r upper arm
        addBone(5, 6, 0.95f)  // r forearm
        addBone(0, 7, 0.98f)  // l thigh
        addBone(7, 8, 0.98f)  // l shin
        addBone(0, 9, 0.98f)  // r thigh
        addBone(9, 10, 0.98f) // r shin
        // Soft posture braces so body doesn't fold infinitely
        addBone(0, 2, 0.28f)
        addBone(7, 9, 0.14f)
        active = true
    }

    fun deactivate() {
        active = false
    }

    fun step(dt: Float, arenaHalfWidth: Float) {
        if (!active) return
        val dt2 = dt * dt
        val gravity = -22.5f
        val airDrag = 0.992f

        for (i in nodes.indices) {
            val cur = nodes[i]
            val old = prev[i]
            val vx = (cur.x - old.x) * airDrag
            val vy = (cur.y - old.y) * airDrag
            prev[i] = cur
            nodes[i] = Vec2(cur.x + vx, cur.y + vy + gravity * dt2)
        }

        repeat(6) {
            for (bone in bones) {
                val a = nodes[bone.a]
                val b = nodes[bone.b]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1e-5f)
                val diff = ((dist - bone.length) / dist) * 0.5f * bone.stiffness
                nodes[bone.a] = Vec2(a.x + dx * diff, a.y + dy * diff)
                nodes[bone.b] = Vec2(b.x - dx * diff, b.y - dy * diff)
            }

            // Ground & arena wall collision with bounce restitution and friction
            for (i in nodes.indices) {
                val radius = if (i == 2) 0.13f else if (i == 1) 0.11f else 0.06f
                var x = nodes[i].x
                var y = nodes[i].y
                var oldX = prev[i].x
                var oldY = prev[i].y

                if (y < radius) {
                    val vy = y - oldY
                    val vx = x - oldX
                    y = radius
                    // Dampen bounce realistically
                    val bounce = if (kotlin.math.abs(vy) > 0.015f) -vy * 0.28f else 0f
                    oldY = y - bounce
                    oldX = x - vx * 0.68f
                }
                if (x < -arenaHalfWidth) {
                    val vx = x - oldX
                    x = -arenaHalfWidth
                    oldX = x + vx * 0.35f
                } else if (x > arenaHalfWidth) {
                    val vx = x - oldX
                    x = arenaHalfWidth
                    oldX = x + vx * 0.35f
                }
                nodes[i] = Vec2(x, y)
                prev[i] = Vec2(oldX, oldY)
            }
        }
    }

    fun toLocalPose(worldX: Float, worldY: Float, facing: Float, scale: Float): FighterPose {
        fun local(i: Int): Vec2 {
            val n = nodes[i]
            return Vec2(((n.x - worldX) * facing) / scale, (n.y - worldY) / scale)
        }
        val pelvis = local(0)
        val chest = local(1)
        val head = local(2)
        val neck = Vec2(chest.x + (head.x - chest.x) * 0.45f, chest.y + (head.y - chest.y) * 0.45f)
        val lShoulder = Vec2(chest.x - 0.06f, chest.y + 0.03f)
        val rShoulder = Vec2(chest.x + 0.06f, chest.y + 0.03f)
        val lHip = Vec2(pelvis.x - 0.04f, pelvis.y - 0.02f)
        val rHip = Vec2(pelvis.x + 0.04f, pelvis.y - 0.02f)
        val rElbow = local(5)
        val rHand = local(6)
        val weaponAngle = Math.toDegrees(kotlin.math.atan2((rHand.y - rElbow.y).toDouble(), (rHand.x - rElbow.x).toDouble())).toFloat()
        return FighterPose(
            pelvis = pelvis,
            chest = chest,
            neck = neck,
            head = head,
            lShoulder = lShoulder,
            lElbow = local(3),
            lHand = local(4),
            rShoulder = rShoulder,
            rElbow = rElbow,
            rHand = rHand,
            lHip = lHip,
            lKnee = local(7),
            lFoot = local(8),
            rHip = rHip,
            rKnee = local(9),
            rFoot = local(10),
            weaponAngleDeg = weaponAngle
        )
    }

    val pelvisWorld: Vec2 get() = nodes[0]
    val headWorld: Vec2 get() = nodes[2]
}
