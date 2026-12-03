# WebSocket, outbox và đồng bộ giao diện

Hai endpoint dùng WebSocket gốc của Spring, không phải STOMP hoặc Socket.IO. Handshake kiểm tra origin và phiên JWT; handler kiểm tra lại token khi gửi/nhận theo luồng. Cookie từ phiên HTTP được dùng để mở kết nối, không nhét token vào query URL.

| Kênh | Client → server | Server → client | Đối soát dữ liệu |
| --- | --- | --- | --- |
| /notifications/events | Không nhận lệnh nghiệp vụ; text từ client bị đóng | ready; notification.created với notificationId; notification.changed | REST summary/list |
| /chat/events | chat.send với conversationId và message gồm text/clientId/replyToId | ready; chat.send.result; chat-message; chat-read; chat | REST thread/history/read |

## Notification

NotificationEvents lưu event bắt buộc trong transaction nghiệp vụ. Dispatcher nhận sự kiện sau commit để đánh thức worker, kèm lịch recovery quét event còn chờ. Worker xử lý batch 25, khóa event, kiểm tra người nhận và lưu notification/hoàn tất event trong transaction. Khi lỗi, transaction đó rollback và transaction khác ghi retry; lần thứ 5 chuyển FAILED. Lịch retry tăng từ 5 giây theo lũy thừa hai.

NotificationPublisher nhận sự kiện sau commit và phát tín hiệu. connectNotificationEvents chờ ready, gộp cập nhật 150 ms, timeout handshake 10 giây và reconnect backoff tới 30 giây có jitter. Socket chỉ báo thay đổi; UI tải dữ liệu REST rồi cập nhật store. Event CHAT_REQUESTED/CHAT_MESSAGE_SENT cũ được worker hoàn tất mà không tạo notification mới.

## Chat

Ví dụ lệnh: {"type":"chat.send","conversationId":42,"message":{"text":"Xin chào","clientId":123}}. Backend dùng cùng ChatMessageService như REST, validate DTO/quyền/chặn, lưu tin rồi trả chat.send.result với cùng clientId và message hoặc error. Tệp được gửi REST multipart, không nằm trong frame này.

useChatStore giữ pendingSends, đợi xác nhận tối đa 10 giây và báo lỗi khi mất kết nối. Retry cùng tin cần dùng lại clientId để ràng buộc unique ở database tránh trùng. Sự kiện chat-message/chat-read/chat cho đối tác là tín hiệu đồng bộ thread/history; ready kích hoạt đồng bộ sau reconnect. Giới hạn handler hiện là 12 subscription/user/instance và frame text 32768 byte.

## Độ tin cậy và mở rộng

Notification bền vững nhờ MySQL/outbox; chat bền vững nhờ transaction lưu Message. Phát socket là best effort và không có replay log riêng cho từng client. Hai map subscription là bộ nhớ cục bộ nên không tự chuyển sự kiện sang instance giữ kết nối khác. Broker liên instance là đề xuất mở rộng, chưa phải thành phần triển khai đã thấy. Không áp dụng cơ chế outbox notification cho việc gửi chat chỉ vì cả hai dùng WebSocket.
