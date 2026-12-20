# CHƯƠNG 5. XÂY DỰNG SẢN PHẨM VÀ QUẢN LÝ CHẤT LƯỢNG MÃ NGUỒN

> **Mục tiêu chương:** Đánh giá mức độ hoàn thiện sản phẩm (**TC2.2**), khả năng làm chủ và kiểm soát việc sử dụng LLM/Agentic AI (**TC2.3**), và chất lượng mã nguồn (**TC2.4**) của hệ thống mạng xã hội thảo luận **Discuss** (`Networking-social---Discuss`).

---

## 5.1. KẾT QUẢ XÂY DỰNG SO VỚI CAM KẾT

Theo **Bộ tiêu chí và Metric đánh giá đồ án DISCUSS**, tiêu chí **TC2.2** cam kết hoàn thành **100% (12/12)** luồng UAT cốt lõi và triển khai sản phẩm trên môi trường **staging công khai** (khớp phiên bản phát hành, có log smoke test).

**Bảng 5.1. Trạng thái 12 luồng UAT cốt lõi đã cam kết (TC2.2)**

| Mã | Luồng UAT cốt lõi | Trạng thái | Minh chứng |
| :--- | :--- | :--- | :--- |
| UAT-01 | Đăng ký, xác minh email/OTP, đăng nhập local/Google, đăng xuất và khôi phục/refresh phiên; bảo vệ route theo trạng thái & vai trò | Chưa đo *(đã có mã nguồn & test)* | AuthApiIT.java, E2E auth, *cần biên bản UAT* |
| UAT-02 | Xem/cập nhật hồ sơ cá nhân, avatar/ảnh bìa, thiết lập quyền riêng tư; lọc thông tin công khai theo quyền | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/profile, settings, *cần biên bản UAT* |
| UAT-03 | Khám phá/tìm & xem cộng đồng; tạo/cập nhật cộng đồng công khai, tham gia/rời cộng đồng; xác nhận owner & trạng thái thành viên | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/community, explore, *cần biên bản UAT* |
| UAT-04 | Gửi yêu cầu vào cộng đồng riêng tư; owner/moderator duyệt hoặc từ chối; quản lý thành viên/vai trò & rời cộng đồng | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/community, *cần biên bản UAT* |
| UAT-05 | Xem feed/chi tiết bài, tạo/sửa/xóa mềm/khôi phục bài, xử lý media, ghim/bỏ ghim, lưu/bỏ lưu & vote bài; phân quyền đúng | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/home, post, saved, *cần biên bản UAT* |
| UAT-06 | Tải bình luận, tạo bình luận/trả lời, sửa/xóa; vote bài & bình luận; cập nhật reputation đúng quy tắc | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/post, *cần biên bản UAT* |
| UAT-07 | Tìm kiếm người dùng, bài viết & cộng đồng; phân trang phù hợp, không lộ nội dung bị giới hạn bởi quyền riêng tư | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/search, *cần biên bản UAT* |
| UAT-08 | Theo dõi/bỏ theo dõi, xem hồ sơ công khai & trạng thái theo dõi; áp dụng thiết lập riêng tư & chặn người dùng | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/profile, *cần biên bản UAT* |
| UAT-09 | Mở hội thoại 1–1/xử lý yêu cầu chat; gửi/nhận tin nhắn & attachment realtime, đã đọc, reaction, chặn, thu hồi tin, cài đặt riêng tư | Chưa đo *(đã có mã nguồn & E2E)* | rontend/src/pages/messages, E2E chat, *cần biên bản UAT* |
| UAT-10 | Nhận thông báo qua luồng sự kiện, xem danh sách/bộ đếm, đánh dấu đã đọc/xóa; cập nhật preference thông báo | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/notifications, settings, *cần biên bản UAT* |
| UAT-11 | Báo cáo bài viết, bình luận, cộng đồng hoặc tin nhắn; người có thẩm quyền xem xét, xử lý & lưu trạng thái/quyết định | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/reports, *cần biên bản UAT* |
| UAT-12 | Quản trị người dùng, cộng đồng, bài viết, danh mục, reputation, báo cáo & nhật ký hoạt động (chỉ dành cho admin) | Chưa đo *(đã có mã nguồn)* | rontend/src/pages/admin, *cần biên bản UAT* |

> **Ghi chú theo quy ước đo:** Chỉ chuyển trạng thái sang **Đạt** khi có biên bản demo / checklist UAT và log smoke test trên môi trường staging công khai (URL + commit/tag cụ thể).
---

## 5.2. GIAO DIỆN VÀ XỬ LÝ CÁC TRƯỜNG HỢP BIÊN

Giao diện người dùng được tổ chức theo 4 luồng nghiệp vụ chính trong `frontend/src/pages/`:

1. **Luồng xác thực (`auth`):** Hỗ trợ đăng nhập (local/Google), đăng ký, xác minh OTP, đổi mật khẩu; kiểm tra hợp lệ dữ liệu đầu vào phía client và xử lý lỗi trả về từ API (sai thông tin, phiên hết hạn, tài khoản bị khóa).

   *[Chèn hình tại đây]*  
   **Hình 5.1.** Giao diện đăng nhập (local & Google) và thông báo lỗi xác thực *(chụp màn hình trang `/login` có nút Google Sign-In và/hoặc trạng thái báo lỗi nhập sai mật khẩu)*

2. **Luồng bảng tin và bài viết (`home`, `post`, `explore`, `search`):** Hiển thị danh sách bài viết theo tab, hỗ trợ nội dung Markdown (`react-markdown`, `remark-gfm`, `rehype-highlight`), tải ảnh lên MinIO, vote và bình luận. Khi danh sách rỗng hoặc không có kết quả tìm kiếm, giao diện hiển thị trạng thái rỗng (empty state) rõ ràng.

   *[Chèn hình tại đây]*  
   **Hình 5.2.** Giao diện bảng tin (Home Feed) và chi tiết bài viết *(chụp màn hình trang chủ `/` hiển thị feed bài viết, tab lọc, hoặc trang chi tiết bài có bình luận/vote)*

3. **Luồng cộng đồng và nhắn tin thời gian thực (`community`, `messages`, `notifications`):** Quản lý cộng đồng công khai/riêng tư, cập nhật tin nhắn và thông báo thời gian thực qua WebSocket; xử lý mất kết nối/lỗi mạng bằng thông báo toast (`sonner`) và cơ chế tải lại an toàn.

   *[Chèn hình tại đây]*  
   **Hình 5.3.** Giao diện nhắn tin thời gian thực (Messages) và cộng đồng *(chụp màn hình `/messages` đang có hội thoại 1–1 realtime hoặc trang `/communities/:slug`)*

4. **Luồng quản trị và kiểm duyệt (`admin`, `reports`):** Chỉ người dùng có quyền quản trị mới truy cập được các route và API quản trị; hiển thị biểu đồ thống kê hệ thống (`AdminDashboardCharts`) và danh sách xử lý báo cáo vi phạm.

   *[Chèn hình tại đây]*  
   **Hình 5.4.** Giao diện trang quản trị hệ thống (Admin Dashboard) *(chụp màn hình `/admin` có biểu đồ thống kê và thanh quản lý người dùng/báo cáo)*

---

## 5.3. TỔ CHỨC MÃ NGUỒN VÀ QUY ƯỚC LẬP TRÌNH

Mã nguồn được tổ chức tách biệt thành hai thư mục `backend/` và `frontend/` trong cùng repository:

- **Backend (`backend/src/main/java/com/discuss/discuss/`):** Tổ chức theo mô hình phân lớp rõ ràng gồm `config`, `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `enums`, `exception`, `schedule`, `utils`. Sử dụng Java 21 và Maven (`mvnw` / `pom.xml`).
- **Frontend (`frontend/src/`):** Tổ chức theo chức năng và vai trò gồm `pages/`, `components/`, `layouts/`, `routes/`, `services/`, `store/` (Zustand), `hooks/`, `types/`, `utils/`, `lib/`. Sử dụng React 19, Vite, Tailwind CSS và `shadcn/ui`.
- **Quy ước kiểm tra mã nguồn:** Frontend sử dụng ESLint (`frontend/eslint.config.js`, chạy qua `npm run lint`); Backend kiểm tra biên dịch nghiêm ngặt trong CI (`mvn -B -DskipTests test-compile`).

---

## 5.4. PHÂN TÍCH TĨNH VÀ QUÉT SECRET

Các kiểm tra tĩnh được tích hợp trong job `static-checks` của `.github/workflows/ci.yml` trên mỗi lần push hoặc tạo Pull Request vào `main`, `master`, `develop`.

**Bảng 5.2. Kết quả phân tích tĩnh và quét secret**

| Metric | Công cụ | Cam kết | Kết quả hiện tại |
| :--- | :--- | :--- | :--- |
| Lỗi lint Frontend | ESLint (`npm run lint`) | 0 lỗi | Đạt (chạy tự động trên CI) |
| Lỗi biên dịch Backend | Maven (`mvn -B -DskipTests test-compile`) | 0 lỗi | Đạt (chạy tự động trên CI) |
| Phân tích tĩnh nâng cao (Code smells / Duplication) | SonarQube / Checkstyle *(nếu bổ sung)* | 0 Blocker/Critical, ≤ 3% trùng lặp | *Chưa tích hợp tự động trên CI* |
| Quét secret trong repository | `gitleaks` *(hoặc công cụ tương đương)* | 0 secret lộ | *Cần chạy bổ sung trước khi bảo vệ* |

---

## 5.5. QUY TRÌNH LÀM VIỆC VỚI GIT

Dựa trên lịch sử Git thực tế của repository `Networking-social---Discuss`:

- **Tần suất đóng góp:** Tổng cộng **307 commits** được ghi nhận trải dài qua **14 tuần** phát triển.
- **Quy ước nhánh:** Sử dụng mô hình nhánh `main` (nhánh chính), `develop` (tích hợp phát triển) và các nhánh tính năng như `feature/manage`. Các thay đổi được gộp thông qua Pull Request (ví dụ: PR #58, #59, #60, #61).
- **Quy ước commit message:** Tuân theo chuẩn **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `chore:`), giúp dễ dàng truy vết thay đổi theo từng tính năng và bản sửa lỗi.

---

## 5.6. SỬ DỤNG VÀ KIỂM SOÁT LLM/AGENTIC AI

Nhóm sử dụng trợ lý AI để hỗ trợ sinh khung mã (boilerplate), viết unit/integration test và rà soát giao diện. Để đảm bảo làm chủ mã nguồn:

1. **Quy trình kiểm soát:** Mọi đoạn mã do AI đề xuất đều được thành viên đọc hiểu, đối chiếu với kiến trúc hiện có của dự án, chạy kiểm thử (`vitest`, `playwright`, `mvn test`) và kiểm tra lint trước khi commit.
2. **Bảo mật dữ liệu:** Không đưa thông tin nhạy cảm (mật khẩu, secret key, biến môi trường trong `.env`) vào prompt.

**Bảng 5.3. Một số lỗi của AI đã phát hiện và sửa *(điền bổ sung từ lịch sử commit thực tế của nhóm)***

| STT | Lỗi của AI | Cách phát hiện | Nguyên nhân | Commit sửa |
| :--- | :--- | :--- | :--- | :--- |
| 1 | *(Ví dụ: Cấu hình healthcheck MySQL / MinIO image trong `docker-compose.yml` chưa tương thích)* | Chạy `docker compose up` thất bại | AI gợi ý tag/cú pháp cũ | `b2ffc56f` / `c9da01e7` |
| 2 | *(Bổ sung lỗi AI thực tế thứ 2)* | | | |
| 3 | *(Bổ sung lỗi AI thực tế thứ 3)* | | | |
| 4 | *(Bổ sung lỗi AI thực tế thứ 4)* | | | |
| 5 | *(Bổ sung lỗi AI thực tế thứ 5)* | | | |

---

## 5.7. DANH MỤC NỢ KỸ THUẬT

**Bảng 5.4. Danh mục nợ kỹ thuật**

| STT | Nội dung | Mức ảnh hưởng | Kế hoạch xử lý |
| :--- | :--- | :--- | :--- |
| 1 | Chưa tích hợp quét secret (`gitleaks`) và phân tích tĩnh SonarQube tự động vào `ci.yml` | Trung bình | Bổ sung step quét secret và SonarQube vào job `static-checks` |
| 2 | Chưa có kiểm thử hiệu năng tự động (load test) trong pipeline | Thấp | Bổ sung kịch bản kiểm thử tải (k6) cho các API feed/chat sau khi ổn định staging |
