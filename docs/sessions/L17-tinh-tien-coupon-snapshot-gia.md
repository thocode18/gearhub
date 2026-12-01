# L17 — Tính tiền, coupon và snapshot giá

## Thông tin

- Trạng thái `DONE`. Review đạt ngày 01/12/2026.
- Bắt đầu 30/11/2026, cập nhật 01/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `69bc875` khi bắt đầu.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học).

## Phạm vi và kiến thức cần ôn

- Giá khi checkout, tiền hàng, điều kiện coupon, tiền giảm, phí giao hàng, tổng phải trả và giá đã chốt trong đơn.
- Ôn phép tính với số nguyên VND và làm tròn từ [L11](L11-java-unit-test-coverage.md). Tiếp nối bước kiểm tra lại dữ liệu khi checkout từ [L16](L16-gio-hang-dia-chi.md).

## Từ bài toán đến giải pháp

- Khách cần biết số tiền sẽ trả trước khi xác nhận đặt đơn. Khách thấy một SKU giá 500.000 ₫ trong giỏ. Giá danh mục tăng lên 550.000 ₫ trước khi khách gửi yêu cầu đặt đơn.
- Người học chọn giữ giá 500.000 ₫ cho lần đặt này. Theo đề xuất của người học, màn hình trước khi bấm đặt hàng hiển thị đơn giá 500.000 ₫ và thông báo đặt hàng thành công hiển thị lại đơn giá đã chốt.

## Kết quả học và bài làm

Sau khi trợ giảng diễn đạt lại tình huống bằng ví dụ mua chuột máy tính, người học tự chọn giữ mức giá khách đã thấy trong giỏ.

Người học tự tính đúng tiền giảm 50.000 ₫ và tổng phải trả 480.000 ₫ cho một con chuột giá 500.000 ₫, mã giảm 10% tiền hàng và phí giao hàng 30.000 ₫.

Ban đầu người học chọn hiển thị 600.000 ₫ trên đơn cũ. Sau ví dụ phân biệt xem lại đơn và mua lần nữa, người học chốt đơn cũ giữ 550.000 ₫ và lần mua mới áp dụng 600.000 ₫.

Người học dự đoán đúng ca dưới mức tối thiểu và giải thích so 600.000 ₫ tiền hàng với 620.000 ₫, bỏ phí giao hàng khỏi phép so sánh.

Người học giải thích đúng mã vẫn còn một lượt vì lần đặt bị từ chối trước khi dùng mã.

Trong khung test do trợ giảng chuẩn bị, người học tự thêm `assertThrows(Problem.class, ...)` cho lần checkout và `assertEquals(0, used)` sau khi đọc lại coupon. Hai phép kiểm đạt. Phép kiểm đầu xác nhận kiểu ngoại lệ, còn thông điệp cụ thể về ngưỡng tiền hàng chưa được kiểm tra.

## Bài tập và điều kiện hoàn thành

Ở câu review cuối, người học chọn 500.000 ₫ từ giỏ hàng khi đề bài nêu server đã lưu giá cam kết cho khách. Theo chính sách này, server đọc giá đã lưu cho đúng khách và SKU rồi ghi vào dòng đơn. GearHub hiện đọc giá SKU trong danh mục lúc checkout.

Với mã giảm 10% trên 100.009 ₫, người học áp dụng quy tắc làm tròn xuống và trả lời đúng 10.000 ₫. Đã đối chiếu với `PricingTest.percentageRoundsDown`.

- [x] Giải thích quy tắc giá trước khi tạo đơn và cách giữ giá đã chốt của đơn.
- [x] Tự tính tổng một đơn có coupon và phí giao hàng.
- [x] Kiểm chứng ca coupon không hợp lệ và ca server tự tính tiền khi request chứa giá do client gửi.
- [x] Tự viết hoặc mở rộng một test nghiệp vụ, review diff và kiểm chứng kết quả.
- [x] Cập nhật ghi chú và tiến độ theo bằng chứng.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `69bc875` trước khi ghi tài liệu. | Quan sát local ngày 30/11. |
| Đọc AGENTS, PLAN, PROGRESS, hướng dẫn session, mẫu ghi chú và bàn giao L16 | Xác nhận L16 đã `DONE` và đầu ra của L17. | Đối chiếu tài liệu. Chưa chạy test L17. |
| Đọc [OrderService.checkout](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L83) | Server đọc giá SKU khi đặt đơn, nhân với số lượng rồi cộng vào tiền hàng. Khi tạo dòng đơn, server ghi giá vừa đọc vào `order_items.unit_price`. | Đối chiếu mã nguồn ngày 01/12. |

## Câu hỏi và việc còn dở

- Đã review đủ đầu ra L17. Việc triển khai chính sách giữ giá trong giỏ là một đề xuất sản phẩm.

## Quyết định và phát hiện cần giữ

- Với con chuột đã thấy ở giá 500.000 ₫, khách vẫn được mua ở mức đó khi giá danh mục vừa tăng lên 550.000 ₫. Đây là hành vi người học muốn cho tình huống này. Thời hạn giữ giá vẫn để mở.

## Điểm tiếp tục

- Bàn giao kết quả L17 cho session chính. Lần đầu người học chọn 1 ₫ do trình duyệt gửi. Sau giải thích, người học đề xuất lưu giá phía server và xác định đúng nguồn giá trong ví dụ giữ giá.

## Nhật ký các buổi

- Khi review làm tròn, diff local có thêm chữ `Sẻ` trước chuỗi SQL trong OrderService.java. Thay đổi này làm sai cú pháp Java. Kết quả test 01/12 bên dưới thuộc lần chạy trước đó.
- Khi chốt bài, `git diff` của OrderService.java đã rỗng. Bằng chứng chạy test là lần kiểm chứng trên database riêng ngày 01/12.

- 30/11/2026 — Mở bài L17 theo bàn giao L16, chuyển `IN_PROGRESS`. Chờ người học chốt cách xử lý khi giá SKU tăng trước lúc đặt đơn.
- 01/12/2026 — Người học chọn giữ giá khách đã xem. Tiếp tục với thời điểm hiển thị giá ở bước đặt hàng.
- 01/12/2026 — Người học chọn hiển thị đơn giá ở cả hai chỗ. Chuyển sang bài tính tay với mã giảm giá và phí giao hàng.
- 01/12/2026 — Review đạt phần tính tay. Chuyển sang phân biệt giá server đọc khi checkout và đơn giá đã lưu trên đơn.
- 01/12/2026 — Người học phân biệt được giá trên đơn cũ và giá mua mới sau gợi ý. Tiếp tục với điều kiện áp dụng mã giảm giá.
- 01/12/2026 — Đối chiếu câu trả lời về ngưỡng coupon với điều kiện `subtotal < minimum`. Đọc `CommerceIT.couponMinimumAndLastUseAreEnforced`: test dùng mã thành công rồi thử lại khi đã hết lượt. Có thể bổ sung trường hợp tiền hàng dưới ngưỡng dù cộng phí giao hàng thì vượt ngưỡng. Chưa chạy test.
- 01/12/2026 — Người học dự đoán đúng mã còn một lượt. Trợ giảng cung cấp khung chuẩn bị dữ liệu, giao người học viết phần kiểm tra lỗi và lượt đã dùng.
- 01/12/2026 — Trợ giảng đã thêm khung `belowMinimumDoesNotUseCoupon` vào CommerceIT.java. Người học tiếp tục ở TODO 1 và TODO 2. Dòng `fail` tạm thời đánh dấu bài tập đang dở. Chưa chạy test này.
- 01/12/2026 — Review diff hai assertion. Sau khi nạp `scripts/use-tools.ps1`, chạy `mvn.cmd -B -ntp -o '-Dit.test=CommerceIT#belowMinimumDoesNotUseCoupon+couponMinimumAndLastUseAreEnforced+forgedPriceDoesNotChangeServerTotal' verify` trong backend trên database riêng `gearhub_test` của cụm PostgreSQL 17.6 mới tạo. Failsafe đạt 3/3, Surefire đạt 7/7 PricingTest, BUILD SUCCESS. Đã dừng cụm test. Đối chiếu bytecode bằng `javap` xác nhận có cả hai assertion của người học.
- 01/12/2026 — Review cuối đạt qua tình huống giá đã cam kết, kết hợp phần tính tay, làm tròn và ca kiểm thử do người học mở rộng. Chuyển `DONE`.
