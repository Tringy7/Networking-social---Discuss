# Thiết kế giao diện Discuss

Discuss là mạng xã hội thảo luận theo cộng đồng. Giao diện dùng nền trung tính, đường phân cách mảnh và màu nhấn mặc định là cam để làm nổi bật hành động chính. Bài viết và thảo luận nằm ở cột nội dung. Thông tin như nội quy, thống kê và hồ sơ tác giả xuất hiện ở vùng phù hợp với từng màn hình.

## Áp dụng shadcn/ui trong giao diện người dùng

- [Sidebar 01](https://ui.shadcn.com/blocks/sidebar) cung cấp mẫu điều hướng phân nhóm cho layout người dùng.
- [Card](https://ui.shadcn.com/docs/components/card) được tích hợp qua [Card.tsx](../../frontend/src/components/ui/Card.tsx) và dùng token Discuss cho viền, nền và bo góc của trang Tạo bài viết.

## Giao diện quản trị

Admin dùng nền trắng và xám trung tính ở chủ đề sáng, nền than và chữ trắng ở chủ đề tối. Kiểu chữ sans-serif dành cho nội dung. Số liệu dùng JetBrains Mono để dễ đối chiếu. Viền mảnh và bo góc nhỏ thống nhất giữa thẻ, bảng và bộ lọc. Màu cảnh báo dành cho trạng thái hoặc thao tác nguy hiểm.

| Vùng | Cách triển khai | Tham chiếu |
| --- | --- | --- |
| Khung quản trị | Sidebar thu về biểu tượng, điều hướng mở theo nhóm, tài khoản ở cuối thanh bên. Header nằm trong vùng nội dung và chứa nút thu gọn, breadcrumb, nút về cộng đồng và công tắc chủ đề. Trên màn hình dưới 768 px, sidebar mở thành ngăn trượt. | [Sidebar-07](https://ui.shadcn.com/blocks/sidebar#sidebar-07) |
| Tổng quan | Bốn thẻ thống kê nằm trên hàng đợi kiểm duyệt và danh sách tài khoản bị khóa, cộng đồng bị cấm. Số báo cáo dẫn đến danh sách lọc theo loại và trạng thái. Dữ liệu đến từ API thống kê và báo cáo hiện có. | [Dashboard](https://ui.shadcn.com/examples/dashboard) |
| Quản lý dữ liệu | Thanh tìm kiếm và bộ lọc nằm trên bảng, phân trang ở dưới. Các cột, điều kiện lọc và hành động theo dòng lấy từ từng trang quản lý. Khung bảng cuộn ngang trên màn hình hẹp để giữ cấu trúc cột. | [Tasks](https://ui.shadcn.com/examples/tasks), [Data Table](https://ui.shadcn.com/docs/components/data-table) |
| Thành phần | Sidebar, Collapsible, Sheet, Dropdown Menu và Table dùng các thành phần shadcn đã có trong dự án. Preset hiện dùng là Base UI Lyra Neutral. | [shadcn Create](https://ui.shadcn.com/create) |

[Linear](https://linear.app/), [Vercel](https://vercel.com/) và [Supabase](https://supabase.com/) là tham chiếu cho mật độ điều hướng, hệ thị giác đen trắng và cách đặt điều khiển cạnh vùng dữ liệu. Các trang chi tiết và cấu hình điểm uy tín dùng chung lề, phân cấp tiêu đề và trạng thái tải, lỗi, trống của khu vực quản trị.

## Không gian người dùng

- Trang chủ dùng ba cột trên màn hình rộng. Sidebar chứa hồ sơ, điểm uy tín, cộng đồng đã tham gia và điều hướng cá nhân. Bảng tin có banner minh họa, lối vào trình soạn bài và thanh sắp xếp. Cột phải gom bài được quan tâm, gợi ý cộng đồng và thao tác tạo cộng đồng.
- Từ 1280 px, header hiện liên kết nhanh Trang chủ, Khám phá, Cộng đồng và Thông báo theo trạng thái đăng nhập. Dưới 1024 px, thanh điều hướng dưới đảm nhiệm các lối vào chính. Từ 1100 px trở xuống, cột gợi ý xuất hiện dưới bảng tin.
- Nền lavender, thẻ sáng viền mảnh và vùng chọn tím được giới hạn trong giao diện người dùng. Chế độ tối dùng nền tím than. Banner được lưu dạng WebP tại [discuss-welcome.webp](../../frontend/public/discuss-welcome.webp).

## Thư viện cá nhân

Các trang Báo cáo, Hồ sơ, Đã lưu và Thông báo có cột tổng quan cạnh nội dung chính khi đủ chiều rộng. Cột phụ chuyển xuống dưới trên màn hình hẹp. Báo cáo đếm theo loại đang chọn và từng trạng thái từ API, độc lập với trang danh sách hiện tại. Số bài đã lưu và thông báo đang hiển thị được ghi theo phạm vi đã tải.

- Tab **Đã lưu** dùng thẻ bài viết như bảng tin và nhóm theo ngày lưu thực tế. Tìm kiếm theo tiêu đề hoặc nội dung được gửi qua tham số `q` của `GET /posts/saved`, giữ phân trang và thứ tự lưu mới nhất.
- Tab **Báo cáo của tôi** dùng thanh lọc, danh sách và trạng thái trống cùng kiểu với thư viện. Các đường dẫn /saved và /reports/mine tiếp tục hiển thị cùng nội dung.

## Lề và bề mặt giao diện người dùng

- Khung chính quản lý lề ngoài và khoảng trống cuối trang. Sidebar và cột nội dung cùng bắt đầu cách header 20 px trên desktop. Trang con dùng khoảng cách giữa các khối nội dung và padding bên trong thẻ.
- Khối tài khoản trong sidebar có hai cột thống kê bằng nhau. Bảng thông báo dùng cùng một lề cho tiêu đề, bộ lọc, danh sách và chân bảng. Trang hồ sơ chia ảnh bìa, danh tính, bài viết và giới thiệu theo các bề mặt rõ ràng.

## Comment Design System

| Thành phần | Quy tắc |
| --- | --- |
| Bề mặt | Nội dung bài viết và bình luận dùng chung một surface theo chủ đề. Bình luận không có thẻ hoặc đổ bóng riêng. |
| Mật độ | Avatar 32 px cho bình luận gốc và 24 px cho phản hồi. Tên người dùng 13 px đậm vừa, nội dung 13–14 px với line-height 1,55, thời gian và nhãn Tác giả 11 px. Icon thao tác 14–16 px. |
| Chuỗi phản hồi | Đường dọc 1 px, thụt 23 px mỗi cấp trên desktop và 15 px trên mobile trong tối đa hai cấp. Nút mở phản hồi giữ trạng thái theo ID bình luận. Nội dung đi sâu hơn tiếp tục trên cùng lề. |
| Ưu tiên | Mở trang với một bình luận gốc hiển thị. Chọn bình luận hợp lệ sớm nhất của tác giả bài viết theo `createdAt` và `id`, hoặc bình luận gốc hợp lệ sớm nhất khi tác giả chưa bình luận. Nhãn Tác giả so sánh ID từ dữ liệu bài viết và bình luận. |
| Mở rộng | Bình luận gốc và phản hồi hiển thị theo từng đợt 10. Sắp xếp bình luận gốc theo mới nhất hoặc cũ nhất. Bản nháp giữ nguyên khi đóng chuỗi. Sau khi gửi phản hồi, nhánh tương ứng tự mở. |
| Nhập và thao tác | Ô nhập một dòng cao ban đầu, tự co giãn đến 144 px, hỗ trợ ảnh và video theo giới hạn hiện tại. Reply và sửa hiển thị tại chỗ. DropdownMenu chứa sửa, xóa và báo cáo. Bộ vote giữ cả upvote và downvote. |

`GET /posts/{postId}/comments` hiện trả một mảng đầy đủ theo thứ tự thời gian. Việc chia đợt ở frontend giới hạn số phần tử render. Để giảm dữ liệu truyền, phương án backend tối thiểu là trả một bình luận ưu tiên theo `postId`, `authorId`, `parentId IS NULL` và `status = VISIBLE`, sắp xếp theo `createdAt ASC, id ASC` rồi lấy một dòng. Khi chưa có ứng viên của tác giả, truy vấn lại với cùng điều kiện hiển thị và bỏ lọc theo tác giả. Danh sách mở rộng cần truy vấn bình luận gốc và phản hồi trực tiếp theo cursor của `createdAt, id`, dùng lại kiểm tra quyền đọc bài viết hiện có.

## Bố cục ứng dụng

| Khu vực | Cách tổ chức | Mã nguồn |
| --- | --- | --- |
| Giao diện người dùng | Thanh đầu trang, điều hướng bên trái trên desktop và thanh điều hướng mobile. Màn hình con hiển thị trong vùng nội dung chính. | [AppLayout](../../frontend/src/layouts/AppLayout.tsx), [MobileNavigation](../../frontend/src/components/layout/MobileNavigation.tsx) |
| Xác thực | Trên desktop, phần minh họa cộng đồng và phần biểu mẫu nằm cạnh nhau. Phần biểu mẫu dùng chung bố cục cho đăng nhập, đăng ký, xác minh email và khôi phục mật khẩu. | [AuthLayout](../../frontend/src/layouts/AuthLayout.tsx), [auth.css](../../frontend/src/auth.css) |
| Cài đặt | Điều hướng theo nhóm cài đặt. Các tùy chọn được trình bày thành từng hàng với nhãn, mô tả và điều khiển tương ứng. | [SettingsLayout](../../frontend/src/layouts/SettingsLayout.tsx), [các trang cài đặt](../../frontend/src/pages/settings) |
| Quản trị | Bố cục riêng cho tổng quan, danh sách quản lý và xử lý báo cáo. Các trang dùng bảng, bộ lọc, nhãn trạng thái và hành động theo từng bản ghi. | [Thiết kế khu vực quản trị](../../frontend/ADMIN_UI.md), [AdminLayout](../../frontend/src/layouts/AdminLayout.jsx), [admin.css](../../frontend/src/layouts/admin.css) |

### Thích ứng theo kích thước màn hình

- Thanh đầu trang cao 64 px và chia thành ba vùng cho logo, tìm kiếm và thao tác tài khoản. Sidebar người dùng áp dụng bố cục inset, rộng 256 px khi mở và 72 px khi thu gọn. Các nhóm liên kết có đường phân cách và mục Cài đặt nằm ở chân sidebar. Cột thông tin rộng từ 264 đến 300 px, cách nội dung chính từ 16 đến 24 px. Từ 1600 px, cột thông tin rộng 320 px. Khung nội dung căn giữa giới hạn 1164 px. Khám phá, Cộng đồng của tôi và Tìm kiếm dùng giới hạn 1320 px.
- Ở 1100 px trở xuống, bảng tin, hồ sơ và cộng đồng dùng khung đọc một cột rộng tối đa 820 px. Phần thông tin phụ nằm dưới nội dung chính. Dưới 1024 px, thanh điều hướng dưới thay sidebar và vùng nội dung chừa chỗ theo vùng an toàn của thiết bị. Dưới 640 px, nút mở tìm kiếm đưa tiêu điểm vào ô nhập trong bảng tìm kiếm. Ở 767 px trở xuống, các hàng cài đặt và tiêu đề hồ sơ được bố trí lại cho màn hình nhỏ.
- Danh sách cộng đồng dùng container query. Lưới chuyển từ một cột sang hai, ba hoặc bốn cột khi vùng chứa đạt 640, 1000 hoặc 1360 px.

## Thiết kế theo màn hình

| Màn hình | Cấu trúc và tương tác hiện có |
| --- | --- |
| Trang chủ | Feed dùng các thẻ bài viết theo chiều dọc. Mỗi thẻ có thông tin cộng đồng và tác giả, tiêu đề, phần xem trước và các thao tác tương tác. |
| Khám phá và Cộng đồng của tôi | Dùng bố cục danh sách cộng đồng với avatar, tên và thông tin ngắn. Phần khám phá có lọc theo danh mục và sắp xếp. |
| Chi tiết cộng đồng | Ảnh bìa và avatar định danh cộng đồng. Hành động thành viên nằm gần tiêu đề. Giới thiệu, nội quy và người điều hành nằm ở cột phụ khi đủ chỗ. Cộng đồng và hồ sơ dùng cùng khung ảnh bìa, tối đa 168 px trên desktop và 112 px ở 767 px trở xuống. |
| Hồ sơ cá nhân | Ảnh bìa, avatar, tên hiển thị và tên người dùng tạo thành phần đầu trang. Bên dưới là các tab **Bài viết** và **Giới thiệu**. Chủ hồ sơ có thêm **Đã lưu** và **Báo cáo của tôi**. Tiểu sử đọc được theo nhiều dòng. Điểm và hạng uy tín nằm chung trong một nhóm. Các trường như ngày tham gia, giới tính, địa điểm và ngày sinh hiện theo dữ liệu có sẵn. Email chỉ hiện cho chủ hồ sơ. Khách xem thấy địa điểm và ngày sinh theo quyền riêng tư. |
| Bài viết và bình luận | Trang chi tiết dùng cùng khung đọc với bảng tin. Thẻ bài viết lần lượt hiển thị nguồn bài, tiêu đề, nội dung và nhóm thao tác. Bình luận dùng đường kẻ ở hai mức lồng đầu tiên. Ảnh đơn và ảnh Markdown trên bảng tin có giới hạn 420 px hoặc 54% chiều cao viewport nhỏ, lấy giá trị thấp hơn. Lưới xem trước hiển thị tối đa bốn ảnh và số ảnh còn lại. Lightbox mở toàn bộ ảnh, hỗ trợ phím mũi tên, Escape và thông báo trạng thái tải. |
| Tạo bài viết | Trang tạo bài dùng Card với tiêu đề và nội dung tách bằng đường kẻ. Bộ chọn cộng đồng, tiêu đề, trình soạn Markdown và tệp đính kèm xếp dọc. Hủy và Đăng bài nằm cuối biểu mẫu. |
| Thông báo | Thanh đầu trang có chỉ báo thông báo, bảng thông báo nhanh và đường dẫn đến trang danh sách. Trạng thái đã đọc và chưa đọc được phân biệt trong danh sách. |
| Giao diện và hồ sơ trong Cài đặt | Tùy chọn giao diện gồm chủ đề, màu nhấn, cỡ chữ, mật độ và chuyển động. Trang chỉnh sửa hồ sơ cung cấp các trường thông tin cá nhân và luồng cập nhật ảnh. |

## Design tokens

CSS custom properties trong [index.css](../../frontend/src/index.css) định nghĩa màu, kiểu chữ, khoảng cách, bo góc và thời lượng chuyển động. [social.css](../../frontend/src/social.css) dùng các biến này cho bố cục và các mẫu giao diện chung.

| Nhóm | Token chính | Giá trị và cách dùng |
| --- | --- | --- |
| Nền và viền | `--bg-main`, `--bg-surface`, `--bg-elevated`, `--bg-hover`, `--border-color` | Nền chính là `#FFFFFF` ở chế độ sáng và `#151719` ở chế độ tối. Token bề mặt và hover phân cấp vùng nội dung, lớp nổi và trạng thái rê chuột. |
| Văn bản | `--text-primary`, `--text-secondary`, `--text-muted` | Lần lượt dùng cho nội dung chính, nội dung phụ và siêu dữ liệu. |
| Màu nhấn | `--action-bg`, `--action-hover`, `--action-ink`, `--color-orange-ink`, `--color-orange-soft` | Preset mặc định dùng `#F97316` làm màu chính. Nút nền màu chọn chữ sáng hoặc tối theo độ tương phản. Chữ màu nhấn trong chế độ tối pha 40% trắng để đọc rõ trên nền tối. Vùng quản trị dùng preset Lyra Neutral. |
| Trạng thái | `--color-success`, `--color-warning`, `--color-danger`, `--color-info` | Dùng cho trạng thái thành công, cảnh báo, lỗi hoặc hành động nguy hiểm và thông tin. |
| Kiểu chữ | `--font-family-ui`, `--font-size-caption`, `--font-size-body`, `--font-size-lead`, `--font-size-title` | Nunito Sans với font hệ thống dự phòng. Các cỡ chữ tương ứng là 0.8125, 0.9375, 1.125 và 1.5 rem. |
| Khoảng cách | `--space-1` đến `--space-16` | Các mốc có khai báo trải từ 0.25 đến 4 rem. Bố cục nhiều cột dùng thêm `--layout-gap` và `--layout-gutter`. |
| Bo góc | `--radius-sm`, `--radius-control`, `--radius-card`, `--radius-panel`, `--radius-full` | Bốn mốc đầu lần lượt là 0.5 rem, 0.625 rem, 0.75 rem và 1 rem. `--radius-full` dùng 9999 px cho dạng viên thuốc hoặc hình tròn. |
| Độ nổi | `--surface-shadow` | Dùng cho hộp thoại và bảng nổi như menu tài khoản. Bảng tin dùng đường phân cách giữa các bài. |
| Chuyển động | `--duration-fast`, `--duration-normal`, `--ease-spring` | Hai thời lượng CSS là 120 ms và 180 ms. Một số tương tác như chỉ báo tab dùng thêm Framer Motion. |

[useSettingsStore](../../frontend/src/store/useSettingsStore.ts) áp dụng lớp giao diện lên phần tử gốc và cập nhật biến CSS của màu nhấn. Chế độ **Hệ thống** lấy chủ đề theo `prefers-color-scheme`. CSS và các thành phần có chuyển động dùng `prefers-reduced-motion` hoặc tùy chọn giảm chuyển động của Discuss.

## Thành phần dùng chung

| Nhu cầu | Thành phần |
| --- | --- |
| Hành động chính, phụ hoặc nguy hiểm | [Button](../../frontend/src/components/ui/Button.tsx) có các biến thể `primary`, `secondary`, `outline`, `ghost`, `danger`, ba kích thước và trạng thái đang xử lý. |
| Biểu mẫu | [Input](../../frontend/src/components/ui/Input.tsx) gắn nhãn và liên kết thông báo lỗi hoặc hướng dẫn với trường nhập. Điều khiển tiêu chuẩn cao từ 40 px. |
| Hộp thoại và xác nhận | [Modal](../../frontend/src/components/ui/Modal.tsx) và [ConfirmDialog](../../frontend/src/components/ui/ConfirmDialog.tsx) gắn tiêu đề và mô tả với hộp thoại, giữ tiêu điểm bàn phím trong hộp thoại và trả về điều khiển mở khi đóng. |
| Phản hồi ngắn | [ToastContainer](../../frontend/src/components/ui/ToastContainer.tsx) dùng cho thông báo kết quả thao tác. |
| Chuyển mục trong cùng màn hình | [EditorialTabs](../../frontend/src/components/ui/EditorialTabs.tsx) hiển thị mục đang chọn bằng đường chỉ báo và `aria-pressed`. |
| Nhận diện hồ sơ và cộng đồng | [Avatar](../../frontend/src/components/ui/Avatar.tsx), [EntityBanner](../../frontend/src/components/ui/EntityBanner.tsx), [EntityImageActions](../../frontend/src/components/ui/EntityImageActions.tsx) và [Badge](../../frontend/src/components/ui/Badge.tsx). |
| Nội dung bài viết | [PostCardView](../../frontend/src/components/post/PostCardView.tsx), [PostBody](../../frontend/src/components/post/PostBody.tsx), [PostMarkdown](../../frontend/src/components/post/PostMarkdown.tsx) và [ImageLightbox](../../frontend/src/components/post/ImageLightbox.tsx). |

## Khi thêm hoặc chỉnh sửa giao diện

1. Chọn bố cục phù hợp với luồng người dùng, xác thực, cài đặt hoặc quản trị. Cấu hình tuyến đường nằm trong [routes](../../frontend/src/routes).
2. Dùng thành phần chung cho nút, trường nhập, hộp thoại và tab. Dùng token theo vai trò giao diện để màn hình tự thích ứng với chủ đề và màu nhấn đã chọn.
3. Đặt kiểu dùng xuyên trang trong `social.css`. Đặt kiểu riêng gần tính năng, theo các mẫu như [postContent.css](../../frontend/src/components/post/postContent.css) và [searchResults.css](../../frontend/src/pages/search/searchResults.css).
4. Kiểm tra chế độ sáng và tối, màn hình nhỏ, nội dung tiếng Việt dài, thao tác bàn phím và nhãn cho nút chỉ có biểu tượng. Với màn hình lấy dữ liệu, kiểm tra cả trạng thái đang tải, trống và lỗi. Với hồ sơ, xem thử bằng tài khoản chủ hồ sơ và tài khoản khách để kiểm tra các trường riêng tư.
5. Dùng biểu tượng Lucide nhất quán. Ưu tiên 14–16 px cho biểu tượng trong văn bản và 18–20 px trong thanh điều hướng. Biểu tượng trang trí dùng `aria-hidden`. Nút chỉ có biểu tượng cần tên có thể đọc bằng trình đọc màn hình.
6. Dùng thông báo tải trong vùng đang chờ dữ liệu. Trạng thái trống nói rõ nội dung còn thiếu và đặt hành động kế tiếp khi phù hợp. Trạng thái lỗi dùng thông báo tiếng Việt và nút thử lại nếu màn hình có luồng tải lại.

Hướng dẫn chạy frontend có trong [README của frontend](../../frontend/README.md).
