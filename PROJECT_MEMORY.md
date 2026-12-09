# PROJECT_MEMORY.md — BỘ NHỚ VẬN HÀNH HIỆN HÀNH CỦA DỰ ÁN
**Cập nhật lần cuối**: `2026-11-04T18:36:00+07:00`  
**Điều phối viên**: `Agent 0 — CEO - ORCHESTRATOR`

---

## 1. Bối Cảnh Dự Án (Project Context)
- **Tên dự án gốc**: `Annoying Uncle Punch Game` (`com.gtsy.annoying.punch.game`, v0.7.2, Build Code 80, Unity 2022.3.62f2 IL2CPP + FinalIK VRIK + GamesAxis Wrapper).
- **Tên dự án tái dựng**: **NextAI Elastic Punch & Physics Sandbox** (`global.nextai.punchgame`).
- **Phiên bản phát hành hiện hành**: **`V 11 (2.1)`** (`versionCode = 11`, `versionName = "2.1"`, `compileSdk = 36`, `targetSdk = 36`, `AGP 8.7.3`, `Kotlin 2.1.0`, `Play Billing 9.1.0`, `16 KB Page Size PAGE_ALIGNMENT_16K`).
- **Thương hiệu thay thế**: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`.
- **Cổng Backend nội bộ**: **`4680`** (HTTP REST API `/api/v1/*`, CMS `/cms`, Web Game Hub `/web`, Relational & OLAP Schema).

---

## 2. Dữ Liệu Quan Sát Được Từ Bản Gốc (`OBSERVED` Evidence)
1. **Cây phân cấp Scene & UI nhị phân (`data.unity3d`)**:
   - `level0` (`_Splash.unity` — 20 UI nodes):
     - `Splash` Canvas: `BG` (`BG.png`), `logo` (`Logo.png` `792×531` tại `(0,14)`), `mundi` (`Munddi.png` `290×403` tại `(0,14)`).
     - `NeutralAgeScreen`: nền đen `#FF000000`, `Character` (`character.png` `980×1283` + `Munddi` `290×403`), `Text` (`Text.png` `1014×1093` kèm nút `Terms.png` `170×53` tại `(169,-93)` và `Privacy_Policy_.png` `379×59` tại `(71,-164)`), `PlayBtn` (`Play-Btn.png` `456×196` tại `(0,585)`).
     - `NoAdPanel`: `Container` (`Frame-Base.png` `923×737`), `Header` (`ui_No_Ad_Available.png` `607×60`), `Description` (`ui_Please_Try_Again_.png` `459×52`), `ico` (`ui_No-Ad.png` `304×263`), `okBtn` (`ui_Okay-Btn.png` `322×156`).
   - `level1` (`MainLevel.unity` — 400 UI nodes):
     - `GameplayCanvas`: `levelCount` (`"Level 1"`, `378×91` tại `(0,-119)`), `CountingBar` (`ui_Score-Bar.png` `158×153` tại `(-144,-139)` + `KillCounter` `"0/1"` chữ đen `#FF000000` trong viên thuốc trắng dưới đáy), `HandIcon` (`ui_Hand_1.png` `117×110` tại `(29,36)`).
     - `HelpTextCanvas`: `Help Text` (`692×156` tại `(0,-548)`, hiển thị `"Tap To Hit"`, `"Tap To Shoot"`, `"Tap To Throw"`, `"Tap to Dissolve"`, `"Tap to Curse"`, `"Tap To Freeze"`).
     - `TargetCanvas`: `Target` (`target.png` `200×200`, `SpiderWeb.png` `260×260`, `target-White.png` `160×160`).
     - `OptionsCanvas`:
       - `SettingsBtn` (`ui_Settings-Btn.png` `128×128` tại `(98,-113)` + `alert (1)` `ui_Exclamation-Mark.png` `42×42`).
       - `ShopBtn` (`ui_Shop-Btn.png` `128×128` tại `(98,-261)` + `alert` `ui_Exclamation-Mark.png` `42×42`).
       - `ScrollSelectionInButton`: `ScrollBtn` (`125×91` tại `(98,-319)`) và `Scroll View` (`126×726` tại `(98,-261)`) dùng 9-slice `Circle_512_sa1_116.png` (`border=[255,255,255,255]`) phủ màu `#50000000`; chứa 9 `ControllerContent` (`116×112`: `Outline` `122×117` `#FF000000`, `Bg` `116×112` `#ACFFFFFF`, `contoller` `114×110`, `LockedBar` `#572E2828` + `lock.png` `36×54` + `inner_bar.png` `116×28` + `"Lvl X"` `#FF073544`).
       - `SettingsPopUp` (nền mờ `#63000000`, `BG` `Frame-Base.png` `874×991` tại `(0,-44)`): `Header` (`Settings.png` `318×75`), `CloseBtn` (`UIMask.png` `58×58` + `Close.png` `48×48`), `Label selection area` (`Slot-1.png` `785×218` + `aim.png` `50×50` + `Text_sa1_36.png` `721×48` + `Option-Btn.png` `410×100` chữ `#FF066FB4` + `DropDown-Base.png` `418×486` với 3 đại từ `None/My/Your` chữ `#FFFFFFFF` và 9 `Name-Bar.png` `349×74` chữ `#FF03609F`), `Other Settings` (`Slot.png` `785×480` với 4 hàng `Safe Mode`, `Haptic`, `Music`, `Sound` chữ `#FF3E7DA6`), `PP` (`Privacy_Policy.png` `258×38`).
     - `SelectionCanvasWithSkins -> ShopPopup`: nền `BG_sa1_39.png`, `BackBtn` (`Back-Btn.png` `114×92` tại `(80,-80)`), `Scroll View` (`GridLayoutGroup` `cellSize=(880,480)`, `spacingY=5`, `paddingBottom=200`) gồm 10 hàng ghép đôi: cột trái `PunchItem-*` (`566×436` `1.png..10.png` + `ui_Slot-Frame.png` 9-slice khi chọn + `ui_Check.png` `94×85` + `ui_Lock_29.png` `88×111` + `ui_Bar.png` `175×74` chữ `#FF073544`), cột phải `Skin-*` (`209×470` + `Character-Base.png` `191×94` + `render` `165×440` + `Character-Bar.png` `203×65` chữ `#FFF0DF13`), và `LowerBlurBar` (`1080×260` `Yeah.png` phủ màu `#D5347BC2`).
     - `LevelCompleteCanvas -> LevelCompleteUi`: nền `#E6000000`, `LevelCompleteBanner` (`ui_Level_Complete.png` `667×265`), `StarBar` (`ui_Star-Bar.png` `923×181` + 5 `ui_Star.png` `117×116`), `Success` (`ui_SUCCESS.png` `590×148`), `NextBtn` (`ui_BTN.png` `498×210`).
     - `RateUsCanvas`: nền `#C8000000`, `RatePopup` (`Frame-Base.png` `923×737`, `Do_You_Like_Our_Game.png` `592×180`, `ui_Star-Bar.png` `923×181`, `ui_Hand_2.png` `106×104`, `Submit` `ui_Okay-Btn.png` `300×136`, `Later` `Btn.png` `300×136` phủ màu `#FFFD5951` chữ `#FFFFF29A`) và `ThanksPanel` (`Frame-Base.png` `923×737`, `Thank_you_for_your_feedback_.png` `791×77` phủ màu `#FFFFAE00`, `We_ve_received_your_feedback_and_will_work_hard_to_make_this_gam.png` `695×156`, `ui_Hand.png` `282×252`, `Continue` `ui_Okay-Btn.png` `352×122`).
   - `resources.assets` (`FeatureUnlockPanel` — 96 UI nodes + 101 `SpriteRenderer`):
     - Nền `BG_sa1_39.png` phủ tối `#E6000000`, `Glow` (`Bg-Glow.png` `996×1027` tại `(-88,46)` phủ màu `#FF69D6FC`), `Frame_Rect` (`651×835` tại `(0,190)` gồm `*Render.png` + `Frame.png` + `Line-Color.png` phủ màu `#FF69D6FC` + 2 `Shine.png`), `AdBtn` (`Unlock-Btn.png` `525×122` tại `(0,644)` chữ `"0/12"`), `PlayNow` (`Play-Now-Btn.png` `525×122` tại `(0,458)` chữ `"75/100"`), `BackBtn` (`Back-Btn.png` `114×92` tại `(62,-82)`).
2. **10 Vũ khí (`PunchType`) & 10 Trang phục (`SkinType`)**:
   - Vũ khí: `punch` (`1.png`), `spider` (`6_sa1_118.png`), `whip` (`4_sa1_98.png`), `magic` (`10.png`), `freezer` (`7.png`), `acid` (`8.png`), `slingshot` (`9.png`), `canon` (`2.png`), `arrow` (`3_sa1_106.png`), `knife` (`5.png`).
   - Trang phục: `Default.png` (Simple), `1_sa1_113.png` (Viking), `2_sa1_101.png` (Pirate), `3.png` (Doctor), `4.png` (Mickey), `5_sa1_56.png` (Speaker), `6.png` (King), `7_sa1_112.png` (Mummy), `10_sa1_72.png` (Magician), `9_sa1_59.png` (Alien).

---

## 3. Kiến Trúc Hệ Thống XML Chuẩn 100% Cho Designer Redesign
- **Đặc tả XML Trung tâm**: [`CONVERT/DESIGNER_REDESIGN_SPEC.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_SPEC.xml), đồng bộ tại [`res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml) và [`CONVERT/apps/web/assets/data/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/assets/data/ui_design_spec.xml).
- **Tài nguyên Android XML**: [`res/values/colors.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/colors.xml) (36 mã màu), [`res/values/dimens.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/dimens.xml) (`360×640dp`), [`res/values/strings.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/strings.xml), và 11 file Layout XML trong [`res/layout/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/).
- **Tài liệu Hướng dẫn Redesign**: [`CONVERT/DESIGNER_REDESIGN_GUIDE.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_GUIDE.md).

---

## 4. Các Gói Phát Hành Trong Thư Mục `info/` (`V 11 (2.1)`, API 36, 16KB Page Size)
- [`info/global.nextai.punchgame_v2.1_code11_API36.aab`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/global.nextai.punchgame_v2.1_code11_API36.aab) (`29.94 MB`)
- [`info/com.herostick.stickwar_v2.1_code11_API36.aab`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/com.herostick.stickwar_v2.1_code11_API36.aab) (`29.94 MB`)
- [`info/global.nextai.punchgame_v2.1_code11_API36.apk`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/global.nextai.punchgame_v2.1_code11_API36.apk) (`28.18 MB`)
- [`info/global.nextai.punchgame_v2.1_code11_API36_debug.apk`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/global.nextai.punchgame_v2.1_code11_API36_debug.apk) (`47.53 MB`)
- [`info/Stickfight.keystore`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/Stickfight.keystore) & [`info/upload_certificate.pem`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/info/upload_certificate.pem) (`SHA1: 16:D4:C2:F6:05:A2:4B:E8:F8:6E:57:E7:06:72:A5:E5:62:74:DD:EF`).
