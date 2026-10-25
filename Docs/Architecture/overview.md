# Docs/Architecture/overview.md — KIẾN TRÚC TỔNG THỂ HỆ THỐNG NEXTAI

## 1. Kiến Trúc 4 Tầng Độc Lập (Clean Modular Reconstruction)

```mermaid
flowchart TD
    subgraph Client_Layer["1. Client Layer (Android Kotlin Compose & HTML5 Web Hub)"]
        ComposeUI["Jetpack Compose UI (5 Tabs, HUD, Armory, Paywall, Inspector)"]
        PhysicsEngine["NextAiPunchPhysicsEngine (60FPS Bezier Spring IK + 10-Node Ragdoll + 6-Leg MechSpider + ShapeFiller)"]
        AudioEngine["SoundManager (12 PCM WAV Clips + Extracted FSB5 Banks)"]
        SecureRepo["SecurePlayerRepository (EncryptedSharedPreferences + HMAC-SHA256)"]
        AdBridge["AdMediationBridge (100% Google AdMob Official Test IDs)"]
    end

    subgraph Backend_Layer["2. Internal Backend & CMS Layer (Node.js + TypeScript :4680)"]
        RestApi["REST API (/api/v1/health, /config, /catalog, /iap, /players, /telemetry, /analytics/olap)"]
        CmsPortal["NextAI Admin CMS Dashboard (/cms)"]
        WebPortal["Hosted Web Game Hub (/web)"]
    end

    subgraph Data_Layer["3. Relational & OLAP Data Layer"]
        RelDB["Relational Store (Catalog, Weapons, Skins, IAP SKUs, Player Profiles)"]
        OlapDB["OLAP Aggregations (Cohort LTV, Retention, Weapon Popularity, Level Funnel)"]
    end

    ComposeUI --> PhysicsEngine & AudioEngine & SecureRepo & AdBridge
    SecureRepo <--> RestApi
    RestApi <--> RelDB & OlapDB
    CmsPortal <--> RestApi
```

## 2. Cơ Chế Vật Lý & Toán Học Cốt Lõi
- **Bezier Elastic Arm IK (`PunchController` / `WhipLashController` / `WebShooterController`)**:
  $$B(t) = (1-t)^3 P_0 + 3(1-t)^2 t P_1 + 3(1-t) t^2 P_2 + t^3 P_3, \quad t \in [0, 1]$$
- **Ragdoll Knockback Impulse (`DamageReceiverRagDoll` / `ReceiverRagdoll`)**:
  $$\vec{J} = m \cdot \Delta \vec{v} = \text{PunchForceNormal} \cdot \text{weaponMultiplier} \cdot \hat{d} + \vec{F}_{\text{upward}}$$
  Khi $\text{HP} \le 0$, áp dụng $\text{PunchForceAfterDeath} = 1.65 \times \text{PunchForceNormal}$, làm bật các khớp xương Ragdoll và văng răng/sao choáng.
- **Mech-Spider 6-Leg Procedural IK (`MechSpiderController`)**:
  Mỗi chân nhện máy $i \in \{1..6\}$ giải bài toán IK 2 đoạn xương (`Femur` $L_1$, `Tibia` $L_2$) bám theo chu kỳ bước đi hình sin lệch pha $\phi_i = i \cdot \frac{\pi}{3}$.
- **PuzzleFill Energy Tube (`ShapeFiller`)**:
  Tốc độ nạp đường ống $\frac{d\text{Fill}}{dt} = \text{fillingSpeed}$ khi giữ cò điều hướng và không chạm chướng ngại vật.
