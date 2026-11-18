# L11 — Unit test Java và cách đọc coverage

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 18/11/2026 / 18/11/2026
- Session L11, `D:\Project\gearhub`, nhánh `main`, commit `5bc240f` lúc mở bài.
- Mục tiêu theo [PLAN](../../PLAN.md) là đọc `PricingTest`, bổ sung một tình huống kiểm thử nghiệp vụ có ý nghĩa và giải thích branch coverage.

## Phạm vi và kiến thức cần ôn

- Đọc đầu vào, lời gọi hàm và kỳ vọng trong `percentageRoundsDown`. Liên hệ Given/When/Then và cách chọn giá trị biên ở [L10](L10-nhan-ton-kho-component-test.md).
- Chạy riêng `PricingTest`, đọc báo cáo JaCoCo mới và chọn tình huống nghiệp vụ từ các test đang có.

## Kết quả học và bài làm

- Người học xác định đúng ba đầu vào, lời gọi `Pricing.discount` và kỳ vọng `10.000`. Ban đầu diễn giải kết quả là số tiền sau khi giảm và giải thích phép chia `/ 100` theo công thức phần trăm.
- Trợ giảng làm rõ giá trị trả về là số tiền được giảm. Phép chia nguyên cho `100` lấy thương `10.000`, bỏ phần dư `90`. Người học áp dụng đúng ý nghĩa giá trị trả về vào test `FIXED`.
- Người học tự chạy riêng `PricingTest` và gửi log. Trợ giảng đối chiếu báo cáo, dùng điều kiện `subtotal < 0 || value < 0` để minh họa bốn nhánh theo hai lần kiểm tra đúng/sai và cách `||` bỏ qua vế phải khi vế trái đúng.
- Người học đề xuất kiểm tra `subtotal < 0` và thông báo “Số tiền không hợp lệ.” Đã đối chiếu `rejectsInvalidMoney`: đầu vào tổng âm đã được kiểm tra bằng `assertThrows(Problem.class, ...)`, còn nội dung thông báo chưa được kiểm tra. Gợi ý thử trường hợp mã `FIXED` có giá trị nhỏ hơn tổng tiền hàng để bổ sung đầu vào mới.
- Từ gợi ý về quan hệ giữa hai số tiền, người học tự chọn `subtotal = 1_000_000`, `kind = "FIXED"`, `value = 100_000` và dự đoán đúng số tiền giảm là `100_000`. Trợ giảng chỉ ra test sẽ bắt lỗi trả về toàn bộ `subtotal` cho mọi mã `FIXED`.
- Người học tự viết `discountLessThanSubtotal` theo hướng dẫn về cấu trúc `@Test` và `assertEquals`. Review diff xác nhận assertion khớp tình huống đã chọn và chỉ thêm test. Báo cáo Surefire ghi nhận method mới đã chạy và đạt.
- Sau khi trợ giảng tách câu hỏi về `||` và minh họa ca `subtotal` âm, người học giải thích Java xét vế phải khi vế trái sai. Trợ giảng đính chính dấu `<` trong cách ghi điều kiện. Sau gợi ý đối chiếu các test còn lại, người học xác định đúng kết quả `true` của `value < 0` sẽ thiếu nếu bỏ assertion có `value = -1`. Đây là dự đoán từ các đầu vào, báo cáo thực tế vẫn gồm assertion đó.

## Bài tập và điều kiện hoàn thành

- [x] Đọc đầu vào, thao tác và kỳ vọng trong `percentageRoundsDown`, có hướng dẫn về giá trị trả về và phép chia nguyên.
- [x] Chọn và bổ sung một tình huống kiểm thử có ý nghĩa với gợi ý về quan hệ giữa hai số tiền.
- [x] Chạy test, đối chiếu báo cáo JaCoCo cùng trợ giảng và giải thích branch coverage qua điều kiện `||`.
- [x] Cập nhật ghi chú, câu hỏi và tiến độ sau khi review bài làm.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git log -4 --oneline`, `git worktree list` | Working tree sạch trên `main` tại `5bc240f` lúc mở bài | Quan sát local |
| Đọc `PricingTest.java`, `Pricing.java`, `backend/pom.xml`, hướng dẫn kiểm thử trong `README.md` và `scripts/use-tools.ps1` | Xác định test mở đầu và thấy JaCoCo gắn agent trước test, tạo báo cáo ở `verify` theo cấu hình mặc định | Chưa chạy test hay kiểm tra coverage cho L11 |
| Đọc descriptor trong JAR `jacoco-maven-plugin` 0.8.14 từ cache local | Xác nhận `jacoco.append` và đường dẫn dữ liệu mặc định `target/jacoco.exec` | Kiểm tra cấu hình, chưa thực thi Maven |
| Người học chạy `.\mvnw.cmd '-Dtest=PricingTest' '-Djacoco.append=false' test jacoco:report` trong `backend` | 6 test đạt, 0 lỗi, 0 bỏ qua; `BUILD SUCCESS` lúc 22:34:10 (Asia/Bangkok) | Log người học gửi và báo cáo Surefire local khớp; chỉ chạy `PricingTest` |
| Trợ giảng đọc `backend/target/site/jacoco/jacoco.xml` và `Pricing.java.html` tạo từ lần chạy trên | `Pricing` đạt 19/19 nhánh, riêng `discount` 7/7; dòng 10 có 4/4 nhánh | Đối chiếu báo cáo local có thời điểm tạo khớp log, không chạy lại test |
| Người học chạy lại cùng lệnh Maven sau khi thêm `discountLessThanSubtotal` | 7 test đạt, 0 lỗi, 0 bỏ qua; `BUILD SUCCESS` lúc 23:07:30 (Asia/Bangkok) | Báo cáo Surefire local xác nhận test mới đã chạy. JaCoCo vẫn ghi 19/19 nhánh cho `Pricing`, 7/7 cho `discount` và 4/4 cho dòng 10 |

## Câu hỏi và việc còn dở

- Đã review đủ các đầu ra của L11 theo PLAN.

## Quyết định / phát hiện cần giữ

- Bắt đầu với hàm tính giảm giá thuần. Dùng Java portable và Maven Wrapper để chạy riêng `PricingTest`; có thể gọi goal `jacoco:report` sau phase `test` trong cùng lệnh để tránh chạy integration test.

## Điểm tiếp tục

- Bàn giao session chính chọn bài tiếp theo. Test `discountLessThanSubtotal` ở [`PricingTest.java`](../../backend/src/test/java/dev/gearhub/commerce/PricingTest.java) và ghi chú L11 đang ở working tree trên `main`, HEAD `5bc240f`.

## Nhật ký các buổi

- 18/11/2026 — Mở L11 và giao bài đọc `percentageRoundsDown`. Trạng thái `IN_PROGRESS`.
- 18/11/2026 — Review test người học tự viết và đối chiếu lần chạy 7/7. Sau câu hỏi gợi ý từng bước, người học xác định đúng nhánh còn thiếu trong tình huống giả định. Chuyển `DONE`.
