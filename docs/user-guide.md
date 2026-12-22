# Hướng dẫn Sử dụng Hệ thống DISCUSS

Tài liệu này hướng dẫn người dùng và quản trị viên cách thao tác các chức năng chính trên nền tảng mạng xã hội thảo luận theo cộng đồng chủ đề **DISCUSS** (môi trường Staging: https://discuss-web.duckdns.org/).

> **Tài liệu liên quan:** [Trang chủ dự án (README)](../README.md) · [Hướng dẫn cài đặt & triển khai (Self-Hosting)](self-hosting.md) · [Đặc tả luồng nghiệp vụ chính](dac-ta-chuc-nang-luong-chinh.md) · [Kiến trúc hệ thống](backend/architecture/SYSTEM_ARCHITECTURE.md)

---

## Tài khoản dùng thử (Staging / Local)

| Vai trò | Tên đăng nhập | Mật khẩu | Phạm vi kiểm tra |
| --- | --- | --- | --- |
| **Thành viên (User)** | `user` | `Tt171005@` | Đăng bài Markdown, bình luận, vote, theo dõi, nhắn tin 1–1, tạo/tham gia cộng đồng, báo cáo vi phạm |
| **Quản trị viên (Admin)** | `admin` | `Tt171005@` | Toàn quyền hệ thống tại `/admin`: Dashboard, quản lý User/Cộng đồng/Bài viết/Danh mục/Báo cáo & Audit Log |

*(Ngoài ra có thể tự đăng ký tài khoản mới kèm xác minh OTP qua email hoặc đăng nhập bằng Google.)*

---

## 1. Đăng ký, Đăng nhập và Quản lý phiên

- **Đăng ký tài khoản:** Truy cập `/register`, điền tên đăng nhập, tên hiển thị, email và mật khẩu → nhập mã **OTP 6 số** gửi về email để kích hoạt tài khoản.
- **Đăng nhập:** Truy cập `/login`, đăng nhập bằng tài khoản cục bộ hoặc chọn **Tiếp tục với Google**.
- **Khôi phục mật khẩu:** Chọn **Quên mật khẩu**, xác minh mã OTP qua email và đặt mật khẩu mới.
- **Quản lý phiên & đổi mật khẩu:** Vào **Cài đặt → Tài khoản** để xem danh sách thiết bị đang đăng nhập, thu hồi phiên từ xa hoặc đổi mật khẩu.

## 2. Hồ sơ cá nhân, Theo dõi và Quyền riêng tư

- **Cập nhật hồ sơ:** Vào **Cài đặt → Chỉnh sửa hồ sơ** để thay đổi tên hiển thị, tiểu sử, ảnh đại diện và ảnh bìa.
- **Quyền riêng tư & Chặn:** Vào **Cài đặt → Quyền riêng tư** để ẩn/hiện thông tin cá nhân công khai, bật/tắt nhận tin nhắn từ người lạ và quản lý danh sách người dùng bị chặn.
- **Theo dõi (Follow):** Mở trang hồ sơ người dùng khác và nhấn **Theo dõi / Bỏ theo dõi** để cập nhật hoạt động của họ.
- **Giao diện:** Vào **Cài đặt → Giao diện** để chuyển đổi giữa chế độ **Sáng / Tối / Theo hệ thống**.

## 3. Khám phá và Quản lý Cộng đồng

- **Khám phá & Tìm kiếm:** Vào mục **Khám phá** hoặc dùng thanh tìm kiếm trên cùng để tìm cộng đồng, bài viết, người dùng theo từ khóa và danh mục.
- **Tham gia cộng đồng:** Nhấn **Tham gia** đối với cộng đồng công khai, hoặc **Gửi yêu cầu tham gia** đối với cộng đồng riêng tư (chờ Owner/Moderator phê duyệt).
- **Tạo và Quản lý cộng đồng (Owner / Moderator):**
  - Nhấn **Tạo cộng đồng** để lập không gian thảo luận mới (công khai hoặc riêng tư) kèm nội quy.
  - Tại trang quản lý cộng đồng: duyệt/từ chối yêu cầu tham gia nhóm riêng tư, bổ nhiệm/bãi nhiệm Moderator, loại thành viên vi phạm, chuyển quyền Owner và xử lý hàng đợi báo cáo nội bộ.

## 4. Bài viết Markdown, Bình luận và Uy tín

- **Đăng bài viết:** Nhấn **Tạo bài viết**, chọn cộng đồng, nhập tiêu đề, soạn nội dung **Markdown** (hỗ trợ thanh công cụ nhanh và xem trước trực tiếp) kèm ảnh/video (JPEG/PNG/WebP, ≤ 5 MB).
- **Tương tác bài viết:** Bình chọn lên/xuống (**Upvote / Downvote**), **Lưu bài viết** (xem lại tại mục **Đã lưu**), ghim bài viết (Owner/Mod).
- **Xóa mềm & Thùng rác:** Tác giả có thể xóa mềm bài viết và khôi phục lại tại **Cài đặt → Thùng rác**.
- **Bình luận phân cấp & Uy tín (Reputation):** Viết bình luận gốc hoặc trả lời lồng nhau theo nhánh, đính kèm ảnh/video và bình chọn bình luận. Điểm uy tín và hạng thành viên được hệ thống tự động cập nhật theo các lượt bình chọn hợp lệ.

## 5. Nhắn tin 1–1 và Thông báo thời gian thực

- **Nhắn tin 1–1:** Mở mục **Tin nhắn** hoặc cửa sổ chat nổi góc màn hình để trò chuyện trực tiếp, đính kèm tối đa 4 tệp/tin nhắn, xem trạng thái đã đọc, thả biểu cảm (reaction), trả lời, sửa hoặc thu hồi tin nhắn.
- **Thông báo thời gian thực:** Nhấn biểu tượng **Chuông thông báo** để xem thông báo mới tức thời (bình luận, theo dõi, duyệt nhóm, kết quả báo cáo), đánh dấu đã đọc 1 hoặc tất cả, xóa thông báo đã đọc và tùy chỉnh nhận thông báo theo từng cộng đồng tại **Cài đặt → Thông báo**.

## 6. Báo cáo vi phạm và Quản trị hệ thống (Admin)

- **Gửi báo cáo:** Nhấn biểu tượng **Báo cáo** trên bài viết, bình luận, cộng đồng hoặc tin nhắn vi phạm, chọn lý do và theo dõi trạng thái xử lý tại **Báo cáo của tôi** (`/reports`).
- **Cổng Quản trị (`/admin` – chỉ dành cho Admin):**
  - **Dashboard:** Xem tổng quan số liệu người dùng, cộng đồng, bài viết, bình luận.
  - **Quản lý nội dung & tài khoản:** Tìm kiếm, lọc, khóa/mở khóa người dùng và cộng đồng; xóa/khôi phục bài viết; quản lý danh mục chủ đề và cấu hình ngưỡng hạng Uy tín.
  - **Xử lý báo cáo & Nhật ký hoạt động:** Xem bằng chứng vi phạm, ra quyết định xử lý và tra cứu **Nhật ký hoạt động (Audit Log)** lưu vết mọi thao tác quản trị.
