# L05 — ERD, SQL, product/SKU và tồn kho

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 07/11/2026
- Session: bài học L05, nhận bàn giao từ session chính.
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub`, `main`, `06bc64a`; working tree sạch.
- Mục tiêu theo [PLAN](../../PLAN.md): vẽ quan hệ cốt lõi, đọc dữ liệu SKU bằng SQL, giải thích `stock`, `reserved`, `available`.

## Phạm vi và kiến thức cần ôn

- Bắt đầu từ `products` và `skus`; học khóa chính, khóa ngoại và quan hệ; mở rộng sang giỏ và đơn theo mức độ hiểu.
- Theo [L04](L04-http-rest-json-network.md), người học đã đọc slug/JSON Keychron K2, giải thích 200 và thử slug sai nhận 404. Đây là bằng chứng lịch sử.
- Cần kiểm tra khả năng chuyển từ dữ liệu API sang bảng, tự vẽ ERD và xây truy vấn SELECT từng bước.

## Kết quả học và bài làm

- Người học xác định đúng 1 dòng products, 2 dòng skus; hai SKU chung productID nhưng khác skuID. Tự phác thảo hai bảng và đánh dấu 1–N. Trợ giảng bổ sung đường nối và tên cột thực tế.
- Tính đúng các tình huống giả định: stock=10/reserved=3 → available=7; giữ thêm 2 → 10/5/5; xuất 2 chiếc đã giữ → 8/3/5. Tự giải thích stock và reserved cùng giảm khi xuất hàng đã giữ.
- Tự xây SELECT qua gợi ý từng bước: các cột label/stock/reserved, biểu thức AS available, WHERE stock - reserved > 0.
- Với JOIN, ban đầu dùng nhầm products.product_id; sau hai lượt nhắc đã sửa thành products.id. Câu cuối của người học:

```sql
SELECT products.name, skus.label, skus.stock - skus.reserved AS available
FROM products
JOIN skus ON products.id = skus.product_id
WHERE products.slug = 'keychron-k2';
```

- Dự đoán đúng truy vấn trên trả cả 2 SKU nếu một SKU available=0, vì chưa lọc lượng có thể bán.
- Người học gửi kết quả chạy truy vấn: 2 dòng Keychron K2, Brown available=16, Red available=15. Sau yêu cầu thêm stock/reserved, gửi bảng Brown 20/4/16 và Red 15/0/15. Trợ giảng đối chiếu phép tính đúng; đây là output người học gửi, không phải trợ giảng chạy lại SQL.
- Giải thích đúng giỏ cần sku_id vì SKU phân biệt biến thể. Ban đầu nhầm skus–cart_items là nhiều–nhiều và đảo phía skus–order_items. Trợ giảng giải thích bằng bảng ví dụ, phân biệt cả giỏ/đơn với từng dòng hàng; người học trả lời Brown xuất hiện 2 dòng, mỗi dòng chứa 1 SKU.
- Sau gợi ý, người học điền đúng sơ đồ quan hệ cốt lõi:

```text
products 1 → skus N
skus     1 → cart_items N
orders   1 → order_items N
skus     1 → order_items N
```

- Người học điền đúng `orders.id = order_items.order_id` và `skus.id = order_items.sku_id` sau gợi ý tên khóa. Quan hệ skus–cart_items và vai trò bảng trung gian accounts–skus đã được trợ giảng giải thích; chưa đánh giá khả năng tự thiết kế schema mới không có gợi ý.

## Bài tập và điều kiện hoàn thành

- [x] Người học giải thích được quan hệ product/SKU và các khóa.
- [x] Biểu diễn quan hệ cốt lõi, gồm liên kết với giỏ và đơn, sau giải thích/gợi ý như ghi trên.
- [x] Tự xây và chạy SELECT đọc dữ liệu SKU qua gợi ý.
- [x] Giải thích `stock`, `reserved`, `available` bằng tình huống cụ thể.
- [x] Đã review đầu ra theo PLAN và cập nhật tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short`, `git status --short --branch`, `git rev-parse --short HEAD` | Working tree sạch; main tại 06bc64a | Quan sát đầu buổi trước sửa tài liệu |
| `Get-Content` các tài liệu ngữ cảnh, architecture và V1; `Test-Path` ghi chú L05 | Đã đối chiếu schema; ghi chú L05 chưa tồn tại | Đọc file, chưa truy vấn database |
| Đọc README, use-tools.ps1; chạy `. .\scripts\use-tools.ps1`, `Get-Command`, `Test-Path`, `psql --version` | Có psql 18.3 tại `C:\Program Files\PostgreSQL\18\bin\psql.exe`; portable không có psql | Có thể dùng client đã cài; không cần JDBC |
| Kiểm tra TCP bằng TcpClient trên 127.0.0.1 các cổng 55432/8080/5173 | Cả ba False tại thời điểm kiểm tra | Chưa kết nối SQL; không suy ra dịch vụ ở cổng khác |
| `rg` cấu hình trong start-local.ps1, DatabaseTool.java, application.yml | Xác định database local gearhub, user gearhub, cổng 55432 | Không chạy script khởi tạo database |

| Người học gửi output SELECT JOIN, rồi output thêm stock/reserved | Brown 20/4/16; Red 15/0/15; 2 dòng Keychron K2 | Bằng chứng thực hành do người học gửi sau hướng dẫn kết nối psql; trợ giảng không chạy lại |
| Review sơ đồ, khóa nối và tình huống tồn kho trong chat | Đạt đầu ra L05 với mức hỗ trợ đã ghi | Không khẳng định người học đã tự thiết kế đầy đủ schema |

Chỉ sửa ghi chú và PROGRESS; không sửa code hay chạy test ứng dụng. Kiểm tra cổng False là thời điểm trước khi người học gửi output SQL, không phải trạng thái hiện tại.

## Câu hỏi và việc còn dở

- Nhãn tiếng Việt trong output psql bị lỗi hiển thị; chưa chẩn đoán encoding hoặc kiểm chứng dữ liệu gốc. Ghi backlog, không kết luận dữ liệu lưu bị hỏng.
- Cần ôn phân biệt cả đơn/giỏ với dòng hàng và tên khóa chính products.id khi gặp bài mới; không còn đầu ra bắt buộc còn thiếu của L05.

## Quyết định / phát hiện cần giữ

- Đối chiếu [architecture](../architecture.md) với [V1__core.sql](../../backend/src/main/resources/db/migration/V1__core.sql). ERD mô tả sản phẩm có SKU; riêng khóa ngoại trong V1 không bắt buộc mỗi product phải có ít nhất một SKU.
- Khi thực hành, đọc README, dùng `scripts/use-tools.ps1` và kiểm tra dịch vụ/công cụ tại thời điểm đó. Theo bàn giao, portable thiếu psql; cần xác nhận client sẵn có hoặc dùng JDBC. `DatabaseTool.java` là script khởi tạo, không phải trình truy vấn.
- Ưu tiên SELECT; không suy ra trạng thái PostgreSQL hiện tại từ ghi chú L04.

## Điểm tiếp tục

- L05 review đạt theo PLAN. Bàn giao session chính chọn bước tiếp theo; L06 là bài tiếp theo trong kế hoạch, chưa bắt đầu.
- Khi ôn SQL, dùng truy vấn và kết quả đã lưu ở mục bài làm; kiểm tra lại dịch vụ nếu thực hành tiếp.

## Nhật ký các buổi

- 07/11/2026: mở bài theo bàn giao, đọc ngữ cảnh và schema, chuẩn bị bài dự đoán đầu tiên; IN_PROGRESS.
- 07/11/2026: review quan hệ product/SKU, tính tồn kho và SELECT/JOIN; kiểm tra được psql 18.3, ba cổng local chưa nhận kết nối. Chờ người học thực hành SQL; giữ IN_PROGRESS.
- 07/11/2026: người học gửi kết quả SQL thật và hoàn thiện sơ đồ/khóa nối sau gợi ý. Review đạt ba đầu ra PLAN, chuyển DONE; giữ lỗi hiển thị tiếng Việt ở backlog.
