# L23 — Outbox, retry và reindex

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu và cập nhật ngày 13/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `fc1dcb4` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) là ngắt Elasticsearch test, sửa sản phẩm, khôi phục Elasticsearch và chứng minh dữ liệu tìm kiếm phục hồi.

## Phạm vi và kiến thức cần ôn

- [L22](L22-elasticsearch-mapping-tim-kiem-bo-loc.md) đã hoàn thành. Người học tự thêm `operator: and`, đổi `fuzziness` thành `AUTO:4,6` và giải thích vai trò của mapping, analyzer và các tham số truy vấn.
- L23 học cách ghi sản phẩm và outbox trong cùng transaction, theo dấu worker cập nhật index, xử lý một thay đổi nhiều lần an toàn và xác định khi nào cần dựng lại index từ PostgreSQL.

## Từ bài toán đến giải pháp (từ L16)

- Người học chọn vẫn cho nhân viên lưu tên mới vào PostgreSQL khi Elasticsearch mất kết nối. Trong lúc gián đoạn, khách tìm qua PostgreSQL. Khi Elasticsearch phục hồi, hệ thống đồng bộ tên mới lên index.
- Ca kiểm chứng chính dự kiến dùng PostgreSQL và Elasticsearch test riêng. Khi Elasticsearch gián đoạn, xác nhận lưu thành công, tên mới đã có trong `products`, outbox còn bản ghi cho sản phẩm và tìm theo tên mới trả `engine: postgresql`. Sau khi Elasticsearch phục hồi và xử lý bản ghi, xác nhận tìm theo tên mới trả đúng sản phẩm với `engine: elasticsearch`.
- Ca phân tích tiếp theo là Elasticsearch đã nhận cập nhật nhưng worker dừng trước khi ghi nhận thành công. Người học sẽ dự đoán tác động của lần retry và điều kiện để xử lý lặp an toàn.
- Bài thực hành dùng cùng hai assertion cho phản hồi tìm kiếm trong lúc Elasticsearch test dừng và sau khi phục hồi. Người học tự kiểm tra `engine` và sự xuất hiện của đúng sản phẩm theo cả ID lẫn tên mới.

## Kết quả học và bài làm

Người học đã tự chốt hành vi cho cả nhân viên và khách trong thời gian gián đoạn, cùng kết quả mong đợi sau khi index được đồng bộ.

Người học dự đoán đúng PostgreSQL giữ tên cũ nếu ghi outbox lỗi trong cùng transaction. Nếu commit tên mới ở transaction riêng trước rồi ghi outbox thất bại, worker thiếu bản ghi chứa ID để biết sản phẩm cần cập nhật index.

Người học giải thích đúng ca Elasticsearch đã nhận cập nhật nhưng worker dừng trước khi xóa outbox. Bản ghi vẫn còn và lần gửi lại dùng `.id(pid.toString())`, nên ghi đè document mang cùng ID sản phẩm trong index. Đây là kết quả suy luận từ mã nguồn.

Người học phân biệt đúng ca index còn nguyên và có công việc chờ thì chỉ cần retry, còn ca index trống và outbox đã xử lý hết thì cần reindex từ PostgreSQL vì PostgreSQL vẫn có đủ sản phẩm.

Người học tự viết các phép so sánh `engine`, ID và tên trong `.runtime/l23/Assert-Search.ps1`. Sau góp ý ban đầu, đã bỏ lệnh giữ chỗ và dùng đúng trường `id`. Bản được chạy vẫn dùng `Should` ngoài `Describe` và kiểm tra `items[0]`, nên chưa đạt yêu cầu chạy độc lập và tìm item ở vị trí bất kỳ.

Ở bản lưu lúc 10:31, người học đã dùng `if` và `throw` cho phần ID và tên. Kiểm tra `engine` vẫn gọi `Should`, và điều kiện ID/tên vẫn chỉ đọc `items[0]`.

Ở bản lưu lúc 10:40, người học đã chuyển phần `engine` sang `if` và `throw`. Cả hai phản hồi thật dừng ở phép kiểm này do gõ `$Respose` thay vì `$Response`. Khi sửa chính tả riêng trong bộ nhớ để chẩn đoán, hai phản hồi thật đi qua nhưng ca đưa sản phẩm đúng xuống vị trí thứ hai vẫn bị từ chối bởi `items[0]`. Đã hướng dẫn đưa toàn bộ `items` qua `Where-Object` và báo lỗi khi tập kết quả lọc trống.

Ở bản cuối, người học tự sửa phép kiểm `engine` và dùng `Where-Object` với `-and` để so khớp ID và tên trên cùng một item. Sau gợi ý cú pháp pipeline, người học tự thêm điều kiện `$matches.Count -eq 0` và `throw`. Đã review và chạy đạt trên cả hai phản hồi thật đã lưu cùng bốn ca đối chứng.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích được transaction của sản phẩm và outbox, vai trò worker, tính an toàn khi retry và khi nào cần reindex.
- [x] Tự viết một phần logic hoặc assertion trong phạm vi bài.
- [x] Review diff và kiểm chứng ca gián đoạn, lưu sản phẩm, khôi phục tìm kiếm trên PostgreSQL và Elasticsearch test riêng.
- [x] Cập nhật ghi chú và [tiến độ](../../PROGRESS.md) theo kết quả thực tế.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch`, `git log -4 --oneline` và `git show --stat --oneline HEAD` | Working tree sạch trên `main` tại `fc1dcb4` khi mở bài. Commit chứa `SearchService.java` và ghi chú L22. | Quan sát local ngày 13/12. Chưa chạy dịch vụ hay test L23. |
| `scripts/start-search.ps1` rồi `scripts/start-local.ps1 -SkipBuild -WithSearch` | Elasticsearch portable 9.1.0 sẵn sàng ở `127.0.0.1:59200`. API `/api/v1/search?q=keychorn` trả `engine: elasticsearch`, `total: 2`. Trang ở cổng `5173` trả HTTP 200. | Stack phát triển local, dùng database `gearhub` và index hiện có. Đây là phép kiểm kết nối, ca gián đoạn trên stack test còn chờ thực hành. |
| Chạy `.runtime/l23/Invoke-OutageLab.ps1` với PostgreSQL 17.6 test tại `56543`, Elasticsearch 9.1.0 test tại `59320`, backend test tại `18083` | Lượt chuẩn bị đầu dừng ở HTTP `403` khi xác nhận MFA cho tài khoản test. Lượt sau dùng tài khoản fixture đăng nhập với `REQUIRE_STAFF_MFA=false` riêng trên backend test. Trước sửa tên, tìm tên mới qua Elasticsearch trả 0. Khi Elasticsearch dừng, API lưu trả `200`, tên mới có trong PostgreSQL, outbox còn 1 và tìm kiếm qua PostgreSQL trả đúng một sản phẩm. Sau khi bật lại Elasticsearch, truy vấn trả đúng sản phẩm qua Elasticsearch, document `_source.name` là tên mới và outbox về 0. | Database `gearhub_l23_test`, index `gearhub-l23-7d0a5348b4`. Backend giữ cùng tiến trình, worker tự retry và dùng lại index. Bằng chứng tại `.runtime/l23/run-7d0a5348b4/` gồm `result.json`, `before.json`, `during.json`, `after.json`. Đã dừng các dịch vụ test và không còn cổng test lắng nghe. |
| Gọi `.runtime/l23/Assert-Search.ps1` với `during.json` và `after.json` | Cả hai lượt dừng ở lệnh `Should` ngoài `Describe`. Thử với fixture trong `Describe` cũng thấy Pester 3.4.0 báo `-Be` không phải toán tử hợp lệ trên phiên bản này. | Phản hồi API đã qua kiểm chứng trực tiếp trên stack riêng. Assertion của người học còn chờ bản sửa để chạy đạt. |
| Chạy lại bản lưu lúc 10:31 với hai phản hồi trên và tách khối `if` kiểm tra sản phẩm để chẩn đoán | Script đầy đủ vẫn dừng ở `Should` trong cả hai lượt. Khối `if` riêng đạt trên hai phản hồi thật, nhưng báo lỗi khi thêm một sản phẩm khác đứng đầu và giữ sản phẩm đúng ở vị trí thứ hai. | Phép kiểm đổi thứ tự dùng dữ liệu đối chứng trong bộ nhớ. Script của người học và các phản hồi thật được giữ nguyên. |
| Chạy bản cuối của `.runtime/l23/Assert-Search.ps1` với `during.json`, `after.json` và bốn ca đối chứng | Đạt 6/6. Chấp nhận hai phản hồi thật và ca sản phẩm đúng đứng thứ hai. Từ chối sai engine, ID và tên nằm ở hai item khác nhau, và danh sách trống với thông báo lỗi đúng. | Phản hồi thật lấy từ lượt diễn tập `7d0a5348b4`. Bốn ca đối chứng chạy trong bộ nhớ. Bản cuối của người học được chạy trực tiếp trong PowerShell. |

Xem [cách chuyển chế độ tìm kiếm local](../../README.md#chuyển-chế-độ-tìm-kiếm-local) trong README. Khi diễn tập gián đoạn trong L23, giữ backend test ở cấu hình bật Elasticsearch và ngắt riêng Elasticsearch test.

## Câu hỏi và việc còn dở

- Đủ đầu ra L23. Phần reindex được review qua mã nguồn và tình huống mất index.

## Quyết định / phát hiện cần giữ

- Đã đối chiếu mã nguồn. [`CatalogService.save()`](../../backend/src/main/java/dev/gearhub/catalog/CatalogService.java#L99) có `@Transactional`, cập nhật `products` và ghi `product_id` vào `outbox`. [`SearchService.search()`](../../backend/src/main/java/dev/gearhub/search/SearchService.java#L95) gọi `CatalogService.list()` và trả `engine: postgresql` khi Elasticsearch không xử lý được truy vấn.
- Đã lần theo [`SearchService.drain()`](../../backend/src/main/java/dev/gearhub/search/SearchService.java#L55). Worker lấy bản ghi đến hạn, đọc trạng thái sản phẩm từ PostgreSQL, lập chỉ mục với ID sản phẩm và xóa bản ghi outbox sau khi Elasticsearch xác nhận. Khi lệnh ghi Elasticsearch báo lỗi, worker giữ bản ghi và cập nhật `attempts`, `available_at`.
- [`SearchService.reindex()`](../../backend/src/main/java/dev/gearhub/search/SearchService.java#L154) thêm công việc cho mọi ID trong `products` vào outbox. Worker đọc từng sản phẩm từ PostgreSQL và ghi vào index theo đường đồng bộ thông thường.

## Điểm tiếp tục

- Bàn giao session chính. Ca gián đoạn và phục hồi theo [PLAN](../../PLAN.md#danh-sách-bài-học) đã kiểm chứng và bản assertion cuối đã đạt.

## Nhật ký các buổi

- 13/12/2026 — Mở bài ở trạng thái `IN_PROGRESS`, nhận bàn giao L22 và đặt câu hỏi về hành vi khi Elasticsearch gián đoạn.
- 13/12/2026 — Người học chốt hành vi lúc Elasticsearch gián đoạn và sau khi phục hồi. Đối chiếu đường lưu và nhánh tìm qua PostgreSQL trong mã nguồn. Tiếp tục với ranh giới transaction.
- 13/12/2026 — Người học giải thích đúng ca rollback và hậu quả khi commit sản phẩm trước rồi ghi outbox thất bại. Đối chiếu worker qua mã nguồn. Chờ dự đoán về ca dừng giữa cập nhật index và xóa bản ghi outbox.
- 13/12/2026 — Người học giải thích đúng vì sao worker gửi lại sau khi dừng và vì sao document không bị nhân đôi. Tiếp tục phân tích ca mất index khi outbox đã trống.
- 13/12/2026 — Người học phân biệt đúng retry và reindex. Đối chiếu lệnh nạp `product_id` từ PostgreSQL và giao bài viết hai assertion cho phản hồi API.
- 13/12/2026 — Review bài assertion và đã diễn tập gián đoạn thật trên PostgreSQL và Elasticsearch test riêng. Ca phục hồi đạt. Bản assertion còn phụ thuộc Pester và vị trí item đầu nên chờ sửa.
- 13/12/2026 — Review bản cuối của người học và chạy đạt 6/6 ca, gồm hai phản hồi thật đã lưu. Chuyển L23 sang `DONE`.
