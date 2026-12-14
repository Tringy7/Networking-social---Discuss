# WebSocket, outbox và đồng bộ giao diện

Hai endpoint dùng WebSocket gốc của Spring, không phải STOMP hoặc Socket.IO. Handshake kiểm tra origin và phiên JWT; handler kiểm tra lại token khi gửi/nhận theo luồng. Cookie từ phiên HTTP được dùng để mở kết nối, không nhét token vào query URL.

| Kênh | Client → server | Server → client | Đối soát dữ liệu |
| --- | --- | --- | --- |
| /notifications/events | feed.subscribe / feed.unsubscribe; community.subscribe / community.unsubscribe theo communityName; backend kiểm tra quyền đọc | ready; community.subscribed / community.subscription.denied; post.created theo cộng đồng; notification.created với notificationId; notification.changed | REST feed/community posts và notification summary/list |
| /chat/events | chat.send với conversationId và message gồm text/clientId/replyToId | ready; chat.send.result; chat-message; chat-read; chat | REST thread/history/read |

## Notification

NotificationEvents lưu event bắt buộc trong transaction nghiệp vụ. Dispatcher nhận sự kiện sau commit để đánh thức worker, kèm lịch recovery quét event còn chờ. Worker xử lý batch 25, khóa event, kiểm tra người nhận và lưu notification/hoàn tất event trong transaction. Khi lỗi, transaction đó rollback và transaction khác ghi retry; lần thứ 5 chuyển FAILED. Lịch retry tăng từ 5 giây theo lũy thừa hai.

NotificationPublisher nhận sự kiện sau commit và phát tín hiệu. connectNotificationEvents chờ ready, gộp cập nhật notification 150 ms, timeout handshake 10 giây và reconnect backoff tới 30 giây có jitter; feed/community subscription được gửi lại khi kết nối lại. Trang chủ tab “Cho bạn” gửi feed.subscribe; trang cộng đồng gửi community.subscribe. Backend chỉ phát bài thuộc cộng đồng ACTIVE mà user được xem: cộng đồng PUBLIC cho user đăng nhập, PRIVATE yêu cầu owner hoặc membership ACTIVE. Quyền được kiểm tra lại trước khi phát post.created. Trang chủ dùng sự kiện để tự tải lô 10 bài theo quy tắc 5/3/2 và nối xuống cuối feed; socket không mang nội dung bài. Event CHAT_REQUESTED/CHAT_MESSAGE_SENT cũ được worker hoàn tất mà không tạo notification mới.

## Chat

Ví dụ lệnh: {"type":"chat.send","conversationId":42,"message":{"text":"Xin chào","clientId":123}}. Backend dùng cùng ChatMessageService như REST, validate DTO/quyền/chặn, lưu tin rồi trả chat.send.result với cùng clientId và message hoặc error. Tệp được gửi REST multipart, không nằm trong frame này.

useChatStore giữ pendingSends, đợi xác nhận tối đa 10 giây và báo lỗi khi mất kết nối. Retry cùng tin cần dùng lại clientId để ràng buộc unique ở database tránh trùng. Sự kiện chat-message/chat-read/chat cho đối tác là tín hiệu đồng bộ thread/history; ready kích hoạt đồng bộ sau reconnect. Giới hạn handler hiện là 12 subscription/user/instance và frame text 32768 byte.

## Độ tin cậy và mở rộng

Notification bền vững nhờ MySQL/outbox; chat bền vững nhờ transaction lưu Message. Phát socket là best effort và không có replay log riêng cho từng client. Hai map subscription là bộ nhớ cục bộ nên không tự chuyển sự kiện sang instance giữ kết nối khác. Broker liên instance là đề xuất mở rộng, chưa phải thành phần triển khai đã thấy. Không áp dụng cơ chế outbox notification cho việc gửi chat chỉ vì cả hai dùng WebSocket.
