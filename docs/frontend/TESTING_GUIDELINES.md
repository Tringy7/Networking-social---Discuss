# Kiểm thử frontend

Chạy từ `frontend` sau `npm ci`:

| Phạm vi | Lệnh |
| --- | --- |
| Unit | `npm run test:unit` |
| Integration | `npm run test:integration` |
| Coverage | `npm run test:coverage` |
| Browser E2E | `npm run test:e2e` |
| Tất cả | `npm run test:all` |

Vitest dùng tests/unit, tests/integration và tests/support; Playwright dùng tests/e2e. E2E cần Docker, browser Chromium và hạ tầng của test harness. Xem [môi trường, runner và giới hạn kiểm thử](../backend/TESTING_GUIDELINES.md).

Reset store giữa các test, dọn mock/listener và kiểm tra loading/error cùng hành vi thành công. Báo cáo sinh tự động được lưu trong storage/testing; không xem các kết quả cũ là bằng chứng cho revision mới.
