# Bộ tiêu chí chất lượng và nghiệm thu - DISCUSS

## 1. Mục đích

Tài liệu này chuyển bảng tiêu chí TC2 thành bộ chỉ số phù hợp với đồ án DISCUSS: mạng xã hội thảo luận theo cộng đồng, với React 19/Vite, Spring Boot 4.1.1/Java 21, MySQL, Redis, MinIO và WebSocket.

Các ngưỡng dưới đây là **ngưỡng cam kết**, không phải kết quả đã đạt. Cột trạng thái phản ánh bằng chứng đã quét được đến ngày 12/12/2026. Khi chốt bản nộp, phải đối chiếu cùng một revision cho source, test, coverage, CI/CD, demo và log; chưa có artifact thì ghi **Chưa đo**, không suy ra đã đạt từ việc có mã hoặc tài liệu.

## 2. Snapshot quét backend hiện có

Các số liệu sau được thu thập từ repository và báo cáo hiện có ở nhánh `test/full-project-regression`, revision `bf0920c9`:

- Backend có 325 file Java nguồn chính trong `src/main/java`.
- Có 98 file Java test, gồm unit, integration và E2E.
- Bộ unit report hiện có 51 suite, 460 test, 0 failure, 0 error, 0 skipped.
- Maven unit test kết thúc với exit code 0 trong lần quét hiện tại.
- Không tìm thấy marker TODO/FIXME/XXX/HACK trong source Java.
- Có 8 file backend đang sửa chưa commit, chủ yếu thuộc nhóm Community và Media.
- Backend hiện cấu hình Java 21, Spring Boot 4.1.1, MySQL, Redis, MinIO, JWT và WebSocket.
- Backend có `ddl-auto=update` trong cấu hình phát triển; việc triển khai production cần migration có kiểm soát.
- Phát hiện có file `.env` chứa credential thật. File này không được commit hoặc chia sẻ; cần thay bằng placeholders và xác nhận file `.env` không nằm trong Git tracking.

Số 460 test unit là kết quả trong Surefire reports hiện có, không thay thế cho lần chạy `mvn clean verify -Pall-tests` trên cùng revision cuối cùng.

## 3. Bảng tiêu chí chất lượng và nghiệm thu

| Tiêu chí | Metric và phạm vi đo DISCUSS | Ngưỡng cam kết | Nguồn minh chứng | Trạng thái hiện tại |
|---|---|---|---|---|
| **TC2.1** | Tỷ lệ User Story thuộc 12 luồng UAT DISCUSS có Acceptance Criteria rõ ràng. Công thức: story có tiêu chí chấp nhận rõ ràng / tổng story đã chốt trong backlog. | 100% | Backlog và bảng truy vết story - Acceptance Criteria - test case. | **Chưa đo**: chưa tìm thấy SRS hoặc backlog chuẩn trong repository; chưa có ma trận story đã chốt. |
| **TC2.1** | Số sơ đồ thiết kế riêng biệt, có tên và chú giải, được dẫn chiếu trong tài liệu thiết kế. Đếm kiến trúc hệ thống, ERD/database, dòng dữ liệu, sequence/module và API/realtime. | >= 4 sơ đồ | `docs/backend/architecture/`, `docs/backend/DATABASE_DESIGN.md`, `docs/integration/`, `docs/sequence diagram/`. | **Có bằng chứng**: có kiến trúc hệ thống/backend/dòng dữ liệu, ERD trong database design, tài liệu tương tác/API/realtime và 52 sequence diagram mô tả hành vi đã triển khai. Cần ghi danh mục dẫn chiếu rõ trong SDD. |
| **TC2.1** | Số yêu cầu phi chức năng có chỉ số/đơn vị, ngưỡng đo được và cách xác minh. Phạm vi: hiệu năng API/feed/search, bảo mật/phân quyền, media, realtime, khả dụng và tương thích trình duyệt. | >= 5 yêu cầu | SRS/Mục yêu cầu phi chức năng và kế hoạch đo. | **Chưa có bằng chứng đầy đủ**: README, Security Design và Testing Guidelines mô tả tính chất, chưa đủ 5 yêu cầu dạng số đo - ngưỡng - cách xác minh. |
| **TC2.2** | Tỷ lệ 12 luồng chức năng cốt lõi đạt UAT: luồng pass / 12 luồng đã chốt. Phạm vi và điều kiện đạt ở Bảng 4. | 100% (12/12) | Biên bản demo, checklist UAT, kết quả test và commit/revision tương ứng. | **Chưa đạt/chưa đo**: repository có test cho luồng tương ứng, nhưng báo cáo 09/12 ghi backend có lỗi và frontend browser E2E chưa chạy. |
| **TC2.2** | Môi trường staging truy cập công khai, đúng phiên bản phát hành, frontend/API smoke test và dịch vụ MySQL, Redis, MinIO kết nối thành công. | Staging công khai | URL staging, release/commit ID, health check và log smoke test. | **Chưa có bằng chứng**: workflow CI hiện chưa có job deploy staging hoặc smoke-test triển khai. |
| **TC2.3** | AI Usage Log ghi đủ công cụ, ngày, mục đích, thay đổi/tệp, commit/PR liên quan; không ghi secrets hoặc dữ liệu định danh. | Đủ mục; truy vết được tới PR/commit | AI Usage Log/Phụ lục B và lịch sử Git/PR. | **Chưa đo**: chưa thấy AI Usage Log trong repository. Nếu phạm vi đồ án không sử dụng AI thì ghi rõ "Không sử dụng AI", kèm xác nhận; không tự chấm là đủ vì file log bắt buộc. |
| **TC2.4** | Số lỗi lint mức error trên mỗi 1.000 dòng mã thực thi. Chỉ đếm lỗi error của ESLint frontend và static/lint check backend đã cấu hình; không quy dòng cảnh báo thành lỗi. | 0 lỗi/1.000 dòng | Log CI `npm run lint`, kết quả compile/typecheck và commit được quét. | **Chưa đo**: workflow có ESLint/frontend typecheck và backend test-compile, nhưng chưa có báo cáo thống kê lỗi/KLOC hoặc run mới. |
| **TC2.4** | Số issue Blocker/Critical do phân tích tĩnh trong source thuộc phạm vi quét. | 0 issue | SonarQube hoặc công cụ static analysis tương đương; Gitleaks/Trivy là bằng chứng bảo mật bổ sung, không thay thế Sonar. | **Chưa có Sonar/bằng chứng**: workflow có Gitleaks và Trivy, nhưng chưa thấy SonarQube. Trivy đặt `exit-code: 0`, do đó không tự động chặn HIGH/CRITICAL. |
| **TC2.4** | Tỷ lệ dòng mã trùng lặp trong phạm vi source được phân tích; loại mã sinh tự động, thư mục build/target và thư viện vendor/third-party. | <= 3% | Báo cáo duplicate analysis cùng revision. | **Chưa đo**: chưa có artifact Sonar hoặc công cụ đo duplicate trong repository/workflow. |
| **TC2.4** | Tỷ lệ PR đã merge có ít nhất một review độc lập trước merge trong kỳ thống kê. Công thức: PR merge có review độc lập / tổng PR đã merge. | >= 90% | Lịch sử PR và reviewer identity. | **Chưa đo**: cần xuất danh sách PR theo kỳ, loại trừ PR bot/chính tác giả theo quy tắc đã chốt. |
| **TC2.5** | Line coverage trong các module cốt lõi: dòng được thực thi / tổng dòng có thể đo. Phạm vi backend: auth, community, post, comment, chat, report, notification, admin; frontend: route/page/module tương ứng. | >= 70% | JaCoCo và Vitest/Istanbul coverage trên cùng commit. | **Chưa đạt**: báo cáo 09/12 ghi frontend 4,15% lines; backend chưa có bằng chứng đạt ngưỡng 70% cho module cốt lõi. |
| **TC2.5** | Tỷ lệ test case trong bộ hồi quy đã chốt được tự động hóa và chạy trong CI. Công thức: test case tự động chạy trong CI / tổng test case hồi quy. | >= 70% | Danh mục test case có ID, ma trận truy vết và log CI. | **Chưa có ma trận**: có unit, integration, E2E backend và Vitest/Playwright frontend; danh mục hồi quy 12 luồng và tỷ lệ test case chưa được lập. |
| **TC2.6** | Số quality gate riêng biệt, có điều kiện pass/fail rõ ràng và chặn pipeline. Không tính job có `continue-on-error`, scan chỉ ghi log hoặc không làm fail bước. | >= 6 gate | `.github/workflows/testing.yml`, branch protection và log Actions. | **Chưa đạt theo số lượng**: workflow có lint/typecheck, backend compile, backend tests, frontend coverage/build và Gitleaks/Trivy; cần 6 bước gate chặn riêng và cấu hình branch protection. Trivy hiện không chặn. |
| **TC2.6** | Thời gian từ commit được nhận vào `main/master` đến đúng phiên bản staging sẵn sàng và smoke test đạt. | <= 15 phút | Timestamp nhận commit, pipeline, deploy và smoke test. | **Chưa đo/chưa có staging**: workflow không deploy staging; không có log thời gian phát hành. |
| **TC2.7** | Số người thuộc nhóm mục tiêu tham gia đánh giá và hoàn thành ít nhất một kịch bản đã giao. Đếm người duy nhất bằng mã ẩn danh. | >= 10 người | Danh sách mã, checklist kịch bản và biên bản phiên đánh giá. | **Chưa đo**: chưa có danh sách người tham gia hoặc biên bản đánh giá. |
| **TC2.7** | Điểm SUS trung bình hợp lệ sau khi người tham gia đã sử dụng hệ thống. | >= 80/100 | Phiếu SUS ẩn danh và bảng tính điểm. | **Chưa đo**: chưa có phiếu SUS hoặc bảng tính điểm. |

## 4. Phạm vi luồng UAT 12 luồng của DISCUSS

Mỗi luồng đạt chỉ khi kịch bản hoàn thành đúng quyền, dữ liệu và kết quả mong đợi; lỗi chặn, bỏ sót dữ liệu hoặc lộ nội dung không được phép xem phải tính không đạt.

| # | Luồng và điều kiện đạt | Use case/tài liệu tham chiếu |
|---|---|---|
| **1** | Đăng ký, xác minh email/OTP, đăng nhập local/Google, đăng xuất và khôi phục phiên; chỉ truy cập khu vực phù hợp trạng thái đăng nhập và vai trò. | AUTH, `UC01-UC03` nội bộ đề nghị |
| **2** | Xem/cập nhật hồ sơ cá nhân, avatar/bìa và thiết lập quyền riêng tư đúng theo quyền của chủ tài khoản. | ACCOUNT, `UC04` nội bộ đề nghị |
| **3** | Khám phá/tìm cộng đồng, tạo/chỉnh sửa cộng đồng, tham gia/rời cộng đồng công khai; trạng thái thành viên chính xác. | COMMUNITY, `UC05-UC06` nội bộ đề nghị |
| **4** | Gửi yêu cầu vào cộng đồng riêng tư, owner/moderator duyệt/từ chối; quản lý vai trò, thành viên và rời cộng đồng đúng quyền. | COMMUNITY, `UC07-UC08` nội bộ đề nghị |
| **5** | Tạo/sửa/xóa mềm/khôi phục bài viết, xem chi tiết/feed, media, ghim và lưu bài; quyền và dữ liệu media được xử lý đúng. | POST/MEDIA, `UC09-UC11` nội bộ đề nghị |
| **6** | Tạo bình luận/trả lời theo luồng, sửa/xóa bình luận, vote bài/bình luận; không cho thao tác sai quyền hoặc dữ liệu không hợp lệ. | COMMENT/VOTE, `UC12-UC13` nội bộ đề nghị |
| **7** | Tìm kiếm người dùng, bài viết và cộng đồng; kết quả không làm lộ nội dung hoặc tài liệu không được phép xem. | SEARCH, `UC14` nội bộ đề nghị |
| **8** | Theo dõi/bỏ theo dõi người dùng, xem hồ sơ công khai và trạng thái theo dõi; thiết lập riêng tư được áp dụng đúng. | ACCOUNT/COMMUNITY, `UC15` nội bộ đề nghị |
| **9** | Mở hội thoại 1-1, gửi chat/attachment, nhận realtime, trạng thái đọc, reaction, chặn và thu hồi tin hoạt động đúng. | CHAT, `UC16-UC17` nội bộ đề nghị |
| **10** | Nhận thông báo outbox/WebSocket, xem danh sách/bộ đếm, đánh dấu đã đọc/xóa và cập nhật preference cộng đồng. | NOTIFICATION, `UC18` nội bộ đề nghị |
| **11** | Báo cáo bài viết, bình luận, cộng đồng hoặc tin nhắn; người có thẩm quyền xét duyệt và lưu trạng thái quyết định. | REPORT, `UC19-UC20` nội bộ đề nghị |
| **12** | Quản trị người dùng, cộng đồng, bài viết, danh mục, reputation và xem nhật ký hoạt động; thao tác giới hạn đúng quyền admin. | ADMIN/AUDIT_LOG, `UC21-UC22` nội bộ đề nghị |

Các mã UC `UC01-UC22` trong bảng là mã nội bộ đề nghị để truy vết, chưa phải mã đã chốt trong SRS. Khi tài liệu SRS/backlog có mã khác, phải ánh xạ và giữ duy nhất một mã chính trong ma trận truy vết.

## 5. Sơ đồ thiết kế đã có thể dùng làm bằng chứng

Các tài liệu sau tạo nền bằng chứng cho nhóm TC2.1:

| Loại | Tài liệu hiện có |
|---|---|
| Kiến trúc hệ thống | `docs/backend/architecture/SYSTEM_ARCHITECTURE.md` |
| Kiến trúc backend | `docs/backend/architecture/BACKEND_ARCHITECTURE.md` |
| Dòng dữ liệu | `docs/backend/architecture/DATA_FLOW.md` |
| ERD/database | `docs/backend/DATABASE_DESIGN.md` |
| Tương tác module/API | `docs/integration/MODULE_INTERACTION.md`, `docs/integration/API_CONTRACT.md` |
| Realtime và outbox | `docs/integration/REALTIME_COMMUNICATION.md`, `docs/integration/CROSS_MODULE_WORKFLOWS.md` |
| Sequence diagram | `docs/sequence diagram/01-authentication-and-sessions.md` đến `09-advanced-feeds.md` |

Trong SDD/Chương 4, cần thêm bảng dẫn chiếu tên sơ đồ, loại sơ đồ, phiên bản tài liệu và commit/revision. Đừng dùng số lượng file thiết kế thay cho số sơ đồ thực tế.

## 6. Yêu cầu phi chức năng đề nghị để đạt TC2.1

Tài liệu này đề xuất tối thiểu 5 yêu cầu cần chốt thành SRS/test plan:

1. **Hiệu năng API:** 95% request đọc bài viết/feed/search hoàn thành trong <= 500 ms dưới tải thử nghiệm đã chốt; ghi công cụ, dữ liệu, số request và concurrency.
2. **Bảo mật:** mọi route ghi/truy cập dữ liệu riêng tư đều kiểm tra JWT, vai trò và ownership; case không hợp lệ phải trả 401/403 theo hợp đồng.
3. **Media:** tải lên chỉ chấp nhận định dạng và kích thước trong `application.properties`; file không hợp lệ phải bị từ chối và không lưu object.
4. **Realtime:** thông báo/chat qua WebSocket phải phát tới đúng người nhận; test retry/reconnect/outbox chờ tối đa 5 giây trước trạng thái hợp lệ.
5. **Độ tin cậy:** worker notification/outbox xử lý lại event thất bại theo interval/recovery đã cấu hình; không mất sự kiện sau transaction commit.
6. **Tương thích:** luồng UAT chính hoạt động trên Chrome/Edge phiên bản mới nhất và viewport desktop/mobile đã chốt.
7. **Khả dụng:** staging phải pass health check frontend/API và kết nối MySQL, Redis, MinIO trong vòng 2 phút sau deploy.

Các ngưỡng trên là đề xuất cho DISCUSS; SRS phải ghi rõ ngưỡng cuối, môi trường, tập dữ liệu, công cụ và tiêu chí pass/fail trước khi chạy đo.

## 7. Kết quả hiện có cần xử lý trước khi nghiệm thu

Theo `docs/testing/test-run-report-2026-12-09.md`:

- 723 test tổng hợp pass, 24 failed và 4 not run trong lần chạy được ghi.
- Backend integration ghi 239 test, 14 thất bại.
- Backend E2E ghi 16 test, 1 assertion failure và 9 test errors.
- Frontend unit/integration 32 test pass.
- Frontend browser E2E ghi 4 test not run do cổng `5173` đã được sử dụng.
- Frontend coverage ghi 4,15% line.
- Các lỗi chính đã xác định: category initializer bị vô hiệu, route security/public matcher quá rộng, REST chat JSON/multipart không khớp.

Do đó, TC2.2 và TC2.5 không được phép ghi đạt chỉ dựa trên sự tồn tại của test. Cần khởi tạo dữ liệu test, sửa/mở rộng kiểm tra phân quyền, thống nhất hợp đồng chat và chạy lại toàn bộ suite trên cùng revision.

## 8. Quy tắc chấm và điều chỉnh

1. Ghi rõ tử số, mẫu số, phạm vi, revision, thời điểm đo và artifact cho mỗi chỉ số.
2. Tách ba trạng thái: **Đạt**, **Chưa đạt** và **Chưa đo/Chưa có bằng chứng**.
3. Không tính test tồn tại nhưng chưa chạy, scan báo nhưng không chặn, hoặc workflow có bước `exit-code: 0` như quality gate đạt.
4. Không lẫn lộn security scan với static quality analysis; SonarQube hoặc công cụ tương đương vẫn cần bằng chứng cho blocker/critical và duplicate.
5. Không ghi secrets, API key, mật khẩu, email hoặc dữ liệu người dùng vào AI Usage Log, báo cáo thử nghiệm và artifact công khai.
6. Khi chốt ngưỡng khác ngưỡng trong tài liệu, ghi lý do, người thống nhất và ngày hiệu lực trước lần đo cuối.

## 9. Checklist artifact cần nộp

- [ ] SRS/backlog có Acceptance Criteria cho 12 luồng UAT.
- [ ] Bảng SDD/Chương 4 dẫn chiếu ít nhất 4 sơ đồ riêng biệt.
- [ ] SRS chốt ít nhất 5 yêu cầu phi chức năng có số đo.
- [ ] Checklist UAT 12 luồng và biên bản demo cùng một revision.
- [ ] URL staging, release/commit ID và log smoke test.
- [ ] AI Usage Log hoặc xác nhận không sử dụng AI.
- [ ] Lint/typecheck/static analysis/duplicate report.
- [ ] Tỷ lệ PR review độc lập theo kỳ.
- [ ] JaCoCo và frontend coverage; ma trận test case - test tự động.
- [ ] `.github/workflows/testing.yml`, branch protection và ít nhất 6 quality gate chặn.
- [ ] Log pipeline <= 15 phút đến staging.
- [ ] Danh sách mã ẩn danh của ít nhất 10 người đánh giá.
- [ ] Phiếu SUS hợp lệ và bảng tính >= 80/100.
