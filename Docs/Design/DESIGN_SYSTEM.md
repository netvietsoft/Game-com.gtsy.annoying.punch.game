# Docs/Design/DESIGN_SYSTEM.md — HỆ THỐNG THIẾT KẾ CHUẨN NEXTAI

## 1. Bảng Màu Trích Xuất Chuẩn (`design_tokens.json`)
- **Primary Accent (`Rose Punch`)**: `#F43F5E`
- **Secondary Accent (`Gold Knockback`)**: `#FACC15`
- **Surface Dark (`Arena Night`)**: `#18101C`
- **Surface Card (`Armory Plum`)**: `#2B1B33`
- **Telemetry Cyan**: `#38BDF8`
- **Success Emerald**: `#22C55E`

## 2. Cấu Trúc Điều Hướng 5 Tab Chuẩn (`UI_Screen_Specs.md`)
1. `PUNCH STAGES` — Chế độ Đấm Lò Xo Đàn Hồi & Phá Hủy Vật Cản (`UNCLE_RAGDOLL_PUNCH`, 15 màn chơi qua `ScenePath1..3`).
2. `MECH SPIDER` — Chế độ Chiến Đấu Nhện Máy 6 Chân IK (`MECH_SPIDER_ATTACK`).
3. `PUZZLE FILL` — Chế độ Giải Đố Lấp Đầy Đường Ống (`PUZZLE_FILL_BONUS`).
4. `WEAPONS ARMORY` — Kho 10 Vũ Khí (`PunchType`), 10 Trang Phục (`SkinType`) & Tùy Chỉnh Bảng Tên (`NameBubble`).
5. `NO ADS` — Cửa Hàng VIP / Paywall (`remove_ads_punch` $2.99 & `premium_weapons_controls` $4.99) + Bảng Kiểm Toán Khóa Quảng Cáo Test & Kết Nối Backend `:4680`.
