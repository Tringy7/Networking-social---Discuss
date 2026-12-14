# Thiết kế giao diện quản trị Discuss

Khu vực `/admin` phục vụ quản trị viên cần tra cứu, kiểm duyệt và theo dõi thao tác trên Discuss. Giao diện ưu tiên ba việc thường gặp: nhận biết mục cần xử lý, tìm đúng đối tượng và xác nhận trước khi thay đổi dữ liệu.

## Bố cục và nhận diện

Xem khung Sidebar-07, hệ màu Lyra Neutral và các quy tắc trình bày trong [tài liệu thiết kế](../docs/frontend/UI_UX_GUIDELINES.md#giao-diện-quản-trị). Bảng chia sẻ thành phần shadcn Table và dùng phân trang từ máy chủ.

## Các màn hình

| Màn hình | Tuyến đường | Bố cục và thao tác |
| --- | --- | --- |
| Tổng quan hệ thống | `/admin` | Bốn thẻ thống kê nằm phía trên bảng báo cáo theo loại đối tượng và danh sách hạn chế đang áp dụng. Số đang hoạt động nằm dưới tổng người dùng và tổng cộng đồng. |
| Người dùng | `/admin/users` | Tìm theo tên người dùng hoặc email, lọc vai trò và trạng thái. Hồ sơ riêng tại `/admin/users/:userId` hiển thị ảnh, thông tin tài khoản, giới thiệu và hoạt động. Khóa hoặc mở khóa có xác nhận. |
| Cộng đồng | `/admin/communities` | Tìm theo tên, lọc trạng thái và quyền hiển thị. Hồ sơ tại `/admin/communities/:communityId` có thông tin cộng đồng và chủ sở hữu. |
| Bài viết | `/admin/posts` | Tìm nội dung, lọc trạng thái và cộng đồng. Trang `/admin/posts/:postId` hiển thị thông tin bài, tác giả, nội dung và tệp đính kèm. |
| Danh mục | `/admin/categories` | Bảng tên và slug. Tạo và sửa bằng biểu mẫu trong hộp thoại. Xóa có bước xác nhận. |
| Điểm uy tín | `/admin/reputation` | Biểu mẫu cấu hình ngưỡng Người đóng góp, Uy tín và Uy tín cao, có thông báo lỗi nhập liệu và phản hồi sau khi lưu. |
| Báo cáo | `/admin/reports` | Lọc loại đối tượng, trạng thái và cộng đồng. Trang `/admin/reports/:type/:reportId` hiển thị nội dung và các hành động xử lý báo cáo. |

Tuyến đường và giới hạn truy cập được khai báo trong [adminRoutes.jsx](src/routes/adminRoutes.jsx) và [AdminLayout](src/layouts/AdminLayout.jsx). Bố cục quản trị xuất hiện khi phiên đăng nhập có vai trò ADMIN.

## Thành phần và trạng thái dùng chung

| Thành phần | Quy tắc |
| --- | --- |
| Tiêu đề trang | Đặt tên màn hình và mô tả ngắn. Nút làm mới hoặc hành động cấp trang nằm cạnh tiêu đề. |
| Tìm kiếm và bộ lọc | Đặt trước bảng. Các trang dùng `useAdminQuery` lưu bộ lọc và trang hiện tại trong URL để có thể mở lại đúng danh sách. |
| Bảng dữ liệu | Header cao 44 px trên desktop. Canh số và thời gian nhất quán theo cột. Vùng bảng có thể nhận tiêu điểm bàn phím khi cần cuộn. Mật độ gọn giảm đệm các hàng. Trên mobile, các nút thao tác nằm cuối mỗi bản ghi. |
| Trang chi tiết | Mở trong vùng nội dung quản trị, hỗ trợ mở trực tiếp theo URL. Liên kết quay lại giữ bộ lọc và số trang của danh sách. |
| Hộp thoại xác nhận | Nêu rõ đối tượng và hành động sắp thực hiện. Hành động như xóa hoặc khóa được đánh dấu nguy hiểm. Trạng thái đang xử lý phản ánh tiến độ gửi yêu cầu. |
| Đang tải, trống và lỗi | Dùng skeleton khi đang tải. Trạng thái trống giải thích kết quả và cung cấp đặt lại bộ lọc ở màn hình có hỗ trợ. Trạng thái lỗi có thao tác thử lại. |

Mã dùng chung nằm trong [AdminUI.jsx](src/components/admin/AdminUI.jsx), [useAdminQuery](src/hooks/useAdminQuery.ts), [useAdminResource](src/hooks/useAdminResource.ts) và [Modal](src/components/ui/Modal.tsx).
