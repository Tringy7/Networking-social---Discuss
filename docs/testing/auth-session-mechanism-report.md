# Báo cáo cơ chế session đăng nhập DISCUSS

**Ngày rà soát:** 10/12/2026  
**Phạm vi:** Backend Spring Security/JWT, bảng `auth_sessions` và `refresh_tokens`, cookie, frontend khôi phục phiên, refresh tự động, danh sách thiết bị và thu hồi phiên.  
**Kết quả:** Báo cáo mô tả code hiện tại; không thay đổi mã và không chạy test trong lần rà soát này.

## 1. Tóm tắt

DISCUSS dùng JWT access token kết hợp với session lưu trong database. JWT xác định người dùng và mang `sid`; mỗi request cần đăng nhập đều kiểm tra session đó còn tồn tại, chưa bị thu hồi, chưa hết hạn và tài khoản còn `ACTIVE`. Vì thế đây không phải kiểu JWT hoàn toàn độc lập với database: server có thể vô hiệu hóa token bằng cách thu hồi session.

Một lần đăng nhập tạo một session riêng. Đăng nhập lại, kể cả cùng tài khoản và cùng loại trình duyệt, tạo thêm session mới. Mỗi session có refresh token riêng; khi refresh, token cũ bị đánh dấu đã dùng và token mới được phát. Giao diện cho xem và đăng xuất từng thiết bị, hoặc đăng xuất tất cả thiết bị khi đổi/đặt lại mật khẩu.

Các thời hạn cấu hình hiện tại:

| Thành phần | Thời hạn | Vai trò |
| --- | ---: | --- |
| Access token | 15 phút | Gửi kèm request API cần đăng nhập |
| Refresh token | 7 ngày | Xin access token và refresh token mới |
| Session trong DB | Theo refresh token hiện hành, ban đầu 7 ngày | Cho phép hoặc chặn các token cùng `sid` |

Các giá trị này nằm trong [`application.properties`](../../backend/src/main/resources/application.properties#L27). Profile test hiện cũng dùng cùng thời hạn.

## 2. Session là gì trong dự án này?

Session là một bản ghi đại diện cho một lần đăng nhập trên một thiết bị hoặc một phiên trình duyệt. `AuthSession` lưu:

| Trường | Ý nghĩa |
| --- | --- |
| `id` | UUID định danh session; được đưa vào JWT dưới claim `sid` |
| `user` | Tài khoản sở hữu session |
| `deviceName` | Nhãn trình duyệt/hệ điều hành suy ra từ `User-Agent` |
| `createdAt` | Thời điểm đăng nhập tạo session |
| `lastActiveAt` | Thời điểm cấp hoặc refresh token gần nhất theo code hiện tại |
| `expiresAt` | Hạn dùng session hiện hành; được kéo dài khi refresh thành công |
| `revoked` | Cờ thu hồi session |

Bảng `refresh_tokens` lưu hash SHA-256 của refresh token, user, session, hạn dùng và cờ đã thu hồi. Backend không lưu chuỗi refresh token nguyên bản vào cột `token`. Mỗi lần xoay token, bản ghi token cũ được giữ và đánh dấu `revoked=true`; token mới có hash riêng.

## 3. Luồng đăng nhập và khôi phục phiên

```mermaid
sequenceDiagram
    participant UI as Frontend
    participant API as Backend API
    participant DB as MySQL
    UI->>API: POST /auth/login
    API->>API: Xác thực thông tin và trạng thái tài khoản
    API->>DB: Tạo AuthSession và RefreshToken hash
    API-->>UI: Set-Cookie access_token và refresh_token
    UI->>API: GET /users/me với cookie access_token
    API->>DB: Kiểm tra sid, session, hạn và trạng thái user
    API-->>UI: Hồ sơ nếu session còn hợp lệ
```

Khi đăng nhập thành công, `TokenService.issueTokens` tạo UUID mới, ghi session và tạo hai JWT có cùng `sid`:

- Access JWT có `token_type=access`, `sub=username`, `sid`, thời điểm phát/hết hạn và role.
- Refresh JWT có `token_type=refresh`, cùng user/session nhưng hạn dài hơn.
- Refresh token nguyên bản chỉ được gửi trong cookie; database lưu hash của nó.

Cookie hiện được cấu hình `HttpOnly`; cookie access có path `/`, cookie refresh có path `/auth`. Giá trị `Secure` và `SameSite` lấy từ cấu hình ứng dụng. Trong production properties hiện là `Secure=true`, `SameSite=Strict`; profile test có thể đặt `Secure=false` để chạy localhost. JavaScript frontend không đọc trực tiếp giá trị token.

## 4. Điều gì xảy ra với mỗi request?

Frontend gửi request bằng `credentials: 'include'`, trình duyệt tự gửi cookie phù hợp. Spring Security giải mã access JWT, xác thực chữ ký, hạn dùng và loại token. Sau đó `SessionTokenValidator` lấy `sid` và đọc session trong database. Request chỉ được xác thực nếu:

1. Session có tồn tại.
2. Session chưa bị thu hồi và `expiresAt` còn ở tương lai.
3. User đang có trạng thái `ACTIVE`.
4. Username trong session/user vẫn khớp `sub` trong JWT.

Do bước kiểm tra database, thu hồi session có hiệu lực ở request kế tiếp; không cần đợi access JWT hết hạn. Đổi tên username cũng làm session cũ không còn khớp `sub` và cần đăng nhập lại.

Nếu chỉ access token hết hạn, frontend nhận 401, gọi `POST /auth/refresh`, rồi thử lại request ban đầu. Refresh token không được gửi vào các URL khác ngoài `/auth` do cookie có path `/auth`.

## 5. Refresh token rotation và chống replay

Khi refresh hợp lệ, backend:

1. Kiểm tra chữ ký, `token_type=refresh` và hạn JWT.
2. Lấy session từ `sid`; khóa bản ghi session để tuần tự hóa thao tác trên thiết bị đó.
3. Kiểm tra session, user, subject, hạn và quan hệ giữa token với session.
4. Khóa bản ghi refresh token theo hash.
5. Đánh dấu refresh token cũ đã thu hồi.
6. Phát access token và refresh token mới; cập nhật `lastActiveAt`/`expiresAt`; lưu hash token mới.

Khóa `PESSIMISTIC_WRITE` ở session và refresh token giảm khả năng hai request đồng thời cùng xoay một token. Frontend cũng gộp refresh song song trong cùng trang bằng `refreshPromise` và dùng Web Locks `discuss-auth-refresh` khi trình duyệt hỗ trợ để phối hợp các tab.

Nếu một refresh token cũ đã bị xoay nhưng vẫn còn trong thời hạn JWT bị gửi lại, code nhận diện đây là `REFRESH_TOKEN_REUSED`: thu hồi session tương ứng và toàn bộ refresh token thuộc session đó, rồi trả lỗi 401. Cơ chế này chỉ thu hồi session bị replay; session trên thiết bị khác không bị ảnh hưởng. Nếu token đã hết hạn về mặt JWT, decoder từ chối trước khi tra token đã dùng lại.

## 6. Các thao tác session và endpoint

| Endpoint | Ai gọi | Tác dụng |
| --- | --- | --- |
| `POST /auth/login` | Người đăng nhập | Tạo session mới và phát cookie |
| `POST /auth/refresh` | Trình duyệt có refresh cookie | Xoay token trong cùng session |
| `POST /auth/logout` | Trình duyệt có refresh cookie; endpoint không bắt buộc access token còn hạn | Thu hồi session gắn với refresh token và xóa cookie trên thiết bị hiện tại |
| `GET /auth/sessions` | User đã đăng nhập | Liệt kê các session chưa thu hồi và chưa hết hạn của chính user, mới hoạt động gần đây xếp trước |
| `DELETE /auth/sessions/{id}` | Chủ sở hữu session | Thu hồi một session và refresh token của session đó |
| Đổi hoặc đặt lại mật khẩu | User theo luồng tương ứng | Thu hồi tất cả session và refresh token của user; cần đăng nhập lại |

Danh sách trả `id`, `deviceName`, `createdAt`, `lastActiveAt`, `expiresAt`, `current`. Backend chỉ tìm session theo user hiện tại. Nếu gửi ID session của user khác, kết quả là `SESSION_NOT_FOUND`, không tiết lộ session đó có tồn tại hay không.

Frontend có mục **Thiết bị đang đăng nhập** trong cài đặt tài khoản. Thu hồi thiết bị khác gọi `DELETE /auth/sessions/{id}`. Nếu chọn thiết bị hiện tại, frontend gọi logout để thu hồi và xóa cookie hiện tại. Cookie ở thiết bị bị thu hồi không thể bị xóa từ xa; khi thiết bị đó gọi API tiếp theo, server từ chối session và frontend sẽ xử lý 401.

## 7. Ví dụ sử dụng

### Ví dụ A: Đăng nhập trên laptop và điện thoại

Alice đăng nhập trên Chrome/Windows. Server tạo session `S1`, gửi cookie `A1` (access) và `R1` (refresh). Sau đó Alice đăng nhập trên điện thoại, server tạo session độc lập `S2` cùng bộ cookie riêng của trình duyệt điện thoại.

Trong danh sách thiết bị, Alice thấy hai dòng. Đăng xuất `S1` thu hồi `S1` và các refresh token của nó; `S2` vẫn hoạt động bình thường. Cùng một tài khoản không có nghĩa là các thiết bị dùng chung một session.

### Ví dụ B: Access token hết hạn khi đang dùng ứng dụng

Sau khoảng 15 phút, access token `A1` hết hạn. Một API trả 401, frontend dùng refresh cookie `R1` gọi `/auth/refresh`. Server thu hồi `R1`, phát `A2` và `R2`, cập nhật session `S1`, rồi frontend thử lại API. Người dùng thường tiếp tục làm việc mà không phải nhập mật khẩu.

Nếu refresh cookie bị thiếu, hết hạn, thu hồi, sai chữ ký hoặc session không còn hoạt động, refresh thất bại; frontend bỏ trạng thái phiên cục bộ và yêu cầu đăng nhập lại.

### Ví dụ C: Người dùng đăng xuất khỏi laptop bị thất lạc

Alice đăng nhập trên laptop và điện thoại. Từ điện thoại, Alice mở danh sách session rồi đăng xuất session laptop. Server đặt `S_laptop.revoked=true` và thu hồi refresh token liên quan. Cookie vẫn còn trên laptop nhưng không còn giúp truy cập: mọi request tiếp theo bị từ chối khi server kiểm tra `sid`. Session điện thoại được giữ lại.

### Ví dụ D: Refresh token cũ bị gửi lại

`R1` được đổi thành `R2`. Nếu `R1` xuất hiện lại trong thời gian nó còn hợp lệ, server coi là token reuse và thu hồi cả session tương ứng. `R2` cũng không còn refresh được. Người dùng phải đăng nhập lại trên thiết bị đó. Mục đích là dừng một phiên khi có dấu hiệu bản refresh token cũ đã bị sao chép.

### Ví dụ E: Đổi mật khẩu

Alice đổi hoặc đặt lại mật khẩu. `TokenService.revokeAllUserTokens` thu hồi tất cả session và refresh token của Alice. Các thiết bị khác cần đăng nhập lại, kể cả khi cookie ở đó vẫn chưa bị xóa.

## 8. Frontend khôi phục session sau khi mở lại trang

Frontend chỉ lưu cờ `discuss_auth_session=true` trong localStorage, không lưu access/refresh token ở đó. Khi mở ứng dụng, nếu cờ có mặt, store gọi `/users/me` để server xác minh cookie và khôi phục user. Nếu 401, frontend xóa cờ và chuyển về trạng thái chưa đăng nhập. Nếu là lỗi mạng/server khác, UI giữ trạng thái khởi tạo lỗi để có thể thử lại.

Khi logout, frontend xóa trạng thái local trước, chờ refresh đang chạy kết thúc nếu có, rồi gửi logout dưới một khóa đồng bộ. Điều này tránh một response refresh về muộn đặt lại cookie sau khi logout đã xóa nó.

## 9. Kiểm soát quyền và các trường hợp thu hồi

| Tình huống | Kết quả theo code |
| --- | --- |
| Access JWT hết hạn, refresh hợp lệ | Xoay token và retry request |
| Session bị thu hồi | Access và refresh thuộc session bị từ chối |
| Tài khoản `PENDING`, `LOCKED` hoặc `DELETED` | Không qua kiểm tra user status trong validator/refresh |
| Đổi/đặt lại mật khẩu | Thu hồi tất cả session và refresh token |
| Đăng xuất một thiết bị khác | Thu hồi đúng session đó |
| Token refresh cũ bị replay khi còn hạn | Thu hồi session chứa token bị replay |
| Gọi `/auth/sessions` không đăng nhập | Bị chặn bởi security matcher xác thực |

## 10. Điểm cần lưu ý khi vận hành

1. **Khóa rồi mở khóa tài khoản có thể làm session cũ sống lại.** Khi user `LOCKED`, validator từ chối vì status không `ACTIVE`, nhưng `AdminUserService.lockUser` không thu hồi session. `unlockUser` đổi status về `ACTIVE`; session cũ vẫn có `revoked=false` và còn hạn có thể hợp lệ trở lại. Nếu khóa tài khoản phải buộc đăng nhập mới, khi lock cần thu hồi toàn bộ session/token.
2. **`lastActiveAt` chưa phải hoạt động gần nhất thật sự.** Code cập nhật nó khi tạo session và refresh token, không cập nhật mỗi API request. Do đó nhãn ở giao diện “Làm mới phiên gần nhất” sát nghĩa hơn “hoạt động gần nhất”.
3. **Tên thiết bị là ước lượng từ User-Agent.** Không có device fingerprint hay IP trong entity. Cùng browser/OS có thể cho nhãn giống nhau; User-Agent cũng có thể bị giả mạo.
4. **Đăng nhập lặp tạo session lặp.** Không có kiểm tra để gộp một session với session cũ cùng thiết bị.
5. **Chưa thấy job dọn session/token hết hạn.** Session hết hạn bị loại khỏi `GET /auth/sessions` và không dùng được, nhưng bản ghi session cùng lịch sử refresh token đã xoay có thể tiếp tục nằm trong DB. Nên có retention/cleanup nếu dữ liệu tăng đáng kể.
6. **Frontend cần cờ localStorage để tự khôi phục.** Nếu cờ bị xóa nhưng cookie HttpOnly còn hiệu lực, `initializeSession` hiện coi là chưa đăng nhập và không gọi `/users/me`; người dùng có thể cần đăng nhập lại dù cookie server vẫn còn.

Đây là các hành vi quan sát được trong mã hiện tại; báo cáo không tự thay đổi chính sách của sản phẩm.

## 11. Kịch bản nên kiểm tra

| ID | Kịch bản | Kỳ vọng |
| --- | --- | --- |
| SES-01 | Đăng nhập lần đầu | Tạo một `AuthSession`, lưu hash refresh token và gửi hai cookie HttpOnly |
| SES-02 | Đăng nhập lần hai trên thiết bị khác | Có hai session; list trả đúng user và đánh dấu `current` đúng session |
| SES-03 | Gọi API sau khi access hết hạn nhưng refresh còn hạn | Refresh xoay token; API ban đầu được retry một lần |
| SES-04 | Gọi refresh với access token thay vì refresh token | Trả 401, không tạo refresh token mới |
| SES-05 | Refresh cùng token đồng thời từ hai request/tab | Không có hai nhánh cùng thành công; replay phải thu hồi đúng session theo policy |
| SES-06 | Dùng refresh token cũ sau rotation | Trả 401 `REFRESH_TOKEN_REUSED`; session đó và token cùng session bị thu hồi |
| SES-07 | Logout bình thường và logout khi access đã hết hạn | Thu hồi theo refresh cookie; xóa cả access/refresh cookie |
| SES-08 | User A thu hồi session của user B | Trả `SESSION_NOT_FOUND`; session B vẫn hoạt động |
| SES-09 | Thu hồi session của thiết bị khác | Thiết bị hiện tại vẫn hoạt động; thiết bị đích bị từ chối ở request kế tiếp |
| SES-10 | Thu hồi session hiện tại | Cookie hiện tại bị xóa; frontend chuyển sang guest |
| SES-11 | Đổi hoặc reset mật khẩu khi có nhiều session | Tất cả session/token bị vô hiệu hóa; đăng nhập lại bằng mật khẩu mới thành công |
| SES-12 | Khóa rồi mở khóa user | Xác nhận chính sách mong muốn; hiện trạng có thể cho session cũ hoạt động lại sau unlock |
| SES-13 | Mở trang cài đặt session | Chỉ hiện session còn hạn/chưa thu hồi; thứ tự theo `lastActiveAt` |
| SES-14 | Mất kết nối khi refresh/logout | Không hiển thị đã logout thành công nếu server chưa xác nhận; reload/khôi phục trạng thái đúng |

## 12. Mã nguồn chính đã đối chiếu

- [`AuthSession.java`](../../backend/src/main/java/com/discuss/discuss/entity/AuthSession.java)
- [`RefreshToken.java`](../../backend/src/main/java/com/discuss/discuss/entity/RefreshToken.java)
- [`TokenService.java`](../../backend/src/main/java/com/discuss/discuss/service/auth/TokenService.java)
- [`JwtService.java`](../../backend/src/main/java/com/discuss/discuss/service/auth/JwtService.java)
- [`SessionTokenValidator.java`](../../backend/src/main/java/com/discuss/discuss/service/auth/SessionTokenValidator.java)
- [`SecurityConfiguration.java`](../../backend/src/main/java/com/discuss/discuss/config/SecurityConfiguration.java)
- [`AuthSessionController.java`](../../backend/src/main/java/com/discuss/discuss/controller/auth/AuthSessionController.java)
- [`CookieUtil.java`](../../backend/src/main/java/com/discuss/discuss/utils/CookieUtil.java)
- [`apiClient.ts`](../../frontend/src/services/apiClient.ts)
- [`useAuthStore.ts`](../../frontend/src/store/useAuthStore.ts)
- [`LoginSessions.tsx`](../../frontend/src/components/settings/LoginSessions.tsx)
- [`AuthApiIT.java`](../../backend/src/test/integration/java/com/discuss/discuss/integration/controller/auth/AuthApiIT.java)
