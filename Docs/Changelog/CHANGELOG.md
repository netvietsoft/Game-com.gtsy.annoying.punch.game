# Docs/Changelog/CHANGELOG.md — LỊCH SỬ PHÁT HÀNH SẢN PHẨM

## [1.0.0] — 2026-10-25
### Added
- Tái dựng toàn diện ứng dụng Android **NextAI Elastic Punch & Physics Sandbox** (`global.nextai.punchgame`) bằng Kotlin 1.9.22 + Jetpack Compose.
- Triển khai Engine vật lý 60FPS `NextAiPunchPhysicsEngine` hỗ trợ 3 chế độ chơi (`UNCLE_RAGDOLL_PUNCH`, `MECH_SPIDER_ATTACK`, `PUZZLE_FILL_BONUS`), 10 vũ khí (`PunchType`), 10 trang phục (`SkinType`), bảng tên tùy chỉnh (`NameBubble`) và 5 loại vật cản phá hủy.
- Xây dựng Backend TypeScript + Node.js + CMS + Relational & OLAP Schema chạy trên cổng `:4680`.
- Trích xuất 27 ngân hàng âm thanh `FSB5` từ `resources.resource` và tích hợp 12 hiệu ứng âm thanh PCM WAV chuẩn.
- Xây dựng thư mục tổng hợp từng game riêng tại `CONVERT/games_catalog/` và Web Game HTML5 Hub tại `CONVERT/apps/web/index.html`.
### Security
- Làm sạch 100% thương hiệu gốc (`gtsy`, `gamesaxis`, `Zain.DuckPunch`, `Mateen.DuckPunch`).
- Thay thế toàn bộ khóa quảng cáo bằng Google Official Test Ad Unit IDs (`ca-app-pub-3940256099942544/*`).
- Tích hợp `EncryptedSharedPreferences` và chữ ký toàn vẹn `HMAC-SHA256`.
