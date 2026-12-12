# L21 — Cổng giả lập và VNPAY sandbox

## Thông tin

- Trạng thái `PAUSED`. Phần thực hành giao dịch và nhận IPN từ VNPAY sandbox chưa bắt đầu, tạm hoãn đến khi có staging sau L29.
- Bắt đầu ngày 09/12/2026, cập nhật ngày 12/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `9ab1e12` khi bắt đầu.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) gồm kiểm thử callback lỗi hoặc lặp, cấu hình và nhận IPN sandbox thật, lưu bằng chứng đã che thông tin xác thực.

## Phạm vi và kiến thức cần ôn

- Luồng tạo yêu cầu thanh toán, trình duyệt quay về và IPN từ máy chủ cổng thanh toán. Đối chiếu luồng giả lập với tích hợp VNPAY trong GearHub và tài liệu sandbox chính thức.
- Từ [L20](L20-vong-doi-don-het-han-hoan-tien.md), người học đã lập bảng trạng thái đơn và thanh toán, tự viết ba assertion cho ca thu tiền trễ và kiểm chứng trên PostgreSQL test riêng. Kết quả test thuộc L20.

## Từ bài toán đến giải pháp

- Khách cần biết GearHub đã ghi nhận thanh toán hay còn chờ xử lý sau khi quay lại từ cổng. Tình huống mở bài là trình duyệt báo thành công khi GearHub chưa nhận IPN.
- Sau khi chốt hành vi, vẽ trình tự từ lúc tạo yêu cầu đến lúc máy chủ xác nhận. Đối chiếu với code và suy ra các điều kiện kiểm tra chữ ký, mã giao dịch, số tiền và kết quả xử lý trước đó.
- Người học sẽ tự viết một phần kiểm tra cho ca callback không qua xác minh hoặc IPN hợp lệ gửi lặp. Review diff và chạy ca liên quan trên PostgreSQL test riêng.

## Kết quả học và bài làm

- Người học giải thích đúng IPN vẫn có thể đến khi khách đóng tab. Ban đầu chọn ghi `PAID` khi trình duyệt quay về. Qua review, nguyên tắc cho đơn còn hạn là hiển thị đang xác nhận và giữ `PENDING` trong lúc backend chờ kết quả đã xác minh.
- Người học xác định đúng backend tạo yêu cầu, và trang quay về đọc trạng thái từ backend. Đã làm rõ số tiền yêu cầu lấy từ `payments.amount` được chốt khi checkout, còn tài khoản khách là nguồn tiền. Đã vẽ trình tự tạo link, Return URL và IPN. `OrderView` đọc lại khi đơn còn `PENDING_PAYMENT`.
- Người học chọn giữ `PENDING` cho IPN đúng chữ ký nhưng sai số tiền. Đã đối chiếu cách trả `04` trong phản hồi IPN, điều kiện khớp mã tham chiếu, kiểm tra `PAID` khi gửi lặp và cách MOCK/VNPAY cùng đi vào `OrderService.settle()`.
- Người học tự thêm assertion đếm thông báo sau hai lượt IPN trong [`validVnpayIpnIsIdempotent()`](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java#L292). Kết quả thực tế là `2` thay vì `1`. Truy vấn đang đếm mọi thông báo của khách cho đơn, gồm thông báo tạo đơn. Cần lọc đúng thông báo xác nhận thanh toán và kiểm tra ở cả hai mốc nhận IPN.
- Ở lần sửa tiếp theo, người học thêm đúng bộ lọc `message` và bố trí hai assertion. Truy vấn chạy một lần trước IPN đầu, nên cả hai assertion dùng cùng số đếm `0`. Ca dừng ở assertion đầu và chưa gửi lại IPN. Cần truy vấn lại sau từng lượt để kiểm chứng tác động của lượt đó.
- Người học sửa để truy vấn ngay sau từng lời gọi IPN. Diff và bytecode xác nhận hai lần đọc riêng, cùng lọc theo đơn, tài khoản khách và nội dung «Đã nhận thanh toán.». Kiểm thử xác nhận IPN đầu trả `00` và tạo một thông báo, IPN lặp trả `02` và tổng số thông báo đó vẫn bằng một.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích và vẽ trình tự tạo yêu cầu, trình duyệt quay về và xác nhận từ máy chủ cổng thanh toán.
- [x] Tự viết và review một phần logic hoặc assertion. Kiểm chứng ca chính và ca callback lỗi hoặc lặp trên PostgreSQL test riêng.
- [ ] Thực hiện giao dịch và nhận IPN VNPAY sandbox thật qua endpoint staging được phép sử dụng. Phần này chưa bắt đầu và sẽ tiếp tục sau L29. Giữ thông tin xác thực ngoài Git và che trong bằng chứng.
- [ ] Cập nhật ghi chú, câu hỏi và [tiến độ](../../PROGRESS.md) theo kết quả thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git log -1 --format='%h %s'` | Working tree sạch trên `main` tại `9ab1e12` trước khi mở bài. | Quan sát local ngày 09/12. |
| Nạp `scripts/use-tools.ps1`, chạy `mvn.cmd -f backend/pom.xml -B -ntp -o '-Dit.test=CommerceIT#validVnpayIpnIsIdempotent+forgedSignatureAndWrongAmountCannotMarkPaid+vnpayRejectsSignedWrongMerchantAmountMissingOrderAndProviderFailure+signedLinkUsesServerAmountAndMockMustBeEnabled' verify` | 3/4 CommerceIT đạt và 7/7 PricingTest đạt. `validVnpayIpnIsIdempotent` thất bại ở assertion mới với `expected: <1> but was: <2>`. | PostgreSQL 17.6, cụm local mới chỉ dùng cho test, database `gearhub_test`. Đã dừng server. Lần chạy sử dụng dữ liệu thử trong repo, IPN VNPAY sandbox thật chưa được xác nhận. |
| Chạy lại cùng lệnh `verify` sau khi người học bổ sung bộ lọc `message` | 3/4 CommerceIT đạt và 7/7 PricingTest đạt. `validVnpayIpnIsIdempotent` dừng ở `CommerceIT.java:312` với `expected: <1> but was: <0>`. | Dùng cụm PostgreSQL 17.6 mới và database `gearhub_test`, đã dừng server. Đối chiếu `javap` xác nhận truy vấn chỉ chạy một lần trước lời gọi IPN đầu tiên. |
| Chạy lại cùng lệnh `verify` sau khi người học đặt truy vấn sau từng IPN | `BUILD SUCCESS`, 4/4 CommerceIT và 7/7 PricingTest đạt. | Dùng cụm PostgreSQL 17.6 mới và database `gearhub_test`, đã dừng server. `javap` xác nhận hai truy vấn riêng. `git diff --check` còn báo một dòng trống có khoảng trắng trong diff của người học. |

## Câu hỏi và việc còn dở

- `git diff --check` còn báo khoảng trắng cuối dòng trống trong `CommerceIT.java`.
- Đã xem form đăng ký và xác định đường dẫn đến cổng SIT của VNPAY. Người học báo đã đăng ký merchant, đồng thời xác nhận chưa có tên miền quản lý riêng. Chưa xác nhận đăng nhập SIT, cấu hình IPN, giao dịch hoặc callback từ VNPAY sandbox.

## Quyết định / phát hiện cần giữ

- Return URL lấy trạng thái hiện tại qua `GET /orders/{id}`. IPN là đường máy chủ xác minh kết quả và cập nhật thanh toán. Hai đường có thể hoàn tất theo thứ tự khác nhau.
- Backend đối chiếu chữ ký, merchant, mã tham chiếu, số tiền và trạng thái thanh toán. `settle()` kiểm tra lại `PAID` sau khi lấy khóa dòng để tránh xử lý trùng.

## Điểm tiếp tục

- Tạm dừng L21 theo yêu cầu của người học. Khi L29 có staging HTTPS được phép sử dụng, kiểm tra email merchant và quyền vào SIT, cập nhật IPN URL, kiểm tra endpoint và thực hiện giao dịch sandbox. Lưu bằng chứng đã che thông tin xác thực rồi chốt theo PLAN.

## Nhật ký các buổi

- 09/12/2026 — Mở bài L21 ở trạng thái `IN_PROGRESS` và đặt tình huống trình duyệt báo thành công trước IPN.
- 10/12/2026 — Đối chiếu ba phần của luồng thanh toán và review assertion người học viết. Ca gửi lặp thất bại vì phạm vi đếm rộng hơn thông báo thanh toán. Chờ người học sửa để kiểm chứng lại.
- 10/12/2026 — Đã bổ sung bộ lọc. Lần chạy lại xác nhận số đếm được lấy trước IPN đầu thay vì được đọc lại sau từng lượt. Tiếp tục từ thứ tự gọi IPN và truy vấn.
- 10/12/2026 — Người học sửa hai lượt truy vấn. Đã review và xác nhận cả hai assertion đạt trên PostgreSQL test riêng, cùng ba ca liên quan. Giữ `IN_PROGRESS` vì còn kiểm chứng với VNPAY sandbox thật.
- 12/12/2026 — Người học chọn hoãn phần thực hành VNPAY sandbox đến khi triển khai staging ở L29. Cập nhật ghi chú và PROGRESS. Các kết quả PostgreSQL ở trên thuộc lần chạy ngày 10/12.
- 12/12/2026 — Chuyển L21 sang `PAUSED` theo yêu cầu của người học. Điểm tiếp tục là thực hành sandbox với staging đã triển khai ở L29.
