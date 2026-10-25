-- ============================================================================
-- NEXTAI OLAP ANALYTICAL VIEWS & AGGREGATION SCHEMA
-- Project: NextAI Elastic Punch & Physics Sandbox (global.nextai.punchgame)
-- ============================================================================

CREATE VIEW IF NOT EXISTS v_olap_cohort_monetization AS
SELECT
    cohort_name,
    sessions_count,
    current_level,
    coins_balance,
    gems_balance,
    is_vip_or_noads,
    ltv_usd,
    ROUND(ltv_usd / CASE WHEN sessions_count > 0 THEN sessions_count ELSE 1 END, 4) AS arpu_per_session_usd,
    ROUND(CAST(coins_balance AS REAL) / CASE WHEN current_level > 0 THEN current_level ELSE 1 END, 1) AS avg_coins_per_level
FROM player_profiles_sample;

CREATE VIEW IF NOT EXISTS v_olap_mode_ai_coverage AS
SELECT
    category,
    COUNT(*) AS total_modes,
    SUM(has_ai_bot) AS ai_enabled_modes,
    ROUND(AVG(max_players), 1) AS avg_max_players
FROM minigames_or_modes_catalog
GROUP BY category;

CREATE VIEW IF NOT EXISTS v_olap_weapon_power_tiers AS
SELECT
    weapon_code,
    display_name,
    controller_class,
    force_multiplier,
    unlock_level,
    ads_to_unlock,
    CASE
        WHEN force_multiplier >= 1.8 THEN 'S_TIER_DEVASTATOR'
        WHEN force_multiplier >= 1.4 THEN 'A_TIER_TACTICAL'
        ELSE 'B_TIER_CLASSIC'
    END AS power_tier
FROM weapons_armory_catalog
ORDER BY force_multiplier DESC;
