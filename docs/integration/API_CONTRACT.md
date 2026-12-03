# Hợp đồng HTTP giữa frontend và backend

## Transport và xác thực

apiClient dùng fetch với VITE_API_URL, mặc định http://localhost:8080, credentials include. JSON có Content-Type application/json; FormData để browser tự đặt boundary. JWT được backend đọc từ cookie access_token, có fallback Authorization Bearer. Cờ discuss_auth_session không phải token.

Khi 401 có code được coi là hết hạn, client có phiên và endpoint không thuộc danh sách loại trừ, các request chờ refresh dùng chung rồi thử lại một lần. Logout chờ refresh đang chạy; epoch ngăn phản hồi từ phiên cũ áp vào phiên mới. Không mô tả mọi lỗi 401 đều chắc chắn refresh thành công.

## Endpoint tiêu biểu

| Method và đường dẫn | Request | Response | Quyền và lỗi cần xét | UI |
| --- | --- | --- | --- | --- |
| POST /auth/login | username, password | AuthResponseDTO và cookie | Sai thông tin/tình trạng tài khoản | LoginPage |
| GET /users/me | Không body | UserInfoResponseDTO | Phiên hợp lệ | Khôi phục phiên/settings |
| GET /users/by-username/{username} | Path username | PublicUserProfileResponseDTO | Lọc privacy tại service; xem chính sách route security hiện hành | UserProfilePage |
| PATCH /users/me/profile | displayName, bio, location, dateOfBirth, gender và cờ privacy | UserInfoResponseDTO | Người hiện tại; tên ≤50, bio ≤500, vị trí ≤100, ngày sinh quá khứ | EditProfilePage |
| PATCH /users/me/settings/privacy | showDateOfBirth, showLocation | PrivacySettings | Người hiện tại | PrivacySettingsPage |
| PUT /users/me/avatar | multipart file | UserInfoResponseDTO | Phiên và tệp hợp lệ | Hồ sơ |
| POST /communities/{name}/members | Path name | message, currentUserRole, joinRequestPending | Trạng thái/visibility cộng đồng | CommunityDetailPage |
| POST /posts | communityName, title, type, content, media | PostResponseDTO | Membership; TEXT; title ≤300, content ≤50000, media ≤20; không rỗng cả nội dung/media | CreatePostPage |
| GET /posts | page,size,tab,q | PageResponseDTO<PostResponseDTO> | Áp visibility trong query; hiện lấy currentUser | HomePage/SearchResultsPage |
| POST /comments | postId,parentId,content | CommentResponseDTO | Bài khả dụng, quyền comment; content ≤10000 | CommentSection |
| PUT /posts/{id}/vote | voteType: UP hoặc DOWN | PostResponseDTO | Quyền đọc bài; DELETE bỏ vote | VoteControl |
| POST /reports | targetType,targetId,reason,description | ReportResponseDTO | Mục tiêu hợp lệ; chống trùng; OTHER cần mô tả; ≤2000 | Form report |
| GET /notifications | pageable, unreadOnly, exclude | PageResponseDTO<NotificationResponseDTO> | Chỉ người nhận hiện tại | Panel/danh sách |
| GET /notifications/unread-count | exclude tùy chọn | unreadCount,totalCount,latestId,lastReadAt | Phiên hiện tại | Badge và đồng bộ |
| POST /chat/requests | username,text,clientId | ChatThreadResponseDTO | Không tự nhắn, không chặn, privacy cho phép | Mở chat |
| GET /chat/{id}/messages | before (ID tin mốc) | List<ChatMessageResponseDTO> | Thành viên hội thoại | Lịch sử chat |
| POST /chat/{id}/messages | multipart: text,clientId,replyToId,files | ChatMessageResponseDTO | Thành viên, trạng thái accepted, chặn/rate limit/tệp | Chat có tệp |
| GET /admin/activity-logs | actorUserId,action,targetType,page,size | PageResponseDTO<AdminActivityLogResponseDTO> | ADMIN | Nhật ký |
| GET/PUT /admin/reputation/thresholds | PUT: contributor,trusted,highlyTrusted | ReputationThresholdsDTO | ADMIN, ngưỡng được service kiểm tra | Cấu hình uy tín |

Đây là các operation quan trọng, không phải bản sao đầy đủ mọi controller. API tạo/sửa bài và bình luận có overload multipart; tên part và kiểu JSON phải theo chữ ký controller, không dùng cùng body JSON cho mọi upload.

## Hình dạng phản hồi và lỗi

PageResponseDTO có content,page,size,totalElements,totalPages,first,last,empty; chỉ số trang bắt đầu từ 0. Không mặc định mọi endpoint trả page: danh sách bình luận/lịch sử chat trả list. Nhiều endpoint trả DTO trực tiếp; admin stats có wrapper data; một số mutation trả body rỗng. apiClient đọc text trước khi parse, cho phép body rỗng.

ApiError ở frontend có code,status,message,errors. Request mạng lỗi dùng NETWORK_ERROR và status 0. HTTP 400 thường là dữ liệu không hợp lệ; 401 liên quan xác thực; 403 quyền; 404 mục tiêu; 409 xung đột; 413 dung lượng. Chi tiết code thuộc exception của từng miền; không hứa mọi service dùng cùng status cho cùng tình huống. Response nghiệp vụ và lỗi security có handler khác nhau.

Khi thêm API, đối chiếu mapping cấp class/method, @Valid/constraint, quyền trong security và service, kiểu ResponseEntity, rồi cập nhật frontend mapper. Không dùng tên entity như hợp đồng tự động. Xem [module backend](../backend/README.md) và [realtime](REALTIME_COMMUNICATION.md).

## Chi tiết dễ nhầm khi tích hợp

POST/PATCH bài multipart dùng part `post` là JSON DTO và `files` là danh sách tệp. Query tìm bài là `q`, không phải `search`; tab chỉ nhận for-you/latest/popular/trending, size từ 1 đến 100, q tối đa 200 ký tự. Lịch sử chat dùng query `before` (ID), không phải tên tham số nội bộ beforeMessageId. Gửi chat multipart trả 201; tải attachment redirect 302 với Cache-Control private, no-store.

Login DTO nhận username 3–30 ký tự, chỉ chữ Latin, số và dấu gạch dưới; password ít nhất 8 ký tự. Dù tên biến frontend có emailOrUsername, hợp đồng này không xác nhận đăng nhập bằng email. Ngưỡng reputation là số nguyên dương không quá 2147483647, tăng nghiêm ngặt contributor < trusted < highlyTrusted.
