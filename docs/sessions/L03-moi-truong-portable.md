# L03 — Môi trường Java/Vue/PostgreSQL và portable

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 05/11/2026 / 05/11/2026
- Ngày review đạt: 05/11/2026
- Session: bài học L03 — Môi trường Java/Vue/PostgreSQL và portable
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `c872248`
- Mục tiêu theo [PLAN](../../PLAN.md): tự chạy/dừng ứng dụng, kiểm tra phiên bản, tìm log và giải thích cấu hình kết nối.

## Phạm vi và kiến thức cần ôn

- Công cụ portable, PATH, Java/Node; chạy/dừng GearHub và tìm log; kết nối frontend/API/PostgreSQL.
- [L02](L02-user-stories-acceptance-criteria.md) DONE theo review ngày 04/11; đây là bằng chứng lịch sử.
- Người học đã thực hành kiểm tra phiên bản, phân biệt cổng frontend/backend, tìm log, kiểm tra cổng sau dừng và giải thích cấu hình kết nối qua các tình huống đổi/thiếu cổng.

## Kết quả học và bài làm

- Người học tự chạy `start-local.ps1`, gửi log backend BUILD SUCCESS (Tests are skipped), npm cài thành công; lần này không thấy EPERM, chưa kết luận lỗi cũ đã được sửa.
- Kết quả người học gửi: Java 21.0.12.1, Node v24.22.1; `Get-Command java, node` đều trỏ vào `.tools` của GearHub.
- Người học quan sát website cổng 5173 hiển thị sản phẩm, API cổng 8080 trả JSON; giải thích đúng hai cổng thuộc frontend/backend.
- Tự liệt kê `.runtime`, xác định `backend.log`, đọc 40 dòng cuối và phát hiện lỗi kết nối PostgreSQL 55432 bị từ chối; Hikari chờ khoảng 30 giây. Trợ giảng giải thích chuỗi nguyên nhân và phân biệt log lịch sử với trạng thái hiện tại.
- Người học chạy `Test-NetConnection 127.0.0.1 -Port 55432`, kết quả True; gửi 30 dòng cuối postgres.log: gián đoạn 21:33, khởi động/phục hồi và sẵn sàng 21:40:13. Chưa xác định nguyên nhân gián đoạn hoặc đối chiếu được timestamp lỗi backend.
- Người học giải thích Java còn chạy nhưng database dừng thì kết nối database không thành công; trợ giảng bổ sung request cần DB có thể chờ rồi trả lỗi.
- Sau tải lại API, người học xác nhận vẫn nhận danh sách sản phẩm. Đây là báo cáo thực hành của người học, không phải trợ giảng tự chạy kiểm chứng.
- Thực hành dừng: `stop-local.ps1` báo PostgreSQL stopped; người học kiểm tra TCP thấy 55432 False nhưng 5173/8080 vẫn True.
- `Get-NetTCPConnection` và file PID khớp: frontend 16792, backend 9344. `Get-Process` trả Path trống; `Get-CimInstance Win32_Process` trả ExecutablePath trống. Sau hướng dẫn mở PowerShell quản trị, kết quả gửi lại vẫn cùng PID và Path trống; chưa kiểm chứng token nâng quyền thực tế hoặc kiến trúc terminal.
- Đọc script cho thấy việc dừng Java/Node phụ thuộc Path có giá trị và thuộc `.tools`; kết quả Path trống giải thích việc bỏ qua ở điều kiện này. Chưa xác định nguyên nhân không đọc được Path, chưa sửa script hoặc dừng cưỡng bức.
- Kiểm tra tiếp của người học: PowerShell 5.1.26100.9444, Is64Bit=True, IsAdmin=False. Như vậy lần kiểm tra trước chưa có token quản trị, không phải bằng chứng rằng nâng quyền không giúp.
- Sau hướng dẫn mở cửa sổ quản trị mới, người học đọc được Path của cùng PID 9344/16792, đều thuộc `.tools` GearHub. Người học không gửi lại IsAdmin của cửa sổ mới; bằng chứng trực tiếp là Path đã đọc được. Chưa xác định vì sao các tiến trình ban đầu có khác biệt quyền truy cập.
- Người học chạy lại stop-local: pg_ctl báo thiếu postmaster.pid, phù hợp PostgreSQL đã dừng trước đó. Sau đó Test-NetConnection cho cả 5173, 8080, 55432 đều False; xác nhận ba cổng ngừng nhận kết nối tại thời điểm kiểm tra. Không suy ra đã kiểm tra các cổng Mailpit/Elasticsearch.

### Cấu hình kết nối và review

- Người học tự xác định DATABASE_URL portable có host `127.0.0.1`, port `55432`, database `gearhub`.
- Ban đầu chưa hiểu tại sao application.yml chứa 5432 nhưng portable dùng 55432; sau giải thích cú pháp `${DATABASE_URL:giá_trị_mặc_định}`, người học tự trả lời: không đặt DATABASE_URL thì backend tìm ở 5432, không khớp PostgreSQL đang ở 55432.
- Người học hỏi application.yml là gì, ai đọc biến và biến được đặt ở file nào. Trợ giảng giải thích đây là cấu hình Spring Boot, YAML không tự thực thi; start-local.ps1 đặt `$env:DATABASE_URL`, Java con kế thừa môi trường, Spring Boot đọc giá trị. Script đọc `.env` trước rồi gán DATABASE_URL portable; không đọc hoặc lưu giá trị secrets của `.env`.
- Người học trả lời người code đặt DATABASE_URL, Spring Boot đọc để cấu hình database. Trợ giảng làm rõ người viết lưu lệnh vào script, PowerShell thực thi mới đặt biến môi trường. Chưa có bài tập tự sửa hoặc tự viết cấu hình.
- Sau giải thích proxy `/api` trong vite.config.ts, người học tự trả lời: backend đổi sang 8081 nhưng proxy còn 8080 thì không gọi được backend mới; cần đổi cổng đích proxy thành 8081. Đây là bài suy luận, không phải thay đổi cấu hình hoặc test đã chạy.
- Review: đã đủ đầu ra L03 theo PLAN — tự thực thi chạy/dừng và kiểm tra, tìm/đọc log với hỗ trợ, giải thích địa chỉ database và proxy qua tình huống. DONE không có nghĩa đã sửa hết vấn đề script hoặc xác định nguyên nhân mọi log lỗi.

## Bài tập và điều kiện hoàn thành

- [x] Tự kiểm tra phiên bản và xác định công cụ portable đang dùng.
- [x] Tự chạy/dừng ứng dụng (có trợ giảng hướng dẫn chẩn đoán Path trống khi dừng).
- [x] Tìm và đọc log phù hợp (đã đọc backend/postgres; trợ giảng giải thích chuỗi lỗi).
- [x] Giải thích frontend/API/PostgreSQL và cấu hình kết nối.
- [x] Review đầu ra và cập nhật bàn giao theo bằng chứng.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short` trước cập nhật | Không có thay đổi | Working tree sạch |
| `git log -1 --format="%h %s"`; `git branch --show-current` | `c872248`; `main` | Quan sát đầu L03 |
| `Get-Content` các tài liệu bắt buộc, bàn giao L02 và `scripts/use-tools.ps1`; `rg --files docs/sessions` | Đã đọc; chưa có ghi chú L03 | Chỉ đọc, chưa thực thi script môi trường |
| Người học chạy start-local, kiểm tra phiên bản, Get-Command, đọc log, đối chiếu PID/Path và chạy stop-local, Test-NetConnection | Các kết quả thực hành ghi ở trên; ba cổng cuối cùng đều False | Output người học gửi; trợ giảng không tự chạy dịch vụ/test |
| Trợ giảng đọc start-local, stop-local, vite.config.ts, application.yml và phần đầu api.ts; `git diff --check` sau cập nhật | Đối chiếu điều kiện Path và cấu hình kết nối; không có lỗi whitespace, có cảnh báo LF/CRLF | Chỉ sửa tài liệu |

## Câu hỏi và việc còn dở

- Không còn bài tập bắt buộc L03 sau review cấu hình proxy.
- Tiếp tục củng cố tự diễn giải log ở các bài sau. Nguyên nhân PostgreSQL gián đoạn, khác biệt quyền tiến trình và cải thiện script dừng giữ trong backlog; chưa sửa code.
- README yêu cầu PowerShell 7; kết quả người học gửi xác nhận đã dùng 5.1 64-bit ở cửa sổ được kiểm tra. Chưa có bằng chứng đã cài/chuyển sang PowerShell 7.

## Quyết định / phát hiện cần giữ

- Dùng PowerShell 7 và dot-source `scripts/use-tools.ps1` theo README để chọn công cụ trong terminal hiện tại.
- Backlog EPERM khi npm ci là triệu chứng lịch sử; frontend giữ native binding mới là giả thuyết. Chỉ chẩn đoán khi có bằng chứng phù hợp, chưa sửa script.
- Không ghi secrets hoặc toàn bộ nội dung `.env` vào chat/ghi chú.

## Điểm tiếp tục

- L03 DONE. Session chính đọc bằng chứng tại đây và chọn bài tiếp theo theo PLAN (L04 — HTTP, REST, JSON và Network); chưa bắt đầu L04.
- Theo kiểm tra cuối người học gửi, 5173/8080/55432 đều đóng. Khi cần demo tiếp, khởi động theo [README](../../README.md), kiểm tra PowerShell và quyền phù hợp; không mặc định mọi lần đều cần quyền quản trị.
- Backlog script/môi trường ở PROGRESS còn mở, không được coi là đã sửa chỉ vì hoàn thành bài học.

## Nhật ký các buổi

### 05/11/2026 — Review đạt L03

- Người học kiểm tra phiên bản/nguồn công cụ, chạy ứng dụng, quan sát website/API, đọc backend/postgres log và thực hành dừng; xử lý trở ngại Path với hướng dẫn, ba cổng cuối đều False.
- Hoàn tất hỏi đáp DATABASE_URL, application.yml, biến môi trường và proxy; trả lời đúng tình huống thiếu biến và backend đổi cổng. Mức hỗ trợ được ghi ở phần review.
- Chỉ sửa ghi chú và PROGRESS; không sửa script/code, không chạy test tự động. Build người học gửi có Tests are skipped. Kiểm tra tài liệu bằng diff/đường dẫn liên kết.
- L03 DONE theo PLAN; giữ các giới hạn và backlog, bàn giao session chính điều phối bài tiếp theo.

### 05/11/2026 — Mở bài L03

- Đọc ngữ cảnh và bàn giao L02, tạo ghi chú và cập nhật tiến độ IN_PROGRESS.
- Chưa chạy dịch vụ, test hoặc kiểm tra phiên bản thay người học; bắt đầu hướng dẫn bước nhỏ đầu tiên.
