# KỊCH BẢN DEMO & THUYẾT TRÌNH BẢO VỆ ĐỒ ÁN DISCUSS

> **Môi trường demo:** https://discuss-web.duckdns.org/  
> **Thời lượng khuyến nghị:** 10 – 12 phút (phủ trọn 12 luồng UAT & toàn bộ 11 phân hệ)  
> **Tài khoản chuẩn bị sẵn:**
> - **Cửa sổ 1 (Chrome thường):** `admin` / `Tt171005@` *(hoặc chuyển sang `user` khi cần)*
> - **Cửa sổ 2 (Chrome Ẩn danh – Incognito):** `user` / `Tt171005@` *(dùng để demo tương tác 2 chiều Realtime: Chat 1–1, Thông báo WebSocket, Duyệt nhóm riêng tư, Kiểm duyệt)*

---

## 0. CHECKLIST CHUẨN BỊ TRƯỚC KHI LÊN BỤC (2 PHÚT)

1. Mở sẵn **2 cửa sổ Chrome đặt song song** (hoặc `Alt+Tab` nhanh):
   - **Tab 1:** `https://discuss-web.duckdns.org/login` (chưa đăng nhập, để mở đầu demo từ màn hình Login).
   - **Tab 2 (Ẩn danh):** Đăng nhập sẵn tài khoản `admin` / `Tt171005@` ở trang chủ (sẵn sàng cho demo Realtime Chat, Thông báo và Admin Dashboard).
   - **Tab 3:** Tab **GitHub Actions** (`https://github.com/Tringy7/Networking-social---Discuss/actions`) để show pipeline CI/CD 6 chặng xanh mượt ở cuối buổi.
2. Chuẩn bị sẵn **1 ảnh PNG/JPG hợp lệ (< 5 MB)** trên Desktop (để demo đăng bài Markdown kèm ảnh) và **1 file `.txt` đổi đuôi thành `.png`** (nếu muốn demo hệ thống chặn file giả mạo theo byte thực tế).
3. Kiểm tra mạng ổn định và phóng to trình duyệt lên `100%`–`110%` để hội đồng ngồi xa nhìn rõ.

---

## 1. MỞ ĐẦU & GIỚI THIỆU TỔNG QUAN (30 giây)

### Lời nói gợi ý
> *"Kính chào quý thầy cô trong hội đồng. Em là [Tên], đại diện nhóm thực hiện đề tài **Xây dựng mạng xã hội chia sẻ, thảo luận theo cộng đồng chủ đề – DISCUSS**.  
> Xuất phát từ thực trạng bài viết dễ bị trôi, khó tra cứu và thiếu cơ chế đánh giá uy tín trên các nhóm chat hay mạng xã hội tổng hợp, nhóm em xây dựng DISCUSS theo kiến trúc 3 lớp phân tách độc lập gồm **React 19, Spring Boot 4.1.1 (Java 21), MySQL 8.4, Redis 7, MinIO** và **WebSocket**, đóng gói hoàn chỉnh bằng Docker và triển khai tự động trên VPS Staging tại `discuss-web.duckdns.org`.  
> Sau đây em xin phép demo trực tiếp toàn bộ 12 luồng chức năng cốt lõi của hệ thống."*

---

## 2. XÁC THỰC, BẢO MẬT PHIÊN & ĐĂNG NHẬP (`UAT-01` — 1 phút)

### Thao tác trên màn hình (Cửa sổ 1)
1. Đứng tại trang `/login`: chỉ nhanh nút **Đăng ký** (có xác minh OTP 6 số lưu trên Redis TTL 5 phút, giới hạn 5 lần sai), **Quên mật khẩu**, và **Tiếp tục với Google (OAuth2)**.
2. Đăng nhập bằng tài khoản `user` / `Tt171005@`.
3. Mở nhanh **Cài đặt → Tài khoản** (`/settings/account`) chỉ danh sách **Phiên đăng nhập đa thiết bị** (có thể thu hồi phiên từ xa).

### Lời nói gợi ý
> *"Đầu tiên là phân hệ Xác thực và Quản lý phiên. Hệ thống hỗ trợ đăng ký xác minh OTP 6 số qua Redis có giới hạn tối đa 5 lần nhập sai, đăng nhập cục bộ và Google OAuth2. Khi em đăng nhập vào tài khoản `user`, Backend cấp cặp Access Token và Refresh Token lưu trong **HttpOnly Cookie** để chống đánh cắp qua XSS, kết hợp cơ chế **Refresh Token Rotation** — nếu phát hiện token cũ bị dùng lại, hệ thống tự động thu hồi toàn bộ phiên bị xâm phạm. Tại mục Cài đặt tài khoản, người dùng cũng có thể xem và đăng xuất từng thiết bị từ xa."*

---

## 3. HỒ SƠ CÁ NHÂN, QUYỀN RIÊNG TƯ, THEO DÕI & CHẶN (`UAT-02`, `UAT-08` — 1 phút)

### Thao tác trên màn hình
1. Vào **Hồ sơ cá nhân** (`/u/user`) → bấm **Chỉnh sửa hồ sơ** (`/settings/profile`) sửa nhẹ dòng Bio → bấm **Lưu**.
2. Vào **Cài đặt → Quyền riêng tư** (`/settings/privacy`) → chỉ nút bật/tắt hiển thị ngày sinh, địa chỉ, cho phép nhận tin nhắn từ người lạ và danh sách **Chặn**.
3. Vào **Cài đặt → Giao diện** (`/settings/appearance`) → bật thử chế độ **Tối (Dark Mode)** rồi chuyển lại **Sáng** (rất ăn điểm UI/UX).
4. Mở hồ sơ tài khoản `admin` → bấm nút **Theo dõi (Follow)** → bộ đếm Followers tăng ngay lập tức.

### Lời nói gợi ý
> *"Tiếp theo là Hồ sơ và Quyền riêng tư. Người dùng có thể cập nhật thông tin, ảnh đại diện/ảnh bìa được tự động resize và lưu trên MinIO. Ở phần Quyền riêng tư, người dùng kiểm soát được việc ẩn thông tin cá nhân trên hồ sơ công khai, chặn người dùng hoặc tắt nhận tin nhắn lạ. Hệ thống cũng hỗ trợ chế độ Sáng/Tối đồng bộ toàn trang và tương tác Theo dõi người dùng khác."*

---

## 4. CỘNG ĐỒNG CÔNG KHAI & CỘNG ĐỒNG RIÊNG TƯ (`UAT-03`, `UAT-04` — 1 phút 30 giây)

### Thao tác trên màn hình
1. Vào mục **Khám phá** (`/explore`) → lọc theo danh mục (ví dụ: *Programming* / *Technology*).
2. Chọn 1 **cộng đồng công khai** → bấm **Tham gia** (trở thành `MEMBER` ngay).
3. Chọn 1 **cộng đồng riêng tư** (ví dụ `goc-rieng-dev`) → bấm **Gửi yêu cầu tham gia** → giao diện hiện rõ nhãn **"Đã gửi yêu cầu – Đang chờ duyệt"** *(nhấn mạnh đây là điểm cải tiến sau Vòng 1 thực nghiệm người dùng!)*.
4. Bấm **Tạo cộng đồng** (`/communities/create`) chỉ nhanh form tạo cộng đồng công khai/riêng tư có nội quy mặc định (không cần tạo mới nếu muốn tiết kiệm thời gian, hoặc tạo nhanh 1 nhóm demo).

### Lời nói gợi ý
> *"Cốt lõi của DISCUSS là tổ chức thảo luận theo cộng đồng chủ đề. Với cộng đồng công khai, người dùng có thể tham gia hoặc rời ngay lập tức. Với cộng đồng riêng tư như `goc-rieng-dev`, người dùng gửi yêu cầu và thấy rõ trạng thái đang chờ duyệt — đây cũng chính là cải tiến giao diện nhóm em thực hiện sau vòng thực nghiệm người dùng thứ nhất. Chỉ Chủ sở hữu (Owner) hoặc Điều hành viên (Moderator) mới có quyền duyệt yêu cầu, bổ nhiệm Moderator, quản lý thành viên và xử lý báo cáo nội bộ."*

---

## 5. BÀI VIẾT MARKDOWN, MEDIA MINIO, VOTE, LƯU & THÙNG RÁC (`UAT-05` — 1 phút 30 giây)

### Thao tác trên màn hình
1. Bấm **Tạo bài viết** (`/posts/create`), chọn 1 cộng đồng đã tham gia.
2. Nhập tiêu đề + nội dung **Markdown** (ví dụ: tiêu đề `##`, in đậm `**...**`, 1 đoạn code block) → chỉ khu vực **Xem trước trực tiếp (Live Preview)** *(nhấn mạnh cải tiến Vòng 1 → Vòng 2!)*.
3. Chọn ảnh hợp lệ (< 5 MB) tải lên → bấm **Đăng bài**.
4. Tại trang chi tiết bài viết vừa đăng:
   - Bấm **Upvote** (điểm tăng +1), bấm **Lưu bài viết** (kiểm tra nhanh ở mục **Đã lưu** `/saved`).
   - Bấm **Xóa bài viết** (xóa mềm) → mở **Cài đặt → Thùng rác** (`/settings/trash`) → bấm **Khôi phục** để bài xuất hiện lại trên Feed!

### Lời nói gợi ý
> *"Ở phân hệ Bài viết, hệ thống hỗ trợ soạn thảo Markdown kèm xem trước trực tiếp và tải ảnh lên MinIO Object Storage. Khi tải tệp, Backend kiểm tra định dạng theo byte thực tế để chặn file giả mạo và tự động dọn rác trên MinIO nếu giao dịch cơ sở dữ liệu bị lỗi. Bài viết hỗ trợ đầy đủ Upvote/Downvote, Lưu bài viết, Ghim bài (với Mod/Owner), và cơ chế **Xóa mềm vào Thùng rác** cho phép tác giả khôi phục lại an toàn."*

---

## 6. BÌNH LUẬN LỒNG NHAU & HỆ THỐNG UY TÍN (`UAT-06` — 1 phút)

### Thao tác trên màn hình
1. Ngay dưới bài viết vừa khôi phục, nhập 1 **Bình luận gốc** → bấm **Gửi**.
2. Bấm **Trả lời (Reply)** vào chính bình luận đó → gửi 1 **Bình luận con lồng nhau**.
3. Bấm **Upvote** bình luận → chỉ điểm uy tín (Reputation) & hạng thành viên trên hồ sơ.

### Lời nói gợi ý
> *"Khác với nhóm chat tuyến tính dễ trôi nội dung, DISCUSS hỗ trợ cây bình luận trả lời lồng nhau theo nhánh, có giới hạn biên 10.000 ký tự và hỗ trợ đính kèm hình ảnh. Mọi lượt bình chọn hợp lệ trên bài viết và bình luận đều được hệ thống tự động tổng hợp thành điểm **Uy tín (Reputation)** và xếp hạng thành viên theo ngưỡng do Admin cấu hình."*

---

## 7. TÌM KIẾM PHÂN TRANG & BẢO MẬT NHÓM KÍN (`UAT-07` — 45 giây)

### Thao tác trên màn hình
1. Gõ 1 từ khóa phổ biến (ví dụ `java` hoặc `spring`) vào thanh tìm kiếm trên cùng → bấm Enter.
2. Chuyển nhanh qua 3 tab: **Bài viết** · **Cộng đồng** · **Người dùng** (chỉ phân trang).

### Lời nói gợi ý
> *"Về tìm kiếm, hệ thống hỗ trợ tìm đồng thời Bài viết, Cộng đồng và Người dùng có phân trang. Điểm quan trọng là tầng truy vấn luôn kiểm tra quyền truy cập để đảm bảo bài viết thuộc cộng đồng riêng tư tuyệt đối không bị lộ trong kết quả tìm kiếm của người ngoài nhóm."*

---

## 8. NHẮN TIN 1–1 & THÔNG BÁO THỜI GIAN THỰC (`UAT-09`, `UAT-10` — 1 phút 30 giây)

### Thao tác trên màn hình (Đặt Cửa sổ 1 `user` và Cửa sổ 2 `admin` cạnh nhau!)
1. Trên **Cửa sổ 1 (`user`)**: mở **Tin nhắn** (`/messages`) hoặc **FloatingChat** góc màn hình → mở hội thoại với `admin` → gửi 1 tin nhắn *"Xin chào hội đồng!"*.
2. Chỉ ngay sang **Cửa sổ 2 (`admin`)**: tin nhắn hiện lên **tức thì qua WebSocket** không cần F5!
3. Trên **Cửa sổ 2 (`admin`)**: thả 1 **biểu cảm (Reaction)** vào tin nhắn và nhắn lại → trên Cửa sổ 1 thấy ngay trạng thái **Đã đọc**, **Reaction** và tin trả lời. Thử bấm **Thu hồi tin nhắn** để thấy cả 2 bên cùng ẩn nội dung.
4. Chỉ vào **biểu tượng Chuông thông báo** trên **Cửa sổ 2 (`admin`)**: thấy ngay thông báo mới (từ lượt Follow/Bình luận lúc nãy), bấm **Đánh dấu đã đọc** → bộ đếm chưa đọc giảm ngay.

### Lời nói gợi ý
> *"Đây là điểm nổi bật về giao tiếp thời gian thực của DISCUSS. Khi tài khoản `user` gửi tin nhắn bên trái, tài khoản `admin` bên phải nhận được tức thì qua **Spring WebSocket** kèm trạng thái đã đọc, thả cảm xúc, đính kèm tối đa 4 tệp và thu hồi tin nhắn.  
> Tương tự ở góc chuông thông báo, thay vì gọi WebSocket trực tiếp dễ mất dữ liệu nếu lỗi mạng, nhóm áp dụng **Transactional Outbox Pattern**: sự kiện được lưu vào bảng `outbox_events` trong cùng giao dịch MySQL rồi tiến trình Worker chạy nền mới phân phối qua WebSocket, đảm bảo nhất quán 100% và không gửi lặp."*

---

## 9. BÁO CÁO VI PHẠM & CỔNG QUẢN TRỊ ADMIN (`UAT-11`, `UAT-12` — 1 phút 30 giây)

### Thao tác trên màn hình
1. Trên **Cửa sổ 1 (`user`)**: bấm **Báo cáo** trên 1 bài viết mẫu → chọn lý do → bấm **Gửi báo cáo** → mở nhanh `/reports` (**Báo cáo của tôi**) thấy trạng thái `PENDING`.
2. Chuyển sang **Cửa sổ 2 (`admin`)** → truy cập `/admin`:
   - **Dashboard (`/admin`):** Chỉ các thẻ thống kê tổng số người dùng, cộng đồng, bài viết, bình luận và biểu đồ.
   - **Quản lý Báo cáo (`/admin/reports`):** Mở đúng báo cáo vừa gửi → xem bằng chứng → chọn hành động xử lý + ghi chú → bấm **Xác nhận**.
   - **Quản lý Người dùng / Cộng đồng / Danh mục / Uy tín:** Lướt nhanh qua các tab cho hội đồng thấy đầy đủ chức năng khóa/mở khóa, CRUD danh mục (chặn xóa danh mục đang có cộng đồng dùng), cấu hình ngưỡng Reputation.
   - **Nhật ký hoạt động (Audit Log):** Chỉ dòng log mới nhất vừa được tự động ghi nhận đầy đủ *ai làm, làm gì, lên đối tượng nào, ghi chú gì*.

### Lời nói gợi ý
> *"Cuối cùng là luồng Báo cáo vi phạm và Cổng Quản trị. Khi người dùng báo cáo nội dung vi phạm, báo cáo lập tức đổ về hàng đợi của Admin. Tại trang `/admin` — được bảo vệ chặt bằng RBAC, tài khoản thường truy cập sẽ bị chặn 403 — Admin có thể xem thống kê tổng quan, xem bằng chứng và ra quyết định xử lý báo cáo, quản lý người dùng, cộng đồng, danh mục và ngưỡng uy tín. Mọi thao tác quản trị đều tự động lưu vết trong bảng `admin_activity_logs` để đảm bảo minh bạch kiểm toán."*

---

## 10. MINH CHỨNG KIỂM THỬ, CI/CD & THỰC NGHIỆM (1 phút — KẾT THÚC)

### Thao tác trên màn hình (Tab 3 – GitHub Actions)
1. Mở tab **GitHub Actions** chỉ vào 1 lần chạy xanh của workflow `ci-cd.yml` (đủ 6 chặng: Build → Lint & Security → Test → SonarQube → Package Docker → Deploy VPS Staging).

### Lời nói gợi ý
> *"Về chất lượng phần mềm, dự án đạt **100% tỷ lệ vượt qua trên 545 ca kiểm thử tự động** (464 Backend Unit Test bằng JUnit 5 và 81 Frontend Test bằng Vitest, tổng cộng 605 ca có phiếu minh chứng). Toàn bộ quy trình kiểm tra và triển khai được tự động hóa qua pipeline CI/CD 6 chặng trên GitHub Actions với thời gian trung bình chỉ khoảng **2 phút**.  
> Qua 2 vòng thực nghiệm với **15 người dùng mục tiêu** (gồm học sinh, sinh viên và người đi làm), sau khi cải tiến trình soạn thảo Markdown và trạng thái nhóm riêng tư, tỷ lệ hoàn thành tác vụ tăng từ **84,00% lên 97,33%** và điểm **SUS tăng từ 73,5 lên 88,0/100**, vượt toàn bộ 6 KPI đã cam kết.  
> Phần demo của nhóm em xin phép kết thúc tại đây. Em rất mong nhận được câu hỏi và góp ý từ quý thầy cô ạ!"*

---

## 11. BỘ CÂU HỎI HỘI ĐỒNG HAY HỎI & CÁCH TRẢ LỜI NHANH (Q&A)

| Câu hỏi thường gặp của Hội đồng | Cách trả lời ngắn gọn, trúng trọng tâm |
|---|---|
| **1. Tại sao dùng HttpOnly Cookie thay vì lưu JWT trong `localStorage`?** | `localStorage` dễ bị đọc bởi mã độc XSS. Lưu Access/Refresh Token trong `HttpOnly` + `SameSite` Cookie giúp JavaScript không thể đọc được token, kết hợp **Refresh Token Rotation** để phát hiện và thu hồi toàn bộ phiên ngay nếu token bị đánh cắp. |
| **2. Tại sao phải dùng Transactional Outbox cho thông báo mà không gọi WebSocket trực tiếp trong Service?** | Nếu gọi WebSocket trực tiếp, khi giao dịch DB bị rollback thì người dùng vẫn nhận thông báo ảo, hoặc khi WebSocket lỗi thì mất hẳn thông báo. Ghi vào `outbox_events` trong cùng transaction MySQL đảm bảo tính nhất quán dữ liệu và hỗ trợ Worker tự retry khi lỗi tạm thời. |
| **3. Tại sao dùng MinIO thay vì lưu ảnh trực tiếp trên ổ cứng server?** | MinIO tương thích chuẩn Amazon S3 API, tách biệt lưu trữ media khỏi container ứng dụng, dễ phân vùng quyền đọc (`profiles/*`, `communities/*`, `posts/*`) và dễ chuyển lên AWS S3 khi mở rộng mà không phải viết lại code. |
| **4. Nếu người dùng đổi đuôi file `.exe`/`.html` thành `.png` rồi upload thì sao?** | Backend không tin đuôi file hay `Content-Type` từ client mà đọc **magic bytes (định dạng thực tế)** của tệp trước khi đẩy lên MinIO; file ảnh hỏng/video sai header MP4 bị chặn ngay, còn file HTML đính kèm chat bị ép tải xuống (`attachment`) thay vì render inline để chống XSS. |
| **5. Nhóm có dùng AI không và kiểm soát thế nào?** | Có, nhóm kê khai minh bạch 100% trong **Phụ lục B (247 lượt đối chiếu từng commit trên Git)**. AI chỉ dùng để sinh khung mã, viết test mẫu và gợi ý cấu trúc; thành viên trực tiếp đọc hiểu, sửa logic phân quyền/ngoại lệ, tuyệt đối không đưa secret/`.env` vào prompt và chỉ merge khi pass ESLint + 545 test tự động. |
| **6. Hạn chế lớn nhất của hệ thống hiện tại là gì?** | Hệ thống chưa có ứng dụng di động gốc (Native App), chưa tích hợp tìm kiếm toàn văn chuyên dụng (Elasticsearch) cho dữ liệu cực lớn, pipeline chưa có kiểm thử tải tự động và vòng 2 thực nghiệm đo lại trên cùng 15 người dùng nên có thể chịu ảnh hưởng một phần từ yếu tố quen giao diện. |
