# L07 — Git: issue, branch, commit và review

## Thông tin

- Trạng thái: DONE
- Ngày review đạt: 08/11/2026
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 08/11/2026 / 08/11/2026
- Session: bài học L07, nhận bàn giao từ session chính sau L06.
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `05e2cae`; working tree sạch trước cập nhật ghi chú.
- Mục tiêu theo [PLAN](../../PLAN.md): người học tạo nhánh học tập, thực hiện commit nhỏ, đọc diff và mô tả thay đổi cùng cách kiểm tra.

## Phạm vi và kiến thức cần ôn

- Issue, branch, working tree, staging area, commit, remote và tự review.
- Tiền đề: [L06](L06-ui-api-contract.md) DONE; toast sau thêm giỏ là thiết kế đề xuất, có thể dùng làm ví dụ issue nhỏ.
- Người học đã thực hành theo hướng dẫn từng bước; giải thích working tree, staging area, commit và việc cần push để gửi commit lên remote.

## Kết quả học và bài làm

- Người học tự chạy `git status`, giải thích sửa file chưa có nghĩa là stage; `git status` chỉ xem trạng thái.
- Đã chuyển sang nhánh `codex/l07-git-practice` theo hướng dẫn và giải thích tạo nhánh không tự tạo commit. Output người học gửi và kiểm tra local của trợ giảng xác nhận nhánh.
- Người học tự sửa phần issue trong ghi chú, nhận chỉnh sửa theo yêu cầu; hiểu file untracked khi thêm vào commit sẽ chứa toàn bộ ghi chú, không chỉ riêng issue.
- Output người học gửi xác nhận chỉ file L07 được stage; giải thích đúng `PROGRESS.md` chưa stage nên không vào commit và vẫn modified sau commit không phải lỗi.
- Commit thực hành: `0ae8690edfe1290e1a8b12d764792f59536a3d8b` — `docs: describe add-to-cart feedback requirements`; thêm một file L07, 75 dòng.
- Người học giải thích commit mới chưa được gửi lên GitHub vì chưa push. Không kiểm tra server hoặc fetch trong buổi này.

### Issue — Bổ sung tài liệu mô tả phản hồi sau khi thêm giỏ

- Vấn đề / lý do cần thay đổi: Cần mô tả phản hồi cho người dùng sau khi thêm giỏ thành công.
- Nội dung tài liệu cần bổ sung: Toast có thể ghi rõ: “Đã thêm 2 Keychron K2 — Red vào giỏ hàng”, kèm nút “Xem giỏ hàng”. Số trên biểu tượng giỏ đếm số SKU khác nhau; ví dụ giỏ có 2 Red và 1 Brown thì hiển thị 2.
- Phạm vi: ghi lại thiết kế đề xuất; chưa triển khai hoặc kiểm chứng giao diện hiện tại.

Tiêu chí chấp nhận:

1. Tài liệu mô tả toast gồm số lượng, tên sản phẩm, SKU và nút “Xem giỏ hàng”.
2. Tài liệu nêu số trên biểu tượng giỏ đếm số SKU khác nhau, kèm ví dụ minh họa.

Review: người học tự viết issue và sửa file; trợ giảng chỉnh tiêu đề, định dạng và tiêu chí để thể hiện đúng phạm vi tài liệu, bổ sung ví dụ theo lựa chọn L06.

### Tự review và kết quả

- Người học mô tả thay đổi: bổ sung tài liệu phản hồi sau thêm giỏ, để xác định phản hồi cho người dùng; xác nhận chưa làm ứng dụng hiện toast.
- Sau gợi ý về phạm vi và bằng chứng, người học xác nhận commit chỉ thêm toàn bộ file L07 và nội dung đủ hai tiêu chí chấp nhận.
- Người học nêu `git show --stat HEAD` và `git show HEAD -- docs/sessions/L07-git-issue-branch-commit-review.md` để kiểm tra; gửi output lệnh stat có một file, 75 dòng và báo đã đối chiếu tiêu chí. Không gửi toàn bộ diff trong chat.
- Trợ giảng kiểm tra commit và nội dung file local: có ví dụ toast, nút Xem giỏ hàng, quy tắc đếm SKU khác nhau và ví dụ 2 Red + 1 Brown hiển thị 2. Đạt đầu ra L07 theo PLAN; mức hỗ trợ là cung cấp lệnh, gợi ý và chỉnh issue theo yêu cầu.

## Bài tập và điều kiện hoàn thành

- [x] Phân biệt working tree, staging area, commit và remote qua kết quả lệnh, câu trả lời.
- [x] Viết issue nhỏ với tiêu chí chấp nhận trong ghi chú.
- [x] Tự tạo nhánh học tập với tiền tố `codex/` theo hướng dẫn.
- [x] Tự sửa tài liệu, được hướng dẫn đọc diff trước stage, chỉ stage file đã chọn và tạo commit; đã review phạm vi và nội dung commit. Không có output diff trước stage trong chat.
- [x] Tự mô tả thay đổi và cách kiểm tra; review đạt đầu ra PLAN.
- [x] Ghi chú, câu hỏi và tiến độ cập nhật đủ bằng chứng.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| Trợ giảng đọc AGENTS, PLAN, PROGRESS, README session, TEMPLATE, L06 và script use-tools | Đã đọc ngữ cảnh và tiêu chí | Không phải thực hành của người học |
| Trợ giảng: `git status --short --branch` | `main...origin/main`, không có file thay đổi | Quan sát trước sửa tài liệu; chưa fetch, không kết luận trạng thái mới nhất trên server |
| Trợ giảng: `git rev-parse --short HEAD` | `05e2cae` | Commit đầu buổi |
| Trợ giảng: `Test-Path docs/sessions/L07-git-issue-branch-commit-review.md` | False | Tạo ghi chú mới theo TEMPLATE |

| Người học gửi output `git status`, `git log -1 --oneline`, `git show --stat HEAD` | Nhánh codex/l07-git-practice, commit 0ae8690; một file mới, 75 dòng; PROGRESS chưa stage | Bằng chứng trong chat, không suy ra đã push |
| Trợ giảng: `git diff --no-index --check -- /dev/null docs/sessions/L07-git-issue-branch-commit-review.md` sau chỉnh issue | Không có lỗi whitespace; có cảnh báo LF/CRLF | Kiểm tra tài liệu trước commit |
| Trợ giảng: `git status --short --branch`, `git log -1 --oneline`, `git show --stat HEAD`, đọc file L07 | Xác nhận nhánh/commit trên; trước cập nhật cuối chỉ PROGRESS modified, file L07 khớp bản commit | Review local ngày 08/11; không kiểm tra GitHub |

Chỉ thay đổi tài liệu. Người học tạo nhánh và commit thực hành; trợ giảng không stage/commit thay. Chưa chạy ứng dụng/test, push hoặc tạo issue/PR GitHub. Bản ghi nhận hoàn thành và PROGRESS được cập nhật sau commit thực hành, chưa commit.

## Câu hỏi và việc còn dở

- Không còn đầu ra bắt buộc thiếu cho L07. Chưa thực hành push, PR GitHub hoặc xử lý origin đã tồn tại; đây không phải điều kiện DONE trong PLAN.

## Quyết định / phát hiện cần giữ

- Ưu tiên bài sửa tài liệu nhỏ để tập trung vào Git; không tự triển khai toast.
- Hai file tiến độ do trợ giảng cập nhật đầu buổi phải được phân biệt với thay đổi bài tập do người học chọn.
- Chỉ push hoặc tạo issue/PR GitHub khi người học yêu cầu rõ.

## Điểm tiếp tục

- L07 DONE; bàn giao session chính review/chọn bài. L08 — Đọc Vue theo luồng chi tiết sản phẩm là bài tiếp theo trong PLAN, chưa bắt đầu.
- Nhánh hiện tại: `codex/l07-git-practice`, commit thực hành `0ae8690`. PROGRESS và ghi chú L07 có cập nhật sau commit, chưa stage/commit; giữ nguyên khi tiếp tục.

## Nhật ký các buổi

- 08/11/2026: mở L07, đọc ngữ cảnh và kiểm tra trạng thái đầu buổi; tạo ghi chú và cập nhật IN_PROGRESS. Chờ bài tập đọc `git status` của người học.
- 08/11/2026: người học thực hành nhánh, issue tài liệu, stage riêng file, commit và tự review theo hướng dẫn; giải thích local/remote. Trợ giảng đối chiếu bằng chứng, chuyển DONE và cập nhật tiến độ; chưa push hoặc mở bài mới.
