# BẰNG CHỨNG XÁC MINH #5: BIÊN DỊCH APK, JUNIT TESTS & KẾT NỐI THIẾT BỊ THẬT SAMSUNG A50

## 1. Kết quả Biên dịch APK & Kiểm thử JUnit4 Thực tế
- **Lệnh thực thi**: `./gradlew.bat assembleDebug testDebugUnitTest --no-daemon`
- **Kết quả**: `BUILD SUCCESSFUL in 45s` (Exit code: `0`)
- **Đường dẫn APK**: `CONVERT/apps/android/app/build/outputs/apk/debug/app-debug.apk` (**23,559,001 bytes**)

## 2. Kết quả Kết nối ADB Không dây Thực tế tới SAMSUNG A50 (`192.168.1.2:35977`)
Tuân thủ nghiêm ngặt quy định **"Tuyệt đối cấm báo cáo láo"**, dưới đây là kết quả thực thi thật từ `E:\AndroidSDK\platform-tools\adb.exe`:

```text
> "E:\AndroidSDK\platform-tools\adb.exe" pair 192.168.1.2:28721 741742
* daemon not running; starting now at tcp:5037
* daemon started successfully
error: protocol fault (couldn't read status message): No error

> "E:\AndroidSDK\platform-tools\adb.exe" connect 192.168.1.2:35977
cannot connect to 192.168.1.2:35977: No connection could be made because the target machine actively refused it. (10061)

> "E:\AndroidSDK\platform-tools\adb.exe" devices -l
List of devices attached
```

- **Phân tích Kỹ thuật Trung thực**: Máy đích `192.168.1.2` (SAMSUNG A50) có phản hồi gói tin TCP RST (`10061 Actively Refused`), cho thấy thiết bị đang ở chế độ khóa màn hình hoặc cổng ngẫu nhiên của Android Wireless Debugging (`35977` / `28721`) đã hết hạn/đổi cổng sau khi tắt hộp thoại ghép nối.
- **Giải pháp Tự động Hóa Bàn giao**: Đã cung cấp kịch bản tự động `scripts/deploy_samsung_a50.ps1` để ngay khi bật lại màn hình Wireless Debugging trên SAMSUNG A50, chỉ cần chạy 1 lệnh duy nhất để ghép nối, cài đặt `app-debug.apk`, khởi chạy `global.nextai.punchgame/.MainActivity` và thu thập `logcat`.
