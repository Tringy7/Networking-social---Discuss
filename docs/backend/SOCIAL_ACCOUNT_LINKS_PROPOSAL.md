# Đề xuất: bảng liên kết tài khoản đăng nhập xã hội

Tài liệu này mô tả phương án chuẩn hóa liên kết provider bên ngoài (Google, Facebook, GitHub...) vào một tài khoản DISCUSS. Đây là **đề xuất thiết kế**, chưa phải mô tả schema đã triển khai.

## Vì sao cần bảng riêng?

Nếu lưu `googleEmail` trực tiếp trong `users`, mỗi nhà cung cấp mới lại cần thêm một cột và nhánh logic riêng. Bảng liên kết cho phép một user có nhiều phương thức đăng nhập mà không thay đổi bảng `users` mỗi lần thêm provider.

```mermaid
erDiagram
    User ||--o{ UserSocialAccount : links
    User {
        bigint id PK
        string username UK
        string email UK
        string password
        string provider
        string status
    }
    UserSocialAccount {
        bigint id PK
        bigint user_id FK
        string provider
        string provider_user_id
        string email
        datetime created_at
    }
```

## Thiết kế bảng `user_social_accounts`

| Cột | Kiểu gợi ý | Quy칙 /用途 |
|---|---|---|
| `id` | `BIGINT` | Khóa chính |
| `user_id` | `BIGINT NOT NULL` | FK tới `users.id`; xóa user thì xóa liên kết |
| `provider` | `VARCHAR(30) NOT NULL` | Tên provider chuẩn hóa, ví dụ `GOOGLE` |
| `provider_user_id` | `VARCHAR(255) NOT NULL` | ID ổn định do provider cấp; định danh đăng nhập chính |
| `email` | `VARCHAR(255) NULL` | Email provider trả về, dùng hiển thị/đối soát; không dùng làm khóa chính |
| `created_at` | `DATETIME NOT NULL` | Thời điểm liên kết |

Ràng buộc nên có:

- `UNIQUE(provider, provider_user_id)`: một danh tính Google chỉ thuộc tối đa một user DISCUSS.
- `INDEX(user_id)`: tải các phương thức đăng nhập của một user.
- FK `user_id -> users.id` với `ON DELETE CASCADE`.
- Không đặt unique trên email nếu nghiệp vụ cho phép cùng email xuất hiện ở các provider khác nhau. Nếu sản phẩm yêu cầu email provider không trùng, thêm ràng buộc có chủ đích sau khi xác định cách xử lý `NULL` và khác biệt chữ hoa/thường.

`provider_user_id` là ID định danh tài khoản bên ngoài (Google ID token gọi là `sub`), không phải email. Email có thể đổi; provider ID ổn định hơn. Token truy cập/ID token không lưu vào bảng này.

## Liên kết tài khoản

Endpoint hiện có thể được mở rộng thành `POST /auth/providers/{provider}/link` và nhận token provider trong body. Chỉ user đã đăng nhập DISCUSS mới được gọi.

1. Backend lấy provider từ factory, ví dụ `google` -> `GoogleAuthProvider`.
2. Provider xác minh token với nhà cung cấp, kiểm tra audience/expiry/chữ ký và trả về dữ liệu đã xác thực: `providerUserId`, email, trạng thái email đã xác minh.
3. Backend yêu cầu email đã xác minh theo chính sách sản phẩm.
4. Tìm theo `(provider, provider_user_id)`:
   - Đã liên kết với chính user hiện tại: trả kết quả idempotent hoặc báo đã liên kết.
   - Đã thuộc user khác: từ chối, không tự động chuyển liên kết.
   - Chưa tồn tại: tạo hàng `user_social_accounts` gắn với user hiện tại.
5. Transaction và unique constraint bảo vệ trường hợp hai yêu cầu liên kết đồng thời.

Không tự động gắn tài khoản chỉ vì email provider bằng `users.email`. Việc gắn phải xuất phát từ phiên DISCUSS hiện tại và token provider được xác minh; nếu muốn có luồng hợp nhất tài khoản riêng thì cần xác minh quyền sở hữu cả hai tài khoản.

## Đăng nhập bằng provider

1. Frontend lấy token từ Google (hoặc provider được hỗ trợ) rồi gọi `POST /auth/social/{provider}`.
2. Backend chọn provider qua `SocialAuthProviderFactory` và xác minh token.
3. Backend tra `user_social_accounts` bằng `(provider, provider_user_id)`:
   - Có liên kết và user ACTIVE: cấp session/JWT DISCUSS cho user đó.
   - Có liên kết nhưng user bị khóa: từ chối đăng nhập.
   - Không có liên kết: không được dò theo email rồi đăng nhập vào user hiện có. Tùy chính sách, hoặc tạo user mới cùng liên kết trong một transaction, hoặc báo chưa liên kết.
4. Khi đăng ký xã hội tự động được bật, tạo `users`, profile và social-account link cùng transaction. Dùng provider ID đã xác minh làm khóa nhận diện cho các lần đăng nhập sau.

Đối với Google, đây là thay đổi so với logic hiện tại: hiện `SocialAuthService` tra `googleEmail` và có thể tạo user. Khi chuyển bảng, cần chuyển sang tra bằng `provider_user_id` (`sub`) và xác định rõ chính sách user chưa từng liên kết.

## Gỡ liên kết

Endpoint có thể là `DELETE /auth/providers/{provider}/link`.

1. Xác thực user DISCUSS đang đăng nhập.
2. Tìm liên kết theo `user_id` hiện tại và provider; không nhận `user_id` từ client.
3. Nếu không có liên kết, trả lỗi `PROVIDER_ACCOUNT_NOT_LINKED`.
4. Trước khi xóa, kiểm tra user còn phương thức đăng nhập khác không: mật khẩu local hợp lệ hoặc ít nhất một social account khác.
5. Nếu đây là phương thức đăng nhập duy nhất, từ chối gỡ và yêu cầu user thêm phương thức khác trước.
6. Nếu an toàn, xóa hàng liên kết và trả danh sách provider còn lại.

Nếu bảng `users.provider` hiện đang quyết định user local hay Google, cần chuyển trách nhiệm đó sang trạng thái đăng nhập thực tế: mật khẩu có tồn tại hay không và các hàng trong `user_social_accounts`. Không được cho phép xóa liên kết cuối cùng khiến user mất quyền đăng nhập.

## Cập nhật trạng thái liên kết trên giao diện

Thay vì chỉ trả `googleEmail`, API user nên trả danh sách phương thức đã liên kết, ví dụ:

```json
{
  "linkedProviders": [
    { "provider": "GOOGLE", "email": "user@example.com" }
  ]
}
```

Không trả token của provider. Giao diện dùng danh sách này để hiển thị nút liên kết/gỡ tương ứng.

## Thành phần backend dự kiến

- `UserSocialAccount` entity và repository.
- Unique constraint ở database cho `(provider, provider_user_id)`.
- `SocialAuthProvider` mở rộng để trả `providerUserId` đã xác minh (hiện `SocialUserInfo` đã có trường này).
- `SocialAuthProviderFactory` chọn bộ xác minh theo tên provider.
- Service liên kết/đăng nhập dùng provider ID để tra và ghi `UserSocialAccount`.
- Controller endpoint tổng quát `/{provider}/link` và `/{provider}/link` DELETE.
- DTO user trả `linkedProviders` thay cho `googleEmail`.
- Migration dữ liệu và schema trước khi xóa `users.google_email`.

## Chuyển đổi dữ liệu từ `google_email`

Trước khi bỏ cột cũ:

1. Thêm bảng mới và cột provider ID.
2. Người dùng hiện tại chỉ có `google_email`, không thể suy ra Google `sub` an toàn từ email. Không được tự điền `provider_user_id = google_email` vì giá trị đó không cùng ý nghĩa và sẽ làm sai tra cứu đăng nhập.
3. Yêu cầu người dùng đăng nhập Google lại hoặc chủ động liên kết lại để backend nhận token đã xác minh và lấy `sub`; sau đó tạo hàng liên kết mới.
4. Trong giai đoạn chuyển tiếp, có thể giữ `google_email` để hiển thị/đối chiếu, nhưng đăng nhập mới phải đi theo chiến lược tương thích đã chọn và có thời hạn loại bỏ rõ ràng.
5. Chỉ xóa `google_email`, repository methods, DTO fields và logic cũ sau khi dữ liệu/luồng đã được chuyển hoàn tất.

Vì chuyển đổi này ảnh hưởng trực tiếp đăng nhập của tài khoản Google hiện có, cần thiết kế rollout và kiểm thử migration trước khi triển khai production.

## Tóm tắt luồng

```mermaid
flowchart TD
    A[Client gửi provider token] --> B[Factory chọn provider]
    B --> C[Xác minh token với provider]
    C --> D{Token hợp lệ?}
    D -- Không --> E[Từ chối]
    D -- Có --> F[Nhận provider_user_id]
    F --> G{Đã có liên kết?}
    G -- Đăng nhập: Có --> H[Kiểm tra trạng thái user rồi cấp session]
    G -- Đăng nhập: Không --> I[Tạo user + liên kết hoặc yêu cầu liên kết]
    G -- Liên kết: Có ở user khác --> J[Từ chối]
    G -- Liên kết: Chưa có --> K[Lưu liên kết vào user hiện tại]
```
