# REPUTATION — Điểm và hạng uy tín

## 1. Tổng quan module

Tổng hợp uy tín từ vote của nội dung hợp lệ và xác định hạng. Cấu hình ngưỡng do ADMIN quản lý; ACCOUNT đưa kết quả vào hồ sơ.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

UserReputationService đếm vote qua PostVoteRepository/CommentVoteRepository và đọc ReputationSettings. PublicUserProfileService gọi khi dựng hồ sơ; không có sự kiện tăng/giảm điểm được xử lý bằng outbox. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

UI nhận reputation trong DTO hồ sơ và ánh xạ score thành karma. Trang admin dùng endpoint ngưỡng; không tự tính điểm từ danh sách bài đã tải ở client. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Mở hồ sơ → backend đếm vote của người khác trên bài PUBLISHED, bình luận VISIBLE, thuộc cộng đồng ACTIVE → tính score → đọc ngưỡng → trả score/rank/hasReputationBadge. Thay đổi vote hoặc trạng thái nội dung ảnh hưởng lần đọc kế tiếp.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as PublicUserProfileService
    participant S as UserReputationService
    participant DB as Persistence
    UI->>S: Đọc reputation theo userId
    S->>S: Đếm vote hợp lệ và tra ngưỡng
    S->>DB: Vote và ReputationSettings
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: score, rank và badge
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

Công thức: 2×postUp − postDown + commentUp − commentDown. Loại self-vote. Bình luận còn yêu cầu bài cha PUBLISHED. ReputationSettings giữ ngưỡng contributor/trusted/highlyTrusted, mặc định 50/150/400; badge khi score đạt trusted.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/users/me` | Nhận reputation trong hồ sơ cá nhân |
| `GET` | `/users/by-username/{username}` | Nhận reputation trong hồ sơ công khai |
| `GET` | `/admin/reputation/thresholds` | Đọc ngưỡng các hạng uy tín |
| `PUT` | `/admin/reputation/thresholds` | Cập nhật contributor, trusted, highlyTrusted |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Đây là API của các controller miền liên quan; module không có controller độc lập cho toàn bộ năng lực này.

## 9. Quyết định kỹ thuật

Tổng hợp lúc đọc tránh đồng bộ một bộ đếm riêng khi nội dung bị ẩn/khôi phục. Đổi lại việc xem nhiều hồ sơ có thể tăng chi phí count; cache chỉ là đề xuất nếu đo đạc cho thấy cần. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai tính điểm và cấu hình ngưỡng. Cần kiểm tra self-vote, cộng đồng bị khóa, bình luận ẩn và giá trị đúng tại ranh giới các hạng.

Bằng chứng test trong repository: `ReputationWorkflowE2ETest.java`, `UserProfileWorkflowE2ETest.java`, `UniqueUsernameValidatorTest.java`, `AdminReputationServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [UserReputationService.java](../../../backend/src/main/java/com/discuss/discuss/service/user/UserReputationService.java)
