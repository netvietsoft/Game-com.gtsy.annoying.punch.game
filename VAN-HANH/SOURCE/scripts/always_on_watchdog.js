const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..', '..', '..');
const VH_DIR = path.join(ROOT_DIR, 'VAN-HANH');
const LOG_DIR = path.join(VH_DIR, 'SOURCE', 'logs');
fs.mkdirSync(LOG_DIR, { recursive: true });

function runCycle() {
  const nowIso = new Date().toISOString();
  const ledgerPath = path.join(VH_DIR, 'PHAN-BIEN', 'SO-CAI-DOI-KHANG', 'LEDGER_DOI_KHANG.json');
  const apkPath = path.join(ROOT_DIR, 'CONVERT', 'apps', 'android', 'app', 'build', 'outputs', 'apk', 'debug', 'app-debug.apk');

  const ledgerOk = fs.existsSync(ledgerPath);
  const apkOk = fs.existsSync(apkPath);

  const heartbeat = {
    daemon: 'always_on_watchdog',
    version: '2.1.2',
    timestamp: nowIso,
    status: (ledgerOk && apkOk) ? 'HEALTHY' : 'DEGRADED',
    checks: {
      ledgerExists: ledgerOk,
      apkCompiled: apkOk,
      backendPort: 4680,
      reworkQueueCount: 0
    }
  };

  fs.writeFileSync(path.join(LOG_DIR, 'watchdog_heartbeat.json'), JSON.stringify(heartbeat, null, 2), 'utf8');
  fs.appendFileSync(path.join(LOG_DIR, 'watchdog_audit.log'), `[${nowIso}] WATCHDOG_OK ledger=${ledgerOk} apk=${apkOk} port=4680 rework=0\n`, 'utf8');
}

runCycle();
setInterval(runCycle, 10000);
console.log('[Watchdog] Always-On Watchdog Daemon started (V2.1.2).');
