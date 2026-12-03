# Kiến trúc hệ thống chat

Discuss triển khai hội thoại riêng 1–1. **WebSocket** tại `/chat/events` xử lý gửi tin văn bản trong hội thoại hiện có và thông báo thay đổi. **REST** xử lý mở hội thoại, tải lịch sử, gửi tin có tệp và các thao tác quản lý. MySQL lưu hội thoại, tin nhắn và metadata. Tệp đính kèm được xử lý qua lớp lưu trữ media.

## Luồng gửi và nhận tin

```mermaid
sequenceDiagram
    participant A as Trình duyệt A
    participant S as Backend Discuss
    participant D as MySQL
    participant B as Trình duyệt B
    B->>S: Mở WebSocket /chat/events
    S-->>B: ready
    A->>S: Gửi chat.send qua WebSocket
    S->>D: Kiểm tra và lưu tin nhắn
    D-->>S: Commit
    S-->>A: chat.send.result
    S-->>B: chat-message và ID hội thoại
    B->>S: Gọi REST lấy dữ liệu mới
    S-->>B: Trả dữ liệu để cập nhật giao diện
```

1. Khi A nhắn lần đầu cho B, frontend gọi `POST /chat/requests`. `ChatRequestService.openConversationAndSendMessage()` tái sử dụng hội thoại nếu cặp đã có hội thoại, hoặc tạo hội thoại `DIRECT`, hai thành viên và tin nhắn đầu tiên. Hội thoại mới có trạng thái `ACCEPTED` ngay khi tạo.
2. Với hội thoại đã mở, frontend gửi tin văn bản qua WebSocket bằng JSON `{"type":"chat.send","conversationId":42,"message":{"text":"Xin chào","clientId":123}}`. Tin có tệp đi qua `POST /chat/{id}/messages` với `multipart/form-data`. Cả hai luồng dùng chung nghiệp vụ kiểm tra thành viên, trạng thái chặn và lưu tin nhắn. Phản hồi WebSocket `chat.send.result` mang cùng `conversationId` và `clientId`, kèm `message` nếu đã lưu hoặc `error` nếu yêu cầu bị từ chối. Khi chưa nhận được xác nhận, frontend giữ bản nháp và dùng lại `clientId` nếu người dùng gửi lại cùng nội dung. Bộ ba `conversation_id`, `sender_id`, `client_id` ngăn tạo bản ghi trùng.
3. `ChatChangePublisher` phát sự kiện nội bộ cho các tài khoản liên quan. `ChatUpdates` nhận sự kiện sau commit và gửi JSON như `{"type":"chat-message","conversationId":42}` qua socket. Frontend dùng ID để đồng bộ hội thoại và tải lịch sử khi cần.
4. Khi B đọc tin, frontend gọi `PUT /chat/{id}/read` để cập nhật mốc đã đọc. Sự kiện `chat-read` báo cho phía còn lại đồng bộ trạng thái. Sự kiện `chat` báo các thay đổi chung như chỉnh sửa hoặc thu hồi.

## Thành phần chính

| Thành phần | Trách nhiệm |
| --- | --- |
| `chatService.ts`, `useChatStore.ts` | Gọi REST, mở WebSocket, gộp các yêu cầu đồng bộ và kết nối lại với thời gian chờ tăng dần. Sau sự kiện `ready`, store đồng bộ lại danh sách. |
| `ChatRequestController`, `ChatRequestService` | Mở hội thoại khi gửi tin đầu tiên và xử lý yêu cầu chờ từ luồng cũ. |
| `ChatMessageController`, `ChatMessageService`, `ChatMessageStore` | Gửi, đọc lịch sử, sửa, thu hồi và ẩn tin theo người dùng. Controller cũng định tuyến thao tác tệp và reaction. |
| `ChatConversationController`, `ChatConversationService` | Danh sách hội thoại, thông tin một hội thoại, mốc đã đọc và tùy chọn theo thành viên. |
| `ChatPrivacyController`, `ChatPrivacyService`, `ChatAccess` | Quyền riêng tư, chặn người dùng và kiểm tra quyền truy cập hội thoại. |
| `ChatWebSocketConfiguration`, `ChatUpdates` | Đăng ký endpoint, xác thực lúc mở kết nối bằng JWT của phiên, kiểm tra origin và quản lý socket theo người dùng. |

## Dữ liệu lưu trữ

| Bảng hoặc thực thể | Dữ liệu |
| --- | --- |
| `chat_conversations` và `chat_members` | Hội thoại, thành viên, mốc đã đọc và tùy chọn cá nhân của mỗi thành viên. |
| `chat_requests` | Người gửi, người nhận và trạng thái yêu cầu của hội thoại. |
| `chat_messages` | Nội dung, người gửi, mã chống gửi trùng và thông tin trả lời, chỉnh sửa hoặc thu hồi. |
| `chat_attachments` và `chat_reactions` | Metadata tệp đính kèm và cảm xúc của người dùng trên tin nhắn. |
| `UserBlock` và `chat_message_reports` | Quan hệ chặn và báo cáo tin nhắn. |

Kết nối WebSocket được giữ trong bộ nhớ của từng tiến trình backend. Nếu người nhận mất kết nối, tin nhắn đã commit vẫn nằm trong MySQL và được lấy lại qua REST khi kết nối trở lại. Với nhiều instance backend, triển khai hiện tại cần thêm cơ chế chia sẻ sự kiện giữa các instance để chuyển cập nhật tới socket đang nối ở instance khác.
