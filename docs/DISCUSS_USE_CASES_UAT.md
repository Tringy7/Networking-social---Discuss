# Danh mục Use Case và 12 luồng UAT — DISCUSS

**Dự án:** DISCUSS — mạng xã hội thảo luận theo cộng đồng chủ đề  
**Phạm vi:** chức năng được rà soát từ mã nguồn và tài liệu repository  
**Tổng số:** 58 use case chức năng, gom thành 12 luồng UAT

## Quy ước đếm

- Mã `UC01–UC58` là mã truy vết đề xuất cho tài liệu nghiệm thu, không phải mã định danh đã có sẵn trong ứng dụng.
- Use case mô tả mục tiêu nghiệp vụ của người dùng hoặc quản trị viên. Endpoint, bước xử lý nội bộ và chi tiết kỹ thuật không được đếm thành use case riêng.
- Feed cá nhân hóa theo sở thích chưa triển khai nên không tính. Feed/trending hiện có được bao gồm trong nhóm use case xem feed.
- Một luồng UAT có thể bao phủ nhiều use case. Luồng chỉ đạt khi tất cả điều kiện nghiệm thu đã chốt trong luồng đó đạt.

## 12 luồng UAT và mã use case

| # | Luồng và điều kiện đạt | Use case tham chiếu | Bằng chứng gợi ý |
|---:|---|---|---|
| 1 | Đăng ký, xác minh email/OTP, đăng nhập local/Google, đăng xuất và khôi phục/refresh phiên. Xác nhận route được bảo vệ đúng theo trạng thái đăng nhập và vai trò. | AUTH/SESSION — UC01–UC08 | Checklist, account test ID, trạng thái phiên và log kết quả |
| 2 | Xem/cập nhật hồ sơ cá nhân, avatar/ảnh bìa và thiết lập quyền riêng tư; xác nhận người dùng chỉ sửa được hồ sơ của mình và thông tin công khai được lọc theo quyền. | ACCOUNT/MEDIA — UC09–UC12 | Kết quả UI/API đã làm sạch thông tin, thiết lập trước/sau |
| 3 | Khám phá/tìm và xem cộng đồng; tạo/cập nhật cộng đồng công khai, tham gia/rời cộng đồng; xác nhận owner và trạng thái thành viên chính xác. | COMMUNITY — UC13–UC17 | Community test ID, kết quả UI/API và membership trước/sau |
| 4 | Gửi yêu cầu vào cộng đồng riêng tư; owner/moderator duyệt hoặc từ chối; quản lý thành viên/vai trò và rời cộng đồng theo quyền. | COMMUNITY/MODERATION — UC18–UC21 | Tài khoản requester/moderator, trạng thái request/member trước/sau |
| 5 | Xem feed/chi tiết bài, tạo/sửa/xóa mềm/khôi phục bài, xử lý media, ghim/bỏ ghim, lưu/bỏ lưu và vote bài; quyền truy cập đúng. | POST/MEDIA/VOTE — UC22–UC29 | Post/media test ID, trạng thái trước/sau, kết quả API/UI |
| 6 | Tải bình luận, tạo bình luận/trả lời, sửa/xóa; vote bài và bình luận; dữ liệu hợp lệ, quyền thao tác và cập nhật reputation đúng quy tắc. | COMMENT/VOTE/REPUTATION — UC30–UC34 | Comment/post test ID, giá trị vote/reputation trước/sau |
| 7 | Tìm kiếm người dùng, bài viết và cộng đồng; xác nhận kết quả/phân trang phù hợp và không làm lộ nội dung bị giới hạn bởi quyền riêng tư. | SEARCH — UC35 | Query test, role sử dụng và kết quả đã ẩn danh |
| 8 | Theo dõi/bỏ theo dõi, xem hồ sơ công khai và trạng thái theo dõi; xác nhận thiết lập riêng tư và chặn người dùng được áp dụng đúng. | ACCOUNT/SOCIAL — UC36–UC38 | Hai account test ID, trạng thái follow/block và kết quả hồ sơ |
| 9 | Mở hội thoại 1–1/xử lý yêu cầu chat; gửi/nhận tin nhắn và attachment realtime, xem lịch sử/đã đọc, reaction, chặn, thu hồi tin và cài đặt riêng tư. | CHAT — UC39–UC44 | Conversation/message test ID, trạng thái request/read/reaction/block |
| 10 | Nhận thông báo qua luồng sự kiện, xem danh sách/bộ đếm, đánh dấu đã đọc/xóa; cập nhật preference thông báo cộng đồng và preference cá nhân được hỗ trợ. | NOTIFICATION — UC45–UC48 | Event/notification test ID, unread count và preference trước/sau |
| 11 | Báo cáo bài viết, bình luận, cộng đồng hoặc tin nhắn; người có thẩm quyền xem xét, xử lý và lưu trạng thái/quyết định báo cáo. | REPORT/MODERATION — UC49–UC52 | Report test ID, actor role, decision và trạng thái sau xử lý |
| 12 | Quản trị người dùng, cộng đồng, bài viết, danh mục, reputation, báo cáo và nhật ký hoạt động; xác nhận thao tác chỉ dành cho admin. | ADMIN/AUDIT_LOG — UC53–UC58 | Admin/non-admin cases, entity test ID và audit entry |

## Danh sách use case

### AUTH và phiên — UC01–UC12

| Mã | Use case |
|---|---|
| UC01 | Đăng ký tài khoản bằng email và mật khẩu |
| UC02 | Xác minh email bằng OTP |
| UC03 | Đăng nhập bằng tài khoản local hoặc Google |
| UC04 | Đăng xuất và kết thúc phiên hiện tại |
| UC05 | Khôi phục phiên đăng nhập và làm mới token |
| UC06 | Yêu cầu khôi phục mật khẩu |
| UC07 | Xác minh OTP khôi phục và đặt lại mật khẩu |
| UC08 | Xác minh OTP để đổi mật khẩu khi đã đăng nhập |
| UC09 | Đổi mật khẩu và thu hồi các phiên theo quy tắc |
| UC10 | Xem các phiên đăng nhập |
| UC11 | Thu hồi một phiên đăng nhập |
| UC12 | Liên kết hoặc hủy liên kết tài khoản Google theo điều kiện bảo mật |

### Hồ sơ và quyền riêng tư — UC13–UC16

| Mã | Use case |
|---|---|
| UC13 | Xem hồ sơ cá nhân |
| UC14 | Xem hồ sơ công khai theo quyền riêng tư |
| UC15 | Cập nhật thông tin hồ sơ |
| UC16 | Cập nhật ảnh đại diện, ảnh bìa và thiết lập quyền riêng tư |

### Cộng đồng — UC17–UC25

| Mã | Use case |
|---|---|
| UC17 | Khám phá/tìm kiếm cộng đồng |
| UC18 | Xem chi tiết cộng đồng |
| UC19 | Tạo cộng đồng và trở thành owner |
| UC20 | Cập nhật thông tin cộng đồng |
| UC21 | Tham gia cộng đồng công khai |
| UC22 | Rời cộng đồng |
| UC23 | Gửi yêu cầu tham gia cộng đồng riêng tư |
| UC24 | Owner/moderator duyệt hoặc từ chối yêu cầu |
| UC25 | Quản lý thành viên và vai trò cộng đồng |

### Bài viết, feed và media — UC26–UC33

| Mã | Use case |
|---|---|
| UC26 | Xem feed và phân trang nội dung |
| UC27 | Xem chi tiết bài viết |
| UC28 | Tạo bài viết và đính kèm media |
| UC29 | Chỉnh sửa bài viết của mình |
| UC30 | Xóa mềm bài viết |
| UC31 | Khôi phục bài viết đã xóa khi được phép |
| UC32 | Ghim/bỏ ghim bài viết khi được phép |
| UC33 | Lưu/bỏ lưu bài viết |

### Bình luận và vote — UC34–UC39

| Mã | Use case |
|---|---|
| UC34 | Vote/đổi/gỡ vote bài viết |
| UC35 | Xem danh sách bình luận |
| UC36 | Tạo bình luận hoặc trả lời bình luận |
| UC37 | Chỉnh sửa bình luận của mình |
| UC38 | Xóa bình luận của mình |
| UC39 | Vote/đổi/gỡ vote bình luận và cập nhật reputation liên quan |

### Tìm kiếm — UC40

| Mã | Use case |
|---|---|
| UC40 | Tìm kiếm người dùng, bài viết và cộng đồng theo quyền truy cập |

### Theo dõi và chặn người dùng — UC41–UC43

| Mã | Use case |
|---|---|
| UC41 | Theo dõi người dùng |
| UC42 | Bỏ theo dõi người dùng và xem trạng thái theo dõi |
| UC43 | Chặn/bỏ chặn người dùng và áp dụng quyền riêng tư liên quan |

### Chat — UC44–UC50

| Mã | Use case |
|---|---|
| UC44 | Mở hội thoại 1–1 và gửi/xử lý yêu cầu chat |
| UC45 | Gửi và nhận tin nhắn realtime |
| UC46 | Gửi và tải attachment trong hội thoại |
| UC47 | Xem lịch sử hội thoại |
| UC48 | Đánh dấu tin nhắn đã đọc |
| UC49 | Thêm/gỡ reaction và thu hồi tin nhắn |
| UC50 | Chặn người dùng và quản lý quyền riêng tư chat |

### Thông báo — UC51–UC54

| Mã | Use case |
|---|---|
| UC51 | Nhận thông báo phát sinh từ sự kiện hệ thống |
| UC52 | Xem danh sách thông báo và số chưa đọc |
| UC53 | Đánh dấu thông báo đã đọc hoặc xóa thông báo |
| UC54 | Xem/cập nhật preference thông báo cá nhân hoặc theo cộng đồng |

### Báo cáo và kiểm duyệt — UC55–UC58

| Mã | Use case |
|---|---|
| UC55 | Báo cáo bài viết hoặc bình luận |
| UC56 | Báo cáo cộng đồng hoặc tin nhắn |
| UC57 | Người có thẩm quyền xem xét và xử lý báo cáo |
| UC58 | Xem trạng thái/quyết định xử lý báo cáo |

### Quản trị và audit

| Mã | Use case |
|---|---|
Các chức năng quản trị được kiểm tra trong các luồng tương ứng: quản lý user ở luồng 12; quản lý/kiểm duyệt community ở luồng 4 và 12; post ở luồng 5 và 12; category, reputation, báo cáo và audit log ở luồng 12. Đây là phạm vi vai trò admin của các use case trên, không cộng lại thành UC trùng lặp.

## Cách ghi kết quả UAT

Mỗi lần chạy ghi: commit/build, môi trường, ngày giờ, role và account test ID, điều kiện trước, kết quả mong đợi/thực tế, pass/fail, mã người kiểm thử ẩn danh và liên kết minh chứng. Chỉ dùng dữ liệu thử nghiệm/seed; làm sạch thông tin cá nhân khỏi ảnh chụp và log.
