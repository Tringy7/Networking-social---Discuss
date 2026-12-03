# COMMUNITY — Cộng đồng và thành viên

## 1. Tổng quan module

Tạo, khám phá, cập nhật cộng đồng; tham gia/rời, duyệt yêu cầu, quản lý moderator và chuyển owner. Phụ thuộc ACCOUNT, MEDIA, NOTIFICATION; cung cấp quyền cho POST, COMMENT và REPORT.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

CommunityService quản lý thông tin; CommunityMemberService quản lý quan hệ thành viên. CommunityAuthorizationService kiểm tra membership/owner/moderator để các module dùng chung chính sách. CategoryService và CommunityRulesService cung cấp phân loại/nội quy. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

Trang khám phá và chi tiết lấy communityService; useCommunityStore giữ dữ liệu dùng chung. Trang chỉnh sửa/quản lý thành viên gửi hành động có tên cộng đồng. UI hiển thị role và joinRequestPending từ phản hồi thay vì tự suy luận việc tham gia đã hoàn tất. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Người dùng chọn tham gia → POST /communities/{name}/members → service kiểm tra trạng thái/visibility → cập nhật membership hoặc yêu cầu chờ → ghi sự kiện outbox → trả role và trạng thái chờ. Staff duyệt yêu cầu bằng PATCH tương ứng; giao diện đồng bộ lại cộng đồng.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as CommunityDetailPage
    participant S as CommunityMemberService
    participant DB as Persistence
    UI->>S: Tham gia cộng đồng
    S->>S: Kiểm tra visibility và trạng thái
    S->>DB: Membership hoặc join request và outbox
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: Role và trạng thái chờ
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Community sở hữu CommunityInfo, CommunityMember và các yêu cầu CommunityJoinRequest; Category phân loại cộng đồng. Tùy chọn thông báo thuộc từng thành viên. Transaction của thao tác thành viên bao gồm sự kiện notification liên quan.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/communities` | Danh sách cộng đồng |
| `POST` | `/communities` | Tạo cộng đồng |
| `GET` | `/communities/default-rules` | Lấy nội quy mặc định |
| `GET` | `/communities/{name}` | Chi tiết cộng đồng |
| `PATCH` | `/communities/{name}` | Cập nhật cộng đồng |
| `PUT` | `/communities/{name}/avatar` | Đổi avatar cộng đồng bằng multipart |
| `PUT` | `/communities/{name}/banner` | Đổi banner cộng đồng bằng multipart |
| `GET` | `/communities/{name}/members` | Danh sách thành viên |
| `POST` | `/communities/{name}/members` | Tham gia hoặc gửi yêu cầu tham gia |
| `DELETE` | `/communities/{name}/members/me` | Rời cộng đồng |
| `DELETE` | `/communities/{communitiesName}/members/{username}` | Loại thành viên khỏi cộng đồng |
| `GET` | `/communities/{name}/join-requests` | Danh sách yêu cầu tham gia |
| `PATCH` | `/communities/{name}/join-requests/{id}` | Chấp nhận hoặc từ chối yêu cầu tham gia |
| `PUT` | `/communities/{communitiesName}/moderators/{username}` | Bổ nhiệm moderator |
| `DELETE` | `/communities/{name}/moderators/{username}` | Gỡ vai trò moderator |
| `PUT` | `/communities/{name}/owner` | Chuyển quyền sở hữu |
| `GET` | `/categories` | Danh sách danh mục |
| `GET` | `/explore` | Khám phá cộng đồng |
| `GET` | `/categories/{slug}/communities` | Cộng đồng theo danh mục |
| `GET` | `/explore/{slug}` | Alias khám phá cộng đồng theo danh mục |
| `GET` | `/explore/search` | Tìm kiếm cộng đồng |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

## 9. Quyết định kỹ thuật

Dùng chính sách quyền tập trung giảm sai khác giữa thao tác bài viết và bình luận. Visibility cộng đồng và role thành viên là hai khái niệm khác nhau; role ADMIN toàn hệ thống không thay thế mọi điều kiện membership. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra cộng đồng private, bị khóa, yêu cầu chờ, chuyển owner và thao tác của thành viên đã rời.

Bằng chứng test trong repository: `CommunityModerationWorkflowE2ETest.java`, `CommunityWorkflowE2ETest.java`, `CommunityMemberMapperTest.java`, `AdminCommunityServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [CommunityMemberService.java](../../../backend/src/main/java/com/discuss/discuss/service/community/CommunityMemberService.java)
