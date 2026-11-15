# L09 — Đọc Java từ controller tới database

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 15/11/2026
- Session L09, thư mục `D:\Project\gearhub`, nhánh `main`, commit `01550f5`.
- Mục tiêu theo [PLAN](../../PLAN.md) là lần theo request chi tiết tới database và dữ liệu phản hồi, rồi kiểm chứng bằng breakpoint hoặc log.

## Phạm vi và kiến thức cần ôn

Theo [bàn giao L08](L08-vue-chi-tiet-san-pham.md), người học đã theo được slug tới GET và dữ liệu nhận ở Vue. L09 tiếp nối từ lúc backend nhận GET đó.

## Kết quả học và bài làm

Người học xác định đúng hàm detail, slug và staff. Sau gợi ý về phép OR, đã phân biệt đúng hai đường dẫn tới 404 (Optional rỗng tại repository hoặc sau filter). Đọc đúng cặp name/Keychron K2, khóa product_id liên kết SKU và available = 10 − 3 = 7.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích luồng Controller → Service → Repository/SQL → dữ liệu JSON, gồm điều kiện trả 404.
- [x] Phân biệt entity Product với Map chứa dữ liệu sản phẩm và danh sách SKU.
- [x] Thử breakpoint hoặc log và ghi nhận vị trí cùng giá trị quan sát được khi gọi API.
- [x] Review lời giải thích, kết quả thực hành và cập nhật tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git rev-parse --short HEAD` | Working tree sạch lúc mở bài, HEAD 01550f5 | Quan sát local |
| Đọc code catalog và migration mẫu | Nhận diện đường dẫn GET và slug trong dữ liệu mẫu | Đọc mã nguồn, chưa quan sát request lúc chạy |
| Người học dùng Select-String lọc backend.log theo dấu L09 detail | Dòng 51 ghi `L09 detail slug=keychron-k2 staff=false` | Output người học gửi. Trợ giảng đối chiếu dòng in ở đầu CatalogService.detail trong mã nguồn. |

## Câu hỏi và việc còn dở

Đã review câu tổng kết. Người học xác định Map được trả về. Sau khi làm rõ bảng skus cung cấp dữ liệu và product_id dùng để lọc, người học dự đoán đúng rằng bỏ riêng lệnh thêm skus thì JSON còn name và thiếu khóa skus.

## Quyết định / phát hiện cần giữ

Dùng log theo cách người học chạy start-local.ps1. Người học thực hành với dòng log và lệnh lọc do trợ giảng hướng dẫn.

## Điểm tiếp tục

Bàn giao session chính chọn bài sau L09.

## Nhật ký các buổi

- 15/11/2026 — Mở L09 sau khi L08 đạt review ngày 14/11. Bắt đầu bằng bài đọc controller.
- 15/11/2026 — Review đạt qua đọc code, dự đoán JSON và log request thực tế do người học gửi.
