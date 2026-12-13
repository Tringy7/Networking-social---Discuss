# Xử lý lỗi backend

Exception nghiệp vụ và mã lỗi được tổ chức theo module. GlobalExceptionHandler chuyển exception sang phản hồi HTTP; lỗi xác thực và phân quyền còn đi qua entry point và access denied handler. Giữ hợp đồng response hiện có khi bổ sung lỗi.

Frontend nhận ApiError qua [API client](../../frontend/src/services/apiClient.ts).

## Mã nguồn tham chiếu

- [CustomAccessDeniedHandler.java](../../backend/src/main/java/com/discuss/discuss/config/CustomAccessDeniedHandler.java)
- [CustomAuthenticationEntryPoint.java](../../backend/src/main/java/com/discuss/discuss/config/CustomAuthenticationEntryPoint.java)
- [GlobalExceptionHandler.java](../../backend/src/main/java/com/discuss/discuss/exception/GlobalExceptionHandler.java)
