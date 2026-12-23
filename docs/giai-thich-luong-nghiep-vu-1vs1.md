# CẨM NANG TRẢ LỜI 1-VS-1: LUỒNG NGHIỆP VỤ TOÀN BỘ 11 MODULE (DISCUSS)

> **Cách dùng:** Khi giảng viên hỏi 1-vs-1 *"Em giải thích luồng nghiệp vụ của module/chức năng X đi?"*, chỉ cần nói theo đúng **3 ý**: **(1) Luồng đi chính** → **(2) Dữ liệu lưu ở đâu** → **(3) Xử lý bảo mật / trường hợp biên**.

---

## 1. MODULE XÁC THỰC & PHIÊN (`AUTH` — Đăng ký, OTP, Login, Refresh, Session, Google)
- **Luồng đi:** `Client đăng nhập` → `Tạo AuthSession (lưu thông tin thiết bị/trình duyệt) + băm Refresh Token vào MySQL + ký Access Token (JWT gắn sessionId)` → `Trả HttpOnly Cookie (access_token + refresh_token)`.
- **Cơ chế 3 thành phần (`Access Token` – `Refresh Token` – `AuthSession`):**
  1. **`Access Token` (JWT):** Dùng xác thực nhanh từng request, có gắn mã `sessionId` bên trong.
  2. **`Refresh Token`:** Lưu dạng mã băm trong DB để xin cấp lại Access Token khi hết hạn.
  3. **`AuthSession`:** Lưu phiên đăng nhập cùng thông tin thiết bị/trình duyệt. Nhờ có `AuthSession`, **Admin hoặc người dùng có thể thu hồi phiên ngay lập tức khi lộ token mà không phải chờ JWT tự hết hạn**, đồng thời hỗ trợ **kiểm tra và đăng xuất từng thiết bị đang đăng nhập**.
- **Luồng Refresh:** `Kiểm tra AuthSession (còn hiệu lực, chưa bị thu hồi)` → `Kiểm tra Refresh Token (hợp lệ, chưa hết hạn, chưa bị dùng lại)` → Nếu đạt hết thì xoay vòng cấp token mới **gắn tiếp vào đúng `AuthSession` đó**; nếu `AuthSession` đã bị thu hồi (hoặc phát hiện tái sử dụng Refresh Token cũ) thì **hủy phiên hoàn toàn**, buộc người dùng đăng nhập lại để tạo `AuthSession` mới.
- **Cách nói 1vs1:**
  > *"Thưa thầy, khi đăng nhập thành công, hệ thống vận hành theo 3 thành phần: **Access Token**, **Refresh Token** và **AuthSession**. Trong đó `AuthSession` lưu thông tin phiên kèm thiết bị/trình duyệt đang đăng nhập.  
  > Thiết kế này giải quyết 2 bài toán lớn: thứ nhất là nếu lộ token thì Admin hoặc người dùng có thể **thu hồi ngay lập tức mà không cần chờ JWT hết hạn**; thứ hai là người dùng có thể **xem và quản lý các phiên đăng nhập trên nhiều máy khác nhau**.  
  > Khi làm mới phiên (Refresh), hệ thống kiểm tra `AuthSession` trước rồi kiểm tra `Refresh Token`; nếu hợp lệ hết thì cấp token mới gắn lại vào chính `AuthSession` đó. Còn nếu phiên đã bị thu hồi thì mất luôn, bắt buộc đăng nhập lại để tạo một `AuthSession` mới. Ngoài ra, luồng đăng ký có xác minh OTP 6 số lưu trên Redis (TTL 5 phút, khóa sau 5 lần nhập sai)."*

---

## 2. MODULE HỒ SƠ, THEO DÕI & QUYỀN RIÊNG TƯ (`ACCOUNT` / `USER`)
- **Luồng đi:** `User cập nhật hồ sơ/ảnh` → `Kiểm tra chủ sở hữu` → `Resize & upload MinIO` → `Cập nhật DB` → `Sau khi commit mới xóa ảnh cũ`. Khi người khác xem hồ sơ → `Đọc user_privacy_settings` → `Ẩn ngày sinh/địa chỉ nếu chủ tài khoản tắt`.
- **Cách nói 1vs1:**
  > *"Ở module Hồ sơ, mỗi tài khoản gắn 1-1 với bảng `user_profiles` và `user_privacy_settings`. Khi người khác xem hồ sơ công khai, Backend đọc cấu hình riêng tư để tự động lọc ẩn ngày sinh hoặc địa chỉ nếu chủ tài khoản không cho hiển thị.  
  > Còn với chức năng Theo dõi (`user_follows`), khi A follow B thì lưu quan hệ không trùng lặp (chặn tự follow mình) và ghi sự kiện thông báo cho B."*
- **Nếu thầy hỏi vặn:**
  - *Người khác gọi API sửa hồ sơ của em thì sao?* → Mọi API cập nhật đều lấy `currentUser` từ JWT trên server (không tin `userId` từ client gửi lên) hoặc kiểm tra chủ sở hữu, trái quyền trả `403 Forbidden`.

---

## 3. MODULE CỘNG ĐỒNG & THÀNH VIÊN (`COMMUNITY`)
- **Luồng đi:**
  - **Nhóm công khai (`PUBLIC`):** `Bấm Tham gia` → `Kiểm tra không bị BANNED` → `Tạo/tái kích hoạt community_members (ACTIVE, MEMBER)`.
  - **Nhóm riêng tư (`PRIVATE`):** `Bấm Xin vào` → `Tạo community_join_requests (PENDING)` → `Owner/Mod duyệt` → `Đổi request thành APPROVED + kích hoạt community_members (ACTIVE)` → `Đẩy thông báo WebSocket cho người xin vào`.
- **Cách nói 1vs1:**
  > *"Cộng đồng có 2 chế độ là Công khai và Riêng tư, phân quyền 3 cấp `OWNER`, `MODERATOR`, `MEMBER`. Người tạo nhóm mặc định là `OWNER`.  
  > Với nhóm riêng tư, người dùng gửi yêu cầu vào bảng `community_join_requests` ở trạng thái `PENDING`. Chỉ `OWNER` hoặc `MODERATOR` đang hoạt động của nhóm đó mới được xem danh sách và duyệt hoặc từ chối; thành viên thường gọi vào sẽ bị chặn `403`."*
- **Nếu thầy hỏi vặn:**
  - *Owner muốn rời nhóm thì sao?* → Nếu nhóm còn Moderator/Member, hệ thống **tự động chuyển quyền Owner** (ưu tiên Moderator trước). Riêng nhóm **Private chỉ còn 1 Owner duy nhất** thì hệ thống **chặn không cho rời** để tránh nhóm bị "mồ côi" không ai duyệt thành viên.
  - *Người bị Ban có xin vào lại được không?* → Không, kiểm tra trạng thái `BANNED` ngay từ đầu và chặn cả bình luận lẫn tái gia nhập.

---

## 4. MODULE BÀI VIẾT, FEED, MEDIA & THÙNG RÁC (`POST` & `MEDIA`)
- **Luồng đi:** `User tạo bài Markdown + ảnh/video` → `Kiểm tra quyền đăng trong cộng đồng` → `Validate định dạng thực tế (magic bytes)` → `Upload MinIO (posts/*)` → `Lưu posts + post_contents + post_media` → `Ghi outbox_events` → `Commit DB`.
- **Cách nói 1vs1:**
  > *"Khi đăng bài, nội dung Markdown được tách lưu ở `post_contents`, thông tin chung ở `posts`, còn ảnh/video đẩy lên **MinIO** theo phân vùng `posts/*`. Bài viết hỗ trợ ghim bài (Mod/Owner), lưu bài (`post_saves`), và **xóa mềm** (đánh dấu trạng thái xóa để hiện trong Thùng rác cho phép khôi phục lại).  
  > Khi tải Feed (Home/Explore/Community), truy vấn luôn lọc bài đã xóa và chỉ trả bài của nhóm công khai hoặc nhóm riêng tư mà user đã là thành viên."*
- **Nếu thầy hỏi vặn:**
  - *Upload ảnh lên MinIO xong mà lưu MySQL bị lỗi thì có bị file rác không?* → Không ạ, em đăng ký callback theo transaction (`TransactionSynchronization`): **nếu rollback thì tự động xóa object vừa upload lên MinIO**, còn khi thay ảnh mới thì **chỉ xóa ảnh cũ sau khi commit thành công**.
  - *Đổi đuôi `.exe`/`.html` thành `.png` hoặc `.mp4` thì sao?* → Backend đọc **magic bytes** (header thật của ảnh / hộp `ftyp` của MP4) trước khi gọi MinIO nên chặn ngay từ đầu.

---

## 5. MODULE BÌNH LUẬN, VOTE & UY TÍN (`COMMENT`, `VOTE`, `REPUTATION`)
- **Luồng đi:** `User gửi bình luận / trả lời` → `Kiểm tra quyền bình luận & độ dài ≤ 10.000 ký tự` → `Nếu có parentId, kiểm tra parent cùng postId` → `Lưu comments` → `Ghi outbox_events thông báo tác giả`. Khi vote → `Upsert post_votes / comment_votes` → `Cập nhật điểm Reputation & so ngưỡng trong reputation_settings`.
- **Cách nói 1vs1:**
  > *"Bình luận hỗ trợ cây lồng nhau thông qua cột `parent_id` tự tham chiếu trong bảng `comments`. Khi trả lời một bình luận, Backend luôn kiểm tra `parent_id` phải thuộc đúng bài viết hiện tại để tránh gán chéo bài.  
  > Với cơ chế Vote (`UP`/`DOWN`/`NULL`), mỗi user chỉ có tối đa 1 phiếu trên mỗi bài viết/bình luận nhờ ràng buộc `UNIQUE (post_id, user_id)`. Điểm từ các lượt vote hợp lệ được tổng hợp thành **điểm Uy tín (Reputation)** và đối chiếu với bảng ngưỡng `reputation_settings` để phân hạng thành viên."*

---

## 6. MODULE TÌM KIẾM & KHÁM PHÁ (`SEARCH`)
- **Luồng đi:** `User nhập từ khóa + tab (Bài viết / Cộng đồng / Người dùng) + phân trang` → `Backend query theo Specification có filter quyền hiển thị` → `Trả Page kết quả`.
- **Cách nói 1vs1:**
  > *"Tìm kiếm hỗ trợ đồng thời 3 đối tượng là Bài viết, Cộng đồng và Người dùng có phân trang. Điểm quan trọng nhất ở luồng này là **không rò rỉ dữ liệu nhóm kín**: mọi câu truy vấn tìm bài viết đều gắn điều kiện lọc bài thuộc cộng đồng công khai hoặc cộng đồng riêng tư mà người tìm đang là thành viên active."*

---

## 7. MODULE NHẮN TIN 1–1 THỜI GIAN THỰC (`CHAT`)
- **Luồng đi:** `A nhắn cho B` → `Kiểm tra không tự nhắn mình & không bị chặn trong chat_blocks` → `Tìm/tạo hội thoại theo direct_key chuẩn hóa (không phụ thuộc ai nhắn trước)` → `Kiểm tra quyền nhận tin từ người lạ (tạo chat_requests nếu cần)` → `Lưu chat_messages (chống trùng theo client_id)` → `Đẩy realtime qua WebSocket tới cả A và B`.
- **Cách nói 1vs1:**
  > *"Để tránh tạo 2 hội thoại trùng giữa A và B, em sinh một khóa `direct_key` chuẩn hóa theo thứ tự ID nhỏ–lớn nên dù A hay B nhắn trước cũng dùng chung 1 hội thoại.  
  > Trước khi gửi, hệ thống kiểm tra bảng `chat_blocks` và cài đặt nhận tin nhắn lạ; tin nhắn hỗ trợ tối đa **4 tệp đính kèm**, chống gửi trùng bằng `client_id`, hỗ trợ sửa, thu hồi (ẩn luôn preview hội thoại), ẩn chỉ phía mình (`chat_hidden_messages`), thả reaction và cập nhật con trỏ đã đọc (`read_through` chỉ tiến lên, không lùi ngược)."*

---

## 8. MODULE THÔNG BÁO THỜI GIAN THỰC (`NOTIFICATION` — Outbox + WebSocket)
- **Luồng đi:** `Nghiệp vụ thành công (Comment/Follow/Duyệt nhóm/Xử lý báo cáo)` → `Ghi sự kiện vào outbox_events (PENDING) trong cùng transaction MySQL` → `Outbox Worker định kỳ quét` → `Tạo bản ghi notifications` → `Đẩy qua WebSocket tới các session đang mở của người nhận` → `Đánh dấu outbox COMPLETED`.
- **Cách nói 1vs1:**
  > *"Em dùng **Transactional Outbox Pattern** thay vì gọi WebSocket trực tiếp trong Service nghiệp vụ. Lý do là nếu lưu DB thất bại và rollback thì sự kiện trong `outbox_events` cũng rollback theo, không bao giờ bắn thông báo ảo; ngược lại nếu WebSocket lỗi tạm thời thì Worker vẫn lưu thông báo trong bảng `notifications` và tự retry đến giới hạn quy định. Người dùng cũng có thể bật/tắt thông báo bài mới theo từng cộng đồng và đánh dấu đã đọc (có chặn IDOR để không thao tác được thông báo của người khác)."*

---

## 9. MODULE BÁO CÁO VI PHẠM & KIỂM DUYỆT (`REPORT` & `MODERATION`)
- **Luồng đi:** `User gửi báo cáo (Post / Comment / Community / Message)` → `Lưu trạng thái PENDING` → `Mod cộng đồng hoặc Admin xem bằng chứng` → `Validate hành động hợp lệ với loại đối tượng` → `Cập nhật trạng thái báo cáo + áp dụng xử lý nội dung` → `Ghi admin_activity_logs` → `Thông báo kết quả cho người báo cáo`.
- **Cách nói 1vs1:**
  > *"Hệ thống hỗ trợ báo cáo 4 loại đối tượng: bài viết, bình luận, cộng đồng và tin nhắn. Người dùng theo dõi được tiến độ tại trang Báo cáo của tôi. Khi Moderator hoặc Admin xử lý, Backend kiểm tra trước xem hành động có hợp lệ với loại đối tượng đó không rồi mới cập nhật, đồng thời tự động ghi nhận người xử lý, hành động và ghi chú vào bảng `admin_activity_logs`."*

---

## 10. MODULE QUẢN TRỊ HỆ THỐNG & NHẬT KÝ (`ADMIN` & `AUDIT_LOG`)
- **Luồng đi:** `Admin truy cập /admin` → `Spring Security kiểm tra ROLE_ADMIN (user thường trả 403)` → `Thao tác trên Dashboard / User / Community / Post / Category / Reputation / Report` → `Ghi vết vào admin_activity_logs`.
- **Cách nói 1vs1:**
  > *"Toàn bộ cổng `/admin` được bảo vệ ở cả tầng Route Frontend lẫn Spring Security Backend. Một số quy tắc an toàn nghiệp vụ em đã cài chặt gồm: Admin **không thể tự khóa chính tài khoản của mình**, không ghi trùng Audit Log nếu trạng thái không đổi, và **chặn xóa Danh mục (Category)** nếu đang có cộng đồng tham chiếu tới."*

---

## 11. QUY TRÌNH CI/CD & TRIỂN KHAI (`DEVOPS`)
- **Luồng đi:** `git push` → `GitHub Actions ci-cd.yml` → `Chạy song song: Build FE/BE + ESLint + Gitleaks + npm audit` → `Chạy Test tự động (464 BE + 81 FE)` → `SonarQube` → `Đóng gói Docker image đẩy lên GHCR (tag latest + commit SHA)` → `SSH vào VPS Staging chạy docker compose up -d --build`.
- **Cách nói 1vs1:**
  > *"Mỗi khi push code lên nhánh chính, pipeline `ci-cd.yml` gồm 6 chặng sẽ tự chạy: build, lint, quét secret bằng Gitleaks, chạy đủ 545 test tự động, phân tích tĩnh rồi mới đóng gói 2 image Docker đẩy lên GHCR và SSH tự động cập nhật VPS Staging tại `discuss-web.duckdns.org` trong khoảng 2 phút. Dữ liệu MySQL, Redis và MinIO được tách ra volume riêng nên khi cần rollback chỉ cần quay về commit cũ là khôi phục ngay không mất dữ liệu."*
