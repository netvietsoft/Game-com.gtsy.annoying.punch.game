# NHIỆM VỤ: Đóng gói APK Debug (23.55 MB), vận hành Backend Daemon :4680 & Watchdog Daemon
- **Mã nhiệm vụ**: `TASK-010-DEVOPS-WATCHDOG`
- **Agent phụ trách**: **Agent 10 - DEVOPS**
- **Trạng thái**: `DONE`
- **Cổng Thiết kế (Design Gate)**: `APPROVED (DESIGN-001)`
- **Cổng Kiểm toán Đối kháng (Agent 13)**: `VERIFIED_PASS`
- **Tệp bàn giao chính**: `CONVERT/apps/android/app/build/outputs/apk/debug/app-debug.apk, VAN-HANH/SOURCE/scripts/always_on_watchdog.py`

## Tiêu chí Nghiệm thu (Acceptance Criteria)
1. Tuân thủ nghiêm ngặt chuẩn **Workspace Standard V2.1.2**.
2. Đảm bảo sạch 100% thương hiệu cũ trong `CONVERT/` và `Backend/`, thay bằng hệ nhận diện **NextAI** (`global.nextai.punchgame`).
3. Có bằng chứng thực thi thật (file thật, test thật, HTTP 200 thật).
