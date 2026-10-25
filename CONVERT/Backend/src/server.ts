import * as http from 'http';
import * as fs from 'fs';
import * as path from 'path';
import * as crypto from 'crypto';
import * as net from 'net';

/**
 * NextAI Elastic Punch & Physics Sandbox — Internal Backend Server, CMS & OLAP Engine
 * Package Identity: global.nextai.punchgame
 * Organization: nextai.global | nextai.technology | nextai.solution
 * Port Range Policy: 1000 -> 10000 (Default: 4680)
 */

export interface RemotePhysicsConfig {
  PunchForceNormal: number;
  PunchForceAfterDeath: number;
  ToShakePunch: boolean;
  InterstitialTimer: number;
  FirstInterTimer: number;
  PunchUnlockOffset: number;
  UseYellowCharacter: boolean;
  ShowLootBox: boolean;
  RateUsLevel: number;
  adMobTestKeys: {
    appId: string;
    bannerId: string;
    interstitialId: string;
    rewardedId: string;
    nativeId: string;
    appOpenId: string;
  };
}

export const DEFAULT_PORT = Number(process.env.PORT) || 4680;
export const HMAC_SECRET = 'nextai_solution_technology_global_hmac_2026';

export function signPayloadHmac(data: string): string {
  return crypto.createHmac('sha256', HMAC_SECRET).update(data).digest('hex');
}

export function findAvailablePort(startPort: number, minPort = 1000, maxPort = 10000): Promise<number> {
  return new Promise((resolve, reject) => {
    const tryPort = (port: number) => {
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
