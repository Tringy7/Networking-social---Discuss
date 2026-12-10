# Thiết kế bảo mật

## Xác thực và quyền

- JWT được đọc từ cookie `access_token`, fallback từ Authorization Bearer.
- Access token có thời hạn ngắn; refresh token có thời hạn dài.
- Refresh token được lưu/băm và gắn với phiên.
- Có thể thu hồi từng phiên hoặc toàn bộ phiên hiện tại.
- Mật khẩu được mã hóa bằng BCrypt.
- OTP lưu Redis, có thời hạn và giới hạn số lần xác minh.
- Google link chỉ lưu sau khi backend xác minh Google ID token và email đã xác minh; token không được lưu. Tài khoản local chỉ đăng nhập Google khi có `google_email` liên kết, và email trùng tự thân không ghép tài khoản.
- Tài khoản Google mới lưu địa chỉ Google vào `users.email` và `users.google_email`; trường `google_email` có unique constraint.
- CORS cấu hình danh sách origin frontend được phép.
- `/admin/**` yêu cầu role `ADMIN`.
- Validation và `GlobalExceptionHandler` xử lý lỗi tập trung.


Quy tắc route hiện hành nằm trong SecurityConfiguration: `/admin/**` yêu cầu ADMIN; một số route auth và explore công khai; các route còn lại yêu cầu xác thực. CSRF hiện bị tắt trong cấu hình; đây là mô tả hiện trạng, không phải khẳng định đã đánh giá an toàn cho mọi môi trường.

## Mã nguồn tham chiếu

- [SecurityConfiguration.java](../../backend/src/main/java/com/discuss/discuss/config/SecurityConfiguration.java)
- [SessionTokenValidator.java](../../backend/src/main/java/com/discuss/discuss/service/auth/SessionTokenValidator.java)
- [TokenService.java](../../backend/src/main/java/com/discuss/discuss/service/auth/TokenService.java)
