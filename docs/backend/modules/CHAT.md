# CHAT — Chat riêng 1–1

## 1. Tổng quan module

Mở hội thoại trực tiếp, gửi văn bản/tệp, lịch sử, mốc đọc, reaction, sửa, ẩn và thu hồi tin. Có chặn và tùy chọn nhận hội thoại. Không mô tả chat nhóm như chức năng đã có.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

ChatRequestService mở/tái sử dụng hội thoại theo cặp; ChatAccess kiểm tra thành viên, chặn và trạng thái. ChatMessageService dùng ChatMessageStore để lưu, phối hợp tệp và rate limit. ChatChangePublisher phát thay đổi; ChatUpdates xử lý WebSocket và gửi kết quả sau nghiệp vụ. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

MessagesPage và cửa sổ chat dùng useChatStore/chatService. Store quản lý kết nối, danh sách thread và pendingSends theo clientId; văn bản qua chat.send, tệp qua REST multipart. UI chỉ xác nhận gửi khi có chat.send.result, giữ bản nháp nếu chưa nhận xác nhận. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

POST /chat/requests với username/text/clientId → kiểm tra cặp và privacy → tạo DIRECT, hai thành viên, request ACCEPTED và tin đầu tiên. Hội thoại đã có gửi chat.send → kiểm tra JWT + DTO + quyền → lưu tin → chat.send.result. Người nhận được chat-message rồi dùng REST tải dữ liệu mới.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Chat store
    participant S as ChatUpdates và ChatMessageService
    participant DB as Persistence
    UI->>S: chat.send với clientId
    S->>S: Kiểm tra quyền và chống gửi trùng
    S->>DB: Message
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: chat.send.result
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Conversation, ConversationMember, ChatRequest và Message lưu trong MySQL; attachment/reaction tách bảng. Message có unique(conversation_id,sender_id,client_id) và index(conversation_id,id); lịch sử dùng beforeMessageId. Một số thao tác ghi dùng READ_COMMITTED. Ẩn theo người dùng khác với thu hồi cho mọi người.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/chat` | Danh sách hội thoại |
| `GET` | `/chat/{id:[0-9]+}` | Chi tiết hội thoại theo ID số |
| `POST` | `/chat/requests` | Mở/tái sử dụng hội thoại và gửi tin đầu |
| `PATCH` | `/chat/{id}/request` | Quyết định đối với yêu cầu chat đang chờ |
| `PUT` | `/chat/{id}/read` | Cập nhật mốc đã đọc |
| `PATCH` | `/chat/{id}/preferences` | Cập nhật tùy chọn hội thoại |
| `GET` | `/chat/{id}/messages` | Lịch sử tin nhắn, query before |
| `POST` | `/chat/{id}/messages` | Gửi tin có tệp bằng multipart |
| `GET` | `/chat/{id}/messages/{messageId}/attachments/{attachmentId}` | Kiểm tra quyền rồi redirect tới tệp |
| `PATCH` | `/chat/{id}/messages/{messageId}` | Sửa nội dung tin nhắn |
| `DELETE` | `/chat/{id}/messages/{messageId}` | Ẩn tin nhắn đối với người hiện tại |
| `DELETE` | `/chat/{id}/messages/{messageId}/content` | Thu hồi nội dung cho mọi người |
| `PUT` | `/chat/{id}/messages/{messageId}/reaction` | Đặt cảm xúc |
| `DELETE` | `/chat/{id}/messages/{messageId}/reaction` | Bỏ cảm xúc |
| `GET` | `/chat/privacy` | Đọc cài đặt nhận hội thoại |
| `PUT` | `/chat/privacy` | Cập nhật cài đặt nhận hội thoại |
| `PUT` | `/chat/blocks/{username}` | Chặn người dùng trong chat |
| `DELETE` | `/chat/blocks/{username}` | Bỏ chặn người dùng |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

| Kênh realtime | Thao tác | Chức năng |
| --- | --- | --- |
| WebSocket `/chat/events` | `chat.send` → `chat.send.result` | Gửi văn bản và nhận xác nhận theo clientId |
| WebSocket `/chat/events` | `chat-message`, `chat-read`, `chat` | Nhận tín hiệu để đồng bộ hội thoại/lịch sử |

## 9. Quyết định kỹ thuật

Dùng cùng nghiệp vụ cho WebSocket và REST giữ kiểm tra quyền nhất quán. clientId chống gửi trùng khi mất xác nhận. Socket tối đa 12 kết nối/user trên instance, kiểm tra JWT khi gửi/nhận; không có broker liên instance trong luồng này. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Request PENDING còn được xử lý để tương thích luồng cũ; hội thoại mới ACCEPTED ngay. Cần kiểm tra reconnect, gửi lặp clientId, bị chặn, người ngoài tải attachment và thu hồi tin.

Bằng chứng test trong repository: `ChatWorkflowE2ETest.java`, `ChatConversationServiceTest.java`, `ChatMessageServiceTest.java`, `ChatPrivacyServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [ChatMessageService.java](../../../backend/src/main/java/com/discuss/discuss/service/chat/ChatMessageService.java)
