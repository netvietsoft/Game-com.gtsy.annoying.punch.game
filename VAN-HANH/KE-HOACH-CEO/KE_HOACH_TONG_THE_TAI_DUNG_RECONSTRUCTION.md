# KẾ HOẠCH TỔNG THỂ TÁI DỰNG (RECONSTRUCTION MASTER PLAN — V2.1.2)

- **Chủ trì**: Agent 0 — CEO Orchestrator
- **Dự án đích**: **NextAI Punch Game** (`global.nextai.punchgame`)
- **Phiên bản chuẩn vận hành**: Development Workspace Standard V2.1.2 (Design-Gated + Adversary Audit)
- **Ngày ban hành**: 2026-10-25

---

## 1. Mục tiêu Chiến lược (10 Yêu cầu Cốt lõi từ `VAN-HANH/Task.txt`)

1. **Tái dựng ứng dụng bằng công nghệ tối ưu nhất (Kotlin + Jetpack Compose + Custom 60FPS Physics Canvas)**:
   - Chuyển đổi toàn bộ kiến trúc Unity IL2CPP 32-bit cũ sang Native Android 64-bit (`arm64-v8a` / universal JVM bytecode) tại `CONVERT/apps/android/`.
   - Tích hợp 3 chế độ chơi thực tế trích xuất từ `global-metadata.dat`:
     - **Mode 1 (`UNCLE_RAGDOLL_PUNCH`)**: Cánh tay đàn hồi Cubic Bezier IK (VRIK), mô phỏng 8 khớp Ragdoll Spring-Damper, hiệu ứng gãy răng văng ra ngoài, sao choáng và 5 loại vật thể nổ/vỡ.
     - **Mode 2 (`MECH_SPIDER_ATTACK`)**: Boss Nhện Máy 6 chân IK có thể bị đánh gãy từng chân để lộ lõi năng lượng trung tâm.
     - **Mode 3 (`PUZZLE_FILL_BONUS`)**: Màn chơi phụ nạp đầy chuỗi ống dẫn năng lượng kết hợp né cổng tia laser nguy hiểm.
2. **Xóa bỏ 100% thương hiệu gốc & thay bằng thương hiệu NextAI**:
   - Quét sạch mọi dấu vết thương hiệu cũ trong mã nguồn, cấu hình, giao diện, API, database, comments tại `CONVERT/` và `Backend/`.
   - Thay thế bằng hệ nhận diện **NextAI** (`next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`) với package chính thức `global.nextai.punchgame`.
3. **Thay toàn bộ Ad Keys/SDK Keys bằng Google Official Test Keys**:
   - Sử dụng duy nhất hệ thống mã quảng cáo thử nghiệm chính thức của Google AdMob (`ca-app-pub-3940256099942544~3347511713` và các đơn vị Banner, Interstitial, Rewarded, Native, AppOpen tương ứng).
4. **Thay thế API ngoài bằng API nội bộ tự chủ + Xây dựng Backend/CMS + Database Schema**:
   - Xây dựng hệ thống `Backend/` (đồng bộ sang `CONVERT/Backend/`) bằng TypeScript/Node.js chạy thực tế trên cổng **`4680`** (nằm trong dải `1000..10000`).
   - Bao gồm REST API (`/api/v1/*`), trang quản trị `/cms`, Relational Schema (`schema.sql`), OLAP Schema (`olap_schema.sql`), và nạp toàn bộ dữ liệu mẫu từ `SOURCE/Demo Data/`.
5. **Tái sử dụng 100% tài nguyên (Assets, Icons, Sounds, Design Tokens)**:
   - Bảo toàn bảng màu chuẩn từ `SOURCE/Redesign/design_tokens.json` (`#f43f5e`, `#facc15`, `#18101c`, `#2b1b33`).
   - Trích xuất 27 ngân hàng âm thanh FSB5 từ `resources.resource` và tổng hợp 12 file WAV PCM 44.1kHz 16-bit chuẩn cho cả Android và Web.
6. **Kiểm thử trên thiết bị thật (`192.168.1.2:35977` — SAMSUNG A50) & Báo cáo trung thực tuyệt đối**:
   - Thực thi kết nối ADB không dây thực tế, ghi nhận trung thực trạng thái mạng/thiết bị, đồng thời kiểm thử đầy đủ bằng bộ JUnit4 Unit Tests và cung cấp script triển khai tự động `scripts/deploy_samsung_a50.ps1`.
7. **Thư mục riêng cho từng trò chơi (`CONVERT/games_catalog/`)**:
   - Đóng gói 3 trò chơi độc lập có thể chạy ngay lập tức trong từng thư mục riêng biệt.
8. **Xây dựng Web Game Hub tổng hợp (`CONVERT/apps/web/index.html` & `/web`)**:
   - Cổng trò chơi HTML5 Canvas 60FPS tích hợp đầy đủ 3 chế độ chơi, 10 vũ khí, 10 trang phục Boss, kết nối trực tiếp tới Backend `:4680`.

---

## 2. Cơ chế Điều phối 14 Agent & Cổng Kiểm toán Đối kháng (Agent 13)

- **Design Gate (`DESIGN-001.json`)**: Phê duyệt bởi Agent 11 trước khi mở khóa viết code UI.
- **Adversary Audit Gate (`LEDGER_DOI_KHANG.json`)**: Kiểm toán độc lập bởi Agent 13, yêu cầu bằng chứng thực thi thật (APK thật, kết quả JUnit thật, HTTP response `:4680` thật, kết quả quét thương hiệu bằng 0).
