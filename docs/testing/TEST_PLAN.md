# Kế Hoạch Kiểm Thử Phần Mềm (Test Plan) — DISCUSS

## 1. Mục tiêu kiểm thử
Định nghĩa chiến lược, phạm vi, công cụ và tiêu chuẩn chất lượng cho nền tảng **Mạng xã hội chia sẻ, thảo luận theo cộng đồng chủ đề – DISCUSS** (React 19, Spring Boot 4.1.1 / Java 21, MySQL 8.4, Redis 7, MinIO, WebSocket).

- Triển khai **5 tầng kiểm thử tự động**: Backend Unit, Backend Integration, Backend E2E, Frontend Unit & Integration, và Frontend E2E (Playwright) — kết hợp kiểm thử chấp nhận thủ công 12 luồng UAT (`UAT-01`–`UAT-12`) trên môi trường Staging (`https://discuss-web.duckdns.org/`).
- Độ phủ dòng lệnh (Line coverage) mô-đun cốt lõi mục tiêu **≥ 70%** (đo bằng JaCoCo cho Backend và Istanbul/Vitest cho Frontend).
- Tỷ lệ test case được tự động hóa mục tiêu **≥ 70%** theo cam kết **TC2.5** (thực tế đạt **90,1%** — 545/605 ca).
- Tỷ lệ test tự động pass mục tiêu **100%** trên CI (`.github/workflows/ci-cd.yml`): thực tế **464/464 Backend Unit Test** và **81/81 Frontend Unit/Integration Test** đạt **100% PASS**.
- Không còn defect mức Critical/Blocker trước khi bảo vệ.
- Test case truy vết đầy đủ tới **6 User Story cốt lõi** (`US-01`..`US-06`, 12 Acceptance Criteria) và toàn bộ **11 phân hệ nghiệp vụ**, bao gồm các ca **Positive / Negative / Boundary / Security / Realtime**.

---

## 2. Phạm vi và kiến trúc tầng kiểm thử

| Tầng | Mã TC | Mục tiêu | Công cụ | Vị trí / Cách chạy |
|---|---|---|---|---|
| **1. Backend Unit** | `TC-BE-UNIT-*` | Logic nghiệp vụ thuần theo service/entity/mapper/validator: xác thực OTP, xoay vòng phiên, cộng đồng, bài viết Markdown, bình luận, vote, chat 1–1, Outbox/WebSocket, MinIO, báo cáo, quản trị | JUnit 5 + Mockito + JaCoCo | `backend/src/test/unit/java/.../*Test.java` — `cd backend && mvn test` |
| **2. Backend Integration** | `TC-BE-INT-*` | Kiểm thử tích hợp chạm hạ tầng thật (MinIO storage, MySQL, Auth controller) | `@SpringBootTest` + Testcontainers | `backend/src/test/integration/java/.../*IT.java` — `mvn verify -Pall-tests` |
| **3. Backend E2E** | `TC-BE-E2E-*` | Vòng đời nghiệp vụ đầu-cuối (Authentication workflow, Chat workflow) qua HTTP/WS stack đầy đủ | Spring Boot Test | `backend/src/test/e2e/java/.../*E2ETest.java` |
| **4. Frontend Unit & Integration** | `TC-FE-UNIT-*`, `TC-FE-INT-*` | Zustand stores (`auth`, `chat`, `post`, `community`, `notification`, `report`), tiện ích Markdown/comment-threads/dịch lỗi, `ProtectedRoute`, thành phần Admin UI | Vitest + Testing Library + MSW + Istanbul | `frontend/tests/{unit,integration}/` — `cd frontend && npm run test:coverage` |
| **5. Frontend E2E (UI Flow)** | `TC-FE-E2E-*` | Luồng tương tác trình duyệt thực tế: đăng nhập, tạo cộng đồng, luồng nhắn tin | Playwright | `frontend/tests/e2e/*.spec.ts` — `cd frontend && npm run test:e2e` |
| **6. UAT & Phi chức năng** | `TC-001`..`TC-060` | Kiểm thử chấp nhận 12 luồng cốt lõi (`UAT-01`–`UAT-12`), bảo mật phân quyền, thực nghiệm SUS (n = 15) | Thủ công trên Staging + Biên bản Excel | `docs/DISCUSS-Full-Test-Cases-Minh-Chung-605-Phieu.xlsx` |

---

## 3. Tiêu chuẩn đầu ra (Exit Criteria)
1. **100%** ca kiểm thử tự động trong CI (`mvn test` & `npm test`) đạt PASS, `0` lỗi ESLint, `0` secret rò rỉ (Gitleaks).
2. **12/12 luồng UAT** hoạt động ổn định trên môi trường Staging (`https://discuss-web.duckdns.org/`).
3. **0** lỗi mức Blocker/Critical còn mở.
4. Danh mục ca kiểm thử tự động được sinh và đồng bộ tại [TEST_CASES.md](TEST_CASES.md).
