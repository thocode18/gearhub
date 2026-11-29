# L16 — Giỏ hàng và địa chỉ của khách

## Thông tin

- Trạng thái `DONE`, review đạt ngày 29/11/2026.
- Ngày bắt đầu và cập nhật 29/11/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `022a24d` khi bắt đầu.
- Mục tiêu và đầu ra theo [phiếu L16 trong PLAN](../../PLAN.md#bài-mở-đầu-theo-cách-mới--l16).

## Phạm vi và kiến thức cần ôn

- Cập nhật số lượng trong giỏ khi tồn có thể mua thay đổi, kiểm tra tồn ở checkout và ràng buộc địa chỉ với tài khoản hiện tại.
- Bàn giao từ [L15](L15-quan-tri-san-pham-sku-anh-xung-dot.md), đã review đạt tình huống lưu từ form cũ.

## Từ bài toán đến giải pháp

- Khách muốn đổi số lượng của một SKU trong giỏ từ 1 lên 5. Lúc mở giỏ còn 5 chiếc có thể mua. Trước khi khách bấm lưu, con số này giảm còn 2.
- Người học chọn lưu 5. Sau khi tải lại trang, giỏ hiển thị 5 chiếc đã lưu. Trợ giảng bổ sung cảnh báo khi số lượng đã lưu vượt số có thể mua.
- Tiêu chí chấp nhận dự thảo cho SKU đang bán, giỏ ban đầu lưu 1, khách bấm lưu 5.
  - Còn đủ 5 chiếc có thể mua → lưu thành công, tải lại vẫn thấy 5 và ô cảnh báo thiếu tồn không xuất hiện.
  - Chỉ còn 2 chiếc có thể mua → lưu thành công, tải lại vẫn thấy 5. Nếu tồn vẫn là 2, giỏ báo chỉ có thể mua 2 và hướng dẫn khách giảm số lượng để tiếp tục.

## Kết quả học và bài làm

- Người học xác định số lượng được lưu và hiển thị sau khi tải lại đều là 5 trong ca tồn giảm.
- Người học đề xuất API đọc giỏ trả tên, giá, số lượng đã chọn và số lượng còn lại trong kho. Trợ giảng đối chiếu với `name`, `price`, `quantity` và `available`, làm rõ `available` là lượng có thể mua sau khi trừ phần đã giữ chỗ.
- Người học xác định cần gửi thông tin SKU để chọn đúng dòng. Trợ giảng bổ sung số lượng mới trong body và đối chiếu request `PUT /api/v1/cart/{sku}`. Backend lấy tài khoản hiện tại từ `Actor.current().id()` và ghi theo cặp `account_id`, `sku_id`.
- Người học tự sửa [cảnh báo trong CartView.vue](../../frontend/src/views/CartView.vue#L127) để đưa `item.available` vào câu hướng dẫn giảm số lượng. Review phát hiện hai điều kiện `v-if` cùng đúng khi SKU ngừng bán, làm hiện cả hướng dẫn giảm số lượng và cảnh báo cũ.
- Ở bản sửa thứ hai, người học giữ hai `v-if` và đổi `||` thành `&&` ở nhánh mới. Vì điều kiện vẫn dùng `!item.active`, cảnh báo thiếu tồn chỉ có thể hiện khi SKU ngừng bán.
- Ở bản sửa thứ ba, người học đặt `v-if="!item.active"` trước và dùng `v-else-if` cho cảnh báo thiếu tồn. Cấu trúc này ưu tiên nhánh ngừng bán. Điều kiện `!item.active` lặp lại ở `v-else-if` làm nhánh sau luôn bị bỏ qua.
- Người học sửa `v-else-if` còn `item.available < item.quantity`. Đã review diff. Nhánh ngừng bán được ưu tiên và nhánh thiếu tồn hoạt động khi SKU đang bán.
- Người học xác định backend cần kiểm tra `available` khi checkout và báo thiếu nếu số muốn mua lớn hơn. Trợ giảng làm rõ lần cập nhật giỏ chỉ lưu ý định mua của tài khoản. Checkout kiểm tra tồn dùng chung sau khi khóa SKU và trả `409 OUT_OF_STOCK` trước khi tạo đơn hoặc giữ hàng nếu thiếu.
- Người học đề xuất kiểm tra ID khách hàng cùng với ID địa chỉ. Trợ giảng đối chiếu `account_id` trong bảng `addresses` và ghi rõ `uid` đến từ tài khoản đã xác thực qua `Actor.current().id()` trong [OrderController](../../backend/src/main/java/dev/gearhub/commerce/OrderController.java#L27).
- Sau khi đối chiếu hai điều kiện truy vấn, người học dự đoán đúng địa chỉ của B không khớp với tài khoản A nên checkout không thể tạo đơn. Trợ giảng xác nhận [Db.one()](../../backend/src/main/java/dev/gearhub/common/Db.java#L23) trả lỗi `404 NOT_FOUND` khi truy vấn không có dòng nào.

## Bài tập và điều kiện hoàn thành

- [x] Chốt lưu số lượng mong muốn và review đánh đổi giữa giữ ý định mua với yêu cầu khách điều chỉnh ngay.
- [x] Thiết kế và tự làm một cải tiến giỏ hàng qua Vue, API và dữ liệu liên quan.
- [x] Review diff và kiểm chứng ca lưu hợp lệ cùng ca tồn thay đổi ở tầng Vue với API giả lập.
- [x] Giải thích vì sao checkout kiểm tra tồn khi giữ hàng và áp dụng quy tắc ràng buộc địa chỉ với tài khoản hiện tại.
- [x] Ghi kết quả thực hành, bằng chứng và tiến độ.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `022a24d` trước khi cập nhật tài liệu. | Quan sát local ngày 29/11. |
| Đọc hướng dẫn, kế hoạch, tiến độ, quy trình session, mẫu ghi chú và bàn giao L15 | Xác nhận L15 đã `DONE` và dùng tình huống tồn giảm để mở L16. | Chưa chạy ứng dụng, truy vấn database hay chạy test. |
| Đọc truy vấn `GET /api/v1/cart` trong [CartController](../../backend/src/main/java/dev/gearhub/commerce/CartController.java#L26) và điều kiện cảnh báo trong [CartView.vue](../../frontend/src/views/CartView.vue#L127) | `quantity` đến từ `cart_items`, `available` được tính từ `skus.stock - skus.reserved`. Vue dùng hai giá trị để nhận biết thiếu tồn. | Đối chiếu mã nguồn. |
| Đọc `PUT /api/v1/cart/{sku}`, `update()` và định nghĩa [cart_items](../../backend/src/main/resources/db/migration/V1__core.sql#L35) | Vue gửi ID SKU và số lượng mới, rồi tải lại giỏ sau khi lưu. Backend kiểm tra SKU và sản phẩm đang bán. Validation API và ràng buộc DB giới hạn `quantity` từ 1 đến 99. | Đối chiếu mã nguồn. |
| `npm.cmd test -- <component-test-tạm>` | 2/3 ca đạt. Đổi từ 1 lên 5 gọi đúng PUT và đọc lại giỏ. Khi API trả `available = 5`, cảnh báo ẩn. Khi API trả `available = 2`, số lượng vẫn là 5 và cảnh báo nêu có thể mua 2. Ca `active = false`, `available = 5` thất bại vì hiện hai cảnh báo. | Vitest và Vue Test Utils với API giả lập, đã xóa tệp test tạm sau khi chạy. Chưa kiểm chứng lưu vào PostgreSQL. |
| `npm.cmd run type-check` và `npm.cmd test` trong `frontend` | Kiểm tra kiểu đạt và bộ test sẵn có đạt 5/5. | Hai lệnh chạy sau khi đã xóa tệp test tạm. |
| Chạy lại `npm.cmd test -- <component-test-tạm>` trên bản sửa thứ hai, thêm ca SKU ngừng bán và thiếu tồn | 2/4 ca đạt. SKU đang bán và đủ tồn ẩn cảnh báo. SKU ngừng bán và đủ tồn chỉ hiện cảnh báo cũ. SKU đang bán và thiếu tồn bị ẩn cảnh báo. SKU ngừng bán và thiếu tồn vẫn hiện hai cảnh báo. | API giả lập. Đã xóa tệp test tạm sau khi chạy. |
| Chạy lại `npm.cmd test -- <component-test-tạm>` trên bản sửa thứ ba | 3/4 ca đạt. Cả hai ca SKU ngừng bán đều chỉ hiện cảnh báo cũ. Ca SKU đang bán và `available = 2` vẫn thiếu cảnh báo. | API giả lập. Đã xóa tệp test tạm sau khi chạy. |
| Chạy lại `npm.cmd test -- <component-test-tạm>` sau khi người học sửa điều kiện cuối | 4/4 ca đạt. SKU đang bán lưu và hiển thị 5, chỉ hiện cảnh báo khi API đọc lại trả `available = 2`. Hai ca SKU ngừng bán đều chỉ hiện cảnh báo cũ. | API giả lập. Đã xóa tệp test tạm sau khi chạy. |
| Chạy lại `npm.cmd run type-check` và `npm.cmd test` trong `frontend` trên bản sửa cuối | Kiểm tra kiểu đạt và bộ test sẵn có đạt 5/5. | Chưa chạy kiểm thử tích hợp PostgreSQL. |
| Đọc [OrderService.checkout](../../backend/src/main/java/dev/gearhub/commerce/OrderService.java#L65) | Checkout chọn địa chỉ theo `id` và `account_id`, khóa dòng SKU, kiểm tra `stock - reserved` trước khi tăng `reserved` trong transaction. | Đối chiếu mã nguồn để chuẩn bị review với người học. |
| Đối chiếu `Db.one()` và dự đoán của người học, kiểm tra lại diff `CartView.vue` | Ca địa chỉ thuộc tài khoản khác dẫn tới `404 NOT_FOUND` trước khi tạo đơn. Diff UI trùng với bản đã đạt 4/4 ca component. | Review mã nguồn và diff. Bằng chứng chạy test là kết quả ghi ở trên. |

## Câu hỏi và việc còn dở

- Đã review đủ đầu ra theo PLAN.

## Quyết định và phát hiện cần giữ

- Giả định giỏ đã lưu 1 chiếc trước lúc chỉnh để có thể xác định rõ dữ liệu trước và sau lần lưu.
- Lưu 5 giữ được ý định mua của khách và cần cảnh báo rõ để khách điều chỉnh. Từ chối lần lưu giữ giỏ ở 1 và buộc khách sửa yêu cầu ngay.
- API đã cung cấp `available`. Chọn cải tiến phần cảnh báo Vue để dùng dữ liệu này hiển thị số có thể mua và hướng dẫn khách giảm số lượng.

## Điểm tiếp tục

- Bàn giao kết quả L16 cho session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 29/11/2026 — Mở bài L16 sau bàn giao L15. Trạng thái `IN_PROGRESS`, chờ người học quyết định hành vi ở tình huống tồn giảm.
- 29/11/2026 — Người học chọn lưu 5 và tải lại vẫn thấy 5. Trợ giảng phác thảo hai tiêu chí chấp nhận. Chưa kiểm chứng trên ứng dụng.
- 29/11/2026 — Review bản sửa cảnh báo do người học viết. Kiểm chứng bằng component test với API giả lập, phát hiện hai cảnh báo cùng xuất hiện khi SKU ngừng bán. Giữ `IN_PROGRESS`.
- 29/11/2026 — Review bản sửa thứ hai do người học viết. Chạy lại component test, thêm ca ngừng bán và thiếu tồn. Điều kiện của cảnh báo mới cần sửa. Giữ `IN_PROGRESS`.
- 29/11/2026 — Chạy lại component test sau khi người học dùng `v-else-if`. Hai ca ngừng bán đạt. Còn sửa điều kiện lặp trong nhánh thiếu tồn. Giữ `IN_PROGRESS`.
- 29/11/2026 — Bản sửa điều kiện cuối đạt 4/4 ca component với API giả lập. Kiểm tra kiểu và 5 test sẵn có đạt. Chuyển sang review tồn và địa chỉ ở checkout.
- 29/11/2026 — Người học giải thích cần đọc tồn có thể mua lúc checkout. Đối chiếu mã nguồn về kiểm tra trước khi giữ hàng và chuyển sang câu hỏi địa chỉ.
- 29/11/2026 — Review đạt. Người học áp dụng đúng kiểm tra quyền sở hữu địa chỉ cho ca hai tài khoản. Kết hợp diff và kết quả kiểm chứng Vue, chuyển `DONE` và bàn giao session chính.
