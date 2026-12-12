# L22 — Elasticsearch: mapping, tìm kiếm và bộ lọc

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu và cập nhật ngày 12/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `e4bf88b` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) gồm thử tìm có dấu, không dấu, gõ sai, lọc và sắp xếp, đồng thời giải thích khác biệt với truy vấn PostgreSQL.

## Phạm vi và kiến thức cần ôn

- Đối chiếu truy vấn PostgreSQL và Elasticsearch trong GearHub qua các ví dụ đã chốt. Từ đó giải thích analyzer, mapping, truy vấn toàn văn và các trường dùng để lọc, sắp xếp.
- Nội dung đồng bộ outbox, retry và reindex thuộc L23 theo PLAN.

## Từ bài toán đến giải pháp (từ L16)

- Khách gõ `chuot khong day` hoặc `chuột không dây`. Kỳ vọng tìm được các mẫu không dây và loại mẫu có dây trong danh mục mẫu. Với riêng lỗi đảo chữ `chuot khong dya`, người học chọn trả danh sách rỗng.
- Danh mục thử gồm M185 (Logitech không dây, 320.000 ₫), M650 (Logitech không dây, 750.000 ₫), B100 (Logitech có dây, 150.000 ₫) và Orochi V2 (Razer không dây, 690.000 ₫). Khi lọc Logitech và sắp xếp giá tăng dần, người học chọn đúng thứ tự M185 → M650.
- Người học tự chỉnh điều kiện `multi_match` trong hai bước. Đã review diff và so sánh từng bước trên index test riêng của Elasticsearch local.

## Kết quả học và bài làm

Người học tự chốt kết quả mong đợi cho tìm không dấu, loại sản phẩm có dây, lỗi đảo chữ và ca kết hợp lọc hãng với sắp xếp giá. Người học giải thích B100 bị loại vì là chuột có dây. Đã nối lý do nghiệp vụ với token `khong` bị thiếu trong tên B100.

Người học tự thêm `"operator", "and"` vào `multi_match` trong [`SearchService.search()`](../../backend/src/main/java/dev/gearhub/search/SearchService.java#L110) sau khi được gợi ý vị trí và cú pháp. Người học dự đoán `chuot khong dya` trả rỗng. Phép kiểm cho thấy vẫn trả về ba mẫu không dây khi dùng `fuzziness: AUTO`.

Sau khi được gợi ý cách đặt ngưỡng, người học tự đổi `AUTO` thành `AUTO:4,6`. Diff xác nhận cả hai thay đổi đúng chỗ. Trên index thử, `chuot khong dya` trả rỗng, `keychorn` vẫn tìm được hai mẫu Keychron, lọc Logitech và xếp giá tăng dần trả M185 → M650.

Người học tự giải thích đúng cả ba câu trong lượt review cuối bài.

- Elasticsearch tách từ và bỏ dấu, còn `ILIKE` chỉ bỏ qua hoa thường. Đối chiếu mã nguồn xác nhận analyzer xử lý cả tên khi lập chỉ mục lẫn truy vấn, còn đường PostgreSQL dò `%q%` trong tên hoặc mô tả.
- `and` yêu cầu đủ token nên tên B100 thiếu `khong` bị loại trong fixture. Với `AUTO:4,6`, `dya` phải khớp chính xác và `keychorn` đủ dài để được dung sai.
- `brand` là `keyword` dùng để lọc hãng, `price` là `long` dùng để sắp xếp giá theo số.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích được analyzer, mapping và vai trò của các trường trong tìm kiếm, lọc và sắp xếp khi đối chiếu với truy vấn PostgreSQL.
- [x] Tự làm một thay đổi nhỏ hoặc một phần test và thử các ví dụ theo PLAN.
- [x] Review diff và ghi kết quả phép kiểm, gồm ca thành công và ca lỗi quan trọng khi phù hợp.
- [x] Cập nhật ghi chú, câu hỏi và [tiến độ](../../PROGRESS.md) theo kết quả thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git log -1 --format='%h %s'` | Working tree sạch trên `main` tại `e4bf88b` trước khi cập nhật tài liệu. | Quan sát local ngày 12/12. Chưa chạy Elasticsearch hay test ứng dụng. |
| `scripts/start-search.ps1` trong sandbox | Không xác nhận được Elasticsearch sẵn sàng. Kết nối HTTP loopback bị chặn bởi quyền socket. | Sau đó chạy Elasticsearch 9.1.0 với thư mục dữ liệu riêng và quyền truy cập localhost. |
| Gọi `_analyze` và `_search` trực tiếp trên một index thử, dùng mapping và truy vấn từ `SearchService` | `_analyze` trả `chuot khong day logitech m185` cho tên M185 và `chuot co day logitech b100` cho tên B100. Tìm có dấu, không dấu và `chuot khong dya` đều trả 4/4 mẫu. Lọc Logitech, giá tăng dần trả B100 → M185 → M650. | Đây là kết quả trước khi sửa. Fixture có bốn sản phẩm đang bán và mô tả rỗng. Index thử đã được xóa. Chưa chạy API ứng dụng, SQL hoặc bộ test Java. |
| Review `git diff` và chạy `git diff --check` | Diff của `SearchService.java` thêm đúng một cặp cấu hình trong `multi_match`. Không có lỗi khoảng trắng. | Git báo sẽ chuẩn hóa LF thành CRLF khi chạm vào bản làm việc. |
| Gọi `_search` trực tiếp trên Elasticsearch 9.1.0, so sánh trước và sau `operator: and` trên cùng index riêng | Lọc Logitech, giá tăng dần: B100 → M185 → M650 đổi thành M185 → M650, đạt. `chuot khong dya`: 4 kết quả giảm còn 3 mẫu không dây, chưa đạt kỳ vọng rỗng. Phép đối chứng trong cùng ca dùng `and` và `fuzziness: 0` trả rỗng. | `fuzziness: 0` chỉ dùng trong truy vấn thử. Đã xóa index và dừng tiến trình Elasticsearch của bài. Chưa chạy API ứng dụng hoặc bộ test Java. |
| Review `git diff`, `git diff --check` và gọi `_search` trên index riêng, so sánh `AUTO` với `AUTO:4,6` khi cùng dùng `and` | Ba ca đạt. `chuot khong dya` giảm từ 3 kết quả xuống 0. `keychorn` trả Keychron K2 và Keychron Air với cả hai cấu hình. Lọc Logitech và xếp giá tăng dần trả M185 → M650 với cả hai cấu hình. | Elasticsearch 9.1.0. Fixture dùng bốn mẫu chuột và thêm hai mẫu Keychron. Đọc `operator` và `fuzziness` của cấu hình mới từ `SearchService.java`. |
| Nạp `scripts/use-tools.ps1` và chạy `mvn.cmd -f backend/pom.xml -B -ntp -o '-Dit.test=CommerceIT#realElasticsearchIndexesVietnameseAndToleratesTypos' verify` | `BUILD SUCCESS`, 1/1 CommerceIT và 7/7 PricingTest đạt. Test có kiểm tra `ban phim` và `keychorn` đi qua Elasticsearch. `javap` xác nhận bytecode có `operator: and` và `AUTO:4,6`. | Elasticsearch 9.1.0 với index riêng và PostgreSQL 17.6 với `gearhub_test`. Bản portable thiếu `createdb.exe`, nên tạo database trong cụm thử bằng `psql`. Đã dừng hai dịch vụ thử. |

## Câu hỏi và việc còn dở

- Các đầu ra L22 đã được review. Phần đồng bộ outbox, retry và reindex được bàn giao cho L23 theo PLAN.

## Quyết định / phát hiện cần giữ

- `CatalogService.list()` dùng `ILIKE` với mẫu `%q%`. Khi đo ban đầu, `SearchService.search()` dùng `multi_match` với `OR` mặc định và `fuzziness: AUTO`. Bộ lọc `brand` và sắp xếp theo `price` đã áp dụng đúng, còn điều kiện tìm kiếm cho B100 lọt vào.
- `operator: and` yêu cầu đủ token trong cùng một trường được tìm kiếm. Ở lần thử vẫn dùng `AUTO` mặc định, `dya` khớp gần đúng với `day`. Phép đối chứng tắt dung sai xác nhận kết quả của ca mẫu.
- `AUTO:4,6` yêu cầu token dài tối đa ba ký tự khớp chính xác, cho phép một lần chỉnh sửa với token dài bốn hoặc năm ký tự và tối đa hai lần từ sáu ký tự. Phép thử trực tiếp đã xác nhận kết quả của `dya` và `keychorn`.

## Điểm tiếp tục

- Bàn giao session chính. Khi mở L23, tiếp tục từ tình huống sửa sản phẩm trong lúc Elasticsearch ngừng chạy rồi kiểm chứng dữ liệu tìm kiếm phục hồi khi dịch vụ hoạt động lại.

## Nhật ký các buổi

- 12/12/2026 — Mở bài ở trạng thái `IN_PROGRESS` với tình huống tìm kiếm không dấu.
- 12/12/2026 — Người học tự thêm `operator: and` và chỉnh `fuzziness` thành `AUTO:4,6`. Đã review diff, kiểm tra ba ca trên index riêng và chạy đạt test tích hợp được chọn. Tiếp tục từ phần giải thích cơ chế và so sánh với PostgreSQL.
- 12/12/2026 — Người học trả lời đúng cả ba câu review. Chuyển L22 sang `DONE` và lưu bài làm, mức hỗ trợ, kết quả kiểm chứng cùng điểm bàn giao L23.
