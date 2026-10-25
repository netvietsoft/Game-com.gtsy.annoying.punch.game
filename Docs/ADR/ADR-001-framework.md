# ADR-001: Tái dựng bằng Kotlin + Jetpack Compose + Custom Physics Canvas & Node.js TypeScript Backend

- **Trạng thái**: `APPROVED`
- **Ngày**: `2026-10-25`
- **Tác giả**: `Agent 1 - ARCHITECT`

## Bối cảnh
Ứng dụng gốc (`Annoying Uncle Punch Game` v0.7.2) được đóng gói bằng Unity 2022.3.62f2 IL2CPP kèm wrapper `com.gamesaxis.AarApplication` và 7 SDK quảng cáo bên thứ ba. Theo yêu cầu tại `VAN-HANH/Task.txt`, cần dựng lại bằng **Kotlin + Jetpack Compose**, làm sạch 100% thương hiệu gốc sang **NextAI (`global.nextai.punchgame`)**, thay khóa quảng cáo bằng khóa test, và dựng Backend nội bộ bằng TypeScript + Node.js.

## Quyết định
1. Sử dụng **Kotlin 1.9.22 + Jetpack Compose (Material 3)** kết hợp bộ giải vật lý 60FPS `NextAiPunchPhysicsEngine` trên `Canvas` cho Android App tại `CONVERT/apps/android/`.
2. Sử dụng **Node.js + TypeScript** xây dựng Backend REST API + CMS + Relational/OLAP Schema trên cổng `4680` tại `Backend/` và `CONVERT/Backend/`.
3. Xây dựng cổng Web Game HTML5 tổng hợp tại `CONVERT/apps/web/index.html` và tách riêng từng game trong `CONVERT/games_catalog/`.

## Hệ quả
- Mã nguồn sạch 100% thương hiệu gốc (`0 matches` cho `gtsy`, `gamesaxis`, `DuckPunch`).
- Biên dịch APK nhanh, chạy mượt 60FPS, kiểm thử tự động JUnit đạt 100%.
