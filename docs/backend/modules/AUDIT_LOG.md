# AUDIT_LOG — Nhật ký hoạt động quản trị

## 1. Tổng quan module

Lưu dấu thao tác quản trị/kiểm duyệt tại các điểm nghiệp vụ có gọi ActivityLogService. ADMIN đọc nhật ký; không phải access log HTTP hay cơ chế audit tự động mọi thay đổi entity.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

ActivityLogService nhận action/targetType/targetId/note và actor từ phiên hoặc luồng review. Phương thức ghi yêu cầu transaction MANDATORY; AdminActivityLogService/controller cung cấp danh sách có lọc và phân trang. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

Trang nhật ký admin dùng API /admin/activity-logs qua service quản trị. UI đọc dữ liệu, không có thao tác tạo log tùy ý cho người dùng. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Staff quyết định report → ReportReviewService cập nhật báo cáo/mục tiêu → ActivityLogService ghi actor và quyết định trong cùng transaction → commit → trang admin có thể truy vấn lịch sử. Nếu transaction rollback, bản ghi audit trong transaction đó cũng rollback.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as Trang nhật ký
    participant S as AdminActivityLogService
    participant DB as Persistence
    UI->>S: GET bộ lọc và page
    S->>S: Kiểm tra ADMIN
    S->>DB: AdminActivityLog
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: PageResponseDTO
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

AdminActivityLog liên kết actor và định danh mục tiêu bằng type/ID; repository lọc actorUserId, action, targetType. Đây là dữ liệu điều tra nghiệp vụ, không tự chứng minh chống sửa đổi hay lưu trữ bất biến.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/admin/activity-logs` | Lọc theo actorUserId, action, targetType và phân trang |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

## 9. Quyết định kỹ thuật

Ghi cùng transaction bảo đảm nhật ký phản ánh thao tác đã commit. Đổi lại lần thử bị rollback không có audit nghiệp vụ; log vận hành là kênh khác. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai các lời gọi ghi log có chọn lọc. Cần kiểm tra actor đúng, rollback đồng thời và quyền đọc admin; mở rộng độ phủ audit là cải tiến cần đánh giá từng luồng.

Bằng chứng test trong repository: Xem bộ test theo miền trong backend/src/test; chưa xác định test riêng cho năng lực này.. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [ActivityLogService.java](../../../backend/src/main/java/com/discuss/discuss/service/audit/ActivityLogService.java)
