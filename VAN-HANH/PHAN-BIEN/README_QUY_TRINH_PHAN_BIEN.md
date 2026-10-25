# QUY TRÌNH KIỂM TOÁN ĐỐI KHÁNG ĐỘC LẬP (AGENT 13 — ADVERSARY AUDITOR)

Theo chuẩn **Development Workspace Standard V2.1.2**, mọi thành phần cốt lõi (Core Engine, 3 Chế độ chơi, Hệ thống Backend/CMS, Quét sạch thương hiệu, và Kiểm thử thiết bị/APK) đều phải trải qua quy trình **Thách thức (Challenge) -> Bằng chứng (Proof) -> Sổ cái Đối kháng (Ledger)**:

1. **Thư mục Yêu cầu Chứng minh (`YEU-CAU-CHUNG-MINH/`)**: Chứa các hồ sơ thách thức do Agent 13 ban hành.
2. **Thư mục Bằng chứng Xác minh (`BANG-CHUNG-XAC-MINH/`)**: Chứa bằng chứng kỹ thuật thực tế (mã nguồn, kết quả test JUnit, kích thước APK thật, phản hồi HTTP 200 từ cổng 4680, log ADB thật).
3. **Thư mục Sổ cái Đối kháng (`SO-CAI-DOI-KHANG/`)**: Chứa `LEDGER_DOI_KHANG.json` và `AUDIT_SUMMARY.md` xác nhận trạng thái `VERIFIED_PASS`.
