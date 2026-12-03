# Bộ dữ liệu SQL mẫu cho DISCUSS

File `data/social-demo-data.sql` nạp dữ liệu tổng hợp cho môi trường phát triển. File tạo **1.000 bài viết** gồm 120 bài luận dài, 400 bài hỏi đáp và 480 bài thảo luận; kèm bình luận theo luồng, lượt thích, lưu bài, thông báo, tin nhắn, tài khoản và cộng đồng.

Tổng số bản ghi được tạo xấp xỉ **11.627** trên các bảng dữ liệu mạng xã hội. Nội dung không lấy từ người dùng thật, tài khoản mẫu không có mật khẩu đăng nhập và không tạo tệp đính kèm giả.

## Cách chạy

1. Khởi động ứng dụng một lần để Hibernate tạo schema và bảo đảm MySQL đang chạy.
2. Mở `data/social-demo-data.sql` bằng MySQL Workbench, chọn đúng schema của dự án, rồi chạy toàn bộ script trong cùng một kết nối.

Có thể chạy bằng MySQL CLI từ thư mục gốc (thay tên user và database theo `.env`):

```powershell
cmd /c "mysql -h localhost -P 3306 -u DB_USER -p DB_NAME < data\social-demo-data.sql"
```

Script dùng UTF-8, không xóa dữ liệu cũ và có kiểm tra để bỏ qua các bản ghi mẫu đã tồn tại. Chỉ nên nạp vào database phát triển; nên sao lưu trước khi thêm một bộ dữ liệu lớn.

Các bảng chứa tệp media/đính kèm, phiên đăng nhập, token và hàng đợi gửi thông báo không được làm giả: chúng cần tệp thật, thông tin xác thực hoặc phải được xử lý bởi luồng ứng dụng.

## Xóa dữ liệu báo cáo

Chọn schema DISCUSS trong MySQL Workbench và chạy toàn bộ file `data/clear-reports.sql`. Script xóa báo cáo của mọi người dùng ở cả bốn loại, cùng thông báo và sự kiện hàng đợi của báo cáo. Chạy lại bộ seed sẽ không tạo báo cáo mẫu.
