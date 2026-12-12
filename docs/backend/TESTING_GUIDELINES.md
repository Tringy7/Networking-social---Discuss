# Kiểm thử backend và quy trình xuyên hệ thống

## Phạm vi và môi trường

Backend có ba source root: src/test/unit/java, src/test/integration/java, src/test/e2e/java, được build-helper đăng ký vào test classpath. Unit kiểm tra nghiệp vụ với dependency giả lập; integration kiểm tra Spring/controller/repository/security và hạ tầng; E2E kiểm tra workflow qua HTTP. Có test trong repository không chứng minh workflow đã chạy thành công.

Cần Java 21, Maven; Docker cho Testcontainers và workflow cần hạ tầng thật. Frontend cần Node/npm theo dự án; chạy npm ci và cài Chromium bằng npx playwright install chromium trước browser E2E. Hạ tầng test gồm MySQL, Redis, MinIO và SMTP giả lập; xem fixture trong test support để biết image/cổng chính xác. Một số fixture dùng discuss-minio:local hoặc override discuss.test.minio.image: máy mới phải chuẩn bị image phù hợp. Không dùng dữ liệu phát triển làm dữ liệu test cô lập.

## Lệnh thực thi

Chạy từ backend:

| Phạm vi | Lệnh | Báo cáo |
| --- | --- | --- |
| Unit | mvn test | target/surefire-reports |
| Integration | mvn verify -Pintegration | target/integration-reports |
| Backend E2E | mvn verify -Pe2e | target/e2e-reports |
| Tất cả và coverage mới | mvn clean verify -Pall-tests | Ba thư mục trên và target/site/jacoco |
| Một workflow | mvn verify -Pe2e -Dit.test=PostWorkflowE2ETest | target/e2e-reports |

Surefire chọn *Test.java và loại *E2ETest.java; Failsafe chọn *IT.java và *E2ETest.java theo execution riêng. Profile integration/e2e tắt unit và bật tầng tương ứng; all-tests bật các tầng. JaCoCo chạy prepare-agent/report theo pom. Dùng clean khi cần baseline mới để tránh trộn coverage của các lần chạy trước.

Từ root có thể chạy powershell -File tools/run-tests.ps1 -Level unit hoặc integration/e2e/all. Runner chạy cả backend/frontend rồi tổng hợp báo cáo; all còn chạy coverage và browser E2E. Khi PowerShell chặn npm.ps1, dùng npm.cmd/npx.cmd.

## Kịch bản quan trọng

- AUTH/ACCOUNT: OTP hết hạn, refresh đồng thời, logout đang refresh, profile riêng tư và phản hồi của phiên cũ.
- COMMUNITY/POST: quyền public/private, membership hết hiệu lực, cộng đồng bị khóa, tạo bài và rollback outbox.
- COMMENT/VOTE/REPUTATION: parent khác bài, đổi/xóa vote, self-vote, nội dung bị ẩn và ngưỡng hạng.
- REPORT/ADMIN/AUDIT: staff sai phạm vi, xử lý report hai lần, rollback audit và quyền ADMIN.
- NOTIFICATION: người nhận phù hợp, không tự thông báo, retry/FAILED, chỉ push sau commit và REST đối soát.
- CHAT/MEDIA: clientId lặp, mất xác nhận, chặn user, mốc đọc, attachment trái quyền và lỗi MinIO sau upload.

Các lớp workflow theo miền gồm Authentication, UserProfile, Community, CommunityModeration, Post, Comment, Chat, Notification, Reputation, Report, Admin, Media và CrossModule. Đọc assertion và điều kiện skip trước khi kết luận đã kiểm tra đầy đủ tính năng.

## Báo cáo và trạng thái

Chạy python tools/test_report.py từ root để tổng hợp output đã sinh vào storage/testing/results. JaCoCo HTML/XML ở backend/target/site/jacoco; frontend coverage ở frontend/coverage. Báo cáo cũ không chứng minh revision hiện tại đạt chất lượng. Test skip do thiếu Docker/image phải ghi chưa thực thi, không ghi pass.

Đợt chỉnh tài liệu này rà mã và liên kết; chưa chạy lại unit/integration/E2E hoặc đo coverage. Xem [kiểm thử frontend](../frontend/TESTING_GUIDELINES.md).
z