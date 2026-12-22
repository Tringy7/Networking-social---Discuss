# 5.2. GIAO DIỆN VÀ XỬ LÝ CÁC TRƯỜNG HỢP BIÊN

Hệ thống **DISCUSS** trình bày **6 màn hình chính tiêu biểu** đại diện cho 9 luồng nghiệp vụ cốt lõi (không liệt kê toàn bộ các màn hình phụ). Mỗi màn hình gồm ảnh chụp có đánh số thành phần (`[1]`, `[2]`, ...) kèm bảng mô tả xử lý tương ứng của hệ thống.

---

## 5.2.1. Màn hình Đăng nhập (`/login`)

![Giao diện đăng nhập hệ thống DISCUSS](screenshots/01-login.png)  
**Hình 5.1.** Giao diện đăng nhập hệ thống DISCUSS

**Bảng 5.2. Mô tả các thành phần trên màn hình Đăng nhập**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Ô nhập Tên đăng nhập và Mật khẩu | Tiếp nhận thông tin tài khoản người dùng nhập vào; hỗ trợ biểu tượng ẩn/hiện mật khẩu và kiểm tra rỗng/định dạng trước khi gửi yêu cầu xác thực. |
| 2 | Liên kết "Quên mật khẩu?" | Điều hướng người dùng sang luồng khôi phục mật khẩu (gửi mã OTP 6 số có TTL 5 phút qua email đã đăng ký). |
| 3 | Nút "Đăng nhập" | Gửi yêu cầu xác thực lên Backend (`POST /api/auth/login`). Nếu hợp lệ, hệ thống khởi tạo phiên, cấp JWT qua `HttpOnly` Cookie và chuyển hướng vào trang chủ; nếu sai hoặc tài khoản bị khóa, hiển thị thông báo lỗi tiếng Việt (`errorTranslation.js`). |
| 4 | Nút đăng nhập bằng Google | Cho phép đăng nhập nhanh qua Google OAuth 2.0 (`GoogleSignInButton.tsx`). Hệ thống xác minh ID Token mà không lưu mật khẩu Google; nếu thiếu cấu hình `VITE_GOOGLE_CLIENT_ID`, nút tự chuyển trạng thái `unavailable` tránh lỗi trắng trang. |
| 5 | Liên kết "Đăng ký" | Điều hướng người dùng chưa có tài khoản sang giao diện đăng ký và xác minh email OTP. |

---

## 5.2.2. Màn hình Hồ sơ người dùng và Quyền riêng tư (`/profile`)

![Giao diện hồ sơ người dùng và tương tác theo dõi](screenshots/02-profile.png)  
**Hình 5.2.** Giao diện hồ sơ người dùng và tương tác theo dõi

**Bảng 5.3. Mô tả các thành phần trên màn hình Hồ sơ người dùng**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Ảnh bìa, ảnh đại diện và thông tin cá nhân | Hiển thị thông tin hồ sơ từ `user_profiles` và ảnh tải từ MinIO (`profiles/*`); các trường riêng tư (ngày sinh, địa chỉ, email...) tự động bị lọc ẩn theo cấu hình `user_privacy_settings` khi người khác xem. |
| 2 | Điểm uy tín (*Reputation*) và huy hiệu (*Badge*) | Hiển thị tổng điểm uy tín tích lũy từ các lượt bình chọn hợp lệ và cấp độ tương ứng theo `reputation_settings`. |
| 3 | Nút "Theo dõi / Bỏ theo dõi" (`Follow`) | Gửi yêu cầu `POST`/`DELETE /users/{userId}/follow`, cập nhật bảng `user_follows` và đồng bộ lại số lượng người theo dõi ngay trên giao diện. |
| 4 | Nút "Chỉnh sửa hồ sơ" / "Cài đặt riêng tư" | Chỉ hiển thị khi người xem là chủ tài khoản; cho phép cập nhật thông tin, ảnh đại diện/ảnh bìa và cờ hiển thị riêng tư (`PATCH /users/me/settings/privacy`). Backend chặn mọi yêu cầu sửa trái phép bằng mã `403 Forbidden`. |
| 5 | Các tab Bài viết / Bình luận / Đã lưu | Tải danh sách nội dung có phân trang của người dùng; hiển thị trạng thái rỗng (*empty state*) khi chưa có dữ liệu. |

---

## 5.2.3. Màn hình Cộng đồng và Duyệt thành viên (`/communities/:slug`)

![Giao diện không gian cộng đồng và quản lý thành viên](screenshots/03-community.png)  
**Hình 5.3.** Giao diện không gian cộng đồng và quản lý thành viên

**Bảng 5.4. Mô tả các thành phần trên màn hình Cộng đồng**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Ảnh bìa, tên cộng đồng và chế độ hiển thị | Hiển thị thông tin từ `communities`, `community_info` và ảnh MinIO (`communities/*`); phân biệt rõ cộng đồng `PUBLIC` và `PRIVATE`. |
| 2 | Nút "Tham gia / Gửi yêu cầu / Rời nhóm" | Với nhóm công khai, cập nhật ngay trạng thái thành viên; với nhóm riêng tư, tạo bản ghi `PENDING` trong `community_join_requests`. |
| 3 | Khu vực duyệt yêu cầu & quản lý thành viên | Chỉ hiển thị với vai trò `Owner` hoặc `Moderator`; cho phép phê duyệt/từ chối yêu cầu tham gia, gán vai trò hoặc cấm thành viên vi phạm (`ban_history`) và đẩy thông báo WebSocket cho người dùng. |
| 4 | Khung nội quy và thông tin cộng đồng | Hiển thị quy định thảo luận, danh mục chủ đề và số lượng thành viên hiện tại. |
| 5 | Danh sách bài viết trong cộng đồng | Hiển thị bài viết đã ghim (`is_pinned`) lên đầu, tiếp theo là danh sách bài viết phân trang; ẩn nội dung với người chưa là thành viên đối với nhóm `PRIVATE`. |

---

## 5.2.4. Màn hình Bảng tin và Chi tiết bài viết (`/` hoặc `/posts/:id`)

![Giao diện bảng tin và thảo luận chi tiết bài viết](screenshots/04-home-feed.png)  
**Hình 5.4.** Giao diện bảng tin và thảo luận chi tiết bài viết

**Bảng 5.5. Mô tả các thành phần trên màn hình Bảng tin và Bài viết**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Thanh lọc tab bảng tin & tìm kiếm | Cho phép chuyển đổi chế độ xem bảng tin và tìm kiếm bài viết/cộng đồng có phân trang; hiển thị khung trạng thái rỗng (*empty state*) khi không có kết quả khớp. |
| 2 | Nút "Tạo bài viết" (Markdown + Media) | Mở trình soạn thảo hỗ trợ Markdown (`react-markdown`, `remark-gfm`, `rehype-highlight`) và tải ảnh lên MinIO (`posts/*`); kiểm tra định dạng (`JPEG/PNG/WebP`) và giới hạn dung lượng trước khi lưu. |
| 3 | Khu vực nội dung bài viết và hình ảnh | Kết xuất nội dung Markdown an toàn, hiển thị ảnh đính kèm và trạng thái ghim/lưu bài viết. |
| 4 | Cụm tương tác Bình chọn (*Vote*), Lưu bài & Báo cáo | Gửi yêu cầu Upvote/Downvote (cập nhật `post_votes` và tính lại điểm uy tín), lưu bài (`post_saves`) hoặc mở biểu mẫu báo cáo vi phạm (`post_reports`). |
| 5 | Khu vực bình luận phân cấp | Tải cây bình luận lồng nhau theo `parent_comment_id`, hỗ trợ trả lời, đính kèm ảnh (`comment_attachments`), bình chọn bình luận và xóa mềm (*Soft Delete*). |

---

## 5.2.5. Màn hình Nhắn tin thời gian thực và Thông báo (`/messages`)

![Giao diện nhắn tin 1–1 thời gian thực và trung tâm thông báo](screenshots/05-messages.png)  
**Hình 5.5.** Giao diện nhắn tin 1–1 thời gian thực và trung tâm thông báo

**Bảng 5.6. Mô tả các thành phần trên màn hình Nhắn tin và Thông báo**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Danh sách hội thoại 1–1 & yêu cầu chat | Hiển thị các cuộc trò chuyện (`chat_conversations`) và yêu cầu nhắn tin chờ duyệt (`chat_requests`), hỗ trợ ghim, tắt thông báo hoặc ẩn hội thoại. |
| 2 | Khung hiển thị lịch sử tin nhắn realtime | Đồng bộ tin nhắn tức thời qua Spring WebSocket (`useChatStore`), hiển thị trạng thái đã đọc (`read_through`), biểu cảm (`chat_reactions`), trích dẫn trả lời và tin nhắn đã thu hồi (`recalled_at`). |
| 3 | Khung soạn tin nhắn & đính kèm tệp | Gửi tin nhắn kèm mã `client_id` (UUID) chống trùng lặp và tệp đính kèm (`chat_attachments`); tự động chặn gửi nếu tồn tại bản ghi chặn trong `chat_blocks`. |
| 4 | Biểu tượng chuông Thông báo trên thanh điều hướng | Hiển thị bộ đếm chưa đọc và danh sách thông báo nhận bất đồng bộ từ `Transactional Outbox` qua WebSocket (`useNotificationStore`), cho phép đánh dấu đã đọc hoặc xóa. |
| 5 | Cảnh báo trạng thái mạng / mất kết nối | Hiển thị thông báo toast (`sonner`) khi mất kết nối mạng hoặc WebSocket và tự động đồng bộ lại tin nhắn mới khi kết nối phục hồi. |

---

## 5.2.6. Màn hình Quản trị hệ thống và Kiểm duyệt (`/admin`)

![Giao diện bảng điều khiển quản trị và xử lý báo cáo vi phạm](screenshots/06-admin.png)  
**Hình 5.6.** Giao diện bảng điều khiển quản trị và xử lý báo cáo vi phạm

**Bảng 5.7. Mô tả các thành phần trên màn hình Quản trị hệ thống**

| Số | Thành phần | Xử lý của hệ thống |
| :---: | :--- | :--- |
| 1 | Thanh điều hướng phân hệ quản trị | Chuyển đổi giữa các mục: Tổng quan, Người dùng, Cộng đồng, Bài viết, Danh mục, Cấu hình uy tín, Báo cáo vi phạm và Nhật ký hoạt động; chỉ tài khoản `ROLE_ADMIN` mới truy cập được (bảo vệ 2 lớp FE + Spring Security). |
| 2 | Biểu đồ thống kê hệ thống (`AdminDashboardCharts`) | Tổng hợp trực quan số liệu người dùng, bài viết, cộng đồng và xu hướng hoạt động theo thời gian. |
| 3 | Bảng danh sách đối tượng / báo cáo vi phạm | Hiển thị dữ liệu quản trị có tìm kiếm, lọc theo vai trò/trạng thái và phân trang. |
| 4 | Cụm nút thao tác kiểm duyệt (Khóa / Duyệt / Gỡ) | Thực thi quyết định xử lý báo cáo (`post_reports`, `comment_reports`, `community_reports`, `chat_message_reports`), lưu ghi chú quyết định (`resolution_note`) và cập nhật trạng thái nội dung tương ứng. |
| 5 | Nhật ký hoạt động quản trị (`AdminActivityLog`) | Tự động ghi nhận mọi thao tác nhạy cảm của Admin (người thực hiện, hành động, đối tượng, thời điểm) phục vụ kiểm toán và truy vết. |

---

## 5.2.7. Tổng hợp cơ chế kiểm soát và xử lý trường hợp biên

**Bảng 5.8. Tổng hợp cơ chế kiểm tra dữ liệu, phân quyền, ghi log và xử lý trạng thái biên**

| Tiêu chí xử lý | Cơ chế triển khai thực tế trên hệ thống DISCUSS |
| :--- | :--- |
| **Kiểm tra dữ liệu (Validation)** | Frontend kiểm tra trường bắt buộc, định dạng email/mật khẩu trước khi gửi; Backend áp dụng Bean Validation trên DTO và kiểm tra định dạng ảnh (`JPEG`, `PNG`, `WebP`, ≤ 5 MB) tại `MediaErrorCode`. |
| **Phân quyền (RBAC)** | Bảo vệ 2 lớp: Frontend ẩn nút và chặn truy cập route `/admin` theo vai trò; Backend xác thực JWT & vai trò (`USER`, `OWNER`/`MODERATOR`, `ADMIN`) tại Spring Security, trả về `401`/`403` khi trái phép. |
| **Ghi log (Logging & Audit)** | Ngoại lệ được xử lý tập trung tại `GlobalExceptionHandler` để ghi log server và trả mã lỗi chuẩn; mọi thao tác quản trị (khóa tài khoản, xử lý báo cáo) được lưu vào `admin_activity_logs`. |
| **Dữ liệu rỗng (Empty state)** | Khi bảng tin chưa có bài, cộng đồng trống, hộp thư rỗng hoặc tìm kiếm không có kết quả, giao diện hiển thị khung trạng thái rỗng kèm gợi ý thao tác thay vì trắng trang. |
| **Mất mạng / Hết thời gian chờ (Timeout)** | HTTP client bắt lỗi mạng/timeout và hiển thị thông báo toast (`sonner`) tiếng Việt qua `errorTranslation.js`; WebSocket chat báo trạng thái mất kết nối và tự đồng bộ lại tin nhắn khi kết nối phục hồi. |
