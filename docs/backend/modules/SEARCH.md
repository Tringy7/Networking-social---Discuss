# SEARCH — Tìm kiếm theo miền dữ liệu

## 1. Tổng quan module

Tìm người dùng, bài viết và cộng đồng. Mỗi miền giữ điều kiện tìm kiếm và quyền dữ liệu của mình; chưa thấy search engine độc lập trong luồng đã kiểm tra.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

UserSearchService dùng specification/repository; PostQueryService ghép matchesText với visibleTo; khám phá cộng đồng dùng CommunityService/specification. Không có một SearchService tổng hợp mọi miền ở backend. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

SearchResultsPage lấy query và gọi userService, postService, communityService theo nhóm kết quả. Service chuẩn hóa dữ liệu để các component kết quả hiển thị; API tìm người dùng hiện tải trang đầu và các trang còn lại để ghép danh sách. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Nhập từ khóa → trang cập nhật query → service gửi GET theo miền → backend áp bộ lọc và phân trang → trả dữ liệu → UI hiện nhóm kết quả/trống/lỗi. Bài viết private ngoài quyền phải bị lọc tại truy vấn trước khi phân trang.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as SearchResultsPage
    participant S as PostQueryService
    participant DB as Persistence
    UI->>S: GET posts với q
    S->>S: Lọc visibility và nội dung
    S->>DB: Post và PostContent
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: PageResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Không sở hữu entity tìm kiếm riêng. POST tìm LIKE trên title/Markdown, chuyển lowercase và escape !, % và _. Kết quả dùng các DTO miền, không có response chung cho tất cả kiểu dữ liệu.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/users/search` | Tìm người dùng theo q, page, size |
| `GET` | `/posts` | Tìm bài theo q kết hợp tab và phân trang |
| `GET` | `/communities?filter=...` | Tìm kiếm/lọc cộng đồng |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Đây là API của các controller miền liên quan; module không có controller độc lập cho toàn bộ năng lực này.

## 9. Quyết định kỹ thuật

Tìm bằng SQL giữ triển khai đơn giản nhưng LIKE có thể tốn chi phí khi dữ liệu lớn. Elasticsearch/full-text là phương án cải tiến, chưa phải kiến trúc đang dùng. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai theo miền. Cần kiểm tra ký tự wildcard, từ khóa trống, không lộ bài private và tránh kết quả cũ ghi đè khi đổi query.

Bằng chứng test trong repository: `UserProfileWorkflowE2ETest.java`, `UniqueUsernameValidatorTest.java`, `AdminUserServiceTest.java`, `PublicUserProfileServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [PostSpecifications.java](../../../backend/src/main/java/com/discuss/discuss/service/post/PostSpecifications.java)
