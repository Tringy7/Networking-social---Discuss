# AUTH — Xác thực và phiên

## 1. Tổng quan module

Quản lý đăng ký, xác minh email, đăng nhập thường/Google, OTP đổi hoặc đặt lại mật khẩu, refresh và thu hồi phiên. Redis giữ OTP; MySQL giữ tài khoản và phiên.

## 2. Kiến trúc và thiết kế

**Backend:** module phối hợp service miền, persistence và các miền phụ thuộc nêu ở tổng quan; quy tắc cụ thể nằm ở mục 3 và 7.

**Frontend:** page/component khởi tạo thao tác; store/hook và API service chuyển dữ liệu giữa UI và backend như mục 4.

## 3. Triển khai backend

`AuthController` xử lý đăng ký, xác minh email và đăng nhập; `PasswordController` xử lý khôi phục/đổi mật khẩu; `AuthProviderController` liên kết/gỡ Google; `AuthSessionController` liệt kê và thu hồi phiên. Controller nhận DTO và ánh xạ HTTP, còn quy tắc nghiệp vụ thuộc service. `LocalAuthService` phối hợp xác thực mật khẩu/email; `SocialAuthService` xác minh credential, tìm/tạo tài khoản social và cấp phiên; `GoogleAccountLinkService` gắn hoặc gỡ email Google; `TokenService` quản lý phiên; JWT decoder kiểm tra phiên qua `SessionTokenValidator`. Factory hiện chỉ đăng ký `GoogleAuthProvider`, nên Google là provider social đang được hỗ trợ. OTP và token đặt lại mật khẩu không dùng như access token. DTO validation chạy ở các điểm có `@Valid`; service kiểm tra actor/quyền/trạng thái. Repository chịu trách nhiệm truy vấn và persistence. Quy tắc dữ liệu và transaction riêng của module được trình bày ở mục 7.

## 4. Triển khai frontend

Trang đăng nhập/đăng ký và các trang OTP gọi authService qua useAuthStore. App đợi initializeSession trước khi dựng route; ProtectedRoute dựa trên trạng thái phiên. API client chia sẻ refreshPromise để nhiều request hết hạn không đồng thời refresh. Loading của route dùng Suspense; loading nghiệp vụ, dữ liệu trống và lỗi do trang/store tương ứng xử lý. Không suy ra mọi trang có cùng cơ chế retry hay optimistic update. Lỗi HTTP được API client chuyển thành ApiError để caller hiển thị hoặc gắn vào form.

## 5. Tương tác thành phần

UI khởi tạo thao tác bằng dữ liệu form/ID; service frontend chuyển sang HTTP (chat văn bản có WebSocket). Controller chuyển request đã binding cho service; service áp quy tắc ở mục 3 và gọi persistence/hạ tầng. DTO hoặc sự kiện thay đổi quay lại UI; UI cập nhật state hoặc tải lại dữ liệu. Xem trình tự riêng ở mục 6 và [luồng xuyên module](../../integration/CROSS_MODULE_WORKFLOWS.md).

## 6. Quy trình nghiệp vụ

Người dùng gửi username/password → xác thực và phát cookie → frontend tải /users/me → store cập nhật user → route được bảo vệ có thể hiển thị. Sai mật khẩu, tài khoản chưa đủ điều kiện hoặc refresh bị thu hồi phải giữ trạng thái lỗi; không coi cờ localStorage là bằng chứng đăng nhập.

Tiền điều kiện là phiên hợp lệ cho thao tác được bảo vệ và tài nguyên còn ở trạng thái cho phép. Nếu không đáp ứng, backend trả lỗi thay vì thực hiện chuyển trạng thái; UI cần giữ dữ liệu nhập và phản ánh lỗi. Không tự động coi lỗi mạng là thao tác chắc chắn chưa commit.

Google OAuth có hai trường hợp. Khi user local đang đăng nhập liên kết Google trong Settings, backend xác minh ID token, lấy email Google đã xác minh, kiểm tra email chưa gắn với user khác rồi lưu vào `users.google_email`; bước này không gửi OTP email. Khi đăng nhập Google, backend tra `google_email` trước và cấp phiên cho đúng user DISCUSS đã liên kết. Đăng ký lần đầu bằng Google tạo user ACTIVE với `email` và `google_email` cùng bằng email đã xác minh. Nếu email Google chỉ trùng `users.email` của một tài khoản LOCAL chưa liên kết, backend từ chối đăng nhập social; user cần đăng nhập local rồi chủ động liên kết Google. Không tự gộp tài khoản chỉ bằng email trùng.

```mermaid
sequenceDiagram
    participant UI as Auth store
    participant S as Authentication services
    participant DB as MySQL
    participant R as Redis
    UI->>S: Credentials or verified Google credential
    S->>DB: Resolve account / save account and session
    S->>R: Read/write OTP or reset token when applicable
    S-->>UI: Auth response and HttpOnly cookies
```


## 7. Cơ sở dữ liệu và dòng dữ liệu

User (bao gồm `email`, `google_email`, `provider`, password hash), AuthSession, RefreshToken là dữ liệu bền vững; OTP và token khôi phục mật khẩu nằm trong Redis. Với tài khoản Google, `email` và `google_email` đều được lưu; với tài khoản local liên kết Google, `email` chính không đổi và `google_email` lưu địa chỉ Google. `google_email` là unique. JWT được gửi bằng cookie HttpOnly; frontend chỉ lưu cờ khôi phục phiên. Thay đổi phiên phải vô hiệu hóa phản hồi đang chờ từ phiên cũ.

## 8. Tích hợp API

| Phương thức | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/auth/register` | Đăng ký tài khoản |
| `POST` | `/auth/verify-email` | Xác minh email bằng OTP |
| `POST` | `/auth/resend-otp` | Gửi lại OTP |
| `POST` | `/auth/login` | Đăng nhập bằng username và mật khẩu |
| `POST` | `/auth/social/{provider}` | Xác minh credential; đăng nhập tài khoản đã liên kết hoặc tạo tài khoản Google mới và phát phiên |
| `POST` | `/auth/providers/google/link` | User đã đăng nhập gửi Google ID token; xác minh và gắn ngay email Google đã xác minh, không gửi OTP |
| `DELETE` | `/auth/providers/google/link` | Gỡ Google khỏi tài khoản local; không cho gỡ nếu tài khoản Google không có mật khẩu thay thế |
| `POST` | `/auth/refresh` | Làm mới phiên/token |
| `POST` | `/auth/logout` | Đăng xuất |
| `POST` | `/auth/forgot-password` | Yêu cầu OTP khôi phục mật khẩu |
| `POST` | `/auth/forgot-password/verify` | Xác minh OTP khôi phục mật khẩu |
| `POST` | `/auth/forgot-password/reset` | Đặt lại mật khẩu sau xác minh |
| `POST` | `/auth/change-password/request` | Yêu cầu OTP đổi mật khẩu |
| `POST` | `/auth/change-password/verify` | Xác minh OTP đổi mật khẩu |
| `PATCH` | `/auth/change-password` | Đổi mật khẩu |
| `GET` | `/auth/sessions` | Danh sách phiên đăng nhập |
| `DELETE` | `/auth/sessions/{id}` | Thu hồi một phiên |

Bảng dùng đường dẫn chính; các alias tương thích được ghi riêng khi cần. Request, response và quy tắc quyền xem phần mô tả module và [API contract](../../integration/API_CONTRACT.md).

Liên kết Google không thay email chính hoặc mật khẩu DISCUSS của tài khoản LOCAL. Email Google lấy từ ID token đã được backend xác minh, phải được Google xác nhận và chưa thuộc tài khoản khác; liên kết hoàn tất ngay, không dùng email OTP. Đăng nhập Google của tài khoản LOCAL tra theo `google_email`, vì vậy chỉ dùng được sau khi user chủ động liên kết. Tài khoản tạo bằng Google lưu email đã xác minh vào cả `email` và `google_email`. Nếu email Google trùng email chính của một user LOCAL chưa liên kết, login social bị từ chối để tránh chiếm/gộp tài khoản; user cần đăng nhập local rồi liên kết từ Settings. Tài khoản Google legacy có `provider=GOOGLE`, `google_email=NULL` được migrate khi đăng nhập Google thành công và email khớp.

## 9. Quyết định kỹ thuật

Dùng JWT cùng bản ghi phiên cho phép thu hồi phiên, đổi lại mỗi lần xác minh cần kiểm tra trạng thái phiên. Cookie giảm việc JavaScript đọc token; CSRF đang bị tắt trong cấu hình nên không được mô tả là đã có CSRF token. Đây là phân tích lợi ích/đánh đổi của triển khai đang thấy; chưa có bằng chứng ADR xác nhận toàn bộ lý do lựa chọn ban đầu.

## 10. Kiểm thử và trạng thái triển khai

Tài khoản đăng ký chưa xác minh được giữ ở `PENDING`; scheduled cleanup xóa tài khoản và profile liên kết sau 24 giờ tính từ lần cập nhật đăng ký gần nhất. Job khởi chạy sau 1 phút, sau đó kiểm tra mỗi 5 phút. Đăng ký lại tài khoản `PENDING` làm mới thời điểm chờ; tài khoản `LOCKED`/`DELETED` không được đưa về `PENDING`. Cần kiểm tra hết hạn OTP, cleanup đúng hạn, giữ tài khoản đã xác minh và refresh đồng thời.

Bằng chứng test trong repository: `AuthenticationWorkflowE2ETest.java`, `LocalAuthServiceTest.java`, `SocialAuthServiceTest.java`, `CommunityAuthorizationServiceTest.java`. Chưa chạy lại các suite trong đợt chỉnh tài liệu này; không xác nhận pass hoặc coverage. Xem [hướng dẫn kiểm thử](../TESTING_GUIDELINES.md) để phân biệt unit, integration và E2E.

### Tham chiếu triển khai

- [LocalAuthService.java](../../../backend/src/main/java/com/discuss/discuss/service/auth/LocalAuthService.java)
- [SocialAuthService.java](../../../backend/src/main/java/com/discuss/discuss/service/auth/social/SocialAuthService.java)
- [GoogleAccountLinkService.java](../../../backend/src/main/java/com/discuss/discuss/service/auth/social/GoogleAccountLinkService.java)
- [Sequence diagrams — Authentication and Sessions](../../sequence%20diagram/01-authentication-and-sessions.md)
