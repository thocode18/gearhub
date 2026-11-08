# L06 — Thiết kế UI và API contract

## Thông tin

- Trạng thái: DONE
- Ngày review đạt: 08/11/2026
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 07/11/2026 / 08/11/2026
- Session: bài học L06, nhận bàn giao từ session chính sau L05.
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `a269af1`; working tree sạch.
- Mục tiêu theo [PLAN](../../PLAN.md): phác thảo trang sản phẩm/checkout, trạng thái UI; viết input/output/lỗi của một API.

## Phạm vi và kiến thức cần ôn

- Wireframe, thông tin/thao tác cần thiết, trạng thái UI và API contract; ưu tiên người học tự viết trước, review từng bước nhỏ.
- [L05](L05-erd-sql-ton-kho.md): đã học product/SKU, SELECT/JOIN và stock/reserved/available. Output lịch sử Keychron K2: Brown 20/4/16, Red 15/0/15; không coi là tồn kho hiện tại.
- [L02](L02-user-stories-acceptance-criteria.md): dùng tiêu chí mua COD, hết hàng khi đặt, hủy đơn và phân biệt trạng thái đơn/tiền khi phù hợp.
- [L04](L04-http-rest-json-network.md): đã quan sát GET chi tiết sản phẩm, 200 và slug sai 404. Đối chiếu [API](../api.md) và mã nguồn liên quan sau khi người học tự viết contract.
- Cần giải thích: wireframe là bản phác bố cục/thông tin/thao tác; contract là thỏa thuận request/response, status và lỗi giữa UI với backend.

## Kết quả học và bài làm

### Thiết kế UI do người học đề xuất

- Trang sản phẩm: trái là slide nhiều ảnh; phải theo thứ tự thông tin sản phẩm → chọn SKU → giá/lượng có thể mua → chỉnh số lượng → thêm giỏ → khuyến mại. Dưới là so sánh/đề xuất hoặc đánh giá người mua.
- Người học tự xác định Red available=5 cho chọn 1–5; Brown hết hàng thì báo Hết hàng và vô hiệu hóa thêm giỏ. Trợ giảng làm rõ dùng available theo SKU, thông báo hết hàng nằm ngoài ô nhập số; ô số lượng ẩn hoặc vô hiệu hóa.
- Thêm giỏ thành công: toast và cập nhật số trên biểu tượng giỏ. Người học chọn đếm SKU khác nhau; trợ giảng diễn giải 2 Red + 1 Brown hiển thị 2. Đây là đề xuất, chưa kiểm chứng hoặc sửa ứng dụng.
- Checkout: người học nêu tên hàng, SKU, số lượng, thành tiền, tạm tính, mã giảm giá, tổng tiền; cho sửa số lượng/xóa hàng, chọn địa chỉ, thanh toán, đơn vị giao hàng nếu có, đặt hàng. Trợ giảng bổ sung đơn giá, phí vận chuyển và phân biệt địa chỉ nhận hàng với địa chỉ thanh toán. Người học chốt bố cục bằng chữ: trái là danh sách hàng; phải là thông tin nhận hàng/thanh toán, tổng tiền và nút Đặt hàng.
- Thiếu hàng khi đặt 2 Red nhưng chỉ còn 1: người học đề xuất thông báo và cho mua 1 hoặc chuyển chi tiết chọn SKU khác. Trợ giảng làm rõ chưa tạo đơn, đổi số lượng phải tính lại và xác nhận; không tự đổi SKU.
- Loading đặt hàng: người học chọn thông báo đang xử lý và khóa nút; trợ giảng đề xuất khóa thêm các mục làm thay đổi nội dung đơn.
- COD thành công: người học tự nêu thông báo đặt hàng thành công, chuyển chi tiết đơn; Chờ xác nhận / Chưa thanh toán.
- Checkout rỗng: người học chọn thông báo chưa có sản phẩm, nút Khám phá sản phẩm về danh sách, ẩn Đặt hàng.
- Phiên hết hạn: người học chọn thông báo cần đăng nhập và lưu checkout. Trợ giảng bổ sung quay lại checkout, kiểm tra giá/tồn/địa chỉ và không tự gửi lại đơn; giải thích 401 khác 403. Chưa kiểm tra khả năng tự giải thích khác biệt này.

### API contract và review

- Người học viết GET `/api/v1/products/keychron-k2`; nêu truyền slug. Trợ giảng chuẩn hóa `/api/v1/products/{slug}`, slug là path parameter, không cần body.
- Ban đầu người học nói response là danh sách sản phẩm và SKU; sau gợi ý phân biệt chi tiết một sản phẩm, tự liệt kê: sản phẩm có Name, image_url, description, brand, category; mỗi SKU có code, label, price, stock, reserved, available; status 200 OK.
- Đối chiếu mã nguồn ngày 08/11: `CatalogService.detail` trả các trường trên (tên chính xác là `name`), cùng id/slug/active/version/created_at; mỗi SKU còn có id/active. Response chi tiết có một image_url, chưa có danh sách ảnh phục vụ slide. `frontend/src/types.ts` dùng Product chung có price/available, nhưng method detail không trả hai trường đó ở cấp sản phẩm; không dùng interface thay bằng chứng response runtime.
- Người học tự nêu lỗi slug không tồn tại: 404 NOT FOUND, message “Không tìm thấy sản phẩm.” và code NOT_FOUND. Trợ giảng bổ sung dấu ngoặc/nháy cho JSON hợp lệ; nội dung khớp xử lý lỗi trong CatalogService.detail. Chưa chạy lại HTTP trong L06.
- Người học giải thích wireframe là phác thảo vị trí thông tin/thao tác để kiểm tra đáp ứng nhu cầu trước khi trang trí; cách diễn đạt bám phần giải thích đã học.
- Người học giải thích API contract là thỏa thuận FE/BE về endpoint, method, dữ liệu gửi/nhận, hỗ trợ làm song song và mock, kiểm thử và tài liệu. Review bổ sung status/lỗi; contract hỗ trợ sinh tài liệu/test khi có công cụ và đặc tả phù hợp, không tự động tạo các đầu ra đó chỉ vì đã viết mô tả.
- Kết luận: đạt đầu ra PLAN qua phác thảo bằng chữ, tình huống UI và contract một API. Các gợi ý/chỉnh sửa của trợ giảng ghi ở trên; không coi các thiết kế đề xuất là chức năng đã triển khai.

## Bài tập và điều kiện hoàn thành

- [x] Người học giải thích được ý chính của wireframe và API contract.
- [x] Phác thảo trang chi tiết sản phẩm và checkout bằng chữ.
- [x] Mô tả loading, rỗng, lỗi, thành công hoặc phiên hết hạn ở tình huống phù hợp.
- [x] Viết method/path, input, response, status và lỗi của một API qua gợi ý; đối chiếu mã nguồn và review.
- [x] Review đủ đầu ra theo PLAN, cập nhật ghi chú và tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short`, `git status --short --branch`, `git rev-parse --short HEAD` | Sạch; main tại a269af1 | Quan sát trước sửa tài liệu |
| `Get-Content` hướng dẫn, PLAN, PROGRESS, README session, TEMPLATE, L02/L04/L05 và docs/api.md | Đã đọc ngữ cảnh và tiêu chí | Không chạy lại ứng dụng hoặc API |
| `Test-Path docs/sessions/L06-ui-api-contract.md` | False | Tạo ghi chú theo cấu trúc TEMPLATE |
| 08/11: `git status --short`; đọc ghi chú, PROGRESS, types.ts, CatalogController/CatalogService bằng `Get-Content` và `rg` | Giữ thay đổi PROGRESS và ghi chú L06 đang có; đối chiếu cấu trúc response chi tiết từ code | Không gọi API runtime; review bài làm trong chat |
| 08/11: review bài làm với dòng L06 và điều kiện DONE trong PLAN | Đạt: hai phác thảo, trạng thái UI, input/output/lỗi API và giải thích khái niệm | Review thiết kế, không chạy test ứng dụng |

Chỉ cập nhật ghi chú và PROGRESS; chưa sửa code, chạy SQL hoặc test ứng dụng.

## Câu hỏi và việc còn dở

- Không còn đầu ra bắt buộc thiếu cho L06. Đề xuất UX chưa triển khai; slide nhiều ảnh cần mở rộng dữ liệu so với image_url đơn hiện có.

## Quyết định / phát hiện cần giữ

- Dùng Keychron K2 làm ví dụ xuyên suốt, nối dữ liệu SKU với nhu cầu UI và response API.
- Phân biệt thiết kế đề xuất với hành vi ứng dụng đã quan sát. Backlog phản hồi sau thêm giỏ ở [PROGRESS](../../PROGRESS.md) có thể dùng làm ví dụ UX; chưa triển khai.
- Chỉ chuyển sang sửa ứng dụng khi người học yêu cầu phù hợp phạm vi.

## Điểm tiếp tục

- L06 DONE; bàn giao session chính review/chọn bài. L07 — Git: issue, branch, commit và review là bài tiếp theo trong PLAN, chưa bắt đầu.
- Giữ đề xuất UI và lưu ý schema trong ghi chú này để tham khảo khi người học yêu cầu triển khai.

## Nhật ký các buổi

- 07/11/2026: mở L06 theo bàn giao, đọc ngữ cảnh, tạo ghi chú và cập nhật tiến độ IN_PROGRESS; chuẩn bị bài tập đầu tiên, chưa có kết quả học mới.
- 08/11/2026: lưu bài làm trang sản phẩm, nội dung checkout, các trạng thái UI và request/response API đang làm; đối chiếu code, giữ IN_PROGRESS vì còn đầu ra chưa hoàn thiện.
- 08/11/2026: người học hoàn thiện lỗi 404, bố cục checkout và giải thích wireframe/API contract; review đủ đầu ra, chuyển DONE. Chỉ sửa tài liệu; chưa mở bài mới.
