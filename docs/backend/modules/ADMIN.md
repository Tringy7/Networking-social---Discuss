# ADMIN — Quản trị hệ thống

## 1. Tổng quan module

Thống kê, quản lý user/community/category/post/report, cấu hình uy tín và tra cứu audit. Quyền ADMIN toàn hệ thống tách khỏi owner/moderator cộng đồng.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

SecurityConfiguration chặn /admin/** theo role ADMIN; service quản trị tiếp tục ủy quyền nghiệp vụ sang các miền tương ứng. ActivityLogService lưu dấu thao tác ở những luồng có gọi ghi log; không giả định mọi request admin được audit tự động. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

adminRoutes dùng layout riêng; các trang quản lý gọi admin*Service. useAdminQuery/useAdminResource chia sẻ tải dữ liệu/phân trang/hành động. Service JavaScript và TypeScript cùng tồn tại; không coi frontend đã chuyển hoàn toàn sang TypeScript. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Admin chọn khóa user hoặc community → PATCH /admin/.../lock → kiểm tra quyền → đổi trạng thái bằng service tương ứng → ghi log nếu luồng triển khai có gọi → UI tải lại dòng/danh sách. Với report, quyết định còn tạo outbox thông báo.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Trang quản trị
    participant S as AdminCommunityService
    participant DB as Persistence
    UI->>S: PATCH khóa cộng đồng
    S->>S: Kiểm tra ADMIN và đổi trạng thái
    S->>DB: Community
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: Kết quả thao tác
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Không có database quản trị tách riêng: admin thay đổi entity do miền nghiệp vụ sở hữu. AdminActivityLog lưu người thực hiện, hành động và mục tiêu. GET /admin/stats dùng wrapper data, khác DTO trực tiếp của nhiều endpoint.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/admin/stats` | Thống kê tổng quan |
| `GET` | `/admin/users` | Danh sách người dùng |
| `GET` | `/admin/users/search` | Tìm kiếm người dùng |
| `GET` | `/admin/users/{userId}` | Chi tiết người dùng |
| `PATCH` | `/admin/users/{userId}/lock` | Khóa tài khoản |
| `PATCH` | `/admin/users/{userId}/unlock` | Mở khóa tài khoản |
| `GET` | `/admin/communities` | Danh sách cộng đồng |
| `GET` | `/admin/communities/search` | Tìm kiếm cộng đồng |
| `GET` | `/admin/communities/{communityId}` | Chi tiết cộng đồng |
| `PATCH` | `/admin/communities/{communityId}/lock` | Khóa cộng đồng |
| `PATCH` | `/admin/communities/{communityId}/unlock` | Mở khóa cộng đồng |
| `GET` | `/admin/posts` | Danh sách bài phục vụ kiểm duyệt |
| `GET` | `/admin/posts/search` | Tìm bài phục vụ kiểm duyệt |
| `GET` | `/admin/posts/{id}` | Chi tiết bài phục vụ kiểm duyệt |
| `DELETE` | `/admin/posts/{id}` | Xóa bài bằng quyền admin |
| `PATCH` | `/admin/posts/{id}/restore` | Khôi phục bài bị gỡ do kiểm duyệt |
| `GET` | `/admin/categories` | Danh sách danh mục |
| `POST` | `/admin/categories` | Tạo danh mục |
| `PATCH` | `/admin/categories/{id}` | Sửa danh mục |
| `DELETE` | `/admin/categories/{id}` | Xóa danh mục |
| `GET` | `/admin/reports` | Danh sách báo cáo |
| `GET` | `/admin/reports/{type}/{reportId}` | Chi tiết báo cáo |
| `GET` | `/admin/reports/{type}/{reportId}/target` | Mục tiêu/bằng chứng báo cáo |
| `PATCH` | `/admin/reports/{type}/{reportId}/resolve` | Xử lý báo cáo |
| `PATCH` | `/admin/reports/{type}/{reportId}/reject` | Từ chối báo cáo |
| `GET` | `/admin/reputation/thresholds` | Đọc ngưỡng uy tín |
| `PUT` | `/admin/reputation/thresholds` | Cập nhật ngưỡng uy tín |
| `GET` | `/admin/activity-logs` | Tra cứu nhật ký hoạt động |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

## 9. Quyết định kỹ thuật

Tái sử dụng service miền giảm việc bỏ qua quy tắc khi thao tác từ admin. Route guard frontend phục vụ điều hướng; bảo vệ dữ liệu vẫn ở backend. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra user thường gọi /admin, lọc/phân trang, khóa tài khoản và tác động đến phiên hoặc nội dung liên quan.

Bằng chứng test trong repository: `AdminWorkflowE2ETest.java`, `AdminCommunityServiceTest.java`, `AdminPostServiceTest.java`, `AdminReportServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [AdminCommunityService.java](../../../backend/src/main/java/com/discuss/discuss/service/admin/AdminCommunityService.java)
