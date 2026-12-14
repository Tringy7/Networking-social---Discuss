# Báo cáo cập nhật nội dung bằng WebSocket

## Mục tiêu

Khi người dùng đang lướt tab “Cho bạn”, bài mới đủ điều kiện sẽ được tải nền và nối xuống cuối danh sách. Danh sách hiện tại không bị đảo thứ tự và người dùng không cần bấm cập nhật.

## Quy tắc phân bổ bài trang chủ

Tab “Cho bạn” trả tối đa 10 bài mỗi lô. Backend lọc theo quyền truy cập rồi chia nguồn theo tỉ lệ 5/3/2: 5 bài lấy ngẫu nhiên từ cộng đồng user tham gia hoặc sở hữu; 3 bài mới nhất từ các cộng đồng đó; 2 bài mới nhất từ cộng đồng công khai user chưa tham gia. Trùng lặp giữa các nhóm bị loại. Nếu nhóm bài mới thiếu bài, backend bù bằng bài ngẫu nhiên từ cộng đồng user tham gia; nếu vẫn thiếu, bù bằng các bài user được phép xem. Nhóm bài mới ở đầu lô để được ưu tiên. Seed ngẫu nhiên được giữ trong phiên feed để thứ tự các lô ổn định hơn.

Ở lần tải đầu, “bài mới” nghĩa là bài trong 24 giờ gần nhất. Backend giữ một khoảng thời gian cố định khi phân trang các nhóm mới và lưu offset riêng cho nhóm bài trong cộng đồng đã tham gia và nhóm ngoài cộng đồng. Bài mới phát sinh trong lúc đang tải được xét ở khoảng kế tiếp sau khi khoảng hiện tại đã đọc hết. Đây là luật phân bổ đơn giản, không phải mô hình gợi ý máy học. Các tab “Mới nhất” và “Xu hướng” giữ cách xếp hiện tại.

## Luồng realtime

1. Backend xử lý sự kiện nghiệp vụ qua transactional outbox và lưu thông báo bền vững trong database.
2. Sau commit, `NotificationPublisher` gửi `notification.created` tới các WebSocket session của người nhận.
3. Trang chủ tab “Cho bạn” gửi `feed.subscribe`; trang cộng đồng gửi `community.subscribe`. Backend kiểm tra quyền; cộng đồng riêng tư yêu cầu tư cách thành viên ACTIVE hoặc là chủ sở hữu.
4. Sau khi bài viết được commit, backend phát `post.created` tới session trang chủ và các session đã subscribe cộng đồng đó. Quyền xem được xác minh lại trước khi gửi.
5. `connectNotificationEvents` phát DOM event `discuss:realtime-content-change`. Trang cộng đồng hiện nút tải; trang chủ tự tải lô 10 bài theo phân bổ 5/3/2 và nối bài chưa thấy xuống cuối danh sách.

Socket chỉ là tín hiệu báo có thay đổi; REST vẫn là nguồn dữ liệu chính. Khi socket mất kết nối, cơ chế đồng bộ thông báo khi ứng dụng hoạt động trở lại vẫn được giữ nguyên.

## Phạm vi

Realtime bài viết trang chủ hiện hoạt động ở tab “Cho bạn” khi WebSocket đang kết nối. Các bài mới được thêm theo lô 10, không chen lên đầu feed. Trang cộng đồng vẫn yêu cầu người dùng bấm nút cập nhật.

Vote/comment chưa phát realtime cho người đang xem; có thể bổ sung sự kiện `post.changed`/`comment.created` cùng cơ chế subscribe theo cộng đồng hoặc post ID. Khi chạy nhiều backend instance, cần broker pub/sub liên instance vì các session hiện được lưu trong bộ nhớ từng instance.

## Thay đổi mã

- `frontend/src/utils/connectNotificationEvents.ts`: hỗ trợ feed/community subscribe, phát event nội bộ cho `post.created`, giữ đồng bộ thông báo hiện có.
- `backend/src/main/java/com/discuss/discuss/service/notification/NotificationPublisher.java`: nhận lệnh subscribe/unsubscribe, kiểm tra quyền đọc và phát `post.created` sau commit.
- `backend/src/main/java/com/discuss/discuss/service/notification/NotificationEvents.java`: phát sự kiện bài mới sau khi bài và outbox event được tạo trong transaction.
- `backend/src/main/java/com/discuss/discuss/repository/CommunityMemberRepository.java`: truy vấn xác minh membership đang hoạt động.
- `backend/src/main/java/com/discuss/discuss/service/post/PostQueryService.java` và `PostSpecifications.java`: chọn 10 bài theo tỷ lệ 5/3/2, lọc quyền, khử trùng và bù nhóm thiếu.
- `backend/src/main/java/com/discuss/discuss/controller/post/PostController.java`: nhận seed và mốc thời gian của phiên feed.
- `frontend/src/store/usePostStore.ts` và `frontend/src/services/index.ts`: giữ seed/cursor feed, tải từng lô 10 và nối ID bài mới vào cuối danh sách.
- `backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationPublisherTest.java`: cập nhật dependency khởi tạo publisher.
- `frontend/src/pages/home/HomePage.tsx`: subscribe feed khi đang ở tab “Cho bạn”, tự tải lô mới khi nhận WebSocket event và giữ nguyên thứ tự backend trả về.
- `frontend/src/pages/community/CommunityDetailPage.tsx`: hiện nút làm mới bài viết; bấm sẽ tải lại trang đầu của cộng đồng.
- `frontend/src/social.css`: định dạng nút cập nhật.

Mở rộng giao thức WebSocket notification, không thêm Kafka/RabbitMQ. Chưa chạy kiểm thử trong thay đổi này.
