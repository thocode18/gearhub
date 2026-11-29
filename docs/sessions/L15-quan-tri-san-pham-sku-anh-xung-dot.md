# L15 — Quản trị sản phẩm, SKU, ảnh và xung đột sửa

## Thông tin

- Trạng thái `DONE`.
- Ngày bắt đầu và hoàn thành 29/11/2026 (Asia/Bangkok).
- Session L15 trong `D:\Project\gearhub`, nhánh `main`, HEAD `74d99ab` khi mở bài.
- Theo [PLAN](../../PLAN.md), tạo và sửa sản phẩm nhiều SKU, thử ảnh không hợp lệ và lưu từ form có `version` cũ, rồi review validation phía backend và phản hồi trên UI.

## Phạm vi và kiến thức cần ôn

- Từ [L14](L14-phan-quyen-quyen-so-huu-du-lieu.md), người học đã phân biệt quyền theo vai trò và quyền sở hữu dữ liệu. Áp dụng kiến thức về vai trò khi kiểm tra truy cập trang quản trị và API danh mục dành cho nhân viên.
- Đối chiếu luồng tạo, sửa và tải ảnh trong [AdminView.vue](../../frontend/src/views/AdminView.vue), [CatalogController.java](../../backend/src/main/java/dev/gearhub/catalog/CatalogController.java) và [CatalogService.java](../../backend/src/main/java/dev/gearhub/catalog/CatalogService.java) sau khi có quan sát từ người học.

## Kết quả học và bài làm

- Người học báo đã đăng nhập vào trang quản trị và thấy danh sách sản phẩm trong `/admin` trên GearHub local.
- Người học báo lưu sản phẩm mẫu thành công. Dòng sản phẩm hiển thị **Có thể bán** là 30 và **Giá từ** là 100.000 ₫.
- Theo đề nghị của người học, trợ giảng đọc API local và xác nhận sản phẩm **Bàn Phím Cơ** (`ban-phim-co`), thương hiệu Dell, đang hiển thị, chưa có ảnh và có `version` bằng 0 tại thời điểm đọc. SKU `Red` có giá 100.000 ₫ và tồn vật lý 10. SKU `Green` có giá 120.000 ₫ và tồn vật lý 20. Cả hai đang bán và đều có số lượng giữ chỗ bằng 0.
- Người học dự đoán đúng **Giá từ** là 90.000 ₫ và **Có thể bán** là 35 khi đổi `Green` thành 90.000 ₫ và tồn vật lý 25. Sau hướng dẫn đối chiếu danh sách và mở lại form, người học xác nhận kết quả khớp. Đây là kết quả do người học báo.
- Người học báo UI hiện “Chỉ chấp nhận PNG hoặc JPEG.” ở đầu trang và không hiện ảnh xem trước sau khi chọn tệp văn bản có đuôi `.png`. Chưa ghi nhận status của request tải ảnh từ Network.
- Sau khi lưu tồn `Green` bằng 26 ở tab A, người học báo tab B hiện “Sản phẩm đã thay đổi. Hãy tải lại trước khi sửa.” Mở lại form ở tab A cho thấy `Green` có tồn 26, `Red` vẫn có giá 100.000 ₫. Người học chưa báo dự đoán hoặc JSON từ Network. Mã nguồn ánh xạ thông báo này sang HTTP `409` và `code` `STALE_PRODUCT`.
- Trợ giảng đối chiếu `@Valid` và điều kiện cập nhật theo `id` cùng `version` ở backend, cách API client đọc `message` và cách form hiển thị thông báo. Trong review có hướng dẫn, người học giải thích đúng rằng bỏ kiểm tra `version` có thể làm tồn `Green` từ 26 trở về 25 vì form cũ vẫn gửi cả danh sách SKU. Người học đề xuất tải lại trang trước khi lưu để giữ tồn 26. Trợ giảng làm rõ cần mở lại form rồi áp dụng lại thay đổi giá trên dữ liệu vừa tải.

## Bài tập và điều kiện hoàn thành

- [x] Tạo và sửa một sản phẩm mẫu có hai SKU, kiểm tra dữ liệu sau khi lưu.
- [x] Thử tải tệp mẫu vô hại có định dạng không hợp lệ và ghi phản hồi quan sát được.
- [x] Thử lưu từ form cũ và kiểm tra lần lưu đầu tiên được giữ lại.
- [x] Người học giải thích cách `version` bảo vệ thay đổi đã lưu, kể cả khi hai tab sửa hai SKU khác nhau.
- [x] Đối chiếu kết quả thực hành với validation backend và cách UI báo kết quả, rồi cập nhật ghi chú và tiến độ sau review.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git log -1`, `git worktree list` | Working tree sạch trên `main` tại `74d99ab` khi mở bài. | Quan sát local ngày 29/11. |
| Đọc [README](../../README.md), route `/admin`, form quản trị và mã xử lý danh mục liên quan | Xác định điều kiện vào `/admin`, các trường của form tạo sản phẩm và vị trí cần đọc khi review. | Đối chiếu mã nguồn. Trợ giảng chưa chạy ứng dụng hoặc integration test trong buổi này. |
| `Invoke-RestMethod` gửi GET `/api/v1/products?sort=newest&size=12` và GET `/api/v1/products/ban-phim-co` | API local xác nhận sản phẩm và hai SKU với số liệu ở trên. | Lần đầu sandbox chặn kết nối loopback. Hai lệnh đọc thành công sau khi được cấp quyền. |
| Gửi lại GET chi tiết và danh sách công khai sau thực hành, rồi dùng `psql` đọc `products` và `skus` trong transaction `READ ONLY` trên database local. | GET chi tiết trả `NOT_FOUND`. Truy vấn xác nhận sản phẩm mẫu có `active = false`, `version = 2`, `Green` có giá 90.000 ₫ và tồn 26, `Red` có giá 100.000 ₫ và tồn 10. | API công khai lọc sản phẩm ẩn. Truy vấn chỉ đọc xác nhận trạng thái đã lưu, không quan sát phản hồi HTTP của lần lưu ở tab B. |

## Câu hỏi và việc còn dở

- Đã review đủ đầu ra theo PLAN.

## Quyết định / phát hiện cần giữ

- Dùng sản phẩm và ảnh mẫu riêng trên GearHub local để giữ dữ liệu cũ. Người học tự thực hành và ghi quan sát trước khi review.
- Nếu cần đăng nhập quản trị, dùng cấu hình bootstrap trong `.env` và thiết lập MFA theo [README](../../README.md). Giữ thông tin đăng nhập và mã MFA trên máy.

## Điểm tiếp tục

- Bàn giao kết quả L15 cho session chính chọn bài tiếp theo.

## Nhật ký các buổi

- 29/11/2026 — Mở L15 sau bàn giao L14, đối chiếu hướng dẫn chạy ứng dụng và mã nguồn liên quan. Trạng thái `IN_PROGRESS`, chờ kết quả kiểm tra `/admin`.
- 29/11/2026 — Người học xác nhận đã vào danh sách sản phẩm. Trợ giảng hướng dẫn bước tạo một sản phẩm mẫu có hai SKU trên UI.
- 29/11/2026 — Người học báo đã lưu sản phẩm mẫu và đọc hai giá trị tổng hợp trên danh sách. Trợ giảng giao bước sửa tồn kho một SKU và kiểm tra lại sau khi lưu.
- 29/11/2026 — Người học đề nghị kiểm tra dữ liệu sản phẩm trước khi đặt tình huống. Trợ giảng đọc API local và dùng giá cùng tồn kho quan sát được để cụ thể hóa bài tập trên `Green`.
- 29/11/2026 — Người học dự đoán đúng hai cột tổng hợp và xác nhận kết quả lưu `Green`. Chuyển sang thử ảnh lỗi.
- 29/11/2026 — Người học thử tệp ảnh lỗi và báo thông báo cùng trạng thái xem trước. Trợ giảng nối kết quả với kiểm tra nội dung tệp ở backend và giao tình huống hai tab lưu cùng sản phẩm.
- 29/11/2026 — Người học thực hành hai tab và xác nhận thay đổi từ A được giữ. Trợ giảng đọc lại API, truy vấn PostgreSQL chỉ đọc để kiểm chứng trạng thái và review mã nguồn. Chuyển `NEEDS_REVIEW` trong lúc chờ phần giải thích của người học.
- 29/11/2026 — Review đạt. Người học giải thích đúng rủi ro ghi đè từ form cũ và cách tải lại để giữ thay đổi đã lưu. Chuyển `DONE` và bàn giao session chính.
