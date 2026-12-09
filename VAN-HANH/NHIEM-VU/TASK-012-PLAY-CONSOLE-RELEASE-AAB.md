# NHIỆM VỤ: Đóng gói Release AAB/APK V 11 (2.1) Đạt Chuẩn 5 Tiêu Chí Google Play Console & Upload Key Reset
- **Mã nhiệm vụ**: `TASK-012-PLAY-CONSOLE-RELEASE-AAB`
- **Agent phụ trách**: **Agent 5 - PAYMENT, Agent 9 - SECURITY, Agent 10 - DEVOPS**
- **Trạng thái**: `DONE`
- **Cổng Thiết kế (Design Gate)**: `APPROVED`
- **Cổng Kiểm toán Đối kháng (Agent 13)**: `VERIFIED_PASS`
- **Tệp bàn giao chính**:
  - [`info/global.nextai.punchgame_v2.1_code11_API36.aab`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/global.nextai.punchgame_v2.1_code11_API36.aab)
  - [`info/com.herostick.stickwar_v2.1_code11_API36.aab`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/com.herostick.stickwar_v2.1_code11_API36.aab)
  - [`info/global.nextai.punchgame_v2.1_code11_API36.apk`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/global.nextai.punchgame_v2.1_code11_API36.apk)
  - [`info/upload_certificate.pem`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/upload_certificate.pem) (`SHA1: 16:D4:C2:F6:05:A2:4B:E8:F8:6E:57:E7:06:72:A5:E5:62:74:DD:EF`)

## Tiêu chí Nghiệm thu (Acceptance Criteria)
1. **API Level 36**: `compileSdk = 36`, `targetSdk = 36`, `versionCode = 11`, `versionName = "2.1"`.
2. **Google Play Billing 9.1.0**: Nâng cấp lên `com.android.billingclient:billing-ktx:9.1.0` kèm `PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()`.
3. **Dung lượng AAB < 500 MB**: Thực tế đạt `~29.94 MB` (bật R8 `isMinifyEnabled = true`, `isShrinkResources = true`).
4. **Hỗ trợ 16 KB Memory Page Sizes**: Nâng cấp `AGP 8.7.3` + `Kotlin 2.1.0`, cấu hình `useLegacyPackaging = false`, xác nhận cờ `PAGE_ALIGNMENT_16K` trong `BundleConfig.pb`.
5. **Tuân thủ Chính sách Device and Network Abuse**: Bắt buộc HTTPS (`cleartextTrafficPermitted="false"`), lưu khóa HMAC-SHA256 trong `AndroidKeyStore`, không quét IP LAN trong bản Release.
6. **Chữ ký Upload Key (`Stickfight.keystore`)**: Ký chuẩn bằng `info/Stickfight.keystore` và xuất file chứng chỉ PEM `info/upload_certificate.pem` phục vụ Reset Upload Key trên Google Play Console.
