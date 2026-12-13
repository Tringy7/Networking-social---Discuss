# COMMENT — Bình luận và trả lời

## 1. Tổng quan module

Bình luận dưới bài viết, trả lời, chỉnh sửa, xóa và vote. Phụ thuộc POST để kiểm tra bài khả dụng, COMMUNITY để kiểm tra quyền và NOTIFICATION để báo tác giả/người được trả lời.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

CommentService thực hiện thay đổi; CommentQueryService đọc; CommentSupport kiểm tra điều kiện và dựng dữ liệu; CommentAttachmentService xử lý tệp. Controller hỗ trợ JSON/multipart, còn danh sách theo bài nằm tại /posts/{postId}/comments. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

CommentSection dùng usePostStore và commentService; các thành phần vote và attachment tách riêng. parentId liên kết câu trả lời; UI dựng luồng từ dữ liệu bình luận thay vì gọi API riêng cho từng cấp. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Người dùng gửi bình luận → backend kiểm tra bài và quyền comment → kiểm tra parent khi có → lưu bình luận/media và outbox → trả CommentResponseDTO → store cập nhật thảo luận. Worker gửi thông báo cho tác giả bài và tác giả bình luận cha, loại người tự tương tác.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as CommentSection
    participant S as CommentService
    participant DB as Persistence
    UI->>S: postId, parentId và nội dung
    S->>S: Kiểm tra quyền và parent
    S->>DB: Comment, attachment và outbox
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: CommentResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Comment thuộc Post/User và có liên kết parentComment; attachment và vote thuộc bình luận. DTO yêu cầu postId dương, parentId dương nếu có, content tối đa 10000 ký tự. Điều kiện nội dung/media và parent được kiểm tra thêm ở nghiệp vụ, không chỉ dựa vào annotation.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/posts/{postId}/comments` | Danh sách bình luận của bài |
| `POST` | `/comments` | Tạo bình luận/trả lời, hỗ trợ JSON hoặc multipart |
| `PATCH` | `/comments/{id}` | Chỉnh sửa bình luận |
| `DELETE` | `/comments/{id}` | Xóa bình luận |
| `PUT` | `/comments/{id}/vote` | Thiết lập vote bình luận |
| `DELETE` | `/comments/{id}/vote` | Bỏ vote bình luận |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

## 9. Quyết định kỹ thuật

Giữ quan hệ cha giúp trả lời có ngữ cảnh. Bình luận và sự kiện được lưu cùng transaction; nội dung bị xóa/ẩn phải được xem xét khi tổng hợp reputation và tạo thông báo. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra parent khác bài, bài đã xóa, file lỗi, tác giả tự trả lời và quyền sửa/xóa của staff.

Bằng chứng test trong repository: `CommentWorkflowE2ETest.java`, `CommentQueryServiceTest.java`, `CommentServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [CommentService.java](../../../backend/src/main/java/com/discuss/discuss/service/comment/CommentService.java)
