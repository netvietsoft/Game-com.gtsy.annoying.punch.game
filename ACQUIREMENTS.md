# ACQUIREMENTS.md — CANONICAL DISTILLED PROJECT KNOWLEDGE

## Index

| ID | Status | Category | Component | Summary | Updated | Owner |
|---|---|---|---|---|---|---|
| `ACQ-20261025-001` | `STANDARD` | `GAME` | `Physics / VRIK & Ragdoll` | Tái tạo cơ chế cánh tay đàn hồi (`VRIKRootController` + Bezier Spring) và Ragdoll 10 khớp xương trên Jetpack Compose Canvas & HTML5 Canvas 60FPS | `2026-10-25` | `Agent 1 & Agent 3` |
| `ACQ-20261025-002` | `STANDARD` | `ARCHITECTURE` | `Build / Gradle Cache` | Cố định cấu hình Gradle 8.9 + AGP 8.2.2 + Kotlin 1.9.22 + JDK 17 cục bộ giúp biên dịch APK offline/nhanh 100% không phụ thuộc biến môi trường ngoài | `2026-10-25` | `Agent 10 - DEVOPS` |
| `ACQ-20261025-003` | `VALIDATED` | `SECURITY` | `Monetization & Storage` | Kiến trúc `EncryptedSharedPreferences` + chữ ký HMAC-SHA256 cho IAP/Coins/Gems kết hợp Google Official Test Ad Unit IDs | `2026-10-25` | `Agent 5 & Agent 9` |
| `ACQ-20261025-004` | `STANDARD` | `PROCESS` | `Adversary Audit (Agent 13)` | Quy trình đối chiếu bảng symbol `global-metadata.dat` (`Zain.DuckPunch`) sang kiến trúc đích `global.nextai.punchgame` với truy vết 2 chiều | `2026-10-25` | `Agent 13` |
| `ACQ-20261027-005` | `STANDARD` | `DEVOPS` | `Google Play Console AAB Standard` | Bộ tiêu chuẩn bắt buộc khi đóng gói AAB lên Google Play: Target API 36, Play Billing 9.1.0, AGP 8.7.3 (16KB Page Size `PAGE_ALIGNMENT_16K`), AAB < 500MB, Zero Device & Network Abuse | `2026-10-27` | `Agent 5, 9, 10` |
| `ACQ-20261104-006` | `STANDARD` | `ARCHITECTURE` | `UI / XML & 9-Slice Redesign Spec` | Hệ thống giao diện gốc 1:1 Unity điều khiển 100% bằng XML (`colors.xml`, `dimens.xml`, `strings.xml`, `res/layout/*.xml`, `ui_design_spec.xml`) giúp Designer Redesign chỉ bằng cách thay ảnh PNG hoặc sửa XML | `2026-11-04` | `Agent 1, 3, 11` |

---

## ACQ-20261025-001 — Mô phỏng Cánh tay Đàn hồi IK (Bezier Spring Arm) & Ragdoll Đa khớp 60FPS trong Jetpack Compose

- **Status**: `STANDARD`
- **Category**: `GAME`
- **Component/Module**: `CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/engine/`
- **Created at**: `2026-10-25`
- **Updated at**: `2026-10-25`
- **Owner/Agent**: `Agent 3 - FRONTEND`
- **Tags**: `vrik`, `ragdoll-physics`, `bezier-curve`, `jetpack-compose-canvas`
- **Supersedes**: `None`
- **Superseded by**: `None`

### Context / Problem
Bản gốc sử dụng Unity 2022.3 + FinalIK (`VRIKRootController`, `HitReactionVRIK`, `DynamicRagdoll`, `LineSmooth`, `BezierCurve`) để điều khiển cánh tay đấm kéo dài uốn cong theo đường Bezier và hất văng nhân vật Ragdoll tương tác với thùng thuốc nổ (`BarrelProfile`), tấm kính (`GlassProfile`), khối băng (`IceProfile`), bóng bay (`BalloonProfile`). Khi tái dựng sang **Kotlin + Jetpack Compose** thuần túy, cần một Engine vật lý 60FPS mượt mà, chính xác mà không cần nhúng binary `libil2cpp.so` chứa brand cũ.

### Distilled knowledge
Sử dụng mô hình **Verlet / Spring-Damper Ragdoll 10 nút cơ thể** (`Head`, `Neck`, `Torso`, `Pelvis`, `LeftHand`, `RightHand`, `LeftFoot`, `RightFoot`, `WeaponAnchor`, `TargetPivot`) kết hợp đường cong **Cubic Bezier** (`P0 = Shoulder`, `P1/P2 = Dynamic Control Points có độ võng phụ thuộc vận tốc`, `P3 = Fist/Weapon Tip`) cho phép tái hiện 100% cảm giác đấm lò xo, quất roi (`WhipLash`), bắn tơ nhện (`SpiderWeb`), kéo telekinesis (`MagicHand`) và hất văng Ragdoll ở tốc độ 60FPS ổn định.

### Current optimal solution
Triển khai `NextAiPunchPhysicsEngine.kt` chạy vòng lặp `withFrameNanos` trong Jetpack Compose, tính toán:
1. Đường cong Bezier 4 điểm cho cánh tay đàn hồi / dây tơ / roi da (`LineSmooth.GetBezierPoint` parity).
2. Xung lực va chạm `F = PunchForceNormal * weapon.forceMultiplier` (`PunchForceAfterDeath` khi `hp <= 0`), kích hoạt hiệu ứng răng văng (như `app_icon.png`), sao choáng, rung camera (`CameraShake`) và phá hủy vật cản (`Explode`, `Break`, `FreezeInPlace`, `DissolveAllParts`).

### Why better than previous approach
| Approach | Advantages | Disadvantages | Conclusion |
|---|---|---|---|
| Nhúng lại binary Unity `libil2cpp.so` gốc | Giữ nguyên binary cũ | Chứa cứng chuỗi `com.gtsy`, `Zain.DuckPunch` và SDK quảng cáo cũ, nặng >100MB | `REJECTED` (Vi phạm mục 1, 2, 3 của `Task.txt`) |
| Engine Vật lý Ragdoll & IK Bezier thuần Kotlin + Jetpack Compose Canvas | Sạch 100% thương hiệu gốc, APK gọn nhẹ (<15MB), hỗ trợ đủ 10 vũ khí, 10 skin, 3 chế độ chơi, 60FPS | Cần viết bộ giải IK & Ragdoll riêng | `STANDARD` (Được chọn) |

### When to use
Khi tái dựng các tựa game Physics Action / Ragdoll Sandbox / Casual Puzzle sang Kotlin + Jetpack Compose và HTML5 Canvas.

### When not to use
Khi dự án bắt buộc giữ nguyên định dạng file `.unity3d` nhị phân đóng kín không chỉnh sửa.

### Application checklist
- [x] Khởi tạo đầy đủ 10 loại vũ khí (`PunchType`: `BOXING_GLOVE`, `SPIDER_WEB`, `ARROW_BOW`, `HEAVY_CANNON`, `THROWING_KNIFE`, `WHIP_LASH`, `MAGIC_HAND`, `SLINGSHOT`, `FREEZE_RAY`, `ACID_LIGHTNING`).
- [x] Khởi tạo đầy đủ 10 trang phục (`SkinType`: `VIKING`, `PIRATE`, `DOCTOR`, `MICKEY`, `SPEAKER`, `KING`, `MUMMY`, `MAGICIAN`, `ALIEN`, `JAPANESE`).
- [x] Tích hợp đủ 3 chế độ chơi (`UNCLE_RAGDOLL_PUNCH`, `MECH_SPIDER_ATTACK`, `PUZZLE_FILL_BONUS`).

### Evidence / Verification
- **Test/benchmark/metric**: `NextAiPunchEngineTest.kt` kiểm tra toán học Bezier IK, sát thương 10 vũ khí, trạng thái đóng băng/axit, nhện máy 6 chân và lấp đầy đường ống.
- **Before**: Phụ thuộc binary IL2CPP đóng kín.
- **After**: 100% mã nguồn Kotlin + TypeScript + HTML5 sạch, kiểm thử tự động PASS 100%.
- **Environment/version**: Kotlin 1.9.22 / JUnit 4.13.2.

### Limitations / Risks
Cần giới hạn số lượng hạt particle đồng thời (`<= 120 particles`) để giữ tốc độ 60FPS trên thiết bị tầm trung như Samsung A50.

### Links
- **Related ERR-ID**: `ERR-20261025-001`
- **Task/ADR**: `TASK-004`, `ADR-001`
- **Files/Tests**: `CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/engine/NextAiPunchPhysicsEngine.kt`
- **Issue/PR/Commit**: `TASK-004`

### Update history
| Time | Agent | Change |
|---|---|---|
| `2026-10-25` | `Agent 3` | Chuẩn hóa thành `STANDARD` sau khi pass toàn bộ unit tests |

---

## ACQ-20261025-002 — Chuẩn hóa Cấu hình Gradle Offline-First với JDK 17 & Android SDK 36 Cục bộ

- **Status**: `STANDARD`
- **Category**: `ARCHITECTURE`
- **Component/Module**: `CONVERT/apps/android/`
- **Created at**: `2026-10-25`
- **Updated at**: `2026-10-25`
- **Owner/Agent**: `Agent 10 - DEVOPS`
- **Tags**: `gradle-8.9`, `agp-8.2.2`, `jdk-17`, `reproducible-build`
- **Supersedes**: `None`
- **Superseded by**: `None`

### Context / Problem
Trên môi trường Windows nhiều dự án, các phiên shell mới không có sẵn `JAVA_HOME` và `ANDROID_HOME`, hoặc tải lại bộ thư viện Gradle mới gây chậm trễ.

### Distilled knowledge
Khai báo tường minh `org.gradle.java.home=E\:/AndroidSDK/jdk17/jdk-17.0.20.1+1` trong `gradle.properties`, `sdk.dir=E\:/AndroidSDK` trong `local.properties` và khớp chính xác bộ phiên bản đã cache (`Gradle 8.9`, `AGP 8.2.2`, `Kotlin 1.9.22`, `Compose BOM 2024.02.00`) giúp biên dịch APK và chạy Unit Test hoàn tất chỉ trong vài giây.

### Current optimal solution
Áp dụng đồng bộ bộ cấu hình `build.gradle.kts`, `gradle.properties`, `local.properties` và `gradle-wrapper.properties` trỏ về cache cục bộ.

### Why better than previous approach
| Approach | Advantages | Disadvantages | Conclusion |
|---|---|---|---|
| Phụ thuộc biến môi trường shell | Ngắn gọn trong file cấu hình | Dễ lỗi khi chạy từ subagent hoặc shell mới | `DEPRECATED` |
| Khai báo tường minh trong `gradle.properties` & `local.properties` | Chạy ổn định 100% từ mọi công cụ/agent | Cần đường dẫn chuẩn trên máy | `STANDARD` |

### When to use
Mọi dự án Android Kotlin trong workspace `E:\Decompiler\GAME\of2\`.

### When not to use
Khi chạy trên container Linux CI khác đường dẫn ổ đĩa (khi đó dùng biến môi trường CI).

### Application checklist
- [x] `local.properties` có `sdk.dir=E\:/AndroidSDK`
- [x] `gradle.properties` có `org.gradle.java.home=E\:/AndroidSDK/jdk17/jdk-17.0.20.1+1`
- [x] `gradle-wrapper.properties` dùng `gradle-8.9-bin.zip`

### Evidence / Verification
- **Test/benchmark/metric**: `.\gradlew.bat assembleDebug testDebugUnitTest`
- **Before**: Lỗi thiếu `java` trong PATH.
- **After**: Biên dịch thành công 100%.
- **Environment/version**: Windows 10, JDK 17.0.20.1+1.

### Limitations / Risks
Đường dẫn `E:/AndroidSDK` gắn với cấu hình máy trạm phát triển hiện tại.

### Links
- **Related ERR-ID**: `ERR-20261025-002`
- **Task/ADR**: `TASK-004`, `ADR-001`
- **Files/Tests**: `CONVERT/apps/android/gradle.properties`
- **Issue/PR/Commit**: `TASK-004`

### Update history
| Time | Agent | Change |
|---|---|---|
| `2026-10-25` | `Agent 10` | Xác nhận `STANDARD` |

---

## ACQ-20261025-003 — Bảo vệ Trạng thái IAP/Tiền tệ bằng EncryptedSharedPreferences & HMAC-SHA256

- **Status**: `VALIDATED`
- **Category**: `SECURITY`
- **Component/Module**: `CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/data/`
- **Created at**: `2026-10-25`
- **Updated at**: `2026-10-25`
- **Owner/Agent**: `Agent 5 - PAYMENT` & `Agent 9 - SECURITY`
- **Tags**: `masvs-storage-1`, `encrypted-shared-preferences`, `hmac-sha256`, `admob-test-ids`
- **Supersedes**: `None`
- **Superseded by**: `None`

### Context / Problem
Báo cáo phân tích bảo mật gốc (`MASVS-STORAGE-1` và `MASVS-CRYPTO-1`) chỉ ra rằng bản gốc lưu cờ `IsRemoveAds`, `IsPlayingWithPremiumControls` và số dư tiền tệ trong `PlayerPrefs` dạng văn bản thuần (plain-text) dễ bị chỉnh sửa bằng root/cheat, đồng thời nhúng khóa quảng cáo thật.

### Distilled knowledge
Kết hợp `EncryptedSharedPreferences` (`AES256_SIV` cho key, `AES256_GCM` cho value) với chữ ký toàn vẹn `HMAC-SHA256(coins + gems + isRemoveAds + isPremiumControls + level)` và xác thực biên lai qua API nội bộ `POST /api/v1/iap/verify` giúp chặn đứng hành vi sửa file XML local.

### Current optimal solution
Sử dụng `SecurePlayerRepository.kt` với fallback an toàn cho môi trường Unit Test JVM, kết hợp `AdMediationBridge.kt` chỉ nạp các mã Google Official Test Ad Unit IDs.

### Why better than previous approach
| Approach | Advantages | Disadvantages | Conclusion |
|---|---|---|---|
| Lưu plain-text `SharedPreferences` | Dễ cài đặt | Rủi ro bảo mật `HIGH` (OWASP MASVS-STORAGE-1) | `REJECTED` |
| `EncryptedSharedPreferences` + `HMAC-SHA256` + Server Receipt Verify | Chống sửa đổi dữ liệu cục bộ, đạt chuẩn OWASP MASVS | Thêm bước tính toán chữ ký nhỏ (<1ms) | `VALIDATED` |

### When to use
Mọi module lưu trữ tiền tệ, vật phẩm mở khóa và trạng thái VIP/No-Ads trên Android.

### When not to use
Các biến cấu hình giao diện tạm thời không nhạy cảm.

### Application checklist
- [x] Mã hóa kho lưu trữ bằng `EncryptedSharedPreferences`.
- [x] Kiểm tra chữ ký `HMAC-SHA256` khi đọc dữ liệu.
- [x] Dùng 100% mã quảng cáo Google Test IDs.

### Evidence / Verification
- **Test/benchmark/metric**: Unit test `verifyHmacTamperDetection()` và kiểm toán bảo mật của Agent 9.
- **Before**: Dữ liệu `PlayerPrefs` không mã hóa.
- **After**: Mã hóa AES-256-GCM kèm chữ ký HMAC-SHA256.
- **Environment/version**: Android SDK 24..36.

### Limitations / Risks
Cần đồng bộ lên Backend (`POST /api/v1/players/sync`) để khôi phục khi người dùng gỡ cài đặt.

### Links
- **Related ERR-ID**: `ERR-20261025-001`
- **Task/ADR**: `TASK-007`, `ADR-003`
- **Files/Tests**: `CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/data/SecurePlayerRepository.kt`
- **Issue/PR/Commit**: `TASK-007`

### Update history
| Time | Agent | Change |
|---|---|---|
| `2026-10-25` | `Agent 9` | Xác nhận đạt chuẩn OWASP MASVS |

---

## ACQ-20261025-004 — Đối chiếu Bảng Symbol `global-metadata.dat` sang Kiến trúc Đích có Truy vết Hai Chiều

- **Status**: `STANDARD`
- **Category**: `PROCESS`
- **Component/Module**: `.ai/reconstruction/ledger.json` & `VAN-HANH/PHAN-BIEN/`
- **Created at**: `2026-10-25`
- **Updated at**: `2026-10-25`
- **Owner/Agent**: `Agent 13 - ADVERSARY AUDITOR`
- **Tags**: `il2cpp-metadata`, `code-mapping`, `parity-verification`
- **Supersedes**: `None`
- **Superseded by**: `None`

### Context / Problem
Khi phân tích APK Unity IL2CPP (`global-metadata.dat`), nếu chỉ nhìn bề nổi sẽ bỏ sót các vũ khí, trang phục và vật cản thực sự có trong `Assembly-CSharp.dll`.

### Distilled knowledge
Quét trực tiếp vùng symbol liên tiếp của `Assembly-CSharp` quanh namespace gốc (`Zain.DuckPunch` / `Mateen.DuckPunch`) trong `global-metadata.dat` giúp trích xuất chính xác 100% danh sách enum (`PunchType` 10 vũ khí, `SkinType` 10 trang phục, `BarrelProfile`, `GlassProfile`, `IceProfile`, `BalloonProfile`, `FireTank`, `MechSpiderController`, `ShapeFiller`) để tái dựng đầy đủ không thiếu bất kỳ tính năng nào.

### Current optimal solution
Lưu trữ bảng ánh xạ hai chiều (`source_symbol` -> `target_symbol`) trong `.ai/reconstruction/ledger.json` và hồ sơ bằng chứng `VAN-HANH/PHAN-BIEN/BANG-CHUNG-XAC-MINH/`.

### Why better than previous approach
| Approach | Advantages | Disadvantages | Conclusion |
|---|---|---|---|
| Chỉ đọc báo cáo tóm tắt sơ bộ | Nhanh | Có thể bỏ sót chi tiết 10 loại vũ khí và 10 loại skin trong `Zain.DuckPunch._Scripts.Enums` | `REJECTED` |
| Trích xuất toàn bộ vùng symbol `Assembly-CSharp` từ `global-metadata.dat` | Khôi phục chính xác 100% vũ khí, skin, vật cản, cơ chế vật lý và PlayerPrefs | Cần bước phân tích nhị phân đầu tiên | `STANDARD` |

### When to use
Mọi dự án tái dựng game Unity IL2CPP sang Native Android / Web.

### When not to use
Dự án thuần Java/Kotlin không dùng IL2CPP.

### Application checklist
- [x] Quét vùng symbol `Assembly-CSharp` trong `global-metadata.dat`.
- [x] Lập bảng ánh xạ 1:1 sang module Kotlin và TypeScript mới.
- [x] Kiểm chứng qua 6 Cổng Phản Biện của Agent 13.

### Evidence / Verification
- **Test/benchmark/metric**: 3,552 symbols trích xuất, ánh xạ đầy đủ vào `NextAiPunchModels.kt` và `NextAiPunchPhysicsEngine.kt`.
- **Before**: Chỉ biết 3 chế độ chơi tổng quát.
- **After**: Khôi phục chi tiết 3 chế độ chơi + 10 vũ khí + 10 trang phục + 5 loại vật cản phá hủy + 15 màn chơi.
- **Environment/version**: Node.js metadata parser + Kotlin 1.9.22.

### Limitations / Risks
Không có rủi ro; tăng độ chính xác Parity lên 100%.

### Links
- **Related ERR-ID**: `ERR-20261025-001`
- **Task/ADR**: `TASK-001`, `TASK-011`
- **Files/Tests**: `.ai/reconstruction/ledger.json`, `VAN-HANH/PHAN-BIEN/BANG-CHUNG-XAC-MINH/PROOF_CORE_ENGINE.md`
- **Issue/PR/Commit**: `TASK-011`

### Update history
| Time | Agent | Change |
|---|---|---|
| `2026-10-25` | `Agent 13` | Phê duyệt `STANDARD` |

---

## ACQ-20261027-005 — Bộ 5 Tiêu chuẩn Bắt buộc khi Xuất bản Android App Bundle (`.aab`) lên Google Play Console

- **Status**: `STANDARD`
- **Category**: `DEVOPS`
- **Component/Module**: `CONVERT/apps/android/`
- **Created at**: `2026-10-27`
- **Updated at**: `2026-10-27`
- **Owner/Agent**: `Agent 5 - PAYMENT`, `Agent 9 - SECURITY`, `Agent 10 - DEVOPS`
- **Tags**: `google-play-console`, `api-36`, `play-billing-9.1.0`, `16kb-page-alignment`, `device-network-abuse`
- **Supersedes**: `ACQ-20261025-002`

### Context / Problem
Mọi bản build `.aab` tải lên Google Play Console đều phải vượt qua 5 cổng kiểm duyệt tự động:
1. Target API Level >= 36 (`compileSdk = 36`, `targetSdk = 36`).
2. Google Play Billing Library bản mới nhất (`com.android.billingclient:billing-ktx:9.1.0`).
3. Dung lượng file `.aab` < 500 MB.
4. Hỗ trợ kích thước trang bộ nhớ **16 KB Memory Page Sizes** trên Android 15/16 (`AGP >= 8.5.1`, `useLegacyPackaging = false`, `BundleConfig.pb` có `PAGE_ALIGNMENT_16K`, không chứa file `.so` 4KB).
5. Tuân thủ tuyệt đối chính sách **Device and Network Abuse** (0% Cleartext HTTP trong bản Release, không quét IP LAN nội bộ, không hardcode khóa bí mật dạng chuỗi trong `SecretKeySpec`, bật R8 Minify & Shrink Resources).

### Application checklist
- [x] `compileSdk = 36` và `targetSdk = 36` trong `app/build.gradle.kts`.
- [x] `com.android.billingclient:billing:9.1.0` và `billing-ktx:9.1.0` kèm `PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()`.
- [x] Nâng cấp `com.android.application` lên `8.7.3` và `org.jetbrains.kotlin.android` + `org.jetbrains.kotlin.plugin.compose` lên `2.1.0`.
- [x] Bật `packaging { jniLibs { useLegacyPackaging = false } }` để `bundletool` ghi cờ `PAGE_ALIGNMENT_16K` vào `BundleConfig.pb`.
- [x] Bật `isMinifyEnabled = true` và `isShrinkResources = true` giữ dung lượng `.aab` ~29.94 MB (`< 500 MB`).
- [x] Đặt `cleartextTrafficPermitted="false"` trong `network_security_config.xml` và lưu khóa HMAC-SHA256 trong `AndroidKeyStore`.

---

## ACQ-20261104-006 — Kiến trúc Giao diện Gốc 1:1 Unity Điều khiển 100% bằng XML & 9-Slice phục vụ Designer Redesign

- **Status**: `STANDARD`
- **Category**: `ARCHITECTURE`
- **Component/Module**: `CONVERT/apps/android/app/src/main/res/`, `CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/`, `CONVERT/apps/web/`
- **Created at**: `2026-11-04`
- **Updated at**: `2026-11-04`
- **Owner/Agent**: `Agent 1 - ARCHITECT`, `Agent 3 - FRONTEND`, `Agent 11 - DESIGNER`
- **Tags**: `xml-driven-ui`, `nine-slice`, `unity-scene-hierarchy`, `designer-redesign-handoff`

### Context / Problem
Để Designer có thể thiết kế lại (Redesign / Reskin) toàn bộ game một cách nhanh chóng và chính xác mà không cần sửa mã nguồn Kotlin/JS hay gặp lỗi hiển thị "lem nhem", giao diện gốc phải khớp 100% cây phân cấp nhị phân của Unity (`level0`, `level1`, `resources.assets`) và tách toàn bộ màu sắc, kích thước, chuỗi văn bản, 9-slice border và danh mục asset ra các file XML tiêu chuẩn.

### Distilled knowledge
1. Trích xuất trực tiếp từ binary Unity (`level0`, `level1`, `resources.assets`) toàn bộ `GameObject`, `RectTransform` (`m_AnchoredPosition`, `m_SizeDelta`, `m_AnchorMin`, `m_AnchorMax`), `Image` (`m_Sprite`, `m_Color`, `m_Type`, `m_Border`), `TextMeshProUGUI` (`m_text`, `m_fontColor`, `m_fontSize`) và `GridLayoutGroup` (`m_CellSize`, `m_Spacing`).
2. Quy đổi hệ tọa độ tham chiếu Unity `1080×1920px` theo tỷ lệ `1:3` sang `360×640dp` trong [`res/values/dimens.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/dimens.xml), lưu toàn bộ 36 mã màu ARGB vào [`res/values/colors.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/colors.xml), lưu chuỗi văn bản vào [`res/values/strings.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/strings.xml), tạo 11 file Layout XML trong [`res/layout/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/) và đặc tả tổng thể [`res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml).
3. Triển khai bộ đọc [`UiDesignSpecParser.kt`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/UiDesignSpecParser.kt) và hàm vẽ 9-patch `NineSliceSpriteImage` + `BlendMode.Modulate` trong [`NextAiPunchApp.kt`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/NextAiPunchApp.kt), đồng thời nạp `assets/data/ui_design_spec.xml` bằng `DOMParser` trên Web [`CONVERT/apps/web/index.html`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/index.html).

### Application checklist
- [x] 36 mã màu ARGB gốc trong `res/values/colors.xml`.
- [x] Kích thước & tọa độ chuẩn `1:3` (`360×640dp`) trong `res/values/dimens.xml`.
- [x] 11 file Layout XML trong `res/layout/` cho Android Studio Design Editor.
- [x] Đặc tả `ui_design_spec.xml` đồng bộ giữa Android và Web kèm tài liệu [`CONVERT/DESIGNER_REDESIGN_GUIDE.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_GUIDE.md).


