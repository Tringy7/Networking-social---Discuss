## 1.7. PHƯƠNG PHÁP THỰC HIỆN

Đề tài có nhiều hạng mục kỹ thuật mà nhóm chưa nắm rõ hoàn toàn ngay từ đầu, chẳng hạn như cơ chế đồng bộ thông báo bất đồng bộ qua **Transactional Outbox** kết hợp **WebSocket**, xoay vòng **Refresh Token Rotation** an toàn qua `HttpOnly` Cookie đi kèm **Google OAuth2**, hay phân vùng lưu trữ đa phương tiện chuẩn S3 trên **MinIO**. Đây là yếu tố quan trọng định hình phương pháp thực hiện của nhóm. Cụ thể, nhóm chủ động xác nhận việc sử dụng công cụ AI để hỗ trợ sinh khung mã nguồn, viết kiểm thử mẫu và tham vấn giải pháp kiến trúc dưới sự giám sát trực tiếp của các thành viên; nhóm cam kết đọc hiểu, kiểm duyệt và chịu trách nhiệm hoàn toàn trước mọi nội dung được tích hợp. Quy trình kiểm soát và danh sách lỗi của AI được báo cáo chi tiết tại Mục 5.6 (*Sử dụng và kiểm soát LLM/Agentic AI*).

Nhóm duy trì báo cáo tiến độ định kỳ với giảng viên hướng dẫn (GVHD) nhằm xác nhận khối lượng mã nguồn, tài liệu và tháo gỡ các vướng mắc kỹ thuật. Toàn bộ mã nguồn được quản lý tập trung trên GitHub theo mô hình nhánh (`main`, `develop`, `feature/*`) và quy ước **Conventional Commits**, gắn với các chốt kiểm tra tự động trên GitHub Actions (ESLint, Maven compile, Vitest/JUnit/Playwright, Gitleaks và Trivy). Với các thay đổi lớn, nhóm thực hiện gộp nhánh qua Pull Request kèm rà soát mã nguồn; mọi sai lệch hoặc ngoại lệ so với quy ước (nếu có) đều được ghi nhận minh bạch tại Mục 5.5.

Kết quả kiểm chứng thực tế trong quá trình triển khai và góp ý từ GVHD có thể dẫn đến những điều chỉnh khác với dự tính ban đầu. Các quyết định thay đổi về phạm vi hoặc thiết kế đều được ghi chú lại kèm lý do cụ thể tại Mục 1.10 (Bảng 1.8).

Các công việc chính của đồ án được chia thành **9 nhiệm vụ**:
1. Nghiên cứu cơ sở lý thuyết về kiến trúc 3 lớp phân tách (*Decoupled SPA*), chuẩn RESTful API, xác thực không trạng thái (JWT, Refresh Token Rotation, `HttpOnly` Cookie, OAuth2), phân quyền RBAC và mô hình xử lý sự kiện bất đồng bộ (*Transactional Outbox*, WebSocket).
2. Khảo sát nhu cầu người dùng trực tuyến (`KS-01`, 33 phiếu) và phân tích, so sánh các giải pháp hiện có (nhóm chat Zalo/Messenger, Facebook Group, nền tảng diễn đàn Reddit/Discourse) để định hướng phạm vi sản phẩm DISCUSS.
3. Phân tích quy trình nghiệp vụ (BPMN As-Is/To-Be), đặc tả yêu cầu chức năng/phi chức năng, thiết kế kiến trúc hệ thống, cơ sở dữ liệu (38 bảng MySQL 8.4) và dựng khung dự án monorepo (`frontend/`, `backend/`, `docker-compose.yml`).
4. Xây dựng và hoàn thiện các mô-đun cốt lõi phía Backend (**Java 21 / Spring Boot 4.1.1**): xác thực OTP qua Redis, Google OAuth2, quản lý phiên đa thiết bị, hồ sơ & quyền riêng tư, cộng đồng công khai/riêng tư, bài viết Markdown, bình luận phân cấp, bình chọn và tính điểm uy tín (*Reputation*).
5. Xây dựng phân hệ lưu trữ đa phương tiện trên **MinIO Object Storage** (bucket `discuss-media` phân vùng `profiles/*`, `communities/*`, `posts/*`, tối ưu ảnh WebP) và phân hệ quản trị kiểm duyệt (báo cáo vi phạm, Dashboard thống kê, `AdminActivityLog`).
6. Xây dựng và hoàn thiện phân hệ giao tiếp thời gian thực: nhắn tin 1–1 qua **Spring WebSocket** (hỗ trợ tệp đính kèm, trạng thái đã đọc, biểu cảm, thu hồi tin) và cơ chế phát thông báo bất đồng bộ qua **Transactional Outbox Worker**.
7. Phát triển giao diện người dùng phía Frontend (**React 19 + Vite 8 + Zustand + Tailwind CSS**), đảm bảo giao diện đáp ứng (*responsive*), chế độ Sáng/Tối và xử lý đầy đủ các trường hợp biên (validation, phân quyền, trạng thái rỗng, mất kết nối).
8. Triển khai kiểm thử tự động đa tầng (Unit, Integration, E2E với JUnit, Vitest, Playwright), thiết lập pipeline CI/CD trên GitHub Actions, đóng gói triển khai trên môi trường staging và rà soát đồng bộ toàn bộ tài liệu kỹ thuật.
9. Tổ chức thực nghiệm khả năng sử dụng với người dùng thực tế qua 2 vòng đo (`n = 15` người/vòng, chấm điểm SUS), cải tiến hệ thống theo phản hồi, tổng hợp minh chứng và hoàn thiện báo cáo bảo vệ.

---

## 1.8. SẢN PHẨM CAM KẾT VÀ BỘ METRIC ĐÁNH GIÁ

Trước mốc 50% thời gian thực hiện, nhóm và giảng viên hướng dẫn đã thống nhất **Bản cam kết sản phẩm cuối cùng và bộ metric đánh giá (Mẫu 4B)** cho hệ thống **DISCUSS** *(điền ngày ký thực tế của nhóm)*. Sản phẩm cuối cùng bao gồm **12 luồng chức năng UAT cốt lõi** (`UAT-01` đến `UAT-12`) được triển khai trên môi trường **staging công khai** kèm hệ thống kiểm thử tự động và quy trình CI/CD. Bộ metric cam kết được tổng hợp tại **Bảng 1.5**.

**Bảng 1.5. Bộ metric đánh giá đã cam kết của đồ án DISCUSS**

| Tiêu chí | Metric và phạm vi đo | Ngưỡng cam kết | Nguồn minh chứng |
| :--- | :--- | :--- | :--- |
| TC2.1 | Tỷ lệ user story có acceptance criteria rõ ràng | 100% | Product Backlog, SRS |
| TC2.1 | Số sơ đồ thiết kế riêng biệt, có tên và chú giải | ≥ 4 sơ đồ | SDD, Chương 4 |
| TC2.1 | Số yêu cầu phi chức năng định lượng (có chỉ số, ngưỡng và cách xác minh) | ≥ 5 yêu cầu | SRS, Mục 3.4 |
| TC2.2 | Tỷ lệ 12 luồng chức năng cốt lõi đạt UAT | 100% (12/12) | Biên bản demo, checklist UAT |
| TC2.2 | Môi trường sản phẩm triển khai công khai, khớp phiên bản phát hành | Staging công khai | URL triển khai, log smoke test |
| TC2.3 | AI Usage Log đủ trường thông tin, truy vết tới PR/commit, không lộ secret/PII | Đủ mục, đối chiếu được | AI Usage Log (Phụ lục B), PR/commit |
| TC2.4 | Số lỗi lint mức error trên mỗi 1.000 dòng mã thực thi | 0 lỗi / KLOC | Báo cáo ESLint, log CI |
| TC2.4 | Số issue Blocker/Critical từ phân tích tĩnh | 0 issue | Báo cáo SonarQube |
| TC2.4 | Tỷ lệ dòng mã trùng lặp trong phạm vi phân tích | ≤ 3% | Báo cáo SonarQube |
| TC2.4 | Tỷ lệ PR đã merge có ít nhất một lượt review độc lập trước khi merge | ≥ 90% | Lịch sử Pull Request GitHub |
| TC2.5 | Line coverage trong các mô-đun cốt lõi đã chốt | ≥ 70% | Báo cáo coverage (JaCoCo / Vitest) |
| TC2.5 | Tỷ lệ test case trong bộ hồi quy được tự động hóa và chạy trên CI | ≥ 70% | Báo cáo chạy test, danh mục test case |
| TC2.6 | Số quality gate riêng biệt chặn thật trong pipeline CI/CD | ≥ 6 gate | Tệp cấu hình và log CI/CD |
| TC2.6 | Thời gian từ commit vào `main` đến khi sẵn sàng trên staging & smoke test đạt | ≤ 15 phút | Log pipeline, log triển khai & smoke test |
| TC2.7 | Số người dùng thuộc nhóm mục tiêu hoàn thành tối thiểu 1 kịch bản | ≥ 10 người | Danh sách mã ẩn danh, biên bản thực nghiệm |
| TC2.7 | Điểm System Usability Scale (SUS) trung bình hợp lệ | ≥ 80 / 100 | Phiếu SUS ẩn danh, bảng tính điểm |

---

## 1.9. KẾ HOẠCH THỰC HIỆN VÀ PHÂN CÔNG CÔNG VIỆC

Kế hoạch triển khai đồ án được phân bổ theo từng tuần gắn với các mốc kiểm soát chính (ký Bản cam kết Mẫu 4B, hoàn thiện 12 luồng UAT, thực nghiệm người dùng 2 vòng với `n = 15` người/vòng và hoàn thiện hồ sơ bảo vệ), trình bày tại **Bảng 1.6** và phân công nhiệm vụ tại **Bảng 1.7**.

**Bảng 1.6. Kế hoạch thực hiện theo tuần**

| Tuần | Công việc chính | Sản phẩm hoặc mốc bàn giao |
| :---: | :--- | :--- |
| 1–2 | Khảo sát nhu cầu trực tuyến (`KS-01`, 33 phiếu); phân tích so sánh các giải pháp hiện có | Dữ liệu khảo sát `KS-01`, báo cáo phân tích hiện trạng |
| 3–4 | Đặc tả yêu cầu nghiệp vụ (BPMN As-Is/To-Be), quy tắc nghiệp vụ, User Story & Acceptance Criteria | Tài liệu SRS phiên bản 1.0 |
| 5–6 | Thiết kế kiến trúc 3 lớp, sơ đồ ngữ cảnh/thành phần, ERD 38 bảng, sơ đồ tuần tự; dựng khung CI | Tài liệu SDD phiên bản 1.0; pipeline CI ban đầu |
| 7 | Chốt phạm vi 12 luồng UAT cốt lõi và bộ metric đánh giá với giảng viên hướng dẫn | Bản cam kết sản phẩm và metric (Mẫu 4B) có chữ ký |
| 8–11 | Phát triển 6 phân hệ cốt lõi (12 luồng UAT), tích hợp MinIO/Redis/WebSocket/Outbox, viết test tự động & đóng gói Docker | Bản phát hành trên môi trường staging; bộ kiểm thử tự động |
| 12 | Thực nghiệm khả năng sử dụng với người dùng thực tế — Vòng 1 (`n = 15`, 5 tác vụ `T01`–`T05`, khảo sát SUS) | Dữ liệu `kq-khao-sat-vong-1.csv` (hoàn thành 92,0%, SUS 82,5) |
| 13 | Cải tiến giao diện/luồng thao tác theo phản hồi Vòng 1 và thực nghiệm đo lại — Vòng 2 (`n = 15`) | Dữ liệu `kq-khao-sat-vong-2.csv` (hoàn thành 97,33%, SUS 88,0) |
| 14–15 | Rà soát chất lượng mã nguồn, tổng hợp minh chứng, viết báo cáo, kiểm tra trùng lặp và chuẩn bị bảo vệ | Báo cáo hoàn chỉnh và bộ phụ lục minh chứng |

**Bảng 1.7. Phân công công việc giữa các thành viên** *(điền đúng họ tên thành viên của nhóm)*

| Thành viên | Nhiệm vụ chính | Sản phẩm bàn giao |
| :--- | :--- | :--- |
| *[Họ tên Thành viên 1]* | Backend (Java 21 / Spring Boot 4.1.1), thiết kế CSDL MySQL 8.4, Redis, MinIO, WebSocket/Outbox, CI/CD & Docker | RESTful API, 37 JPA Entities, `docker-compose.yml`, `.github/workflows/ci.yml` |
| *[Họ tên Thành viên 2]* | Frontend (React 19 / Vite 8 / Zustand / Tailwind CSS), kiểm thử UI/E2E (Vitest, Playwright), khảo sát & thực nghiệm người dùng | Giao diện 14 trang nghiệp vụ, bộ test FE/E2E, báo cáo khảo sát & thực nghiệm SUS |

---

## 1.10. THEO DÕI TIẾN ĐỘ VÀ CÁC THAY ĐỔI SO VỚI ĐỀ CƯƠNG

Trong suốt quá trình thực hiện *(điền số tuần và số buổi báo cáo thực tế của nhóm, đảm bảo ≥ 1 lần/tuần)*, nhóm duy trì báo cáo tiến độ định kỳ hằng tuần với giảng viên hướng dẫn, cập nhật kết quả từng sprint và xin phê duyệt cho các điều chỉnh kỹ thuật phát sinh. Các thay đổi đáng chú ý so với đề cương ban đầu được ghi nhận tại **Bảng 1.8**.

**Bảng 1.8. Nhật ký thay đổi so với đề cương**

| Ngày | Thay đổi | Lý do | Người duyệt |
| :--- | :--- | :--- | :--- |
| 15/10/2026 | Gỡ bỏ tùy chọn `showPostsOnProfile` khỏi cài đặt quyền riêng tư hồ sơ (commit `8499fbf0`) | Tinh gọn cấu hình riêng tư, tránh trùng lặp với cơ chế lọc bài viết theo quyền cộng đồng | GVHD |
| 18/11/2026 | Tách phạm vi quản lý bình luận trực tiếp khỏi trang quản trị Admin, xử lý qua luồng báo cáo vi phạm (commit `c664d999`) | Tập trung vai trò kiểm duyệt bình luận theo luồng Report có lưu vết xử lý rõ ràng | GVHD |
| 01/12/2026 | Giữ tính năng gợi ý bảng tin cá nhân hóa theo sở thích (*Interest-based personalization*) ở mức thiết kế mở rộng | Ưu tiên nguồn lực hoàn thiện 100% chất lượng và kiểm thử cho 12 luồng UAT cốt lõi | GVHD |
| 16/12/2026 | Chuyển image MinIO trong `docker-compose.yml` sang `cgr.dev/chainguard/minio:latest` và chuẩn hóa healthcheck MySQL (commit `b2ffc56f`, `b741ed5c`) | Đảm bảo tương thích registry và khởi động ổn định trên môi trường Docker/staging | GVHD |

---

## 1.11. BỐ CỤC CỦA BÁO CÁO

Ngoài Chương 1 giới thiệu tổng quan bài toán, khảo sát nhu cầu, mục tiêu và kế hoạch thực hiện, báo cáo được tổ chức thành 8 chương tiếp theo:
- **Chương 2** trình bày cơ sở lý thuyết, các mô hình kiến trúc nền tảng và lý do lựa chọn công nghệ cho hệ thống DISCUSS.
- **Chương 3** phân tích quy trình nghiệp vụ (As-Is/To-Be), quy tắc nghiệp vụ, đặc tả yêu cầu chức năng (User Story & Acceptance Criteria), yêu cầu phi chức năng định lượng và từ điển dữ liệu.
- **Chương 4** trình bày thiết kế hệ thống qua các sơ đồ ngữ cảnh, thành phần, ERD, sơ đồ tuần tự luồng chính, sơ đồ triển khai cùng các quyết định kiến trúc và đối chiếu mã nguồn.
- **Chương 5** báo cáo kết quả xây dựng sản phẩm so với 12 luồng UAT cam kết, giao diện và xử lý trường hợp biên, quản lý chất lượng mã nguồn, quy trình Git và kiểm soát việc sử dụng LLM/Agentic AI.
- **Chương 6** trình bày kế hoạch, các tầng kiểm thử tự động, ma trận truy vết và kết quả kiểm thử phần mềm.
- **Chương 7** mô tả kiến trúc pipeline CI/CD, quản lý secret, đóng gói Docker và số liệu vận hành triển khai.
- **Chương 8** tổng hợp và phân tích kết quả thực nghiệm khả năng sử dụng với người dùng thực tế qua 2 vòng đo (tỷ lệ hoàn thành tác vụ, lỗi thao tác và điểm SUS).
- **Chương 9** đối chiếu tổng thể kết quả đạt được với bộ KPI/metric đã cam kết, đánh giá hạn chế và đề xuất hướng phát triển tiếp theo.
