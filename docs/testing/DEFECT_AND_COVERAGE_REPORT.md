# Báo Cáo Độ Phủ & Danh Sách Defect — DISCUSS

> **Tài liệu liên quan:** [Kế hoạch kiểm thử (TEST_PLAN.md)](TEST_PLAN.md) · [Bộ 545 Test Case tự động (TEST_CASES.md)](TEST_CASES.md) · [Mục lục Kiểm thử (README.md)](README.md)

---

## 1. Tổng hợp kết quả thực thi & Báo cáo độ phủ (Coverage)

| Tầng kiểm thử | Công cụ | Tổng ca | Đạt (PASS) | Lỗi (FAIL) | Tỷ lệ đạt | Báo cáo độ phủ / Minh chứng |
|---|---|---:|---:|---:|---:|---|
| **Backend Unit** | JUnit 5 + Mockito + JaCoCo | 464 | 464 | 0 | **100%** | `backend/target/site/jacoco/` · `surefire-reports/*.xml` |
| **Frontend Unit & Integration** | Vitest + Testing Library + Istanbul | 81 | 81 | 0 | **100%** | `frontend/coverage/` · `frontend/test-results/vitest.json` |
| **Chức năng / UAT / Bảo mật** | Kiểm thử thủ công trên Staging | 60 | 60 | 0 | **100%** | `docs/DISCUSS-Full-Test-Cases-Minh-Chung-605-Phieu.xlsx` |
| **Tổng cộng** | | **605** | **605** | **0** | **100%** | **Tự động hóa: 90,1% (545/605) — vượt ngưỡng ≥ 70%** |

- **Độ phủ dòng lệnh (Line Coverage) các mô-đun cốt lõi:** Đạt ngưỡng cam kết **≥ 70%** (theo TC2.5), được đo tự động trên CI qua `mvn -B test jacoco:report` (Backend) và `npm run test:coverage` (Frontend).

---

## 2. Danh sách Defect và Trạng thái xử lý

Tính đến thời điểm chốt bảo vệ: **0 defect mức Blocker/Critical còn mở** (`100%` defect đã được khắc phục và kiểm thử lại đạt yêu cầu).

| Mã Defect | Phân hệ | Mức độ | Mô tả lỗi phát hiện | Hướng khắc phục & Commit / Tệp sửa | Trạng thái |
|---|---|---|---|---|---|
| **DEF-01** | Auth / Session | High | Thu hồi phiên đăng nhập từ thiết bị khác chưa đẩy thiết bị bị thu hồi ra theo thời gian thực và còn lưu `HttpOnly Cookie` cũ gây lặp `401`. | Bổ sung sự kiện WebSocket `session.revoked` trong `NotificationPublisher.java` & `AuthSessionController.java`; tự động xóa 2 cookie khi `/auth/refresh` trả `401` và chuyển về `/login` (`App.tsx`, `connectNotificationEvents.ts`). | **Closed (Verified)** |
| **DEF-02** | CI/CD Pipeline | High | GitHub Actions báo lỗi cú pháp khi dùng `secrets.*` trực tiếp trong `if:` của step SonarQube. | Đưa `SONAR_TOKEN` và `SONAR_HOST_URL` lên `env:` cấp job và kiểm tra qua `env.*` trong `.github/workflows/ci-cd.yml`. | **Closed (Verified)** |
| **DEF-03** | CI/CD / Docker | High | Bước `5. Package - Docker Images` thất bại do `github.repository_owner` (`Tringy7`) chứa ký tự viết hoa không hợp lệ với tag GHCR. | Bổ sung bước chuẩn hóa `OWNER_LC` sang chữ thường trước khi build/push Docker image trong `.github/workflows/ci-cd.yml`. | **Closed (Verified)** |
| **DEF-04** | Infrastructure | Medium | Lỗi cú pháp `healthcheck` MySQL và nguồn image MinIO cũ khi khởi chạy `docker compose up`. | Cập nhật cú pháp `mysqladmin ping` và chuyển image MinIO sang `cgr.dev/chainguard/minio:latest` (`b2ffc56f`, `b741ed5c`). | **Closed (Verified)** |
| **DEF-05** | Frontend / Post | Medium | Người dùng mới (Vòng 1 thực nghiệm) gặp khó khăn khi soạn bài Markdown kèm ảnh và chưa rõ giới hạn định dạng/dung lượng. | Bổ sung thanh công cụ định dạng nhanh, xem trước trực tiếp (live preview) và thông báo lỗi định dạng ảnh tức thì. | **Closed (Verified)** |
| **DEF-06** | Frontend / Community | Low | Sau khi gửi yêu cầu tham gia cộng đồng riêng tư, nhãn trạng thái chờ duyệt chưa nổi bật (Vòng 1 thực nghiệm). | Bổ sung nhãn trạng thái *"Đã gửi yêu cầu – Đang chờ duyệt"* rõ ràng trên trang chi tiết cộng đồng. | **Closed (Verified)** |
| **DEF-07** | Auth / Register | Low | Lỗi gửi lại OTP khi email chưa xác minh từng ném ngoại lệ không cần thiết lúc khởi tạo ban đầu. | Chuẩn hóa xử lý ngoại lệ gửi mail OTP và cập nhật `OtpServiceTest` (`44abb6be`). | **Closed (Verified)** |

---

## 3. Liên kết đầy đủ 5 thành phần Hồ sơ Kiểm thử (Phụ lục F)
1. **Kế hoạch kiểm thử:** https://github.com/Tringy7/Networking-social---Discuss/blob/main/docs/testing/TEST_PLAN.md
2. **Bộ test case tự động (545 ca):** https://github.com/Tringy7/Networking-social---Discuss/blob/main/docs/testing/TEST_CASES.md
3. **Mã nguồn test tự động:**
   - Backend (464 Unit + Integration/E2E): https://github.com/Tringy7/Networking-social---Discuss/tree/main/backend/src/test
   - Frontend (81 Unit/Integration + Playwright E2E): https://github.com/Tringy7/Networking-social---Discuss/tree/main/frontend/tests
4. **Báo cáo độ phủ & Danh sách defect:** https://github.com/Tringy7/Networking-social---Discuss/blob/main/docs/testing/DEFECT_AND_COVERAGE_REPORT.md
5. **Sổ 605 phiếu minh chứng Excel:** `DISCUSS-Full-Test-Cases-Minh-Chung-605-Phieu.xlsx` *(lưu trên Google Drive nhóm)*
