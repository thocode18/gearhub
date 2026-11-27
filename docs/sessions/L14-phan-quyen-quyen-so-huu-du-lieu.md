# L14 — Phân quyền và quyền sở hữu dữ liệu

## Thông tin

- Trạng thái `DONE`.
- Ngày bắt đầu và hoàn thành 27/11/2026 (Asia/Bangkok).
- Session L14 trong `D:\Project\gearhub`, nhánh `main`, HEAD `c247236` khi mở bài.
- Theo [PLAN](../../PLAN.md), người học giải thích quyền theo vai trò và chủ sở hữu, rồi chứng minh bằng bài kiểm thử hồi quy rằng một khách không thể đọc hoặc hủy đơn của khách khác.

## Phạm vi và kiến thức cần ôn

- [L13](L13-jwt-refresh-thu-hoi-phien.md) ghi nhận người học đã quan sát JWT và cookie, thử thu hồi một phiên và giải thích vì sao JWT còn hạn vẫn có thể bị từ chối.
- L14 theo dõi cách `BearerFilter` xác lập danh tính, `SecurityConfig` kiểm tra vai trò, và `OrderController` truyền danh tính từ `Actor` để `OrderService` kiểm tra chủ sở hữu đơn. Đối chiếu các tình huống trả `401`, `403` và `404` sau khi người học dự đoán.

## Kết quả học và bài làm

- Người học dự đoán đúng rằng An xem và hủy được đơn COD đủ điều kiện vì là chủ đơn, Bình bị từ chối, và cả hai đều bị từ chối ở API danh sách đơn nhân viên vì có vai trò `CUSTOMER`.
- Trợ giảng nối dự đoán với các lớp kiểm tra trong mã nguồn và giải thích mã `401`, `403`, `404`. Người học chọn mở rộng request GET của Bình trong `CommerceIT.otherCustomerCannotReadOrCancelOrder`.
- Sau gợi ý lưu phản hồi và đọc JSON bằng `db.object`, người học tự viết hai assertion cho `code = NOT_FOUND` và việc phản hồi thiếu trường `items`. Ca test cũng kiểm tra từ chối hủy đơn và gọi API nhân viên. Trợ giảng review và chạy ca test. [CommerceIT.java](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java)
- Khi review cuối bài, người học giải thích đúng rằng Bình nhận `404` khi xem đơn của An vì Bình không sở hữu đơn, và nhận `403` khi gọi API nhân viên vì `CUSTOMER` thiếu vai trò `STAFF` hoặc `ADMIN`.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích được quyền theo vai trò, quyền theo chủ sở hữu và mã HTTP tương ứng trong GearHub.
- [x] Tự chọn một cách mở rộng có ý nghĩa cho `CommerceIT.otherCustomerCannotReadOrCancelOrder` và viết kiểm thử dựa trên fixture có sẵn.
- [x] Chạy và review kiểm thử trên database test riêng, ghi lệnh đã chạy và kết quả.
- [x] Cập nhật ghi chú và tiến độ sau review.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git worktree list`, `git log -1 --oneline` | Working tree sạch trên `main` tại `c247236` khi mở bài. | Quan sát local ngày 27/11. |
| Đọc các lớp liên quan, `CommerceIT.otherCustomerCannotReadOrCancelOrder` và mục Kiểm thử trong [README](../../README.md) | Xác định đường đi của request và kỳ vọng trong test có sẵn. | Đối chiếu mã nguồn. Chưa chạy integration test. |
| `psql` qua loopback ở lần chuẩn bị đầu tiên | Sandbox từ chối kết nối. Maven chưa chạy ở lần này. | Đã dừng cụm PostgreSQL thử nghiệm rồi thử lại với quyền kết nối loopback. |
| Nạp `scripts/use-tools.ps1`, trỏ `TEST_DATABASE_URL` vào database `gearhub_test` trong cụm PostgreSQL portable mới tạo, rồi chạy `mvn.cmd -B -ntp -o '-Dit.test=CommerceIT#otherCustomerCannotReadOrCancelOrder' verify` trong `backend` | `BUILD SUCCESS`. Failsafe chạy 1 ca, 0 lỗi, 0 thất bại, 0 bỏ qua. Surefire chạy 7 ca `PricingTest` và đều đạt. | Chỉ chạy ca tích hợp được chọn. Đã đối chiếu bytecode có các kiểm tra JSON mới và dừng cụm PostgreSQL thử nghiệm sau khi chạy. |

## Câu hỏi và việc còn dở

- Đã review đủ đầu ra theo PLAN.

## Quyết định / phát hiện cần giữ

- Dùng fixture có sẵn và database test riêng theo hướng dẫn trong [README](../../README.md). Người học chọn yêu cầu bổ sung và tự viết test trước khi review.

## Điểm tiếp tục

- Bàn giao kết quả L14 cho session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 27/11/2026 — Mở L14 từ kết quả L13, chuẩn bị tình huống dự đoán và đối chiếu mã nguồn. Trạng thái `IN_PROGRESS`.
- 27/11/2026 — Người học dự đoán đúng và tự mở rộng phần GET sau khi được gợi ý. Ca tích hợp đã đạt trên PostgreSQL thử nghiệm riêng. Chờ review lời giải thích về hai mã lỗi.
- 27/11/2026 — Người học giải thích đúng sự khác nhau giữa `404` và `403` với cùng phiên hợp lệ. Đủ đầu ra theo PLAN, chuyển `DONE`.
