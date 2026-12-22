# KỊCH BẢN QUAY VIDEO DEMO DỰ ÁN DISCUSS (TỪNG CẢNH + LỜI ĐỌC THOẠI)

> **Thời lượng mục tiêu:** 8 – 10 phút  
> **Độ phân giải quay:** 1920×1080 (Full HD), zoom trình duyệt `100%` hoặc `110%`  
> **Mẹo quay mượt:** Đặt file này trên điện thoại hoặc màn hình phụ; mỗi cảnh nghỉ 1–2 giây trước khi nói để dễ cắt ghép nếu đọc vấp.  
> **Chuẩn bị 2 cửa sổ Chrome trước khi bấm Record:**
> - **Cửa sổ Trái (Chrome thường):** mở sẵn `https://discuss-web.duckdns.org/login`
> - **Cửa sổ Phải (Chrome Ẩn danh):** đã đăng nhập sẵn `admin` / `Tt171005@` (thu nhỏ xuống thanh taskbar, tới Cảnh 8 mới bật song song)
> - **Desktop:** chuẩn bị sẵn 1 ảnh `.png`/`.jpg` rõ đẹp (< 5 MB) để tải lên bài viết.

---

## CẢNH 1 (00:00 – 00:35) | Giới thiệu mở đầu

- **Màn hình:** Đứng tại trang `/login` của `https://discuss-web.duckdns.org/` (nhìn thấy logo DISCUSS và URL trên thanh địa chỉ).
- **Lời đọc:**
  > *"Xin chào quý thầy cô và các bạn. Em là [Tên], đại diện nhóm thực hiện đề tài **Xây dựng mạng xã hội chia sẻ, thảo luận theo cộng đồng chủ đề – DISCUSS**.  
  > Hệ thống được xây dựng bằng React 19, Spring Boot 4.1.1, MySQL, Redis, MinIO và WebSocket, đã triển khai hoàn chỉnh trên máy chủ VPS tại địa chỉ `discuss-web.duckdns.org`.  
  > Trong video này, em sẽ demo lần lượt toàn bộ các chức năng chính của hệ thống từ góc độ người dùng đến quản trị viên."*

---

## CẢNH 2 (00:35 – 01:30) | Đăng ký OTP, Đăng nhập & Quản lý phiên (`UAT-01`)

- **Bước 1:** Rê chuột qua link **Đăng ký** → bấm vào `/register` 2 giây cho thấy form đăng ký (username, email, mật khẩu) rồi quay lại `/login`.
- **Bước 2:** Chỉ chuột vào nút **Quên mật khẩu** và nút **Tiếp tục với Google**.
- **Bước 3:** Gõ `user` và `Tt171005@` → bấm **Đăng nhập**.
- **Bước 4:** Khi vào trang chủ, bấm vào Avatar góc phải → chọn **Cài đặt** → **Tài khoản** → chỉ vào danh sách **Phiên đăng nhập (thiết bị)**.
- **Lời đọc:**
  > *"Đầu tiên là chức năng Xác thực và Quản lý phiên. Ở màn hình đăng ký, hệ thống hỗ trợ xác minh email bằng mã OTP 6 số lưu trên Redis có thời hạn 5 phút và giới hạn tối đa 5 lần nhập sai. Ngoài ra còn hỗ trợ Quên mật khẩu và Đăng nhập bằng Google OAuth2.  
  > Bây giờ em sẽ đăng nhập bằng tài khoản thành viên `user`. Hệ thống cấp Access Token và Refresh Token lưu trong **HttpOnly Cookie** kết hợp xoay vòng token để chống đánh cắp phiên.  
  > Trong mục Cài đặt tài khoản, người dùng có thể đổi mật khẩu, xem danh sách các thiết bị đang đăng nhập và thu hồi phiên từ xa bất cứ lúc nào."*

---

## CẢNH 3 (01:30 – 02:20) | Hồ sơ cá nhân, Quyền riêng tư, Giao diện & Theo dõi (`UAT-02`, `UAT-08`)

- **Bước 1:** Bấm **Chỉnh sửa hồ sơ** → sửa nhẹ dòng Tiểu sử (Bio) → bấm **Lưu** (cho thấy thông báo lưu thành công).
- **Bước 2:** Bấm **Quyền riêng tư** → gạt thử 1 nút ẩn/hiện thông tin cá nhân → chỉ khu vực quản lý **Chặn người dùng**.
- **Bước 3:** Bấm **Giao diện** → chuyển sang chế độ **Tối (Dark Mode)** 2 giây rồi chuyển lại **Sáng (Light Mode)**.
- **Bước 4:** Mở thanh tìm kiếm hoặc bấm vào 1 bài viết của `admin` → vào trang hồ sơ `admin` → bấm **Theo dõi (Follow)**.
- **Lời đọc:**
  > *"Tiếp theo là phần Hồ sơ cá nhân và Quyền riêng tư. Người dùng có thể cập nhật tiểu sử, ảnh đại diện và ảnh bìa — ảnh tải lên sẽ được tự động resize và lưu trên MinIO.  
  > Tại mục Quyền riêng tư, người dùng chủ động ẩn ngày sinh, địa chỉ trên hồ sơ công khai hoặc chặn tương tác từ người khác. Hệ thống cũng hỗ trợ chuyển đổi mượt mà giữa giao diện Sáng và Tối.  
  > Khi xem hồ sơ của người dùng khác, em có thể bấm Theo dõi để kết nối và nhận cập nhật từ họ."*

---

## CẢNH 4 (02:20 – 03:20) | Cộng đồng công khai & Cộng đồng riêng tư (`UAT-03`, `UAT-04`)

- **Bước 1:** Bấm vào mục **Khám phá** trên thanh điều hướng → bấm lọc theo 1 danh mục (ví dụ *Programming*).
- **Bước 2:** Bấm vào 1 **cộng đồng công khai** → bấm **Tham gia** (thấy trạng thái đổi thành Đã tham gia).
- **Bước 3:** Quay lại **Khám phá** → bấm vào **cộng đồng riêng tư** (`goc-rieng-dev`) → bấm **Gửi yêu cầu tham gia** → dừng 2 giây ở dòng trạng thái **"Đang chờ duyệt"**.
- **Bước 4:** Bấm nhanh nút **Tạo cộng đồng** để show form tạo cộng đồng công khai/riêng tư kèm nội quy, rồi quay ra.
- **Lời đọc:**
  > *"Điểm cốt lõi của DISCUSS là thảo luận theo cộng đồng chủ đề. Tại trang Khám phá, người dùng có thể lọc cộng đồng theo danh mục.  
  > Với cộng đồng công khai, chỉ cần bấm Tham gia là trở thành thành viên ngay. Còn với cộng đồng riêng tư như `goc-rieng-dev`, người dùng cần gửi yêu cầu và chờ Chủ sở hữu hoặc Điều hành viên phê duyệt — giao diện hiển thị rõ trạng thái đang chờ duyệt để người dùng dễ theo dõi. Ngoài ra, bất kỳ thành viên nào cũng có thể tự tạo cộng đồng mới kèm nội quy riêng."*

---

## CẢNH 5 (03:20 – 04:30) | Đăng bài Markdown, Ảnh MinIO, Vote, Lưu & Thùng rác (`UAT-05`)

- **Bước 1:** Bấm nút **Tạo bài viết** → chọn 1 cộng đồng đã tham gia.
- **Bước 2:** Gõ tiêu đề: `Demo bài viết Markdown trên DISCUSS`.
- **Bước 3:** Gõ nhanh nội dung Markdown (có `## Giới thiệu`, `**in đậm**`, gạch đầu dòng) → rê chuột qua khung **Xem trước trực tiếp**.
- **Bước 4:** Bấm chọn ảnh từ Desktop tải lên → bấm **Đăng bài**.
- **Bước 5:** Trên trang chi tiết bài viết vừa đăng:
  - Bấm **Upvote** → bấm **Lưu bài viết**.
  - Bấm menu `...` → chọn **Xóa bài viết** (xóa mềm).
  - Mở **Cài đặt → Thùng rác** → thấy bài vừa xóa → bấm **Khôi phục** → mở lại bài viết.
- **Lời đọc:**
  > *"Tiếp theo em sẽ demo chức năng đăng bài viết. Trình soạn thảo hỗ trợ chuẩn **Markdown** kèm khung xem trước trực tiếp, giúp trình bày nội dung kỹ thuật và học thuật rõ ràng.  
  > Khi tải ảnh lên, Backend kiểm tra định dạng thực tế theo byte để chặn tệp giả mạo rồi lưu trữ phân vùng trên MinIO.  
  > Sau khi đăng, người dùng có thể Upvote, Lưu bài viết để xem lại sau, hoặc Xóa mềm bài viết vào Thùng rác. Trong mục Thùng rác, tác giả hoàn toàn có thể khôi phục lại bài viết đã xóa chỉ bằng một cú nhấp chuột."*

---

## CẢNH 6 (04:30 – 05:15) | Bình luận lồng nhau & Hệ thống Uy tín (`UAT-06`)

- **Bước 1:** Kéo xuống phần bình luận của bài viết vừa khôi phục → gõ *"Đây là bình luận gốc demo"* → bấm **Gửi**.
- **Bước 2:** Bấm **Trả lời** dưới bình luận đó → gõ *"Đây là phản hồi lồng nhau"* → bấm **Gửi**.
- **Bước 3:** Bấm **Upvote** bình luận → chỉ vào điểm bình chọn tăng lên.
- **Lời đọc:**
  > *"Ở phần thảo luận, DISCUSS hỗ trợ bình luận phân cấp trả lời lồng nhau theo từng nhánh, giúp theo dõi mạch trao đổi rất rõ ràng mà không bị trôi như nhóm chat thông thường. Các lượt bình chọn trên bài viết và bình luận sẽ được hệ thống tự động cộng vào điểm **Uy tín (Reputation)** và xếp hạng thành viên."*

---

## CẢNH 7 (05:15 – 05:50) | Tìm kiếm phân trang (`UAT-07`)

- **Bước 1:** Bấm vào thanh tìm kiếm trên cùng → gõ `java` → nhấn `Enter`.
- **Bước 2:** Bấm lần lượt 3 tab: **Bài viết** → **Cộng đồng** → **Người dùng** (cuộn nhẹ xuống dưới cho thấy phân trang).
- **Lời đọc:**
  > *"Về khả năng tra cứu, thanh tìm kiếm cho phép tìm nhanh đồng thời Bài viết, Cộng đồng và Người dùng có phân trang. Đặc biệt, tầng truy vấn luôn kiểm tra quyền thành viên để đảm bảo nội dung của các cộng đồng riêng tư không bao giờ bị lộ ra ngoài."*

---

## CẢNH 8 (05:50 – 07:05) | Nhắn tin 1–1 & Thông báo Realtime — 2 Cửa sổ song song (`UAT-09`, `UAT-10`)

- **Bước 1:** Mở **Cửa sổ Phải (`admin`)** đặt cạnh **Cửa sổ Trái (`user`)** (chia đôi màn hình 50/50).
- **Bước 2:** Trên **Cửa sổ Trái (`user`)**: mở mục **Tin nhắn** → chọn hội thoại với `admin` → gõ *"Xin chào, đây là tin nhắn realtime!"* → nhấn `Enter`.
- **Bước 3:** Dừng 2 giây chỉ chuột sang **Cửa sổ Phải (`admin`)** cho thấy tin nhắn bật lên **ngay lập tức không cần tải lại trang**.
- **Bước 4:** Trên **Cửa sổ Phải (`admin`)**: thả 1 **Reaction (biểu cảm)** vào tin nhắn, nhắn lại *"Đã nhận được tin nhắn!"*, rồi bấm **Thu hồi** 1 tin nhắn để thấy cả 2 bên cùng cập nhật tức thì.
- **Bước 5:** Trên **Cửa sổ Phải (`admin`)**: bấm vào biểu tượng **Chuông thông báo** → chỉ danh sách thông báo mới vừa tới → bấm **Đánh dấu đã đọc**.
- **Lời đọc:**
  > *"Bây giờ em sẽ đặt song song hai cửa sổ: bên trái là tài khoản `user`, bên phải là tài khoản `admin` để demo tính năng thời gian thực.  
  > Khi `user` gửi tin nhắn bên trái, phía `admin` bên phải nhận được tức thì qua **Spring WebSocket**. Hai bên có thể thả biểu cảm, xem trạng thái đã đọc, đính kèm tối đa 4 tệp và thu hồi tin nhắn theo thời gian thực.  
  > Tương tự ở góc Chuông thông báo, mọi sự kiện tương tác đều đi qua cơ chế **Transactional Outbox** kết hợp WebSocket, giúp thông báo hiển thị ngay lập tức và đảm bảo không bị mất hay gửi lặp."*

---

## CẢNH 9 (07:05 – 08:25) | Báo cáo vi phạm & Cổng Quản trị Admin (`UAT-11`, `UAT-12`)

- **Bước 1:** Trên **Cửa sổ Trái (`user`)**: mở 1 bài viết → bấm **Báo cáo** → chọn lý do → bấm **Gửi báo cáo** → mở nhanh `/reports` (**Báo cáo của tôi**) cho thấy trạng thái `PENDING`.
- **Bước 2:** Phóng to **Cửa sổ Phải (`admin`)** → truy cập `/admin`:
  - Dừng 3 giây ở **Admin Dashboard** (chỉ các thẻ số liệu tổng quan & biểu đồ).
  - Bấm **Quản lý Báo cáo** → mở đúng báo cáo vừa gửi → chọn hành động xử lý + ghi chú → bấm **Xác nhận**.
  - Bấm lướt nhanh qua các mục: **Người dùng** (tìm kiếm, khóa/mở khóa), **Cộng đồng**, **Bài viết**, **Danh mục**, **Cấu hình Uy tín**.
  - Cuối cùng bấm **Nhật ký hoạt động (Audit Log)** → chỉ dòng log mới nhất vừa ghi nhận hành động xử lý báo cáo.
- **Lời đọc:**
  > *"Cuối cùng là luồng Báo cáo vi phạm và Cổng Quản trị hệ thống. Khi người dùng gửi báo cáo vi phạm, họ có thể theo dõi trạng thái xử lý trong mục Báo cáo của tôi.  
  > Chuyển sang giao diện Quản trị `/admin` — chỉ tài khoản có vai trò Admin mới truy cập được — hệ thống hiển thị Dashboard thống kê tổng quan, hàng đợi xử lý báo cáo vi phạm, quản lý người dùng, cộng đồng, bài viết, danh mục và cấu hình ngưỡng uy tín.  
  > Đặc biệt, mọi thao tác kiểm duyệt quan trọng đều được tự động lưu vết đầy đủ trong **Nhật ký hoạt động (Audit Log)** để đảm bảo minh bạch."*

---

## CẢNH 10 (08:25 – 09:00) | Chốt video (CI/CD, Kiểm thử & Cảm ơn)

- **Màn hình:** Mở tab **GitHub Actions** (`https://github.com/Tringy7/Networking-social---Discuss/actions`) hiển thị 1 lần chạy xanh đủ 6 chặng của `ci-cd.yml`.
- **Lời đọc:**
  > *"Bên cạnh các chức năng trên, toàn bộ dự án đã được kiểm thử tự động đạt 100% với 545 ca kiểm thử Backend và Frontend, tích hợp pipeline CI/CD 6 chặng trên GitHub Actions tự động đóng gói Docker và triển khai lên VPS Staging trong khoảng 2 phút. Qua 2 vòng thực nghiệm với 15 người dùng thực tế, hệ thống đạt tỷ lệ hoàn thành tác vụ 97,33% và điểm SUS 88/100.  
  > Video demo hệ thống DISCUSS xin phép kết thúc tại đây. Em xin chân thành cảm ơn quý thầy cô và các bạn đã theo dõi!"*
