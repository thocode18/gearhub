# L02 — User stories, acceptance criteria và luồng lỗi

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 03/11/2026 / 04/11/2026
- Ngày review đạt: 04/11/2026
- Session: bài học L02 — User stories, acceptance criteria và luồng lỗi
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `e3321e5`
- Mục tiêu theo [PLAN](../../PLAN.md): ít nhất 3 user stories; tiêu chí Given/When/Then cho mua hàng, hết hàng và hủy đơn.

## Phạm vi và kiến thức cần ôn

- Chuyển brief L01 thành yêu cầu kiểm chứng được: vai trò, nhu cầu, giá trị; điều kiện trước, hành động, kết quả; happy path và luồng lỗi.
- Theo [bàn giao L01](L01-kham-pha-san-pham.md), người học đã thể hiện hiểu product/SKU qua K2-BROWN/K2-RED, vai trò và trạng thái đơn/tiền COD/MOCK. Đây là bằng chứng lịch sử, không phải thực hành lại tại L02.
- Cần giải thích và kiểm tra: user story khác acceptance criteria; cách viết Given/When/Then đủ cụ thể để kiểm tra.

## Kết quả học và bài làm

### Giải thích của người học

Người học giải thích: user story là mong muốn của người dùng; acceptance criteria là tập hợp điều kiện cụ thể, rõ ràng mà story phải đáp ứng để được coi là hoàn thành. Review bổ sung story có vai trò, nhu cầu, lợi ích và tiêu chí phải kiểm tra được.

### Ba user stories đã được review

1. “Là một người mua hàng tôi muốn thanh toán online để không cần dùng tiền mặt.” Dùng MOCK để phân tích mô phỏng thanh toán, không chứng minh provider thật.
2. “Là một người mua hàng, tôi muốn được thông báo khi hết hàng, để tôi có thể chọn sản phẩm khác.” Người học tự sửa từ nhu cầu xem số lượng còn lại sau review về độ khớp với tiêu chí hết hàng.
3. “Là một người mua hàng, tôi muốn hủy đơn đã đặt khi không còn nhu cầu, để không phải tiếp tục mua món hàng đó.” Người học chọn cách diễn đạt được gợi ý sau khi làm rõ câu ban đầu “tránh mất phí”; không suy ra chính sách hủy miễn phí/hoàn tiền.

### Acceptance criteria sau review

Các tình huống dưới đây là yêu cầu mong muốn trong bài phân tích, chưa được chạy kiểm chứng trên ứng dụng ở L02. Câu chữ được chuẩn hóa từ bài làm; các bổ sung của trợ giảng được ghi rõ.

| Tình huống | Given | When | Then |
|---|---|---|---|
| MOCK thành công — story 1 | Có đơn MOCK, trạng thái thanh toán Chưa thanh toán, còn trong thời hạn thanh toán | Chọn mô phỏng thanh toán thành công | Trạng thái thanh toán chuyển thành Đã thanh toán |
| Hết hàng — story 2 | Có 1 K2-BROWN trong giỏ nhưng số lượng có thể mua đã về 0 trước lúc đặt hàng | Bấm Đặt hàng | Thông báo K2-BROWN hết hàng và không tạo đơn |
| Hủy đơn đủ điều kiện — story 3 | Đơn Keychron K2 của chính mình, COD, Chưa thanh toán, Chờ xác nhận | Bấm Hủy đơn hàng | Đơn chuyển thành Đã hủy; thanh toán vẫn Chưa thanh toán |
| Từ chối hủy đơn đã giao — story 3 | Đơn của mình đã ở trạng thái Đã giao | Gửi yêu cầu hủy | Thông báo không thể hủy vì đã giao; giữ nguyên trạng thái Đã giao |
| Đặt mua COD thành công — bổ sung luồng mua hàng | Đã đăng nhập, có 1 K2-BROWN trong giỏ, SKU còn đủ hàng, chọn địa chỉ hợp lệ và COD | Bấm Đặt hàng | Tạo đơn; thông báo Đặt hàng thành công; đơn Chờ xác nhận và thanh toán Chưa thanh toán |

### Review và quá trình sửa

- MOCK: người học tự viết đủ Given/When/Then. Trợ giảng làm rõ When thành thao tác mô phỏng và thêm điều kiện còn hạn để giới hạn happy path; đây không phải điều kiện người học tự đề xuất.
- Người học giải thích đúng thanh toán thành công chưa chứng minh đã giao vì đơn còn chờ phía người bán xử lý.
- Hết hàng: người học tự nêu cả thông báo SKU hết hàng và không tạo đơn. Review chuẩn hóa số lượng có thể mua bằng 0, phân biệt tồn theo SKU và việc thêm giỏ chưa bảo đảm còn hàng.
- Hủy: người học tự nêu Đã hủy / Chưa thanh toán. Trợ giảng bổ sung COD, quyền sở hữu vào Given và giải thích chưa thu tiền thì không phát sinh hoàn tiền.
- Đơn đã giao: người học tự đề xuất thông báo đã giao và giữ nguyên trạng thái; trợ giảng chuẩn hóa Given/When/Then và thông báo từ chối hủy.
- COD happy path: ban đầu người học viết When là “đặt mua thành công”, Then là thông báo thanh toán thành công / Đã thanh toán. Sau review, người học tự viết lại When “bấm đặt hàng”, Then thông báo đặt hàng thành công / Chờ xác nhận / Chưa thanh toán. Bản cuối đạt; cần tiếp tục củng cố phân biệt đặt hàng với thu tiền ở các bài sau.
- Kết luận 04/11: có 3 stories, tiêu chí mua hàng/hết hàng/hủy đơn và giải thích khái niệm; đủ đầu ra L02 theo PLAN qua review phân tích.

## Bài tập và điều kiện hoàn thành

- [x] Người học giải thích được user story và acceptance criteria.
- [x] Có ít nhất 3 user stories.
- [x] Có tiêu chí Given/When/Then cho mua hàng, hết hàng và hủy đơn.
- [x] Đã review điều kiện trước, happy path, lỗi và kết quả mong đợi; phân biệt yêu cầu với hành vi đã quan sát.
- [x] Ghi chú, câu hỏi và tiến độ đã cập nhật đủ để bàn giao.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short` trước cập nhật | Không có thay đổi | Working tree sạch khi bắt đầu |
| `git branch --show-current`; `git rev-parse --short HEAD` | `main`; `e3321e5` | Quan sát tại đầu L02 |
| Đọc AGENTS.md, PLAN.md, PROGRESS.md, README session, TEMPLATE và ghi chú L01 bằng `Get-Content` | Đã đọc bàn giao và tiêu chí | Không chạy lại ứng dụng hoặc test |
| `Test-Path docs/sessions/L02-user-stories-acceptance-criteria.md` | False | Tạo ghi chú mới theo cấu trúc TEMPLATE |

## Câu hỏi và việc còn dở

- Không còn bài tập bắt buộc cho L02 sau bản sửa COD cuối cùng.
- Chưa kiểm chứng các yêu cầu này trên ứng dụng trong buổi L02; review tài liệu là kiểm tra phù hợp theo PLAN.

## Quyết định / phát hiện cần giữ

- Dạy từng bước nhỏ, người học tự viết trước; không viết sẵn toàn bộ đầu ra.
- Hành vi mong muốn trong tiêu chí cần được ghi rõ là yêu cầu; không mặc định ứng dụng hiện tại đã đáp ứng.
- Đề xuất UI, lỗi npm và câu hỏi HTTPS tiếp tục nằm ở [backlog](../../PROGRESS.md); không mở rộng phạm vi L02.

## Điểm tiếp tục

- L02 DONE. Session chính đọc bài làm và review tại file này để điều phối bài tiếp theo theo PLAN (L03).
- Chưa bắt đầu L03; tiếp tục giữ backlog trong PROGRESS.

## Nhật ký các buổi

### 04/11/2026 — Review đạt L02

- Người học hoàn thành 3 stories, các tình huống MOCK, hết hàng, hủy đơn, từ chối hủy khi đã giao và đặt mua COD; giải thích đúng khái niệm.
- Đã sửa nhầm trạng thái thanh toán COD qua bài làm cuối; ghi rõ mức hỗ trợ và bằng chứng trong review.
- Đọc lại PLAN, PROGRESS và ghi chú L02; `git status --short` cho thấy PROGRESS đã sửa và ghi chú L02 chưa được Git theo dõi từ đầu buổi, giữ các thay đổi đó.
- Chỉ cập nhật tài liệu; không sửa code, khởi động dịch vụ hay chạy test ứng dụng.

### 03/11/2026 — Mở bài L02

- Đã đọc ngữ cảnh và ghi nhận bắt đầu; L02 IN_PROGRESS, chưa có bằng chứng hoàn thành bài tập.
- Chuẩn bị hướng dẫn phân biệt user story với acceptance criteria và khung viết story mua hàng đầu tiên.
- Chỉ tạo ghi chú và cập nhật tiến độ; giữ nguyên ghi chú L01 và code ứng dụng.
