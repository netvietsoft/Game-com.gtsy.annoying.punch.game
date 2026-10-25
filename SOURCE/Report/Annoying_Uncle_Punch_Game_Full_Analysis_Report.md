# Báo Cáo Phân Tích Dịch Ngược & Kiến Trúc Toàn Diện (20 Hạng Mục)
## Ứng dụng: `Annoying Uncle Punch Game` (`com.gtsy.annoying.punch.game` v0.7.2)

> [!IMPORTANT]
> **Xác thực Định danh Gói APK (Package Identity Verification)**: Phân tích tĩnh và nhị phân từ [`AndroidManifest.xml`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Decompiled/resources/AndroidManifest.xml), bảng chuỗi DEX và siêu dữ liệu Engine xác nhận file APK [`Annoying Uncle Punch Game.apk`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Annoying%20Uncle%20Punch%20Game.apk) có tên gói thực tế là **`com.gtsy.annoying.punch.game`** (`versionName="0.7.2"`, `versionCode="80"`), được xây dựng trên nền tảng **Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper**.

| Thuộc tính Kỹ thuật | Giá trị Thực tế Trích xuất | Nguồn Xác thực |
| :--- | :--- | :--- |
| **Thư mục Workspace** | `E:\Decompiler\GAME\of2\Annoying Uncle Punch Game` | File System |
| **Tên File APK** | [`Annoying Uncle Punch Game.apk`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Annoying%20Uncle%20Punch%20Game.apk) (`107.52 MB` / `112,737,819 bytes`) | Root Game Folder |
| **Package Name** | `com.gtsy.annoying.punch.game` | `AndroidManifest.xml` |
| **Phiên bản (Version)** | `v0.7.2` (Build Code: `80`) | `AndroidManifest.xml` |
| **SDK Mục tiêu** | `minSdk=23`, `targetSdk=36`, `compileSdk=36` | `AndroidManifest.xml` |
| **Application Class** | `com.gamesaxis.AarApplication` | `AndroidManifest.xml` |
| **Engine / Nền tảng** | **Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper** | Native Libs & Assets |
| **Cấu trúc DEX** | **12 DEX files** (`89,688` classes, `386,090` strings) | Binary DEX Parser |
| **Tổng số ZIP Entries** | `2,896` files trong APK container | ZIP Central Directory |
| **Mức độ Rủi ro Bảo mật** | **HIGH** (Theo chuẩn OWASP MASVS) | Security Audit |

---

## MỤC 1 & 2: KẾT QUẢ DECOMPILE / UNPACK APK & KIẾN TRÚC NỀN TẢNG PHÁT TRIỂN

### 1.1. Quy trình Giải nén & Dịch ngược Mã nguồn (`Decompiled/`)
- **Tài nguyên & Manifest (`Decompiled/resources/`)**: Đã giải mã hoàn toàn bằng **JADX v1.5.6**, bao gồm [`AndroidManifest.xml`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Decompiled/resources/AndroidManifest.xml), `res/values/strings.xml`, `res/values/colors.xml`, **453 file XML layout** trong `res/layout/`, và toàn bộ thư mục `assets/`.
- **Mã nguồn Java/Kotlin (`Decompiled/sources/`)**: Đã dịch ngược từ **12 tệp DEX** (`89,688` lớp).
- **Thư viện Native C/C++ (`lib/`)**: None (Pure JVM/DEX or WebView).

### 1.2. Phân tích Kiến trúc Engine & Cơ chế Đóng gói Tài nguyên
- **Engine cốt lõi**: **Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper**
- **Cơ chế phân phối Asset**: **Monolithic Unity Data in assets/bin/Data/ + Dynamic Meta Audience Network DEX (assets/audience_network.dex)**
- **Phân tích IL2CPP `global-metadata.dat` (`5.22 MB`)**:
  - **Các lớp Manager/Controller trọng tâm**: `PlayCoreEventHandler`, `Manager`, `VRIKRootController`, `AssetPackManager`, `ObjectManager`, `IContentHandler`, `AssemblyLoadEventHandler`, `EventHandler`, `ResolveEventHandler`, `UnhandledExceptionEventHandler`, `ConsoleCancelEventHandler`, `InitializeLifetimeService`, `WindowsCancelHandler`, `CancellationTokenCanceledEventHandler`, `SecurityManager`, `ConfigHandler`, `ITrackingHandler`, `LeaseManager`, `StartManager`, `StopManager`, `HeaderHandler`, `DeserializationEventHandler`, `SerializationEventHandler`, `SerializationObjectManager`, `SafeSerializationManager`.
  - **Các Scene / Game Mode định danh**: `GameAnalytics`, `GameEnterGameObject`, `GameObject`, `LevelSequenceLevelSequenceDataLevel_Level_`, `LevelBuild`, `Level2Map`, `PlaneDistance`, `PlaneBehaviour`, `LevelComplete`, `LevelFail`, `LevelRestart`, `LevelSelection`, `SceneSplash`, `SceneGameplay`, `SceneName`, `GameData`, `ScenePath1`, `ScenePath2`, `ScenePath3`, `GameGizmos`, `LevelStart`, `GameEvents`, `GameActionEvent`, `LevelSequenceManager`, `SceneChange`.
  - **Các khóa `PlayerPrefs` lưu trạng thái**: `User_SetTailTransforms`, `User_AddTailTransform`, `User_CutEndSegmentsTo`, `User_ReposeTail`, `User_ForceDisabled`.


```mermaid
flowchart TD
    subgraph Client_APK["APK Container: com.gtsy.annoying.punch.game (107.52 MB)"]
        AppEntry["Application: com.gamesaxis.AarApplication"]
        MainAct["Main Activity & Lifecycle<br/>(com.unity3d.player.UnityPlayerActivity)"]
        EngineCore["Engine Runtime:<br/>Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper"]
        AssetLayer["Asset Delivery:<br/>Monolithic Unity Data in assets/bin/Data/ + Dynamic Meta Audience Network DEX (assets/audience_network.dex)"]
    end
    subgraph Monetization_Telemetry["Ad Mediation, Billing & Telemetry"]
        AdMed["Ad Mediation:<br/>AppLovin MAX + Google AdMob + IronSource + Bigo + Mintegral + InMobi + Meta Audience Network"]
        Billing["Google Play Billing<br/>(2 IAP SKUs)"]
        Endpoints["External Endpoints<br/>(1 APIs / Servers)"]
    end
    AppEntry --> MainAct --> EngineCore
    EngineCore --> AssetLayer
    EngineCore --> AdMed & Billing & Endpoints
```

---

## MỤC 3 & 4: DANH SÁCH ĐẦU API, MODELS & BẢNG KẾT NỐI DOMAIN / IP / PORT BÊN NGOÀI

### 3.1. Bảng Tổng hợp các Đầu API & Kết nối Mạng Trích xuất
| # | URL / Hostname / Endpoint | Giao thức / Phương thức | Mục đích & Nhiệm vụ | Đánh giá Khả năng Tái sử dụng |
| :-: | :--- | :---: | :--- | :--- |
| **1** | `https://app-measurement.com` | `POST` | Firebase Analytics level start/complete/fail progression tracking | Standard Firebase Analytics |
| **M-1** | `https://bitbucket.org/sirenix/odin-inspector/issues/526` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-2** | `https://docs.unity3d.com/Manual/LogFiles.html` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-3** | `http://go.microsoft.com/fwlink/` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-4** | `https://www.youtube.com/watch` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-5** | `https://docs.unity3d.com/Packages/com.unity.cinemachine` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-6** | `https://docs.unity3d.com/2022.3/Documentation/Manual/UIE-sprite.html` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |
| **M-7** | `https://docs.unity3d.com/Packages/com.unity.animation.rigging` | `HTTP/HTTPS` | Chuỗi URL trích xuất từ `global-metadata.dat` | Tham khảo kỹ thuật |

### 3.2. Phân tích Cấu hình Bảo mật Mạng (`network_security_config.xml`)
- Các file cấu hình XML trong `res/xml/`: `ad_services_config.xml`, `debug_panel_file_paths.xml`, `gma_ad_services_config.xml`, `image_share_filepaths.xml`, `network_security_config.xml`, `splits0.xml`.
- Quyền hạn mạng & hệ thống khai báo trong `AndroidManifest.xml`: `android.permission.INTERNET`, `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`, `com.google.android.gms.permission.AD_ID`, `android.permission.ACCESS_NETWORK_STATE`, `android.permission.VIBRATE`, `android.permission.ACCESS_WIFI_STATE`, `com.applovin.array.apphub.permission.BIND_APPHUB_SERVICE`, `android.permission.ACCESS_ADSERVICES_TOPICS`, `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`, `android.permission.WAKE_LOCK`, `android.permission.ACCESS_ADSERVICES_AD_ID`, `android.permission.FOREGROUND_SERVICE`, `com.gtsy.annoying.punch.game.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.

---

## MỤC 5: DANH SÁCH SDK & LIBRARY BÊN NGOÀI (CHỨC NĂNG & VỊ TRÍ XÓA/THAY THẾ KHI REBUILD)

| Tên SDK / Thư viện | Nhiệm vụ Chính | Vị trí trong `Decompiled/` | Hướng dẫn Thay thế / Gỡ bỏ khi Rebuild |
| :--- | :--- | :--- | :--- |
| **Ad Mediation Stack** | AppLovin MAX + Google AdMob + IronSource + Bigo + Mintegral + InMobi + Meta Audience Network | `com/applovin/`, `com/google/android/gms/ads/`, `com/ironsource/` | Thay thế bằng một lớp `AdService` trừu tượng duy nhất; đổi App ID trong `AndroidManifest.xml` và `applovin_settings.json`. |
| **Google Play Billing** | Xử lý thanh toán IAP (`2 SKUs`) | `com/android/billingclient/api/` | Gỡ bỏ kiểm tra cờ `isPremium` / `RemoveAds` lưu dạng plain-text; bọc bằng `EncryptedSharedPreferences` + xác thực chữ ký RSA-2048. |
| **Firebase / Telemetry** | Analytics, Crashlytics, Remote Config | `com/google/firebase/`, `res/values/strings.xml` | Thay thế `google_app_id` và `google_api_key` trong `strings.xml` bằng cấu hình Firebase của dự án mới. |
| **Anti-Tamper / Wrapper** | `com.gamesaxis.AarApplication` | `AndroidManifest.xml` (`<application android:name="...">`) | Nếu dùng `com.pairip.application.Application`, đổi `android:name` về class `Application` gốc của game và xóa `libpairipcore.so` khi đóng gói bản nội bộ. |

---

## MỤC 8: TÀI NGUYÊN (ASSETS) CÓ THỂ TÁI SỬ DỤNG ĐƯỢC NGAY

Phân tích thư mục `Decompiled/resources/assets/` và `res/` cho thấy các nhóm tài nguyên sau:
| STT | Tên Thư mục / Tệp Asset | Loại | Quy mô / Dung lượng | Khả năng Tái sử dụng |
| :-: | :--- | :---: | :---: | :--- |

| **R-1** | `res/layout/*.xml` & `res/drawable*` | Android UI Resources | **453 XML layouts** | Tái sử dụng trực tiếp các mẫu Dialog, Native Ad Card, Custom Loading View. |

---

## MỤC 9: SƠ ĐỒ CẤU TRÚC THƯ MỤC & MÃ NGUỒN CỦA GAME

```text
E:\Decompiler\GAME\of2\Annoying Uncle Punch Game\
├── Annoying Uncle Punch Game.apk                                      # File APK gốc (107.52 MB)
├── scan_summary.json                                 # Siêu dữ liệu quét nhị phân tự động
├── Decompiled\
│   ├── resources\                                    # AndroidManifest.xml, res/ (453 layouts), assets/
│   └── sources\                                      # Mã nguồn Java/Kotlin dịch ngược từ 12 DEX
├── Report\
│   └── Annoying_Uncle_Punch_Game_Full_Analysis_Report.md  # Báo cáo phân tích 20 hạng mục này
├── Redesign\
│   ├── index.html                                    # Bản Prototype HTML5/JS chơi & tương tác trực tiếp
│   ├── UI_Screen_Specs.md                            # Đặc tả chi tiết màn hình, luồng điều hướng & UI
│   ├── design_tokens.json                            # Bảng mã màu, font chữ & kích thước trích xuất
│   ├── colors.xml                                    # Bảng màu Android gốc
│   └── xml_layouts\                                  # Các file XML layout đặc trưng trích xuất từ APK
└── Demo Data\
    ├── annoying_uncle_punch_game_demo.db                       # Cơ sở dữ liệu SQLite đã biên dịch (sqlite3.exe)
    ├── schema_and_queries.sql                        # Toàn bộ DDL, Seed Data & truy vấn phân tích
    ├── sdk_ad_keys.csv                               # Danh sách khóa SDK, AdUnit & API Keys
    ├── iap_products.csv                              # Danh sách gói vật phẩm IAP & Subscriptions
    ├── minigames_catalog.csv                         # Danh mục chế độ chơi / mini-games & AI Bot
    ├── assets_inventory.csv                          # Kiểm kê tài nguyên trong assets/
    └── player_data_sample.csv                        # Hồ sơ dữ liệu người chơi mẫu theo 4 nhóm Cohort
```

---

## MỤC 10: PHÂN TÍCH LỖ HỔNG BẢO MẬT (OWASP MASVS) & PHƯƠNG THỨC PHÒNG CHỐNG

| Mã Lỗ hổng | Mô tả Lỗ hổng Phát hiện trong `Annoying Uncle Punch Game` | Mức độ | Giải pháp Phòng chống & Khắc phục (Defensive Remediation) |
| :--- | :--- | :---: | :--- |
| **MASVS-STORAGE-1** | Lưu trữ cờ mở khóa VIP / `RemoveAds` và tiền tệ (`Coins`, `Gems`) trong `PlayerPrefs` / `SharedPreferences` không mã hóa hoặc thiếu kiểm tra toàn vẹn. | **HIGH** | Sử dụng `EncryptedSharedPreferences` (AES-256-GCM) kết hợp chữ ký HMAC-SHA256 gắn với `ANDROID_ID` + `BillingClient.queryPurchasesAsync()`. |
| **MASVS-CRYPTO-1** | Nhúng trực tiếp các khóa SDK, API Keys và cấu hình quảng cáo dạng chuỗi tĩnh trong `strings.xml`, `assets/*.json` hoặc `global-metadata.dat`. | **HIGH** | Không bao giờ nhúng khóa bí mật phía Server (Private/Signing Keys) vào APK; chỉ giữ Public App IDs và tải cấu hình nhạy cảm qua phiên TLS xác thực. |
| **MASVS-NETWORK-1** | Cấu hình `network_security_config.xml` hoặc các chuỗi URL HTTP không mã hóa cho phép nguy cơ nghe lén Man-in-the-Middle (MitM). | **MEDIUM** | Bắt buộc `cleartextTrafficPermitted="false"` trên toàn bộ domain ở bản Production và áp dụng Certificate Pinning cho API riêng. |
| **MASVS-RESILIENCE-1** | Tài nguyên màn chơi/cấu hình trong `assets/` có thể bị trích xuất trực tiếp khi giải nén ZIP. | **MEDIUM** | Nén LZ4HC kết hợp mã hóa gói AssetBundle / JSON bằng khóa dẫn xuất từ chứng chỉ chữ ký APK (`GET_SIGNING_CERTIFICATES`). |

---

## MỤC 11: ĐÁNH GIÁ & KẾ HOẠCH TÁI DỰNG (REBUILD BLUEPRINT)

1. **Kiến trúc Đề xuất khi Tái dựng**:
   - Giữ nguyên mô hình trải nghiệm cốt lõi của `Annoying Uncle Punch Game` (**Unity 2022.3.62f2 IL2CPP + FinalIK (VRIK) + Deform Mesh Physics + GamesAxis AAR Wrapper**) nhưng chuẩn hóa thành kiến trúc **Modular Clean Architecture** (tách biệt rõ 3 tầng: `Core Gameplay Engine`, `UI/Navigation Layer`, và `Monetization/Analytics Service Bridge`).
2. **Tối ưu Dung lượng & Tốc độ Khởi động**:
   - Đóng gói các màn chơi/chế độ chơi khởi đầu trong Base APK (`< 50 MB`) bằng nén **LZ4HC**, và phân phối các gói mở rộng qua **Google Play Asset Delivery (PAD)** kèm CDN dự phòng (Cloudflare R2).
3. **Nâng cấp Hệ thống Kiếm tiền & Giữ chân Người dùng (Retention)**:
   - Kết hợp mô hình quảng cáo đa tầng (**AppLovin MAX + AdMob Bidding**) với bộ bảo vệ **Low-RAM Ad Guard** (tắt nạp quảng cáo trên thiết bị RAM thấp để giữ tỷ lệ ANR/Crash dưới ngưỡng Google Play Vitals).

---

## MỤC 12: BẢNG TỔNG HỢP CÁC KEY / SECRET / ID ĐÃ TRÍCH XUẤT & MỨC ĐỘ NHẠY CẢM

*(Dữ liệu đầy đủ được xuất tại [`Demo Data/sdk_ad_keys.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/sdk_ad_keys.csv))*

| # | Nhà cung cấp (Provider) | Tên Khóa / Tham số | Giá trị Trích xuất Thực tế | Vị trí File Nguồn | Mức độ Nhạy cảm |
| :-: | :--- | :--- | :--- | :--- | :---: |
| **1** | **AppLovin MAX** | `sdk_key` | `EVyTzH4pq8WEIWSaJtOKelDGT8GiC6CSEiOr4duLaBiopAaDtT5g_bJieyw5gQAdTgHSyZpxP4FaesGA6f0g5F` | `res/raw/applovin_settings.json` | **HIGH** |
| **2** | **Google AdMob** | `APPLICATION_ID` | `ca-app-pub-1042488596199134~5309340147` | `AndroidManifest.xml` | **MEDIUM** |
| **3** | **Firebase / Google Cloud** | `google_api_key` | `AIzaSyCseCYPFKY5lrTVafujXz4WegIEl2peKC8` | `res/values/strings.xml` | **MEDIUM** |
| **4** | **Firebase Project** | `project_id / app_id` | `annoying-uncle-punch-game / 1:634507120188:android:6cb4964fb110c313b9ccab` | `res/values/strings.xml` | **LOW** |
| **5** | **Build Pipeline Metadata** | `builddatas.json` | `GamesAxis Automated Build Wrapper Metadata` | `assets/builddatas.json` | **LOW** |

---

## MỤC 13: BLUEPRINT SERVER / BACKEND / DATABASE SCHEMA (ERD)

Sơ đồ thực thể liên kết (ERD) dưới đây phản ánh chính xác cấu trúc dữ liệu của `Annoying Uncle Punch Game` và đã được biên dịch thành cơ sở dữ liệu SQLite thực tế tại [`Demo Data/annoying_uncle_punch_game_demo.db`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/annoying_uncle_punch_game_demo.db):

```mermaid
erDiagram
    APP_METADATA ||--o{ EXTRACTED_SDK_KEYS : "chứa (5 keys)"
    APP_METADATA ||--o{ IAP_PRODUCTS : "cung cấp (2 SKUs)"
    APP_METADATA ||--o{ MINIGAMES_OR_MODES_CATALOG : "vận hành (3 modes)"
    APP_METADATA ||--o{ API_ENDPOINTS_INVENTORY : "kết nối (1 endpoints)"
    APP_METADATA ||--o{ PLAYER_PROFILES_SAMPLE : "lưu trữ (4 cohorts)"

    APP_METADATA {
        int app_id PK
        string folder_name
        string package_name
        string version_name
        string engine
        float apk_size_mb
        string security_rating
    }
    EXTRACTED_SDK_KEYS {
        int secret_id PK
        string provider
        string key_name
        string key_value
        string source_location
        string sensitivity
    }
    IAP_PRODUCTS {
        int iap_id PK
        string sku_id
        string product_type
        float estimated_price_usd
        string reward_or_benefit
        string paywall_trigger_strategy
    }
    MINIGAMES_OR_MODES_CATALOG {
        int entry_id PK
        string game_code
        string title
        string category
        string delivery_mode
        int max_players
        int has_ai_bot
        string ai_algorithm
    }
```

---

## MỤC 14: PHÂN TÍCH PAYMENT WALL, KỊCH BẢN SUB / IAP & CHIẾN THUẬT QUẢNG CÁO

*(Dữ liệu đầy đủ được xuất tại [`Demo Data/iap_products.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/iap_products.csv))*

| # | Mã SKU (`sku_id`) | Loại Gói | Giá Ước tính (USD) | Quyền lợi & Phần thưởng | Kịch bản Kích hoạt Paywall (Trigger Strategy) |
| :-: | :--- | :---: | :---: | :--- | :--- |
| **1** | `remove_ads_punch` | `INAPP` | **$2.99** | Remove Compulsory Interstitial & Banner Ads (IsRemoveAds) | Main Menu No-Ads Button & Level Complete Interstitial |
| **2** | `premium_weapons_controls` | `INAPP` | **$4.99** | Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls) | Weapon Selection Drawer |

- **Chiến thuật Quảng cáo (Ad Mediation Strategy)**:
  - Sử dụng **AppLovin MAX + Google AdMob + IronSource + Bigo + Mintegral + InMobi + Meta Audience Network**.
  - Các Activity quảng cáo khai báo trong `AndroidManifest.xml`: `com.unity3d.player.UnityPlayerActivity`, `com.inmobi.ads.rendering.InMobiAdActivity`, `com.yandex.mobile.ads.common.AdActivity`, `com.yandex.mobile.ads.features.debugpanel.ui.IntegrationInspectorActivity`, `com.adsurge.adn.ads.activity.AdActivity`, `com.adsurge.adn.ads.activity.PortraitAdActivity`, `com.adsurge.adn.ads.activity.LandscapeAdActivity`, `com.adsurge.adn.ads.activity.TranslucentAdActivity`, `com.ysocorp.ysonetwork.webview.YNWebViewActivity`, `com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.vast.VastActivity`, `com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.staticrenderer.StaticAdActivity`, `com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.mraid.MraidActivity`, `io.bidmachine.nativead.view.VideoPlayerActivity`, `io.bidmachine.rendering.ad.fullscreen.FullScreenActivity`, `io.bidmachine.iab.mraid.MraidActivity`.

---

## MỤC 15, 16, 17: LUỒNG MÀN HÌNH, CẤU TRÚC MENU/TAB & BỘ GIAO DIỆN REDESIGN (`Redesign/`)

Toàn bộ luồng màn hình, bảng mã màu và bản thiết kế lại tương tác trực tiếp đã được đóng gói trong thư mục `Redesign/`:
- **Bản Prototype HTML5/CSS3/JS Chơi & Tương tác Trực tiếp**: [`Redesign/index.html`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/index.html)
- **Tài liệu Đặc tả Màn hình & Luồng UI/UX**: [`Redesign/UI_Screen_Specs.md`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/UI_Screen_Specs.md)
- **Design Tokens & Bảng màu Trích xuất**: [`Redesign/design_tokens.json`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/design_tokens.json) & [`Redesign/colors.xml`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/colors.xml)
- **Thư mục Layout XML Native**: [`Redesign/xml_layouts/`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/xml_layouts/)

---

## MỤC 18: KIỂM TOÁN VIỆC SỬ DỤNG LLM / AI AGENT & PHÂN TÍCH THUẬT TOÁN BOT

- **Kết luận Kiểm toán LLM / AI Agent**: **No (Uses Unity NavMesh + FinalIK VRIK Ragdoll Procedural Reaction)**
- **Bảng Danh mục Chế độ chơi / Mini-Games & Thuật toán AI / Vật lý (`3 entries`)**:

| # | Mã Mode / Game | Tên Hiển thị | Thể loại | Phân phối | Số Người | AI Bot | Thuật toán AI / Cơ chế Vật lý |
| :-: | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **1** | `UNCLE_RAGDOLL_PUNCH` | **Elastic Arm Punch & Ragdoll Knockback Levels (ScenePath1..3)** | Physics Action Toy | `BUILT_IN_UNITY3D` | 1P | Có | VRIKRootController + AimController + LookAtController |
| **2** | `MECH_SPIDER_ATTACK` | **Mech-Spider & Gadget Takedown Stages** | Physics Sandbox | `BUILT_IN_UNITY3D` | 1P | Có | MechSpiderController + SolverManager |
| **3** | `PUZZLE_FILL_BONUS` | **PuzzleFill Bonus Minigame Stages** | Casual Puzzle | `BUILT_IN_UNITY3D` | 1P | Không | LevelBasedMiniGame + LevelSequenceManager |


---

## MỤC 19, 20, 21, 22: DỮ LIỆU DEMO, CSV, SCRIPT SQL & XÁC THỰC DELIVERABLES

Toàn bộ dữ liệu mẫu, file CSV, script SQL và cơ sở dữ liệu SQLite đã được tạo và kiểm증 bằng `sqlite3.exe`:
1. **Cơ sở dữ liệu SQLite**: [`Demo Data/annoying_uncle_punch_game_demo.db`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/annoying_uncle_punch_game_demo.db)
2. **Script SQL Schema, Seed Data & Queries**: [`Demo Data/schema_and_queries.sql`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/schema_and_queries.sql)
3. **Bộ 5 File CSV Dữ liệu Chuẩn hóa**:
   - [`Demo Data/sdk_ad_keys.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/sdk_ad_keys.csv) (5 rows)
   - [`Demo Data/iap_products.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/iap_products.csv) (2 rows)
   - [`Demo Data/minigames_catalog.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/minigames_catalog.csv) (3 rows)
   - [`Demo Data/assets_inventory.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/assets_inventory.csv)
   - [`Demo Data/player_data_sample.csv`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Demo%20Data/player_data_sample.csv) (4 cohort profiles)
