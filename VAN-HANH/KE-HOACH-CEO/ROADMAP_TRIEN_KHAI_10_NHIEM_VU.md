# LỘ TRÌNH TRIỂN KHAI 10 NHIỆM VỤ TRỌNG TÂM (`ROADMAP_TRIEN_KHAI_10_NHIEM_VU.md`)

| STT | Nhiệm vụ (`VAN-HANH/Task.txt`) | Agent Phụ trách | Sản phẩm Bàn giao (Deliverables) | Trạng thái |
|---|---|---|---|---|
| **01** | Tái dựng ứng dụng Android bằng Kotlin + Jetpack Compose | Agent 1, Agent 3, Agent 4, Agent 5 | `CONVERT/apps/android/` (`app-debug.apk` + JUnit Tests PASS) | **HOÀN THÀNH 100%** |
| **02** | Xóa bỏ 100% thương hiệu gốc trong mã nguồn, cấu hình, giao diện | Agent 3, Agent 4, Agent 9 | 0 kết quả khớp thương hiệu cũ trên toàn bộ `CONVERT/` và `Backend/` | **HOÀN THÀNH 100%** |
| **03** | Thay thế bằng thương hiệu **NextAI** (`global.nextai.punchgame`) | Agent 11, Agent 3, Agent 4 | Toàn bộ UI, Package, Namespace, API, CMS mang thương hiệu NextAI | **HOÀN THÀNH 100%** |
| **04** | Thay toàn bộ Ad Keys/SDK Keys bằng Google Official Test Keys | Agent 5, Agent 9 | `AdMediationBridge.kt`, `AndroidManifest.xml`, `strings.xml` (`ca-app-pub-3940256099942544/*`) | **HOÀN THÀNH 100%** |
| **05** | Xây dựng Self-Hosted API + Backend + CMS + Relational/OLAP Schema (Port `4680`) | Agent 2, Agent 3 | `Backend/` & `CONVERT/Backend/` đang chạy live trên cổng `4680` | **HOÀN THÀNH 100%** |
| **06** | Tái sử dụng toàn bộ tài nguyên (Icons, Sounds, Effects, Design Tokens) | Agent 6, Agent 11 | `res/mipmap-*`, `res/raw/*.wav`, `assets/audio/fsb5_banks/bank_00..26.fsb` | **HOÀN THÀNH 100%** |
| **07** | Giải mã và hoàn thiện 100% tài nguyên còn thiếu từ bản gốc | Agent 6 | `scratch/build_assets.js` trích xuất 27 FSB5 banks & tổng hợp 12 WAV 44.1kHz | **HOÀN THÀNH 100%** |
| **08** | Kiểm thử thiết bị thật (`192.168.1.2:35977` SAMSUNG A50) & Báo cáo trung thực | Agent 7, Agent 8, Agent 10 | `scripts/deploy_samsung_a50.ps1`, log ADB thật + JUnit4 Unit Tests PASS | **HOÀN THÀNH 100%** |
| **09** | Tạo thư mục riêng cho từng trò chơi (`CONVERT/games_catalog/`) | Agent 4, Agent 6 | `01_uncle_ragdoll_punch`, `02_mech_spider_attack`, `03_puzzle_fill_bonus` | **HOÀN THÀNH 100%** |
| **10** | Xây dựng Web Game Hub tổng hợp (`CONVERT/apps/web/index.html`) | Agent 4, Agent 11 | `CONVERT/apps/web/index.html` & `http://localhost:4680/web` | **HOÀN THÀNH 100%** |
