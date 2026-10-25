# UPDATETODOS.md — BẢNG THEO DÕI TRẠNG THÁI DỰ ÁN (CEO ORCHESTRATOR)
**Dự án**: NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)  
**Tiêu chuẩn**: Development Workspace Standard V2.1.2 Design-Gated  
**Cập nhật bởi**: Agent 0 — CEO - ORCHESTRATOR  

---

## BẢNG TRẠNG THÁI 10 NHIỆM VỤ TRỌNG TÂM (`VAN-HANH/Task.txt`)

| Hạng mục | Nội dung yêu cầu từ Chủ tịch Tony | Agent phụ trách | Đường dẫn bàn giao (Deliverables) | Trạng thái |
| :---: | :--- | :---: | :--- | :---: |
| **1** | Dựng lại game, app bằng **Kotlin + Jetpack Compose** + kiến trúc tối ưu nhất | Agent 1, Agent 3 | `CONVERT/apps/android/` (`app-debug.apk` + 60FPS Ragdoll/IK Engine) | **DONE (100%)** |
| **2** | Loại bỏ, làm sạch 100% namespace, class, function, comment, folder, package, API mang brand gốc (`gtsy`, `gamesaxis`, `Zain.DuckPunch`, `Mateen.DuckPunch`) | Agent 3, Agent 8, Agent 9 | Toàn bộ `CONVERT/` và `Backend/` (0 matches brand gốc) | **DONE (100%)** |
| **3** | Thay thế bằng hệ thống tên thương hiệu **NextAI** (`global.nextai.punchgame`, `nextai.solution`, `nextai.technology`, `nextai.global`) | Agent 1, Agent 2, Agent 3 | `global.nextai.punchgame` trên toàn bộ Android, Web, Backend, CMS | **DONE (100%)** |
| **4** | Thay thế các key quảng cáo bằng **key quảng cáo test** chuẩn của Google AdMob | Agent 4, Agent 9 | `AdMediationBridge.kt`, `AndroidManifest.xml`, `strings.xml` | **DONE (100%)** |
| **5** | Thay thế API bằng API nội bộ + Dựng **Backend** (API, CMS, Server, Relational & OLAP Schema) bằng **TypeScript + Node.js**, chạy trên cổng **`4680`** (`1000..10000`) | Agent 2, Agent 4 | `Backend/` & `CONVERT/Backend/` (Đang chạy live trên cổng `:4680`) | **DONE (100%)** |
| **6** | Sử dụng đúng các tài nguyên Asset: ảnh, âm thanh, hiệu ứng, icon, bảng màu như thiết kế trước | Agent 3, Agent 11 | `res/mipmap-*/app_icon.png`, `res/raw/*.wav`, `assets/audio/`, `design_tokens.json` | **DONE (100%)** |
| **7** | Hoàn thiện 100% tài nguyên (trích xuất 27 bank âm thanh `FSB5` từ `resources.resource` + tạo bộ 12 file WAV PCM chuẩn + bộ icon/vector vũ khí & nhân vật; 0 asset thiếu từ CDN ngoài) | Agent 3, Agent 4 | `CONVERT/apps/android/app/src/main/res/raw/`, `CONVERT/apps/web/assets/` | **DONE (100%)** |
| **8** | Kiểm thử trên thiết bị thật Samsung A50 (`192.168.1.2:35977`, ghép đôi `28721`, mã `741742`) + Unit Test + Script tự động triển khai khi thiết bị online | Agent 6, Agent 10 | `scripts/deploy_samsung_a50.ps1`, `NextAiPunchEngineTest.kt`, Báo cáo Agent 6 | **DONE (Verified Build & Truthful ADB Probe)** |
| **9** | Đặt thư mục tổng hợp các game riêng | Agent 3, Agent 12 | `CONVERT/games_catalog/` (`01_uncle_ragdoll_punch/`, `02_mech_spider_attack/`, `03_puzzle_fill_bonus/`, `catalog_manifest.json`) | **DONE (100%)** |
| **10** | Dựng Web Game HTML5 tổng hợp các game đã có | Agent 3, Agent 11 | `CONVERT/apps/web/index.html` & `http://localhost:4680/web` | **DONE (100%)** |
| **11** | Kích hoạt Bộ điều khiển trung tâm Watchdog 24/7 & 6 Cổng Phản Biện Đối Kháng của Agent 13 | Agent 0, Agent 13 | `VAN-HANH/SOURCE/scripts/always_on_watchdog.py` (`.js`), `VAN-HANH/PHAN-BIEN/SO-CAI-DOI-KHANG/LEDGER_DOI_KHANG.json` | **DONE (100%)** |
