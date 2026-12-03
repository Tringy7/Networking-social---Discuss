# ACCOUNT — Hồ sơ và quyền riêng tư

## 1. Tổng quan module

Tách hồ sơ cá nhân với hồ sơ công khai; cập nhật thông tin, avatar/banner và quyền hiển thị ngày sinh, vị trí. Phụ thuộc AUTH, MEDIA và REPUTATION.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

UserProfileService đọc/sửa hồ sơ của người hiện tại; UserPrivacyService cập nhật quyền riêng tư. PublicUserProfileService ghép user, profile, privacy và reputation trước khi mapper tạo DTO công khai. Ngày sinh/vị trí bị lọc ở backend trước khi trả về. DTO thực hiện validation đầu vào ở các điểm có @Valid; kiểm tra actor/quyền/trạng thái vẫn thuộc service. Repository chịu trách nhiệm truy vấn và persistence, không phải nơi giao diện quyết định quyền. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

UserProfilePage tải bằng username; EditProfilePage và PrivacySettingsPage dùng userService/useAuthStore. Service chuyển DTO thành User của UI, đổi ID thành chuỗi và ánh xạ avatar/banner. Không dùng dữ liệu /users/me để dựng hồ sơ của người khác. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Mở /u/:username → GET /users/by-username/{username} → tải profile và privacy → tính reputation → trả DTO đã lọc → UI hiển thị hồ sơ. Cập nhật cá nhân đi PATCH /users/me/profile; backend xác định chủ thể từ phiên, không nhận userId tùy ý từ form.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

```mermaid
sequenceDiagram
    participant UI as UserProfilePage
    participant S as PublicUserProfileService
    participant DB as Persistence
    UI->>S: GET hồ sơ theo username
    S->>S: Lọc privacy và tính reputation
    S->>DB: User, profile, privacy và vote
    DB-->>S: Kết quả trong transaction tương ứng
    S-->>UI: DTO công khai đã lọc
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

User liên kết UserProfile và UserPrivacySettings. Đọc công khai dùng transaction read-only. displayName tối đa 50, bio 500, location 100 ký tự; dateOfBirth phải ở quá khứ. Ngày sinh công khai có định dạng dd/MM/yyyy; không mặc định đây là ISO date của form chỉnh sửa.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/users/me` | Đọc thông tin tài khoản hiện tại |
| `GET` | `/users/by-username/{username}` | Đọc hồ sơ công khai theo username |
| `PATCH` | `/users/me/profile` | Cập nhật hồ sơ cá nhân |
| `PATCH` | `/users/me/settings/privacy` | Cập nhật quyền hiển thị ngày sinh/vị trí |
| `PUT` | `/users/me/avatar` | Đổi avatar, multipart với field file |
| `PUT` | `/users/me/banner` | Đổi banner, multipart với field file |
| `GET` | `/users/me/communities/owned` | Cộng đồng do người hiện tại sở hữu |
| `GET` | `/users/me/communities/joined` | Cộng đồng người hiện tại đã tham gia |
| `GET` | `/users/search` | Tìm người dùng theo query q |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md). Các alias `/user/me`, `/user/{username}` và đường dẫn `/user/me/...` tương ứng vẫn tồn tại; API privacy dùng `/users/me/settings/privacy`.

## 9. Quyết định kỹ thuật

Hai DTO công khai/cá nhân giúp tránh lộ email và trường riêng tư. Tính reputation khi đọc giữ kết quả theo dữ liệu hợp lệ hiện tại nhưng tăng số truy vấn tổng hợp. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Đã triển khai. Cần kiểm tra thiếu profile/privacy, user không tồn tại, cập nhật ngày sinh không hợp lệ và quyền riêng tư sau khi tải lại.

Bằng chứng test trong repository: `UserProfileWorkflowE2ETest.java`, `UniqueUsernameValidatorTest.java`, `AdminUserServiceTest.java`, `PublicUserProfileServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [PublicUserProfileService.java](../../../backend/src/main/java/com/discuss/discuss/service/user/PublicUserProfileService.java)
