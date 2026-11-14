# Ôn tập L07 — Git trong dự án GearHub

Bạn đã đi từ việc chọn đúng một file để commit đến việc đồng bộ hai bản sao, xử lý conflict và tìm lại commit trước rebase. Các ví dụ dưới đây dùng kết quả thực hành từ 08–13/11/2026. Commit đầu tiên thuộc repository GearHub. Các bài sửa sai và phối hợp Alice/Bob dùng repository tập riêng bên trong `.runtime`. [Ghi chú thực hành L07](L07-git-issue-branch-commit-review.md)

## Từ issue đến commit đầu tiên

Issue xác định việc cần làm và điều kiện để người review biết việc đó đã đạt. Trong bài toast, đầu ra là **tài liệu mô tả phản hồi sau khi thêm giỏ**. Tiêu chí đủ cụ thể để đọc và đối chiếu: thông báo ghi số lượng, sản phẩm, SKU, có hành động “Xem giỏ hàng”. Số trên biểu tượng giỏ đếm SKU khác nhau, nên 2 Red và 1 Brown hiển thị 2.

| Khi làm việc | Git đang lưu gì? | Cách kiểm tra |
|---|---|---|
| Sửa file trong working tree | Nội dung đang nằm trên máy | `git status`, `git diff` đối với file đã được theo dõi |
| Chọn nội dung bằng `git add -- <file>` | Bản của file tại thời điểm add nằm trong staging area | `git diff --cached` so staging area với `HEAD` |
| Chạy `git commit` | Git tạo commit từ nội dung đã stage và cập nhật nhánh hiện tại | `git show --stat HEAD` hoặc `git show HEAD` |

`git switch -c <nhánh>` tạo và chuyển sang nhánh mới. Bạn cũng đã gặp cách viết tương đương `git checkout -b <nhánh>`. Ở commit GearHub `0ae8690`, bạn chỉ stage ghi chú L07. Vì file này mới, commit thêm toàn bộ 75 dòng. Phần sửa trong `PROGRESS.md` vẫn hiện là *modified* sau commit vì bạn để nó ngoài staging area.

## 1. Đọc lịch sử và so sánh nhánh

Khi đang làm việc trên một nhánh, `HEAD` chỉ vào nhánh đó và nhánh chỉ tới commit đầu nhánh. Đọc dòng có `HEAD ->` trong `git log --oneline --graph --decorate --all` để biết mình đang đứng đâu.

| Câu hỏi | Lệnh | Cách đọc |
|---|---|---|
| B có commit nào mà A chưa có? | `git log --oneline A..B` | Lấy lịch sử bên phải, loại các commit đã thuộc lịch sử bên trái. Đảo A/B để xem chiều ngược lại. |
| Nội dung cuối cùng của hai nhánh khác gì? | `git diff --stat A B` | Thống kê file và số dòng khác nhau giữa hai commit. Dùng `git diff A B` để đọc từng dòng. |

Sau khi merge PR trên GitHub rồi fetch, `main` local vẫn ở `05e2cae`, còn `origin/main` đã tới merge commit `f9cdaed`. So nhánh học tập với `origin/main` cho **diff rỗng** dù hai mã commit khác nhau. Hai đầu nhánh lưu cùng nội dung, nhưng merge commit ghi nhận thêm quan hệ lịch sử.

## 2. Chọn cách sửa sai theo thứ bạn muốn giữ

| Ý định | Lệnh đã học | Kết quả cần kiểm tra |
|---|---|---|
| Bỏ stage, giữ nội dung vừa sửa | `git restore --staged -- note.txt` | Index lấy lại bản ở HEAD. File trên máy vẫn là Version 2. |
| Bỏ phần sửa chưa stage của file | `git restore -- note.txt` | Working tree lấy bản từ index. Trong bài, file trở về Version 1. |
| Sửa thông điệp commit local gần nhất | `git commit --amend -m "..."` | Commit thay thế có mã mới và chứa nội dung đang stage. Trong bài chỉ đổi thông điệp. |
| Hoàn tác thay đổi đã chia sẻ | `git revert <commit>` | Có thêm một commit đảo ngược thay đổi. Push commit này để đồng đội nhận qua pull. |

Với **reset**, chọn commit đích trước rồi quyết định vùng nào cần cập nhật. Trong bài Version 3, ba phép thử có kết quả sau.

| Lệnh trong repository tập | Nhánh sau lệnh | Staging area | Working tree |
|---|---|---|---|
| `git reset --soft HEAD~1` | Lùi một commit, về bản Version 1 | Version 3 | Version 3 |
| `git reset --mixed HEAD` | Vẫn ở commit Version 1 | Version 1 | Version 3 |
| `git reset --hard HEAD` | Vẫn ở commit Version 1 | Version 1 | Version 1 |

Hai dòng cuối dùng chính `HEAD` hiện tại làm đích. Với `--hard`, thay đổi chưa commit trong file được theo dõi có thể mất khi Git ghi nội dung đích vào working tree.

## 3. Merge và xử lý conflict

Hai nhánh cùng sửa một dòng trong `note.txt`. Khi bạn đứng ở `toast-detail` và merge `toast-short` vào, Git dừng lại để bạn chọn thông báo cuối cùng.

1. Đọc `git status` để biết file nào còn conflict. Trong file, phần sau `<<<<<<< HEAD` là nội dung phía đang đứng, phần sau `=======` là nội dung phía được merge vào, kết thúc ở `>>>>>>>`.
2. Sửa file theo yêu cầu nghiệp vụ, xóa các dấu đánh dấu và đọc lại nội dung. Bạn chọn thông báo có số lượng, sản phẩm và SKU.
3. Chạy `git add -- note.txt` để đánh dấu đã xử lý, rồi xem `git diff --cached`. Bước này giúp bạn thấy và sửa việc thiếu ký tự xuống dòng cuối file.
4. Commit để hoàn tất merge, sau đó kiểm tra graph và status.

**Vì sao cached diff đã rỗng mà vẫn tạo được merge commit?** Bạn giữ nội dung giống nhánh đang đứng. Commit `93e1056` vẫn có hai cha `bcda384` và `0a35fa5`, ghi nhận lịch sử của cả hai nhánh.

## 4. Alice và Bob đồng bộ qua remote

Trong bài tập, `origin` là tên của repository dùng chung. `origin/codex/l07-toast-detail` là tham chiếu **lưu trên từng máy**, ghi nhận vị trí nhánh ở remote lần gần nhất máy đó cập nhật thông tin. Nhánh local của Bob theo dõi tham chiếu này làm **upstream**. `git remote -v` cho biết địa chỉ remote, còn `git branch -vv` cho biết upstream của từng nhánh local.

- **Push** gửi commit và yêu cầu cập nhật nhánh trên remote. Sau khi Alice push, Bob vẫn thấy trạng thái cũ cho đến lúc đồng bộ.
- **Fetch** tải commit và cập nhật tham chiếu `origin/...`. Bob thấy `behind 1` ngay sau fetch, trong khi file đang mở vẫn chưa có dòng `View cart`.
- **Pull** thực hiện fetch rồi tích hợp vào nhánh local. `git pull --ff-only` đưa Bob tiến thẳng đến commit của Alice khi lịch sử cho phép. Lúc này file của Bob mới có `View cart`.

**Khi push báo `rejected (fetch first)`**, xem lịch sử của hai phía. Alice đã push `3277e01`, còn Bob có commit riêng `a3d565a`. Hai người thêm hai file khác nhau nhưng vẫn phân kỳ vì cả hai commit cùng xuất phát từ `a5392a9`. Bob fetch, đọc graph, merge nhánh theo dõi remote rồi kiểm tra cả hai file. Merge commit `31d544a` chứa công việc hai bên, nên Bob push được và Alice pull bằng fast-forward.

## 5. Viết PR và phản hồi review

Một PR nhỏ có thể trả lời ba câu bằng vài dòng: **Thay đổi gì và vì sao? Đã kiểm tra bằng cách nào? Người review có thể thấy kết quả gì?** Trong bài mô phỏng, bạn nhận mẫu mô tả PR, sửa theo góp ý rồi tự viết mục kiểm chứng. [Mẫu PR của GearHub](../../.github/pull_request_template.md)

Ví dụ ở commit `18cc4b1`, nhãn `View cart` được bổ sung câu mô tả “Khi chọn View cart, người dùng được chuyển đến trang giỏ hàng.” Bạn đọc diff để xác nhận chỉ thêm một dòng và chạy `git diff --check` để kiểm tra lỗi định dạng mà Git phát hiện. Phạm vi kiểm chứng là file văn bản. Hành vi chuyển trang vẫn cần được thử trên ứng dụng khi triển khai.

## 6. Rebase, cherry-pick và reflog

| Tình huống | Cách làm | Bằng chứng trong bài |
|---|---|---|
| Muốn đặt các commit riêng của nhánh review lên nền mới | Đứng ở nhánh review, chạy `git rebase codex/l07-rebase-base` | Thay đổi của `18cc4b1` được áp dụng lại thành `ab0e98a` sau cha mới `fc67f50`. Nhánh có cả `guideline.txt` từ nền và câu bổ sung trong `note.txt`. |
| Nhánh khác chỉ cần một thay đổi cụ thể | Từ nhánh đích chạy `git cherry-pick ab0e98a` | Commit mới `77ae0ce` thêm đúng câu trong `note.txt`. `Test-Path guideline.txt` trả về `False` vì file đó thuộc thay đổi của commit cha. |
| Muốn quay lại xem trạng thái trước rebase | Xem `git reflog show codex/l07-review-cart`, rồi tạo nhánh tại mã tìm được | `git switch -c codex/l07-recovered-review 18cc4b1` giữ lại trạng thái cũ để mở file và kiểm tra. Nhánh review vẫn trỏ tới bản sau rebase. |

**Pull và rebase có thể đi cùng nhau.** `git pull --rebase` lấy thay đổi từ remote rồi rebase các commit riêng lên nền vừa lấy. Khi bạn chạy riêng `git rebase codex/l07-rebase-base`, Git dùng nhánh nền đã có trên máy.

**Khi đồng đội đã dùng commit cũ làm nền**, việc thay thế lịch sử trên remote khiến phần việc của họ vẫn nối với commit cũ. Hai bên cần thống nhất cách chuyển phần việc đó sang nền mới. Nếu mục tiêu chỉ là hoàn tác một thay đổi đã chia sẻ, `revert` tạo thêm commit để mọi người có thể tiếp tục cập nhật theo lịch sử chung.
