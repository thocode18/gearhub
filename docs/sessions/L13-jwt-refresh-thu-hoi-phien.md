# L13 — JWT, refresh rotation và thu hồi phiên

## Thông tin

- Trạng thái: `DONE`.
- Ngày bắt đầu / cập nhật (Asia/Bangkok): 22/11/2026 / 25/11/2026.
- Session L13 trong `D:\Project\gearhub`, nhánh `main`, HEAD `ba921f9` khi mở bài và khi tiếp tục ngày 25/11.
- Mục tiêu theo [PLAN](../../PLAN.md) là theo dõi cookie và token, phân biệt JWT với bản ghi phiên phía server, kiểm chứng đăng xuất, thu hồi phiên và xử lý khi refresh token đã dùng xuất hiện lại.

## Phạm vi và kiến thức cần ôn

- [L12](L12-dang-ky-xac-minh-email-reset-mat-khau.md) ghi nhận người học đã xác minh email, đặt lại mật khẩu và giải thích cách GearHub kiểm tra token dùng một lần bằng hash.
- Dùng tài khoản thử nghiệm local để theo dõi lần đăng nhập và lần tải lại trang, sau đó quan sát đăng xuất và thao tác thu hồi trong giao diện quản lý phiên. Đọc [hợp đồng API](../api.md#đăng-nhập-qua-cookie--jwt) và đối chiếu mã nguồn theo từng bước.
- Đọc kết quả của test hồi quy `refreshReuseRevokesWholeSession` để tìm hiểu hành vi phòng thủ của GearHub.

## Kết quả học và bài làm

- **Đăng nhập.** Người học tìm thấy trường `accessToken` trong `Response` và cookie `gh_refresh` trong phản hồi đăng nhập. Trợ giảng làm rõ trường đầu nằm trong nội dung JSON và cookie được cấp qua header `Set-Cookie`.
- **Tải lại và refresh rotation.** Người học thấy `refresh` trả `200 OK` cùng `Set-Cookie` cho `gh_refresh`. Sau khi đối chiếu `AuthService` và dùng ví dụ A → B, người học xác định trình duyệt sẽ gửi giá trị mới ở lần refresh tiếp theo.
- **Đăng xuất.** Người học thấy `logout` trả `200` và `Set-Cookie` có `Max-Age=0`. Sau khi tải lại trang, GearHub hiện nút **Đăng nhập**.
- **Thu hồi một phiên.** Người học đăng nhập cùng tài khoản ở cửa sổ thường và cửa sổ ẩn danh. Từ cửa sổ thường, người học thu hồi phiên ẩn danh trong mục **Các phiên đăng nhập** và thấy dòng chuyển sang **Đã thu hồi**. Khi tải lại, cửa sổ ẩn danh hiện nút **Đăng nhập**, còn cửa sổ thường vẫn hiện tên tài khoản.
- **JWT và bản ghi phiên.** Người học dự đoán đúng API sẽ từ chối JWT còn hạn nếu phiên đã bị thu hồi. Sau khi được hướng dẫn phân biệt bước đăng nhập với các request sau đó, người học xác định API lấy danh sách đơn dùng `accessToken`. Trợ giảng chỉ ra `sid` trong JWT và cột `sessions.revoked` để giải thích việc server kiểm tra phiên.
- **Phát hiện refresh token đã dùng.** Qua review test hồi quy có sẵn, người học giải thích rằng refresh token mới cũng bị từ chối khi phiên đã bị thu hồi, vì GearHub kiểm tra cả token lẫn phiên.

## Bài tập và điều kiện hoàn thành

- [x] Chỉ ra trường access token và cookie refresh trong phản hồi đăng nhập, rồi theo dõi hành vi khi tải lại trang.
- [x] Giải thích refresh rotation và phân biệt JWT với bản ghi phiên phía server qua review có hướng dẫn.
- [x] Kiểm chứng đăng xuất và thu hồi phiên trên ứng dụng local, giải thích hành vi phòng thủ khi phát hiện refresh token đã dùng từ kết quả test hồi quy.
- [x] Đã review các đầu ra và cập nhật ghi chú, tiến độ.

## Thay đổi và kiểm chứng

| Việc / lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| Kiểm tra `git status` và `git log` khi mở và tiếp tục bài | Working tree sạch trên `main` tại `ba921f9`, commit chứa tiến độ và ghi chú L12. | Quan sát local ngày 22/11 và 25/11. |
| Đọc `AuthController`, `AuthService`, `Tokens`, `BearerFilter`, `frontend/src/api.ts` và `docs/api.md` | Đối chiếu cách cấp token và cookie, xoay refresh token, kiểm tra JWT cùng phiên, và thu hồi phiên. | Quan sát mã nguồn. |
| Người học thực hành trong Network và giao diện GearHub local | Xác định trường và cookie đăng nhập, quan sát refresh và đăng xuất, thử thu hồi phiên ẩn danh từ cửa sổ thường. | Người học báo kết quả từ trình duyệt. Trạng thái JWT sau thu hồi được đối chiếu riêng qua test có sẵn. |
| Đọc `CommerceIT`, báo cáo Failsafe XML trong `backend/target/failsafe-reports` và [báo cáo kiểm chứng](../verification.md) | Báo cáo XML ghi 27 test, 0 lỗi, 0 thất bại, 0 bỏ qua. `refreshReuseRevokesWholeSession` và `revokedJwtAndMissingCsrfAreRejected` đều đạt. | Kết quả của lần chạy đã có. Buổi học chỉ đọc báo cáo và mã test, chưa chạy lại integration test. |

## Câu hỏi và việc còn dở

- Đã review đủ đầu ra L13 theo PLAN. Khi ôn lại, dùng ví dụ request lấy danh sách đơn và lần tải lại trang để củng cố vai trò riêng của access token và refresh cookie.

## Quyết định / phát hiện cần giữ

- Chỉ ghi tên trường, thuộc tính và mã HTTP. Giữ giá trị token, cookie và thông tin đăng nhập ở máy local.

## Điểm tiếp tục

- Bàn giao session chính để xác nhận kết quả và chọn bài tiếp theo. Ghi chú và tiến độ đang ở working tree trên `main`.

## Nhật ký các buổi

- 22/11/2026 — Mở L13 và giao bước quan sát đăng nhập. Workspace chỉ đọc nên điểm tiếp tục được ghi trong chat.
- 25/11/2026 — Tiếp tục L13, xác nhận L12 đã được commit và lưu điểm tiếp tục vào tài liệu. Trạng thái `IN_PROGRESS`.
- 25/11/2026 — Hoàn thành thực hành Network và quản lý phiên, review câu trả lời và đối chiếu báo cáo test hồi quy có sẵn. Chuyển `DONE`.
