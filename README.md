# NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)

> **Dự án Tái dựng Toàn diện (Full-Stack Reconstruction V2.1.2)**
> - **Nguồn phân tích (Reference Input)**: `SOURCE/` (Unity 2022.3.62f2 IL2CPP + FinalIK VRIK + Deform Mesh Physics, v0.7.2, Build 80)
> - **Định danh mới (Clean Brand Identity)**: `global.nextai.punchgame` (`NextAI Global`, `nextai.technology`, `nextai.solution`)
> - **Tiêu chuẩn Quản trị**: Development Workspace Standard V2.1.2 (Design-Gated + APK-to-Full-Stack Reconstruction + Project Knowledge Learning Loop)

---

## 1. Tổng Quan Dự Án & Kiến Trúc Đích

Dự án tái dựng toàn diện trò chơi vật lý hành động & giải đố thành hệ sinh thái độc lập của **NextAI Solution / NextAI Technology**:
1. **Android Native App (`CONVERT/apps/android/`)**:
   - Xây dựng bằng **Kotlin 1.9.22 + Jetpack Compose (Material 3) + Custom 60FPS Physics & Inverse Kinematics Canvas Engine**.
   - Tái hiện đầy đủ **3 Chế độ chơi (Game Modes)**:
     1. `UNCLE_RAGDOLL_PUNCH`: 15 màn chơi (3 cụm `ScenePath1..3`) với cánh tay lò xo đàn hồi IK (`ElasticArmIkSolver`), mô phỏng vật lý khớp xương Ragdoll (`RagdollPhysicsBody`), **10 Vũ khí (`PunchType`)**, **10 Trang phục nhân vật (`SkinType`)**, tùy chỉnh bảng tên (`NameBubble`), và hệ thống vật cản phá hủy (`ExplosiveBarrel`, `BreakableGlass`, `CryoIceBlock`, `PopBalloon`, `FireTank`).
     2. `MECH_SPIDER_ATTACK`: Chế độ chiến đấu hạ gục Boss Nhện Máy 6 chân IK (`MechSpiderSolver`) kèm vũ khí EMP/Laser & trường lực vật lý.
     3. `PUZZLE_FILL_BONUS`: Chế độ giải đố lấp đầy đường ống năng lượng (`ShapeFillerEngine` & `LevelBasedMiniGame`).
   - Tích hợp **EncryptedSharedPreferences (AES-256-GCM)**, **Google AdMob Official Test IDs**, và đồng bộ trực tiếp với **NextAI Internal Backend API**.
2. **Internal Backend, CMS & OLAP Server (`Backend/` & `CONVERT/Backend/`)**:
   - Xây dựng bằng **TypeScript + Node.js**, chạy thực tế trên cổng nội bộ **`:4680`** (dải `1000..10000`).
   - Cung cấp REST API (`/api/v1/health`, `/api/v1/config`, `/api/v1/catalog`, `/api/v1/iap`, `/api/v1/players`, `/api/v1/telemetry`, `/api/v1/analytics/olap`), giao diện quản trị **NextAI CMS Dashboard (`/cms`)**, và cơ sở dữ liệu **Relational + OLAP Schema**.
3. **Danh Mục Game Độc Lập (`CONVERT/games_catalog/`)**:
   - Tách riêng từng game/chế độ chơi (`01_uncle_ragdoll_punch/`, `02_mech_spider_attack/`, `03_puzzle_fill_bonus/`) kèm `catalog_manifest.json`.
4. **Web Game HTML5 Tổng Hợp (`CONVERT/apps/web/index.html`)**:
   - Cổng Web Game HTML5/Canvas/WebAudio tương tác trực tiếp tất cả các chế độ chơi, kho 10 vũ khí, 10 trang phục, IAP Sandbox, và kết nối trực tiếp tới Backend `:4680`.

---

## 2. Cấu Trúc Thư Mục Chuẩn

- [`AGENTS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/AGENTS.md) — Hiến pháp Runtime dành cho 14 AI Agent (Agent 0 -> Agent 13).
- [`Docs/rules.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/Docs/rules.md) — Quy chuẩn kỹ thuật, đặt tên, bảo mật, kiểm thử và Git.
- [`PROJECT_ERROR.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/PROJECT_ERROR.md) — Bộ nhớ lỗi bền vững (Durable Error Memory).
- [`ACQUIREMENTS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/ACQUIREMENTS.md) — Tri thức & giải pháp kỹ thuật đã chưng cất.
- [`UPDATETODOS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/UPDATETODOS.md) — Bảng theo dõi trạng thái 10 nhiệm vụ trọng tâm.
- [`Tasksrequiring.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/Tasksrequiring.md) — Danh mục khóa/cấu hình Production cần Chủ tịch bổ sung khi phát hành.
- [`CONVERT/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT) — Toàn bộ mã nguồn sạch sau tái dựng (`apps/android`, `apps/web`, `Backend`, `games_catalog`).
- [`Backend/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/Backend) — Máy chủ API, CMS, Relational & OLAP Schema (TypeScript + Node.js, Port `4680`).
- [`VAN-HANH/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/VAN-HANH) — Trung tâm chỉ huy CEO, Giao nhiệm vụ, Báo cáo Agent, Phản biện Agent 13 & Watchdog 24/7.

---

## 3. Hướng Dẫn Khởi Chạy & Kiểm Thử

```powershell
# 1. Khởi chạy Backend API + CMS + Web Hub trên cổng 4680
cd "E:\Decompiler\GAME\of2\com.gtsy.annoying.punch.game -100M\Backend"
npm start

# 2. Biên dịch và chạy Unit Test cho Android App (Kotlin + Jetpack Compose)
cd "E:\Decompiler\GAME\of2\com.gtsy.annoying.punch.game -100M\CONVERT\apps\android"
$env:JAVA_HOME="E:\AndroidSDK\jdk17\jdk-17.0.20.1+1"
.\gradlew.bat assembleDebug testDebugUnitTest

# 3. Kiểm tra Watchdog trung tâm
node "E:\Decompiler\GAME\of2\com.gtsy.annoying.punch.game -100M\VAN-HANH\SOURCE\scripts\always_on_watchdog.js"
```
