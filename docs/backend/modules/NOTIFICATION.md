# NOTIFICATION — Thông báo bền vững

## 1. Tổng quan module

Lưu, đọc, đếm chưa đọc, đánh dấu đã đọc và xóa thông báo đã đọc. Nhận sự kiện POST/COMMENT/REPORT/COMMUNITY qua transactional outbox. Chat realtime đi qua cơ chế riêng.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

NotificationEvents bắt buộc có transaction để ghi OutboxEvent. Dispatcher được đánh thức sau commit và có lịch recovery. Worker khóa từng event, xác định người nhận/quyền đọc, tạo Notification và đánh dấu hoàn tất. NotificationPublisher phát tín hiệu WebSocket sau commit. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

NotificationsPage/NotificationPanel đọc useNotificationStore. Store ghép trang, loại trùng ID, tuần tự hóa mutation và dùng revision để bỏ phản hồi của phiên cũ. connectNotificationEvents gộp tín hiệu 150 ms rồi gọi REST đồng bộ. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Bình luận đã commit → dispatcher chạy worker → kiểm tra người nhận không phải actor và còn quyền đọc → lưu Notification → socket notification.created → frontend tải lại summary/danh sách. Khi mất socket, REST và cơ chế đồng bộ lại vẫn đọc được thông báo đã lưu.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Notification store
    participant S as NotificationService
    participant DB as Persistence
    UI->>S: GET summary và danh sách
    S->>S: Lọc theo người nhận
    S->>DB: Notification
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: Page và unreadCount
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

OutboxEvent có trạng thái PENDING/COMPLETED/FAILED và lịch thử lại. Worker lấy tối đa 25 ID mỗi batch, mỗi event một transaction; thất bại được ghi trong transaction khác, tối đa 5 lần, lùi 5×2^(attempt-1) giây. Notification có unique(event_id,recipient_id), unique(recipient_id,comment_id), index theo người nhận/thời gian và read_at.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/notifications` | Danh sách thông báo có phân trang |
| `GET` | `/notifications/unread-count` | Tổng hợp số chưa đọc, tổng số và mốc thay đổi |
| `PUT` | `/notifications/{notificationId}/read` | Đánh dấu một thông báo đã đọc |
| `PUT` | `/notifications/read-all` | Đánh dấu tất cả đã đọc |
| `DELETE` | `/notifications/read` | Xóa thông báo đã đọc |
| `GET` | `/communities/{name}/notification-preferences` | Đọc tùy chọn thông báo bài mới của cộng đồng |
| `PUT` | `/communities/{name}/notification-preferences` | Cập nhật tùy chọn thông báo bài mới |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

| Kênh realtime | Sự kiện | Chức năng |
| --- | --- | --- |
| WebSocket `/notifications/events` | `ready`, `notification.created`, `notification.changed` | Báo thay đổi để frontend đồng bộ REST; không phải API gửi thông báo từ client |

## 9. Quyết định kỹ thuật

Outbox tránh mất sự kiện khi nghiệp vụ đã commit nhưng tiến trình dừng. Socket chỉ là tín hiệu đồng bộ, không bảo đảm phát lại sự kiện. Map socket nằm trong bộ nhớ từng instance nên cần bổ sung truyền sự kiện liên instance khi mở rộng. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai REST/outbox/WebSocket. Cần kiểm tra rollback, event lỗi đến FAILED, lọc người tự tương tác, người nhận mất quyền và đồng bộ nhiều tab.

Bằng chứng test trong repository: `NotificationWorkflowE2ETest.java`, `CommunityNotificationPreferenceServiceTest.java`, `NotificationOutboxWorkerTest.java`, `NotificationPublisherTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [NotificationOutboxWorker.java](../../../backend/src/main/java/com/discuss/discuss/service/notification/NotificationOutboxWorker.java)
