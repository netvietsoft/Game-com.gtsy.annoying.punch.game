# PROJECT_MEMORY.md — BỘ NHỚ VẬN HÀNH HIỆN HÀNH CỦA DỰ ÁN
**Cập nhật lần cuối**: `2026-10-25T16:00:00+07:00`  
**Điều phối viên**: `Agent 0 — CEO - ORCHESTRATOR`

---

## 1. Bối Cảnh Dự Án (Project Context)
- **Tên dự án gốc**: `Annoying Uncle Punch Game` (`com.gtsy.annoying.punch.game`, v0.7.2, Build Code 80, Unity 2022.3.62f2 IL2CPP + FinalIK VRIK + GamesAxis Wrapper).
- **Tên dự án tái dựng**: **NextAI Elastic Punch & Physics Sandbox** (`global.nextai.punchgame`).
- **Thương hiệu thay thế**: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`.
- **Cổng Backend nội bộ**: **`4680`** (HTTP REST API `/api/v1/*`, CMS `/cms`, Web Game Hub `/web`, Relational & OLAP Schema).

---

## 2. Dữ Liệu Quan Sát Được Từ Bản Gốc (`OBSERVED` Evidence)
1. **3 Chế độ chơi / Mini-Games chính**:
   - `UNCLE_RAGDOLL_PUNCH`: Elastic Arm Punch & Ragdoll Knockback Levels (`ScenePath1..3`, 15 màn chơi).
   - `MECH_SPIDER_ATTACK`: Mech-Spider & Gadget Takedown Stages (`MechSpiderController` + `MechSpiderLeg` + `SolverManager`).
   - `PUZZLE_FILL_BONUS`: PuzzleFill Bonus Minigame Stages (`LevelBasedMiniGame` + `ShapeFiller`).
2. **10 Vũ khí (`PunchType` enum trong `Zain.DuckPunch._Scripts.Enums`)**:
   - `Punch` (Găng đấm lò xo đàn hồi), `SpiderMan` (Bắn tơ nhện kéo & đập), `Arrow` (Cung tên xuyên phá), `Canon` (Đại bác thường & siêu nạp), `Knife` (Phi dao chính xác), `WhipLash` (Roi da đường cong Bezier), `MagicWand` (Bàn tay phép thuật Telekinesis), `Slingshot` (Ná cao su bắn bi sắt), `Freezer` (Súng đóng băng Cryo), `AcidHand` (Bàn tay sét & axit phân hủy).
3. **10 Trang phục nhân vật (`SkinType` enum trong `Zain.DuckPunch._Scripts.Enums`)**:
   - `Viking`, `Pirate`, `Doctor`, `Mickey`, `Speaker`, `King`, `Mummy`, `Magician`, `Alien`, `Japanese` (kèm nhân vật mặc định Vàng tóc đỏ).
4. **5 Loại vật cản tương tác vật lý (`Breakables` & `Props`)**:
   - `BarrelProfile` (Thùng thuốc nổ đỏ), `GlassProfile` (Tấm kính vỡ), `IceProfile` (Khối băng), `BalloonProfile` (Chùm bóng bay nổ), `FireTank` (Bình lửa phát nổ & rung camera).
5. **2 Gói IAP (`iap_products.csv`)**:
   - `remove_ads_punch` ($2.99 — Gỡ quảng cáo bắt buộc `IsRemoveAds`).
   - `premium_weapons_controls` ($4.99 — Mở khóa điều khiển cao cấp & toàn bộ vũ khí `IsPlayingWithPremiumControls`).
6. **Bảng màu chuẩn (`design_tokens.json`)**:
   - Primary: `#f43f5e`, Secondary: `#facc15`, Background Dark: `#18101c`, Card Background: `#2b1b33`, Accent Cyan: `#38bdf8`.
