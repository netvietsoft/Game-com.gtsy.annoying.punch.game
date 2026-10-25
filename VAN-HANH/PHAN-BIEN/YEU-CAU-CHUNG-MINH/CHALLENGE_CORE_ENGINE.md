# YÊU CẦU CHỨNG MINH #1: CORE ENGINE, BRAND CLEANLINESS & SELF-HOSTED BACKEND (:4680)
- **Người phát hành**: Agent 13 — Adversary Auditor
- **Yêu cầu**:
  1. Chứng minh ứng dụng Android tại `CONVERT/apps/android/` biên dịch thành công ra tệp `app-debug.apk` và vượt qua toàn bộ bài kiểm thử đơn vị JUnit4 (`testDebugUnitTest`).
  2. Chứng minh máy chủ tự chủ tại `Backend/` chạy thực tế trên cổng `4680` và trả về HTTP 200 OK cho `/api/v1/health`, `/api/v1/config`, `/api/v1/catalog`, `/api/v1/iap/verify`, `/api/v1/analytics/olap`, `/cms`, `/web`.
  3. Chứng minh 0 kết quả khớp thương hiệu cũ hoặc khóa quảng cáo thương mại cũ trong `CONVERT/` và `Backend/`.
