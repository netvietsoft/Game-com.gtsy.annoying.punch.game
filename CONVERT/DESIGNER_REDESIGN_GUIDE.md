# HƯỚNG DẪN THIẾT KẾ LẠI (DESIGNER REDESIGN GUIDE — 100% XML & ASSET STANDARD)

Tài liệu này dành cho **Designer / UI-UX Artist** thực hiện **Redesign (Reskin / Thiết kế mới)** từ bộ khung gốc 1:1 của Unity (`1080×1920` Portrait / `360×640dp` Android). Toàn bộ màu sắc, tọa độ, kích thước, chuỗi văn bản, 9-slice border và ánh xạ asset đã được tách 100% ra các tệp **XML chuẩn** để khi thiết kế mới chỉ cần **thay ảnh PNG cùng tên** hoặc **chỉnh trực tiếp trong XML** là tự động ốp chuẩn vào cả bản **Android** và **Web**.

---

## 1. DANH MỤC CÁC FILE XML CHUẨN DÀNH CHO DESIGNER

| STT | Tệp XML | Vai trò & Cách chỉnh sửa khi Redesign |
|---|---|---|
| 1 | [`res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml) <br> *(Bản gốc tại [`CONVERT/DESIGNER_REDESIGN_SPEC.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_SPEC.xml) & Web [`assets/data/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/assets/data/ui_design_spec.xml))* | **Đặc tả Thiết kế Tổng thể (Master XML Spec)**: Chứa toàn bộ `<ColorPalette>`, `<NineSliceSprites>`, `<Screens>` (10 màn hình), `<WeaponsCatalog>` (10 vũ khí), `<SkinsCatalog>` (10 nhân vật), và `<RoomThemes>` (7 chủ đề phòng). Cả Android ([`UiDesignSpecParser.kt`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/UiDesignSpecParser.kt)) và Web ([`index.html`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/index.html)) đều đọc trực tiếp file này khi khởi chạy. |
| 2 | [`res/values/colors.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/colors.xml) | **Bảng màu chuẩn 100% (36 mã màu ARGB Hex)**: Chứa toàn bộ màu nền, màu chữ, màu viền và màu phủ (`tint`) trích xuất chính xác từ binary Unity (`level0`, `level1`, `resources.assets`). |
| 3 | [`res/values/dimens.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/dimens.xml) | **Kích thước & Tọa độ chuẩn (`dp` / `sp`)**: Quy đổi chính xác tỷ lệ `1:3` từ Canvas gốc `1080×1920px` sang `360×640dp` trên Android. |
| 4 | [`res/values/strings.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/strings.xml) | **Chuỗi văn bản UI chuẩn**: Chứa các câu nhắc vũ khí (`"Tap To Hit"`, `"Tap To Shoot"`, `"Tap To Throw"`, `"Tap to Dissolve"`, `"Tap to Curse"`, `"Tap To Freeze"`), nhãn cài đặt (`"Safe Mode"`, `"Haptic"`, `"Music"`, `"Sound"`), và danh sách mục tiêu. |
| 5 | **11 File Layout XML** trong [`res/layout/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/) | Cho phép mở trực tiếp trong **Android Studio Layout Design Editor** để xem trước bố cục từng màn hình: <br>• [`screen_splash.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/screen_splash.xml) <br>• [`screen_neutral_age.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/screen_neutral_age.xml) <br>• [`dialog_no_ad.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_no_ad.xml) <br>• [`screen_gameplay_hud.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/screen_gameplay_hud.xml) <br>• [`dialog_shop_popup.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_shop_popup.xml) & [`item_shop_pair.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/item_shop_pair.xml) <br>• [`dialog_settings_popup.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_settings_popup.xml) <br>• [`dialog_level_complete.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_level_complete.xml) <br>• [`dialog_feature_unlock.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_feature_unlock.xml) <br>• [`dialog_rate_us.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_rate_us.xml) <br>• [`dialog_thanks.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/dialog_thanks.xml) |

---

## 2. BẢNG MÀU GỐC CHUẨN 100% (`colors.xml`)

Mọi màu sắc dưới đây được trích xuất nguyên bản từ `m_Color` và `m_fontColor` trong binary Unity (`level0`, `level1`, `resources.assets`):

| Tên Resource (`colors.xml`) | Mã Hex ARGB | Vị trí áp dụng chính xác trong UI |
|---|---|---|
| `unity_weapon_bar_bg` | `#50000000` | Nền thanh cuộn vũ khí dọc bên trái (`Scroll View` `126×726` & `ScrollBtn` `125×91`, phủ lên 9-slice `Circle_512_sa1_116.png`) |
| `unity_weapon_slot_outline` | `#FF000000` | Viền tròn đen (`122×117`) bao quanh mỗi ô vũ khí (`ControllerContent`) |
| `unity_weapon_slot_outline_selected` | `#FFFACC15` | Viền tròn vàng sáng khi ô vũ khí đang được chọn |
| `unity_weapon_slot_bg` | `#ACFFFFFF` | Nền tròn trắng bán trong suốt (`116×112`) bên trong mỗi ô vũ khí |
| `unity_weapon_locked_overlay` | `#572E2828` | Lớp phủ tối (`116×112`) trên ô vũ khí chưa mở khóa (`LockedBar`) |
| `unity_weapon_locked_lvl_text` | `#FF073544` | Chữ `"Lvl X"` trên thanh `inner_bar.png` (`116×28`) của vũ khí bị khóa |
| `unity_kill_counter_text` | `#FF000000` | Chữ bộ đếm `"0/1"` màu đen đậm nằm trong ô thuốc trắng dưới đáy `ui_Score-Bar.png` |
| `unity_settings_backdrop` | `#63000000` | Lớp nền mờ phía sau popup `SettingsPopUp` |
| `unity_settings_row_text` | `#FF3E7DA6` | Màu chữ 4 dòng cài đặt (`Safe Mode`, `Haptic`, `Music`, `Sound`) |
| `unity_settings_dropdown_text` | `#FF066FB4` | Màu chữ mục tiêu đang chọn trên nút `Option-Btn.png` (`"My Boss"`) |
| `unity_settings_pronoun_text` | `#FFFFFFFF` | Màu chữ 3 đại từ `None`, `My`, `Your` trên dải băng xanh đầu `DropDown-Base.png` |
| `unity_settings_option_text` | `#FF03609F` | Màu chữ danh sách 9 mục tiêu (`Boss`, `Uncle`, `Ex`, ...) trên `Name-Bar.png` |
| `unity_shop_lower_blur_tint` | `#D5347BC2` | Màu phủ xanh lam lên `Yeah.png` tại thanh mờ đáy cửa hàng (`LowerBlurBar` `1080×260`) |
| `unity_shop_bar_lvl_text` | `#FF073544` | Màu chữ `"Lvl X"` trên nhãn `ui_Bar.png` (`175×74`) góc dưới trái thẻ vũ khí Shop |
| `unity_shop_skin_lvl_text` | `#FFF0DF13` | Màu chữ vàng `"Lvl X"` trên nhãn `Character-Bar.png` (`203×65`) dưới bệ nhân vật Shop |
| `unity_level_complete_backdrop` | `#E6000000` | Lớp nền tối `90%` phía sau màn hình `LevelCompleteUi` |
| `unity_feature_unlock_backdrop` | `#E6000000` | Lớp nền tối `90%` phía sau màn hình `FeatureUnlockPanel` |
| `unity_feature_unlock_cyan_glow` | `#FF69D6FC` | Màu phủ xanh dương rực rỡ (`BlendMode.Modulate`) lên `Bg-Glow.png` (`996×1027`) và `Line-Color.png` (`651×835`) |
| `unity_rate_us_backdrop` | `#C8000000` | Lớp nền tối phía sau `RatePopup` và `ThanksPanel` |
| `unity_rate_later_btn_tint` | `#FFFD5951` | Màu phủ đỏ cam lên nút `Btn.png` (`Later` `300×136`) trong `RatePopup` |
| `unity_rate_later_text` | `#FFFFF29A` | Màu chữ vàng nhạt của nút `"Later"` trong `RatePopup` |
| `unity_thanks_header_tint` | `#FFFFAE00` | Màu phủ vàng cam lên tiêu đề `Thank_you_for_your_feedback_.png` (`791×77`) |

---

## 3. THÔNG SỐ 9-SLICE SPRITES (`NineSliceSprites`)

Khi thiết kế lại các khung/nút co giãn 9-slice, Designer giữ nguyên kích thước ảnh và vùng biên (`borderLeft`, `borderTop`, `borderRight`, `borderBottom` tính theo pixel gốc):

| File Sprite (`assets/sprites/`) | Kích thước gốc (px) | Vùng biên 9-Slice `[L, T, R, B]` (px) | Vị trí sử dụng |
|---|---|---|---|
| `Frame-Base.png` | `512 × 512` | `[106, 108, 108, 123]` | Khung nền chính của `SettingsPopUp` (`874×991`), `RatePopup`, `ThanksPanel`, `NoAdPanel` (`923×737`) |
| `Circle_512_sa1_116.png` | `512 × 512` | `[255, 255, 255, 255]` | Thanh cuộn vũ khí dọc (`126×726`) và nút đóng/mở (`125×91`) |
| `Slot-1.png` | `512 × 218` | `[64, 64, 64, 64]` | Khung chọn mục tiêu phía trên trong `SettingsPopUp` (`785×218`) |
| `Slot.png` | `512 × 480` | `[64, 64, 64, 64]` | Khung chứa 4 công tắc cài đặt trong `SettingsPopUp` (`785×480`) |
| `ui_Slot-Frame.png` | `395 × 512` | `[70, 83, 70, 70]` | Khung viền phát sáng bao quanh thẻ vũ khí (`566×436`) đang chọn trong `ShopPopup` |
| `Frame.png` | `512 × 512` | `[90, 90, 90, 90]` | Khung trung tâm (`651×835`) của `FeatureUnlockPanel` |
| `Line-Color.png` | `512 × 512` | `[90, 90, 90, 90]` | Viền neon phủ màu `#FF69D6FC` (`651×835`) của `FeatureUnlockPanel` |
| `ui_Star-Bar.png` | `512 × 181` | `[80, 40, 80, 40]` | Thanh chứa 5 ngôi sao (`923×181`) trong `LevelCompleteUi` và `RatePopup` |
| `Option-Btn.png` | `410 × 100` | `[48, 30, 48, 30]` | Nút mở Dropdown chọn mục tiêu (`410×100`) trong `SettingsPopUp` |
| `Name-Bar.png` | `349 × 74` | `[36, 24, 36, 24]` | Từng hàng tên mục tiêu (`349×74`) trong danh sách Dropdown |

---

## 4. QUY TRÌNH 2 BƯỚC DÀNH CHO DESIGNER KHI REDESIGN

### Cách 1: Thay thế trực tiếp Asset PNG (Nhanh nhất — Không cần chạm code)
1. Mở thư mục [`CONVERT/apps/android/app/src/main/assets/sprites/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/assets/sprites/) (và đồng bộ sang [`CONVERT/apps/web/assets/sprites/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/assets/sprites/)).
2. Xuất file PNG thiết kế mới đúng tên file và đúng tỷ lệ khung gốc (ví dụ: `1.png..10.png` kích thước `566×436`, `Default.png` kích thước nhân vật, `ui_Score-Bar.png` `158×153`, `ui_Settings-Btn.png` `128×128`, `ui_Shop-Btn.png` `128×128`).
3. Toàn bộ 9-slice, hiệu ứng đàn hồi 6 đốt xương, hiệu ứng vũ khí và bố cục sẽ tự động nhận diện chuẩn 100%.

### Cách 2: Tinh chỉnh Bảng màu, Kích thước, Văn bản hoặc Ánh xạ Asset qua XML
1. **Đổi màu**: Sửa mã hex trong [`res/values/colors.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/colors.xml) và `<ColorPalette>` trong [`res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml).
2. **Đổi vị trí / kích thước**: Sửa giá trị `dp` trong [`res/values/dimens.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/dimens.xml).
3. **Đổi tên file ảnh hoặc câu nhắc vũ khí**: Sửa trực tiếp thẻ `<Weapon>` / `<Skin>` / `<RoomTheme>` trong [`res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml) và [`res/values/strings.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/strings.xml).
