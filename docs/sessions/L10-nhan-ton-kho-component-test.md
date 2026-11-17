# L10 — Thay đổi đầu tiên và component test

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 16/11/2026 / 17/11/2026
- Session L10, `D:\Project\gearhub`, nhánh `main`, commit `d1e3feb`.
- Mục tiêu theo [PLAN](../../PLAN.md) là tự thêm nhãn “Sắp hết hàng” và kiểm tra hành vi hiển thị.

## Phạm vi và kiến thức cần ôn

Theo [ghi chú L09](L09-java-controller-database.md), người học đã giải thích được available của từng SKU. Trong ProductView.vue, selected được tính từ skuId của phiên bản đang chọn.

## Kết quả học và bài làm

- Người học tự dự đoán đúng 0 ẩn, 1 hiện, 3 hiện, 4 ẩn và tự viết điều kiện `selected && selected.available > 0 && selected.available < 4`. Đã chèn nhãn vào đoạn hiển thị tồn kho theo gợi ý vị trí.
- Trong chat, người học điền đúng bảng `it.each` và selector radio cho SKU có id `sku-3`. Khi viết assertion, ban đầu so kết quả `.includes()` với số 1. Trợ giảng đã cung cấp câu so sánh với `showsLabel`; người học nhận ra nhãn ẩn đúng ở mốc 4 cho kết quả false và test đạt.

## Bài tập và điều kiện hoàn thành

Người học đã lưu bốn SKU mẫu và viết test chuyển 3 → 4 theo khung mock/mount được hướng dẫn. Sau góp ý, đã sửa thứ tự SKU và đưa các thao tác vào trong `it(...)`.

- [x] Giải thích điều kiện hiển thị và tự thêm nhãn theo selected.available.
- [x] Viết component test cho 0, 1, 3, 4 và kiểm tra khi chuyển SKU. Người học bổ sung hai lượt chọn 1 rồi 0; đã review cả bốn kỳ vọng trên cùng component.
- [x] Kiểm tra luồng xem sản phẩm, thêm giỏ, chạy test và build gồm type-check.
- [x] Tự review điều kiện trong diff qua câu hỏi tình huống. Sau gợi ý phân biệt tồn của sản phẩm với tồn của phiên bản, người học xác định Brown còn 2 thì nhãn hiện, đổi sang Red thì `selected.available = 6` và nhãn ẩn vì 6 > 3.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git rev-parse --short HEAD` | Working tree sạch lúc mở bài, main tại d1e3feb | Quan sát local |
| Đọc ProductView.vue, kiểu Sku, cấu hình Vitest, scripts và test StatusBadge | Vitest chạy trong jsdom, test mẫu dùng mount | Chưa chạy ứng dụng hoặc test |
| `git diff -- frontend/src/views/ProductView.vue` | Có nhãn và điều kiện đúng ở đoạn tồn kho | Review mã nguồn; chưa kiểm tra hành vi lúc chạy |
| Chạy riêng `src/views/ProductView.test.ts` bằng Vitest | 1 file, 1 test đạt | Output người học gửi. Đối chiếu file thấy hai assertion kiểm tra mốc 3 rồi 4 trên cùng component. |
| Trợ giảng chạy `npm.cmd test` trong frontend với công cụ portable sau khi người học bổ sung hai mốc | 3 file, 5 test đạt | File ProductView.test.ts đã lưu kiểm tra lần lượt 3 hiện, 4 ẩn, 1 hiện, 0 ẩn. API được mock. |
| Trợ giảng chạy `npm.cmd run build` trong frontend | Type-check và Vite build đạt | Chưa thử luồng thêm giỏ trên ứng dụng ở lượt review này. |
| Người học chọn Brown và thêm một chiếc trên trang sản phẩm | Dòng “brown switch” trong giỏ tăng từ 1 lên 2 | Kết quả người học báo ngày 17/11, đối chiếu theo tên phiên bản |

## Câu hỏi và việc còn dở

Đã review đủ các đầu ra L10 theo PLAN.

## Quyết định / phát hiện cần giữ

Lấy available của SKU đang chọn để nhãn cập nhật khi đổi phiên bản.

## Điểm tiếp tục

Bàn giao session chính chọn bài tiếp theo. Code, test và ghi chú L10 đang ở working tree trên nhánh `main`, HEAD `d1e3feb`; chưa có commit L10.

## Nhật ký các buổi

- 16/11/2026 — Mở bài, giao bài dự đoán trước khi sửa code.
- 17/11/2026 — Sau khi làm rõ nghĩa của phiên bản, người học đối chiếu Brown với dòng giỏ. Đã kiểm tra tên test trong file mô tả đủ bốn mốc.
- 17/11/2026 — Review đạt câu hỏi cuối khi đổi SKU sang Red. Hoàn thành L10.
