# L04 — HTTP, REST, JSON và Network

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 06/11/2026
- Session bài học L04, thư mục `D:\Project\gearhub`, nhánh `main`, commit `491068d`.
- Mục tiêu theo [PLAN](../../PLAN.md): theo dõi API chi tiết sản phẩm, giải thích request/response và thử slug không tồn tại.

## Phạm vi và kiến thức cần ôn

- Nối kiến thức proxy từ [L03](L03-moi-truong-portable.md) với request trong Network. Đọc method, URL/path/query, headers, body, JSON và status code.

## Kết quả học và bài làm

Người học chạy Test-NetConnection và gửi kết quả False cho cả ba cổng 5173, 8080, 55432.

Theo kết quả người học gửi trong buổi:
- Trang danh sách hiển thị. Khi mở Keychron K2, Network ghi GET /api/v1/products/keychron-k2 trên cổng 5173, status 200. Người học đối chiếu slug cuối path với trường slug trong JSON và đọc tên Keychron K2.
- Người học dự đoán slug sai sẽ không tìm thấy sản phẩm, quan sát 404 Not Found và tự giải thích body có message “Không tìm thấy sản phẩm.” cùng code NOT_FOUND. Response header Content-Type là application/json.
- Trong Query String Parameters người học xác định source = network; response vẫn là Keychron K2.

## Bài tập và điều kiện hoàn thành

- [x] Tìm request API chi tiết Keychron K2 trong Network.
- [x] Tự giải thích request và response dựa trên quan sát.
- [x] Thử slug không tồn tại và so sánh kết quả.
- [x] Review và cập nhật tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git rev-parse --short HEAD` | Working tree sạch lúc mở bài, main tại 491068d | Trước cập nhật tài liệu |
| `rg` trong frontend và backend | Slug mẫu `keychron-k2`, API `GET /api/v1/products/keychron-k2`, proxy /api tới 8080 | Đối chiếu mã nguồn, chưa quan sát HTTP thực tế |

## Câu hỏi và việc còn dở

- Câu hỏi sâu về đăng nhập và HTTPS giữ cho L12/L29.

## Quyết định / phát hiện cần giữ

- L03 ghi nhận ba cổng đã dừng ngày 05/11 theo người học. Chọn bước khởi động dựa trên kết quả mới và [README](../../README.md).

## Điểm tiếp tục

- Hoàn thành L04. Bàn giao session chính chọn bài tiếp theo theo PLAN.

## Nhật ký các buổi

- 06/11/2026: mở bài, đối chiếu bàn giao L03 và chuẩn bị bài thực hành Network.
- 06/11/2026: review đạt đầu ra L04 theo PLAN dựa trên quan sát Network và lời giải thích của người học.
