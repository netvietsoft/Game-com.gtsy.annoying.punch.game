# Docs/rules.md — QUY CHUẨN KỸ THUẬT & LUẬT CODE TOÀN DỰ ÁN
**Phiên bản**: 2.1.2  
**Dự án**: NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)

---

## 1. Tech Stack & Phiên Bản Chuẩn

- **Android Client (`CONVERT/apps/android/`)**:
  - Ngôn ngữ: **Kotlin 1.9.22** (JVM Target 17, JDK `E:\AndroidSDK\jdk17\jdk-17.0.20.1+1`)
  - UI & Gameplay Rendering: **Jetpack Compose (BOM 2024.02.00)** + Material 3 + Custom 60FPS Procedural Physics/IK Canvas
  - Android SDK: `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`
  - Build System: Gradle `8.9` + Android Gradle Plugin `8.2.2`
  - Bảo mật cục bộ: `androidx.security:security-crypto:1.1.0-alpha06` (`EncryptedSharedPreferences` + HMAC-SHA256)
- **Backend, CMS & OLAP Server (`Backend/` & `CONVERT/Backend/`)**:
  - Runtime: **Node.js v20.20.2 + TypeScript 5.x**
  - Cổng dịch vụ (Port): **`:4680`** (nằm trong dải `1000 -> 10000`, tự động kiểm tra cổng trống trước khi bind)
  - Database: Relational SQLite/SQL Schema + OLAP Analytical Views khởi tạo từ `SOURCE/Demo Data/schema_and_queries.sql`
- **Web Game Hub (`CONVERT/apps/web/` & `CONVERT/games_catalog/`)**:
  - HTML5 + CSS3 Design Tokens + Vanilla ES2022 Canvas 2D Physics + Web Audio API Synthesizer & WAV Sampler.

---

## 2. Quy Tắc Đặt Tên & Làm Sạch Thương Hiệu (Brand Sanitization)

1. **Cấm tuyệt đối trong `CONVERT/` và `Backend/`**:
   - Không xuất hiện chuỗi package/brand gốc: `com.gtsy`, `gtsy`, `gamesaxis`, `AarApplication`, `Zain.DuckPunch`, `Mateen.DuckPunch`, `DuckPunch`, `annoying-uncle-punch-game`.
2. **Định danh thay thế bắt buộc**:
   - Android Package / Namespace: `global.nextai.punchgame`
   - Tổ chức / Domain: `nextai.global`, `nextai.technology`, `nextai.solution`, `NextAI Global`
3. **Quy ước mã nguồn**:
   - Class / Object / Composable: `PascalCase`
   - Function / Variable / Property: `camelCase`
   - Constant / Enum Entry: `UPPER_SNAKE_CASE`
   - Commit format: `type(scope): subject` (ví dụ: `feat(android): implement 10 weapons and VRIK ragdoll engine`).

---

## 3. Quy Tắc Quảng Cáo Test & Bảo Mật (OWASP MASVS)

1. **Khóa Quảng Cáo Test Bắt Buộc (Google Official Test IDs)**:
   - AdMob App ID: `ca-app-pub-3940256099942544~3347511713`
   - Adaptive Banner: `ca-app-pub-3940256099942544/9214589741`
   - Interstitial: `ca-app-pub-3940256099942544/1033173712`
   - Rewarded Video: `ca-app-pub-3940256099942544/5224354917`
   - Native Advanced: `ca-app-pub-3940256099942544/2247696110`
   - App Open: `ca-app-pub-3940256099942544/9257395921`
2. **Bảo mật Lưu trữ & Mạng**:
   - Không lưu cờ VIP (`isRemoveAds`, `isPremiumControls`) hoặc số dư tiền tệ (`coins`, `gems`) dạng plain-text không kiểm tra toàn vẹn; bắt buộc ký HMAC-SHA256 hoặc bọc qua `EncryptedSharedPreferences`.
   - Không nhúng bất kỳ khóa API Production cũ nào (`EVyTzH4p...`, `AIzaSyCse...`, `ca-app-pub-10424885...`) vào mã nguồn `CONVERT/`.

---

## 4. Quy Tắc Xử Lý Lỗi & Tri Thức Dự Án

- Trước khi sửa lỗi, bắt buộc tra cứu [`PROJECT_ERROR.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/PROJECT_ERROR.md) và [`ACQUIREMENTS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/ACQUIREMENTS.md).
- Chỉ đánh dấu lỗi là `RESOLVED` khi có lệnh kiểm chứng lặp lại được (Repeatable Verification) và cơ chế phòng ngừa (Guardrail).
- Nếu quá 3 lần thử sửa không thành công hoặc thiết bị phần cứng ngoại vi tắt nguồn/ngoài vùng phủ sóng, ghi rõ trạng thái thực tế và báo cáo trung thực.
