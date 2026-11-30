# Báo cáo module Chat và WebSocket

## 1. Mục đích

Module chat kết hợp HTTP API và WebSocket. HTTP xử lý truy vấn, thao tác chat và upload ảnh/tệp. WebSocket duy trì kết nối realtime, nhận lệnh gửi tin nhắn văn bản và đẩy sự kiện thay đổi tới client.

## 2. Kiến trúc tổng quan

```text
Client
  ├─ HTTP ─> Chat Controllers ─> Chat Services ─> Repositories / Storage
  └─ WebSocket /chat/events ─> ChatUpdates
                                  ├─ nhận lệnh chat.send (văn bản)
                                  └─ đẩy sự kiện chat tới các client

Chat Services ─> ChatChangePublisher ─> application event
             ─> ChatUpdates ─> WebSocket recipients
```

## 3. Các file chính

### WebSocket

| File | Vai trò |
|---|---|
| `src/main/java/com/discuss/discuss/config/ChatWebSocketConfiguration.java` | Đăng ký endpoint `/chat/events`, giới hạn origin theo `SecurityConfiguration.FRONTEND_ORIGIN`, kiểm tra JWT và gắn danh tính người dùng vào phiên kết nối. |
| `src/main/java/com/discuss/discuss/service/chat/ChatUpdates.java` | Quản lý phiên WebSocket; gửi sự kiện `ready`; nhận lệnh `chat.send`; gọi `ChatMessageService` để lưu văn bản; trả `chat.send.result`; gửi sự kiện thay đổi cho các phiên của người nhận; đóng phiên có JWT hết hạn. |
| `src/main/java/com/discuss/discuss/service/chat/ChatChangePublisher.java` | Phát application event cho các thay đổi chat, tin nhắn mới và trạng thái đã đọc. Event được gửi tới ID người tham gia cuộc trò chuyện. |

### HTTP controllers

| File | Vai trò |
|---|---|
| `src/main/java/com/discuss/discuss/controller/chat/ChatMessageController.java` | API lịch sử tin nhắn; gửi văn bản JSON hoặc tin nhắn kèm file multipart; tải attachment; reaction; sửa, ẩn hoặc thu hồi tin nhắn. |
| `src/main/java/com/discuss/discuss/controller/chat/ChatConversationController.java` | API liệt kê/lấy cuộc trò chuyện, đánh dấu đã đọc, cập nhật tùy chọn cuộc trò chuyện. |
| `src/main/java/com/discuss/discuss/controller/chat/ChatRequestController.java` | API tạo yêu cầu chat và quyết định chấp nhận/từ chối yêu cầu. |
| `src/main/java/com/discuss/discuss/controller/chat/ChatPrivacyController.java` | API quyền riêng tư chat và chặn/bỏ chặn người dùng. |

### Service, lưu trữ và dữ liệu

| File/nhóm | Vai trò |
|---|---|
| `service/chat/ChatMessageService.java` | Nghiệp vụ gửi và đọc tin nhắn; kiểm tra quyền, trạng thái cuộc trò chuyện, giới hạn gửi, chống gửi trùng; yêu cầu phát sự kiện sau khi gửi. |
| `service/chat/ChatAttachmentService.java` | Lưu metadata attachment và kiểm tra quyền khi lấy liên kết tải. |
| `service/media/AttachmentMediaService.java` | Ghi file vào storage và tạo URL cho attachment. |
| `service/chat/ChatConversationService.java` | Nghiệp vụ cuộc trò chuyện, trạng thái đọc và tùy chọn. |
| `service/chat/ChatAccess.java` | Kiểm tra quyền thành viên, cuộc trò chuyện và điều kiện được phép nhắn. |
| `repository/chat/*Repository.java` | Truy vấn/lưu cuộc trò chuyện, thành viên, tin nhắn, attachment, reaction và yêu cầu chat. |
| `entity/Message.java`, `Conversation.java`, `ConversationMember.java`, `MessageAttachment.java`, `MessageReaction.java`, `ChatRequest.java` | Mô hình dữ liệu cho tin nhắn, cuộc trò chuyện, thành viên, file, reaction và yêu cầu chat. |
| `mapper/chat/ChatMapper.java`, `dto/chat/*` | Chuyển entity sang dữ liệu API và định nghĩa cấu trúc request/response. |

## 4. Các luồng hoạt động

### Kết nối WebSocket

1. Client kết nối tới `/chat/events`.
2. Handshake interceptor yêu cầu phiên xác thực JWT hợp lệ và ghi user ID/token vào thuộc tính phiên.
3. `ChatUpdates` kiểm tra token, đăng ký phiên và gửi `{"type":"ready","conversationId":0}`.
4. Khi có thay đổi, server đẩy JSON chứa `type` và `conversationId` đến các client liên quan. Các sự kiện được tạo hiện gồm `chat`, `chat-message`, `chat-read`.

### Gửi tin nhắn văn bản bằng HTTP

`POST /chat/{id}/messages` với JSON → `ChatMessageController` → `ChatMessageService` → lưu tin nhắn → phát event → WebSocket thông báo người tham gia.

### Gửi tin nhắn văn bản bằng WebSocket

Client gửi frame JSON có `type: "chat.send"`, `conversationId` và dữ liệu `message` → `ChatUpdates` xác thực/kiểm tra dữ liệu → `ChatMessageService` lưu tin nhắn → client gửi nhận `chat.send.result`. Sau khi lưu, sự kiện chat cũng được phát cho các client liên quan.

### Gửi ảnh hoặc tệp

`POST /chat/{id}/messages` dạng `multipart/form-data` → `ChatMessageController` → `ChatMessageService` → `ChatAttachmentService` → `AttachmentMediaService` lưu file và repository lưu metadata. Handler `chat.send` qua WebSocket gọi service với danh sách file rỗng; vì vậy luồng WebSocket hiện chỉ gửi văn bản, không upload attachment.

### Tải lịch sử và attachment

- `GET /chat/{id}/messages` tải lịch sử theo trang.
- API attachment kiểm tra quyền thành viên/tình trạng tin nhắn rồi chuyển hướng tới URL storage.
- WebSocket event là thông báo thay đổi; client có thể gọi HTTP để lấy dữ liệu đầy đủ/lịch sử cập nhật.

## 5. Kết luận

WebSocket trong code hiện tại vừa nhận lệnh gửi tin nhắn văn bản, vừa đẩy sự kiện realtime. HTTP vẫn là kênh cho các API chat và là kênh upload ảnh/tệp. Không có luồng upload attachment qua WebSocket trong handler hiện tại.

## 6. Ghi chú phạm vi

Báo cáo mô tả các file trong `src/main/java` đã rà soát. Các endpoint được nêu theo mapping trong controllers; cấu hình prefix API toàn cục nếu có sẽ được áp dụng thêm ở tầng ứng dụng.
