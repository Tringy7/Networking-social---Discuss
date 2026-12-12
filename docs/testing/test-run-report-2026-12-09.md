# Báo cáo lỗi chạy test — 09/12/2026

## Phạm vi và kết quả tổng quan

Báo cáo này đối chiếu log do người dùng cung cấp với report XML trong `backend/target` và mã nguồn hiện có. Log được tạo ngày 09/12/2026, chạy từ PowerShell trên Windows.

| Nhóm | Kết quả trong log |
| --- | ---: |
| Tổng hợp runner | 723 PASSED, 24 FAILED, 4 NOT RUN |
| Backend integration | 239 test, 14 thất bại |
| Backend E2E | 16 test, 1 assertion failure, 9 test errors |
| Frontend unit/integration | 32 test, 6 file đều passed |
| Frontend browser E2E | Không khởi chạy được; 4 test NOT RUN |

Coverage frontend được báo cáo là 3,76% statements, 3,13% branches, 3,24% functions và 4,15% lines. Đây là độ bao phủ thấp, nhưng không phải nguyên nhân trực tiếp làm lần chạy thất bại.

## Lỗi gốc 1: Category initializer bị vô hiệu hóa

**Ảnh hưởng:** 9 backend E2E test lỗi trước khi chạy phần nghiệp vụ chính.

`CategoryDataInitializer` hiện bị comment toàn bộ, vì vậy database test không có category. `CommunityDataInitializer` cần category theo slug để tạo dữ liệu cộng đồng; log xác nhận cả 8 community mẫu đều bị bỏ qua vì thiếu category và ghi nhận đã seed 0 community.

Sau đó `AbstractWorkflowE2ETest.createCommunity()` gọi `GET /categories`, giả định phần tử đầu tiên tồn tại rồi đọc `get(0).get("id")`. Danh sách rỗng làm `get(0)` trả `null`, gây `NullPointerException` tại dòng 49. Chín E2E bị ảnh hưởng là Admin, Comment, CommunityModeration, Community, CrossModule, Notification, Post, Report và Reputation.

**Kết luận:** Đây là một lỗi khởi tạo dữ liệu test dùng chung, không phải chín lỗi nghiệp vụ độc lập.

**Đối chiếu:** [CategoryDataInitializer.java](../../backend/src/main/java/com/discuss/discuss/config/init/CategoryDataInitializer.java), [CommunityDataInitializer.java](../../backend/src/main/java/com/discuss/discuss/config/init/CommunityDataInitializer.java), [AbstractWorkflowE2ETest.java](../../backend/src/test/e2e/java/com/discuss/discuss/e2e/support/AbstractWorkflowE2ETest.java).

## Lỗi gốc 2: Quy tắc public security quá rộng và test phân loại route chưa khớp

**Ảnh hưởng:** 14 dynamic case trong `EndpointAuthorizationIT` nhận 400, 200, 404 hoặc 500 trong khi test chờ 401.

Log/report XML ghi nhận:

| Status thực tế | Số case | Dấu hiệu |
| --- | ---: | --- |
| 200 | 4 | Route được SecurityConfiguration cho phép anonymous nhưng test không nhận diện là public |
| 404 | 7 | Request đi tới controller/service rồi không tìm thấy community, post hoặc user mẫu có ID/name `1` |
| 500 | 2 | `HttpMediaTypeNotSupportedException` do request tổng quát không gửi Content-Type/body phù hợp; exception rơi vào handler 500 tổng quát |
| 400 | 1 | Request tổng quát thiếu dữ liệu bắt buộc hoặc không đáp ứng validation |

`EndpointAuthorizationIT.publicEndpoint()` chỉ loại trừ một phần route public. Trong khi đó `SecurityConfiguration` khai báo các matcher chỉ theo path như `/communities/*`, `/communities/*/members`, `/posts`, `/posts/*` và `/posts/*/comments`. Các matcher này không giới hạn HTTP method. Chúng bao gồm cả route đọc public lẫn route ghi cần đăng nhập, ví dụ `POST /posts`, `PATCH /posts/{id}`, `DELETE /posts/{id}`, `POST /communities/{name}/members` và `POST /posts/{id}/comments`.

Vì thế, 14 kết quả không thể được coi đơn giản là lỗi của assertion test: có **rủi ro phân quyền thật** do matcher public áp dụng cho cả phương thức ghi. Đồng thời, test hiện gửi request chung với path parameter thay bằng `1`, nhưng không tạo body/query hợp lệ; vì vậy các 404/400/500 cũng không chứng minh được trạng thái phân quyền mong muốn.

Export XML chỉ lưu tên dynamic test dạng `[13]`, `[23]`… và không lưu method/path hiển thị. Do đó report này xác định được số lượng, nhóm status và một số lỗi từ log, nhưng không thể gán chính xác cả 14 case cho từng endpoint chỉ từ artifact hiện có.

**Đối chiếu:** [SecurityConfiguration.java](../../backend/src/main/java/com/discuss/discuss/config/SecurityConfiguration.java), [EndpointAuthorizationIT.java](../../backend/src/test/integration/java/com/discuss/discuss/integration/security/EndpointAuthorizationIT.java), [PostController.java](../../backend/src/main/java/com/discuss/discuss/controller/post/PostController.java), [CommunityMemberController.java](../../backend/src/main/java/com/discuss/discuss/controller/community/CommunityMemberController.java).

## Lỗi gốc 3: Test gửi JSON vào endpoint chat chỉ nhận multipart

**Ảnh hưởng:** 1 backend E2E failure, `ChatWorkflowE2ETest.shouldDeduplicateRetriedMessagesAndExposeHistoryToRecipient`.

Test gửi body JSON tới `POST /chat/{id}/messages` và chờ 201. Nhưng `ChatMessageController` chỉ khai báo mapping cho endpoint này với `consumes = multipart/form-data`; không có mapping nhận JSON cho tin nhắn văn bản. Spring ném `HttpMediaTypeNotSupportedException`. `GlobalExceptionHandler` không xử lý riêng exception này nên exception rơi vào `@ExceptionHandler(Exception.class)` và trả 500; vì vậy test thấy 500 thay vì 201.

**Kết luận:** Hợp đồng test và API hiện tại không khớp. Cần quyết định gửi tin nhắn văn bản qua WebSocket như luồng realtime đang dùng, hoặc bổ sung endpoint JSON nếu REST text-message là hợp đồng cần hỗ trợ. Riêng lỗi media type nên được ánh xạ thành 415, không phải 500.

**Đối chiếu:** [ChatWorkflowE2ETest.java](../../backend/src/test/e2e/java/com/discuss/discuss/e2e/workflows/ChatWorkflowE2ETest.java), [ChatMessageController.java](../../backend/src/main/java/com/discuss/discuss/controller/chat/ChatMessageController.java), [GlobalExceptionHandler.java](../../backend/src/main/java/com/discuss/discuss/exception/GlobalExceptionHandler.java).

## Lỗi môi trường: Frontend browser E2E không chạy

Playwright dừng khi kiểm tra web server vì `http://localhost:5173` đã được sử dụng. Cấu hình `webServer` đặt `reuseExistingServer: false`, do đó không dùng server đang chạy sẵn và cũng không chạy được bốn browser E2E. Đây là **4 NOT RUN**, không phải bốn lỗi assertion của frontend.

**Đối chiếu:** [playwright.config.ts](../../frontend/playwright.config.ts).

## Cảnh báo không làm lần chạy này thất bại

- Spring cảnh báo `spring.jpa.open-in-view` đang bật. Đây là cảnh báo cấu hình hiệu năng/truy vấn, không phải nguyên nhân của 24 failures trong log.
- Docker, MySQL, Redis, MinIO và Mailpit đều khởi động được trong các backend E2E.
- Toàn bộ 32 frontend unit/integration tests đều pass.

## Thứ tự xử lý đề xuất

1. Khôi phục khởi tạo category trong profile test; thêm kiểm tra fixture để E2E báo lỗi rõ nếu `/categories` rỗng.
2. Thu hẹp security matcher theo HTTP method: chỉ cho anonymous các route đọc thực sự public; yêu cầu xác thực cho create/update/delete/join/comment/vote/save/restore. Bổ sung test phân quyền theo method và lưu tên method/path trong dynamic test.
3. Chốt hợp đồng gửi chat văn bản, rồi đồng bộ controller hoặc E2E test. Ánh xạ `HttpMediaTypeNotSupportedException` về 415.
4. Dừng tiến trình đang dùng cổng 5173 rồi chạy lại browser E2E.
5. Chạy lại toàn bộ suite sau các sửa đổi và tạo report mới; số coverage hiện tại chưa đủ để kết luận độ bao phủ nghiệp vụ.

## Giới hạn kết luận

Report này phân tích log và source hiện tại, không sửa code và không chạy lại test. Với 14 dynamic authorization cases, artifact không lưu tên route cụ thể; cần sửa reporter/test display name hoặc chạy lại sau khi bổ sung log để liệt kê chính xác từng method/path.
