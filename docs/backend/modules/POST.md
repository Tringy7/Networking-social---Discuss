# POST — Bài viết, bảng tin và xếp hạng

## 1. Tổng quan module

Tạo/sửa/xóa mềm/khôi phục bài, lưu bài, ghim và truy vấn bảng tin. Vote được mô tả ở VOTE; media ở MEDIA. Bảng tin và Trending là chế độ truy vấn của POST, không phải dịch vụ độc lập.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

PostService điều phối ghi, PostQueryService đọc và PostSpecifications ghép điều kiện SQL. PostSupport dùng chung kiểm tra quyền và dựng response; PostAttachmentService xử lý liên kết media. Tạo bài yêu cầu membership trong cộng đồng đang hoạt động và ghi outbox trong cùng transaction. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

HomePage, PostDetailPage và CreatePostPage dùng usePostStore/postService. PostCard và VoteControl nhận dữ liệu/hành động từ trang hoặc store. Markdown được render bằng react-markdown; ID và DTO được chuẩn hóa ở service. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Form gửi communityName, title, type, content, media → POST /posts (JSON hoặc multipart) → kiểm tra quyền và dữ liệu → lưu Post/PostContent/media → ghi POST_CREATED → trả PostResponseDTO. Sửa chỉ dành cho tác giả và không được đổi cộng đồng. Xóa chuyển trạng thái, có thông tin người xóa để kiểm soát khôi phục.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as CreatePostPage
    participant S as PostService
    participant DB as Persistence
    UI->>S: Bài viết và media
    S->>S: Kiểm tra membership
    S->>DB: Post, content, media và outbox
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: PostResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Post thuộc User và Community; PostContent giữ tiêu đề/Markdown, PostMedia giữ metadata tệp. title tối đa 300, content 50000, media 20 phần tử. Hiện chỉ chấp nhận type TEXT và phải có nội dung hoặc media. Các thao tác vote/save/xóa dùng khóa bài trong transaction.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/posts` | Bảng tin; query tab, page, size, q |
| `POST` | `/posts` | Tạo bài, hỗ trợ JSON hoặc multipart |
| `GET` | `/posts/{id}` | Chi tiết bài viết |
| `PATCH` | `/posts/{id}` | Cập nhật bài, hỗ trợ JSON hoặc multipart |
| `DELETE` | `/posts/{id}` | Xóa mềm bài viết |
| `GET` | `/posts/trash` | Danh sách bài trong thùng rác |
| `POST` | `/posts/{id}/restore` | Khôi phục bài của người dùng theo quyền |
| `GET` | `/posts/saved` | Danh sách bài đã lưu |
| `PUT` | `/posts/{id}/save` | Lưu bài |
| `DELETE` | `/posts/{id}/save` | Bỏ lưu bài |
| `PUT` | `/posts/{id}/pin` | Ghim bài |
| `DELETE` | `/posts/{id}/pin` | Bỏ ghim bài |
| `PUT` | `/posts/{id}/vote` | Thiết lập vote UP/DOWN |
| `DELETE` | `/posts/{id}/vote` | Bỏ vote |
| `GET` | `/communities/{name}/posts` | Danh sách bài trong cộng đồng |
| `GET` | `/users/{username}/posts` | Danh sách bài theo tác giả |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

## 9. Quyết định kỹ thuật

Xếp hạng thực hiện trong SQL trước phân trang. popular dùng tổng UP trừ DOWN; trending chỉ lấy cộng đồng public trong 7 ngày và dùng max(netVotes,0)/(max(ageHours,0)+2)^1.5, sau đó xét bình luận hợp lệ khi netVotes dương và thời gian/ID. Tab for-you không có mô hình học máy: truy vấn hiện dùng phạm vi bài được phép đọc. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai CRUD, bảng tin và xếp hạng; cá nhân hóa theo ML chưa triển khai trong luồng này. Cần kiểm tra private community, sửa khác cộng đồng, khôi phục sau kiểm duyệt và thứ tự trước phân trang.

Bằng chứng test trong repository: `PostWorkflowE2ETest.java`, `PostTest.java`, `AdminPostServiceTest.java`, `PostAttachmentServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [PostService.java](../../../backend/src/main/java/com/discuss/discuss/service/post/PostService.java)
