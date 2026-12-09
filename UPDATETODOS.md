# UPDATETODOS.md — BẢNG THEO DÕI TRẠNG THÁI DỰ ÁN (CEO ORCHESTRATOR)
**Dự án**: NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)  
**Tiêu chuẩn**: Development Workspace Standard V2.1.2 Design-Gated  
**Cập nhật lần cuối**: `2026-11-04T18:36:00+07:00`  
**Cập nhật bởi**: Agent 0 — CEO - ORCHESTRATOR  

---

## BẢNG TRẠNG THÁI 13 NHIỆM VỤ TRỌNG TÂM (`VAN-HANH/Task.txt` & Yêu cầu Mở rộng)

| Hạng mục | Nội dung yêu cầu từ Chủ tịch Tony | Agent phụ trách | Đường dẫn bàn giao (Deliverables) | Trạng thái |
| :---: | :--- | :---: | :--- | :---: |
| **1** | Dựng lại game, app bằng **Kotlin + Jetpack Compose** + kiến trúc tối ưu nhất | Agent 1, Agent 3 | `CONVERT/apps/android/` (`app-debug.apk` + 60FPS Ragdoll/IK Engine) | **DONE (100%)** |
| **2** | Loại bỏ, làm sạch 100% namespace, class, function, comment, folder, package, API mang brand gốc (`gtsy`, `gamesaxis`, `Zain.DuckPunch`, `Mateen.DuckPunch`) | Agent 3, Agent 8, Agent 9 | Toàn bộ `CONVERT/` và `Backend/` (0 matches brand gốc) | **DONE (100%)** |
| **3** | Thay thế bằng hệ thống tên thương hiệu **NextAI** (`global.nextai.punchgame`, `nextai.solution`, `nextai.technology`, `nextai.global`) | Agent 1, Agent 2, Agent 3 | `global.nextai.punchgame` trên toàn bộ Android, Web, Backend, CMS | **DONE (100%)** |
| **4** | Thay thế các key quảng cáo bằng **key quảng cáo test** chuẩn của Google AdMob | Agent 4, Agent 9 | `AdMediationBridge.kt`, `AndroidManifest.xml`, `strings.xml` | **DONE (100%)** |
| **5** | Thay thế API bằng API nội bộ + Dựng **Backend** (API, CMS, Server, Relational & OLAP Schema) bằng **TypeScript + Node.js**, chạy trên cổng **`4680`** (`1000..10000`) | Agent 2, Agent 4 | `Backend/` & `CONVERT/Backend/` (Đang chạy live trên cổng `:4680`) | **DONE (100%)** |
| **6** | Sử dụng đúng các tài nguyên Asset: ảnh, âm thanh, hiệu ứng, icon, bảng màu như thiết kế trước | Agent 3, Agent 11 | `res/mipmap-*/app_icon.png`, `res/raw/*.wav`, `assets/audio/`, `assets/sprites/` | **DONE (100%)** |
| **7** | Hoàn thiện 100% tài nguyên (trích xuất 27 bank âm thanh `FSB5` từ `resources.resource` + 35 file WAV gốc + 141 sprite PNG chuẩn từ `sharedassets0/1` & `resources.assets`) | Agent 3, Agent 4 | `CONVERT/apps/android/app/src/main/assets/`, `CONVERT/apps/web/assets/` | **DONE (100%)** |
| **8** | Kiểm thử trên thiết bị thật Samsung A50 (`192.168.1.2:39615` / `35977`, ghép đôi `28721`) + Unit Test + Script tự động triển khai | Agent 6, Agent 10 | `scripts/deploy_samsung_a50.ps1`, `NextAiPunchEngineTest.kt`, Báo cáo Agent 6 | **DONE (100%)** |
| **9** | Đặt thư mục tổng hợp các game riêng | Agent 3, Agent 12 | `CONVERT/games_catalog/` (`01_uncle_ragdoll_punch/`, `02_mech_spider_attack/`, `03_puzzle_fill_bonus/`, `catalog_manifest.json`) | **DONE (100%)** |
| **10** | Dựng Web Game HTML5 tổng hợp các game đã có | Agent 3, Agent 11 | `CONVERT/apps/web/index.html` & `http://localhost:4680/web` | **DONE (100%)** |
| **11** | Kích hoạt Bộ điều khiển trung tâm Watchdog 24/7 & 6 Cổng Phản Biện Đối Kháng của Agent 13 | Agent 0, Agent 13 | `VAN-HANH/SOURCE/scripts/always_on_watchdog.py` (`.js`), `VAN-HANH/PHAN-BIEN/SO-CAI-DOI-KHANG/LEDGER_DOI_KHANG.json` | **DONE (100%)** |
| **12** | Đóng gói bản Release `.aab` & `.apk` **`V 11 (2.1)`** đạt chuẩn 5 tiêu chí Google Play Console (**Target API 36**, **Play Billing 9.1.0**, **<500MB**, **16 KB Memory Page Sizes** `AGP 8.7.3`, **Zero Device & Network Abuse**) + Ký bằng `Stickfight.keystore` & xuất `upload_certificate.pem` | Agent 5, Agent 9, Agent 10 | `info/global.nextai.punchgame_v2.1_code11_API36.aab`, `info/com.herostick.stickwar_v2.1_code11_API36.aab`, `info/global.nextai.punchgame_v2.1_code11_API36.apk`, `info/upload_certificate.pem` | **DONE (100%)** |
| **13** | Chuẩn hóa 100% Giao diện Gốc Unity 1:1 (`level0`, `level1`, `resources.assets`) bằng hệ thống **XML chuẩn** (`colors.xml`, `dimens.xml`, `strings.xml`, 11 `res/layout/*.xml`, `ui_design_spec.xml`), **9-Slice** và **Asset chuẩn 100%** để Designer làm Redesign | Agent 1, Agent 3, Agent 11, Agent 12 | `CONVERT/DESIGNER_REDESIGN_GUIDE.md`, `CONVERT/DESIGNER_REDESIGN_SPEC.xml`, `res/xml/ui_design_spec.xml`, `res/values/*.xml`, `res/layout/*.xml`, `UiDesignSpecParser.kt`, `NextAiPunchApp.kt`, `CONVERT/apps/web/index.html` | **DONE (100%)** |
