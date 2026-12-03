# Tài liệu kỹ thuật DISCUSS

Bộ tài liệu giải thích kiến trúc và luồng triển khai đã đối chiếu với repository ngày 03/12/2026. Mã nguồn là cơ sở xác định hành vi; có test trong repository không có nghĩa test đã chạy thành công.

1. [Kiến trúc hệ thống](backend/architecture/SYSTEM_ARCHITECTURE.md): ranh giới ứng dụng và hạ tầng.
2. [Backend](backend/README.md): thành phần, dữ liệu và module nghiệp vụ.
3. [Frontend](frontend/README.md): routing, component, store và API service.
4. [Tích hợp](integration/README.md): hợp đồng HTTP, realtime và luồng xuyên module.
5. [Quy ước phát triển](utils/README.md).

## Cách duy trì tài liệu

Mỗi module backend có mười mục: tổng quan, thiết kế, triển khai backend/frontend, tương tác, quy trình, dữ liệu, API, quyết định và trạng thái kiểm thử. Trang frontend tập trung composition và state; liên kết sang module backend để tránh sao chép nghiệp vụ. Endpoint chọn lọc được giải thích trong API contract; annotation controller/DTO là nguồn chi tiết cuối cùng.

Phân biệt **đã triển khai** (có mã xử lý), **một phần** (chỉ có một phần luồng), **dự kiến** (định hướng được ghi rõ), **chưa triển khai** (chưa có trong luồng kiểm tra). Không suy diễn thiết kế dự kiến thành kết quả vận hành.

## Các phần đã gộp

SYSTEM_DESIGN chuyển vào kiến trúc hệ thống; API_DESIGN và API_INTEGRATION gộp vào API_CONTRACT; WEBSOCKET_INTEGRATION gộp vào REALTIME_COMMUNICATION. COMPONENT_DESIGN và ROUTING_DESIGN được đưa vào kiến trúc frontend. TRENDING và PERSONALIZED_FEED gộp vào POST vì dùng cùng truy vấn/service. Không tạo module AI, search engine hay worker reputation khi chưa có triển khai.

Giữ DATABASE_DESIGN, SECURITY_DESIGN, ERROR_HANDLING, hướng dẫn test, UI/UX và quy ước vì có trách nhiệm riêng. Báo cáo chạy test được sinh vào storage/testing, không nhân bản thành nhiều trang kiến trúc.
