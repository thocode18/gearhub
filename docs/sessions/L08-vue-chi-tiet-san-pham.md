# L08 — Đọc Vue theo luồng chi tiết sản phẩm

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 14/11/2026
- Session: L08 — Đọc Vue theo luồng chi tiết sản phẩm
- Thư mục / nhánh / commit: D:\Project\gearhub, `codex/l07-git-practice`, `36559af`
- Đầu ra theo [PLAN](../../PLAN.md): giải thích route, ref/computed/watch, API client và trạng thái giao diện.

## Phạm vi và kiến thức cần ôn

Theo trang Keychron K2 từ URL đến dữ liệu sản phẩm, lựa chọn SKU và thêm giỏ. Liên hệ request đã quan sát ở L04, tồn theo SKU ở L05 và trạng thái UI ở L06.

## Kết quả học và bài làm

Người học xác định đúng slug, GET /api/v1/products/keychron-k2 và nơi nhận dữ liệu product.value. Tự giải thích đổi SKU dùng danh sách đã tải, đổi slug kích hoạt watch. Dự đoán đúng nội dung cũ vẫn hiện nếu bỏ bước gán null; nhận diện loading, lỗi và nút bị khóa khi hết hàng. Sau gợi ý đã phân biệt ID với đối tượng SKU, hiểu next giữ đường dẫn trước đăng nhập. Người học báo đã thử sửa số lượng trong giỏ và phân biệt được với thao tác thêm từ trang chi tiết; dự đoán đúng kết quả 2 Red và 1 Brown.

## Bài tập và điều kiện hoàn thành

- [x] Xác định slug từ route và giải thích khi nào watch gọi API.
- [x] Theo dõi dữ liệu trả về vào product, cách skuId và selected quyết định giá và tồn hiển thị.
- [x] Giải thích trạng thái tải, lỗi và luồng thêm giỏ qua API client.
- [x] Review lời giải thích của người học và cập nhật tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| Trợ giảng chạy `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trước khi mở bài, HEAD 36559af | Quan sát local ngày 14/11 |
| Đọc router.ts và ProductView.vue | Đã đối chiếu route sản phẩm và nơi view đọc tham số | Đọc code, chưa chạy ứng dụng |

## Câu hỏi và việc còn dở

Đã review đủ đầu ra L08 qua câu trả lời và dự đoán theo code.

## Quyết định / phát hiện cần giữ

Phần sửa nhãn sắp hết hàng và component test thuộc L10.

## Điểm tiếp tục

Bàn giao session chính chọn L09.

## Nhật ký các buổi

- 14/11/2026: Mở bài và giao nhiệm vụ đọc route đầu tiên.
- 14/11/2026: Trợ giảng đọc api.ts, đối chiếu hai hàm cập nhật giỏ trong ProductView.vue và CartView.vue. Review đạt theo PLAN qua hỏi đáp; trợ giảng chưa chạy ứng dụng hoặc test.
