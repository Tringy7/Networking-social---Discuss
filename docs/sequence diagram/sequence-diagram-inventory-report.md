# Báo cáo kiểm kê Sequence Diagram của DISCUSS

## 1. Mục đích và phạm vi

Báo cáo này liệt kê các sequence diagram (SD) cần có để mô tả những luồng nghiệp vụ chính của DISCUSS, chia theo module và giải thích ngắn chức năng của từng luồng. Đây là tài liệu kiểm kê, không chứa mã PlantUML và không yêu cầu thay đổi mã ứng dụng.

Danh mục trong tài liệu [DISCUSS System Sequence Diagrams](../tutorial/DISCUSS_System_Sequence_Diagrams_EN.md) có 43 mục luồng được ghi là đã triển khai và 1 mục chỉ ở mức thiết kế. Danh mục đó ghi đã đối chiếu mã nguồn tại commit `a666fe6a`; vì vậy baseline không phải kết quả kiểm thử lại từng luồng ở commit hiện tại.

Tài liệu PlantUML [Authentication and Sessions](./01-authentication-and-sessions.md) hiện có 14 SD AUTH. Các sơ đồ này phân tách chi tiết hơn các nhóm AUTH của baseline; số sơ đồ tăng không có nghĩa là bổ sung tính năng. Theo cách đếm sơ đồ, danh mục cần **52 SD mô tả hành vi đã triển khai** và **1 SD thiết kế tùy chọn**.

## 2. Cách phân loại

- **Vòng đời (lifecycle):** tạo, xác minh, cập nhật hoặc kết thúc một tài khoản, phiên hay tài nguyên.
- **Đọc/truy vấn (read):** lấy danh sách, chi tiết, feed, hồ sơ hoặc trạng thái.
- **Ghi/thay đổi (mutation):** tạo, sửa, xóa, vote, tham gia hoặc thay đổi cài đặt.
- **Realtime/bất đồng bộ (realtime/async):** sự kiện được xử lý qua worker, Outbox hoặc WebSocket thay vì chỉ theo một HTTP request/response.
- **Quản trị/kiểm duyệt (administration/moderation):** thao tác đặc quyền, kiểm duyệt, xử lý báo cáo hoặc quản lý hệ thống.
- **Thiết kế tương lai (design):** luồng chưa được xác nhận là đã triển khai; không tính vào tổng luồng hiện hành.

## 3. Tổng số theo module

| Module | SD mô tả hành vi đã triển khai | SD thiết kế tùy chọn |
|---|---:|---:|
| Authentication and sessions | 14 | 0 |
| User profiles | 3 | 0 |
| Communities | 7 | 0 |
| Posts and feeds | 7 | 0 |
| Comments | 4 | 0 |
| Chat | 5 | 0 |
| Notifications | 4 | 0 |
| Reports and administration | 7 | 0 |
| Advanced feeds | 1 | 1 |
| **Tổng cộng** | **52** | **1** |

Nếu chỉ mô tả hành vi đã triển khai thì cần **52 SD** theo phạm vi báo cáo này. Nếu muốn ghi thêm luồng cá nhân hóa feed ở mức thiết kế thì tổng là **53 SD**, trong đó SD thứ 53 phải được đánh dấu rõ là chưa triển khai.

## 4. Danh sách SD theo module

### 4.1. Authentication and sessions — 14 SD

1. **Register account — Vòng đời:** kiểm tra dữ liệu, tạo tài khoản `PENDING`, lưu hồ sơ và yêu cầu gửi OTP xác minh.
2. **Verify email — Vòng đời:** kiểm tra OTP, kích hoạt tài khoản và khởi tạo hồ sơ mặc định; không tự tạo phiên đăng nhập.
3. **Log in with password — Vòng đời:** xác thực mật khẩu và trạng thái tài khoản, tạo phiên, phát cookie access/refresh và tải hồ sơ hiện tại.
4. **Log in or sign up with Google — Vòng đời:** xác minh ID token, tìm tài khoản theo `google_email`, từ chối email trùng local chưa liên kết, hoặc tạo tài khoản Google với `email` và `google_email`; sau đó tạo phiên.
5. **Restore session and refresh tokens — Vòng đời:** khôi phục phiên khi mở ứng dụng; khi access token hết hạn, refresh token được xác minh/luân chuyển và request ban đầu được thử lại.
6. **Log out — Vòng đời:** xóa trạng thái xác thực phía giao diện, thu hồi phiên nếu refresh token nhận diện được phiên và xóa cookie đăng nhập.
7. **Request password recovery — Vòng đời:** xác nhận tài khoản local đang hoạt động, phát OTP khôi phục và gửi email.
8. **Verify password recovery OTP — Vòng đời:** xác minh OTP và phát reset token một lần qua cookie HttpOnly.
9. **Reset password — Vòng đời:** xác thực reset token, cập nhật mật khẩu, thu hồi các phiên/token của tài khoản và tiêu thụ reset token.
10. **Verify change-password OTP — Vòng đời:** gửi và xác minh OTP cho người dùng đã đăng nhập; phát cookie xác minh riêng để tiếp tục đổi mật khẩu.
11. **Change password — Vòng đời:** kiểm tra token xác minh, cập nhật mật khẩu và thu hồi mọi phiên của tài khoản.
12. **Manage login sessions — Đọc + thay đổi:** tải danh sách phiên và thu hồi phiên được chọn; đăng xuất phiên hiện tại qua endpoint logout.
13. **Link Google account — Vòng đời:** user local đã đăng nhập chọn Google account; backend xác minh ID token, kiểm tra xung đột và lưu `google_email` ngay, không gửi OTP.
14. **Unlink Google account — Thay đổi:** xóa `google_email` của user hiện tại nếu còn phương thức đăng nhập khác; giữ nguyên liên kết nếu đó là cách đăng nhập duy nhất.

### 4.2. User profiles — 3 SD

15. **View profile — Đọc:** tải hồ sơ người dùng và áp dụng các quy tắc hiển thị thông tin hồ sơ.
16. **Update profile — Thay đổi:** gửi dữ liệu hồ sơ mới, kiểm tra đầu vào và cập nhật thông tin người dùng.
17. **Search users — Đọc:** gửi từ khóa tìm kiếm, truy vấn kết quả phù hợp và hiển thị danh sách người dùng.

### 4.3. Communities — 7 SD

18. **Explore communities — Đọc:** tải hoặc tìm các cộng đồng có thể khám phá.
19. **Create a community — Vòng đời:** tạo cộng đồng và thiết lập người tạo làm chủ sở hữu.
20. **Update a community — Thay đổi:** kiểm tra quyền quản lý và cập nhật thông tin cộng đồng.
21. **Join or leave a public community — Thay đổi:** thêm hoặc xóa membership của người dùng đối với cộng đồng công khai.
22. **Submit a request to join a private community — Vòng đời:** tạo yêu cầu tham gia cộng đồng riêng tư đang chờ xét duyệt.
23. **Review membership requests — Quản trị module:** chủ sở hữu/người quản lý chấp thuận hoặc từ chối yêu cầu tham gia.
24. **Manage community members — Quản trị module:** xem hoặc thay đổi tư cách thành viên và vai trò theo quyền được cấp.

### 4.4. Posts and feeds — 7 SD

25. **Load and scroll the feed — Đọc:** tải trang feed ban đầu và lấy các trang tiếp theo khi người dùng cuộn.
26. **View post details — Đọc:** tải bài viết cùng dữ liệu liên quan để hiển thị trang chi tiết.
27. **Create a post — Vòng đời:** gửi nội dung bài viết, kiểm tra quyền/ngữ cảnh cộng đồng và lưu bài mới.
28. **Edit a post — Thay đổi:** xác minh quyền sở hữu/quyền sửa và cập nhật nội dung bài viết.
29. **Delete and restore a post — Vòng đời:** xóa bài theo hành vi hiện hành và khôi phục khi luồng nghiệp vụ cho phép.
30. **Vote on a post — Thay đổi:** thêm, đổi hoặc bỏ vote trên bài viết và cập nhật kết quả.
31. **Save or unsave a post — Thay đổi:** thêm hoặc gỡ bài viết khỏi danh sách đã lưu của người dùng.

### 4.5. Comments — 4 SD

32. **Load comments — Đọc:** tải danh sách bình luận của bài viết và dữ liệu phân trang/liên quan.
33. **Create or reply to a comment — Vòng đời:** tạo bình luận mới hoặc phản hồi một bình luận có sẵn.
34. **Edit or delete a comment — Thay đổi:** kiểm tra quyền thao tác và sửa hoặc xóa bình luận.
35. **Vote on a comment — Thay đổi:** thêm, đổi hoặc bỏ vote đối với bình luận.

### 4.6. Chat — 5 SD

36. **Send a chat request — Vòng đời:** bắt đầu yêu cầu trò chuyện với người dùng khác và tạo/cập nhật hội thoại tương ứng.
37. **Handle a chat request — Thay đổi:** người nhận chấp thuận hoặc từ chối yêu cầu trò chuyện.
38. **Send and receive messages — Realtime + thay đổi:** gửi tin nhắn, xử lý nội dung/tệp và đồng bộ tin nhắn mới đến các bên.
39. **Read message history and mark messages as read — Đọc + thay đổi:** tải lịch sử hội thoại và cập nhật trạng thái đã đọc.
40. **Manage conversations and privacy settings — Thay đổi:** quản lý hội thoại hoặc các thiết lập riêng tư ảnh hưởng đến liên lạc.

### 4.7. Notifications — 4 SD

41. **Receive notifications through Outbox and WebSocket — Realtime/bất đồng bộ:** ghi sự kiện, xử lý qua Outbox/worker, lưu thông báo và đẩy tín hiệu đến người nhận.
42. **Load notification list and unread count — Đọc:** tải danh sách thông báo và số lượng thông báo chưa đọc.
43. **Mark or delete notifications — Thay đổi:** đánh dấu đã đọc/chưa đọc hoặc xóa thông báo theo API hiện hành.
44. **Community notification preferences — Thay đổi:** đọc hoặc cập nhật lựa chọn nhận thông báo theo cộng đồng.

### 4.8. Reports and administration — 7 SD

45. **Submit a report — Vòng đời:** gửi báo cáo về mục tiêu được hỗ trợ và lưu báo cáo sau khi kiểm tra hợp lệ.
46. **Process reports — Kiểm duyệt:** quản trị viên xem xét báo cáo, đưa ra quyết định và ghi nhận kết quả.
47. **Manage users — Quản trị:** tìm và thực hiện thao tác quản lý người dùng theo quyền admin.
48. **Moderate posts and communities — Kiểm duyệt:** thực hiện hành động kiểm duyệt trên bài viết hoặc cộng đồng.
49. **Manage categories — Quản trị:** tạo, xem hoặc cập nhật danh mục phục vụ phân loại nội dung/cộng đồng.
50. **Manage reputation points — Quản trị:** xem hoặc điều chỉnh các ngưỡng/cấu hình reputation được hỗ trợ.
51. **Administration overview and activity logs — Đọc + kiểm toán:** tải dữ liệu tổng quan quản trị và nhật ký hoạt động.

### 4.9. Advanced feeds — 1 SD đã triển khai + 1 SD thiết kế

52. **Trending ranking — Đọc/tính toán:** xếp hạng và tải nội dung thịnh hành theo logic hiện có.
53. **Interest-based personalization — Thiết kế, chưa triển khai:** mô tả feed cá nhân hóa dựa trên hồ sơ sở thích. Không tính vào 52 SD mô tả hành vi đã triển khai.

## 5. Ghi chú khi lập kế hoạch

- Danh mục gốc gom các thao tác có cùng đường xử lý thành một SD; các sơ đồ AUTH hiện được tách nhỏ hơn để dễ đọc, không hàm ý tăng số tính năng.
- Baseline có 43 mục luồng được ghi là đã triển khai. Báo cáo hiện liệt kê 52 SD vì các nhóm AUTH được chia thành 14 sơ đồ để trình bày rõ hơn; số sơ đồ tăng không có nghĩa là phát sinh tính năng mới.
- Tám module ngoài AUTH có 38 SD. Nếu chỉ tính các SD AUTH đã có trong file PlantUML, đây là số sơ đồ còn lại cần lập để phủ phạm vi 52 SD mô tả hành vi đã triển khai.
- Luồng interest-based personalization chỉ nên đưa vào tài liệu khi được đánh dấu rõ là thiết kế, không phải hành vi hiện đang chạy.
