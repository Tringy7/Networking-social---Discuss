# NOTIFICATION — Danh sách và bộ đếm thông báo

## 1. Tổng quan module

Tính năng frontend của miền NOTIFICATION chuyển thao tác người dùng thành request và phản ánh kết quả server. Phạm vi nghiệp vụ và giới hạn nằm trong [module NOTIFICATION](../../backend/modules/NOTIFICATION.md).

## 2. Kiến trúc và thiết kế

NotificationPanel/NotificationsPage đọc useNotificationStore, filter từ useNotificationPreferences. connectNotificationEvents báo store đồng bộ REST. Loading trang tiếp theo khác trạng thái danh sách rỗng; markRead và markAllRead cập nhật counter rồi đối soát server.

Backend sở hữu quy tắc và dữ liệu; frontend sở hữu composition và trạng thái tương tác. Guard điều hướng không thay backend authorization.

## 3. Triển khai backend

Xem [triển khai, quyền và transaction](../../backend/modules/NOTIFICATION.md) ở các mục 3, 6 và 7. Frontend phụ thuộc DTO do backend trả, không đọc entity/database trực tiếp. Chỉ đánh dấu thao tác thành công khi nhận kết quả phù hợp; timeout mạng không chứng minh server chưa commit.

## 4. Triển khai frontend

useNotificationStore phối hợp dữ liệu dùng chung hoặc vòng đời request; notificationService định nghĩa thao tác tích hợp. Page giữ ngữ cảnh route và component nhận dữ liệu/callback theo composition ở trên. Input và bản nháp cần được giữ khi gặp lỗi có thể sửa; loading API khác Suspense tải mã page. Dữ liệu rỗng không được đồng nhất với request thất bại.

## 5. Tương tác thành phần

```mermaid
flowchart LR
    P[Page và component nghiệp vụ] -->|Dữ liệu nhập và ID| S[useNotificationStore]
    S --> A[notificationService]
    A -->|HTTP có cookie hoặc kênh chat| B[Backend]
    B -->|DTO hoặc tín hiệu đồng bộ| S
    S -->|State mới| P
```

Sơ đồ là luồng trách nhiệm; một số page gọi service trực tiếp. Riêng chat văn bản đi WebSocket qua store; REST tiếp tục tải dữ liệu và gửi tệp. Với notification, socket báo thay đổi để store gọi REST thay vì thay trực tiếp toàn bộ dữ liệu.

## 6. Quy trình nghiệp vụ

hydrate ghép trang và loại trùng; markRead cập nhật badge rồi đối soát. Revision loại kết quả của phiên cũ.

Tiền điều kiện, dữ liệu thay đổi và các trường hợp từ chối theo quy trình trong [module backend](../../backend/modules/NOTIFICATION.md). UI phải xử lý mất phiên và đổi route khi request đang chờ, không chỉ kịch bản thành công.

## 7. Dữ liệu và dòng dữ liệu

Không có database riêng cho tính năng frontend. Service chuyển response sang type UI; store/local state giữ bản sao để render. Những ID chuyển thành chuỗi ở mapper frontend vẫn phải được gửi đúng hợp đồng server. Không dùng dữ liệu cục bộ để suy ra quyền hoặc tình trạng bền vững chưa được xác nhận. Mô hình entity và transaction thuộc [backend](../../backend/modules/NOTIFICATION.md).

## 8. Tích hợp API

Bảng endpoint của tính năng: [API NOTIFICATION](../../backend/modules/NOTIFICATION.md#8-tích-hợp-api).

Endpoint, request/response, validation và quyền theo [API của module](../../backend/modules/NOTIFICATION.md) và [API contract](../../integration/API_CONTRACT.md). ApiError mang code/status/errors; caller quyết định hiện thông báo hoặc lỗi field. Multipart không tự đặt Content-Type vì browser cần boundary.

## 9. Quyết định kỹ thuật

Tách service khỏi component giúp ánh xạ DTO và transport ở một nơi. Store/hook chia sẻ dữ liệu và thao tác cần dùng lại; state tạm thời vẫn thuộc component/page. Cách này giảm truyền props qua nhiều tầng nhưng đòi hỏi reset/đối soát dữ liệu khi đổi phiên. Không mặc định mọi mutation đã có optimistic update hoặc retry; phải xét action đang dùng.

## 10. Kiểm thử và trạng thái

Đã có mã UI/tích hợp cho phạm vi trên. Chưa chạy lại test trong đợt tài liệu này; không xác nhận E2E pass hoặc coverage. Kiểm tra thành công, lỗi quyền, lỗi field, danh sách trống và response cũ sau đổi query/phiên. Xem [hướng dẫn test frontend](../TESTING_GUIDELINES.md); giới hạn nghiệp vụ theo trạng thái trong module backend.
