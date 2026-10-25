# Đặc Tả Giao Diện & Kiến Trúc Màn Hình (UI/UX Screen Specs)
## Ứng dụng: `Annoying Uncle Punch Game` (`com.gtsy.annoying.punch.game` v0.7.2)

---

## 1. Tổng Quan Kiến Trúc Hiển Thị (Display & Rendering Stack)
- **Engine Cốt lõi**: **Unity 2022.3 + FinalIK** (Ragdoll Elastic Punch & Physics Sandbox)
- **Độ phân giải thiết kế chuẩn**: `1080x1920` (Portrait / Adaptive Responsive Grid)
- **Tổng số Layout XML Native trong APK**: **453 files** (Đã trích xuất 25 layout đặc trưng vào [`Redesign/xml_layouts/`](file:///E:/Decompiler/GAME/of2/Annoying%20Uncle%20Punch%20Game/Redesign/xml_layouts/))
- **Bảng màu chủ đạo (Extracted Palette)**:
  - Primary Accent: `#f43f5e`
  - Secondary Accent: `#facc15`
  - Surface Dark: `#18101c`
  - Card Background: `#2b1b33`

---

## 2. Sơ Đồ Luồng Màn Hình (Screen Flow & Navigation Hierarchy)

```mermaid
flowchart TD
    Splash["1. Splash & Integrity Check<br/>(PairIP / SDK Init / Consent UMP)"] --> Lobby["2. Main Hub / Lobby<br/>(PUNCH STAGES | MECH SPIDER | PUZZLE FILL | WEAPONS ARMORY | NO ADS)"]
    Lobby --> GameStage["3. Interactive Gameplay Canvas<br/>(3 Modes / Mini-Games)"]
    Lobby --> Paywall["4. Paywall & VIP Store Modal<br/>(2 IAP SKUs)"]
    Lobby --> Inspector["5. Telemetry & Security Inspector<br/>(5 Extracted Keys)"]
    GameStage --> Result["6. Level Complete / Game Over<br/>(Rewarded Ad 2x Multiplier / Interstitial Gate)"]
    Result --> Lobby
    Result --> Paywall
```

---

## 3. Cấu Trúc Chi Tiết Từng Màn Hình & Hệ Thống Menu/Tab

### 3.1. Thanh Trạng Thái Trên Cùng (Top HUD Bar)
- Hiển thị nhận diện thương hiệu `Annoying Uncle Punch Game`, bộ đếm tiền tệ thời gian thực (**Coins**, **Gems/Tokens**), nút mở nhanh **No-Ads / VIP Paywall**, và nút **SQLite / Secret Inspector**.

### 3.2. Hệ Thống Tab Phân Loại (5 Tabs)
1. **`PUNCH STAGES`**: Lọc danh mục trò chơi/chế độ chơi hoặc chuyển đổi mô-đun chức năng không cần tải lại trang.
2. **`MECH SPIDER`**: Lọc danh mục trò chơi/chế độ chơi hoặc chuyển đổi mô-đun chức năng không cần tải lại trang.
3. **`PUZZLE FILL`**: Lọc danh mục trò chơi/chế độ chơi hoặc chuyển đổi mô-đun chức năng không cần tải lại trang.
4. **`WEAPONS ARMORY`**: Lọc danh mục trò chơi/chế độ chơi hoặc chuyển đổi mô-đun chức năng không cần tải lại trang.
5. **`NO ADS`**: Lọc danh mục trò chơi/chế độ chơi hoặc chuyển đổi mô-đun chức năng không cần tải lại trang.

### 3.3. Danh Sách Màn Chơi / Mini-Games Tích Hợp (3 Entries)
| Mã Game / Mode | Tên Hiển Thị | Thể Loại | Cơ Chế Phân Phối | Số Người Chơi | Thuật Toán AI / Logic |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `UNCLE_RAGDOLL_PUNCH` | **Elastic Arm Punch & Ragdoll Knockback Levels (ScenePath1..3)** | Physics Action Toy | `BUILT_IN_UNITY3D` | 1P | VRIKRootController + AimController + LookAtController |
| `MECH_SPIDER_ATTACK` | **Mech-Spider & Gadget Takedown Stages** | Physics Sandbox | `BUILT_IN_UNITY3D` | 1P | MechSpiderController + SolverManager |
| `PUZZLE_FILL_BONUS` | **PuzzleFill Bonus Minigame Stages** | Casual Puzzle | `BUILT_IN_UNITY3D` | 1P | LevelBasedMiniGame + LevelSequenceManager |

### 3.4. Cấu Trúc Paywall & Cửa Hàng IAP (2 SKUs)
| SKU ID | Loại | Giá Ước Tính (USD) | Quyền Lợi | Chiến Thuật Kích Hoạt (Trigger) |
| :--- | :---: | :---: | :--- | :--- |
| `remove_ads_punch` | `INAPP` | **$2.99** | Remove Compulsory Interstitial & Banner Ads (IsRemoveAds) | Main Menu No-Ads Button & Level Complete Interstitial |
| `premium_weapons_controls` | `INAPP` | **$4.99** | Unlock Premium Controls & Mech-Spider / Laser Weapons (IsPlayingWithPremiumControls) | Weapon Selection Drawer |

---

## 4. Danh Sách Layout XML Native Đã Xuất (`Redesign/xml_layouts/`)
- `activity_debug.xml`
- `activity_webview.xml`
- `admob_empty_layout.xml`
- `applovin_debugger_list_item_detail.xml`
- `applovin_exo_list_divider.xml`
- `applovin_exo_player_control_view.xml`
- `applovin_exo_player_view.xml`
- `applovin_exo_styled_player_control_ffwd_button.xml`
- `applovin_exo_styled_player_control_rewind_button.xml`
- `applovin_exo_styled_player_control_view.xml`
- `applovin_exo_styled_player_view.xml`
- `applovin_exo_styled_settings_list.xml`
- `applovin_exo_styled_settings_list_item.xml`
- `applovin_exo_styled_sub_settings_list_item.xml`
- `applovin_exo_track_selection_dialog.xml`
- `applovin_native_ad_media_view.xml`
- `bm_exo_legacy_player_control_view.xml`
- `bm_exo_list_divider.xml`
- `bm_exo_player_control_ffwd_button.xml`
- `bm_exo_player_control_rewind_button.xml`
- `bm_exo_player_control_view.xml`
- `bm_exo_player_view.xml`
- `bm_exo_styled_settings_list.xml`
- `bm_exo_styled_settings_list_item.xml`
- `bm_exo_styled_sub_settings_list_item.xml`
