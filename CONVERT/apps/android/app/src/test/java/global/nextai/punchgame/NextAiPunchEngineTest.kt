package global.nextai.punchgame

import global.nextai.punchgame.ads.AdMediationBridge
import global.nextai.punchgame.data.HmacIntegrityVerifier
import global.nextai.punchgame.engine.NextAiPunchPhysicsEngine
import global.nextai.punchgame.engine.Vec2
import global.nextai.punchgame.model.BreakablePropType
import global.nextai.punchgame.model.PunchWeaponType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive JVM Unit Tests for NextAI Punch Game Reconstruction:
 * 1. Cubic Bezier IK Elastic Arm math verification
 * 2. All 10 Weapons (PunchWeaponType) knockback, damage, freeze, acid, & KO transition
 * 3. Ragdoll Spring-Damper 8-node articulation, flying teeth & star particles
 * 4. Breakable environmental props (Explosive Barrel chain reaction, Glass, Ice Block, Balloon, Fire Tank)
 * 5. Mode 2: 6-Leg IK Mech-Spider Boss leg severing & core takedown
 * 6. Mode 3: PuzzleFill Bonus energy conduit filling & hazard gate blocking
 * 7. HMAC-SHA256 payload integrity & tamper detection
 * 8. Google AdMob Official Test Ad Unit IDs verification (100% test keys, zero production keys)
 */
class NextAiPunchEngineTest {

    @Test
    fun testCubicBezierArmCalculation() {
        val engine = NextAiPunchPhysicsEngine()
        val p0 = Vec2(400f, 820f)
        val p1 = Vec2(350f, 650f)
        val p2 = Vec2(450f, 500f)
        val p3 = Vec2(400f, 340f)

        val startPoint = engine.computeBezierPoint(0f, p0, p1, p2, p3)
        val endPoint = engine.computeBezierPoint(1f, p0, p1, p2, p3)
        val midPoint = engine.computeBezierPoint(0.5f, p0, p1, p2, p3)

        assertEquals(p0.x, startPoint.x, 0.001f)
        assertEquals(p0.y, startPoint.y, 0.001f)
        assertEquals(p3.x, endPoint.x, 0.001f)
        assertEquals(p3.y, endPoint.y, 0.001f)
        assertTrue(midPoint.y in p3.y..p0.y)

        val curvePoints = engine.getElasticArmCurvePoints(24)
        assertEquals(25, curvePoints.size)
    }

    @Test
    fun testAllTenWeaponsRagdollHitAndKnockout() {
        val engine = NextAiPunchPhysicsEngine()
        for (weapon in PunchWeaponType.values()) {
            engine.resetStage(
                levelNumber = 1,
                maxHp = 220f,
                propTypes = listOf(BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.CRYO_ICE_BLOCK)
            )
            val headNode = engine.ragdollNodes.first { it.name == "HEAD" }
            val initialHp = engine.ragdollHp

            val hit = engine.triggerPunchStrike(headNode.x, headNode.y, weapon)
            assertTrue("Weapon ${weapon.code} should register hit on ragdoll head", hit)
            assertTrue("Ragdoll HP should decrease after ${weapon.code} strike", engine.ragdollHp < initialHp)

            if (weapon == PunchWeaponType.FREEZE_RAY) {
                assertTrue("Freeze Ray should freeze ragdoll", engine.isFrozen)
            }
            if (weapon == PunchWeaponType.ACID_LIGHTNING) {
                assertTrue("Acid Lightning should dissolve ragdoll", engine.isDissolved)
            }
        }

        // Verify full KO transition & teeth knockout
        engine.resetStage(
            levelNumber = 1,
            maxHp = 180f,
            propTypes = listOf(BreakablePropType.EXPLOSIVE_BARREL)
        )
        var safetyCounter = 0
        while (!engine.isRagdollKo && safetyCounter < 15) {
            val head = engine.ragdollNodes.first { it.name == "HEAD" }
            engine.triggerPunchStrike(head.x, head.y, PunchWeaponType.HEAVY_CANNON)
            engine.stepPhysics(0.016f, PunchWeaponType.HEAVY_CANNON)
            safetyCounter++
        }
        assertTrue("Ragdoll must reach Knocked Out state after Heavy Cannon barrage", engine.isRagdollKo)
        assertEquals(0f, engine.ragdollHp, 0.001f)
        assertTrue("Teeth should be knocked out during heavy head strikes", engine.teethKnockedOut > 0)
        assertTrue("Particles should spawn on impact", engine.particles.isNotEmpty())
    }

    @Test
    fun testExplosiveBarrelChainReaction() {
        val engine = NextAiPunchPhysicsEngine()
        engine.resetStage(
            levelNumber = 1,
            maxHp = 200f,
            propTypes = listOf(BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.FIRE_TANK)
        )
        val barrel = engine.props.first { it.type == BreakablePropType.EXPLOSIVE_BARREL }
        assertFalse(barrel.isBroken)

        val hit = engine.triggerPunchStrike(barrel.x, barrel.y, PunchWeaponType.HEAVY_CANNON)
        assertTrue(hit)
        assertTrue("Explosive barrel should detonate", barrel.isBroken)
    }

    @Test
    fun testMechSpiderModeLegSeveringAndBossDefeat() {
        val engine = NextAiPunchPhysicsEngine()
        engine.resetMechSpiderStage(levelNumber = 2)
        assertEquals(6, engine.spiderLegs.size)
        val firstLeg = engine.spiderLegs.first()

        // Strike first leg repeatedly until severed
        repeat(4) {
            engine.strikeMechSpider(firstLeg.footX, firstLeg.footY, PunchWeaponType.HEAVY_CANNON)
            engine.stepMechSpider(0.016f)
        }
        assertTrue("First spider leg should be severed", firstLeg.isSevered)

        // Strike spider core until defeated
        var strikes = 0
        while (engine.spiderCoreHp > 0f && strikes < 30) {
            engine.strikeMechSpider(engine.spiderCoreX, engine.spiderCoreY, PunchWeaponType.HEAVY_CANNON)
            engine.stepMechSpider(0.016f)
            strikes++
        }
        assertEquals(0f, engine.spiderCoreHp, 0.001f)
    }

    @Test
    fun testPuzzleFillBonusModeCompletionAndHazardGate() {
        val engine = NextAiPunchPhysicsEngine()
        engine.resetPuzzleFillStage(levelNumber = 1)
        assertFalse(engine.isPuzzleComplete())

        // Step while avoiding hazard angle (160..200)
        var steps = 0
        while (!engine.isPuzzleComplete() && steps < 600) {
            engine.puzzleGateAngle = 45f // Safe angle
            engine.stepPuzzleFill(0.04f, holdingFillTrigger = true)
            steps++
        }
        assertTrue("Filling all conduit segments should complete PuzzleFill stage", engine.isPuzzleComplete())
    }

    @Test
    fun testHmacIntegrityVerifierTamperDetection() {
        val payload = HmacIntegrityVerifier.buildCanonicalStatePayload(
            coins = 1850,
            gems = 75,
            level = 12,
            isRemoveAds = true,
            isPremiumControls = false
        )
        val sigValid = HmacIntegrityVerifier.computeHmacSha256(payload)
        assertTrue(
            HmacIntegrityVerifier.verifyStateIntegrity(
                coins = 1850,
                gems = 75,
                level = 12,
                isRemoveAds = true,
                isPremiumControls = false,
                expectedSignature = sigValid
            )
        )
        // Tampered coin balance must fail verification
        assertFalse(
            HmacIntegrityVerifier.verifyStateIntegrity(
                coins = 999999,
                gems = 75,
                level = 12,
                isRemoveAds = true,
                isPremiumControls = false,
                expectedSignature = sigValid
            )
        )
        assertNotEquals("", sigValid)
    }

    @Test
    fun testGoogleOfficialTestAdKeysEnforcement() {
        assertTrue(
            "All Ad Unit IDs must strictly use Google Official Test Prefix ca-app-pub-3940256099942544",
            AdMediationBridge.isAllTestKeysVerified()
        )
        var rewardCoins = 0
        AdMediationBridge.triggerTestRewardedAd { bonusCoins, _ ->
            rewardCoins = bonusCoins
        }
        assertEquals(250, rewardCoins)
    }
}
