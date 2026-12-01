# Đề xuất thuật toán Trending và Personalized Feed cho DISCUSS

Báo cáo thiết kế kỹ thuật, đối chiếu mã nguồn tại commit `c70d4cb4`.

## 1. Mục tiêu và cơ sở lựa chọn

Trending giúp người dùng tìm bài công khai đang được cộng đồng quan tâm. Personalized Feed ưu tiên bài phù hợp với từng người, đồng thời dành chỗ cho bài mới và cộng đồng ngoài sở thích đã hình thành.

Kiến trúc đề xuất dùng ba bước Candidate Generation, Scoring và Re-ranking của Google for Developers [1]. DISCUSS dùng tín hiệu nội dung và tương tác hiện có để tính điểm trong Spring Boot. Collaborative Filtering là hướng thử nghiệm sau khi có đủ lịch sử tương tác để đánh giá.

Hacker News mô tả nguyên lý chia điểm cho một lũy thừa của tuổi bài [2]. DISCUSS áp dụng nguyên lý này với vote ròng. Các ngưỡng, công thức chuẩn hóa và trọng số dưới đây do DISCUSS đề xuất để kiểm thử.

## 2. Hiện trạng module bài viết

| Thành phần | Hiện trạng | Điểm tích hợp |
| --- | --- | --- |
| `PostController` và `PostQueryService` | `GET /posts` hỗ trợ `for-you`, `latest`, `popular`, mặc định 20 bài | Thêm chế độ Trending và điều phối bảng tin cá nhân |
| `PostSpecifications` | `popular` xếp theo vote ròng. `for-you` hiện đi theo thời gian đăng | Dùng chung điều kiện hiển thị cho lúc chọn ứng viên và khi trả từng trang |
| `PostRepository` và `PostSupport` | Đã tính vote ròng, đếm bình luận hiển thị và dựng DTO theo người xem | Tổng hợp và nạp theo lô để giảm số truy vấn mỗi trang |
| Dữ liệu sở thích | Đã có PostVote, PostSave, Comment, CommunityMember và Category qua CommunityInfo | V1 dùng Category của community làm chủ đề cấp rộng. Có thể thêm nhãn theo từng bài sau |
| `HomePage.tsx` và `usePostStore.ts` | Trang chủ tự sắp xếp, hiện 6 bài lúc đầu và dùng IntersectionObserver khi cuộn | Hiện tối đa 20 bài mỗi lượt, giữ thứ tự backend và nối theo cursor |

Mọi nguồn ứng viên áp dụng điều kiện bài `PUBLISHED`, community `ACTIVE`, và chỉ cho thành viên `ACTIVE` xem bài trong community riêng tư. Áp dụng lại điều kiện khi trả từng trang để xử lý trường hợp quyền vừa thay đổi.

## 3. Trending

Tại thời điểm tính chung t₀, xét các bài công khai đăng trong 7 ngày gần nhất. Tổng hợp vote theo ID bài. Tính tuổi theo giờ lẻ dựa trên thời điểm đăng, giới hạn thấp nhất bằng 0 và dùng cùng quy ước múi giờ cho toàn bộ bảng.

**TrendingScore = max(0, Upvotes − Downvotes) / (AgeHours + 2)^1.5**

Hằng số 2 tránh chia cho 0 và hạn chế điểm tăng quá mạnh ngay khi bài vừa đăng. Số mũ 1,5 làm điểm giảm nhanh hơn khi bài cũ đi. Hai tham số cần được đánh giá trên dữ liệu DISCUSS.

Ví dụ, bài có 20 vote ròng sau 2 giờ đạt 2,50. Bài có 100 vote ròng sau 24 giờ đạt khoảng 0,75. Bài A đứng trước dù có ít phiếu hơn. Khi điểm bằng nhau, ưu tiên nhiều bình luận `VISIBLE` hơn, rồi bài mới hơn và ID lớn hơn để có thứ tự xác định.

Scheduled job đề xuất chạy mỗi 5 phút, tính theo lô rồi lưu tối đa 500 ID có điểm dương vào snapshot trên MySQL. Chỉ công bố bảng mới sau khi ghi thành công. Nếu chạy nhiều instance, dùng khóa job và kiểm tra phiên bản công bố để bảng cũ hoàn tất muộn không ghi đè bảng mới. Redis có thể cache danh sách ID theo phiên bản. Khi bảng rỗng hoặc cũ quá 15 phút, dùng bài mới đủ quyền làm nguồn dự phòng. Bài chưa có vote dương vẫn có cơ hội qua nguồn bài mới và ô khám phá.

## 4. Hồ sơ và điểm cá nhân hóa

### 4.1. Tín hiệu sở thích

| Hành vi | Trọng số ban đầu | Cách ghi nhận |
| --- | ---: | --- |
| Tham gia community | +6 | Tính khi membership ACTIVE. Rời nhóm thì bỏ điểm cộng |
| Vote bài | UP +3, DOWN −4 | Lấy trạng thái hiện tại. Đổi hoặc gỡ vote thay thế tín hiệu cũ |
| Lưu bài | +5 | Chỉ tính khi còn lưu |
| Bình luận | +2 | Tối đa một tín hiệu VISIBLE cho mỗi người và bài |
| Xem hợp lệ | +0,5 | Bổ sung sau khi có dữ liệu xem tin cậy |
| Ẩn bài | −8 | Khi có tính năng Hide, loại bài khỏi feed và ghi tín hiệu theo tài khoản |

V1 dựng hồ sơ từ trạng thái nghiệp vụ hiện tại và xem xét tối đa 90 ngày hành vi. Tín hiệu có thời điểm dùng hệ số giảm `2^(−AgeDays/30)`. Membership là trạng thái hiện hành nên giữ trọng số đến khi người dùng rời nhóm. Gom điểm theo community và theo Category của community. Nếu dữ liệu cũ thiếu thời điểm thay đổi, ghi rõ quy ước lấy mốc thay thế khi kiểm thử.

### 4.2. Chuẩn hóa và xếp điểm

Dùng clamp để giới hạn về thang 0–100.

| Thành phần | Cách tính ban đầu |
| --- | --- |
| InterestMatch | clamp(50 + 5 × điểm Category). Nếu thiếu Category hoặc chưa có tín hiệu cho Category đó, dùng 50 |
| CommunityAffinity | clamp(50 + 5 × điểm cộng đồng) |
| ContentQuality | clamp(50 + 50 × VoteNet / (Upvotes + Downvotes + 10)). Mốc 10 hạn chế ảnh hưởng của số ít phiếu |
| Freshness | 100 × 2^(−AgeHours/48). Bài 48 giờ tuổi có 50 điểm |

**PersonalScore = 0,45 × InterestMatch + 0,25 × CommunityAffinity + 0,20 × ContentQuality + 0,10 × Freshness**

Ví dụ, bốn thành phần lần lượt là 90, 80, 60 và 50 thì điểm cuối là 77,5. Category và CommunityAffinity có thể cùng phản ánh hành vi trong một community. Khi đánh giá V1, cần so sánh với cấu hình chỉ dùng CommunityAffinity để đo giá trị bổ sung của Category. Nếu cần phân biệt Java và Spring Boot trong cùng category, bổ sung nhãn riêng theo bài.

## 5. Kiến trúc xử lý feed

```mermaid
flowchart TD
    A["Yêu cầu bảng tin"] --> B["Sinh ứng viên"]
    C["Community và Category"] --> B
    D["Trending, Popular và bài mới"] --> B
    B --> E["Khử trùng và lọc quyền"]
    E --> F["Tính điểm cá nhân"]
    F --> G["Xếp lại theo độ đa dạng"]
    G --> H["Lưu thứ tự phiên"]
    H --> I["Kiểm tra quyền và trả trang"]
```

1. **Candidate Generation.** Lấy giới hạn thử nghiệm từ community đã tham gia (100), Category có điểm dương (100), Trending (60), Popular (40) và Latest để khám phá (40). Khử trùng theo postId, lưu nguồn ứng viên để phân tích, rồi lọc trạng thái và quyền. Tài khoản chưa có lịch sử dùng Trending và Latest, có thể ưu tiên community đã tham gia.
2. **Scoring.** Tải hồ sơ người dùng và số liệu bài theo lô. Tính PersonalScore với cùng mốc thời gian. Khi bằng điểm, xếp theo thời gian đăng giảm dần rồi ID giảm dần.
3. **Re-ranking.** Ưu tiên tối đa hai bài liên tiếp cùng community khi còn ứng viên khác. Dành tối đa hai vị trí mỗi nhóm 20 bài cho bài khám phá đủ quyền và mới trong 48 giờ. Nếu thiếu ứng viên ở nguồn này, lấp bằng ứng viên tốt nhất còn lại. Bài bị ẩn sẽ được loại khi tính năng Hide được triển khai.

### API và phân trang

Đề xuất `GET /posts/feed?tab=for-you&size=20&cursor=…` cho trang chủ. Response có `content`, `nextCursor`, `hasMore` và `effectiveTab`. Giữ API phân trang hiện có cho các màn hình đã sử dụng. Trending và For You do backend xếp thứ tự, frontend nối kết quả theo cursor khi cuộn.

Lần đầu tạo phiên chứa danh sách ID đã xếp. Cursor gắn với người xem, tab và vị trí đã quét. Giới hạn thử nghiệm là 300 ID và TTL 15 phút. Lúc trả trang, backend kiểm tra lại quyền, loại ID không còn hợp lệ và quét tiếp để cố gắng đủ 20 bài. Cursor hết hạn trả 410 để tải lại từ đầu. Với Redis, lưu thứ tự ID và TTL. MySQL giữ dữ liệu nghiệp vụ và snapshot Trending. Khi không xác minh được quyền, trả lỗi thay vì trả nội dung cache.

## 6. Kế hoạch triển khai và kiểm thử

| Đợt | Đầu ra | Kiểm thử trọng tâm |
| --- | --- | --- |
| 1. Trending | Truy vấn số liệu theo lô, job và API xếp hạng | Tuổi bằng 0, vote âm, bằng điểm, bảng rỗng và bài bị xóa |
| 2. For You | Hồ sơ theo Category và community, lấy ứng viên, tính điểm và xếp lại | Tài khoản mới, thiếu Category, đổi vote, bỏ lưu, rời nhóm và đa dạng |
| 3. API cuộn và giao diện | 20 bài mỗi lượt, cursor theo phiên, thứ tự do server quyết định | Quyền bị thu hồi giữa hai trang, cursor hết hạn, đổi tab khi request cũ đang chạy |
| 4. Đo và tinh chỉnh | Ghi nhận lượt hiển thị, thử nghiệm trọng số và nguồn ứng viên | So với Latest hoặc Popular bằng cùng định nghĩa và nhóm người dùng ổn định |

## 7. Đánh giá hiệu quả

Đếm impression khi ít nhất 50% thẻ bài xuất hiện trong 1 giây, khử trùng theo phiên và bài. Gắn tab, phiên bản thuật toán và vị trí để phân tích. CTR là số impression dẫn đến mở bài chia cho tổng impression. Engagement Rate, Save Rate và Hide Rate dùng cùng mẫu số, với tử số là số impression dẫn đến hành vi tương ứng. Đo diversity bằng số community khác nhau trên mỗi 20 vị trí và freshness bằng tỷ lệ impression của bài không quá 48 giờ tuổi.

So sánh riêng tài khoản mới và tài khoản có lịch sử. Xem đồng thời CTR, tương tác, tỷ lệ ẩn, độ mới, độ đa dạng và độ trễ p95 trước khi chọn cấu hình. Các ngưỡng trên là điểm xuất phát cho thử nghiệm. Báo cáo này mô tả thiết kế, chưa có số liệu nghiệm thu thuật toán.

## Tài liệu tham khảo

1. [Google for Developers — Recommendation systems overview](https://developers.google.com/machine-learning/recommendation/overview/types)
2. [Hacker News FAQ — How are stories ranked?](https://news.ycombinator.com/newsfaq.html)
3. Mã nguồn DISCUSS tại commit `c70d4cb4`. Đối chiếu PostController, PostQueryService, PostSpecifications, PostRepository, PostSupport, CommunityInfo, Category, HomePage và usePostStore.
