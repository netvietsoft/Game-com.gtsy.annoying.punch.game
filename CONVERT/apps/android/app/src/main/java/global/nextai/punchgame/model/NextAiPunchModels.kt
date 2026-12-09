package global.nextai.punchgame.model

/**
 * NextAI Elastic Punch & Physics Sandbox — Canonical Domain Models
 * Clean Brand Identity: global.nextai.punchgame (nextai.global | nextai.technology | nextai.solution)
 */

enum class GameModeType(
    val code: String,
    val title: String,
    val category: String,
    val hasAiBot: Boolean,
    val algorithmSummary: String
) {
    UNCLE_RAGDOLL_PUNCH(
        code = "UNCLE_RAGDOLL_PUNCH",
        title = "Elastic Arm Punch & Ragdoll Knockback",
        category = "Physics Action Toy",
        hasAiBot = true,
        algorithmSummary = "VRIKRootController + AimController + LookAtController"
    ),
    MECH_SPIDER_ATTACK(
        code = "MECH_SPIDER_ATTACK",
        title = "Mech-Spider & Gadget Takedown Stages",
        category = "Physics Sandbox",
        hasAiBot = true,
        algorithmSummary = "MechSpiderController + 6-Leg IK SolverManager"
    ),
    PUZZLE_FILL_BONUS(
        code = "PUZZLE_FILL_BONUS",
        title = "PuzzleFill Bonus Minigame Stages",
        category = "Casual Puzzle",
        hasAiBot = false,
        algorithmSummary = "LevelBasedMiniGame + LevelSequenceManager + ShapeFiller"
    )
}

enum class MainTab(val title: String) {
    PUNCH_STAGES("PUNCH STAGES"),
    MECH_SPIDER("MECH SPIDER"),
    PUZZLE_FILL("PUZZLE FILL"),
    WEAPONS_ARMORY("WEAPONS ARMORY"),
    NO_ADS("NO ADS")
}

enum class PunchWeaponType(
    val id: Int,
    val code: String,
    val displayName: String,
    val controllerName: String,
    val forceMultiplier: Float,
    val unlockLevel: Int,
    val adsToUnlock: Int,
    val coinCost: Int,
    val colorHex: Long,
    val specialEffect: String,
    val iconSprite: String = "punch.png",
    val renderSprite: String = "PunchRender.png",
    val stageCardSprite: String = "1.png"
) {
    BOXING_GLOVE(1, "BOXING_GLOVE", "Elastic Red Glove", "PunchController", 1.00f, 1, 0, 0, 0xFFF43F5E, "Bezier Spring Knockback & Flying Teeth", "punch.png", "PunchRender.png", "1.png"),
    SPIDER_WEB(2, "SPIDER_WEB", "Bio-Web Shooter", "WebShooterController", 1.25f, 2, 1, 300, 0xFF38BDF8, "Web Tether Grab & Slam", "web.png", "SpiderRender.png", "6_sa1_118.png"),
    ARROW_BOW(3, "ARROW_BOW", "Recurve Tactical Bow", "ArrowThrowController", 1.35f, 3, 1, 450, 0xFFFACC15, "High-Velocity Piercing Arrow", "arrow_shot.png", "ArrowRender.png", "3_sa1_106.png"),
    HEAVY_CANNON(4, "HEAVY_CANNON", "SuperCharged Cannon", "CanonController", 1.85f, 4, 2, 700, 0xFFFB923C, "Area Blast & Barrel Detonation", "canon.png", "CanonRender.png", "2.png"),
    THROWING_KNIFE(5, "THROWING_KNIFE", "Precision Target Blade", "KnifeThrowController", 1.40f, 5, 1, 600, 0xFFE2E8F0, "Critical Head/Torso Pin", "Layer_14.png", "KnifeRender.png", "5.png"),
    WHIP_LASH(6, "WHIP_LASH", "Cyber Energy Whip", "WhipLashController", 1.30f, 6, 2, 850, 0xFFEC4899, "Bezier Curve Multi-Target Sweep", "whip.png", "WhipLashRender.png", "4_sa1_98.png"),
    MAGIC_HAND(7, "MAGIC_HAND", "Telekinetic Gravity Hand", "MagicHandController", 1.50f, 7, 2, 1100, 0xFFA855F7, "Spring-Joint Levitate & Throw", "magic_wand.png", "MagicRender.png", "10.png"),
    SLINGSHOT(8, "SLINGSHOT", "Steel Marble Slingshot", "SlingShotController", 1.20f, 8, 1, 950, 0xFF84CC16, "Ricochet Glass Breaker", "sling_shot.png", "SlingShotRender.png", "9.png"),
    FREEZE_RAY(9, "FREEZE_RAY", "Cryo-Zero Freeze Ray", "FreezeController", 1.45f, 9, 2, 1400, 0xFF06B6D4, "Freeze Ragdoll Solid & Shatter", "frozen_hand.png", "IceRender.png", "7.png"),
    ACID_LIGHTNING(10, "ACID_LIGHTNING", "Volt-Acid Gauntlet", "AcidHandController", 2.00f, 10, 3, 1800, 0xFF22C55E, "Chain Lightning & Acid Dissolve", "acid_hand.png", "AcidRender.png", "8.png")
}

enum class CharacterSkinType(
    val id: Int,
    val code: String,
    val displayName: String,
    val unlockLevel: Int,
    val coinCost: Int,
    val primaryColorHex: Long,
    val accessoryDesc: String,
    val bodySprite: String = "1_sa1_113.png",
    val stageCardSprite: String = "1.png"
) {
    CLASSIC(0, "CLASSIC", "Classic Buddy", 1, 0, 0xFFFACC15, "Original Yellow Buddy", "Default.png", "1.png"),
    VIKING(1, "VIKING", "Nordic Berserker", 1, 0, 0xFFF59E0B, "Horned Helmet & Battle Cape", "1_sa1_113.png", "1.png"),
    PIRATE(2, "PIRATE", "Crimson Corsair", 2, 250, 0xFFEF4444, "Tricorne Hat & Eye Patch", "2_sa1_101.png", "2.png"),
    DOCTOR(3, "DOCTOR", "Mad Lab Surgeon", 3, 400, 0xFF10B981, "Lab Coat & Head Mirror", "3.png", "3_sa1_106.png"),
    MICKEY(4, "MICKEY", "Toon Mascot", 4, 550, 0xFFEC4899, "Oversized Toon Ears & Gloves", "4.png", "4_sa1_98.png"),
    SPEAKER(5, "SPEAKER", "Bass Titan Head", 5, 700, 0xFF6366F1, "Subwoofer Helmet & Neon EQ", "5_sa1_56.png", "5.png"),
    KING(6, "KING", "Royal Monarch", 6, 900, 0xFFEAB308, "Golden Crown & Velvet Robe", "6.png", "6_sa1_118.png"),
    MUMMY(7, "MUMMY", "Pharaoh Wraps", 7, 1100, 0xFFD6D3D1, "Ancient Bandages & Glowing Eyes", "7_sa1_112.png", "7.png"),
    MAGICIAN(8, "MAGICIAN", "Grand Illusionist", 8, 1300, 0xFF8B5CF6, "Top Hat & Starry Cloak", "President.png", "8.png"),
    ALIEN(9, "ALIEN", "Nebula Invader", 9, 1600, 0xFF22C55E, "Antennae & Plasma Visor", "9_sa1_59.png", "9.png"),
    JAPANESE(10, "JAPANESE", "Shadow Samurai", 10, 2000, 0xFFF43F5E, "Kabuto Crest & Oni Mask", "10_sa1_72.png", "10.png")
}

enum class BreakablePropType(
    val displayName: String,
    val radius: Float,
    val bonusScore: Int,
    val colorHex: Long
) {
    EXPLOSIVE_BARREL("Explosive Red Drum", 34f, 150, 0xFFEF4444),
    BREAKABLE_GLASS("Tempered Glass Pane", 32f, 90, 0xFF38BDF8),
    CRYO_ICE_BLOCK("Cryo Ice Cube", 32f, 110, 0xFF67E8F9),
    POP_BALLOON("Cluster Pop Balloon", 28f, 75, 0xFFF472B6),
    FIRE_TANK("Pressurized Fire Tank", 36f, 200, 0xFFFB923C)
}

data class BreakablePropInstance(
    val id: Int,
    val type: BreakablePropType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var isBroken: Boolean = false
)

data class IapProductModel(
    val skuId: String,
    val productType: String,
    val priceUsd: Double,
    val rewardDescription: String,
    val triggerStrategy: String
)

data class StageConfig(
    val levelNumber: Int,
    val scenePath: String,
    val title: String,
    val maxHp: Float,
    val rewardCoins: Int,
    val rewardGems: Int,
    val props: List<BreakablePropType>
)

object NextAiCatalogRepository {
    val iapProducts = listOf(
        IapProductModel(
            skuId = "remove_ads_punch",
            productType = "INAPP",
            priceUsd = 2.99,
            rewardDescription = "Remove Compulsory Interstitial & Banner Ads (IsRemoveAds)",
            triggerStrategy = "Main Menu No-Ads Button & Level Complete Interstitial"
        ),
        IapProductModel(
            skuId = "premium_weapons_controls",
            productType = "INAPP",
            priceUsd = 4.99,
            rewardDescription = "Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls)",
            triggerStrategy = "Weapon Selection Drawer"
        )
    )

    val stages: List<StageConfig> = (1..15).map { lvl ->
        val scenePath = when {
            lvl <= 5 -> "ScenePath1"
            lvl <= 10 -> "ScenePath2"
            else -> "ScenePath3"
        }
        val propTypes = when (lvl % 3) {
            1 -> listOf(BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.BREAKABLE_GLASS, BreakablePropType.POP_BALLOON)
            2 -> listOf(BreakablePropType.CRYO_ICE_BLOCK, BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.POP_BALLOON)
            else -> listOf(BreakablePropType.FIRE_TANK, BreakablePropType.EXPLOSIVE_BARREL, BreakablePropType.BREAKABLE_GLASS)
        }
        StageConfig(
            levelNumber = lvl,
            scenePath = scenePath,
            title = "Stage $lvl • $scenePath",
            maxHp = 100f + lvl * 35f,
            rewardCoins = 60 + lvl * 25,
            rewardGems = if (lvl % 3 == 0) 10 else 4,
            props = propTypes
        )
    }
}
