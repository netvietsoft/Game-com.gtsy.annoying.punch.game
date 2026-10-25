#!/usr/bin/env node
/**
 * ============================================================================
 * NEXTAI INTERNAL BACKEND API, CMS & OLAP SERVER (Node.js + TypeScript Runtime)
 * Project: NextAI Elastic Punch & Physics Sandbox (global.nextai.punchgame)
 * Organization: nextai.global | nextai.technology | nextai.solution
 * Port Policy: Runs in range 1000..10000 (Default: 4680)
 * ============================================================================
 */

const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const net = require('net');

const PREFERRED_PORT = Number(process.env.PORT) || 4680;
const HMAC_SECRET = 'nextai_solution_technology_global_hmac_2026';

// In-Memory Relational & OLAP Store initialized from schema.sql & olap_schema.sql
const state = {
  appMetadata: {
    appId: 1,
    appName: 'NextAI Elastic Punch & Physics Sandbox',
    packageName: 'global.nextai.punchgame',
    organization: 'nextai.global | nextai.technology | nextai.solution',
    versionName: '1.0.0',
    versionCode: 80,
    engine: 'Kotlin 1.9.22 + Jetpack Compose + NextAI 60FPS VRIK Ragdoll Physics Engine',
    securityRating: 'VERIFIED_SAFE'
  },
  remoteConfig: {
    PunchForceNormal: 42.5,
    PunchForceAfterDeath: 70.0,
    ToShakePunch: true,
    InterstitialTimer: 45,
    FirstInterTimer: 30,
    PunchUnlockOffset: 2,
    UseYellowCharacter: true,
    ShowLootBox: true,
    RateUsLevel: 3,
    adMobTestKeys: {
      appId: 'ca-app-pub-3940256099942544~3347511713',
      bannerId: 'ca-app-pub-3940256099942544/9214589741',
      interstitialId: 'ca-app-pub-3940256099942544/1033173712',
      rewardedId: 'ca-app-pub-3940256099942544/5224354917',
      nativeId: 'ca-app-pub-3940256099942544/2247696110',
      appOpenId: 'ca-app-pub-3940256099942544/9257395921',
      internalTestSdkKey: 'NEXTAI_TEST_MAX_SDK_KEY_000000000000'
    }
  },
  modes: [
    {
      entryId: 1,
      gameCode: 'UNCLE_RAGDOLL_PUNCH',
      title: 'Elastic Arm Punch & Ragdoll Knockback Levels (ScenePath1..3)',
      category: 'Physics Action Toy',
      deliveryMode: 'NEXTAI_COMPOSE_PHYSICS',
      maxPlayers: 1,
      hasAiBot: 1,
      aiAlgorithm: 'VRIKRootController + AimController + LookAtController'
    },
    {
      entryId: 2,
      gameCode: 'MECH_SPIDER_ATTACK',
      title: 'Mech-Spider & Gadget Takedown Stages',
      category: 'Physics Sandbox',
      deliveryMode: 'NEXTAI_COMPOSE_PHYSICS',
      maxPlayers: 1,
      hasAiBot: 1,
      aiAlgorithm: 'MechSpiderController + SolverManager'
    },
    {
      entryId: 3,
      gameCode: 'PUZZLE_FILL_BONUS',
      title: 'PuzzleFill Bonus Minigame Stages',
      category: 'Casual Puzzle',
      deliveryMode: 'NEXTAI_COMPOSE_PHYSICS',
      maxPlayers: 1,
      hasAiBot: 0,
      aiAlgorithm: 'LevelBasedMiniGame + LevelSequenceManager + ShapeFiller'
    }
  ],
  weapons: [
    { weaponId: 1, code: 'BOXING_GLOVE', name: 'Elastic Red Boxing Glove', controller: 'PunchController', forceMultiplier: 1.0, unlockLevel: 1, adsToUnlock: 0, effect: 'Bezier Spring Knockback & Flying Teeth', colorHex: '#F43F5E' },
    { weaponId: 2, code: 'SPIDER_WEB', name: 'Bio-Web Grapple Shooter', controller: 'WebShooterController', forceMultiplier: 1.25, unlockLevel: 2, adsToUnlock: 1, effect: 'Web Tether Pull & Slam', colorHex: '#38BDF8' },
    { weaponId: 3, code: 'ARROW_BOW', name: 'Tactical Recurve Bow', controller: 'ArrowThrowController', forceMultiplier: 1.35, unlockLevel: 3, adsToUnlock: 1, effect: 'High-Velocity Piercing Arrow', colorHex: '#FACC15' },
    { weaponId: 4, code: 'HEAVY_CANNON', name: 'SuperCharged Plasma Cannon', controller: 'CanonController', forceMultiplier: 1.85, unlockLevel: 4, adsToUnlock: 2, effect: 'Area Blast & Barrel Detonation', colorHex: '#FB923C' },
    { weaponId: 5, code: 'THROWING_KNIFE', name: 'Precision Target Blade', controller: 'KnifeThrowController', forceMultiplier: 1.40, unlockLevel: 5, adsToUnlock: 1, effect: 'Critical Head/Torso Pin', colorHex: '#E2E8F0' },
    { weaponId: 6, code: 'WHIP_LASH', name: 'Cyber Energy Whip', controller: 'WhipLashController', forceMultiplier: 1.30, unlockLevel: 6, adsToUnlock: 2, effect: 'Bezier Curve Multi-Target Sweep', colorHex: '#EC4899' },
    { weaponId: 7, code: 'MAGIC_HAND', name: 'Telekinetic Gravity Hand', controller: 'MagicHandController', forceMultiplier: 1.50, unlockLevel: 7, adsToUnlock: 2, effect: 'Spring-Joint Levitate & Throw', colorHex: '#A855F7' },
    { weaponId: 8, code: 'SLINGSHOT', name: 'Steel Marble Slingshot', controller: 'SlingShotController', forceMultiplier: 1.20, unlockLevel: 8, adsToUnlock: 1, effect: 'Ricochet Glass Breaker', colorHex: '#84CC16' },
    { weaponId: 9, code: 'FREEZE_RAY', name: 'Cryo-Zero Freeze Blaster', controller: 'FreezeController', forceMultiplier: 1.45, unlockLevel: 9, adsToUnlock: 2, effect: 'Freeze Ragdoll Solid & Shatter', colorHex: '#06B6D4' },
    { weaponId: 10, code: 'ACID_LIGHTNING', name: 'Volt-Acid Gauntlet', controller: 'AcidHandController', forceMultiplier: 2.00, unlockLevel: 10, adsToUnlock: 3, effect: 'Chain Lightning & Acid Dissolve', colorHex: '#22C55E' }
  ],
  skins: [
    { skinId: 1, code: 'VIKING', name: 'Nordic Berserker', unlockLevel: 1, colorHex: '#F59E0B', accessory: 'Horned Helmet & Battle Cape' },
    { skinId: 2, code: 'PIRATE', name: 'Crimson Corsair', unlockLevel: 2, colorHex: '#EF4444', accessory: 'Tricorne Hat & Eye Patch' },
    { skinId: 3, code: 'DOCTOR', name: 'Mad Lab Surgeon', unlockLevel: 3, colorHex: '#10B981', accessory: 'Lab Coat & Head Mirror' },
    { skinId: 4, code: 'MICKEY', name: 'Toon Mascot', unlockLevel: 4, colorHex: '#EC4899', accessory: 'Oversized Toon Ears & Gloves' },
    { skinId: 5, code: 'SPEAKER', name: 'Bass Titan Head', unlockLevel: 5, colorHex: '#6366F1', accessory: 'Subwoofer Helmet & Neon EQ' },
    { skinId: 6, code: 'KING', name: 'Royal Monarch', unlockLevel: 6, colorHex: '#EAB308', accessory: 'Golden Crown & Velvet Robe' },
    { skinId: 7, code: 'MUMMY', name: 'Pharaoh Wraps', unlockLevel: 7, colorHex: '#D6D3D1', accessory: 'Ancient Bandages & Glowing Eyes' },
    { skinId: 8, code: 'MAGICIAN', name: 'Grand Illusionist', unlockLevel: 8, colorHex: '#8B5CF6', accessory: 'Top Hat & Starry Cloak' },
    { skinId: 9, code: 'ALIEN', name: 'Nebula Invader', unlockLevel: 9, colorHex: '#22C55E', accessory: 'Antennae & Plasma Visor' },
    { skinId: 10, code: 'JAPANESE', name: 'Shadow Samurai', unlockLevel: 10, colorHex: '#F43F5E', accessory: 'Kabuto Crest & Oni Mask' }
  ],
  levels: Array.from({ length: 15 }, (_, idx) => {
    const lvl = idx + 1;
    const scenePath = lvl <= 5 ? 'ScenePath1' : lvl <= 10 ? 'ScenePath2' : 'ScenePath3';
    const propSet = [
      ['EXPLOSIVE_BARREL', 'BREAKABLE_GLASS'],
      ['CRYO_ICE_BLOCK', 'POP_BALLOON'],
      ['FIRE_TANK', 'EXPLOSIVE_BARREL', 'BREAKABLE_GLASS']
    ][idx % 3];
    return {
      levelNumber: lvl,
      scenePath,
      title: `Stage ${lvl} — ${scenePath} (${lvl % 3 === 0 ? 'Boss Arena' : lvl % 2 === 0 ? 'Rooftop Lab' : 'Studio Office'})`,
      puppetsCount: 1 + Math.floor(lvl / 4),
      targetHp: 100 + lvl * 35,
      rewardCoins: 50 + lvl * 25,
      rewardGems: lvl % 3 === 0 ? 10 : 3,
      props: propSet
    };
  }),
  iapProducts: [
    {
      iapId: 1,
      skuId: 'remove_ads_punch',
      productType: 'INAPP',
      estimatedPriceUsd: 2.99,
      rewardOrBenefit: 'Remove Compulsory Interstitial & Banner Ads (IsRemoveAds)',
      paywallTriggerStrategy: 'Main Menu No-Ads Button & Level Complete Interstitial'
    },
    {
      iapId: 2,
      skuId: 'premium_weapons_controls',
      productType: 'INAPP',
      estimatedPriceUsd: 4.99,
      rewardOrBenefit: 'Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls)',
      paywallTriggerStrategy: 'Weapon Selection Drawer'
    }
  ],
  playerCohorts: [
    { profileId: 1, cohortName: 'New_Install_Day1', sessionsCount: 2, currentLevel: 3, coinsBalance: 250, gemsBalance: 15, isVipOrNoAds: 0, ltvUsd: 0.08 },
    { profileId: 2, cohortName: 'Ad_Engaged_Grinder_Day7', sessionsCount: 18, currentLevel: 24, coinsBalance: 4800, gemsBalance: 120, isVipOrNoAds: 0, ltvUsd: 1.45 },
    { profileId: 3, cohortName: 'NoAds_Converter_Day14', sessionsCount: 35, currentLevel: 52, coinsBalance: 12500, gemsBalance: 450, isVipOrNoAds: 1, ltvUsd: 4.44 },
    { profileId: 4, cohortName: 'VIP_Whale_Day30', sessionsCount: 90, currentLevel: 120, coinsBalance: 85000, gemsBalance: 3200, isVipOrNoAds: 1, ltvUsd: 24.99 }
  ],
  telemetryEvents: [
    { eventId: 1, eventType: 'LEVEL_COMPLETE', gameMode: 'UNCLE_RAGDOLL_PUNCH', weaponCode: 'BOXING_GLOVE', levelNumber: 1, score: 450, createdAt: '2026-10-25T15:50:00Z' },
    { eventId: 2, eventType: 'WEAPON_EQUIP', gameMode: 'UNCLE_RAGDOLL_PUNCH', weaponCode: 'ACID_LIGHTNING', levelNumber: 2, score: 820, createdAt: '2026-10-25T15:52:00Z' },
    { eventId: 3, eventType: 'BOSS_TAKEDOWN', gameMode: 'MECH_SPIDER_ATTACK', weaponCode: 'HEAVY_CANNON', levelNumber: 5, score: 1250, createdAt: '2026-10-25T15:55:00Z' },
    { eventId: 4, eventType: 'PUZZLE_SOLVED', gameMode: 'PUZZLE_FILL_BONUS', weaponCode: 'MAGIC_HAND', levelNumber: 3, score: 600, createdAt: '2026-10-25T15:58:00Z' }
  ]
};

function signHmac(payloadStr) {
  return crypto.createHmac('sha256', HMAC_SECRET).update(payloadStr).digest('hex');
}

function sendJson(res, statusCode, payload) {
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization'
  });
  res.end(JSON.stringify(payload, null, 2));
}

function parseBody(req) {
  return new Promise((resolve) => {
    let raw = '';
    req.on('data', (chunk) => { raw += chunk; });
    req.on('end', () => {
      try {
        resolve(raw ? JSON.parse(raw) : {});
      } catch (e) {
        resolve({});
      }
    });
  });
}

function computeOlapAnalytics() {
  const totalLtv = state.playerCohorts.reduce((acc, c) => acc + c.ltvUsd, 0);
  const totalSessions = state.playerCohorts.reduce((acc, c) => acc + c.sessionsCount, 0);
  const vipCount = state.playerCohorts.filter((c) => c.isVipOrNoAds === 1).length;
  const weaponStats = {};
  state.weapons.forEach((w) => { weaponStats[w.code] = 0; });
  state.telemetryEvents.forEach((ev) => {
    weaponStats[ev.weaponCode] = (weaponStats[ev.weaponCode] || 0) + 1;
  });

  return {
    schemaVersion: '2.1.2',
    generatedAt: new Date().toISOString(),
    summaryMetrics: {
      totalCohorts: state.playerCohorts.length,
      totalSessions,
      cumulativeLtvUsd: Number(totalLtv.toFixed(2)),
      arpuPerSessionUsd: Number((totalLtv / Math.max(1, totalSessions)).toFixed(4)),
      vipConversionRate: Number((vipCount / state.playerCohorts.length).toFixed(2)),
      totalTelemetryEvents: state.telemetryEvents.length
    },
    cohortBreakdown: state.playerCohorts.map((c) => ({
      ...c,
      arpuPerSessionUsd: Number((c.ltvUsd / Math.max(1, c.sessionsCount)).toFixed(4)),
      avgCoinsPerLevel: Number((c.coinsBalance / Math.max(1, c.currentLevel)).toFixed(1))
    })),
    weaponPopularity: weaponStats,
    recentEvents: state.telemetryEvents.slice(-15).reverse()
  };
}

function renderCmsHtml(activePort) {
  return `<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>NextAI CMS & OLAP Admin Portal — global.nextai.punchgame</title>
  <style>
    :root {
      --primary: #f43f5e;
      --secondary: #facc15;
      --bg: #18101c;
      --card: #2b1b33;
      --text: #f8fafc;
      --muted: #94a3b8;
      --cyan: #38bdf8;
      --green: #22c55e;
      --border: rgba(255,255,255,0.12);
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: 'Segoe UI', system-ui, sans-serif; background: var(--bg); color: var(--text); min-height: 100vh; }
    header {
      background: rgba(0,0,0,0.55); border-bottom: 1px solid var(--border);
      padding: 14px 24px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px;
    }
    .logo { display: flex; align-items: center; gap: 12px; }
    .badge {
      background: linear-gradient(135deg, var(--primary), var(--secondary));
      color: #111; font-weight: 900; padding: 8px 12px; border-radius: 10px;
    }
    .nav-links { display: flex; gap: 10px; flex-wrap: wrap; }
    .btn {
      background: var(--card); color: #fff; border: 1px solid var(--border);
      padding: 8px 14px; border-radius: 8px; cursor: pointer; font-weight: 700; font-size: 0.82rem; text-decoration: none;
    }
    .btn-primary { background: var(--primary); border-color: var(--primary); }
    .container { max-width: 1360px; margin: 0 auto; padding: 22px; display: grid; gap: 20px; }
    .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; }
    .kpi { background: var(--card); border: 1px solid var(--border); border-radius: 14px; padding: 16px; }
    .kpi .label { font-size: 0.76rem; color: var(--muted); text-transform: uppercase; }
    .kpi .val { font-size: 1.55rem; font-weight: 900; color: var(--secondary); margin-top: 6px; }
    .grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
    @media (max-width: 960px) { .grid-2 { grid-template-columns: 1fr; } }
    .panel { background: var(--card); border: 1px solid var(--border); border-radius: 14px; padding: 18px; }
    .panel h2 { font-size: 1rem; margin-bottom: 12px; color: var(--cyan); border-bottom: 1px solid var(--border); padding-bottom: 8px; }
    table { width: 100%; border-collapse: collapse; font-size: 0.8rem; }
    th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid var(--border); }
    th { color: var(--primary); }
    input[type="number"] {
      background: #0f172a; border: 1px solid var(--border); color: #fff; padding: 6px 10px; border-radius: 6px; width: 110px;
    }
  </style>
</head>
<body>
  <header>
    <div class="logo">
      <div class="badge">NEXTAI CMS</div>
      <div>
        <div style="font-weight:800;font-size:1.05rem">NextAI Elastic Punch & Physics Sandbox — Backend, CMS & OLAP Server</div>
        <div style="font-size:0.76rem;color:var(--muted)">Package: <code>global.nextai.punchgame</code> • Active Port: <code>${activePort}</code> • Brand Sanitization: <strong>100% CLEAN</strong></div>
      </div>
    </div>
    <div class="nav-links">
      <a class="btn btn-primary" href="/web">🎮 Open Web Game Hub (/web)</a>
      <a class="btn" href="/api/v1/health" target="_blank">🩺 /api/v1/health</a>
      <a class="btn" href="/api/v1/catalog" target="_blank">📦 /api/v1/catalog</a>
      <a class="btn" href="/api/v1/analytics/olap" target="_blank">📊 /api/v1/analytics/olap</a>
    </div>
  </header>

  <div class="container">
    <div class="kpi-grid" id="kpiGrid"></div>

    <div class="grid-2">
      <div class="panel">
        <h2>⚙️ Remote Physics & Ad Configuration (Live Override)</h2>
        <table>
          <tbody>
            <tr><td><strong>PunchForceNormal</strong></td><td><input id="cfgForceNormal" type="number" step="0.5" value="${state.remoteConfig.PunchForceNormal}" /></td></tr>
            <tr><td><strong>PunchForceAfterDeath</strong></td><td><input id="cfgForceDeath" type="number" step="0.5" value="${state.remoteConfig.PunchForceAfterDeath}" /></td></tr>
            <tr><td><strong>InterstitialTimer (sec)</strong></td><td><input id="cfgInterTimer" type="number" value="${state.remoteConfig.InterstitialTimer}" /></td></tr>
            <tr><td><strong>PunchUnlockOffset</strong></td><td><input id="cfgUnlockOffset" type="number" value="${state.remoteConfig.PunchUnlockOffset}" /></td></tr>
            <tr><td><strong>AdMob Test App ID</strong></td><td><code>${state.remoteConfig.adMobTestKeys.appId}</code></td></tr>
          </tbody>
        </table>
        <div style="margin-top:12px">
          <button class="btn btn-primary" onclick="saveConfig()">💾 Save Remote Config to Backend</button>
          <span id="cfgStatus" style="margin-left:10px;font-size:0.8rem;color:var(--green)"></span>
        </div>
      </div>

      <div class="panel">
        <h2>📈 OLAP Cohort Monetization & LTV Analytics</h2>
        <table>
          <thead><tr><th>Cohort</th><th>Sessions</th><th>Level</th><th>Coins</th><th>VIP/NoAds</th><th>LTV ($)</th><th>ARPU/Sess</th></tr></thead>
          <tbody id="cohortTable"></tbody>
        </table>
      </div>
    </div>

    <div class="grid-2">
      <div class="panel">
        <h2>🥊 10 Reconstructed Weapons (PunchType Armory)</h2>
        <table>
          <thead><tr><th>ID</th><th>Code</th><th>Name</th><th>Controller</th><th>Force</th><th>Unlock Lvl</th></tr></thead>
          <tbody id="weaponsTable"></tbody>
        </table>
      </div>

      <div class="panel">
        <h2>🎭 10 Reconstructed Character Skins (SkinType)</h2>
        <table>
          <thead><tr><th>ID</th><th>Code</th><th>Display Name</th><th>Unlock Lvl</th><th>Accessory</th></tr></thead>
          <tbody id="skinsTable"></tbody>
        </table>
      </div>
    </div>
  </div>

  <script>
    async function loadDashboard() {
      const [catRes, olapRes] = await Promise.all([
        fetch('/api/v1/catalog').then(r => r.json()),
        fetch('/api/v1/analytics/olap').then(r => r.json())
      ]);
      const m = olapRes.summaryMetrics;
      document.getElementById('kpiGrid').innerHTML = \`
        <div class="kpi"><div class="label">Game Modes</div><div class="val">\${catRes.modes.length} Modes</div></div>
        <div class="kpi"><div class="label">Weapons & Skins</div><div class="val">\${catRes.weapons.length}W / \${catRes.skins.length}S</div></div>
        <div class="kpi"><div class="label">Playable Stages</div><div class="val">\${catRes.levels.length} Stages</div></div>
        <div class="kpi"><div class="label">Cumulative LTV</div><div class="val">$\${m.cumulativeLtvUsd}</div></div>
        <div class="kpi"><div class="label">VIP Conversion</div><div class="val">\${m.vipConversionRate * 100}%</div></div>
        <div class="kpi"><div class="label">Telemetry Events</div><div class="val">\${m.totalTelemetryEvents}</div></div>
      \`;

      document.getElementById('cohortTable').innerHTML = olapRes.cohortBreakdown.map(c => \`
        <tr>
          <td><strong>\${c.cohortName}</strong></td>
          <td>\${c.sessionsCount}</td>
          <td>\${c.currentLevel}</td>
          <td>\${c.coinsBalance.toLocaleString()}</td>
          <td>\${c.isVipOrNoAds ? '✅ VIP' : 'Free'}</td>
          <td><strong>$\${c.ltvUsd}</strong></td>
          <td>$\${c.arpuPerSessionUsd}</td>
        </tr>
      \`).join('');

      document.getElementById('weaponsTable').innerHTML = catRes.weapons.map(w => \`
        <tr>
          <td>#\${w.weaponId}</td>
          <td><code>\${w.code}</code></td>
          <td>\${w.name}</td>
          <td>\${w.controller}</td>
          <td><strong>\${w.forceMultiplier}x</strong></td>
          <td>Lvl \${w.unlockLevel}</td>
        </tr>
      \`).join('');

      document.getElementById('skinsTable').innerHTML = catRes.skins.map(s => \`
        <tr>
          <td>#\${s.skinId}</td>
          <td><code>\${s.code}</code></td>
          <td>\${s.name}</td>
          <td>Lvl \${s.unlockLevel}</td>
          <td>\${s.accessory}</td>
        </tr>
      \`).join('');
    }

    async function saveConfig() {
      const payload = {
        PunchForceNormal: Number(document.getElementById('cfgForceNormal').value),
        PunchForceAfterDeath: Number(document.getElementById('cfgForceDeath').value),
        InterstitialTimer: Number(document.getElementById('cfgInterTimer').value),
        PunchUnlockOffset: Number(document.getElementById('cfgUnlockOffset').value)
      };
      const res = await fetch('/api/v1/config', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      }).then(r => r.json());
      document.getElementById('cfgStatus').textContent = 'Updated @ ' + new Date().toLocaleTimeString();
    }

    loadDashboard();
  </script>
</body>
</html>`;
}

function findAvailablePort(startPort, minPort = 1000, maxPort = 10000) {
  return new Promise((resolve, reject) => {
    const tryPort = (port) => {
      if (port < minPort || port > maxPort) {
        reject(new Error(`No available port in range ${minPort}..${maxPort}`));
        return;
      }
      const tester = net.createServer()
        .once('error', () => tryPort(port + 1))
        .once('listening', () => {
          tester.once('close', () => resolve(port)).close();
        })
        .listen(port, '0.0.0.0');
    };
    tryPort(startPort);
  });
}

let activeServerPort = PREFERRED_PORT;

const server = http.createServer(async (req, res) => {
  const urlObj = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
  const pathname = urlObj.pathname;

  if (req.method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, Authorization'
    });
    res.end();
    return;
  }

  if (pathname === '/api/v1/health' && req.method === 'GET') {
    sendJson(res, 200, {
      status: 'ok',
      service: 'nextai-elastic-punch-backend',
      package: 'global.nextai.punchgame',
      organization: 'nextai.global',
      port: activeServerPort,
      uptimeSeconds: Math.round(process.uptime()),
      brandSanitized: true,
      adKeysMode: 'GOOGLE_OFFICIAL_TEST_IDS',
      tables: {
        modes: state.modes.length,
        weapons: state.weapons.length,
        skins: state.skins.length,
        levels: state.levels.length,
        iapProducts: state.iapProducts.length,
        playerCohorts: state.playerCohorts.length,
        telemetryEvents: state.telemetryEvents.length
      }
    });
    return;
  }

  if (pathname === '/api/v1/config' && req.method === 'GET') {
    sendJson(res, 200, {
      status: 'ok',
      config: state.remoteConfig,
      signature: signHmac(JSON.stringify(state.remoteConfig))
    });
    return;
  }

  if (pathname === '/api/v1/config' && req.method === 'POST') {
    const body = await parseBody(req);
    state.remoteConfig = {
      ...state.remoteConfig,
      ...body
    };
    sendJson(res, 200, {
      status: 'updated',
      config: state.remoteConfig,
      signature: signHmac(JSON.stringify(state.remoteConfig))
    });
    return;
  }

  if (pathname === '/api/v1/catalog' && req.method === 'GET') {
    sendJson(res, 200, {
      status: 'ok',
      appMetadata: state.appMetadata,
      modes: state.modes,
      weapons: state.weapons,
      skins: state.skins,
      levels: state.levels,
      iapProducts: state.iapProducts
    });
    return;
  }

  if (pathname === '/api/v1/iap' && req.method === 'GET') {
    sendJson(res, 200, {
      status: 'ok',
      products: state.iapProducts
    });
    return;
  }

  if (pathname === '/api/v1/iap/verify' && req.method === 'POST') {
    const body = await parseBody(req);
    const skuId = body.skuId || 'remove_ads_punch';
    const product = state.iapProducts.find((p) => p.skuId === skuId) || state.iapProducts[0];
    const receiptPayload = `${skuId}:${product.estimatedPriceUsd}:${Date.now()}`;
    sendJson(res, 200, {
      status: 'verified',
      skuId: product.skuId,
      priceUsd: product.estimatedPriceUsd,
      benefit: product.rewardOrBenefit,
      grantRemoveAds: skuId === 'remove_ads_punch' || skuId === 'premium_weapons_controls',
      grantPremiumControls: skuId === 'premium_weapons_controls',
      bonusCoins: 2500,
      bonusGems: 150,
      hmacSignature: signHmac(receiptPayload)
    });
    return;
  }

  if (pathname === '/api/v1/players' && req.method === 'GET') {
    sendJson(res, 200, {
      status: 'ok',
      cohorts: state.playerCohorts
    });
    return;
  }

  if (pathname === '/api/v1/players/sync' && req.method === 'POST') {
    const body = await parseBody(req);
    const syncState = {
      playerId: body.playerId || 'nextai_player_001',
      currentLevel: Number(body.currentLevel) || 1,
      coins: Number(body.coins) || 1250,
      gems: Number(body.gems) || 85,
      selectedWeapon: body.selectedWeapon || 'BOXING_GLOVE',
      selectedSkin: body.selectedSkin || 'VIKING',
      isRemoveAds: Boolean(body.isRemoveAds),
      isPremiumControls: Boolean(body.isPremiumControls),
      syncedAt: new Date().toISOString()
    };
    sendJson(res, 200, {
      status: 'synced',
      playerState: syncState,
      hmacSignature: signHmac(JSON.stringify(syncState))
    });
    return;
  }

  if (pathname === '/api/v1/telemetry' && req.method === 'POST') {
    const body = await parseBody(req);
    const ev = {
      eventId: state.telemetryEvents.length + 1,
      eventType: body.eventType || 'GAMEPLAY_ACTION',
      gameMode: body.gameMode || 'UNCLE_RAGDOLL_PUNCH',
      weaponCode: body.weaponCode || 'BOXING_GLOVE',
      levelNumber: Number(body.levelNumber) || 1,
      score: Number(body.score) || 100,
      createdAt: new Date().toISOString()
    };
    state.telemetryEvents.push(ev);
    sendJson(res, 200, { status: 'recorded', event: ev });
    return;
  }

  if (pathname === '/api/v1/analytics/olap' && req.method === 'GET') {
    sendJson(res, 200, computeOlapAnalytics());
    return;
  }

  const mimeMap = {
    '.html': 'text/html; charset=utf-8',
    '.js': 'application/javascript; charset=utf-8',
    '.css': 'text/css; charset=utf-8',
    '.json': 'application/json; charset=utf-8',
    '.png': 'image/png',
    '.svg': 'image/svg+xml',
    '.wav': 'audio/wav',
    '.otf': 'font/otf',
    '.ttf': 'font/ttf'
  };

  if (pathname === '/web' || pathname.startsWith('/web/') || pathname.startsWith('/assets/')) {
    const webRoot = path.resolve(__dirname, '..', '..', 'CONVERT', 'apps', 'web');
    const decodedPath = decodeURIComponent(pathname);
    const relPath = (decodedPath === '/web' || decodedPath === '/web/')
      ? 'index.html'
      : decodedPath.replace(/^\/web\//, '').replace(/^\//, '');
    const targetFile = path.join(webRoot, relPath);
    if (fs.existsSync(targetFile) && fs.statSync(targetFile).isFile()) {
      const ext = path.extname(targetFile).toLowerCase();
      res.writeHead(200, { 'Content-Type': mimeMap[ext] || 'application/octet-stream' });
      fs.createReadStream(targetFile).pipe(res);
      return;
    }
  }

  if (pathname.startsWith('/games_catalog/')) {
    const catalogRoot = path.resolve(__dirname, '..', '..', 'CONVERT', 'games_catalog');
    const relPath = pathname.replace(/^\/games_catalog\//, '');
    const targetFile = path.join(catalogRoot, relPath);
    if (fs.existsSync(targetFile) && fs.statSync(targetFile).isFile()) {
      const ext = path.extname(targetFile).toLowerCase();
      res.writeHead(200, { 'Content-Type': mimeMap[ext] || 'application/octet-stream' });
      fs.createReadStream(targetFile).pipe(res);
      return;
    }
  }

  if (pathname === '/' || pathname === '/cms') {
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
    res.end(renderCmsHtml(activeServerPort));
    return;
  }

  sendJson(res, 404, { error: 'Not Found', path: pathname });
});

async function bootstrap() {
  activeServerPort = await findAvailablePort(PREFERRED_PORT, 1000, 10000);
  server.listen(activeServerPort, '0.0.0.0', () => {
    console.log(`[NEXTAI-BACKEND] Server listening on http://127.0.0.1:${activeServerPort}`);
    console.log(`[NEXTAI-CMS]     Admin CMS Portal: http://127.0.0.1:${activeServerPort}/cms`);
    console.log(`[NEXTAI-WEB-HUB] Web Game Hub:     http://127.0.0.1:${activeServerPort}/web`);
  });
}

bootstrap().catch((err) => {
  console.error('[NEXTAI-BACKEND] Failed to start server:', err);
  process.exit(1);
});
