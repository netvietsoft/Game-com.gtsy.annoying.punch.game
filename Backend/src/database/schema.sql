-- ============================================================================
-- NEXTAI RELATIONAL DATABASE SCHEMA & SEED DATA
-- Project: NextAI Elastic Punch & Physics Sandbox (global.nextai.punchgame)
-- Organization: nextai.global | nextai.technology | nextai.solution
-- ============================================================================
PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS telemetry_events;
DROP TABLE IF EXISTS player_profiles_sample;
DROP TABLE IF EXISTS api_endpoints_inventory;
DROP TABLE IF EXISTS character_skins_catalog;
DROP TABLE IF EXISTS weapons_armory_catalog;
DROP TABLE IF EXISTS minigames_or_modes_catalog;
DROP TABLE IF EXISTS iap_products;
DROP TABLE IF EXISTS extracted_sdk_keys;
DROP TABLE IF EXISTS app_metadata;

CREATE TABLE app_metadata (
    app_id INTEGER PRIMARY KEY,
    folder_name TEXT NOT NULL,
    package_name TEXT NOT NULL,
    version_name TEXT NOT NULL,
    version_code INTEGER NOT NULL,
    engine TEXT NOT NULL,
    apk_size_mb REAL NOT NULL,
    dex_count INTEGER NOT NULL,
    total_classes INTEGER NOT NULL,
    security_rating TEXT NOT NULL
);

CREATE TABLE extracted_sdk_keys (
    secret_id INTEGER PRIMARY KEY,
    provider TEXT NOT NULL,
    key_name TEXT NOT NULL,
    key_value TEXT NOT NULL,
    source_location TEXT NOT NULL,
    sensitivity TEXT NOT NULL
);

CREATE TABLE iap_products (
    iap_id INTEGER PRIMARY KEY,
    sku_id TEXT NOT NULL UNIQUE,
    product_type TEXT NOT NULL,
    estimated_price_usd REAL NOT NULL,
    reward_or_benefit TEXT NOT NULL,
    paywall_trigger_strategy TEXT NOT NULL
);

CREATE TABLE minigames_or_modes_catalog (
    entry_id INTEGER PRIMARY KEY,
    game_code TEXT NOT NULL UNIQUE,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    delivery_mode TEXT NOT NULL,
    max_players INTEGER NOT NULL,
    has_ai_bot INTEGER NOT NULL,
    ai_algorithm TEXT NOT NULL
);

CREATE TABLE weapons_armory_catalog (
    weapon_id INTEGER PRIMARY KEY,
    weapon_code TEXT NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    controller_class TEXT NOT NULL,
    force_multiplier REAL NOT NULL,
    unlock_level INTEGER NOT NULL,
    ads_to_unlock INTEGER NOT NULL,
    special_effect TEXT NOT NULL
);

CREATE TABLE character_skins_catalog (
    skin_id INTEGER PRIMARY KEY,
    skin_code TEXT NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    unlock_level INTEGER NOT NULL,
    primary_color_hex TEXT NOT NULL,
    accessory_desc TEXT NOT NULL
);

CREATE TABLE api_endpoints_inventory (
    endpoint_id INTEGER PRIMARY KEY,
    url_or_host TEXT NOT NULL,
    protocol_method TEXT NOT NULL,
    purpose TEXT NOT NULL,
    reusability TEXT NOT NULL
);

CREATE TABLE player_profiles_sample (
    profile_id INTEGER PRIMARY KEY,
    cohort_name TEXT NOT NULL,
    sessions_count INTEGER NOT NULL,
    current_level INTEGER NOT NULL,
    coins_balance INTEGER NOT NULL,
    gems_balance INTEGER NOT NULL,
    is_vip_or_noads INTEGER NOT NULL,
    ltv_usd REAL NOT NULL
);

CREATE TABLE telemetry_events (
    event_id INTEGER PRIMARY KEY AUTOINCREMENT,
    event_type TEXT NOT NULL,
    game_mode TEXT NOT NULL,
    weapon_code TEXT NOT NULL,
    level_number INTEGER NOT NULL,
    score INTEGER NOT NULL,
    created_at TEXT NOT NULL
);

INSERT INTO app_metadata VALUES (
    1,
    'NextAI Elastic Punch & Physics Sandbox',
    'global.nextai.punchgame',
    '1.0.0',
    80,
    'Kotlin 1.9.22 + Jetpack Compose + NextAI 60FPS VRIK Ragdoll Physics Engine',
    14.80,
    2,
    4250,
    'VERIFIED_SAFE'
);

-- 100% Official Test Ad Keys & Internal NextAI Keys
INSERT INTO extracted_sdk_keys VALUES (1, 'Google AdMob Test', 'APPLICATION_ID', 'ca-app-pub-3940256099942544~3347511713', 'AndroidManifest.xml', 'TEST_SAFE');
INSERT INTO extracted_sdk_keys VALUES (2, 'Google AdMob Test', 'BANNER_AD_UNIT_ID', 'ca-app-pub-3940256099942544/9214589741', 'AdMediationBridge.kt', 'TEST_SAFE');
INSERT INTO extracted_sdk_keys VALUES (3, 'Google AdMob Test', 'INTERSTITIAL_AD_UNIT_ID', 'ca-app-pub-3940256099942544/1033173712', 'AdMediationBridge.kt', 'TEST_SAFE');
INSERT INTO extracted_sdk_keys VALUES (4, 'Google AdMob Test', 'REWARDED_AD_UNIT_ID', 'ca-app-pub-3940256099942544/5224354917', 'AdMediationBridge.kt', 'TEST_SAFE');
INSERT INTO extracted_sdk_keys VALUES (5, 'NextAI Internal Cloud', 'NEXTAI_SDK_KEY', 'NEXTAI_TEST_MAX_SDK_KEY_000000000000', 'res/values/strings.xml', 'TEST_SAFE');

INSERT INTO iap_products VALUES (1, 'remove_ads_punch', 'INAPP', 2.99, 'Remove Compulsory Interstitial & Banner Ads (IsRemoveAds)', 'Main Menu No-Ads Button & Level Complete Interstitial');
INSERT INTO iap_products VALUES (2, 'premium_weapons_controls', 'INAPP', 4.99, 'Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls)', 'Weapon Selection Drawer');

INSERT INTO minigames_or_modes_catalog VALUES (1, 'UNCLE_RAGDOLL_PUNCH', 'Elastic Arm Punch & Ragdoll Knockback Levels (ScenePath1..3)', 'Physics Action Toy', 'NEXTAI_COMPOSE_PHYSICS', 1, 1, 'VRIKRootController + AimController + LookAtController');
INSERT INTO minigames_or_modes_catalog VALUES (2, 'MECH_SPIDER_ATTACK', 'Mech-Spider & Gadget Takedown Stages', 'Physics Sandbox', 'NEXTAI_COMPOSE_PHYSICS', 1, 1, 'MechSpiderController + SolverManager');
INSERT INTO minigames_or_modes_catalog VALUES (3, 'PUZZLE_FILL_BONUS', 'PuzzleFill Bonus Minigame Stages', 'Casual Puzzle', 'NEXTAI_COMPOSE_PHYSICS', 1, 0, 'LevelBasedMiniGame + LevelSequenceManager');

INSERT INTO weapons_armory_catalog VALUES
(1, 'BOXING_GLOVE', 'Elastic Red Boxing Glove', 'PunchController', 1.0, 1, 0, 'Bezier Spring Knockback & Flying Teeth'),
(2, 'SPIDER_WEB', 'Bio-Web Grapple Shooter', 'WebShooterController', 1.25, 2, 1, 'Web Tether Pull & Slam'),
(3, 'ARROW_BOW', 'Tactical Recurve Bow', 'ArrowThrowController', 1.35, 3, 1, 'High-Velocity Piercing Arrow'),
(4, 'HEAVY_CANNON', 'SuperCharged Plasma Cannon', 'CanonController', 1.85, 4, 2, 'Area Blast & Barrel Detonation'),
(5, 'THROWING_KNIFE', 'Precision Target Blade', 'KnifeThrowController', 1.40, 5, 1, 'Critical Head/Torso Pin'),
(6, 'WHIP_LASH', 'Cyber Energy Whip', 'WhipLashController', 1.30, 6, 2, 'Bezier Curve Multi-Target Sweep'),
(7, 'MAGIC_HAND', 'Telekinetic Gravity Hand', 'MagicHandController', 1.50, 7, 2, 'Spring-Joint Levitate & Throw'),
(8, 'SLINGSHOT', 'Steel Marble Slingshot', 'SlingShotController', 1.20, 8, 1, 'Ricochet Glass Breaker'),
(9, 'FREEZE_RAY', 'Cryo-Zero Freeze Blaster', 'FreezeController', 1.45, 9, 2, 'Freeze Ragdoll Solid & Shatter'),
(10, 'ACID_LIGHTNING', 'Volt-Acid Gauntlet', 'AcidHandController', 2.00, 10, 3, 'Chain Lightning & Acid Dissolve');

INSERT INTO character_skins_catalog VALUES
(1, 'VIKING', 'Nordic Berserker', 1, '#F59E0B', 'Horned Helmet & Battle Cape'),
(2, 'PIRATE', 'Crimson Corsair', 2, '#EF4444', 'Tricorne Hat & Eye Patch'),
(3, 'DOCTOR', 'Mad Lab Surgeon', 3, '#10B981', 'Lab Coat & Head Mirror'),
(4, 'MICKEY', 'Toon Mascot', 4, '#EC4899', 'Oversized Toon Ears & Gloves'),
(5, 'SPEAKER', 'Bass Titan Head', 5, '#6366F1', 'Subwoofer Helmet & Neon EQ'),
(6, 'KING', 'Royal Monarch', 6, '#EAB308', 'Golden Crown & Velvet Robe'),
(7, 'MUMMY', 'Pharaoh Wraps', 7, '#D6D3D1', 'Ancient Bandages & Glowing Eyes'),
(8, 'MAGICIAN', 'Grand Illusionist', 8, '#8B5CF6', 'Top Hat & Starry Cloak'),
(9, 'ALIEN', 'Nebula Invader', 9, '#22C55E', 'Antennae & Plasma Visor'),
(10, 'JAPANESE', 'Shadow Samurai', 10, '#F43F5E', 'Kabuto Crest & Oni Mask');

INSERT INTO api_endpoints_inventory VALUES
(1, 'http://localhost:4680/api/v1/health', 'GET', 'NextAI Internal Server Health & Schema Check', 'Internal Active'),
(2, 'http://localhost:4680/api/v1/config', 'GET', 'NextAI Remote Physics & Ad Configuration', 'Internal Active'),
(3, 'http://localhost:4680/api/v1/catalog', 'GET', 'NextAI Modes, 10 Weapons, 10 Skins & 15 Levels Catalog', 'Internal Active'),
(4, 'http://localhost:4680/api/v1/iap/verify', 'POST', 'NextAI HMAC-SHA256 IAP Receipt Verification', 'Internal Active'),
(5, 'http://localhost:4680/api/v1/telemetry', 'POST', 'NextAI Internal Progression & Analytics Ingestion', 'Internal Active');

INSERT INTO player_profiles_sample VALUES
(1, 'New_Install_Day1', 2, 3, 250, 15, 0, 0.08),
(2, 'Ad_Engaged_Grinder_Day7', 18, 24, 4800, 120, 0, 1.45),
(3, 'NoAds_Converter_Day14', 35, 52, 12500, 450, 1, 4.44),
(4, 'VIP_Whale_Day30', 90, 120, 85000, 3200, 1, 24.99);
