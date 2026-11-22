# L12 — Đăng ký, xác minh email và reset mật khẩu

## Thông tin

- Trạng thái: DONE
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 19/11/2026 / 19/11/2026
- Session L12 trong `D:\Project\gearhub`, nhánh `main`, HEAD `8a6ce2d` khi mở bài.
- Mục tiêu theo [PLAN](../../PLAN.md) là demo luồng qua Mailpit, thử liên kết đã dùng hoặc hết hạn, thực hành đặt lại mật khẩu và giải thích dữ liệu, luồng xử lý và lỗi quan sát được.

## Phạm vi và kiến thức cần ôn

- Thực hành đăng ký, xác minh email và đặt lại mật khẩu trên GearHub local bằng Mailpit. Đối chiếu quan sát với `AuthView`, `AuthController` và `AuthService` khi đến từng bước.
- Từ [L01](L01-kham-pha-san-pham.md), người học từng báo đã thử lại liên kết xác minh và thấy lỗi. Dùng [L04](L04-http-rest-json-network.md) để ôn cách đọc request, response và mã HTTP.
- Phân biệt mục đích và vòng đời hai loại token, cách code dùng hash cho mật khẩu và token. JWT và phiên thuộc L13, vận hành HTTPS thuộc L29.

## Kết quả học và bài làm

- Người học tự đăng ký tài khoản thử nghiệm, báo GearHub hiện thông báo đã gửi email xác minh và quan sát thấy thư mới trong Mailpit. Sau khi mở thư và bấm xác nhận, GearHub báo “Email đã được xác minh.” Đã làm rõ thao tác xác nhận địa chỉ email gắn với tài khoản.
- Người học dự đoán dùng lại liên kết sẽ báo xác minh thành công. Kết quả thực tế là “Mã không đúng, đã sử dụng hoặc hết hạn.” Sau gợi ý xem `verify()` và `consume()`, người học giải thích đúng token đã bị xóa khi xác minh thành công. Trợ giảng giải thích cơ chế dùng một lần và phân biệt trạng thái tài khoản với vòng đời liên kết.
- Người học dùng form quên mật khẩu, thấy thông báo “Nếu tài khoản tồn tại, email khôi phục đã được gửi.” và thấy thư trong Mailpit. Sau khi dùng liên kết, GearHub báo đã đổi mật khẩu và yêu cầu đăng nhập lại. Mật khẩu cũ bị từ chối. Mật khẩu mới dẫn đến trang sản phẩm có tên người dùng ở đầu trang.
- Sau gợi ý đọc `register()`, `forgot()`, `verify()` và `reset()`, người học xác định `VERIFY` có hiệu lực 24 giờ và cập nhật `verified`, còn `RESET` dùng để đặt lại mật khẩu và có hiệu lực 20 phút. Trợ giảng làm rõ `VERIFY` xác minh địa chỉ email gắn với tài khoản và cột được cập nhật khi đặt lại là `accounts.password_hash`.
- Khi đọc `login()`, người học xác định đúng `passwords.matches(...)` nhận mật khẩu vừa nhập và `password_hash` đã lưu. Với liên kết email, người học xác định được GearHub tính hash từ token và tra `auth_tokens`. Trợ giảng làm rõ câu lệnh tra theo hash, mục đích và hạn dùng, sau đó xóa dòng khớp và trả về `account_id`. Đối chiếu code xác nhận BCrypt dùng cho mật khẩu và SHA-256 dùng cho token.

## Bài tập và điều kiện hoàn thành

- [x] Đăng ký tài khoản thử nghiệm, nhận thư trên Mailpit và xác minh email.
- [x] Thử liên kết đã dùng trên GearHub local và giải thích kết quả quan sát được sau khi xem gợi ý từ code.
- [x] Thực hành đặt lại mật khẩu và thử đăng nhập bằng mật khẩu cũ, mới.
- [x] Giải thích luồng xử lý, dữ liệu, vai trò của hai loại token và cách kiểm tra hash theo code, có gợi ý và đính chính thuật ngữ.
- [x] Review kết quả thực hành và cập nhật ghi chú, câu hỏi, tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch`, `git log -4 --oneline`, `git show --stat --oneline HEAD`, `git worktree list` | Working tree sạch trên `main` tại `8a6ce2d` trước khi cập nhật tài liệu. Commit chứa test và ghi chú L11. | Quan sát Git local lúc mở bài. |
| Đọc [README](../../README.md) và phần đăng ký trong `AuthView.vue`, `AuthController.java` | Đối chiếu cách mở GearHub, Mailpit và các trường trên form đăng ký. | Kiểm tra tài liệu và code. |
| `Invoke-WebRequest` tới trang đăng ký, API sản phẩm và Mailpit local | Môi trường thực thi từ chối kết nối socket tới cả ba cổng khi mở bài. | Người học sau đó báo đã thao tác được trên trình duyệt của mình. |
| Người học thực hành bằng trình duyệt và Mailpit local | Đăng ký, xác minh, dùng lại liên kết, đặt lại mật khẩu và thử đăng nhập bằng mật khẩu cũ/mới. | Kết quả giao diện do người học báo. Chưa thử hết hạn hoặc kiểm tra trực tiếp database. |
| Đọc phần xác minh, yêu cầu đặt lại, đặt lại, đăng nhập và xử lý token trong `AuthService`, `AuthController`, cùng cấu hình trong `Crypto` và `SecurityConfig` | Đối chiếu xử lý `VERIFY`, `RESET`, lỗi `INVALID_TOKEN`, SHA-256 cho token và BCrypt cho mật khẩu. | Kiểm tra mã nguồn. Chưa đo phản hồi HTTP hoặc chạy test tự động. |
| Review câu trả lời của người học và đối chiếu các điều kiện hoàn thành trong `PLAN.md` | Đủ bằng chứng thực hành local và giải thích ý chính qua review có hướng dẫn. | Tình huống liên kết đã dùng là trường hợp được thực hành theo PLAN. |

## Câu hỏi và việc còn dở

- Đã review đủ các đầu ra của L12 theo PLAN.

## Quyết định / phát hiện cần giữ

- Dùng tài khoản thử nghiệm local. Ghi kết quả, mã lỗi hoặc tên trường đã che giá trị. Tránh chép liên kết chứa token, mật khẩu, cookie và nội dung `.env`.

## Điểm tiếp tục

- Bàn giao session chính chọn bài tiếp theo. Kết quả thực hành và phần giải thích L12 đã được review; ghi chú và tiến độ ở working tree trên `main`, HEAD `8a6ce2d`.

## Nhật ký các buổi

- 19/11/2026 — Mở L12 và giao bước đăng ký thử, quan sát thư Mailpit. Trạng thái `IN_PROGRESS`.
- 19/11/2026 — Đã thực hành đăng ký, xác minh, dùng lại liên kết và đổi mật khẩu. Người học giải thích được việc xóa token xác minh sau khi dùng. Tiếp tục review hai loại token và hash. Trạng thái `IN_PROGRESS`.
- 19/11/2026 — Review mục đích, thời hạn, dữ liệu cập nhật và cách kiểm tra token/mật khẩu từ hash. Đạt đầu ra theo PLAN với hướng dẫn. Chuyển `DONE`.
