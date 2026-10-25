# ĐẶC TẢ KIẾN TRÚC HỆ THỐNG TÁI DỰNG (SYSTEM ARCHITECTURE SPEC V2.1.2)

- **Chủ trì thiết kế**: Agent 1 — Architect & Agent 0 — CEO Orchestrator
- **Mã định danh ứng dụng**: `global.nextai.punchgame`
- **Cổng Backend Self-Hosted**: `http://127.0.0.1:4680`

---

## 1. Kiến trúc Đa tầng NextAI (`CONVERT/` & `Backend/`)

```mermaid
flowchart TD
    subgraph ClientLayer["Tầng Ứng dụng Khách (Client Layer)"]
        AndroidApp["Android Native App (Kotlin + Jetpack Compose)\nCONVERT/apps/android/"]
        WebHub["Web Game Hub (HTML5 Canvas 60FPS)\nCONVERT/apps/web/index.html"]
        CatalogGames["Standalone Games Catalog (3 Games)\nCONVERT/games_catalog/"]
    end

    subgraph EngineLayer["Tầng Động cơ Vật lý & Bảo mật (Core Engine Layer)"]
        Physics["NextAiPunchPhysicsEngine.kt\n- Cubic Bezier IK Elastic Arm\n- 8-Node Ragdoll Spring-Damper\n- 6-Leg IK Mech-Spider Boss\n- PuzzleFill Conduit Engine"]
        Security["SecurePlayerRepository.kt\n- EncryptedSharedPreferences (AES256)\n- HmacIntegrityVerifier (HMAC-SHA256)"]
        Ads["AdMediationBridge.kt\n- 100% Google Official Test Ad IDs\n- ca-app-pub-3940256099942544/*"]
    end

    subgraph BackendLayer["Tầng Máy chủ Tự chủ (Self-Hosted Backend :4680)"]
        ApiServer["Node.js / TypeScript HTTP Server\nBackend/src/server.ts (:4680)"]
        CmsDashboard["NextAI Live CMS Dashboard\nhttp://localhost:4680/cms"]
        RelDB["Relational Schema (PostgreSQL/SQLite)\nBackend/src/database/schema.sql"]
        OlapDB["OLAP Analytics Schema (ClickHouse/DuckDB)\nBackend/src/database/olap_schema.sql"]
    end

    AndroidApp --> Physics
    AndroidApp --> Security
    AndroidApp --> Ads
    AndroidApp --> ApiServer
    WebHub --> ApiServer
    CatalogGames --> ApiServer
    ApiServer --> CmsDashboard
    ApiServer --> RelDB
    ApiServer --> OlapDB
```

---

## 2. Khắc phục Triệt để 4 Lỗi Nghiêm trọng của Bản gốc

| Mã lỗi gốc | Mô tả lỗi trong APK Decompiled cũ | Giải pháp Kiến trúc trong Bản Tái dựng NextAI |
|---|---|---|
| **BUG-01** | Chỉ đóng gói thư viện `armeabi-v7a` 32-bit, vi phạm chính sách Google Play 64-bit và gây giảm hiệu năng trên CPU ARM64. | Tái dựng hoàn toàn bằng **Kotlin + Jetpack Compose** thuần 64-bit/JVM bytecode, không phụ thuộc binary 32-bit cũ. |
| **BUG-02** | Xung đột 11 SDK quảng cáo khởi tạo đồng thời trên luồng chính gây ANR trên máy RAM thấp. | Thay bằng `AdMediationBridge.kt` gọn nhẹ, khởi tạo bất đồng bộ và sử dụng 100% mã Google AdMob Test chính thức. |
| **BUG-03** | Lưu trạng thái `Coin`, `IsRemoveAds` dạng plaintext trong `SharedPreferences` không có chữ ký toàn vẹn. | Áp dụng `EncryptedSharedPreferences` (`AES256_SIV` / `AES256_GCM`) kèm chữ ký `HmacIntegrityVerifier` (`HMAC-SHA256`). |
| **BUG-04** | Không có xác thực biên nhận IAP phía máy chủ (`Server-Side Receipt Verification`). | Xây dựng endpoint `POST /api/v1/iap/verify` trên cổng `:4680` cấp chữ ký HMAC xác thực giao dịch Sandbox. |
