# VOTE — Vote bài viết và bình luận

## 1. Tổng quan module

Thiết lập UP/DOWN hoặc xóa vote trên bài và bình luận. Đây là năng lực nằm trong PostService/CommentService, không có VoteController hay worker riêng.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

Service khóa đối tượng, kiểm tra quyền đọc rồi tìm vote theo cặp user/target. Tạo mới, đổi voteType hoặc xóa; flush trước khi dựng response để số liệu trả về phản ánh thay đổi. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

VoteControl và CommentVotes gọi action của usePostStore; postService/commentService gửi PUT hoặc DELETE. UI nhận lại DTO của mục tiêu để cập nhật điểm và trạng thái vote cá nhân. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Chọn UP → PUT /posts/{id}/vote với voteType → khóa bài và kiểm tra quyền → upsert vote → trả PostResponseDTO. Đổi DOWN cập nhật bản ghi; bỏ chọn gọi DELETE. REPUTATION đọc lại các vote đủ điều kiện khi hồ sơ được truy vấn.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as VoteControl
    participant S as PostService
    participant DB as Persistence
    UI->>S: PUT voteType
    S->>S: Khóa bài và kiểm tra quyền
    S->>DB: PostVote
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: PostResponseDTO sau flush
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

PostVote và CommentVote liên kết người vote với đối tượng. Không ghi điểm reputation vào User trong luồng này. Xem ràng buộc cụ thể trong entity; transaction và khóa ở service bảo vệ quá trình cập nhật cùng mục tiêu.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `PUT` | `/posts/{id}/vote` | Thiết lập vote bài viết, body voteType: UP hoặc DOWN |
| `DELETE` | `/posts/{id}/vote` | Bỏ vote bài viết |
| `PUT` | `/comments/{id}/vote` | Thiết lập vote bình luận, body voteType: UP hoặc DOWN |
| `DELETE` | `/comments/{id}/vote` | Bỏ vote bình luận |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Đây là API của các controller miền liên quan; module không có controller độc lập cho toàn bộ năng lực này.

## 9. Quyết định kỹ thuật

PUT biểu diễn trạng thái mong muốn, tránh nhân đôi vote khi gửi lại. Khóa đối tượng đơn giản hóa nhất quán nhưng bài có nhiều tương tác có thể chịu tranh chấp khóa. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai trong POST/COMMENT. Cần kiểm tra gửi lặp, đổi chiều, xóa vote không tồn tại và vote lên nội dung không còn được phép đọc.

Bằng chứng test trong repository: `PostWorkflowE2ETest.java`, `PostTest.java`, `AdminPostServiceTest.java`, `PostAttachmentServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [PostService.java](../../../backend/src/main/java/com/discuss/discuss/service/post/PostService.java)
