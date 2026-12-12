# Quy ước đặt tên

## 1. Đặt tên

Tên viết bằng tiếng Anh, thể hiện nghiệp vụ và đơn vị. Dùng tên đã có trong mô hình DISCUSS như Post, Community, Notification và OutboxEvent. Dùng cùng một thuật ngữ xuyên suốt API, service và giao diện.

| Đối tượng | Quy tắc | Ví dụ |
| --- | --- | --- |
| Java class, record, enum | PascalCase, tên file khớp kiểu public | PostQueryService, NotificationResponseDTO |
| Java package | Chữ thường, theo module | service.notification, controller.post |
| Java method, TS function, biến | camelCase. Hàm bắt đầu bằng động từ | markNotificationAsRead, loadMorePosts |
| Boolean | Dùng vị từ có nghĩa | isRead, hasMore, canReadPost |
| Hằng số Java và enum value | UPPER_SNAKE_CASE | MAX_ATTEMPTS, POST_CREATED |
| React component và file component | PascalCase | NotificationPanel.tsx |
| React hook và Zustand store | Bắt đầu bằng use, tên file khớp export chính | useNotificationStore.ts |
| TS utility và file dịch vụ | camelCase | connectNotificationEvents.ts |
| SQL table, column, index | snake_case, theo quy ước schema đang dùng | post_votes, recipient_id, idx_notifications_recipient_read |
| REST | Tên tài nguyên số nhiều, phân đoạn nhiều từ dùng kebab-case | /posts, /notifications/unread-count |
| WebSocket event | Giữ bảng tên của từng module. Sự kiện thông báo mới dùng <module>.<action> | notification.created, notification.changed |
| Thời gian, kích thước, bộ đếm | Ghi đơn vị hoặc ngữ nghĩa trong tên khi dễ nhầm | retryDelayMs, ageHours, unreadCount |

- **Phải** dùng tên phân biệt vai trò: actorId, recipientId, viewerId, postAuthorId. Tránh data, result2, temp, handleStuff và các hậu tố chung chung như Manager hoặc Helper khi có tên nghiệp vụ cụ thể.
- Dùng find khi kết quả có thể vắng mặt, require khi vắng mặt là lỗi nghiệp vụ, count khi trả số lượng. Với hàm có tác dụng phụ, tên phải chỉ rõ thao tác ghi hoặc phát sự kiện.
- Dùng cặp RequestDTO và ResponseDTO cho hợp đồng mới theo quy ước Java hiện hành. Tên test mô tả tình huống và kết quả, ví dụ rejectsReadingAnotherUsersNotification.
