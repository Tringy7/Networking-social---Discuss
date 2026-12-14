# Quản lý trạng thái

Zustand là cơ chế state chia sẻ. useAuthStore giữ user và trạng thái khởi tạo phiên; usePostStore giữ bài/bình luận và action; useCommunityStore, useReportStore và useNotificationStore giữ dữ liệu miền. useSettingsStore/useToastStore phục vụ tùy chọn và phản hồi UI. useChatStore còn quản lý socket và cửa sổ chat.

State form, tab và lựa chọn ngắn hạn thuộc page/component theo triển khai từng màn hình. Route params/search là nguồn cho định danh cộng đồng, hồ sơ và query. Không coi store là nguồn chân lý bền vững: dữ liệu trên server phải được tải lại khi cần.

API client chia sẻ refreshPromise, refreshGeneration và sessionEpoch: request cùng lúc có thể chờ một refresh; response của phiên trước không được áp sau logout. Logout chờ refresh đang chạy trước khi xóa cookie để tránh phản hồi refresh tái tạo phiên. Cờ localStorage discuss_auth_session chỉ giúp quyết định khôi phục, không chứa JWT và không chứng minh quyền.

Notification store dùng hàng đợi, sessionRevision và kiểm tra userId, loại trùng theo ID khi ghép trang. Tín hiệu socket làm REST đồng bộ; localStorage notificationSyncKey báo thay đổi cho tab khác. Chat store dùng clientId ghép xác nhận gửi với tin nhắn, revision để bỏ dữ liệu cũ và reconnect có backoff.

Khi thêm action, phải xác định dữ liệu nào bị ảnh hưởng, phản hồi cũ có thể ghi đè phiên mới không và cần cập nhật trực tiếp hay refetch. Không mặc định mọi action có rollback optimistic. Kiểm thử race/logout/reconnect có giá trị hơn test chỉ kiểm tra setter.
