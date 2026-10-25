# Docs/Reconstruction/overview.md — TỔNG QUAN QUY TRÌNH TÁI DỰNG (PHASE 00–20)

1. **Nguồn đầu vào (`SOURCE/`)**:
   - File APK: `Annoying Uncle Punch Game.apk` (`107.52 MB`, `v0.7.2`, Build `80`).
   - Dữ liệu Unity IL2CPP: `global-metadata.dat` (`5.22 MB`), `data.unity3d` (`17.88 MB`), `resources.resource` (`211 KB`, 27 FSB5 audio banks).
2. **Kết quả khôi phục hành vi (`OBSERVED`)**:
   - 3 chế độ chơi (`UNCLE_RAGDOLL_PUNCH`, `MECH_SPIDER_ATTACK`, `PUZZLE_FILL_BONUS`).
   - 10 loại vũ khí (`Punch`, `SpiderMan`, `Arrow`, `Canon`, `Knife`, `WhipLash`, `MagicWand`, `Slingshot`, `Freezer`, `AcidHand`).
   - 10 trang phục nhân vật (`Viking`, `Pirate`, `Doctor`, `Mickey`, `Speaker`, `King`, `Mummy`, `Magician`, `Alien`, `Japanese`).
   - 5 loại vật cản phá hủy (`BarrelProfile`, `GlassProfile`, `IceProfile`, `BalloonProfile`, `FireTank`).
3. **Đích tái dựng (`CONVERT/` & `Backend/`)**:
   - Android Native Kotlin + Jetpack Compose (`global.nextai.punchgame`).
   - Backend TypeScript + Node.js cổng `:4680` (REST API + CMS + Relational & OLAP Schema).
   - Danh mục game riêng (`CONVERT/games_catalog/`) & Web Game Hub (`CONVERT/apps/web/index.html`).
