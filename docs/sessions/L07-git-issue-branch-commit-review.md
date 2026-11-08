# L07 — Git: issue, branch, commit và review

## Thông tin

- Trạng thái: IN_PROGRESS
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 08/11/2026 / 08/11/2026
- Session: bài học L07, nhận bàn giao từ session chính sau L06.
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `05e2cae`; working tree sạch trước cập nhật ghi chú.
- Mục tiêu theo [PLAN](../../PLAN.md): người học tạo nhánh học tập, thực hiện commit nhỏ, đọc diff và mô tả thay đổi cùng cách kiểm tra.

## Phạm vi và kiến thức cần ôn

- Issue, branch, working tree, staging area, commit, remote và tự review.
- Tiền đề: [L06](L06-ui-api-contract.md) DONE; toast sau thêm giỏ là thiết kế đề xuất, có thể dùng làm ví dụ issue nhỏ.
- Chưa có bằng chứng thực hành L07. Dạy qua kết quả lệnh, để người học tự thao tác.

## Kết quả học và bài làm

- Chưa nhận bài làm; đã giao bước đầu chạy `git status` và giải thích nhánh/trạng thái file.

### Issue — Bổ sung tài liệu mô tả phản hồi sau khi thêm giỏ

- Vấn đề / lý do cần thay đổi: Cần mô tả phản hồi cho người dùng sau khi thêm giỏ thành công.
- Nội dung tài liệu cần bổ sung: Toast có thể ghi rõ: “Đã thêm 2 Keychron K2 — Red vào giỏ hàng”, kèm nút “Xem giỏ hàng”. Số trên biểu tượng giỏ đếm số SKU khác nhau; ví dụ giỏ có 2 Red và 1 Brown thì hiển thị 2.
- Phạm vi: ghi lại thiết kế đề xuất; chưa triển khai hoặc kiểm chứng giao diện hiện tại.

Tiêu chí chấp nhận:

1. Tài liệu mô tả toast gồm số lượng, tên sản phẩm, SKU và nút “Xem giỏ hàng”.
2. Tài liệu nêu số trên biểu tượng giỏ đếm số SKU khác nhau, kèm ví dụ minh họa.

Review: người học tự viết issue và sửa file; trợ giảng chỉnh tiêu đề, định dạng và tiêu chí để thể hiện đúng phạm vi tài liệu, bổ sung ví dụ theo lựa chọn L06.

- Mô tả tự review (thay đổi, lý do, cách kiểm tra): chờ bài làm thực tế.

## Bài tập và điều kiện hoàn thành

- [ ] Phân biệt working tree, staging area, commit và remote qua kết quả lệnh.
- [ ] Viết issue nhỏ với tiêu chí chấp nhận trong ghi chú.
- [ ] Tự tạo nhánh học tập với tiền tố `codex/`.
- [ ] Tự sửa một tài liệu nhỏ, đọc diff trước khi stage, chỉ stage file đã chọn và tạo commit.
- [ ] Tự mô tả thay đổi và cách kiểm tra; review đạt đầu ra PLAN.
- [ ] Ghi chú, câu hỏi và tiến độ cập nhật đủ bằng chứng.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| Trợ giảng đọc AGENTS, PLAN, PROGRESS, README session, TEMPLATE, L06 và script use-tools | Đã đọc ngữ cảnh và tiêu chí | Không phải thực hành của người học |
| Trợ giảng: `git status --short --branch` | `main...origin/main`, không có file thay đổi | Quan sát trước sửa tài liệu; chưa fetch, không kết luận trạng thái mới nhất trên server |
| Trợ giảng: `git rev-parse --short HEAD` | `05e2cae` | Commit đầu buổi |
| Trợ giảng: `Test-Path docs/sessions/L07-git-issue-branch-commit-review.md` | False | Tạo ghi chú mới theo TEMPLATE |

Chỉ cập nhật PROGRESS và ghi chú L07. Chưa chạy ứng dụng/test; chưa tạo nhánh, stage, commit, push hoặc issue/PR trên GitHub.

## Câu hỏi và việc còn dở

- Chờ người học đọc trạng thái Git; sau đó giải thích các vùng lưu thay đổi bằng ví dụ thực tế.
- Tình huống `origin` đã tồn tại có thể dùng khi học remote; cần kiểm tra cấu hình hiện tại trước khi kết luận.

## Quyết định / phát hiện cần giữ

- Ưu tiên bài sửa tài liệu nhỏ để tập trung vào Git; không tự triển khai toast.
- Hai file tiến độ do trợ giảng cập nhật đầu buổi phải được phân biệt với thay đổi bài tập do người học chọn.
- Chỉ push hoặc tạo issue/PR GitHub khi người học yêu cầu rõ.

## Điểm tiếp tục

- Người học chạy `git status` trong GearHub, gửi output và giải thích nhánh hiện tại, file đã thay đổi và đã stage hay chưa.
- Sau review: chọn thay đổi tài liệu, viết issue nhỏ rồi hướng dẫn tạo nhánh `codex/` từng bước.
- Điều kiện còn thiếu để DONE: toàn bộ đầu ra thực hành Git và tự review trong PLAN.

## Nhật ký các buổi

- 08/11/2026: mở L07, đọc ngữ cảnh và kiểm tra trạng thái đầu buổi; tạo ghi chú và cập nhật IN_PROGRESS. Chờ bài tập đọc `git status` của người học.
