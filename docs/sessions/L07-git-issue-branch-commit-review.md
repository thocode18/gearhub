# L07 — Git: issue, branch, commit và review

## Thông tin

- Trạng thái: DONE — đạt phần cơ bản và toàn bộ phạm vi mở rộng qua thực hành có hướng dẫn
- Ngày review đạt phần cơ bản: 08/11/2026; ngày review đạt toàn bộ phần mở rộng: 13/11/2026
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 08/11/2026 / 13/11/2026
- Session: bài học L07, nhận bàn giao từ session chính sau L06.
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `05e2cae`; working tree sạch trước cập nhật ghi chú.
- Mục tiêu theo [PLAN](../../PLAN.md): giữ đầu ra cơ bản đã đạt; bổ sung lịch sử/so sánh nhánh, sửa sai, merge/conflict, remote, PR/review và rebase/cherry-pick/reflog.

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

### 09/11 — Lịch sử và so sánh nhánh

- Người học đọc graph, ban đầu nói main trỏ vào hai commit; sau giải thích xác định đúng commit mới chỉ di chuyển nhánh đang đứng, HEAD vẫn trỏ nhánh đó.
- Output `git log --oneline main..codex/l07-git-practice` có 7609bfe và 0ae8690. Người học cho biết đã merge trên GitHub; trợ giảng kiểm tra status/branch/log/reflog local thấy main vẫn 05e2cae, chưa có lần merge ghi vào main local.
- Sau hướng dẫn `git fetch origin`, người học gửi graph có origin/main ở f9cdaed (merge PR #1), main ở 05e2cae, nhánh học tập ở 7609bfe. Đây là output người học cung cấp, không phải trợ giảng gọi GitHub.
- So sánh `origin/main..codex/l07-git-practice` rỗng. Ban đầu người học đoán chiều ngược vẫn có hai commit học tập; sau bảng giải thích A..B, chạy và xác nhận chỉ hiện f9cdaed.
- `git diff --stat codex/l07-git-practice origin/main` rỗng; người học hiểu nội dung giống nhau. Output `git diff --stat main codex/l07-git-practice`: 2 file (PROGRESS và L07), 107 insertions, 4 deletions.
- Người học tự giải thích main local chưa đồng bộ, origin/main vừa được fetch. Trợ giảng làm rõ merge diễn ra trên GitHub; fetch chỉ cập nhật thông tin remote, không tự merge main local.
- Review phần 1 đạt qua kết quả và giải thích có gợi ý; không suy ra đã tự thực hành merge/conflict chỉ từ PR đã merge.
- Bắt đầu phần 2: người học chọn đúng staging area khi muốn giữ nội dung sửa nhưng không đưa vào commit tiếp theo. Chưa chạy thao tác bỏ stage.

### 10/11 — Sửa sai trong repository tập

- Repository tập riêng: `D:\Project\gearhub\.runtime\l07-git-lab`, nhánh `codex/l07-lab`, file note.txt; GearHub bỏ qua thư mục .runtime. Người học tự chạy lệnh theo hướng dẫn.
- Bỏ stage: `git restore --staged -- note.txt`, status chuyển sang not staged, Get-Content vẫn Version 2, diff cached rỗng. Người học nhận biết đúng trạng thái; trợ giảng làm rõ index vẫn có bản Version 1, không phải không còn file.
- Bỏ sửa working tree: `git restore -- note.txt`, file về Version 1 và status sạch. Người học ban đầu trả lời chưa đủ khác biệt giữa hai lệnh; đã được giải thích vùng đích và nguồn mặc định (HEAD → index, index → working tree).
- Amend: tạo commit `3db3b85` với message update, rồi `git commit --amend -m "practice: change note to version 2"` tạo `9c0085d`; log vẫn có commit gốc `0849a01`, file vẫn Version 2. Chỉ sửa commit tập chưa chia sẻ.
- Revert: người học dự đoán đúng file về Version 1 và 9c0085d còn trong lịch sử; `git revert --no-edit HEAD` tạo `ce674ef`, output xác nhận dự đoán. Đã làm rõ chỉ chạy một lần, revert tiếp có thể đảo ngược chính commit hoàn tác.
- Reset: tạo commit Version 3 `669acad`; `git reset --soft HEAD~1` đưa nhánh về ce674ef, file Version 3 và thay đổi vẫn staged (diff cached Version 1 → Version 3).
- `git reset --mixed HEAD` giữ nhánh ở ce674ef, index về Version 1, working tree còn Version 3, status not staged và diff cached rỗng. Người học dự đoán đúng trước khi chạy.
- `git reset --hard HEAD` đưa file về Version 1 và status sạch. Người học hiểu mixed giữ sửa còn hard bỏ sửa; trợ giảng chỉnh rằng đích là commit được chỉ định, không luôn là commit trước, và không đồng nghĩa xóa mọi file.
- Với commit đã chia sẻ, người học chọn revert nhưng ban đầu nghĩ nó tự đổi remote. Sau giải thích giữ lịch sử và cần push, người học xác nhận revert thành công chưa push thì remote chưa có commit hoàn tác.
- Review phần 2 đạt qua thực hành và hỏi đáp có hướng dẫn; chưa học khôi phục commit bằng reflog. Trợ giảng chỉ đọc reflog để đối chiếu, không tính là người học thực hành phần 6.

### 10/11 — Merge và conflict

- Sau giải thích bổ sung về revert, người học hiểu cần push rồi đồng đội pull; minh họa fast-forward và lịch sử bị viết lại, chưa tính là thực hành đồng bộ remote.
- Từ ce674ef, người học tạo `codex/l07-toast-short` với commit 0a35fa5 (Added to cart); tạo `codex/l07-toast-detail` từ `codex/l07-lab` với commit bcda384 (Added 2 Keychron K2 Red to cart).
- Đứng ở detail, chạy `git merge codex/l07-toast-short`, gặp content conflict trong note.txt. Sau giải thích dấu HEAD/=======/nhánh nguồn, người học tự sửa file giữ thông báo chi tiết, bỏ các dấu conflict; diff check không báo lỗi.
- Stage bằng `git add -- note.txt`; status báo all conflicts fixed nhưng vẫn merging. Review cached diff thấy mất newline cuối file; người học dùng Set-Content để khôi phục rồi stage lại, cached diff rỗng.
- `git commit -m "practice: merge cart messages and keep detail"` tạo 93e1056; graph có hai cha bcda384 và 0a35fa5, status sạch. Trợ giảng đối chiếu lại trạng thái, cha commit và nội dung file.
- Ban đầu người học giải thích merge là gộp hai file và diff rỗng nói về lịch sử. Trợ giảng làm rõ cùng một file có hai phiên bản, merge commit ghi nhận hai cha, diff cached so nội dung index với HEAD. Người học xác nhận hai commit khác nhau vẫn có thể có diff rỗng sau gợi ý; cần củng cố thêm khi học remote.
- Review thực hành phần 3 đạt có hướng dẫn: tự giải quyết conflict, kiểm tra diff và hoàn tất merge; không coi là đã tự làm không cần hỗ trợ.

### 11–12/11 — Remote, upstream và đồng bộ

- Đã có bare remote `.runtime/l07-remote.git` và hai clone l07-alice/l07-bob. Output người học cho thấy origin fetch/push trỏ đúng remote tập; nhánh detail theo dõi origin/codex/l07-toast-detail.
- Alice thêm dòng View cart trong note.txt, đọc diff rồi tạo a5392a9 và push từ 93e1056. Trước fetch, Bob vẫn báo up to date theo thông tin cũ và file chưa có dòng mới.
- Bob fetch thấy behind 1, nội dung file giữ nguyên; pull --ff-only tiến thẳng tới a5392a9, file có View cart. Người học nêu pull đã thêm dòng ở Bob; trợ giảng bổ sung nhánh local cũng tiến tới commit mới.
- Bob tạo a3d565a thêm bob.txt, chưa push. Alice tạo/push 3277e01 thêm alice.txt. Bob push bị từ chối fetch first; sau fetch, status/graph có 1 commit riêng mỗi phía. Người học xác định đúng số commit phân kỳ.
- Bob merge --no-edit origin/codex/l07-toast-detail thành 31d544a, không conflict vì hai file khác nhau; đọc cả file và status ahead 2 (commit Bob cùng merge commit). Push lại thành công; Alice pull --ff-only tới 31d544a, có bob.txt, status sạch.
- Khi tự tổng kết, người học ban đầu nói phải pull rồi merge; trợ giảng đối chiếu thao tác thực tế fetch → merge → push, giải thích pull đã gồm fetch và tích hợp. Người học chưa phân biệt origin với origin/nhánh; đã giải thích remote, remote-tracking và upstream. Sau đó người học xác nhận Alice push không tự cập nhật nhãn theo dõi remote ở Bob.
- Review phần 4 đạt có hướng dẫn; cần tiếp tục củng cố tên remote/upstream, không coi là tự thực hành cấu hình mọi trường hợp. Các lần push đều đến remote tập local, không phải GitHub.

### Phần 5 — PR/review (review đạt 12/11)

- Trợ giảng đã đọc [mẫu PR](../../.github/pull_request_template.md), [mẫu feature](../../.github/ISSUE_TEMPLATE/feature.md), [mẫu bug](../../.github/ISSUE_TEMPLATE/bug.md).
- Bài tập giả lập tại thời điểm a5392a9: so sánh với cha 93e1056, chỉ thêm dòng View cart vào note.txt. Chờ người học đọc mẫu/diff, viết thay đổi/lý do, kiểm chứng và demo/bài học; sau đó review và sửa theo góp ý. Không tạo PR thật từ nhánh đã có nhiều commit tiếp theo.
- Người học cho biết thực tế thường viết PR ngắn, chưa biết mô tả mục Kiểm chứng và Demo/bài học; yêu cầu trợ giảng viết mẫu. Đã cung cấp mẫu, người học đồng ý tiếp tục. Đây là mẫu do trợ giảng viết, không phải bài người học tự soạn.
- Mẫu PR: tiêu đề “docs: bổ sung dòng View cart vào ghi chú thực hành”; thay đổi/lý do là ghi nhãn hành động dưới thông báo thành công; kiểm chứng bằng diff chỉ thêm một dòng, không chạy test ứng dụng vì chỉ sửa văn bản; demo trước/sau và giới hạn chưa triển khai nút thật. UI/migration/phân quyền không áp dụng.
- Góp ý review tiếp theo: note.txt chỉ có nhãn View cart, chưa nêu kết quả dự kiến khi chọn hành động này; bổ sung một dòng mô tả mở trang giỏ hàng, giữ rõ đây là mô tả thiết kế. Người học tự diễn đạt, sửa trên nhánh tập mới codex/l07-review-cart rồi đọc diff trước stage.
- 12/11 trợ giảng đọc status/branch/show a5392a9 và note.txt ở Alice: sạch, chỉ có nhánh local detail, file hiện hai dòng đúng mẫu. Chưa tạo nhánh hoặc sửa bài thay người học; phần 5 còn chờ thay đổi theo review và mô tả kiểm chứng của người học.

- Kết quả tiếp theo: người học tạo nhánh codex/l07-review-cart, ban đầu chép cả lý do review vào dòng mô tả và thiếu newline. Sau góp ý, sửa newline trước rồi sửa câu thành `Khi chọn "View cart", người dùng được chuyển đến trang giỏ hàng.`; diff chỉ thêm dòng này và diff check không lỗi.
- Người học tự stage, đọc cached diff và tạo commit 18cc4b1 (một file, một dòng thêm), status sạch. Trợ giảng đọc lại status/branch/show/diff ở Alice xác nhận kết quả.
- Mục Kiểm chứng do người học viết sau thực hành: đã đọc diff chỉ thêm một dòng mô tả, giữ nguyên nội dung cũ; git diff --check không báo lỗi; chưa chạy ứng dụng hoặc kiểm thử chuyển trang.
- Mô tả PR giả lập cuối: bổ sung hành vi dự kiến của View cart để người đọc biết điểm đến; trước chỉ có nhãn, sau có câu mô tả mở trang giỏ; giới hạn là văn bản thực hành. Phần mô tả mẫu do trợ giảng viết theo yêu cầu, người học thực hành sửa và tự viết kiểm chứng. Review phần 5 đạt với mức hỗ trợ này; không phải PR GitHub mới.

### 13/11 — Rebase và chuẩn bị cherry-pick

- Người học tạo nhánh codex/l07-rebase-base từ detail/31d544a, thêm guideline.txt ở commit fc67f50. Chuyển về review rồi chạy `git rebase codex/l07-rebase-base`: 18cc4b1 được tạo lại thành ab0e98a trên nền fc67f50; log, status sạch và nội dung hai file có trong output người học.
- Get-Content mặc định hiển thị lỗi tiếng Việt. Trợ giảng đối chiếu rev-parse blob ở hai commit, hash-object file và diff: note.txt trước/sau giống hệt (a03cffb...), đọc UTF8 hiển thị đúng. Không sửa file hoặc kết luận rebase làm hỏng dữ liệu; chưa xác định cấu hình terminal cụ thể của người học.
- Người học ban đầu nghĩ viết lại lịch sử khiến đồng đội không tìm thấy commit cũ; đã giải thích công việc của họ vẫn dựa trên commit cũ, không tự chuyển theo lịch sử mới. Người học xác nhận commit của đồng đội không tự nằm sau commit mới.
- Giải thích thêm theo câu hỏi: pull lấy thông tin rồi tích hợp (ff-only/merge/rebase theo lựa chọn), rebase tự nó không fetch. Chưa tính phần này là đã thực hành pull --rebase.
- Kiểm tra đọc local 13/11: Alice sạch ở review/ab0e98a, base ở fc67f50, detail ở 31d544a; nhánh pick-cart chưa tồn tại. Tiếp tục cherry-pick rồi reflog, chưa đánh dấu toàn bộ phần 6 đạt.

- Cherry-pick: người học dự đoán đúng không lấy guideline.txt từ commit cha; tạo codex/l07-pick-cart từ detail/31d544a, cherry-pick ab0e98a thành 77ae0ce. Output log/status/Get-Content UTF8/Test-Path xác nhận chỉ có câu bổ sung note.txt, không có guideline.txt và working tree sạch.
- Reflog: `git reflog show codex/l07-review-cart -6` cho thấy ab0e98a sau rebase, trước đó 18cc4b1. Người học chỉ ra đúng vị trí nhưng dùng tiêu đề commit và gọi nhầm tên nhánh; trợ giảng nhắc dùng mã commit do hai bản cùng tiêu đề, tên nhánh đúng là review-cart.
- Người học chạy `git switch -c codex/l07-recovered-review 18cc4b1`, log đúng commit, status sạch, nội dung note.txt có câu bổ sung, guideline.txt không có. Nhánh review sau rebase vẫn giữ ab0e98a; không reset hoặc xóa nhánh nào để khôi phục.
- Review phần 6 đạt: tự thực thi rebase/cherry-pick/reflog recovery theo lệnh hướng dẫn, kiểm tra nội dung/lịch sử, hiểu sau giải thích rằng commit của đồng đội không tự chuyển theo lịch sử mới. Đây là thực hành có hỗ trợ, không phải đánh giá thao tác hoàn toàn độc lập.

## Bài tập và điều kiện hoàn thành

### Phần cơ bản — đã đạt theo phạm vi ban đầu

- [x] Phân biệt working tree, staging area, commit và remote qua kết quả lệnh, câu trả lời.
- [x] Viết issue nhỏ với tiêu chí chấp nhận trong ghi chú.
- [x] Tự tạo nhánh học tập với tiền tố `codex/` theo hướng dẫn.
- [x] Tự sửa tài liệu, được hướng dẫn đọc diff trước stage, chỉ stage file đã chọn và tạo commit; đã review phạm vi và nội dung commit. Không có output diff trước stage trong chat.
- [x] Tự mô tả thay đổi và cách kiểm tra; review đạt đầu ra PLAN.
- [x] Ghi chú, câu hỏi và tiến độ cập nhật đủ bằng chứng.

### Phần mở rộng — theo yêu cầu ngày 08/11/2026

- [x] Đọc log graph, HEAD và so sánh nhánh; đạt sau hướng dẫn/review 09/11.
- [x] Thực hành restore, bỏ stage, amend, revert và reset; giải thích phạm vi tác động và cách xử lý commit đã chia sẻ sau hướng dẫn/review 10/11.
- [x] Merge hai nhánh, giải quyết conflict và kiểm tra kết quả; đạt thực hành có hướng dẫn 10/11, tiếp tục củng cố phân biệt nội dung/lịch sử.
- [x] Thực hành remote tập local với hai bản sao: fetch/pull/push/upstream và xử lý lịch sử phân kỳ; đạt có hướng dẫn/review 12/11.
- [x] Dùng mẫu .github, mô tả PR giả lập do trợ giảng viết theo yêu cầu; người học review diff, sửa theo góp ý, commit và tự viết Kiểm chứng. Đạt có hỗ trợ 12/11.
- [x] Thực hành rebase, cherry-pick, tìm/khôi phục commit bằng reflog trong repository tập; đạt có hướng dẫn/review 13/11.
- [x] Có tự review, kiểm chứng theo từng phần và cập nhật đủ bằng chứng cho phạm vi mới trong PLAN; mức hỗ trợ đã ghi rõ.

Đã hoàn thành phần cơ bản và sáu phần mở rộng, review đạt theo PLAN ngày 13/11. Tiếp tục củng cố khái niệm khi áp dụng vào những bài sau; không cần mở rộng thêm phạm vi để kết luận bài này.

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
| Trợ giảng khi mở rộng: `git status --short --branch`, `git log -3 --oneline`, `git branch -vv` | Working tree sạch, HEAD 7609bfe; có upstream origin/codex/l07-git-practice | Quan sát local mới hơn bản tổng kết cơ bản; chưa fetch/kiểm tra server |
| 10/11 trợ giảng: status repository chính; `git -C .runtime/l07-git-lab status --short --branch`, `log -4 --oneline`, `reflog -8 --oneline`; đọc note.txt | Lab ở ce674ef, sạch, Version 1; log/reflog khớp các mốc thực hành trên | Kiểm tra đọc; không thực thi lại thao tác sửa sai của người học |

Chỉ thay đổi tài liệu trong các thao tác của trợ giảng; không stage/commit thay. Ở cuối phần cơ bản ghi chú tổng kết còn chưa commit; khi mở rộng đã quan sát HEAD mới 7609bfe và working tree sạch. Không giữ kết luận cũ như trạng thái hiện tại. Chưa chạy ứng dụng/test hoặc thao tác GitHub trong session này.

Kiểm tra cuối phần 3 (10/11) do trợ giảng chạy: `git -C .runtime/l07-git-lab status --short --branch`, `log -1 --format='%h %p %s'` và đọc note.txt. Kết quả: nhánh detail sạch, 93e1056 có hai cha bcda384/0a35fa5, giữ thông báo chi tiết. `Test-Path` cho .runtime/l07-remote.git, l07-alice, l07-bob đều False; mới dự kiến tạo, chưa thực hiện.

Kiểm tra phần 4 ngày 12/11 do trợ giảng chạy: status hai clone, log commit gần nhất, rev-parse nhánh detail ở bare remote. Kết quả Alice/Bob/remote đều 31d544a, hai clone sạch; merge có cha a3d565a và 3277e01. Đã đọc ba mẫu .github và `git -C .runtime/l07-alice show --stat --oneline a5392a9` (một file, một dòng thêm). Chưa thao tác thay người học hoặc tạo PR GitHub.

Kiểm tra cuối phần 6 ngày 13/11 do trợ giảng chạy: status/branch ở Alice, reflog nhánh review, show --stat commit 77ae0ce, đọc note.txt bằng UTF8 và Test-Path guideline.txt. Kết quả khớp bằng chứng người học: recovered-review ở 18cc4b1, review ở ab0e98a, base ở fc67f50, pick-cart ở 77ae0ce; file đúng, guideline không có ở nhánh khôi phục, working tree sạch. Đối chiếu toàn bộ sáu đầu ra với PLAN trước khi chuyển DONE.

## Câu hỏi và việc còn dở

- Không còn đầu ra bắt buộc thiếu cho L07. Các khái niệm cần tiếp tục ôn: diff nội dung khác log lịch sử, remote khác remote-tracking/upstream, phạm vi thao tác local so với push, ảnh hưởng viết lại lịch sử đã chia sẻ. Không ghi các phần này là đã thành thạo độc lập.
- Chưa tạo PR GitHub mới cho phần bài tập mở rộng, chưa chạy test ứng dụng hoặc triển khai toast; phạm vi này dùng review tài liệu và repository tập local theo PLAN.

## Quyết định / phát hiện cần giữ

- Ưu tiên bài sửa tài liệu nhỏ để tập trung vào Git; không tự triển khai toast.
- Hai file tiến độ do trợ giảng cập nhật đầu buổi phải được phân biệt với thay đổi bài tập do người học chọn.
- Chỉ push hoặc tạo issue/PR GitHub khi người học yêu cầu rõ.

## Điểm tiếp tục

- L07 DONE; bàn giao session chính review/chọn L08 — Đọc Vue theo luồng chi tiết sản phẩm. Chưa bắt đầu L08 hoặc tạo chat mới.
- Alice sạch ở codex/l07-recovered-review/18cc4b1; review ở ab0e98a, base ở fc67f50, pick-cart ở 77ae0ce, detail vẫn 31d544a. Repository tập gốc vẫn nhánh detail ở 93e1056. Giữ toàn bộ nhánh/repository tập để ôn, không tự push hoặc dọn dữ liệu.
- Nhánh hiện tại quan sát: `codex/l07-git-practice`, HEAD `7609bfe`. Các cập nhật mở rộng trong PLAN, PROGRESS và ghi chú chưa stage/commit.

## Nhật ký các buổi

- 08/11/2026: mở L07, đọc ngữ cảnh và kiểm tra trạng thái đầu buổi; tạo ghi chú và cập nhật IN_PROGRESS. Chờ bài tập đọc `git status` của người học.
- 08/11/2026: người học thực hành nhánh, issue tài liệu, stage riêng file, commit và tự review theo hướng dẫn; giải thích local/remote. Trợ giảng đối chiếu bằng chứng, chuyển DONE và cập nhật tiến độ; chưa push hoặc mở bài mới.
- 08/11/2026: giải thích switch -c và checkout -b có cùng mục đích tạo/chuyển nhánh trong tình huống đã học. Người học yêu cầu mở rộng tất cả nhóm Git thường gặp trước L08; bổ sung PLAN, chuyển IN_PROGRESS và giữ kết quả cơ bản. Chưa có bài làm mở rộng.
- 08/11/2026: người học yêu cầu học theo thứ tự; sửa điểm tiếp tục từ sửa sai sang lịch sử/so sánh nhánh, đúng thứ tự bảng ban đầu.
- 09/11/2026: review đạt phần lịch sử/so sánh nhánh, lưu nhầm lẫn và mức hỗ trợ; bắt đầu câu hỏi sửa sai, người học chọn đúng staging area. Giữ IN_PROGRESS.
- 10/11/2026: review đạt phần sửa sai, lưu output thực hành và chỉnh hiểu nhầm; kiểm tra lab sạch tại ce674ef/Version 1. Tiếp tục merge/conflict, giữ IN_PROGRESS.
- 10/11/2026: người học hoàn tất merge/conflict với commit 93e1056; giải thích thêm diff so nội dung, log xem lịch sử. Review đạt thực hành có hỗ trợ; chuyển sang remote tập, giữ IN_PROGRESS.
- 11–12/11/2026: thực hành đồng bộ remote tập, xử lý phân kỳ và push bị từ chối; review phần 4 đạt có gợi ý. Bắt đầu PR/review từ mẫu .github và commit a5392a9, giữ IN_PROGRESS.
- 12/11/2026: hoàn thành phần PR/review với mẫu do trợ giảng viết, người học sửa theo góp ý và tự viết kiểm chứng; commit 18cc4b1. Review phần 5 đạt có hỗ trợ, chuẩn bị phần 6, giữ IN_PROGRESS.
- 13/11/2026: thực hành rebase thành công, xác minh nội dung UTF8 không hỏng, giải thích lịch sử đã chia sẻ và pull/rebase; tiếp tục cherry-pick rồi reflog.
- 13/11/2026: hoàn tất cherry-pick và khôi phục commit bằng reflog; review đủ phần 6 và toàn bộ phạm vi mở rộng, chuyển L07 DONE. Cập nhật ghi chú/PROGRESS; chưa commit, push hoặc mở L08.
