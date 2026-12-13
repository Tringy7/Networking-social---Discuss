# MEDIA — Lưu trữ và xử lý media

## 1. Tổng quan module

Xử lý avatar/banner, ảnh/video bài/bình luận và attachment chat bằng MinIO. Module được gọi từ nghiệp vụ; không có API upload chung công khai độc lập trong danh sách controller hiện tại.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

ImageService gắn media vào chủ thể; MediaStorageService điều phối xử lý/lưu; ImageProcessingService kiểm tra kích thước byte/pixel, chất lượng và giới hạn song song; MinioService thực hiện object API và URL. AttachmentMediaService xử lý attachment chat. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

Form dùng FormData, service gửi tên field theo controller. API client để trình duyệt tự đặt boundary. Kiểm tra dung lượng ở client hỗ trợ trải nghiệm; backend vẫn kiểm tra tệp trước khi lưu. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Chọn avatar → PUT /users/me/avatar field file → backend lấy chủ thể từ phiên → xử lý ảnh → lưu object → cập nhật profile → trả hồ sơ. Với bài/chat, metadata được gắn trong transaction của nghiệp vụ; URL tải attachment chat đi qua endpoint kiểm tra quyền.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Form avatar
    participant S as ImageService
    participant DB as Persistence
    UI->>S: PUT multipart file
    S->>S: Xử lý ảnh và ghi MinIO
    S->>DB: Metadata UserProfile
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: UserInfoResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

MySQL giữ objectKey/metadata; byte nằm trong MinIO. Hai hệ lưu trữ không có transaction phân tán: mã sử dụng callback sau commit/rollback để xóa object phù hợp. Không gọi đây là atomic commit giữa MySQL và MinIO.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `PUT` | `/users/me/avatar` | Upload avatar cá nhân, multipart file |
| `PUT` | `/users/me/banner` | Upload banner cá nhân, multipart file |
| `PUT` | `/communities/{name}/avatar` | Upload avatar cộng đồng |
| `PUT` | `/communities/{name}/banner` | Upload banner cộng đồng |
| `POST` | `/posts` | Tạo bài có media, multipart post và files |
| `PATCH` | `/posts/{id}` | Cập nhật bài có media, multipart post và files |
| `POST` | `/comments` | Tạo bình luận có media bằng multipart |
| `POST` | `/chat/{id}/messages` | Gửi attachment chat bằng multipart |
| `GET` | `/chat/{id}/messages/{messageId}/attachments/{attachmentId}` | Truy cập/tải attachment sau kiểm tra quyền |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Đây là API của các controller miền liên quan; module không có controller độc lập cho toàn bộ năng lực này.

## 9. Quyết định kỹ thuật

Tách xử lý ảnh khỏi storage giúp dùng chung quy tắc và thay storage dễ hơn. Callback bù trừ giảm object mồ côi nhưng lỗi mạng khi xóa vẫn cần theo dõi; chưa có bằng chứng job đối soát toàn bộ bucket. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra tệp giả MIME, pixel lớn, rollback sau upload, tải attachment trái quyền và MinIO không khả dụng.

Bằng chứng test trong repository: `MediaWorkflowE2ETest.java`, `AttachmentMediaServiceTest.java`, `MediaStorageServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [ImageService.java](../../../backend/src/main/java/com/discuss/discuss/service/media/ImageService.java)
