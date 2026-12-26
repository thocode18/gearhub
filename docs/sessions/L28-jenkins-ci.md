# L28 — Jenkins CI và kiểm tra chất lượng

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 24/12/2026 / 26/12/2026
- Session: GearHub — L28
- D:\Project\gearhub, main, a0a2566
- Mục tiêu theo [PLAN](../../PLAN.md): chạy build/test trên Jenkins thật, tạo test lỗi làm job đỏ rồi sửa lại xanh.

## Phạm vi và kiến thức cần ôn

Kế thừa unit test L11 và build image L27. Tìm hiểu điều kiện đạt, thứ tự stage và báo cáo lỗi.

## Từ bài toán đến giải pháp (từ L16)

Khách chỉ được giảm giá khi đơn đạt ngưỡng. Người học chọn chặn phát hành khi unit test phát hiện tính sai tiền, giữ phiên bản đang phục vụ. Chạy unit test sớm để tránh build image vô ích. Maven trả mã lỗi đủ để Jenkins dừng stage và bỏ qua các stage sau. Thu báo cáo JUnit trong `post/always` để đọc cả khi job đỏ.

## Kết quả học và bài làm

- Người học tự dựng controller Docker local và agent Linux nhãn `gearhub-linux` qua WebSocket trên mạng `gearhub-ci`. Tự thêm Python 3 vào Dockerfile, kiểm tra JDK 21, Node 24, Docker CLI và quyền nhóm socket. Job `gearhub-agent-check` #1 chạy bằng jenkins, Python 3.13.5 và Docker Client/Server 29.10.2, SUCCESS theo log người học gửi.
- Người học dùng `git archive` và `docker cp` đưa bản sao backend vào agent. Tự viết và sửa stage trong [gearhub-pricing-lab](http://127.0.0.1:8081/job/gearhub-pricing-lab/) theo hướng dẫn, review từng dòng thay đổi qua chat. Mỗi lượt dọn workspace rồi giải nén lại từ `/tmp/backend-l28.tar`. Bài làm nằm trong Jenkins local và thư mục cá nhân `gearhub-ci-lab`. Phạm vi chạy là backend.
- Đối chiếu [Jenkinsfile](../../Jenkinsfile) và [pom.xml](../../backend/pom.xml). Người học giải thích đúng `package` tạo JAR trước integration test, `verify` kiểm tra kết quả Failsafe. Frontend dùng chuỗi npm với `&&`, lỗi TypeScript khiến Vitest chưa chạy. Người học đọc đúng expected/actual, phân biệt lỗi môi trường với lỗi assertion và giải thích vì sao cần kiểm tra đúng ca liên quan trước phát hành.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích điều kiện đạt và đối chiếu Jenkinsfile với Maven, npm.
- [x] Chuẩn bị Jenkins local và agent, tự sửa hoặc viết một stage, review thay đổi qua chat.
- [x] Chạy build/test thật, tự tạo test lỗi trong phạm vi riêng, đọc log và sửa để job xanh lại.
- [x] Review và ghi bằng chứng từng lượt chạy.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short`, `git diff HEAD -- compose.yaml` | Cây làm việc sạch trước khi mở bài | Có healthcheck và điều kiện chờ backend healthy trong Compose |
| #1 `sh mvnw -B -ntp -Dtest=PricingTest test` | SUCCESS 7/7 | Mốc ban đầu |
| #2 thêm `sed` thay số đầu tiên trên dòng 27 từ 50000 thành 100000 | FAILURE 1/7 thất bại | `discountCannotExceedSubtotal` mong đợi 100000, thực tế 50000. Người học tự sửa kỳ vọng trên bản sao |
| #3 bỏ dòng sed và chạy lại | SUCCESS 7/7 | Khôi phục từ gói gốc, giữ đúng giới hạn giảm giá |
| #5 `sh mvnw -B -ntp package` | SUCCESS 7/7 | Console ghi Building jar trong backend/target |
| #6 `unset TEST_DATABASE_URL && sh mvnw -B -ntp verify` | FAILURE, CommerceIT 29 errors | Agent không kết nối được Ryuk, Spring không khởi tạo được context |
| #7 thêm `TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal` | SUCCESS 35 đạt, 1 bỏ qua | XML xác nhận Ryuk hoạt động, thiếu TEST_ELASTIC_URL |
| [#8](http://127.0.0.1:8081/job/gearhub-pricing-lab/8/testReport/) thêm `TEST_ELASTIC_URL=http://gearhub-elastic-l28:9200` | SUCCESS 36/36, 0 bỏ qua | XML agent và Jenkins xác nhận 7 PricingTest và 29 CommerceIT. Ca realElasticsearchIndexesVietnameseAndToleratesTypos đạt trong 3,451 giây |

Khi chốt bài, trợ giảng đọc lại build.xml trên controller và log #5, #6 qua docker exec. Lịch sử lưu lượt đóng gói và lỗi Ryuk ở #5 và #6, trong chat trước đó gọi là #4 và #5. Thiếu bản ghi #4 trên controller. Kết quả #7 và #8 đã đối chiếu XML trong buổi thực hành. Chốt bài dùng báo cáo đã lưu.

## Câu hỏi và việc còn dở

Đã giải đáp câu hỏi mở bài và kiểm chứng ca Elasticsearch từng bị bỏ qua. Đủ tiêu chí L28. Chưa chạy toàn bộ Jenkinsfile đa nhánh hay triển khai staging.

## Quyết định / phát hiện cần giữ

L21 giữ PAUSED đến khi có staging HTTPS sau L29.

## Điểm tiếp tục

Bàn giao L29 — VPS staging, Nginx và HTTPS. Khi chạy lại lab sau khi tạo lại agent, cần chép lại gói backend vào /tmp và kiểm tra Elasticsearch trên mạng gearhub-ci.

## Nhật ký các buổi

- 24/12/2026 — Mở bài sau L27 DONE. Chưa chạy job Jenkins.
- 26/12/2026 — Review đạt phần giải thích và thực hành Jenkins thật, gồm xử lý lỗi Ryuk và chạy lại với Elasticsearch 9.1.0 riêng. Người học yêu cầu chốt L28, cập nhật DONE.
