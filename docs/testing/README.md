# Hồ Sơ Kiểm Thử Phần Mềm — DISCUSS

Thư mục này tổng hợp kế hoạch kiểm thử, danh mục ca kiểm thử tự động sinh trực tiếp từ mã nguồn test và các báo cáo minh chứng của hệ thống **DISCUSS**.

## Tài liệu chính
- **[TEST_PLAN.md](TEST_PLAN.md):** Kế hoạch kiểm thử phần mềm (mục tiêu, kiến trúc 5 tầng tự động + UAT, tiêu chuẩn đầu ra TC2.5).
- **[TEST_CASES.md](TEST_CASES.md):** Bộ danh mục **545 ca kiểm thử tự động** (`464` Backend Unit + `81` Frontend Unit/Integration) kèm bảng E2E specs, sinh tự động từ báo cáo Surefire XML và Vitest JSON.
- **[auth-session-mechanism-report.md](auth-session-mechanism-report.md):** Báo cáo kiểm chứng cơ chế xác thực và xoay vòng phiên.
- **[test-run-report-2026-12-09.md](test-run-report-2026-12-09.md):** Báo cáo tổng hợp lần chạy kiểm thử.

## Lệnh chạy kiểm thử nhanh
```bash
# Backend Unit Tests (464 tests) + JaCoCo Coverage
cd backend
mvn test jacoco:report

# Frontend Lint + Unit & Integration Tests (81 tests) + Coverage
cd frontend
npm run lint
npm run test:coverage
```

## Liên kết liên quan
- [Trang chủ dự án (README)](../../README.md)
- [Hướng dẫn triển khai (Self-Hosting & CI/CD)](../self-hosting.md)
- [Hướng dẫn sử dụng](../user-guide.md)
- [Pipeline CI/CD](../../.github/workflows/ci-cd.yml)
