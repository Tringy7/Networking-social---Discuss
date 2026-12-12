# REPORT — Báo cáo và xử lý vi phạm

## 1. Tổng quan module

Báo cáo POST, COMMENT, COMMUNITY và MESSAGE; tra cứu báo cáo cá nhân; xử lý theo phạm vi cộng đồng hoặc toàn hệ thống. Phụ thuộc CHAT cho bằng chứng tin nhắn, AUDIT_LOG và NOTIFICATION.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

ReportService kiểm tra mục tiêu, báo cáo trùng và lưu báo cáo. Các query service tách phạm vi đọc. ReportReviewService kiểm tra trạng thái PENDING, quyền staff, hành động kiểm duyệt, ghi activity log và outbox. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

useReportStore gửi form báo cáo; MyReportsPage xem lịch sử. CommunityModerationPage và trang admin gửi quyết định và ghi chú. Dữ liệu vi phạm không được truy cập chỉ vì client biết targetId. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Gửi targetType/targetId/reason/description → POST /reports → xác thực khả năng báo cáo và trùng lặp → lưu báo cáo + outbox → staff nhận thông báo. Staff resolve/reject → backend kiểm tra PENDING và phạm vi → cập nhật mục tiêu theo hành động → audit + thông báo người báo cáo.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Form báo cáo
    participant S as ReportService
    participant DB as Persistence
    UI->>S: targetType, targetId và reason
    S->>S: Kiểm tra mục tiêu và trùng lặp
    S->>DB: Report và OutboxEvent
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: ReportResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Các báo cáo bài/bình luận/cộng đồng có entity riêng; ChatMessageReport chứa dữ liệu báo cáo tin nhắn. targetId dương, description tối đa 2000; reason OTHER yêu cầu mô tả không trống. Review và ghi log nằm trong transaction nghiệp vụ.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/reports` | Tạo báo cáo POST/COMMENT/COMMUNITY/MESSAGE |
| `GET` | `/reports/me` | Báo cáo do người hiện tại gửi |
| `GET` | `/communities/{name}/reports` | Danh sách báo cáo trong phạm vi cộng đồng |
| `GET` | `/reports/community/{name}/posts` | Báo cáo bài viết của cộng đồng |
| `GET` | `/reports/community/{name}/comments` | Báo cáo bình luận của cộng đồng |
| `PATCH` | `/communities/{name}/reports/{type}/{reportId}/resolve` | Xử lý báo cáo trong cộng đồng |
| `PATCH` | `/communities/{name}/reports/{type}/{reportId}/reject` | Từ chối báo cáo trong cộng đồng |
| `GET` | `/admin/reports` | Danh sách báo cáo cho admin |
| `GET` | `/reports/posts` | Danh sách báo cáo bài viết qua controller quản trị |
| `GET` | `/reports/comments` | Danh sách báo cáo bình luận qua controller quản trị |
| `GET` | `/reports/communities` | Danh sách báo cáo cộng đồng qua controller quản trị |
| `GET` | `/admin/reports/{type}/{reportId}` | Chi tiết báo cáo |
| `GET` | `/admin/reports/{type}/{reportId}/target` | Dữ liệu mục tiêu/bằng chứng phục vụ kiểm duyệt |
| `PATCH` | `/admin/reports/{type}/{reportId}/resolve` | Admin xử lý báo cáo |
| `PATCH` | `/admin/reports/{type}/{reportId}/reject` | Admin từ chối báo cáo |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Hai operation review cộng đồng còn có alias `/reports/community/{name}/{type}/{reportId}/resolve` và `/reject`. Các route `/reports/posts`, `/reports/comments`, `/reports/communities` thuộc controller quản trị dù không có prefix `/admin`.

## 9. Quyết định kỹ thuật

Tách đọc theo phạm vi giảm lộ dữ liệu báo cáo. Quyết định phải dựa vào loại mục tiêu và trạng thái hiện tại; UI không được coi mọi loại report có cùng cấu trúc mục tiêu. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra xử lý hai lần, staff sai cộng đồng, báo cáo trùng và bằng chứng tin nhắn sau thu hồi.

Bằng chứng test trong repository: `ReportWorkflowE2ETest.java`, `AdminReportServiceTest.java`, `ReportReviewServiceTest.java`, `ReportServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [ReportReviewService.java](../../../backend/src/main/java/com/discuss/discuss/service/report/ReportReviewService.java)
