# Kiến trúc frontend

Entry main.jsx tải App.jsx, file này export App.tsx. Ứng dụng kết hợp JavaScript và TypeScript; React Router quản lý SPA, Zustand giữ dữ liệu dùng chung, fetch được đóng gói trong apiClient. Không có bằng chứng sử dụng Axios trong API client hiện hành.

App khởi tạo phiên bằng useAuthStore.initializeSession và hiển thị trạng thái chờ trước routes. Sự kiện auth:expired xóa phiên và hiện toast. BrowserRouter bao AppRoutes; phần lớn page được React.lazy/Suspense tải theo route.

AppLayout cung cấp shell mạng xã hội; AuthLayout bao trang xác thực; SettingsLayout lồng dưới vùng cần đăng nhập; AdminLayout có điều hướng riêng. ProtectedRoute ngăn truy cập các trang tạo bài, settings, notification, chat và quản lý cộng đồng. Backend vẫn phải áp quyền cho mọi request.

Route chuẩn là /c/:communityName, /u/:username và /c/:communityName/comments/:postId/:slug?. Các route /community và /user cũ được redirect, giữ search/hash/state. /post/:postId vẫn có route chi tiết. Route hiển thị công khai không đồng nghĩa mọi endpoint của nó được permitAll; phải xét SecurityConfiguration.

API service chuyển DTO sang type UI; store/hook điều phối thao tác; component render và phát callback. Một số page gọi service trực tiếp, nên không áp đặt mọi request phải đi qua custom hook.

Đọc [component](COMPONENT_ARCHITECTURE.md), [state](STATE_MANAGEMENT.md), [HTTP](../../integration/API_CONTRACT.md), [realtime](../../integration/REALTIME_COMMUNICATION.md).
