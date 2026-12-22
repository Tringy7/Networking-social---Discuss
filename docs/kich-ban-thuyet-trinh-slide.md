# KỊCH BẢN THUYẾT TRÌNH BẢO VỆ TIỂU LUẬN CHUYÊN NGÀNH — DISCUSS

> **Đề tài:** Xây dựng mạng xã hội chia sẻ, thảo luận theo cộng đồng chủ đề – DISCUSS  
> **Nhóm thực hiện:** Nguyễn Hữu Trí (23110350) & Đặng Thiên Bách (23110183)  
> **GVHD:** TS. Nguyễn Hữu Trung  
> **Thời lượng:** 10 – 12 phút (12 Slide, chia đều 2 thành viên)

---

## SLIDE 1 (00:00 – 00:30) | Trang bìa & Giới thiệu nhóm *(Nguyễn Hữu Trí)*
- **Trên Slide:** Tên đề tài, tên 2 sinh viên, MSSV, GVHD, Logo trường.
- **Lời nói:**
  > *"Kính chào quý thầy cô trong hội đồng phản biện. Em là Nguyễn Hữu Trí, cùng đồng hành với em là bạn Đặng Thiên Bách. Hôm nay nhóm em xin trình bày báo cáo Tiểu luận chuyên ngành với đề tài: **Xây dựng mạng xã hội chia sẻ, thảo luận theo cộng đồng chủ đề – DISCUSS** dưới sự hướng dẫn của thầy TS. Nguyễn Hữu Trung."*

---

## SLIDE 2 (00:30 – 01:30) | Bối cảnh, Khảo sát nhu cầu & Khoảng trống *(Nguyễn Hữu Trí)*
- **Trên Slide:** Biểu đồ khảo sát `n = 33` (78,8% sinh viên; 66,6% thảo luận thường xuyên; 54,5% khó tìm lại bài cũ), bảng so sánh Zalo/Facebook Group/Reddit vs DISCUSS.
- **Lời nói:**
  > *"Về tính cấp thiết, nhóm em thực hiện khảo sát trực tuyến trên 33 người dùng mục tiêu. Kết quả cho thấy 66,6% có nhu cầu thảo luận thường xuyên, nhưng có tới 54,5% gặp khó khăn khi tìm lại bài viết cũ trên các nhóm chat như Zalo hay Facebook Group do thông tin bị trôi nhanh, thiếu định dạng Markdown và không có cơ chế đánh giá uy tín.  
  > Vì vậy, DISCUSS được xây dựng để kết hợp cấu trúc cộng đồng theo chủ đề, Markdown, bình luận phân cấp và hệ thống uy tín của diễn đàn cùng với nhắn tin 1–1 và thông báo thời gian thực qua WebSocket."*

---

## SLIDE 3 (01:30 – 02:15) | Mục tiêu, Phạm vi & 6 KPI cam kết *(Nguyễn Hữu Trí)*
- **Trên Slide:** 6 nhóm chức năng trong phạm vi + Bảng 1.5 (6 KPI nghiệp vụ: hoàn thành ≥ 90%, thời gian ≤ 30s, lỗi ≤ 5, trợ giúp ≤ 2, SUS ≥ 80, sẵn sàng trải nghiệm ≥ 70%).
- **Lời nói:**
  > *"Để đo lường mức độ hoàn thành một cách khách quan, nhóm chốt phạm vi gồm 12 luồng chức năng UAT cốt lõi trên nền web và cam kết 6 KPI nghiệp vụ định lượng như trên bảng — trọng tâm là tỷ lệ hoàn thành tác vụ từ 90% trở lên, thời gian thao tác dưới 30 giây và điểm SUS từ 80 trở lên."*

---

## SLIDE 4 (02:15 – 03:15) | Kiến trúc hệ thống & Công nghệ *(Nguyễn Hữu Trí)*
- **Trên Slide:** Sơ đồ kiến trúc 3 lớp phân tách (React 19 + Vite 8 + Zustand ↔ Spring Boot 4.1.1 / Java 21 ↔ MySQL 8.4 + Redis 7 + MinIO + WebSocket).
- **Lời nói:**
  > *"Về kiến trúc, DISCUSS áp dụng mô hình 3 lớp phân tách độc lập giữa Frontend và Backend.  
  > - Phía giao diện sử dụng **React 19, Vite 8, Tailwind CSS** và **Zustand**.  
  > - Phía máy chủ dùng **Java 21, Spring Boot 4.1.1** và **Spring Security**.  
  > - Tầng dữ liệu kết hợp **MySQL 8.4** cho 38 bảng nghiệp vụ chuẩn hóa 3NF, **Redis 7** cho OTP TTL 5 phút và giới hạn tần suất, cùng **MinIO Object Storage** tương thích S3 để lưu trữ ảnh và tệp đính kèm."*

---

## SLIDE 5 (03:15 – 04:15) | Thiết kế Dữ liệu & Điểm nhấn Kỹ thuật Backend *(Nguyễn Hữu Trí)*
- **Trên Slide:** Sơ đồ ERD tổng quan (38 bảng) + 3 điểm nhấn: (1) JWT HttpOnly Cookie + Refresh Token Rotation, (2) Transactional Outbox + WebSocket, (3) Kiểm tra magic bytes tệp MinIO.
- **Lời nói:**
  > *"Cơ sở dữ liệu gồm 38 bảng chia thành các miền nghiệp vụ rõ ràng. Em xin nhấn mạnh 3 quyết định kỹ thuật quan trọng của hệ thống:  
  > Thứ nhất, xác thực không trạng thái lưu token trong **HttpOnly Cookie** kết hợp **Refresh Token Rotation** — nếu phát hiện mã làm mới cũ bị dùng lại, hệ thống tự động thu hồi toàn bộ phiên bị xâm phạm.  
  > Thứ hai, thông báo thời gian thực áp dụng **Transactional Outbox Pattern** để đảm bảo sự kiện được ghi trong cùng giao dịch MySQL rồi Worker mới đẩy qua WebSocket, tránh mất hoặc gửi trùng thông báo.  
  > Thứ ba, mọi ảnh/video tải lên MinIO đều được kiểm tra định dạng thực tế theo byte để chặn tệp giả mạo.  
  > Tiếp theo, em xin mời bạn Đặng Thiên Bách trình bày phần giao diện, kiểm thử và thực nghiệm người dùng."*

---

## SLIDE 6 (04:15 – 05:15) | Giao diện & 12 luồng chức năng cốt lõi *(Đặng Thiên Bách)*
- **Trên Slide:** 6 ảnh chụp giao diện chính (`Hình 5.1` – `Hình 5.6`: Login, Profile, Community, Home Feed, Messages Realtime, Admin Dashboard) + trạng thái 12/12 UAT đạt.
- **Lời nói:**
  > *"Cảm ơn phần trình bày của bạn Trí. Em là Đặng Thiên Bách, em xin tiếp tục phần giao diện và đảm bảo chất lượng sản phẩm.  
  > Hệ thống đã hoàn thiện 100% cả **12 luồng UAT cốt lõi** trên giao diện web đáp ứng, hỗ trợ chế độ Sáng/Tối. Người dùng có thể quản lý hồ sơ và quyền riêng tư, tham gia cộng đồng công khai/riêng tư, soạn bài Markdown kèm xem trước trực tiếp, bình luận phân cấp, nhắn tin 1–1 realtime và quản trị tập trung tại `/admin` có lưu vết Nhật ký hoạt động."*

---

## SLIDE 7 (05:15 – 06:15) | Quản lý chất lượng mã nguồn & Kiểm soát AI *(Đặng Thiên Bách)*
- **Trên Slide:** Quy trình Git (Conventional Commits, PR review), ESLint 0 lỗi, Gitleaks 0 secret, Nhật ký AI Usage Log (247 lượt đối chiếu commit thật tại Phụ lục B).
- **Lời nói:**
  > *"Trong quá trình phát triển, nhóm áp dụng quy trình Git theo nhánh tính năng, kiểm tra quy chuẩn bằng ESLint đạt 0 lỗi và quét lộ lọt bí mật bằng Gitleaks.  
  > Nhóm có sử dụng các công cụ AI hỗ trợ sinh khung mã và kiểm thử mẫu, nhưng mọi đề xuất đều được thành viên đọc hiểu, chỉnh sửa lại phần phân quyền/ngoại lệ và kê khai minh bạch 247 lượt đối chiếu từng mã commit thật trong Phụ lục B, tuyệt đối không đưa thông tin nhạy cảm vào prompt."*

---

## SLIDE 8 (06:15 – 07:15) | Kiểm thử phần mềm đa tầng *(Đặng Thiên Bách)*
- **Trên Slide:** Bảng tổng hợp 605 ca kiểm thử (464 Backend Unit Test + 81 Frontend Unit/Integration Test + 60 ca chức năng/bảo mật) — 100% PASS; Ma trận truy vết Bảng 6.3.
- **Lời nói:**
  > *"Về kiểm thử, nhóm xây dựng bộ kiểm thử tự động đa tầng gồm **464 ca Backend Unit Test** bằng JUnit 5 và **81 ca Frontend Unit/Integration Test** bằng Vitest, cùng 60 ca chức năng và bảo mật, tổng cộng **605 ca kiểm thử có phiếu minh chứng**, đạt tỷ lệ vượt qua **100%**. Toàn bộ 6 User Story cốt lõi và 12 Acceptance Criteria đều được truy vết đầy đủ tại Bảng 6.3."*

---

## SLIDE 9 (07:15 – 08:10) | Triển khai CI/CD & Vận hành Staging *(Nguyễn Hữu Trí)*
- **Trên Slide:** Ảnh pipeline 6 chặng `ci-cd.yml` trên GitHub Actions + số liệu vận hành thực tế (94 runs, thời gian trung bình ~2,03 phút, triển khai tự động lên `https://discuss-web.duckdns.org/`).
- **Lời nói:**
  > *"Về triển khai, nhóm xây dựng một pipeline CI/CD thống nhất gồm 6 chặng trên GitHub Actions: Build, Lint & Security, Test tự động, SonarQube, đóng gói Docker image lên GHCR và tự động SSH triển khai 5 container lên máy chủ VPS Staging. Thời gian chạy trung bình chỉ khoảng **2,03 phút** — nhanh hơn nhiều so với mục tiêu 15 phút — kèm cơ chế tách volume dữ liệu giúp rollback nhanh mà không mất dữ liệu."*

---

## SLIDE 10 (08:10 – 09:15) | Thực nghiệm người dùng & Cải tiến (2 vòng, n = 15) *(Đặng Thiên Bách)*
- **Trên Slide:** Bảng 8.1 so sánh Vòng 1 vs Vòng 2 (15 người: 4 học sinh, 6 sinh viên, 5 người đi làm; 75 lượt tác vụ):
  - Hoàn thành: `84,00% → 97,33%`
  - Thời gian TB: `36,4s → 24,7s`
  - Lỗi thao tác: `14 → 2` | Trợ giúp: `8 → 1`
  - Điểm SUS: `73,5 → 88,0 / 100`
- **Lời nói:**
  > *"Nhóm tổ chức thực nghiệm thực tế trên 15 người dùng mục tiêu gồm 4 học sinh, 6 sinh viên và 5 người đi làm.  
  > Ở vòng 1, tỷ lệ hoàn thành mới đạt 84% và điểm SUS là 73,5 do người dùng mới còn vướng ở trình soạn thảo Markdown kèm ảnh và trạng thái chờ duyệt của nhóm riêng tư.  
  > Sau khi bổ sung thanh công cụ Markdown kèm xem trước trực tiếp, hướng dẫn định dạng ảnh và làm rõ nhãn trạng thái nhóm kín, kết quả vòng 2 tăng vọt lên **97,33%** hoàn thành, thời gian giảm còn **24,7 giây/tác vụ** và điểm **SUS đạt 88,0/100**."*

---

## SLIDE 11 (09:15 – 10:00) | Kết luận, Hạn chế & Hướng phát triển *(Nguyễn Hữu Trí)*
- **Trên Slide:** Bảng 9.1 (đạt vượt mức 6/6 KPI), 3 hạn chế chính và 3 hướng phát triển (Elasticsearch, Load testing & Prometheus/Grafana, Mobile App).
- **Lời nói:**
  > *"Tổng kết lại, hệ thống DISCUSS đã hoàn thành và vượt ngưỡng toàn bộ 6 KPI cam kết. Nhóm cũng thẳng thắn nhìn nhận các hạn chế còn tồn tại như chưa có ứng dụng di động gốc, chưa tích hợp kiểm thử tải tự động và vòng 2 đo lại trên cùng nhóm 15 người dùng. Trong tương lai, nhóm định hướng tích hợp tìm kiếm toàn văn Elasticsearch, hệ thống giám sát Prometheus/Grafana và phát triển ứng dụng di động."*

---

## SLIDE 12 (10:00 – 10:15) | Chuyển sang Demo & Cảm ơn *(Cả hai)*
- **Trên Slide:** `Cảm ơn quý thầy cô đã lắng nghe! — Mời quý thầy cô xem phần Demo trực tiếp tại https://discuss-web.duckdns.org/`
- **Lời nói:**
  > *"Phần trình bày báo cáo của nhóm em xin phép kết thúc tại đây. Sau đây em xin phép chuyển sang phần demo trực tiếp sản phẩm (hoặc mở video demo) và rất mong nhận được câu hỏi, góp ý từ quý thầy cô trong hội đồng ạ!"*
