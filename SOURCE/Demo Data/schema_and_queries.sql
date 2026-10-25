-- ============================================================================
-- SQLITE DEMO DATABASE SCHEMA & SEED DATA FOR: Annoying Uncle Punch Game
-- Package: com.gtsy.annoying.punch.game v0.7.2 (80)
-- Engine: Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper
-- ============================================================================
PRAGMA foreign_keys = ON;
DROP TABLE IF EXISTS player_profiles_sample;
DROP TABLE IF EXISTS api_endpoints_inventory;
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
    sku_id TEXT NOT NULL,
    product_type TEXT NOT NULL,
    estimated_price_usd REAL NOT NULL,
    reward_or_benefit TEXT NOT NULL,
    paywall_trigger_strategy TEXT NOT NULL
);

CREATE TABLE minigames_or_modes_catalog (
    entry_id INTEGER PRIMARY KEY,
    game_code TEXT NOT NULL,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    delivery_mode TEXT NOT NULL,
    max_players INTEGER NOT NULL,
    has_ai_bot INTEGER NOT NULL,
    ai_algorithm TEXT NOT NULL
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

INSERT INTO app_metadata VALUES (6, 'Annoying Uncle Punch Game', 'com.gtsy.annoying.punch.game', '0.7.2', 80, 'Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper', 107.52, 12, 89688, 'HIGH');

INSERT INTO extracted_sdk_keys VALUES (1, 'AppLovin MAX', 'sdk_key', 'EVyTzH4pq8WEIWSaJtOKelDGT8GiC6CSEiOr4duLaBiopAaDtT5g_bJieyw5gQAdTgHSyZpxP4FaesGA6f0g5F', 'res/raw/applovin_settings.json', 'HIGH');
INSERT INTO extracted_sdk_keys VALUES (2, 'Google AdMob', 'APPLICATION_ID', 'ca-app-pub-1042488596199134~5309340147', 'AndroidManifest.xml', 'MEDIUM');
INSERT INTO extracted_sdk_keys VALUES (3, 'Firebase / Google Cloud', 'google_api_key', 'AIzaSyCseCYPFKY5lrTVafujXz4WegIEl2peKC8', 'res/values/strings.xml', 'MEDIUM');
INSERT INTO extracted_sdk_keys VALUES (4, 'Firebase Project', 'project_id / app_id', 'annoying-uncle-punch-game / 1:634507120188:android:6cb4964fb110c313b9ccab', 'res/values/strings.xml', 'LOW');
INSERT INTO extracted_sdk_keys VALUES (5, 'Build Pipeline Metadata', 'builddatas.json', 'GamesAxis Automated Build Wrapper Metadata', 'assets/builddatas.json', 'LOW');

INSERT INTO iap_products VALUES (1, 'remove_ads_punch', 'INAPP', 2.99, 'Remove Compulsory Interstitial & Banner Ads (IsRemoveAds)', 'Main Menu No-Ads Button & Level Complete Interstitial');
INSERT INTO iap_products VALUES (2, 'premium_weapons_controls', 'INAPP', 4.99, 'Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls)', 'Weapon Selection Drawer');

INSERT INTO minigames_or_modes_catalog VALUES (1, 'UNCLE_RAGDOLL_PUNCH', 'Elastic Arm Punch & Ragdoll Knockback Levels (ScenePath1..3)', 'Physics Action Toy', 'BUILT_IN_UNITY3D', 1, 1, 'VRIKRootController + AimController + LookAtController');
INSERT INTO minigames_or_modes_catalog VALUES (2, 'MECH_SPIDER_ATTACK', 'Mech-Spider & Gadget Takedown Stages', 'Physics Sandbox', 'BUILT_IN_UNITY3D', 1, 1, 'MechSpiderController + SolverManager');
INSERT INTO minigames_or_modes_catalog VALUES (3, 'PUZZLE_FILL_BONUS', 'PuzzleFill Bonus Minigame Stages', 'Casual Puzzle', 'BUILT_IN_UNITY3D', 1, 0, 'LevelBasedMiniGame + LevelSequenceManager');

INSERT INTO api_endpoints_inventory VALUES (1, 'https://app-measurement.com', 'POST', 'Firebase Analytics level start/complete/fail progression tracking', 'Standard Firebase Analytics');

INSERT INTO player_profiles_sample VALUES
(1, 'New_Install_Day1', 2, 3, 250, 15, 0, 0.08),
(2, 'Ad_Engaged_Grinder_Day7', 18, 24, 4800, 120, 0, 1.45),
(3, 'NoAds_Converter_Day14', 35, 52, 12500, 450, 1, 4.44),
(4, 'VIP_Whale_Day30', 90, 120, 85000, 3200, 1, 24.99);

-- Analytical Verification Queries
-- SELECT category, COUNT(*) AS total_modes, SUM(has_ai_bot) AS ai_enabled FROM minigames_or_modes_catalog GROUP BY category;
-- SELECT sensitivity, COUNT(*) AS keys_count FROM extracted_sdk_keys GROUP BY sensitivity;