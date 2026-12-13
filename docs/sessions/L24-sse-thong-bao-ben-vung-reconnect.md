# L24 — SSE, thông báo bền vững và reconnect

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu và hoàn thành ngày 13/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `1901833` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) là quan sát cập nhật ở hai phiên trình duyệt và kiểm tra dữ liệu khớp sau khi một phiên mất mạng rồi kết nối lại.

## Phạm vi và kiến thức cần ôn

- [L23](L23-outbox-retry-reindex.md) đã hoàn thành. Người học đã giải thích luồng đồng bộ và tự sửa phép kiểm kết quả tìm kiếm lúc Elasticsearch gián đoạn và sau khi phục hồi.
- L24 theo dõi đường cập nhật đơn, lưu thông báo, phát SSE và đồng bộ trạng thái Vue khi kết nối lại. Phân tích thêm sự kiện lặp và phiên xác thực hết hạn trong lúc mất kết nối.

## Từ bài toán đến giải pháp (từ L16)

- Người học chọn cập nhật tự động trạng thái đơn thành **Đang giao** khi khách có mạng lại. Nếu có đúng một thông báo mới chưa đọc và không có thay đổi nào khác về trạng thái đọc, số trên chuông tăng đúng một đơn vị dù khách đã bỏ lỡ sự kiện.
- Ca kiểm chứng theo tình huống sản phẩm bắt đầu với đơn `CONFIRMED` (**Đã xác nhận**) và chuông có `N` thông báo chưa đọc. Khi khách mất kết nối, nhân viên chuyển đơn sang `SHIPPING` và đúng một thông báo mới cho khách được lưu. Khi kết nối lại, trên cùng trang chi tiết, nhãn tự đổi thành **Đang giao** và chuông hiển thị `N + 1`.
- Ca đối chứng sự kiện lặp dùng cùng ID thông báo và dữ liệu trên máy chủ giữ nguyên. Sau lần đồng bộ tiếp theo, số chưa đọc vẫn là `N + 1`. Nếu access token hết hạn trong lúc offline, xác thực lại bằng refresh còn hiệu lực rồi đồng bộ. Nếu phiên đã hết hạn hoặc bị thu hồi, yêu cầu đăng nhập lại để tiếp tục nhận dữ liệu riêng tư.
- Bài tự làm dùng [ca Playwright có sẵn](../../frontend/tests/e2e/shop.spec.ts#L108) cho luồng hủy đơn từ phiên thứ hai. Phép kiểm của người học chụp số chưa đọc trước offline và kiểm tra số đó tăng đúng một sau khi nối mạng.

## Kết quả học và bài làm

Người học đã chốt kết quả cần thấy trên trang đơn và chuông thông báo sau khi kết nối lại. Sau gợi ý selector và cách chờ giá trị ban đầu, người học lưu `unreadBefore` trên `page` và tự thêm `toHaveText` để kiểm tra `unreadBefore + 1` sau khi bật mạng lại. Assertion chờ Vue cập nhật và dùng cùng chuông trước và sau khi ngắt. Đã review diff và chạy đạt cùng các phép kiểm trạng thái đơn và hoàn tiền có sẵn. [Bài làm](../../frontend/tests/e2e/shop.spec.ts#L108)

- Người học giải thích đúng rằng access token hết hạn vẫn có thể được thay mới nếu refresh còn hợp lệ. Khi phiên đã hết hạn, khách cần đăng nhập lại.
- Ban đầu người học dự đoán câu `UPDATE orders` sẽ được giữ khi chèn thông báo lỗi. Sau đối chiếu ranh giới transaction, người học tự giải thích lại rằng cả ghi đơn và ghi thông báo đều rollback vì nằm trong cùng transaction. Bộ phát SSE chỉ đọc hàng đã commit.
- Ban đầu người học dự đoán chuông giữ số cũ khi nhận sự kiện lặp. Với ca phiên khác đánh dấu đã đọc hết, người học tự lần theo `reload()` đến `GET /notifications` và giải thích Vue gán `unread: 0` từ API, nên số trên chuông biến mất.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích dữ liệu lưu bền vững, thời điểm phát sự kiện và cách lấy lại trạng thái khi nối lại, kể cả khi sự kiện lặp hoặc phiên xác thực hết hạn.
- [x] Người học tự viết một phần logic hoặc phép kiểm cho ca kết nối lại.
- [x] Đã review diff và kiểm chứng bằng hai phiên trình duyệt local, bao gồm ca một phiên mất kết nối rồi nối lại.
- [x] Ghi chú và [tiến độ](../../PROGRESS.md) đã cập nhật theo kết quả thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git log -1 --format='%h %s'` | Working tree sạch trên `main` tại `1901833` khi mở bài. | Quan sát local trước khi cập nhật tài liệu. Ca SSE và reconnect chưa được chạy. |
| `rg -n` và `Get-Content` trên mã đơn hàng, thông báo, Vue, xác thực và Playwright | Đã lần theo cập nhật đơn và ghi thông báo trong cùng transaction, truy vấn SSE theo ID, đồng bộ lại qua API và refresh khi gặp `401`. | Đối chiếu mã nguồn trước khi thực hành. |
| `playwright.cmd test --config .runtime/l24/desktop.config.ts --project desktop --grep 'checkout, payment, realtime across browsers and offline recovery'` | Đạt `1/1` trong 13,7 giây. Hai browser context đăng nhập riêng. Khi phiên thứ hai hủy đơn, phiên thứ nhất đang được Playwright đặt offline. Sau khi online, chuông tăng đúng `N + 1`, trang hiện **Đã hủy** và trạng thái yêu cầu hoàn tiền. | Chrome desktop với cấu hình tạm dùng Chrome đã cài. Test tạo tài khoản và đơn mẫu trên GearHub local theo README. Phép kiểm xác nhận hành vi UI, không đo request reconnect hoặc đường nhận lại từng sự kiện SSE. |
| `scripts/start-local.ps1 -SkipBuild`, kiểm HTTP và `netstat` | Vue, API và Mailpit đều trả HTTP 200 trước lượt chạy. Đã dừng các dịch vụ GearHub được mở cho ca này, các cổng local tương ứng không còn lắng nghe. | Lượt chạy thành công dùng `netstat` để kiểm tra cổng khi `Get-NetTCPConnection` gặp lỗi quyền CIM. Script trong repository không thay đổi. |

## Các ca chưa diễn tập

- Tình huống sản phẩm nhân viên chuyển đơn từ **Đã xác nhận** sang **Đang giao** đã được phân tích. Ca Playwright hai phiên đã chạy dùng thao tác **Hủy đơn**.
- Các ca gửi lại cùng ID SSE, lỗi chèn thông báo dẫn tới rollback, access token hết hạn và phiên refresh hết hạn hoặc bị thu hồi đã được review qua hỏi đáp và mã nguồn. Chưa tạo các điều kiện này trong lần chạy local.
- Chưa thử riêng ca cho API đọc hoạt động trở lại trong khi giữ SSE ngắt. Lượt Playwright đã chạy kiểm tra giao diện sau khi nối lại và không đo thời điểm mở lại stream hoặc nhận frame SSE.

## Quyết định / phát hiện cần giữ

- [`OrderService.transition()`](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L167) khóa đơn, kiểm tra chuyển trạng thái, cập nhật đơn và gọi `notifyOrder()` trong một `TransactionTemplate`. Đơn và thông báo commit cùng nhau. Bản ghi thông báo có ID, tài khoản nhận, liên kết đơn, nội dung và `read_at`.
- [`NotificationController.publish()`](../../backend/src/main/java/dev/gearhub/notifications/NotificationController.java#L79) định kỳ đọc các hàng đã commit của tài khoản có ID lớn hơn con trỏ của stream. `Last-Event-ID` khởi tạo con trỏ khi mở lại stream. Không có lời gọi gửi SSE từ transaction cập nhật đơn.
- [`useNotifications()`](../../frontend/src/composables/notifications.ts#L13) lấy lại tổng `unread` qua API ngay khi thử kết nối và khi nhận frame có ID. `gearhub-update` làm [`OrderView`](../../frontend/src/views/OrderView.vue#L48) gọi lại API chi tiết; [`App.vue`](../../frontend/src/App.vue#L33) hiển thị tổng chưa đọc. Một frame lặp có thể gây tải lại thêm, tổng trên chuông vẫn lấy từ dữ liệu `read_at` trên máy chủ.
- [`api()`](../../frontend/src/api.ts#L115) gặp `401` thì refresh rồi thử lại một lần. Nếu chính request mở SSE gặp `401`, composable refresh và thử lại sau. Khi refresh thất bại, `setSession(null)` làm watcher dừng stream và xóa trạng thái chuông. Việc trang chi tiết đang mở phản ứng thế nào khi mất phiên vẫn cần kiểm chứng.

## Điểm tiếp tục

- Người học đã chốt bài. Phần giải thích qua hỏi đáp và phép kiểm Playwright hai phiên đủ đầu ra [PLAN](../../PLAN.md#danh-sách-bài-học). Bàn giao session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 13/12/2026 — Mở bài ở trạng thái `IN_PROGRESS`, nhận bàn giao L23 và đặt tình huống khách mất mạng trong lúc đơn được chuyển sang **Đang giao**.
- 13/12/2026 — Người học chốt đơn tự cập nhật sau khi có mạng và chuông tăng đúng một nếu có đúng một thông báo mới. Đã đối chiếu backend và Vue qua mã nguồn, chọn phần assertion trong ca Playwright có sẵn.
- 13/12/2026 — Review assertion do người học thêm và chạy Playwright desktop đạt `1/1`. Phiên offline thấy đơn đã hủy và số chưa đọc tăng đúng một sau khi online. Giữ `IN_PROGRESS` để review phần giải thích và chốt bài.
- 13/12/2026 — Review đạt phần giải thích về rollback, sự kiện lặp và hết hạn phiên qua các tình huống. Giữ `IN_PROGRESS` để người học chốt bài.
- 13/12/2026 — Người học chốt L24. Chuyển `DONE` dựa trên phần giải thích, assertion người học tự thêm và kết quả Playwright hai phiên `1/1`. Báo cáo lượt chạy đã được đối chiếu khi chốt. Các ca chưa diễn tập được ghi ở trên.
