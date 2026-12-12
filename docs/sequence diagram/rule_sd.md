# Quy định xây dựng Lược đồ tuần tự (Sequence Diagram)

Bộ quy tắc dùng chung cho mọi dự án phần mềm. Với mỗi dự án mới, chỉ cần điền bảng thiết lập ở mục 0; các mục còn lại giữ nguyên.

## 0. Bảng thiết lập cho từng dự án

Điền bảng này trước khi vẽ lược đồ đầu tiên, rồi dùng đúng các giá trị đó trong toàn bộ tài liệu của dự án.

| Hạng mục | Mặc định | Giá trị của dự án |
| --- | --- | --- |
| Tên hệ thống | — | … |
| Giao diện (Boundary) | CMS, Web App hoặc Mobile App | … |
| Service chính | `<Tên dự án> Service` | … |
| Service/thành phần phụ | Auth Service, Storage Service, PasswordEncoder... | … |
| Nơi lưu trữ | Database | … |
| Mức chi tiết | Service-level (mục 2) | … |
| Ngôn ngữ Actor ↔ Giao diện | Theo ngôn ngữ giao diện thật của dự án | … |
| Ngôn ngữ xử lý backend | Tiếng Anh | … |
| Công cụ vẽ và định dạng xuất | PlantUML trong Markdown; xuất PNG/SVG khi cần | … |
| Danh sách chức năng cần vẽ | Lấy từ tài liệu phân tích yêu cầu | … |

## 1. Mục đích và phạm vi

**Mục đích.** Lược đồ tuần tự (SD) mô tả *một chức năng chạy như thế nào*: các thành phần gọi nhau theo thứ tự thời gian ra sao, dữ liệu nào đi qua, và hệ thống phản hồi thế nào ở từng nhánh thành công hoặc lỗi.

**Phạm vi.**

- Mỗi lược đồ tương ứng với **một chức năng (use case)** đã xác định trong tài liệu phân tích yêu cầu của dự án.
- Chỉ vẽ cho các chức năng quan trọng hoặc đại diện cho từng nhóm chức năng. Không cần vẽ mọi chức năng nhỏ.
- Mỗi chức năng vẽ **luồng chính (main flow)** và các **luồng rẽ nhánh có ý nghĩa** (lỗi xác thực, không tìm thấy dữ liệu, trùng dữ liệu...). Không vẽ các trường hợp quá nhỏ.
- Chức năng lặp lại ở nhiều nơi (upload file, gửi thông báo...) được tách thành lược đồ riêng và tham chiếu bằng khối `ref`.

## 2. Mức chi tiết

- Toàn bộ lược đồ dùng **mức thành phần/dịch vụ (service-level)**: Actor → Giao diện → Service chính → Database và các thành phần bên ngoài.
- **Không** vẽ riêng Controller, Repository, DTO, Mapper và các lớp nội bộ như `AuthService`, `PasswordEncoder`, `UserProfileService`, `OtpService`. Chúng nằm bên trong service chính và được thể hiện bằng self-call (`encode password`, `generate OTP`). Nên ghi một câu chú thích ở đầu phần lược đồ: *"Thành phần \<tên service> gồm các lớp xử lý nội bộ (Controller, Service, Repository...); các lớp này không được vẽ riêng."*
- **Chỉ giữ lifeline riêng cho thành phần nằm ngoài ranh giới service chính**: Giao diện, Database, Cache (Redis), Message Queue, dịch vụ gửi email/SMS, hệ thống bên thứ ba.
- Tất cả lược đồ trong cùng một dự án dùng **cùng một mức chi tiết**.
- Ngoại lệ: nếu yêu cầu của dự án cần đối chiếu Controller/Repository, chỉ vẽ mức chi tiết cho **một** chức năng tiêu biểu và ghi rõ đó là lược đồ minh họa kiến trúc.

### 2.1. Nguyên tắc rút gọn lược đồ

- Mỗi lược đồ có khoảng **10–20 thông điệp** và tối đa **6–7 lifeline**. Vượt quá thì tách luồng phụ ra lược đồ riêng.
- Thao tác **ghi** vào Database/Cache (`save`, `update`, `delete`, `store`): có thể kèm phản hồi ngắn như `Saved` hoặc `OK` nếu cần thể hiện kết quả ghi; không thêm chi tiết lưu trữ không cần thiết.
- Thao tác **đọc** (`find`, `check`): chỉ vẽ mũi tên trả về khi kết quả làm luồng rẽ nhánh (tồn tại / không tồn tại). Nếu không rẽ nhánh thì bỏ.
- Self-call không có mũi tên trả về. Gộp các bước validate liên tiếp thành một self-call.
- **Lỗi chỉ vẽ một lần**: service chính ném lỗi và trả thẳng về Giao diện, rồi Giao diện hiển thị cho Actor. Không vẽ lỗi đi ngược qua từng lớp trung gian.
- Các lỗi cùng một nguyên nhân gộp vào một nhánh `alt` (ví dụ email hoặc username đã tồn tại), ghi các mã lỗi cách nhau bằng `or`.
- Tránh lồng `alt` trong `alt`; tách thành các nhánh ngang hàng.
- Ví dụ: lược đồ "Register Account" có 33 thông điệp và 10 lifeline được rút về khoảng 13–15 thông điệp và 5 lifeline (Người dùng, Web App, Service chính, Database/Redis, EmailService) mà vẫn đủ luồng chính và nhánh lỗi.

## 3. Quy tắc ngôn ngữ

Đây là quy tắc quan trọng nhất để lược đồ nhất quán và đúng chuẩn kỹ thuật.

| Đoạn tương tác | Ngôn ngữ | Ví dụ |
| --- | --- | --- |
| **Actor ↔ Giao diện** (thao tác và phản hồi trên giao diện) | Theo ngôn ngữ giao diện thật của dự án (mặc định tiếng Việt), giữ đúng nội dung hiển thị | `Ấn vào nút "Thêm mới"`, `Hiển thị "Thêm mới thành công"` |
| **Giao diện ↔ Service ↔ Database ↔ thành phần khác** (xử lý backend) | **Tiếng Anh** | `POST /v1/orders`, `save order`, `throw ORDER_NOT_FOUND (404)` |
| Tên thành phần, API, phương thức, mã lỗi, bảng dữ liệu | **Tiếng Anh** (PascalCase / camelCase theo code thật; mã lỗi viết `UPPER_SNAKE_CASE`) | `Core Service`, `PasswordEncoder`, `EMAIL_ALREADY_EXISTS` |
| Tiêu đề lược đồ (nhãn đầu khung) | Tiếng Anh, dạng `Verb + Object` | `Create order`, `Login`, `Update category` |
| Chú thích hình, đoạn mô tả quanh hình | Ngôn ngữ của tài liệu (mặc định tiếng Việt) | `Hình 3.25: Lược đồ tuần tự "Quản lý đơn hàng"` |

Nguyên tắc: **cái người dùng nhìn thấy thì dùng tiếng Việt, cái máy xử lý với nhau thì dùng tiếng Anh.** Không trộn hai ngôn ngữ trong cùng một thông điệp.

## 4. Thành phần tham gia (lifeline)

### 4.1. Thứ tự sắp xếp (trái → phải)

1. **Actor** (người dùng, quản trị viên, hoặc hệ thống bên ngoài khởi tạo chức năng)
2. **Giao diện** (CMS, Web App, Mobile App)
3. **Service chính** của dự án
4. **Service/thành phần phụ** theo thứ tự xuất hiện trong luồng (Auth Service, PasswordEncoder, Storage Service, Notification Service...)
5. **Database** (hoặc hệ lưu trữ khác như Cache, Message Queue) đặt ngoài cùng bên phải

Quy tắc chung: thành phần nào được gọi trước thì đặt gần Actor hơn, để các mũi tên chủ yếu đi từ trái sang phải.

### 4.2. Cách đặt tên

- Tên lifeline là danh từ, viết đúng như trong tài liệu kiến trúc của dự án.
- Một thành phần chỉ có **một tên duy nhất** trong toàn bộ tài liệu (không lúc viết `Core Service`, lúc viết `Order Service`, lúc viết `BE`).
- Chỉ tạo lifeline cho thành phần nằm **ngoài ranh giới service chính** (xem mục 2). Lớp nội bộ không có lifeline riêng.
- Không tạo lifeline cho thứ không phải thành phần (ví dụ không vẽ "Trang danh sách" thành một lifeline riêng; đó là thông điệp trả về của Giao diện).

### 4.3. Thanh kích hoạt (activation bar)

- Dùng `activate` và `deactivate` rõ ràng để biểu diễn khoảng thời gian thành phần đang xử lý.
- Với lời gọi lồng nhau, đóng activation theo thứ tự ngược lại lúc mở.
- Không cần activation bar cho thao tác ghi không có phản hồi nếu thành phần không tiếp tục xử lý.

## 5. Quy tắc đặt tên thông điệp

### 5.1. Phân loại và ký hiệu

| Loại | Ký hiệu | Dùng cho |
| --- | --- | --- |
| Gọi đồng bộ | Mũi tên liền, đầu đặc | Gọi API, gọi service, truy vấn DB cần chờ kết quả |
| Gọi bất đồng bộ | Mũi tên liền, đầu mở | Gửi sự kiện, đẩy message queue, gửi email không chờ phản hồi |
| Trả về | Mũi tên nét đứt | Kết quả, dữ liệu, hoặc lỗi trả về |
| Tự gọi (self-call) | Mũi tên quay lại cùng lifeline | Xử lý nội bộ: validate, mã hóa, tính toán |

### 5.2. Thông điệp gọi

- Bắt đầu bằng **động từ**, ngắn gọn, đúng nghiệp vụ.
- Lời gọi API giữa Giao diện và Service ghi dạng **`HTTP_METHOD /path`**:
  - `POST /v1/orders`
  - `GET /v1/orders/{id}`
  - `PUT /v1/orders/{id}`
  - `DELETE /v1/orders/{id}`
- Đường dẫn ghi đúng như API thật; tham số đường dẫn dùng ngoặc nhọn `{id}`.
- Có thể ghi thêm dữ liệu quan trọng trong ngoặc: `POST /v1/orders (customerId, items)`. Chỉ liệt kê trường then chốt, không liệt kê toàn bộ.
- Thao tác Service → Database/Cache dùng động từ thao tác dữ liệu: `find order by id`, `check duplicate code`, `save order`, `update order`, `store OTP`.
- Thao tác ghi không cần mũi tên trả về; thao tác đọc chỉ có mũi tên trả về khi kết quả làm luồng rẽ nhánh (mục 2.1).
- Không ghi câu SQL trong lược đồ.

### 5.3. Thông điệp trả về

- Trả về thành công: ghi mã trạng thái kèm kết quả chính: `201 Created`, `200 OK (order detail)`.
- Trả về lỗi: ghi theo dạng **`throw ERROR_CODE (HTTP status)`**. Mã lỗi viết `UPPER_SNAKE_CASE`, mô tả đúng nguyên nhân nghiệp vụ: `throw EMAIL_ALREADY_EXISTS (409)`, `throw OTP_COOLDOWN (429)`, `throw ORDER_NOT_FOUND (404)`.
- Nhiều mã lỗi cùng một nhánh thì nối bằng `or`: `throw EMAIL_ALREADY_EXISTS or USERNAME_ALREADY_EXISTS (409)`.
- Lỗi chỉ ghi **một lần**: một thông điệp `throw` từ service chính trả thẳng về Giao diện (mũi tên nét đứt), không lặp lại qua từng lớp trung gian.
- Sau đó Giao diện hiển thị thông báo cho Actor bằng ngôn ngữ giao diện của dự án (mặc định tiếng Việt), mỗi mã lỗi một thông báo: `Hiển thị "Email đã được sử dụng"`.
- Mỗi thông điệp gọi đồng bộ có thông điệp trả về tương ứng, trừ thao tác ghi vào Database/Cache (mục 2.1) và lời gọi bất đồng bộ.

### 5.4. Self-call

- Chỉ dùng cho xử lý đáng chú ý: `validate format`, `validate request`, `encode password`, `generate token`.
- Phân biệt rõ **validate ở CMS** (kiểm tra định dạng, bắt buộc nhập, trước khi gọi API) và **validate ở Service** (kiểm tra nghiệp vụ). Đây là hai bước khác nhau, không bỏ bước nào nếu hệ thống có cả hai.

## 6. Khối điều khiển (combined fragment)

| Khối | Khi dùng | Quy tắc |
| --- | --- | --- |
| `alt` | Có từ hai nhánh trở lên loại trừ nhau (đúng/sai, tìm thấy/không tìm thấy) | Mỗi nhánh có điều kiện trong `[ ]`, ngăn cách bằng đường nét đứt. Điều kiện viết tiếng Anh: `[Account not found]`, `[Password matches]` |
| `opt` | Bước chỉ xảy ra khi thỏa điều kiện, không có nhánh còn lại | Điều kiện trong `[ ]`: `[Has attachment]` |
| `loop` | Lặp lại một nhóm thông điệp | Ghi điều kiện lặp: `[for each item in list]` |
| `par` | Hai luồng chạy song song | Dùng hạn chế |
| `ref` | Tham chiếu một lược đồ khác đã có | Ghi đúng tên lược đồ được tham chiếu, ví dụ `Upload file` |

Quy tắc thêm:

- **Tránh lồng** khối điều khiển; tối đa 2 cấp, và ưu tiên các nhánh `alt` ngang hàng. Cần nhiều hơn thì tách lược đồ riêng và dùng `ref`.
- Nhãn điều kiện trong `[ ]` phải rõ ràng, đối lập nhau, không lặp và viết bằng tiếng Anh: `[Email or username exists]` / `[Can be registered]`. Tránh nhãn mơ hồ hoặc lặp như hai nhánh cùng ghi `already exists`.
- Nhánh lỗi nên **kết thúc sớm**: sau thông điệp trả về lỗi thì luồng của nhánh đó dừng, không vẽ tiếp bước thành công.
- Khối `alt` đặt đúng tại nơi xảy ra sự rẽ nhánh, không đặt bao trùm cả lược đồ.
- Mọi nhánh lỗi phải có phản hồi hiển thị cho Actor.

## 7. Quy tắc nhất quán với các lược đồ khác

- **Với lược đồ chức năng (use case):** mỗi lược đồ tuần tự truy ngược được về một chức năng; tên lược đồ khớp tên chức năng.
- **Với lược đồ lớp:** tên thành phần, tên thực thể (Order, Customer, Account...) và tên phương thức khớp với lược đồ lớp.
- **Với thiết kế giao diện:** tên nút, tên trang, nội dung thông báo ở đoạn Actor ↔ Giao diện khớp với giao diện thiết kế.
- **Với API thật/tài liệu API:** đường dẫn và phương thức HTTP khớp tài liệu API (Swagger/Postman) của hệ thống.

## 8. Quy trình xây dựng một lược đồ

1. **Xác định chức năng** từ tài liệu phân tích và đọc lại mô tả use case (tiền điều kiện, luồng chính, luồng thay thế).
2. **Liệt kê thành phần tham gia**: chỉ giữ thành phần ngoài ranh giới service chính (mục 2), sắp xếp từ trái sang phải theo mục 4.1, lấy tên từ bảng thiết lập (mục 0).
3. **Vẽ luồng chính** từ lúc Actor thao tác đến lúc hệ thống phản hồi, xử lý nội bộ thể hiện bằng self-call.
4. **Thêm các bước validate** ở Giao diện và ở Service.
5. **Thêm các nhánh rẽ** bằng `alt`/`opt`; mỗi nhánh lỗi có `throw ERROR_CODE (HTTP status)` và phản hồi hiển thị cho Actor.
6. **Rút gọn** theo mục 2.1: bỏ cặp gọi–trả về không rẽ nhánh, không chuyển tiếp lỗi qua từng lớp, không lồng `alt`.
7. **Rà soát**: đủ thông điệp trả về cần thiết, đúng ngôn ngữ (mục 3), đúng tên (mục 7).
8. **Đặt tiêu đề, đánh số hình, viết mô tả** theo mục 9.

## 9. Quy tắc trình bày

- Tất cả lược đồ dùng khối PlantUML trong Markdown và cùng một kiểu đơn sắc, tối giản theo bố cục UML/StarUML. Dùng font Arial cỡ 11, nền trắng, nét đen/xám, không bóng, không bo góc trang trí.
- Dùng cấu hình hiển thị chung theo module 01 dưới đây. Giữ nguyên thứ tự khai báo và giá trị style; chỉ thay tiêu đề và danh sách lifeline theo chức năng. Không thêm màu sắc hoặc thiết lập trang trí riêng:

```plantuml
@startuml
title Register Account
hide footbox
skinparam shadowing false
skinparam backgroundColor #FFFFFF
skinparam defaultFontName Arial
skinparam defaultFontSize 11
skinparam roundCorner 0
skinparam maxMessageSize 260
skinparam sequenceMessageAlign center
skinparam responseMessageBelowArrow false
skinparam ParticipantPadding 25
skinparam BoxPadding 10

skinparam sequence {
    ArrowColor #000000
    ArrowThickness 0.8
    ArrowFontSize 10
    ArrowFontColor #000000
    LifeLineBorderColor #444444
    LifeLineBackgroundColor #FFFFFF
    ParticipantBorderColor #000000
    ParticipantBackgroundColor #FFFFFF
    ParticipantFontColor #000000
    ParticipantFontSize 11
    ParticipantBorderThickness 0.8
    ActorBorderColor #000000
    ActorBackgroundColor #FFFFFF
    ActorFontColor #000000
    GroupBorderColor #000000
    GroupBackgroundColor #FFFFFF
    GroupBorderThickness 0.8
    GroupFontColor #000000
    GroupFontSize 10
    GroupBodyBackgroundColor transparent
    DividerBorderColor #000000
    DividerBorderThickness 0.8
}

skinparam titleBorderRoundCorner 12
skinparam titleBorderThickness 1
skinparam titleBorderColor #000000
skinparam titleBackgroundColor #FFFFFF
skinparam titleFontSize 11
skinparam titleFontColor #000000
skinparam titleFontStyle bold

' Participants (participant declarations have no aliases in the Module 01 format)
actor " " as User
participant "DISCUSS Web App" as UI
participant "DISCUSS Service" as App
participant "Email provider (SMTP)"
participant "Database"
participant "Redis"

' Flow
User -> UI: Enter information and click "Create account"
activate UI

UI -> UI: Validate required fields, email,\npassword and confirmation
UI -> App: POST /auth/register\n(username, email, password, displayName)
activate App

App -> App: Validate request and\nnormalize registration data
App -> DB: Find account by email and\ncheck username availability
activate DB
DB --> App: Existing account status and username result
deactivate DB

App -> Redis: Check VERIFY_EMAIL OTP cooldown
activate Redis
Redis --> App: Cooldown status
deactivate Redis

alt Email belongs to an active account
    App --> UI: throw EMAIL_ALREADY_EXISTS (409)
    UI --> User: Display "This email is already in use."

else Username belongs to another account
    App --> UI: throw USERNAME_ALREADY_EXISTS (409)
    UI --> User: Display "This username is already in use."

else OTP cooldown is active
    App --> UI: throw OTP_COOLDOWN (429)
    UI --> User: Display "Please wait before\nrequesting a new code."

else New or pending account can be registered
    App -> App: Encode password and\nprepare PENDING account

    App -> DB: Save or update PENDING account and profile
    activate DB
    DB --> App: Saved
    deactivate DB

    App -> Redis: Store OTP, expiry and cooldown
    activate Redis
    Redis --> App: OK
    deactivate Redis

    App ->> Email: Send verification email asynchronously
    activate Email
    deactivate Email

    App --> UI: 201 Created
    UI --> User: Display "Account registered successfully!\nThe OTP has been sent."
end

deactivate App
deactivate UI
@enduml
```

- PlantUML order and whitespace follow module 01: `@startuml`, `title`, blank line, `hide footbox`, style settings (one setting per line), blank line, `skinparam sequence { ... }`, blank line, title style, blank line, lifeline declarations, blank line, interactions, `@enduml`.
- Do not assign aliases to participants. Refer to lifelines by their declared names, as in module 01 (`User`, `UI`, `App`, `Database`, `Redis`). Keep the actor declaration as `actor " " as User`; use participant names such as `DISCUSS Web App`, `DISCUSS Service`, `Email provider (SMTP)`, `Database`, and `Redis` where applicable.
- Separate logical interaction steps with a blank line. Put `activate` immediately after a synchronous call and `deactivate` after its response; indent messages inside `alt`/`opt`/`loop` blocks by four spaces. Separate `else` branches with a blank line. Use `\n` for intentional message wrapping.
- Đặt `hide footbox` để bỏ chân hộp lifeline. Dùng `activate`/`deactivate` theo đúng khoảng xử lý; đóng activation trước khi đóng activation của thành phần gọi.
- Nhãn tiêu đề tiếng Anh, dạng `Verb + Object`: `Create order`, `Log In`.
- Không đánh số thông điệp trên mũi tên; giữ phần giải thích bên dưới ở dạng danh sách bước theo thứ tự luồng.
- Put conditions for `alt`, `else` and `opt` in square brackets: `[Account not found]`, `[Password matches]`, `[Persisted session marker exists]`.
- Chú thích hình đặt phía trên hoặc dưới (thống nhất cả tài liệu), dạng: **Hình X.y: Lược đồ tuần tự "Tên chức năng"**.
- Trước hình có **một đoạn dẫn ngắn** nêu mục đích chức năng và tác nhân thực hiện.
- Sau hình có **phần giải thích luồng xử lý** theo các bước đánh số, mô tả đúng thứ tự trong hình, và nêu rõ các nhánh lỗi.
- Một lược đồ nên vừa trong **một trang**. Nếu dài hơn, tách thành luồng chính và luồng phụ, hoặc tách phần lặp lại bằng `ref`.
- Actor-to-UI messages use English for this project, matching Module 01. Use `actor " " as User` to leave the actor icon unlabeled.
- Name the storage lifeline `Database` when no specific database product is needed.
- Shared style uses `ParticipantPadding 25`, `BoxPadding 10`, gray lifeline borders, transparent group bodies and black dividers.
- Dùng `\n` để xuống dòng có chủ đích trong nhãn thông điệp dài. Giữ mỗi sơ đồ vừa trang, chữ không bị cắt hoặc chồng lên mũi tên.

## 10. Mẫu hoàn chỉnh: chức năng "Create order"

Ví dụ minh họa với thực thể Order; thay bằng thực thể và tên thành phần của dự án. Mẫu đã áp dụng các nguyên tắc rút gọn ở mục 2.1.

**Thành phần (trái → phải):** Admin (Actor) → CMS → Core Service → Database

**Luồng chính:**

| # | Từ | Đến | Thông điệp | Loại |
| --- | --- | --- | --- | --- |
| 1 | Admin | CMS | Ấn vào nút "Thêm mới" | Gọi |
| 2 | CMS | Admin | Chuyển hướng tới trang thêm mới | Trả về |
| 3 | Admin | CMS | Nhập thông tin đơn hàng và ấn nút "Thêm mới" | Gọi |
| 4 | CMS | CMS | validate fields | Self-call |
| 5 | CMS | Core Service | POST /v1/orders (customerId, items) | Gọi |
| 6 | Core Service | Core Service | validate request | Self-call |
| 7 | Core Service | Database | check duplicate order code | Gọi |
| 8 | Database | Core Service | duplicate check result | Trả về (có rẽ nhánh) |
| 9 | Core Service | Database | save order | Gọi (không cần trả về) |
| 10 | Core Service | CMS | 201 Created (orderId) | Trả về |
| 11 | CMS | Admin | Hiển thị "Thêm mới đơn hàng thành công" | Trả về |
| 12 | CMS | Admin | Chuyển hướng tới trang danh sách đơn hàng | Trả về |

**Khối `opt` (trước bước 3):** `[Has attachment]` chứa `ref: Upload file`.

**Khối `alt` (sau bước 6):**

- `[Validation failed]`: Core Service → CMS: `throw VALIDATION_ERROR (400)`; CMS → Admin: hiển thị thông báo lỗi tương ứng. Kết thúc luồng.
- `[Valid request]`: tiếp tục bước 7.

**Khối `alt` (sau bước 8):**

- `[Order code already exists]`: Core Service → CMS: `throw ORDER_CODE_ALREADY_EXISTS (409)`; CMS → Admin: `Hiển thị "Mã đơn hàng đã tồn tại"`. Kết thúc luồng.
- `[Order code available]`: tiếp tục bước 9.

Lỗi chỉ được ném một lần từ Core Service và trả thẳng về CMS; không vẽ chuyển tiếp qua các lớp nội bộ.

**Phần giải thích luồng (mẫu văn bản dưới hình):**

1. Quản trị viên ấn nút "Thêm mới" tại màn hình danh sách; CMS chuyển hướng tới trang thêm mới.
2. Nếu có tệp đính kèm, quản trị viên thực hiện luồng tải tệp (tham chiếu lược đồ "Upload file").
3. Quản trị viên nhập thông tin và xác nhận; CMS kiểm tra định dạng dữ liệu.
4. CMS gọi API `POST /v1/orders` tới Core Service.
5. Core Service kiểm tra dữ liệu và tính hợp lệ nghiệp vụ, rồi lưu đơn hàng vào Database.
6. Kết quả được trả về CMS; CMS thông báo thành công và chuyển về trang danh sách.
7. Trong trường hợp dữ liệu không hợp lệ hoặc trùng mã, Core Service trả lỗi và CMS hiển thị thông báo tương ứng.

## 11. Bảng mã lỗi và exception gợi ý

Dùng thống nhất trong toàn bộ lược đồ.

| Tình huống | Mã HTTP | Mã lỗi gợi ý |
| --- | --- | --- |
| Dữ liệu gửi lên không hợp lệ | 400 | `VALIDATION_ERROR` |
| Chưa đăng nhập, token sai hoặc hết hạn | 401 | `UNAUTHORIZED` |
| Không đủ quyền | 403 | `FORBIDDEN` |
| Không tìm thấy dữ liệu | 404 | `<ENTITY>_NOT_FOUND`, ví dụ `ORDER_NOT_FOUND` |
| Dữ liệu trùng, xung đột | 409 | `<FIELD>_ALREADY_EXISTS`, ví dụ `EMAIL_ALREADY_EXISTS` |
| Gửi yêu cầu quá thường xuyên | 429 | `TOO_MANY_REQUESTS`, hoặc mã nghiệp vụ như `OTP_COOLDOWN` |
| Lỗi hệ thống | 500 | `INTERNAL_ERROR` |

Quy tắc đặt mã lỗi: viết `UPPER_SNAKE_CASE`, tên mô tả nguyên nhân nghiệp vụ, mỗi mã lỗi ứng với một thông báo hiển thị cho người dùng.

**Lưu ý riêng cho chức năng đăng nhập:** không phân biệt "sai username" và "sai mật khẩu" ở thông báo hiển thị cho người dùng. Cả hai trả cùng một mã `INVALID_CREDENTIALS (401)` và Giao diện hiển thị `"Tên đăng nhập hoặc mật khẩu không đúng"`, để không lộ thông tin tài khoản có tồn tại hay không.

## 12. Lỗi thường gặp

- Trộn tiếng Việt và tiếng Anh trong cùng một thông điệp.
- Đặt tên thành phần không nhất quán giữa các lược đồ.
- Quên thông điệp trả về cần thiết, hoặc nhánh lỗi không có phản hồi cho người dùng.
- Biến mọi lớp nội bộ (`LocalAuthService`, `PasswordEncoder`, `OtpService`...) thành lifeline riêng, khiến hình có quá nhiều cột.
- Vẽ cặp gọi–trả về cho mọi thao tác Database/Cache dù kết quả không làm luồng rẽ nhánh.
- Chuyển tiếp lỗi ngược qua từng lớp trung gian thay vì trả thẳng về Giao diện.
- Lồng `alt` trong `alt`, hoặc đặt nhãn điều kiện mơ hồ, lặp lại.
- Đặt nhãn điều kiện sai ngữ cảnh nghiệp vụ (ví dụ `[Upload avatar]` trong chức năng không liên quan đến ảnh đại diện).
- Dùng một lược đồ để mô tả nhiều chức năng khác nhau.
- Đặt lược đồ mà không có đoạn giải thích đi kèm.
