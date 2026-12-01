
# Điều chỉnh kiến trúc thông báo DISCUSS

Báo cáo thiết kế kỹ thuật | Backend đã triển khai, frontend chờ tích hợp | 01/12/2026
Mã nguồn đối chiếu: commit bd97ed6b.

## 1. Mục tiêu và hiện trạng

DISCUSS đề xuất chuyển chuông Thông báo sang cập nhật theo sự kiện WebSocket. MySQL lưu thông báo và trạng thái đọc. REST trả danh sách và số chưa đọc cho frontend, kể cả sau khi người dùng offline hoặc mất kết nối.

|Thành phần | Hiện trạng | Thay đổi và trạng thái|
|---|---|---|
|NotificationEvents và Dispatcher | Outbox được ghi cùng transaction nghiệp vụ. Dispatcher đánh thức worker sau commit và có lịch phục hồi. | Tận dụng luồng hiện tại.|
|NotificationOutboxWorker | Worker khóa sự kiện đến hạn, tạo Notification và đánh dấu COMPLETED trong cùng transaction. | Đã thêm tín hiệu nội bộ để gửi WebSocket sau commit.|
|Navbar và notification store | Navbar kiểm tra số chưa đọc mỗi 10 giây khi tab hiển thị. Store tải lại danh sách khi dữ liệu thay đổi. | Bước tiếp theo là mở socket theo phiên đăng nhập và đồng bộ khi nhận sự kiện.|
|WebSocket chat | /chat/events đã dùng WebSocket JSON và xác thực JWT tại handshake. | Backend đã áp dụng cùng cách tổ chức tại /notifications/events.|

## 2. Kiến trúc đề xuất

Luồng ghi: Service nghiệp vụ → Transactional Outbox → Outbox Worker → Notification trong MySQL.
Luồng cập nhật giao diện: Commit Notification → NotificationPublisher → WebSocket → notification store → REST → chuông và danh sách.
Chọn WebSocket JSON tại /notifications/events để phù hợp với kiến trúc chat hiện tại. Server định tuyến theo ID tài khoản đã xác thực khi kết nối. Nếu dự án chọn STOMP, /user/queue/notifications là destination riêng tương ứng và cần client STOMP cùng cấu hình broker.
Kênh /chat/events tiếp tục phục vụ tin nhắn và chỉ báo chưa đọc của chat. Endpoint mới phục vụ chuông Thông báo.


## Xử lý ở backend


## 3. Ranh giới transaction và điểm tích hợp

1. Khi A bình luận vào bài của B, service lưu bình luận và NotificationEvents ghi COMMENT_CREATED trong cùng transaction. Dispatcher đánh thức worker sau commit.
2. Worker lấy OutboxEvent PENDING đến hạn, khóa bản ghi, áp dụng quy tắc người nhận hiện tại, lưu Notification và đánh dấu COMPLETED trong cùng transaction. Unique constraint (event_id, recipient_id) bảo vệ mỗi cặp sự kiện và người nhận.
3. Worker ghi nhận ID và người nhận của bản ghi mới. Listener AFTER_COMMIT chuyển tín hiệu tới NotificationPublisher. Nếu transaction rollback, listener không gửi frame. Khi gửi socket thất bại sau commit, bản ghi vẫn tồn tại và phục hồi qua REST.
4. Các thao tác đánh dấu đã đọc, đọc tất cả và xóa mục đã đọc cũng phát tín hiệu sau commit khi có thay đổi. Các tab và thiết bị của cùng tài khoản dùng tín hiệu đó để đồng bộ.

## 4. Hợp đồng WebSocket


|Tín hiệu | Dữ liệu | Hành vi client|
|---|---|---|
|ready | Loại sự kiện | Đồng bộ REST sau khi session đã được đăng ký.|
|notification.created | notificationId dạng chuỗi | Gom tín hiệu và lấy trạng thái mới qua REST.|
|notification.changed | Loại sự kiện | Đồng bộ lại số chưa đọc và danh sách.|

Ví dụ frame mới: {"type":"notification.created","notificationId":"9812"}. V1 chỉ truyền tín hiệu và ID. Tiêu đề, nội dung và liên kết dùng dữ liệu REST để áp dụng đúng tùy chọn loại trừ của người dùng.
NotificationWebSocketConfiguration đăng ký endpoint và kiểm tra JWT, origin, thời hạn phiên. Server gắn ID từ phiên đã xác thực, quản lý các socket theo tài khoản và dọn session khi đóng hoặc lỗi. Publisher gửi tới mọi session còn hợp lệ của người nhận và cô lập lỗi theo từng socket. Tái sử dụng quy tắc chọn người nhận của worker.
Ở môi trường một instance, registry socket trong bộ nhớ là đủ. Nếu chạy nhiều replica, đề xuất Redis Pub/Sub để chuyển tín hiệu giữa các instance. MySQL tiếp tục lưu dữ liệu dùng để phục hồi nếu kênh realtime gián đoạn.


## Mô hình hoạt động của backend đã triển khai

| Lớp | Trách nhiệm thực tế |
| --- | --- |
| Nghiệp vụ và Outbox | Ghi sự kiện cùng transaction nghiệp vụ. Dispatcher kích hoạt worker sau commit và định kỳ phục hồi sự kiện còn chờ. |
| Worker và dữ liệu | Khóa OutboxEvent đến hạn, chọn người nhận, lưu Notification và hoàn tất OutboxEvent trong một transaction. |
| Phát sự kiện | Listener của NotificationPublisher nhận Changed sau commit và gửi bất đồng bộ qua @Async. |
| Kết nối | NotificationWebSocketConfiguration đăng ký /notifications/events. Server xác thực JWT và gắn ID tài khoản từ phiên đã xác thực. |
| Đọc dữ liệu | NotificationController cung cấp REST để tải lịch sử, lấy số chưa đọc, đánh dấu đã đọc và xóa mục đã đọc. |

### Ví dụ A bình luận vào bài của B

```mermaid
sequenceDiagram
    participant N as Nghiệp vụ
    participant D as MySQL
    participant W as Outbox Worker
    participant P as Publisher
    participant C as WebSocket của B
    N->>D: Commit bình luận và OutboxEvent
    N-->>W: Dispatcher kích hoạt sau commit
    W->>D: Lưu Notification và hoàn tất OutboxEvent
    D-->>W: Commit thành công
    W-->>P: Listener chạy sau commit
    alt B có phiên WebSocket hợp lệ cùng instance
        P-->>C: notification.created và notificationId
    else B chưa kết nối
        Note over D,P: Bản ghi sẵn sàng để lấy qua REST
    end
```

Worker phát sự kiện nội bộ Changed trong transaction sau khi gọi save. Listener chỉ xử lý sự kiện khi transaction đã commit. Nếu rollback, không có frame WebSocket. Khóa duy nhất theo event_id và recipient_id tiếp tục bảo vệ dữ liệu khi retry.

Khi mở socket, server lưu phiên theo tài khoản và gửi frame ready. Publisher kiểm tra thời hạn và giải mã lại JWT khi gửi. Phiên gửi lỗi được gỡ và đóng. Backend phục vụ nhiều tab của cùng tài khoản trên một instance. Kênh relay giữa các replica là phần mở rộng. Các frame realtime được gửi theo khả năng kết nối và REST là đường phục hồi dữ liệu.

Khi người dùng đánh dấu một mục, đánh dấu tất cả hoặc xóa các mục đã đọc, NotificationService phát notification.changed sau commit nếu có bản ghi thực sự thay đổi. Client có thể dùng sự kiện này để đồng bộ cả danh sách và số chưa đọc.

### Trạng thái kiểm thử

19 unit test đã đạt, gồm worker xử lý retry, các thao tác notification service, tùy chọn community và định tuyến đúng người nhận có nhiều phiên. Test publisher dùng session giả lập. Kiểm thử tích hợp trên kết nối thật chưa chạy vì môi trường từ chối truy cập Docker.

## Thiết kế tích hợp frontend


## 5. Vòng đời kết nối và đồng bộ

1. Sau đăng nhập, Navbar gọi hydrate và mở WebSocket thông báo. Khi nhận ready, đồng bộ thêm một lần để bao phủ thay đổi xảy ra giữa lần tải đầu và lúc socket sẵn sàng.
2. Store có thể khử trùng notificationId trong bộ nhớ có giới hạn và gom các frame đến gần nhau. Gọi syncUnreadCount để lấy tóm tắt. Khi tóm tắt thay đổi, tải lại các trang đã nạp. Nếu có frame đến trong lúc đang tải, đánh dấu cần chạy thêm một lượt sau đó.
3. Badge, NotificationPanel và NotificationsPage đọc cùng store. Khi mở panel, gọi REST để lấy dữ liệu mới. Dùng unreadCount từ backend để xử lý đúng khi có tùy chọn loại trừ, nhiều tab hoặc sự kiện đến trễ.
4. Khi socket đóng, thử kết nối lại với khoảng chờ tăng dần. Sau reconnect và ready, đồng bộ REST. Khi quay lại tab hoặc mạng phục hồi, gom các sự kiện trình duyệt xảy ra gần nhau để hạn chế request.
5. Khi socket sẵn sàng, tắt polling 10 giây. Nếu cần, bật polling dự phòng theo cấu hình, ví dụ mỗi 60 giây khi socket mất kết nối và tab đang hiển thị. Khi đổi tài khoản hoặc đăng xuất, hủy timer, đóng socket và bỏ phản hồi của phiên cũ.

## 6. API và phục hồi


|Tình huống | Cách xử lý|
|---|---|
|Online, socket hoạt động | Nhận tín hiệu theo sự kiện và cập nhật qua REST.|
|Offline hoặc socket gián đoạn | MySQL lưu thông báo. Đồng bộ khi đăng nhập, quay lại tab hoặc reconnect.|
|Đọc hoặc xóa ở một tab | REST ghi thay đổi. Tín hiệu sau commit đồng bộ các phiên khác.|

Các API tiếp tục sử dụng gồm GET /notifications, GET /notifications/unread-count, PUT /notifications/{id}/read, PUT /notifications/read-all và DELETE /notifications/read.
WebSocket hỗ trợ phiên web đang kết nối. Nếu người dùng đóng trình duyệt, thông báo được lấy lại từ MySQL qua REST ở lần truy cập tiếp theo.


## Triển khai và kiểm thử


## 7. Thứ tự triển khai

1. Backend bổ sung endpoint riêng, listener sau commit và publisher. Kiểm thử xác thực và định tuyến theo người nhận.
2. Frontend tích hợp socket với Navbar và notification store. Dùng REST hiện có cho danh sách và số chưa đọc. Dừng polling khi đã nhận ready.
3. Kiểm thử với hai tài khoản, nhiều tab và mô phỏng mất kết nối. Triển khai qua cờ cấu hình để có thể quay về polling hiện tại khi cần.

## 8. Tiêu chí nghiệm thu


|Ca kiểm thử | Kết quả kỳ vọng|
|---|---|
|Bình luận hợp lệ khi B online | Chuông của B cập nhật ngay sau đồng bộ REST. Phiên tài khoản khác không nhận frame.|
|B offline hoặc socket rớt | Bản ghi còn trong MySQL. Reconnect hoặc đăng nhập lại đồng bộ đủ.|
|Transaction rollback hoặc worker retry | Không phát cho dữ liệu rollback. Retry không sinh bản ghi trùng.|
|Đọc mục, đọc tất cả hoặc xóa mục đã đọc | Badge của các tab cùng tài khoản khớp số từ REST.|
|Frame trùng hoặc đến khi đang tải | Badge không tăng trùng. Store có lượt đồng bộ tiếp nếu cần.|
|Đổi tài khoản hoặc phiên hết hạn | Dữ liệu tài khoản cũ không xuất hiện trong phiên mới.|
|Socket sẵn sàng và không có hoạt động | Không có request kiểm tra theo timer 10 giây.|

Theo dõi độ trễ từ lúc Notification commit đến khi chuông cập nhật, số lần reconnect, lỗi gửi, lượt polling dự phòng và số request kiểm tra trên mỗi người dùng.

## 9. Mã nguồn đối chiếu

Backend: NotificationEvents, NotificationOutboxDispatcher, NotificationOutboxWorker, Notification, NotificationService, NotificationController và ChatWebSocketConfiguration.
Frontend: Navbar.tsx, useNotificationStore.ts, NotificationPanel.tsx và API thông báo trong services/index.ts.
Trạng thái triển khai: endpoint và publisher đã có trong backend. Trình duyệt hiện vẫn dùng polling như trước.

