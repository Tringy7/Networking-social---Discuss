# Thành phần và composition

```mermaid
flowchart TD
    A[App: phiên và router] --> L[Layout: shell và Outlet]
    L --> P[Page: route params và quy trình]
    P --> C[Component nghiệp vụ: hiển thị và callback]
    C --> U[UI primitives: input, dialog, button]
    P --> H[Store hoặc hook theo nhu cầu]
    H --> S[API service: DTO và dữ liệu UI]
    P --> S
    S --> API[API client]
```

Page sở hữu ngữ cảnh route và ghép các thành phần nghiệp vụ. Component nhận dữ liệu qua props hoặc selector store, trả hành động qua callback/action. Không để UI primitive tự biết endpoint hoặc quy tắc moderator. Layout tổ chức khung, không thay service thực hiện kiểm tra quyền.

Ví dụ PostDetailPage ghép nội dung bài, VoteControl và CommentSection. CommentSection dùng action trong usePostStore để tải/gửi bình luận; CommentVotes và CommentAttachments tách cách tương tác/hiển thị. Cập nhật dữ liệu bài và bình luận có thể ảnh hưởng nhiều nơi, nên store dùng chung có vai trò khác state nhập nội dung của form.

Khu admin có useAdminQuery/useAdminResource để chia sẻ tải và hành động quản lý. Các hook chuyên biệt như useCommentImageRefresh xử lý nhu cầu media; không tự tạo một lớp hook mới chỉ để bọc mọi service.

Suspense chỉ xử lý chờ tải mã page. Chờ API, lỗi form và danh sách trống phải được xét ở component/page/store tương ứng. Hướng dẫn giao diện nằm trong [UI/UX](../UI_UX_GUIDELINES.md), không nhân bản ở từng module.
