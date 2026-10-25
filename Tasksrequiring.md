# Tasksrequiring.md — DANH MỤC CẤU HÌNH CẦN CHỦ TỊCH BỔ SUNG KHI RELEASE PRODUCTION
**Dự án**: NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)  
**Trạng thái hiện tại**: Đã cấu hình đầy đủ bằng **Khóa Test Chuẩn (Official Test Keys)** và **Dữ liệu Mẫu Nội bộ (Internal Demo Data)** để chạy độc lập 100%.  
**Mục đích**: Khi đưa ứng dụng lên Google Play Store chính thức (Production Release), Chủ tịch hoặc bộ phận phát hành chỉ cần thay thế các giá trị dưới đây trong file `.env` của Backend và `strings.xml` / `gradle.properties` của Android.

---

## 1. Danh Sách Khóa & Định Danh Cần Thay Thế Khi Lên Production

| STT | Hạng mục cấu hình | Giá trị Demo / Test đang sử dụng trong `CONVERT/` | Vị trí file cần cập nhật | Hành động cần bổ sung từ Chủ tịch |
| :-: | :--- | :--- | :--- | :--- |
| **1** | **Package Name / Application ID** | `global.nextai.punchgame` | `CONVERT/apps/android/app/build.gradle.kts` | Xác nhận giữ `global.nextai.punchgame` hoặc đổi theo tài khoản Google Play Console mới |
| **2** | **Android Release Keystore** | Debug Keystore mặc định của Android SDK | `CONVERT/apps/android/app/build.gradle.kts` | Cung cấp file `.jks` / `.keystore`, `keyAlias`, `storePassword`, `keyPassword` để ký bản AAB/APK Release |
| **3** | **Google AdMob App ID** | `ca-app-pub-3940256099942544~3347511713` *(Google Official Test App ID)* | `CONVERT/apps/android/app/src/main/AndroidManifest.xml` & `res/values/strings.xml` | Thay bằng AdMob App ID thật của tài khoản NextAI |
| **4** | **AdMob Banner Ad Unit ID** | `ca-app-pub-3940256099942544/9214589741` *(Google Test Adaptive Banner)* | `AdMediationBridge.kt` | Thay bằng mã đơn vị quảng cáo Banner thật |
| **5** | **AdMob Interstitial Ad Unit ID** | `ca-app-pub-3940256099942544/1033173712` *(Google Test Interstitial)* | `AdMediationBridge.kt` | Thay bằng mã đơn vị quảng cáo Interstitial thật |
| **6** | **AdMob Rewarded Ad Unit ID** | `ca-app-pub-3940256099942544/5224354917` *(Google Test Rewarded Video)* | `AdMediationBridge.kt` | Thay bằng mã đơn vị quảng cáo Rewarded thật |
| **7** | **AdMob Native / AppOpen Ad Unit ID** | `ca-app-pub-3940256099942544/2247696110` & `ca-app-pub-3940256099942544/9257395921` | `AdMediationBridge.kt` | Thay bằng mã đơn vị quảng cáo Native & App Open thật |
| **8** | **AppLovin MAX SDK Key (Tùy chọn)** | `NEXTAI_TEST_MAX_SDK_KEY_000000000000` | `Backend/src/server.ts` & `AdMediationBridge.kt` | Bổ sung nếu bật lại mediation AppLovin MAX ở bản Production |
| **9** | **Google Play Billing SKUs & Giá bán** | - `remove_ads_punch`: **$2.99** (`INAPP`)<br/>- `premium_weapons_controls`: **$4.99** (`INAPP`) | `BillingManager.kt` & `Backend/src/server.ts` | Tạo 2 mã sản phẩm tương ứng trên Google Play Console và cập nhật khóa công khai RSA-2048 (`BASE64_PUBLIC_KEY`) |
| **10** | **Production Backend Domain / URL** | `http://127.0.0.1:4680` / `http://10.0.2.2:4680` / `http://192.168.1.18:4680` | `NextAiApiClient.kt` & `.env.example` | Trỏ về tên miền HTTPS thực tế (ví dụ: `https://api.nextai.global`) khi triển khai lên máy chủ Cloud |
| **11** | **Kết nối Thiết bị Thật Samsung A50** | IP: `192.168.1.2:35977`, Pairing Port: `28721`, Mã ghép: `741742` | `scripts/deploy_samsung_a50.ps1` | Khi bật màn hình Samsung A50 và mở *Wireless Debugging*, cập nhật lại Port/Mã ghép mới (nếu Android cấp lại) rồi chạy `.\scripts\deploy_samsung_a50.ps1` |
