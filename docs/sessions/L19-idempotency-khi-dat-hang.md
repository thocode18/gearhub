# L19 — Idempotency khi đặt hàng

## Thông tin

- Trạng thái `DONE`, hoàn thành ngày 07/12/2026.
- Bắt đầu và cập nhật ngày 07/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `8f5a22d` khi bắt đầu.
- Mục tiêu và đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học).

## Phạm vi và kiến thức cần ôn

- Nhận diện lượt đặt hàng được gửi lại khi trình duyệt mất kết nối, đối chiếu vòng đời key ở frontend với việc xử lý ở backend GearHub.
- Tiếp nối [L18](L18-checkout-transaction-canh-tranh-ton-kho.md). Người học đã vẽ thứ tự khóa và rollback, bổ sung phép kiểm số đơn cho ca hai khách mua chiếc cuối.

## Từ bài toán đến giải pháp

- Khách bấm **Đặt hàng**. Server đã tạo đơn nhưng trình duyệt mất kết nối trước khi nhận mã đơn. Người học chọn hiển thị đặt hàng thành công khi thử lại. Qua review, tiêu chí được cụ thể hóa thành mở đúng đơn ban đầu và chỉ giữ tồn một lần.
- [CartView.vue](../../frontend/src/views/CartView.vue#L76) giữ key khi gửi lại cùng nội dung trong một lần mở trang. Khi nhận được `order.id`, frontend mở chi tiết đơn. Request có nội dung thay đổi được gắn key mới. Nếu kết quả lượt cũ còn chưa rõ, phương án đã thảo luận là thử lại bằng key và nội dung ban đầu để xác nhận đơn cũ trước khi xử lý yêu cầu đổi địa chỉ.
- [OrderService.checkout](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L40) khóa dòng tài khoản trước khi tra đơn theo cặp tài khoản và key. Hash được tính từ nội dung đã chuẩn hóa, gồm địa chỉ, phương thức thanh toán, coupon và danh sách SKU kèm số lượng. Hash khớp thì trả chi tiết đơn đã lưu trước bước giữ tồn. Hash khác thì trả `409 KEY_REUSED`.
- Khi hai request cùng tài khoản đến đồng thời, B đợi A kết thúc transaction. Nếu A commit, B lấy được khóa dòng tài khoản và thấy đơn của A. Cùng nội dung thì B nhận cùng mã đơn. PostgreSQL còn ràng buộc [`UNIQUE(account_id,idempotency_key)`](../../backend/src/main/resources/db/migration/V1__core.sql#L51) để bảo đảm cặp này chỉ xuất hiện một lần trong bảng đơn.

## Kết quả học và bài làm

- Người học dự đoán đúng khách thấy đặt hàng thành công sau khi thử lại. Với ca đổi địa chỉ, ban đầu người học giả sử mất kết nối đồng nghĩa đơn chưa được tạo. Qua ví dụ, trợ giảng đối chiếu ca server đã commit và làm rõ địa chỉ là một phần của nội dung được so sánh.
- Trong ca đồng thời, người học xác định đúng B phải đợi A commit, sau đó ban đầu dự đoán B nhận `KEY_REUSED`. Sau khi đối chiếu ba lượt gọi trong test, người học giải thích lượng giữ tồn vẫn là một chiếc vì A và B gửi cùng nội dung. Trợ giảng làm rõ B lấy được khóa dòng tài khoản sau A và trả lại mã đơn cũ cho trình duyệt. Nhánh trả đơn kết thúc trước bước giữ tồn.
- Người học tự bổ sung ba assertion trong [`CommerceIT.idempotencyRetryAndChangedPayload`](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java#L185). Sau khi được gợi ý giữ đối tượng `Problem` do `assertThrows` trả về, người học chuyển sang đọc đúng `problem.status` và `problem.code`, sửa giá trị mong đợi từ chuỗi `"409"` thành số `409`, và kiểm tra `reserved()` vẫn bằng `1` sau lỗi. Hai assertion có sẵn kiểm tra cùng mã đơn và giữ một chiếc sau lượt gửi lại thành công.

## Bài tập và điều kiện hoàn thành

- [x] Chốt hành vi thử lại và đối chiếu vòng đời key qua checkout GearHub.
- [x] Kiểm chứng gửi lại cùng key, đổi nội dung cùng key và giải thích vì sao chỉ một đơn được tạo khi hai yêu cầu đến đồng thời, qua review có hướng dẫn.
- [x] Tự viết một phần test Java, review diff và kiểm chứng trên PostgreSQL test riêng.
- [x] Cập nhật ghi chú và tiến độ theo bằng chứng thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `8f5a22d` trước khi ghi tài liệu. | Quan sát local ngày 07/12. |
| Chạy `mvn.cmd -B -ntp -o '-Dit.test=CommerceIT#idempotencyRetryAndChangedPayload' verify` sau khi nạp `scripts/use-tools.ps1` | Bản đầu thất bại vì assertion đọc trạng thái đơn `PLACED` khi mong đợi số `409`. Bản đã sửa đạt 1/1 CommerceIT và 7/7 PricingTest, `BUILD SUCCESS`. | PostgreSQL 17.6, database riêng `gearhub_test`. Hai lần chạy đều dừng cụm test sau khi Maven kết thúc. |
| Đối chiếu `javap -c -p` với test Java đã sửa | Bytecode dùng số `409`, đọc `Problem.status` và `Problem.code`, gọi `reserved()` sau assertion lỗi. | Xác nhận bản thực thi chứa phần người học sửa. |
| `git diff --check` | Báo một dấu cách cuối dòng trong assertion giữ tồn cuối cùng. | Kết quả logic của test đã đạt. |

## Câu hỏi và việc còn dở

- Kiểm thử L19 đi qua `OrderService` với các lượt gửi tuần tự. Ca đồng thời được review qua transaction và ràng buộc PostgreSQL. Hành vi UI được đối chiếu qua mã nguồn.

## Quyết định / phát hiện cần giữ

- Timeout làm kết quả lượt đặt chưa rõ với trình duyệt. Giữ key và nội dung ban đầu để lần gửi lại có thể lấy đúng đơn.
- `Idempotency-Key` nhận diện lượt đặt. Khóa dòng tài khoản ở PostgreSQL điều phối thứ tự xử lý. `order.id` là mã đơn mà frontend nhận và dùng để mở trang chi tiết.

## Điểm tiếp tục

- Đã chốt L19 và cập nhật [bảng tiến độ](../../PROGRESS.md). Bàn giao session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 07/12/2026 — Mở bài L19 từ bàn giao L18, chuyển `IN_PROGRESS` và đặt tình huống thử lại sau mất kết nối.
- 07/12/2026 — Review vòng đời key và ba ca checkout. Người học sửa test Java sau review, kiểm chứng trên PostgreSQL test riêng và tóm tắt ca cùng nội dung. Chốt `DONE` theo PLAN.
