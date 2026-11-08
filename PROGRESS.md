# GearHub — Tiến độ học

Cập nhật: 08/11/2026 (Asia/Bangkok).

## Điểm tiếp tục

- Bài vừa hoàn thành: [L07 — Git: issue, branch, commit và review](docs/sessions/L07-git-issue-branch-commit-review.md), review đạt 08/11/2026.
- Bằng chứng mới nhất: nhánh `codex/l07-git-practice`, commit `0ae8690` thêm file L07; người học viết issue, stage riêng file, tự review và giải thích working tree/staging/commit/remote. Mức hỗ trợ và giới hạn bằng chứng lưu trong L07.
- Điểm tiếp tục: bàn giao session chính review/chọn bài; L08 — Đọc Vue theo luồng chi tiết sản phẩm tiếp theo trong PLAN, chưa bắt đầu. Cập nhật hoàn thành trong PROGRESS và L07 chưa stage/commit; chưa push.
- Câu hỏi đào sâu về request đăng nhập/HTTPS chuyển sang L04/L12/L29; các đề xuất UI giữ ở backlog.

`NOT_STARTED` bên dưới có nghĩa chưa có kết quả học được ghi nhận. Người học có thể đã biết một phần; cần thể hiện bằng giải thích/bài tập để cập nhật.

## Quy ước trạng thái

| Trạng thái | Ý nghĩa |
|---|---|
| NOT_STARTED | Chưa bắt đầu bài trong quy trình này |
| IN_PROGRESS | Đang học hoặc còn bài tập/câu hỏi |
| NEEDS_REVIEW | Có đầu ra nhưng chưa đủ review để kết luận hoàn thành |
| DONE | Đã đạt điều kiện trong PLAN và có bằng chứng |
| BLOCKED | Chưa thể tiếp tục vì phụ thuộc cụ thể; ghi nguyên nhân và cách gỡ |

## Bảng theo dõi

Tên chủ đề và đầu ra thuộc `PLAN.md`. Chỉ tạo thêm file ghi chú khi bắt đầu bài; không tạo sẵn kết quả cho bài chưa học.

| Bài | Trạng thái | Bắt đầu | Hoàn thành | Ghi chú / bằng chứng |
|---|---|---|---|---|
| L01 | DONE | 01/11/2026 | 02/11/2026 | [Brief, thực hành và review](docs/sessions/L01-kham-pha-san-pham.md); đạt đầu ra theo PLAN |
| L02 | DONE | 03/11/2026 | 04/11/2026 | [Bài làm và review](docs/sessions/L02-user-stories-acceptance-criteria.md); 3 stories, Given/When/Then mua hàng, hết hàng, hủy đơn |
| L03 | DONE | 05/11/2026 | 05/11/2026 | [Môi trường portable và review](docs/sessions/L03-moi-truong-portable.md); đủ đầu ra theo PLAN, mức hỗ trợ và giới hạn đã ghi |
| L04 | DONE | 06/11/2026 | 06/11/2026 | [HTTP, REST, JSON và Network](docs/sessions/L04-http-rest-json-network.md) |
| L05 | DONE | 07/11/2026 | 07/11/2026 | [Bài làm và review ERD, SQL, tồn kho](docs/sessions/L05-erd-sql-ton-kho.md); mức hỗ trợ và kết quả SQL đã ghi |
| L06 | DONE | 07/11/2026 | 08/11/2026 | [Bài làm và review UI/API contract](docs/sessions/L06-ui-api-contract.md); đạt đầu ra qua phác thảo bằng chữ và review mã nguồn |
| L07 | DONE | 08/11/2026 | 08/11/2026 | [Bài làm Git và review](docs/sessions/L07-git-issue-branch-commit-review.md); commit 0ae8690, đủ đầu ra PLAN |
| L08 | NOT_STARTED | — | — | — |
| L09 | NOT_STARTED | — | — | — |
| L10 | NOT_STARTED | — | — | — |
| L11 | NOT_STARTED | — | — | — |
| L12 | NOT_STARTED | — | — | — |
| L13 | NOT_STARTED | — | — | — |
| L14 | NOT_STARTED | — | — | — |
| L15 | NOT_STARTED | — | — | — |
| L16 | NOT_STARTED | — | — | — |
| L17 | NOT_STARTED | — | — | — |
| L18 | NOT_STARTED | — | — | — |
| L19 | NOT_STARTED | — | — | — |
| L20 | NOT_STARTED | — | — | — |
| L21 | NOT_STARTED | — | — | — |
| L22 | NOT_STARTED | — | — | — |
| L23 | NOT_STARTED | — | — | — |
| L24 | NOT_STARTED | — | — | — |
| L25 | NOT_STARTED | — | — | — |
| L26 | NOT_STARTED | — | — | — |
| L27 | NOT_STARTED | — | — | — |
| L28 | NOT_STARTED | — | — | — |
| L29 | NOT_STARTED | — | — | — |
| L30 | NOT_STARTED | — | — | — |
| L31 | NOT_STARTED | — | — | — |
| L32 | NOT_STARTED | — | — | — |

## Trạng thái ứng dụng tham khảo

- Mốc mã nguồn đã kiểm tra khi thiết lập quy trình: `211cea8` — bản mẫu GearHub.
- Bằng chứng kiểm chứng cũ: [verification.md](docs/verification.md), ngày 29/10/2026. Không phải kết quả chạy lại ngày 01/11/2026 hoặc bằng chứng người học đã hoàn thành bài.
- Các phần provider/hạ tầng chưa kiểm chứng vẫn giữ nguyên giới hạn trong báo cáo đó.

## Backlog ngoài bài đang học

- L05 → môi trường terminal: nhãn tiếng Việt trong output psql bị lỗi hiển thị; chưa kiểm tra encoding/client hoặc dữ liệu gốc, chưa sửa. Không kết luận dữ liệu lưu bị hỏng.

- L01 → L06/L16: L06 đã chọn toast sau thêm giỏ và số trên giỏ đếm SKU khác nhau; chưa triển khai hoặc kiểm chứng UI hiện tại. Chi tiết cùng các đề xuất ảnh slide, so sánh/đánh giá và checkout ở ghi chú L06; API chi tiết hiện có một image_url, cần bổ sung dữ liệu nếu triển khai slide nhiều ảnh.
- L01 → L06/L08: người học thấy menu sơ sài, bộ lọc làm cuộn lên đầu; chưa tái hiện, cần xác định hành vi mong muốn.
- L01 → L03: start-local chạy npm ci khi frontend có thể vẫn giữ native binding; log npm xác nhận EPERM, nguyên nhân khóa file là giả thuyết. Xem xét dừng đúng frontend trước cài thư viện; chưa sửa script.
- L01 → L04/L12/L29: giải thích request đăng nhập, HTTPS và lưu mật khẩu; việc thấy payload trong DevTools không tự chứng minh có lỗ hổng. Chưa audit triển khai.
- L03 → bảo trì môi trường: stop-local bỏ qua Java/Node khi Path trống, không báo rõ; lần dừng PostgreSQL thứ hai báo thiếu postmaster.pid. Đã thực hành dừng thành công sau khi đọc được Path ở cửa sổ mới, chưa sửa script. Kiểm tra trước đó là PowerShell 5.1 64-bit, IsAdmin=False; chưa xác nhận dùng PowerShell 7. Xem L03 trước khi xử lý tiếp.
- L03 → điều tra khi tái hiện: PostgreSQL từng gián đoạn rồi phục hồi theo log 05/11; chưa xác định nguyên nhân. Không đồng nhất với giả thuyết EPERM. Lần npm ci người học gửi thành công, nhưng không chứng minh lỗi EPERM cũ đã được sửa.
- L03 → rà soát dependency: npm báo 5 moderate severity vulnerabilities trong output người học gửi; chưa đọc báo cáo audit chi tiết, chưa chạy audit fix hoặc nâng phiên bản.

## Nhật ký bàn giao

### 08/11/2026 — Review đạt L07

- Người học thực hành trên nhánh `codex/l07-git-practice`, viết issue tài liệu phản hồi thêm giỏ, stage riêng file L07 và tạo commit `0ae8690` (một file, 75 dòng).
- Giải thích đúng working tree/staging, nhánh không tự commit, file chưa stage không vào commit, và commit chưa push chưa được gửi lên remote. Tự review phạm vi, lý do, cách kiểm tra và xác nhận chỉ thay đổi tài liệu.
- Trợ giảng kiểm tra local và review đủ đầu ra PLAN; hướng dẫn lệnh, chỉnh issue theo yêu cầu, mức hỗ trợ và giới hạn bằng chứng ghi trong L07. Không chạy test ứng dụng hoặc kiểm tra GitHub.
- Chuyển L07 DONE; ghi chú hoàn thành và PROGRESS chưa commit. Chưa push, merge hoặc mở L08; bàn giao session chính.

### 08/11/2026 — Mở bài L07

- Nhận bàn giao sau L06; đọc hướng dẫn, PLAN, tiến độ, README session, TEMPLATE và ghi chú L06.
- Quan sát trước cập nhật: working tree sạch, nhánh `main`, commit `05e2cae`; status hiển thị upstream `origin/main`. Chưa kiểm tra remote trực tiếp hoặc fetch.
- Tạo ghi chú L07, chuyển IN_PROGRESS; chưa có bài làm Git của người học. Bước đầu là tự chạy và giải thích `git status`.
- Chỉ sửa tài liệu tiến độ; giữ nguyên L06. Các thao tác tạo nhánh, sửa bài tập, stage và commit dành cho người học thực hành từng bước.

### 08/11/2026 — Review đạt L06

- Người học hoàn thiện phác thảo sản phẩm/checkout bằng chữ, trạng thái loading/rỗng/lỗi/thành công/phiên hết hạn và contract GET chi tiết sản phẩm với 200/404.
- Giải thích được vai trò wireframe và thỏa thuận FE/BE; mức gợi ý, lỗi ban đầu và review lưu trong L06. Đủ đầu ra PLAN, chuyển DONE.
- Chỉ cập nhật tài liệu; đối chiếu CatalogController/CatalogService và types.ts, chưa chạy API hoặc test ứng dụng. Đề xuất UX chưa triển khai.
- Bàn giao session chính; L07 tiếp theo theo PLAN, chưa tự mở bài hoặc tạo chat.

### 07/11/2026 — Mở bài L06

- Nhận bàn giao từ session chính sau L05; đọc hướng dẫn, kế hoạch, tiến độ, mẫu ghi chú, L02/L04/L05 và docs/api.md.
- Working tree sạch trước cập nhật; nhánh `main`, commit `a269af1`. Tạo ghi chú L06 theo TEMPLATE, chuyển IN_PROGRESS.
- Bắt đầu bằng lựa chọn thông tin/thao tác cho trang Keychron K2; chưa có bài làm L06. Tiếp theo là phác thảo sản phẩm/checkout, trạng thái UI và contract một API.
- Chỉ cập nhật tài liệu, chưa chạy ứng dụng, SQL hoặc test; các kết quả L02/L04/L05 là bằng chứng lịch sử.

### 07/11/2026 — Review đạt L05

- Người học biểu diễn đúng bốn quan hệ 1–N cốt lõi và khóa nối orders/skus với order_items sau ví dụ và gợi ý. Các nhầm lẫn ban đầu và mức hỗ trợ lưu trong L05.
- Có output SQL Keychron K2 do người học gửi; giải thích đúng stock/reserved/available qua tình huống giữ và xuất hàng. Đủ đầu ra PLAN, chuyển DONE.
- Chỉ cập nhật tài liệu, không chạy test ứng dụng hoặc chạy lại SQL của người học. Lỗi hiển thị tiếng Việt giữ ở backlog; bàn giao session chính, chưa mở L06.

### 07/11/2026 — Mở bài L05

- Đọc ngữ cảnh, bàn giao L04, architecture và migration V1; working tree sạch, nhánh `main` tại `06bc64a`.
- Tạo ghi chú L05 theo TEMPLATE, chuyển IN_PROGRESS. Chưa có bài làm L05; bắt đầu từ dự đoán quan hệ Keychron K2 và biến thể.
- Chỉ cập nhật tài liệu; chưa truy vấn database, kiểm tra dịch vụ hoặc chạy test ứng dụng.

### 06/11/2026 — Review đạt L04

- Đã review request thành công, JSON lỗi 404, header và query theo kết quả người học gửi. Chi tiết trong ghi chú L04.

### 06/11/2026 — Mở bài L04

- Đã đối chiếu slug mẫu và đường dẫn API chi tiết. Chờ kết quả kiểm tra cổng đầu buổi của người học.

### 05/11/2026 — L03 đạt tiêu chí sau review

- Người học tự chạy lệnh kiểm tra Java/Node portable, start-local, đọc log, kiểm tra PID/Path và stop-local; kiểm tra cuối 5173/8080/55432 đều False. Hướng dẫn chẩn đoán và giới hạn bằng chứng lưu trong L03.
- Giải thích đúng host/port/database, tình huống thiếu DATABASE_URL dùng mặc định 5432 và proxy cần đổi theo cổng backend. Trợ giảng đã giải thích application.yml, quá trình đặt/kế thừa biến môi trường và chuỗi lỗi kết nối.
- Đủ đầu ra L03 theo PLAN; chỉ cập nhật tài liệu, kiểm tra diff và liên kết, không sửa code hoặc chạy test tự động. Không coi lỗi script/provider/hạ tầng đã được khắc phục.
- L01/L02 giữ DONE; bàn giao session chính chọn L04, chưa tự mở bài hoặc tạo chat mới.

### 05/11/2026 — Bắt đầu L03

- Người học yêu cầu bắt đầu; đọc ngữ cảnh, README, bàn giao L02 và script chọn công cụ portable.
- Working tree sạch trước cập nhật; nhánh `main`, commit `c872248`.
- Tạo ghi chú L03, chuyển IN_PROGRESS; chưa có kết quả thực hành của người học.
- Chỉ cập nhật tài liệu; chưa chạy công cụ môi trường, dịch vụ hay test. EPERM là triệu chứng lịch sử; giả thuyết frontend giữ file chưa được xác nhận.
- Bước tiếp theo: kiểm tra phiên bản Java/Node và đường dẫn lệnh, rồi học chạy/dừng, đọc log và cấu hình kết nối.

### 04/11/2026 — L02 đạt tiêu chí sau review

- Có 3 user stories và tiêu chí MOCK thành công, hết hàng, hủy đơn chưa thanh toán, từ chối hủy đơn đã giao, đặt mua COD thành công.
- Người học giải thích được story và acceptance criteria; tự sửa bản COD sau review thành Đặt hàng thành công / Chờ xác nhận / Chưa thanh toán. Cần tiếp tục củng cố phân biệt đặt hàng với thanh toán ở các bài sau.
- Các tiêu chí là hành vi mong muốn, chưa có kiểm chứng ứng dụng mới. Review phân tích đủ điều kiện DONE theo PLAN; mức hỗ trợ của trợ giảng được ghi trong L02.
- Chỉ cập nhật tài liệu, giữ nguyên bằng chứng L01 và backlog. Bàn giao session chính chọn bài tiếp theo; chưa mở L03.

### 03/11/2026 — Bắt đầu L02

- Đọc hướng dẫn, kế hoạch, tiến độ, mẫu ghi chú và bàn giao L01; giữ nguyên trạng thái và bằng chứng L01.
- Working tree sạch khi bắt đầu; nhánh `main`, commit `e3321e5`.
- Tạo ghi chú L02, chuyển sang IN_PROGRESS. Chưa có bài làm L02; bước đầu là tự viết user story mua hàng từ brief L01.
- Chỉ cập nhật tài liệu; không khởi động hệ thống, sửa code hay chạy test ứng dụng. Backlog giữ nguyên.

### 02/11/2026 — L01 đạt tiêu chí sau bổ sung

- Người học giải thích đúng vai trò, hai SKU Keychron K2 và tồn Brown giảm riêng khi giao một chiếc Brown.
- Brief đã có luồng mua và phạm vi; review đính chính Google/VNPAY đã có code nhưng chưa kiểm chứng provider thật.
- Kết hợp báo cáo MOCK và câu hỏi/tình huống thực tế, L01 chuyển DONE. Chỉ cập nhật tài liệu và kiểm tra diff; không có kiểm chứng triển khai mới.
- Đề xuất L02 cho session chính; không tự mở bài hoặc session tiếp theo. Backlog giữ nguyên.

### 02/11/2026 — Review bản brief L01

- Người học báo hoàn thành MOCK: đơn Chờ xác nhận, tiền Đã thanh toán; có ảnh đơn COD trước đó.
- Đã nhận brief, review và ghi các đề xuất cải thiện; giữ IN_PROGRESS vì còn nội dung cần bổ sung.
- Chưa sửa code, chưa chạy test ứng dụng; không đánh dấu lỗi môi trường đã được khắc phục.

### 01/11/2026 — Thiết lập quy trình session

- Tạo PLAN, tiến độ, hướng dẫn trợ giảng, mẫu ghi chú và phiếu L01.
- Chỉ chuẩn bị quy trình; chưa mở session bài học hoặc ghi nhận bài làm.
- Danh sách project của Codex tại thời điểm kiểm tra chưa có GearHub; cần chọn đúng thư mục để các session sau đọc được cùng tài liệu.
- Bước tiếp theo: mở session L01. Chưa tự đánh dấu bất kỳ bài nào `DONE`.

### 01/11/2026 — Bắt đầu session L01

- Đã đọc ngữ cảnh trong repository, ghi nhận nhánh `main` tại `6e827f9`; working tree sạch trước cập nhật tài liệu.
- L01 chuyển sang `IN_PROGRESS`; chưa có bằng chứng hoàn thành đầu ra học tập.
- Bước tiếp theo: người học quan sát một sản phẩm và các biến thể trên website local. Chưa kiểm chứng trạng thái dịch vụ trong buổi này.

Khi cập nhật, thêm một mục ngày/bài gồm kết quả thực tế, ghi chú, câu hỏi còn lại và bước tiếp theo. Giữ lịch sử; nếu kết quả cũ sai, thêm mục đính chính và sửa trạng thái tóm tắt.
