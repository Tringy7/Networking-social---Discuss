# Định dạng mã nguồn

- UTF-8, có newline cuối file; giữ định dạng nhất quán trong file đang sửa.
- Java: 4 dấu cách. JavaScript/TypeScript/JSX/TSX: 2 dấu cách.
- Không định dạng lại toàn bộ mã nguồn trong PR chỉ sửa nghiệp vụ.
- Frontend dùng cấu hình [ESLint](../../frontend/eslint.config.js); chạy `npm run lint` từ `frontend`.
- Backend chưa có cấu hình formatter riêng trong thư mục này; tuân theo file Java hiện có.
- Nếu bổ sung formatter, thống nhất cấu hình trước khi định dạng hàng loạt.
