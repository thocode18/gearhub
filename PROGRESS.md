# GearHub — Tiến độ học

Cập nhật: 04/11/2026 (Asia/Bangkok).

## Điểm tiếp tục

- Vai trò session cập nhật: session bài học L02; session chính giữ vai trò điều phối.
- Bài vừa hoàn thành: **L02 — User stories, acceptance criteria và luồng lỗi**, review đạt ngày 04/11/2026.
- Ghi chú: [L02](docs/sessions/L02-user-stories-acceptance-criteria.md); 3 stories, tiêu chí và quá trình sửa sau review đã lưu. L01 vẫn DONE, bằng chứng giữ nguyên.
- Việc tiếp theo: session chính đọc bàn giao L02 và chọn bài tiếp theo theo PLAN (L03); L03 chưa bắt đầu.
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
| L03 | NOT_STARTED | — | — | — |
| L04 | NOT_STARTED | — | — | — |
| L05 | NOT_STARTED | — | — | — |
| L06 | NOT_STARTED | — | — | — |
| L07 | NOT_STARTED | — | — | — |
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

- L01 → L06/L16: người học muốn phản hồi rõ sau thêm giỏ (thông báo hoặc chuyển trang); cần thống nhất UX trước triển khai.
- L01 → L06/L08: người học thấy menu sơ sài, bộ lọc làm cuộn lên đầu; chưa tái hiện, cần xác định hành vi mong muốn.
- L01 → L03: start-local chạy npm ci khi frontend có thể vẫn giữ native binding; log npm xác nhận EPERM, nguyên nhân khóa file là giả thuyết. Xem xét dừng đúng frontend trước cài thư viện; chưa sửa script.
- L01 → L04/L12/L29: giải thích request đăng nhập, HTTPS và lưu mật khẩu; việc thấy payload trong DevTools không tự chứng minh có lỗ hổng. Chưa audit triển khai.

## Nhật ký bàn giao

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
