# L18 — Checkout, transaction và cạnh tranh tồn kho

## Thông tin

- Trạng thái `DONE`, hoàn thành ngày 04/12/2026.
- Bắt đầu ngày 03/12/2026, cập nhật ngày 04/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `ec184f0` khi bắt đầu.
- Mục tiêu và đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học).

## Phạm vi và kiến thức cần ôn

- Kiểm tra và giữ tồn khi checkout đồng thời, thứ tự khóa khi có nhiều SKU và rollback khi checkout thất bại.
- Tiếp nối việc kiểm tra tồn tại checkout trong [L16](L16-gio-hang-dia-chi.md) và hai assertion do người học viết cho ca coupon dưới ngưỡng trong [L17](L17-tinh-tien-coupon-snapshot-gia.md).

## Từ bài toán đến giải pháp

- Kho còn một con chuột. An và Bình đều đã thêm nó vào giỏ và cùng bấm **Đặt hàng**. Tiêu chí chấp nhận do người học chốt là một đơn thành công, khách còn lại nhận thông báo hết hàng và số lượng còn có thể bán bằng 0 sau khi cả hai nhận phản hồi.
- Vẽ thứ tự đọc, giữ tồn và commit của hai transaction. Đối chiếu với checkout thực tế để xác định chỗ cần khóa và lý giải thứ tự khóa khi giỏ có nhiều SKU.
- Dùng ca SKU thứ hai hết hàng để người học xác định dữ liệu cần rollback. Chọn một phần test Java hoặc thay đổi code để người học tự làm, đối chiếu với test hai khách mua chiếc cuối và review trên database test riêng.

## Kết quả học và bài làm

Người học dự đoán đúng kết quả nghiệp vụ của ca hai khách cùng đặt chiếc cuối. Cả An lẫn Bình đều có thể là người đặt thành công.

Với hai lượt `SELECT` thường kết thúc trước khi bên nào giữ hàng, người học điền đúng 1 cho cả An và Bình. Người học chỉ ra rằng nếu chỉ dựa vào hai kết quả đó, cả hai lượt checkout đều có thể quyết định nhận đơn cho cùng một chiếc chuột.

Sau khi trợ giảng giải thích tác dụng của `FOR UPDATE OF s` và thời điểm nhả khóa, người học tính đúng số còn có thể bán mà Bình thấy sau khi An commit: `stock - reserved = 1 - 1 = 0`.

Người học tự chỉ ra vòng chờ khi An khóa chuột trước và Bình khóa bàn phím trước. Khi cả hai cùng khóa chuột trước, ban đầu người học nghĩ Bình đã khóa bàn phím. Sau khi lần lại bước Bình phải chờ ở dòng chuột, người học xác định An lấy được khóa dòng bàn phím ngay.

Trong ca SKU thứ hai hết hàng, ban đầu người học dự đoán giữ một chuột và tạo một đơn. Sau khi lần theo vòng kiểm tra SKU, người học sửa đúng thành `reserved = 0` và không có đơn mới. Đây là dự đoán từ code.

## Bài tập và điều kiện hoàn thành

Sau gợi ý bổ sung bước giữ tồn, người học hoàn thành sơ đồ sau.

```text
An:   khóa dòng chuột → đọc thấy còn 1 → tăng reserved từ 0 lên 1 → COMMIT
Bình: xin khóa cùng dòng → chờ An COMMIT → lấy được khóa → tính stock - reserved = 0
```

Ở tình huống giả định tăng `reserved` trước khi phát hiện SKU thứ hai hết hàng, người học xác định đúng rollback đưa `reserved` về 0. Khi review test, sau khi được giải thích ca lưu thừa đơn, người học chọn đúng `assertEquals(1, reserved())` để phát hiện ca chỉ có một đơn nhưng giữ hai chiếc.

Ngày 04/12, người học hoàn thành nhánh lỗi của checkout hiện tại. Sơ đồ sau review gộp việc nhả các khóa vào mốc kết thúc transaction.

```text
Khóa dòng chuột → kiểm tra đủ hàng → khóa dòng bàn phím → phát hiện hết hàng
→ OUT_OF_STOCK → ROLLBACK (nhả các khóa của transaction)
Kết quả: reserved của chuột = 0, số đơn mới = 0.
```

Trong khung Java do trợ giảng gợi ý, người học điền `"total"` để đọc kết quả `count(*) as total` và `1` làm số đơn mong đợi. Truy vấn đếm đơn của hai tài khoản sau khi cả hai lượt checkout đã kết thúc.

- [x] Chốt hành vi khi hai khách cùng đặt chiếc cuối.
- [x] Giải thích thứ tự đọc, giữ tồn, khóa và commit của hai transaction qua sơ đồ có gợi ý.
- [x] Giải thích thứ tự khóa nhiều SKU và vẽ phần rollback khi SKU thứ hai hết hàng, có hướng dẫn.
- [x] Đối chiếu test hai khách mua chiếc cuối, hoàn thiện phép đếm đơn và phân tích các assertion khi review có hướng dẫn.
- [x] Review bài làm, kiểm chứng ca hai khách mua chiếc cuối trên database test riêng và cập nhật ghi chú, tiến độ theo bằng chứng.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git log -4 --oneline --decorate` | Working tree sạch trên `main` tại `ec184f0` trước khi ghi tài liệu. | Quan sát local ngày 03/12. |
| Đọc hướng dẫn, PLAN, PROGRESS, mẫu ghi chú và bàn giao L17 | Xác nhận L17 đã `DONE` và xác định đầu ra L18. | Kết quả kiểm thử L17 là bằng chứng lịch sử. Chưa chạy test L18. |

## Câu hỏi và việc còn dở

- Sơ đồ rollback đã được review qua mã nguồn ngày 04/12. Ca tích hợp đã chạy ngày 03/12 là ca hai khách mua chiếc cuối.

## Quyết định và phát hiện cần giữ

- Khách nhận thông báo hết hàng khi lượt đặt còn lại đã lấy chiếc cuối. Kết quả cần đúng cho cả hai thứ tự xử lý.

## Điểm tiếp tục

- Đã chốt L18 và ghi kết quả bàn giao trong [bảng tiến độ](../../PROGRESS.md). Session bài học kết thúc tại L18.

## Nhật ký các buổi

- 03/12/2026 — Mở bài L18 từ bàn giao L17, chuyển `IN_PROGRESS` và đặt câu hỏi về hai khách cùng đặt chiếc cuối.
- 03/12/2026 — Người học chốt tiêu chí chấp nhận. Bắt đầu phác thứ tự thao tác với hai lượt đọc trước khi giữ hàng.
- 03/12/2026 — Review diff và chạy `mvn.cmd -B -ntp -o '-Dit.test=CommerceIT#twoBuyersCannotReserveLastItem' verify` sau khi nạp `scripts/use-tools.ps1`. Database riêng `gearhub_test`, PostgreSQL 17.6. Failsafe đạt 1/1, Surefire đạt 7/7 `PricingTest`, `BUILD SUCCESS`. Đối chiếu `javap -c -p` xác nhận bytecode chứa truy vấn đếm và assertion mới. Đã dừng cụm test.
- 04/12/2026 — Review đạt sơ đồ commit và rollback, đối chiếu với phần test Java người học đã hoàn thiện. Chốt `DONE` theo tiêu chí L18 trong PLAN.
