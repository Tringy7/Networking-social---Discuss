# Kiến trúc thông báo của Discuss

Discuss lưu thông báo trong MySQL theo mẫu **Transactional Outbox**. Service nghiệp vụ ghi sự kiện cùng giao dịch với thao tác của người dùng. Worker tạo thông báo sau khi giao dịch commit. Frontend lấy dữ liệu thông báo qua REST. WebSocket `/chat/events` phục vụ cập nhật chat, và tin nhắn riêng hiển thị số chưa đọc qua dữ liệu hội thoại.

## Luồng xử lý

```mermaid
flowchart TD
    A["Service nghiệp vụ"] --> B["Lưu thay đổi và OutboxEvent"]
    B --> C{"Giao dịch commit?"}
    C -->|Có| D["Dispatcher lên lịch chạy worker"]
    C -->|Rollback| E["Hủy thay đổi và sự kiện"]
    D --> F["Worker khóa sự kiện và chọn người nhận"]
    F --> G["Lưu Notification và hoàn tất sự kiện"]
    G --> H["REST trả dữ liệu cho frontend"]
```

1. Service nghiệp vụ gọi `NotificationEvents.enqueue…` trong giao dịch đang mở. `Propagation.MANDATORY` yêu cầu nơi gọi có giao dịch. Bản ghi `OutboxEvent` khởi đầu ở trạng thái `PENDING`.
2. `NotificationOutboxDispatcher.scheduleOnOutboxEventCommitted()` nhận tín hiệu Spring ở pha `AFTER_COMMIT`. Dispatcher gộp các lần đánh thức và lên lịch chạy bằng `TaskScheduler`.
3. `NotificationOutboxWorker.processDueNotificationEvents()` lấy tối đa 25 ID `PENDING` đã đến hạn. Mỗi sự kiện được xử lý trong một giao dịch riêng. Worker khóa ghi, kiểm tra lại trạng thái và chọn người nhận theo dữ liệu tại thời điểm xử lý.
4. Worker lưu các thông báo và cập nhật sự kiện thành `COMPLETED` trong cùng giao dịch. Một sự kiện vẫn có thể hoàn tất với 0 người nhận, ví dụ bài viết đã bị gỡ trước khi worker xử lý.
5. Nếu xử lý lỗi, giao dịch rollback. Worker ghi số lần lỗi trong giao dịch riêng và hẹn thử lại sau 5, 10, 20 hoặc 40 giây. Lỗi lần thứ năm chuyển sự kiện sang `FAILED`. Dispatcher quét khôi phục khi ứng dụng khởi động và mặc định mỗi 5 phút theo `app.notifications.recovery-delay-ms`.

## Quy tắc chọn người nhận

| Sự kiện outbox | Người nhận |
| --- | --- |
| `POST_CREATED` | Thành viên đủ điều kiện của cộng đồng, trừ tác giả và thành viên đã tắt thông báo bài mới. Bài phải đang được đăng trong cộng đồng còn hoạt động. |
| `COMMENT_CREATED` | Tác giả bài viết và tác giả bình luận cha nếu có. Bỏ người thực hiện. Người nhận phải đang hoạt động và có quyền đọc bài. Khi hai vai trò trùng nhau, ưu tiên thông báo trả lời bình luận. |
| `REPORT_SUBMITTED` | Admin đang hoạt động với báo cáo cộng đồng hoặc tin nhắn. Owner và moderator đủ điều kiện với báo cáo bài viết hoặc bình luận. Loại người gửi báo cáo. |
| `REPORT_REVIEWED` | Người gửi báo cáo nhận kết quả duyệt. |
| `REPORT_WARNING` | Tài khoản nhận cảnh cáo chỉ định trong sự kiện. |
| `COMMUNITY_JOINED`, `COMMUNITY_JOIN_APPROVED` | Thành viên nhận xác nhận hoặc kết quả duyệt. Owner và moderator đủ điều kiện nhận thông báo có thành viên mới. |
| `COMMUNITY_JOIN_REQUESTED` | Người gửi nhận xác nhận, owner và moderator đủ điều kiện nhận yêu cầu mới. |
| `COMMUNITY_JOIN_REJECTED` | Người gửi yêu cầu nhận kết quả từ chối. |

Worker vẫn nhận diện `CHAT_REQUESTED` và `CHAT_MESSAGE_SENT` để hoàn tất dữ liệu outbox cũ. Các bản ghi này được hoàn tất không tạo thông báo chuông.

## Dữ liệu và API

| Bảng | Vai trò |
| --- | --- |
| `outbox_events` | Lưu loại sự kiện, các ID liên quan, trạng thái, số lần thử và thời điểm thử tiếp theo. |
| `notifications` | Lưu một mục cho mỗi người nhận. Khóa duy nhất `(event_id, recipient_id)` bảo vệ khỏi bản ghi trùng. `read_at = NULL` biểu thị chưa đọc. |
| `community_notification_preferences` | Lưu tùy chọn nhận bài mới theo cặp người dùng và cộng đồng. Mặc định bật. |

API thông báo xác định người nhận từ phiên đăng nhập hiện tại. Nhật ký quản trị được lưu trong `admin_activity_logs`.

| API | Hành vi |
| --- | --- |
| `GET /notifications?page=0&size=10&unreadOnly=true` | Trả danh sách phân trang. Mặc định lấy cả mục đã đọc và chưa đọc, mới nhất trước. |
| `GET /notifications/unread-count` | Trả `unreadCount`, `totalCount`, `latestId` và `lastReadAt` để frontend đồng bộ chuông. |
| `PUT /notifications/{id}/read` | Trả 204 nếu đánh dấu thành công hoặc mục đã đọc. Trả 404 nếu mục không thuộc người dùng hiện tại hoặc không tồn tại. |
| `PUT /notifications/read-all` | Đánh dấu mọi thông báo của tài khoản hiện tại là đã đọc. |
| `DELETE /notifications/read` | Xóa thông báo đã đọc của tài khoản hiện tại. |
| `GET /communities/{name}/notification-preferences` | Đọc tùy chọn của thành viên đang hoạt động. |
| `PUT /communities/{name}/notification-preferences` | Cập nhật tùy chọn bằng JSON `{"newPostEnabled":false}`. Worker đọc tùy chọn khi xử lý bài mới. |

`Navbar` gọi API thống kê mỗi 10 giây khi tab hiển thị. `useNotificationStore` đồng bộ danh sách và số chưa đọc khi người dùng mở bảng thông báo, quay lại tab hoặc khi một tab cùng tài khoản báo có thay đổi.

## Thêm một loại thông báo

1. Khai báo sự kiện trong `NotificationEventType` và loại hiển thị trong `NotificationType`.
2. Thêm hàm ghi sự kiện trong `NotificationEvents`. Gọi hàm từ service nghiệp vụ sau khi đối tượng có ID, trong giao dịch hiện tại. Ví dụ `notificationEvents.enqueuePostCreatedNotification(post)`.
3. Thêm nhánh trong worker để kiểm tra đối tượng, chọn người nhận và gọi `saveRecipientNotification`. Kiểm tra quyền truy cập nội dung của người nhận trước khi tạo thông báo.
4. Cập nhật ánh xạ DTO, nội dung, đường dẫn và icon phía frontend nếu loại mới cần hiển thị khác. Kiểm tra trường hợp rollback, thử lại, gửi trùng và người dùng ngoài phạm vi nhận.

## Triển khai MySQL

Môi trường phát triển dùng `spring.jpa.hibernate.ddl-auto=update`. Với môi trường tắt cập nhật schema tự động, đối chiếu mapping `OutboxEvent`, `Notification` và `CommunityNotificationPreference` để tạo bảng, cột và chỉ mục trước khi khởi động phiên bản mới. Thông báo cũ có thể có `event_id = NULL`.

Với schema cũ, kiểm tra kiểu cột hiện tại trước khi lập migration. `post_id` và `comment_id` cần cho phép `NULL` vì một số thông báo chỉ liên quan tới báo cáo hoặc cộng đồng. Các cột loại sự kiện và loại thông báo dùng `VARCHAR(64)` theo các mapping hiện tại.

Khi điều tra sự kiện chưa phát, kiểm tra `status`, `attempt_count`, `next_attempt_at` và `last_error` trong `outbox_events`. Đối chiếu `notifications.event_id` với ID sự kiện để xác định các tài khoản đã có bản ghi thông báo.
