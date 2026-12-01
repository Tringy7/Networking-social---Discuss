# Quy chuẩn mã nguồn DISCUSS

Áp dụng cho mã mới và phần mã được sửa trong backend, frontend, SQL và test. **Phải** là điều kiện review. **Nên** là mặc định có thể điều chỉnh khi mô tả PR nêu rõ lý do và ảnh hưởng. Trong PR sửa lỗi, giới hạn việc chuẩn hóa vào phần liên quan để diff dễ kiểm tra.

## 1. Đặt tên

Tên viết bằng tiếng Anh, thể hiện nghiệp vụ và đơn vị. Dùng tên đã có trong mô hình DISCUSS như Post, Community, Notification và OutboxEvent. Dùng cùng một thuật ngữ xuyên suốt API, service và giao diện.

| Đối tượng | Quy tắc | Ví dụ |
| --- | --- | --- |
| Java class, record, enum | PascalCase, tên file khớp kiểu public | PostQueryService, NotificationResponseDTO |
| Java package | Chữ thường, theo module | service.notification, controller.post |
| Java method, TS function, biến | camelCase. Hàm bắt đầu bằng động từ | markNotificationAsRead, loadMorePosts |
| Boolean | Dùng vị từ có nghĩa | isRead, hasMore, canReadPost |
| Hằng số Java và enum value | UPPER_SNAKE_CASE | MAX_ATTEMPTS, POST_CREATED |
| React component và file component | PascalCase | NotificationPanel.tsx |
| React hook và Zustand store | Bắt đầu bằng use, tên file khớp export chính | useNotificationStore.ts |
| TS utility và file dịch vụ | camelCase | connectNotificationEvents.ts |
| SQL table, column, index | snake_case, theo quy ước schema đang dùng | post_votes, recipient_id, idx_notifications_recipient_read |
| REST | Tên tài nguyên số nhiều, phân đoạn nhiều từ dùng kebab-case | /posts, /notifications/unread-count |
| WebSocket event | Giữ bảng tên của từng module. Sự kiện thông báo mới dùng <module>.<action> | notification.created, notification.changed |
| Thời gian, kích thước, bộ đếm | Ghi đơn vị hoặc ngữ nghĩa trong tên khi dễ nhầm | retryDelayMs, ageHours, unreadCount |

- **Phải** dùng tên phân biệt vai trò: actorId, recipientId, viewerId, postAuthorId. Tránh data, result2, temp, handleStuff và các hậu tố chung chung như Manager hoặc Helper khi có tên nghiệp vụ cụ thể.
- Dùng find khi kết quả có thể vắng mặt, require khi vắng mặt là lỗi nghiệp vụ, count khi trả số lượng. Với hàm có tác dụng phụ, tên phải chỉ rõ thao tác ghi hoặc phát sự kiện.
- Dùng cặp RequestDTO và ResponseDTO cho hợp đồng mới theo quy ước Java hiện hành. Tên test mô tả tình huống và kết quả, ví dụ rejectsReadingAnotherUsersNotification.

## 2. Quy tắc viết code

- **Phải** để mỗi hàm thực hiện một việc có thể diễn đạt ngắn gọn. Dùng guard clause khi kiểm tra đầu vào hoặc điều kiện thoát. Tách hàm khi có một thao tác nghiệp vụ độc lập hoặc cần tái sử dụng.
- Ưu tiên biến bất biến khi có thể. Dùng const ở TypeScript theo mặc định và chỉ dùng let khi cần gán lại. Dùng final cho dependency Java được tiêm qua constructor.
- **Phải** đặt hằng có tên cho giới hạn và timeout có ý nghĩa. Chỉ đưa vào cấu hình khi giá trị cần thay đổi theo môi trường hoặc vận hành.
- Comment giải thích lý do, giả định hoặc ràng buộc khó suy ra. Xóa comment lỗi thời và đoạn code bị comment. Khi logic có nhánh, viết rõ điều kiện trước khi cân nhắc rút gọn.
- Xóa import, biến và helper không dùng. Dùng quy ước định dạng của tệp đang sửa. Với file mới, Java dùng 4 dấu cách, TS/TSX dùng 2 dấu cách, UTF-8 và có newline cuối file.

## 3. Backend Spring Boot

| Lớp | Trách nhiệm |
| --- | --- |
| Controller | Khai báo route, validate request DTO và trả HTTP status cùng response DTO |
| Service | Thực hiện nghiệp vụ, kiểm tra quyền theo tài nguyên, điều phối transaction |
| Repository | Truy vấn và lưu dữ liệu, áp dụng điều kiện theo user, trạng thái và phạm vi khi cần |
| Entity | Mapping và bất biến của dữ liệu lưu trữ |
| Mapper hoặc Support hiện có | Chuyển DTO và tái sử dụng logic dùng chung trong module |
| Dispatcher và Worker | Điều phối tác vụ, xử lý theo lô, retry và ghi trạng thái |
| Publisher WebSocket | Định tuyến tín hiệu đã commit theo tài khoản và dọn phiên kết nối |

- **Phải** xác định người thực hiện từ phiên đăng nhập. Khi thao tác theo ID, kiểm tra quyền trên chính tài nguyên. Áp dụng cùng điều kiện cho API danh sách, chi tiết và thao tác ghi.
- Validate dữ liệu tại API và kiểm tra bất biến nghiệp vụ trong service. Giữ mã lỗi, response envelope và quy ước phân trang của API hiện có. Thay đổi hợp đồng phải cập nhật caller và test tương ứng.
- Đặt transaction tại ranh giới nghiệp vụ. Ghi dữ liệu liên quan trong cùng transaction khi cần tính nguyên tử. Với Outbox, lưu bản ghi cùng transaction nghiệp vụ và phát WebSocket sau commit.
- Với retry hoặc thao tác song song, **phải** kiểm tra tính idempotent và tính nhất quán. Ưu tiên khóa hoặc unique constraint có lý do rõ ràng, ví dụ cặp event_id và recipient_id của thông báo.
- Với danh sách, giới hạn page size, xác định thứ tự ổn định và tránh truy vấn mỗi item trong vòng lặp. Dùng projection hoặc truy vấn theo lô khi cần.
- Dùng exception và mã lỗi thống nhất của module. Chỉ bắt lỗi khi có thể xử lý, bổ sung ngữ cảnh hoặc chuyển sang mã lỗi đúng. Log đủ ID để lần theo luồng và tránh ghi JWT, cookie, mật khẩu hoặc nội dung riêng tư.

## 4. Frontend React và TypeScript

- **Phải** gọi HTTP qua API client và service của module để dùng chung xử lý phiên và lỗi. Type request và response tại biên. Với dữ liệu WebSocket, parse an toàn và kiểm tra loại frame trước khi dùng.
- Page điều phối màn hình. Component hiển thị và xử lý tương tác UI. Store giữ dữ liệu dùng chung. Giữ state chỉ dùng trong một component ở component đó. Tính giá trị dẫn xuất từ nguồn dữ liệu chính.
- Dùng useEffect cho việc đồng bộ với hệ thống bên ngoài. Dọn listener, timer và WebSocket trong cleanup. Khi đổi tài khoản hoặc route, hủy request hoặc bỏ response cũ để dữ liệu không ghi đè phiên mới.
- **Phải** xử lý loading, empty, error và trạng thái đang gửi tại các thao tác liên quan. Chặn gửi lặp khi request đang chạy. Với optimistic update, cần có cách khôi phục khi thất bại.
- Khi API trả thứ tự xếp hạng, render theo thứ tự đó. Dùng ID ổn định làm key. Khi phân trang, khử trùng theo ID và tôn trọng chỉ báo còn trang của API.
- Ưu tiên phần tử HTML đúng ngữ nghĩa. Nút chỉ có icon phải có tên truy cập được. Luồng điều khiển chính phải dùng được bằng bàn phím.

## 5. MySQL, cấu hình và dữ liệu

- **Phải** dùng tham số bind cho giá trị truy vấn. Khi cho client chọn cột sort hoặc filter, ánh xạ từ danh sách giá trị được hỗ trợ.
- Thay đổi schema phải xét dữ liệu cũ, thứ tự triển khai và khả năng khôi phục. Đặt tên rõ cho constraint và index. Xác minh truy vấn nóng bằng EXPLAIN trước khi thêm index theo phỏng đoán.
- Giữ khóa ngoại và tính duy nhất ở DB khi đó là bất biến nghiệp vụ. Với script dữ liệu, mô tả phạm vi tác động và điều kiện chạy lại an toàn. Phân biệt dữ liệu demo với dữ liệu vận hành.
- Đưa secret vào biến môi trường hoặc cơ chế quản lý secret của môi trường. Tệp ví dụ chỉ chứa placeholder. Dùng cùng quy ước múi giờ trong lưu trữ và tính toán.

## 6. Kiểm thử và điều kiện duyệt PR

- **Phải** kiểm chứng hành vi thay đổi qua điểm vào thực tế. Dùng test hiện có nếu đã bao phủ. Bổ sung test khi cần bắt hồi quy cụ thể hoặc khi nghiệp vụ mới thiếu kiểm chứng.
- Chọn tầng thấp nhất đủ xác minh. Unit cho công thức và nhánh nghiệp vụ. Integration cho HTTP, quyền, cơ sở dữ liệu và transaction. E2E cho hành trình xuyên giao diện và backend.
- Với thay đổi quyền hoặc trạng thái, kiểm tra cả ca được phép, bị từ chối và dữ liệu biên liên quan. Với realtime hoặc retry, xét mất kết nối, gửi trùng và rollback nếu chạm tới các nhánh này.
- PR nêu hành vi thay đổi, ảnh hưởng API hoặc schema, và kết quả test thực tế. Nếu một nhóm test chưa chạy, ghi rõ nhóm đó và lý do.
- Commit nên theo mẫu type(scope): summary, ví dụ feat(notification): deliver updates over WebSocket. Mỗi commit có mục đích rõ và tránh format hàng loạt ngoài phạm vi.

### Lệnh kiểm tra

Trong thư mục backend:

```powershell
mvn test
mvn -Pall-tests verify
```

Lệnh thứ hai chạy thêm integration và E2E. Chuẩn bị Docker cho các test dùng Testcontainers.

Trong thư mục frontend:

```powershell
npm run lint
npm run test:unit
npm run build
```

Cấu hình ESLint hiện tại áp dụng rule cho JS/JSX. Khi review TS/TSX, kiểm tra kiểu và logic của phần thay đổi. Vite build xác minh việc đóng gói.

### Checklist trước khi merge

- [ ] Tên phản ánh nghiệp vụ và đúng quy ước của module.
- [ ] API validate đầu vào và chặn truy cập sai tài nguyên.
- [ ] Luồng ghi, retry và thông báo giữ dữ liệu nhất quán.
- [ ] Truy vấn, phân trang và trạng thái giao diện được kiểm tra ở đường đi thực tế.
- [ ] PR ghi đầy đủ kết quả kiểm thử và ảnh hưởng đến caller, schema hoặc cấu hình.
