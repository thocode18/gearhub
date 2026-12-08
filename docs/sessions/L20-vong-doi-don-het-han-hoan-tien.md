# L20 — Vòng đời đơn, hết hạn và hoàn tiền mô phỏng

## Thông tin

- Trạng thái `DONE`, hoàn thành ngày 08/12/2026.
- Bắt đầu và cập nhật ngày 08/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `6bde6e0` khi bắt đầu.
- Mục tiêu theo [PLAN](../../PLAN.md#danh-sách-bài-học) là mô hình hóa riêng trạng thái đơn và thanh toán, rồi demo hủy đơn, giải phóng kho và thanh toán trễ.

## Phạm vi và kiến thức cần ôn

- Vòng đời của đơn online và khoản thanh toán khi có hủy, hết hạn hoặc thông báo đã thu tiền đến trễ.
- Nối tiếp [L18](L18-checkout-transaction-canh-tranh-ton-kho.md) về giữ tồn và transaction, cùng [L19](L19-idempotency-khi-dat-hang.md) về lượt gửi lại và kiểm tra lượng giữ tồn.

## Từ bài toán đến giải pháp

- Đơn online hết hạn, kho đã nhả chiếc chuột cuối cùng và khách khác vừa đặt chiếc đó. Sau đó cổng thanh toán báo đã thu tiền của đơn đầu tiên. Cửa hàng nên xử lý đơn đầu tiên thế nào?
- Sau khi người học chốt hành vi, lập bảng chuyển trạng thái cho hủy, hết hạn và thanh toán đến trễ. Ghi kết quả mong đợi cho đơn, thanh toán và tồn kho của từng ca.
- Đối chiếu bảng với GearHub, xác định ranh giới transaction và cách giữ nhất quán khi tác vụ hết hạn và thông báo thanh toán chạy gần nhau.
- Người học tự viết một phần logic hoặc assertion cho một ca có ý nghĩa, sau đó review diff và kiểm chứng trên PostgreSQL test riêng.

## Kết quả học và bài làm

- Người học chọn thông báo cho khách về tình trạng đơn đầu tiên, sau đó trả lại khoản tiền đã thu.
- Người học dự đoán đơn vẫn hết hạn, cổng đã thu tiền và đơn giữ 0 chiếc. Sau khi phân biệt khoản thu đã xảy ra với tiến độ hoàn tiền, người học hoàn thành bảng nghiệp vụ sau.

| Sự kiện | Trạng thái đơn | Trạng thái thanh toán | Số chiếc đơn giữ |
|---|---|---|---:|
| Khách hủy đơn online còn hạn khi chưa thu tiền | Đã hủy | Chưa thanh toán | 0 |
| Tác vụ xử lý đơn quá hạn khi chưa thu tiền | Hết hạn | Chưa thanh toán | 0 |
| Cổng báo thu tiền sau khi đơn hết hạn và GearHub ghi nhận cần hoàn | Hết hạn | Chờ hoàn tiền | 0 |

- Khi lần theo ca tác vụ hết hạn lấy khóa trước, người học dự đoán `settle()` có thể đọc đơn của khách thứ hai. Đã đối chiếu với `payments.order_id`: callback khóa và đọc đơn đầu tiên, thấy `EXPIRED` sau khi tác vụ commit, ghi nhận khoản thu cần hoàn và không thay đổi lượng giữ tồn của SKU.
- Trong [ca `latePaymentAfterExpiryKeepsSecondBuyersReservation`](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java#L250), trợ giảng cung cấp khung dựng dữ liệu và tên hai trạng thái theo yêu cầu. Người học tự viết ba assertion cho `EXPIRED`, `REFUND_REQUIRED` và tổng `reserved() = 1`. `stock = 1` cùng việc B checkout thành công sau khi A hết hạn xác nhận chiếc cuối đã được nhả. Phép kiểm cuối xác nhận callback của A giữ nguyên lượng giữ tồn của SKU sau lượt checkout của B.
- Ở chiều callback đúng hạn commit trước, người học dự đoán đúng tác vụ hết hạn bỏ qua đơn dù đã qua `expires_at`. Qua đối chiếu mã nguồn, `settle()` đặt `orders.status=PLACED` và `orders.payment_status=PAID` trong cùng transaction. Tác vụ lọc theo `orders.status=PENDING_PAYMENT` cùng điều kiện quá hạn, nên đơn `PLACED` không được chọn.

## Bài tập và điều kiện hoàn thành

- [x] Phân biệt được trạng thái đơn và thanh toán qua bảng chuyển trạng thái và review có hướng dẫn.
- [x] Hoàn thành bảng chuyển trạng thái cho hủy, hết hạn và thanh toán đến trễ.
- [x] Demo hủy, giải phóng kho và thanh toán trễ qua test tích hợp. Đã review phần người học tự làm và kiểm chứng trên PostgreSQL test riêng.
- [x] Cập nhật ghi chú và [tiến độ](../../PROGRESS.md) theo kết quả thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git log -7 --oneline` | Working tree sạch trên `main` tại `6bde6e0` trước khi mở bài. | Quan sát local ngày 08/12. |
| `git show --format= HEAD -- backend/src/test/java/dev/gearhub/commerce/CommerceIT.java` | Commit đã chứa các assertion L19 về `409`, `KEY_REUSED` và lượng giữ tồn sau lỗi. | Đối chiếu mã nguồn local. Kết quả test L19 xem ở ghi chú L19. |
| Đọc `OrderService` và các ca `CommerceIT` liên quan | Đối chiếu bảng của người học với ba cột trạng thái và đường đi của tồn kho trong GearHub. | Review mã nguồn. |
| Nạp `scripts/use-tools.ps1`, chạy `mvn.cmd -f backend/pom.xml -B -ntp -o '-Dit.test=CommerceIT#latePaymentAfterExpiryKeepsSecondBuyersReservation+latePaymentRequiresRefundWithoutReservation+expirationJobReleasesOnlyOnce+lateSuccessAfterCustomerCancellationIsRefundedOnce+callbackDuplicatesCannotDoubleCharge' verify` | `BUILD SUCCESS`, 5/5 CommerceIT được chọn và 7/7 PricingTest đạt. | Cụm PostgreSQL 17.6 riêng, database `gearhub_test`, đã dừng sau kiểm thử. Lần đầu sandbox chặn Java kết nối loopback trước khi Maven chạy. |
| Đọc báo cáo XML Failsafe và đối chiếu `javap -c -p` | Báo cáo xác nhận ca mới có chạy. Bytecode chứa cả ba assertion của người học. | Ca mới kiểm tra thứ tự job hết hạn hoàn tất → B checkout → callback của A. Thứ tự khóa khi hai transaction chồng nhau được review qua mã nguồn. |

## Câu hỏi và việc còn dở

- Đã giải đáp ý nghĩa của `reserved()` trong test. Hàm đọc tổng lượng giữ của SKU. Giá trị `1` sau callback là chiếc B đã giữ sau khi A hết hạn.

## Quyết định / phát hiện cần giữ

- [`transition`](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L167) hủy đơn online đang chờ thanh toán, nhả tồn và giữ `orders.payment_status=PENDING`. [`expire`](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L266) nhả tồn và đặt cả `orders.status` lẫn `orders.payment_status` thành `EXPIRED`. `payments.status` vẫn `PENDING` sau hai thao tác này nếu chưa có kết quả thanh toán.
- [`settle`](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L203) ghi `payments.status=PAID` khi cổng báo thành công. Với đơn đã hết hạn, đơn giữ `EXPIRED`, `orders.payment_status` thành `REFUND_REQUIRED` và GearHub ghi thông báo chờ hoàn. [`refund`](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L246) chuyển sang `REFUNDED` và ghi audit `REFUND_SIMULATED`.
- `expireOrders()` và `settle()` cập nhật qua transaction riêng, cùng khóa dòng `orders` trước khi xử lý dữ liệu liên quan. Nếu callback khóa được đơn đang chờ nhưng đã quá hạn, nó gọi `expire()` ngay trong transaction của mình.

## Điểm tiếp tục

- Đã chốt L20 và cập nhật [bảng tiến độ](../../PROGRESS.md). Bàn giao session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 08/12/2026 — Mở bài L20 ở trạng thái `IN_PROGRESS` và đặt tình huống thanh toán đến trễ.
- 08/12/2026 — Người học chọn thông báo tình trạng đơn cho khách và hoàn tiền. Chuyển sang bước mô hình hóa trạng thái.
- 08/12/2026 — Người học hoàn thành bảng ba tình huống. Đã đối chiếu với mã nguồn và chuyển sang phân tích cạnh tranh giữa job hết hạn và callback.
- 08/12/2026 — Đã làm rõ dòng đơn được khóa dựa trên `paymentId` của A. Chọn bài tập kiểm tra khoản thu trễ khi khách B đã giữ chiếc cuối.
- 08/12/2026 — Người học hoàn thành ba assertion. Review diff và kiểm chứng đạt 5/5 ca tích hợp được chọn, 7/7 unit test. Tiếp tục review chiều callback đúng hạn trước khi chốt.
- 08/12/2026 — Người học dự đoán đúng kết quả khi thanh toán đúng hạn commit trước. Đã đối chiếu điều kiện `PENDING_PAYMENT` của tác vụ hết hạn. Chờ người học chốt bài.
- 08/12/2026 — Người học chốt bài sau khi hỏi về `reserved()`. Đối chiếu đầu ra với PLAN và xác nhận lại báo cáo Maven đã lưu. Chuyển L20 sang `DONE`.
