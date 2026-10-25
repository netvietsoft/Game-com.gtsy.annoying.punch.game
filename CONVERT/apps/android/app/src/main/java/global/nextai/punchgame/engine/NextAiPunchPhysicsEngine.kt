package global.nextai.punchgame.engine

import global.nextai.punchgame.model.BreakablePropInstance
import global.nextai.punchgame.model.BreakablePropType
import global.nextai.punchgame.model.PunchWeaponType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * NextAI 60FPS Elastic Arm IK (VRIK), Ragdoll Physics, Mech-Spider 6-Leg Solver & PuzzleFill Engine
 * Pure Kotlin deterministic math & physics simulation for Android Compose Canvas & JUnit verification.
 */

data class Vec2(val x: Float, val y: Float) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float) = Vec2(x * scalar, y * scalar)
    fun length(): Float = hypot(x.toDouble(), y.toDouble()).toFloat()
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 0.0001f) Vec2(x / len, y / len) else Vec2(0f, -1f)
    }
}

data class RagdollNode(
    val name: String,
    var x: Float,
    var y: Float,
    val baseOffsetX: Float,
    val baseOffsetY: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float = 18f
)

data class FlyingParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val colorHex: Long,
    val isTooth: Boolean = false,
    var life: Float = 1.0f
)

data class MechSpiderLegJoint(
    val legIndex: Int,
    val side: Int, // -1 left, +1 right
    var hipX: Float,
    var hipY: Float,
    var kneeX: Float,
    var kneeY: Float,
    var footX: Float,
    var footY: Float,
    var armorHp: Float = 60f,
    var isSevered: Boolean = false
)

data class PuzzlePipeSegment(
    val index: Int,
    val label: String,
    var fillProgress: Float = 0f,
    val fillSpeed: Float = 0.55f,
    var hazardPhase: Float = 0f
)

class NextAiPunchPhysicsEngine(
    var punchForceNormal: Float = 42.5f,
    var punchForceAfterDeath: Float = 70.0f
) {
    var arenaWidth: Float = 800f
    var arenaHeight: Float = 900f

    // Elastic Arm IK (Shoulder -> Control1 -> Control2 -> Fist/Weapon Tip)
    var shoulderPos = Vec2(400f, 820f)
    var fistPos = Vec2(400f, 680f)
    var fistTarget = Vec2(400f, 680f)
    var isPunching = false
    var punchPhase = 0f // 0 = idle, 0..0.5 = extending, 0.5..1.0 = retracting

    // Ragdoll Character State
    var ragdollAnchorX = 400f
    var ragdollAnchorY = 340f
    var ragdollMaxHp = 135f
    var ragdollHp = 135f
    var isRagdollKo = false
    var isFrozen = false
    var isDissolved = false
    var teethKnockedOut = 0
    var comboCount = 0
    var score = 0
    var cameraShakeIntensity = 0f
    var customBubbleText = "PUNCH ME!"

    val ragdollNodes: MutableList<RagdollNode> = mutableListOf()
    val props: MutableList<BreakablePropInstance> = mutableListOf()
    val particles: MutableList<FlyingParticle> = mutableListOf()

    // Mode 2: Mech-Spider Boss State
    var spiderCoreX = 400f
    var spiderCoreY = 310f
    var spiderCoreHp = 360f
    var spiderMaxHp = 360f
    var spiderTime = 0f
    val spiderLegs: MutableList<MechSpiderLegJoint> = mutableListOf()

    // Mode 3: PuzzleFill Bonus State
    var isFillingTube = false
    var puzzleGateAngle = 0f
    var puzzleOverloadCount = 0
    val puzzleSegments: MutableList<PuzzlePipeSegment> = mutableListOf()

    init {
        resetStage(levelNumber = 1, maxHp = 135f, propTypes = listOf(
            BreakablePropType.EXPLOSIVE_BARREL,
            BreakablePropType.BREAKABLE_GLASS,
            BreakablePropType.CRYO_ICE_BLOCK,
            BreakablePropType.POP_BALLOON
        ))
        resetMechSpiderStage(levelNumber = 1)
        resetPuzzleFillStage(levelNumber = 1)
    }

    /**
     * Cubic Bezier curve evaluation matching LineSmooth.GetBezierPoint / BezierCurve.CalculateBezier
     */
    fun computeBezierPoint(t: Float, p0: Vec2, p1: Vec2, p2: Vec2, p3: Vec2): Vec2 {
        val u = 1f - t
        val tt = t * t
        val uu = u * u
        val uuu = uu * u
        val ttt = tt * t

        val x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x
        val y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
        return Vec2(x, y)
    }

    fun getElasticArmCurvePoints(segments: Int = 16): List<Vec2> {
        val dx = fistPos.x - shoulderPos.x
        val dy = fistPos.y - shoulderPos.y
        val curveBend = (dx * 0.38f).coerceIn(-160f, 160f)
        val p1 = Vec2(shoulderPos.x - curveBend * 0.6f, shoulderPos.y + dy * 0.33f)
        val p2 = Vec2(shoulderPos.x + dx * 0.65f + curveBend, shoulderPos.y + dy * 0.68f)
        return (0..segments).map { i ->
            val t = i.toFloat() / segments.toFloat()
            computeBezierPoint(t, shoulderPos, p1, p2, fistPos)
        }
    }

    fun resetStage(levelNumber: Int, maxHp: Float, propTypes: List<BreakablePropType>) {
        ragdollAnchorX = arenaWidth * 0.5f
        ragdollAnchorY = arenaHeight * 0.36f
        ragdollMaxHp = maxHp
        ragdollHp = maxHp
        isRagdollKo = false
        isFrozen = false
        isDissolved = false
        teethKnockedOut = 0
        comboCount = 0
        cameraShakeIntensity = 0f

        shoulderPos = Vec2(arenaWidth * 0.5f, arenaHeight * 0.88f)
        fistPos = Vec2(arenaWidth * 0.5f, arenaHeight * 0.72f)
        fistTarget = fistPos
        isPunching = false
        punchPhase = 0f

        ragdollNodes.clear()
        // 8 anatomical ragdoll nodes around anchor
        ragdollNodes.add(RagdollNode("HEAD", ragdollAnchorX, ragdollAnchorY - 78f, 0f, -78f, radius = 38f))
        ragdollNodes.add(RagdollNode("NECK", ragdollAnchorX, ragdollAnchorY - 34f, 0f, -34f, radius = 16f))
        ragdollNodes.add(RagdollNode("TORSO", ragdollAnchorX, ragdollAnchorY + 12f, 0f, 12f, radius = 34f))
        ragdollNodes.add(RagdollNode("PELVIS", ragdollAnchorX, ragdollAnchorY + 62f, 0f, 62f, radius = 26f))
        ragdollNodes.add(RagdollNode("LEFT_HAND", ragdollAnchorX - 68f, ragdollAnchorY + 6f, -68f, 6f, radius = 18f))
        ragdollNodes.add(RagdollNode("RIGHT_HAND", ragdollAnchorX + 68f, ragdollAnchorY + 6f, 68f, 6f, radius = 18f))
        ragdollNodes.add(RagdollNode("LEFT_FOOT", ragdollAnchorX - 36f, ragdollAnchorY + 132f, -36f, 132f, radius = 19f))
        ragdollNodes.add(RagdollNode("RIGHT_FOOT", ragdollAnchorX + 36f, ragdollAnchorY + 132f, 36f, 132f, radius = 19f))

        props.clear()
        val positions = listOf(
            Vec2(arenaWidth * 0.20f, arenaHeight * 0.38f),
            Vec2(arenaWidth * 0.80f, arenaHeight * 0.38f),
            Vec2(arenaWidth * 0.24f, arenaHeight * 0.54f),
            Vec2(arenaWidth * 0.76f, arenaHeight * 0.54f)
        )
        propTypes.forEachIndexed { idx, pType ->
            val pos = positions[idx % positions.size]
            props.add(BreakablePropInstance(id = idx + 1, type = pType, x = pos.x, y = pos.y))
        }
        particles.clear()
    }

    /**
     * Triggers an elastic punch or weapon strike towards (targetX, targetY).
     * Returns true if a direct ragdoll or prop hit occurred immediately.
     */
    fun triggerPunchStrike(targetX: Float, targetY: Float, weapon: PunchWeaponType): Boolean {
        fistTarget = Vec2(
            targetX.coerceIn(40f, arenaWidth - 40f),
            targetY.coerceIn(60f, arenaHeight - 80f)
        )
        isPunching = true
        punchPhase = 0.01f
        fistPos = fistTarget

        var hitDetected = false
        val dir = (fistTarget - shoulderPos).normalized()
        val effectiveForce = (if (isRagdollKo) punchForceAfterDeath else punchForceNormal) * weapon.forceMultiplier

        // Check Ragdoll Node hits
        for (node in ragdollNodes) {
            val dist = hypot((node.x - fistTarget.x).toDouble(), (node.y - fistTarget.y).toDouble()).toFloat()
            val hitRadius = node.radius + 54f
            if (dist <= hitRadius) {
                hitDetected = true
                val isHeadshot = node.name == "HEAD"
                val damage = (26f * weapon.forceMultiplier) * (if (isHeadshot) 1.5f else 1.0f)
                ragdollHp = max(0f, ragdollHp - damage)

                node.vx += dir.x * effectiveForce * (if (isHeadshot) 1.35f else 1.0f)
                node.vy += dir.y * effectiveForce - 12f

                // Propagate impulse to neighboring ragdoll joints
                ragdollNodes.forEach { other ->
                    if (other !== node) {
                        other.vx += dir.x * effectiveForce * 0.55f
                        other.vy += dir.y * effectiveForce * 0.55f - 6f
                    }
                }

                comboCount += 1
                score += (damage.toInt() * 4) + comboCount * 10
                cameraShakeIntensity = min(28f, 9f * weapon.forceMultiplier)

                if (weapon == PunchWeaponType.FREEZE_RAY) {
                    isFrozen = true
                } else if (weapon == PunchWeaponType.ACID_LIGHTNING) {
                    isDissolved = true
                }

                if (isHeadshot && teethKnockedOut < 6) {
                    teethKnockedOut += 1
                    spawnHitParticles(node.x, node.y, weapon.colorHex, spawnTooth = true)
                } else {
                    spawnHitParticles(node.x, node.y, weapon.colorHex, spawnTooth = false)
                }

                if (ragdollHp <= 0f) {
                    isRagdollKo = true
                }
                break
            }
        }

        // Check Breakable Prop hits
        props.forEach { prop ->
            if (!prop.isBroken) {
                val distToFist = hypot((prop.x - fistTarget.x).toDouble(), (prop.y - fistTarget.y).toDouble()).toFloat()
                if (distToFist <= prop.type.radius + 48f) {
                    detonateOrBreakProp(prop, weapon)
                    hitDetected = true
                }
            }
        }

        return hitDetected
    }

    private fun detonateOrBreakProp(prop: BreakablePropInstance, weapon: PunchWeaponType) {
        if (prop.isBroken) return
        prop.isBroken = true
        score += prop.type.bonusScore
        spawnHitParticles(prop.x, prop.y, prop.type.colorHex, spawnTooth = false)

        when (prop.type) {
            BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.FIRE_TANK -> {
                cameraShakeIntensity = 26f
                // Radial blast wave hits ragdoll!
                val head = ragdollNodes.firstOrNull()
                if (head != null) {
                    val dx = head.x - prop.x
                    val dy = head.y - prop.y
                    val dist = max(20f, hypot(dx.toDouble(), dy.toDouble()).toFloat())
                    if (dist < 320f) {
                        val blastDamage = if (prop.type == BreakablePropType.FIRE_TANK) 55f else 42f
                        ragdollHp = max(0f, ragdollHp - blastDamage)
                        if (ragdollHp <= 0f) isRagdollKo = true
                        ragdollNodes.forEach { n ->
                            n.vx += (dx / dist) * punchForceAfterDeath * 0.9f
                            n.vy += (dy / dist) * punchForceAfterDeath * 0.9f - 18f
                        }
                    }
                }
            }
            BreakablePropType.CRYO_ICE_BLOCK -> {
                isFrozen = true
                ragdollHp = max(0f, ragdollHp - 20f)
                if (ragdollHp <= 0f) isRagdollKo = true
            }
            BreakablePropType.BREAKABLE_GLASS, BreakablePropType.POP_BALLOON -> {
                ragdollHp = max(0f, ragdollHp - 15f)
                if (ragdollHp <= 0f) isRagdollKo = true
            }
        }
    }

    private fun spawnHitParticles(cx: Float, cy: Float, colorHex: Long, spawnTooth: Boolean) {
        if (spawnTooth) {
            particles.add(
                FlyingParticle(
                    x = cx,
                    y = cy,
                    vx = -14f - (particles.size % 7),
                    vy = -16f,
                    colorHex = 0xFFFFFFFF,
                    isTooth = true,
                    life = 1.0f
                )
            )
        }
        for (i in 0 until 8) {
            val angle = (i * (PI / 4.0)).toFloat()
            val speed = 6f + (i % 3) * 4f
            particles.add(
                FlyingParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 4f,
                    colorHex = colorHex,
                    isTooth = false,
                    life = 1.0f
                )
            )
        }
        while (particles.size > 96) {
            particles.removeAt(0)
        }
    }

    /**
     * Steps the physics simulation by dtSeconds (typically ~0.016s for 60FPS).
     */
    fun stepPhysics(dtSeconds: Float, activeWeapon: PunchWeaponType = PunchWeaponType.BOXING_GLOVE) {
        val dt = dtSeconds.coerceIn(0.001f, 0.05f)

        // Update Elastic Arm retraction
        if (isPunching) {
            punchPhase += dt * 3.8f
            if (punchPhase >= 1f) {
                punchPhase = 0f
                isPunching = false
                fistPos = Vec2(shoulderPos.x, shoulderPos.y - 130f)
            } else if (punchPhase > 0.35f) {
                val t = ((punchPhase - 0.35f) / 0.65f).coerceIn(0f, 1f)
                val restPos = Vec2(shoulderPos.x, shoulderPos.y - 130f)
                fistPos = Vec2(
                    fistTarget.x + (restPos.x - fistTarget.x) * t,
                    fistTarget.y + (restPos.y - fistTarget.y) * t
                )
            }
        }

        // Update Ragdoll spring-damper physics
        val stiffness = if (isRagdollKo) 2.2f else if (isFrozen) 18.0f else 9.5f
        val damping = if (isFrozen) 0.72f else 0.86f
        val gravity = if (isRagdollKo) 28f else 4f

        ragdollNodes.forEach { node ->
            val targetX = ragdollAnchorX + node.baseOffsetX
            val targetY = ragdollAnchorY + node.baseOffsetY + (if (isRagdollKo) 95f else 0f)
            val ax = (targetX - node.x) * stiffness
            val ay = (targetY - node.y) * stiffness + gravity

            node.vx = (node.vx + ax * dt) * damping
            node.vy = (node.vy + ay * dt) * damping
            node.x = (node.x + node.vx).coerceIn(45f, arenaWidth - 45f)
            node.y = (node.y + node.vy).coerceIn(55f, arenaHeight - 130f)

            // Check if flying ragdoll body slams into any unbroken prop
            props.forEach { prop ->
                if (!prop.isBroken) {
                    val d = hypot((node.x - prop.x).toDouble(), (node.y - prop.y).toDouble()).toFloat()
                    if (d <= node.radius + prop.type.radius && hypot(node.vx.toDouble(), node.vy.toDouble()) > 6.0) {
                        detonateOrBreakProp(prop, activeWeapon)
                    }
                }
            }
        }

        // Decay camera shake
        cameraShakeIntensity = max(0f, cameraShakeIntensity - dt * 45f)

        // Update flying particles & teeth
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.65f // gravity
            p.life -= dt * 1.35f
            if (p.life <= 0f) {
                iter.remove()
            }
        }
    }

    // ========================================================================
    // MODE 2: MECH-SPIDER & GADGET TAKEDOWN STAGES (MechSpiderController)
    // ========================================================================
    fun resetMechSpiderStage(levelNumber: Int) {
        spiderCoreX = arenaWidth * 0.5f
        spiderCoreY = arenaHeight * 0.34f
        spiderMaxHp = 300f + levelNumber * 60f
        spiderCoreHp = spiderMaxHp
        spiderTime = 0f
        spiderLegs.clear()

        for (i in 0 until 6) {
            val side = if (i % 2 == 0) -1 else 1
            val row = i / 2 // 0, 1, 2
            val hipX = spiderCoreX + side * 44f
            val hipY = spiderCoreY + (row - 1) * 28f
            val kneeX = hipX + side * 72f
            val kneeY = hipY - 34f + row * 18f
            val footX = kneeX + side * 62f
            val footY = kneeY + 75f
            spiderLegs.add(
                MechSpiderLegJoint(
                    legIndex = i,
                    side = side,
                    hipX = hipX,
                    hipY = hipY,
                    kneeX = kneeX,
                    kneeY = kneeY,
                    footX = footX,
                    footY = footY,
                    armorHp = 55f + levelNumber * 10f,
                    isSevered = false
                )
            )
        }
    }

    fun stepMechSpider(dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0.001f, 0.05f)
        spiderTime += dt * 3.2f
        val activeLegs = spiderLegs.count { !it.isSevered }
        val mobilityFactor = activeLegs / 6f

        spiderCoreX = (arenaWidth * 0.5f) + sin(spiderTime * 0.8f) * 110f * mobilityFactor
        spiderCoreY = (arenaHeight * 0.34f) + cos(spiderTime * 1.3f) * 28f * mobilityFactor

        spiderLegs.forEach { leg ->
            val row = leg.legIndex / 2
            leg.hipX = spiderCoreX + leg.side * 44f
            leg.hipY = spiderCoreY + (row - 1) * 28f
            if (!leg.isSevered) {
                val phase = spiderTime * 2.4f + leg.legIndex * (PI.toFloat() / 3f)
                val stepLift = max(0f, sin(phase)) * 22f
                leg.kneeX = leg.hipX + leg.side * (72f + cos(phase) * 14f)
                leg.kneeY = leg.hipY - 30f + (row - 1) * 20f - stepLift
                leg.footX = leg.kneeX + leg.side * 58f
                leg.footY = leg.kneeY + 74f + sin(phase) * 12f
            } else {
                // Severed leg drops down limp
                leg.kneeX = leg.hipX + leg.side * 25f
                leg.kneeY = leg.hipY + 45f
                leg.footX = leg.kneeX + leg.side * 12f
                leg.footY = leg.kneeY + 55f
            }
        }
    }

    fun strikeMechSpider(targetX: Float, targetY: Float, weapon: PunchWeaponType): Boolean {
        fistTarget = Vec2(targetX, targetY)
        fistPos = fistTarget
        isPunching = true
        punchPhase = 0.01f

        var hit = false
        // Check leg joints first
        for (leg in spiderLegs) {
            if (!leg.isSevered) {
                val dKnee = hypot((leg.kneeX - targetX).toDouble(), (leg.kneeY - targetY).toDouble()).toFloat()
                val dFoot = hypot((leg.footX - targetX).toDouble(), (leg.footY - targetY).toDouble()).toFloat()
                if (min(dKnee, dFoot) <= 58f) {
                    val dmg = 34f * weapon.forceMultiplier
                    leg.armorHp = max(0f, leg.armorHp - dmg)
                    spiderCoreHp = max(0f, spiderCoreHp - dmg * 0.6f)
                    score += 120
                    cameraShakeIntensity = 16f
                    spawnHitParticles(leg.kneeX, leg.kneeY, weapon.colorHex, spawnTooth = false)
                    if (leg.armorHp <= 0f) {
                        leg.isSevered = true
                        score += 250
                    }
                    hit = true
                    break
                }
            }
        }

        // Check central Mech-Spider chassis core
        val dCore = hypot((spiderCoreX - targetX).toDouble(), (spiderCoreY - targetY).toDouble()).toFloat()
        if (dCore <= 78f) {
            val severedBonus = 1f + spiderLegs.count { it.isSevered } * 0.25f
            val dmg = 38f * weapon.forceMultiplier * severedBonus
            spiderCoreHp = max(0f, spiderCoreHp - dmg)
            score += 180
            cameraShakeIntensity = 22f
            spawnHitParticles(spiderCoreX, spiderCoreY, 0xFFFACC15, spawnTooth = false)
            hit = true
        }
        return hit
    }

    // ========================================================================
    // MODE 3: PUZZLE_FILL_BONUS MINIGAME (ShapeFiller & LevelBasedMiniGame)
    // ========================================================================
    fun resetPuzzleFillStage(levelNumber: Int) {
        isFillingTube = false
        puzzleGateAngle = 0f
        puzzleOverloadCount = 0
        puzzleSegments.clear()
        val count = 3 + (levelNumber % 2)
        for (i in 0 until count) {
            puzzleSegments.add(
                PuzzlePipeSegment(
                    index = i,
                    label = "Energy Conduit #${i + 1}",
                    fillProgress = 0f,
                    fillSpeed = 0.42f + i * 0.08f,
                    hazardPhase = i * 1.1f
                )
            )
        }
    }

    /**
     * Steps the PuzzleFill bonus minigame; returns true if all tubes reached 100%.
     */
    fun stepPuzzleFill(dtSeconds: Float, holdingFillTrigger: Boolean): Boolean {
        val dt = dtSeconds.coerceIn(0.001f, 0.05f)
        isFillingTube = holdingFillTrigger
        puzzleGateAngle = (puzzleGateAngle + dt * 135f) % 360f

        val activeSeg = puzzleSegments.firstOrNull { it.fillProgress < 1.0f } ?: return true
        // Hazard gate blocks between 155..205 degrees
        val isHazardBlocked = puzzleGateAngle in 160f..200f

        if (holdingFillTrigger) {
            if (isHazardBlocked) {
                puzzleOverloadCount += 1
                activeSeg.fillProgress = max(0f, activeSeg.fillProgress - dt * 0.65f)
                cameraShakeIntensity = 12f
            } else {
                activeSeg.fillProgress = min(1.0f, activeSeg.fillProgress + dt * activeSeg.fillSpeed)
                score += 4
            }
        }
        return puzzleSegments.all { it.fillProgress >= 1.0f }
    }

    fun isPuzzleComplete(): Boolean = puzzleSegments.isNotEmpty() && puzzleSegments.all { it.fillProgress >= 1.0f }
}
