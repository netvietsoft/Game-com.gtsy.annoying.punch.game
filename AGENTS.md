# AGENTS.md — HIẾN PHÁP VẬN HÀNH DÀNH CHO TẤT CẢ AI AGENT
**Phiên bản**: 2.1.2 (Development Workspace Standard — Design-Gated & Reconstruction Edition)  
**Dự án**: NextAI Elastic Punch & Physics Sandbox (`global.nextai.punchgame`)

---

## 1. THỨ TỰ ĐỌC BẮT BUỘC (START PROTOCOL — TIER 0)

Mọi AI Agent trước khi thực hiện bất kỳ thao tác nào bắt buộc tuân thủ đúng thứ tự:
1. Đọc [`README.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/README.md)
2. Đọc [`AGENTS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/AGENTS.md)
3. Đọc [`Docs/rules.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/Docs/rules.md)
4. Đọc [`PROJECT_ERROR.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/PROJECT_ERROR.md) và tra cứu theo module, tag, error signature.
5. Đọc [`ACQUIREMENTS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/ACQUIREMENTS.md) và áp dụng các entry `VALIDATED` / `STANDARD`.
6. Đọc [`.ai/project.yaml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/.ai/project.yaml), [`.ai/agents.yaml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/.ai/agents.yaml), [`.ai/state.json`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/.ai/state.json) và [`.ai/locks.json`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/.ai/locks.json).
7. Đọc [`UPDATETODOS.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/UPDATETODOS.md), [`PROJECT_MEMORY.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/PROJECT_MEMORY.md), và [`TASK_LOG.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/TASK_LOG.md).
8. Đọc SPEC nhiệm vụ tại `VAN-HANH/NHIEM-VU/` và kiểm tra các trát phản biện của Agent 13 tại `VAN-HANH/PHAN-BIEN/`.

---

## 2. HỆ THỐNG 14 AGENT CHUYÊN TRÁCH

- **Agent 0 — CEO - ORCHESTRATOR**: Điều phối tổng thể, lập kế hoạch tại `VAN-HANH/KE-HOACH-CEO/`, giao việc tại `VAN-HANH/NHIEM-VU/`, vận hành Watchdog `VAN-HANH/SOURCE/scripts/always_on_watchdog.py`, cập nhật `UPDATETODOS.md` và `Tasksrequiring.md`. Tuyệt đối cấm báo cáo sai sự thật.
- **Agent 1 — ARCHITECT**: Thiết kế kiến trúc Clean Modular Android + Backend + Database + OpenAPI Contract + ADR.
- **Agent 2 — BACKEND**: Xây dựng máy chủ Node.js + TypeScript, REST API `/api/v1/*`, CMS `/cms`, Relational & OLAP Schema trên cổng `4680`.
- **Agent 3 — FRONTEND**: Xây dựng ứng dụng Android Kotlin + Jetpack Compose (`CONVERT/apps/android/`), Web Game Hub (`CONVERT/apps/web/`), và `CONVERT/games_catalog/`.
- **Agent 4 — INTEGRATION/API**: Tích hợp Client ↔ Server API, AdMob Test Mediation Bridge, Remote Config, Telemetry.
- **Agent 5 — PAYMENT**: Tích hợp Google Play Billing Client & xác thực biên lai HMAC-SHA256 cho 2 gói IAP (`remove_ads_punch`, `premium_weapons_controls`).
- **Agent 6 — TESTER**: Viết và chạy Unit Test, API Test, UI/Web Test, và kiểm thử kết nối ADB thiết bị thật Samsung A50 (`192.168.1.2:35977`, pairing port `28721`, code `741742`). Không sửa production code.
- **Agent 7 — FIXER**: Chẩn đoán root cause từ bug report / trát phản biện và sửa lỗi triệt để.
- **Agent 8 — REVIEWER**: Kiểm tra chất lượng mã nguồn, kiến trúc, hiệu năng và độ sạch thương hiệu.
- **Agent 9 — SECURITY**: Kiểm toán OWASP MASVS, quét secret/key gốc, xác nhận `EncryptedSharedPreferences` và `cleartextTrafficPermitted`.
- **Agent 10 — DEVOPS**: Quản lý Gradle build pipeline, scripts vận hành, cổng mạng và Watchdog Daemon.
- **Agent 11 — DESIGNER**: Quản lý Design System, bảng màu (`#f43f5e`, `#facc15`, `#18101c`, `#2b1b33`), bố cục 5 Tab và Visual QA.
- **Agent 12 — DOCUMENTATION**: Đồng bộ tài liệu kiến trúc, OpenAPI, Changelog, Handoff và Sổ cái Reconstruction.
- **Agent 13 — ADVERSARY AUDITOR (Red Team Critic)**: Công tố viên kỹ thuật độc lập, phát hành trát thách thức tại `VAN-HANH/PHAN-BIEN/YEU-CAU-CHUNG-MINH/`, thẩm định bằng chứng tại `BANG-CHUNG-XAC-MINH/` qua 6 Cổng Phản Biện, và ghi sổ cái `SO-CAI-DOI-KHANG/LEDGER_DOI_KHANG.json`.

---

## 3. 24 LUẬT CỨNG (HARD RULES)

1. Không sửa code/config/data khi chưa có `TASK ID` hợp lệ.
2. Không sửa file ngoài phạm vi `files_allowed` của task.
3. Không sửa file đang bị khóa trong `.ai/locks.json`.
4. Không commit trực tiếp vào nhánh `main`.
5. Không sửa test chỉ để làm xanh kết quả.
6. Không xóa hoặc skip test đang lỗi.
7. Không tắt lint, typecheck hoặc security scan.
8. Loại bỏ 100% thương hiệu gốc (`gtsy`, `gamesaxis`, `Zain.DuckPunch`, `Mateen.DuckPunch`, `annoying-uncle-punch-game`) trong mã nguồn đích `CONVERT/` và `Backend/`.
9. Thay thế toàn bộ định danh bằng hệ sinh thái `nextai` (`global.nextai.punchgame`, `nextai.solution`, `nextai.technology`, `nextai.global`).
10. Thay thế 100% khóa quảng cáo thật bằng Google AdMob Official Test IDs.
11. Mọi phát hiện trong quá trình Reconstruction phải phân loại rõ: `OBSERVED`, `INFERRED`, hoặc `NEW_DESIGN`.
12. Tuyệt đối trung thực: Mọi báo cáo kết quả build, test, cổng mạng và kết nối thiết bị thật phải kèm log thực tế, tuyệt đối cấm báo cáo láo.
