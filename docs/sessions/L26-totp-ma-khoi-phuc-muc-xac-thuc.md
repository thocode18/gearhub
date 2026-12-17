# L26 — TOTP, mã khôi phục và mức xác thực của phiên

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu ngày 16/12/2026, hoàn thành ngày 17/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `fa34a0c` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) gồm tự bật MFA, thử mã sai và dùng lại mã, kiểm chứng yêu cầu MFA với phiên cũ.

## Phạm vi và kiến thức cần ôn

- Theo [bàn giao L25](L25-google-oidc-lien-ket-tai-khoan.md), người học đã bổ sung assertion về tài khoản đích khi liên kết Google và thử bước MFA khi đăng nhập.
- L26 tập trung vào mức xác thực của từng phiên và cách xử lý mã khôi phục khi có hai yêu cầu đồng thời.

## Từ bài toán đến giải pháp (từ L16)

Một nhân viên đã đăng nhập cùng tài khoản trên hai trình duyệt A và B. Họ vừa bật MFA thành công trên A rồi mở trang quản lý đơn trên B bằng phiên tạo trước khi bật MFA.

Người học chọn yêu cầu MFA trên B trước khi cho vào trang quản lý đơn. Xác thực trên A chỉ nâng mức xác thực của phiên A. GearHub hiện thực thi yêu cầu bằng cách buộc B đăng nhập lại và hoàn tất thử thách MFA để nhận phiên mới.

| Tình huống | Hành vi mong đợi |
|---|---|
| B gọi API quản lý đơn sau khi A bật MFA | Chặn phiên B và không cho refresh phiên đó. Đăng nhập lại và hoàn tất MFA để vào quản lý đơn. |
| A thiết lập MFA và gửi mã TOTP | Chỉ bật MFA sau mã hợp lệ. Xác nhận đúng nâng mức xác thực của phiên A và trả mã khôi phục. |
| Đăng nhập vào tài khoản đã bật MFA | Sau bước xác thực đầu tiên, chỉ trả thử thách có hạn. TOTP hợp lệ hoàn tất thử thách và tạo phiên mới. Mã sai không tạo phiên. |
| Hoàn tất thử thách bằng mã khôi phục | Mã đúng, còn dùng được tạo phiên và tiêu thụ mã. Với thử thách mới, gửi lại mã đã dùng phải bị từ chối. |

- `accounts.mfa_enabled` ghi chính sách của tài khoản. `sessions.mfa_verified` ghi mức xác thực của phiên. [AuthController](../../backend/src/main/java/dev/gearhub/auth/AuthController.java#L116) gọi `markMfaSession` theo ID của phiên gửi xác nhận.
- [BearerFilter](../../backend/src/main/java/dev/gearhub/auth/BearerFilter.java#L32) đọc `sid` từ JWT và kiểm tra hai cờ trong DB trước khi gán quyền. Phiên B nhận `401 INVALID_SESSION` và [refresh](../../backend/src/main/java/dev/gearhub/auth/AuthService.java#L150) cũng bị từ chối.
- [AuthService.mfaChallenge](../../backend/src/main/java/dev/gearhub/auth/AuthService.java#L252) dùng một lệnh xóa theo tài khoản và hash, chỉ chấp nhận khi xóa đúng một hàng. Xóa mã và cấp phiên cùng transaction. Hai yêu cầu cùng dùng một mã chỉ có tối đa một lượt thành công.

## Kết quả học và bài làm

Người học tự quyết định phiên cũ cần hoàn tất MFA riêng và giải thích đúng phạm vi xác thực của phiên A.

Ngày 17/12, người học báo đã tự bật MFA trên A bằng tài khoản khách. Tải lại B đưa về trang đăng nhập. Sau khi nhập thông tin đăng nhập trên B, mã MFA sai bị từ chối và mã đúng đăng nhập thành công. Sau MFA, vai trò vẫn là khách nên tài khoản không vào được `/admin`.

Người học tự bổ sung hai phép kiểm `INVALID_MFA` trong [`mfaRecoveryCodesAreSingleUse`](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java#L370). Lượt dùng lại giữ nguyên mã khôi phục và lấy thử thách mới. Lượt mã sai dùng thử thách riêng và chuỗi test cố định. Review đạt vì ca thành công vẫn kiểm tra access token và hai ca lỗi kiểm tra đúng nhánh từ chối mã.

### Review cuối bài

- Người học giải thích đúng rằng một yêu cầu chỉ được dùng mã khôi phục nếu chính lệnh xóa của nó xóa được một hàng. Hai yêu cầu đồng thời dùng cùng mã chỉ có tối đa một lượt thành công.
- Trong GearHub, lệnh `DELETE` trả số hàng bị xóa và Java chỉ chấp nhận kết quả `1`. Xóa mã và tạo phiên nằm trong cùng transaction. Nếu transaction rollback, việc xóa mã cũng được hoàn tác. [AuthService.mfaChallenge](../../backend/src/main/java/dev/gearhub/auth/AuthService.java#L252)

## Bài tập và điều kiện hoàn thành

- [x] Giải thích mức xác thực của từng phiên và lý do phải tiêu thụ mã khôi phục một cách nguyên tử. Đã đối chiếu nơi backend lưu và kiểm tra mức xác thực.
- [x] Tự bật MFA trên tài khoản test và viết logic hoặc assertion cho một quy tắc đã chọn.
- [x] Review diff và kiểm chứng ca thành công, mã sai, dùng lại mã và phiên cũ.
- [x] Ghi bằng chứng thực hành, giới hạn kiểm chứng và cập nhật [tiến độ](../../PROGRESS.md) khi chốt bài.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `fa34a0c`. | Trước khi mở ghi chú. Chưa chạy test L26. |
| `rg` và đọc mã auth, API quản lý đơn, Vue và `CommerceIT` | Xác định được luồng xác nhận, kiểm tra phiên và hai test có sẵn. | Kết quả qua đọc mã. Chưa chạy ứng dụng hay integration test L26. |
| Demo hai trình duyệt do người học báo ngày 17/12 | B về trang đăng nhập khi tải lại, mã MFA sai bị từ chối và mã đúng đăng nhập thành công. | Thử qua giao diện với tài khoản khách. Chưa quan sát trực tiếp mã HTTP hay thử quyền truy cập API quản lý đơn với vai trò nhân viên. |
| `git diff` và `git diff --check` cho bài làm | Review đạt. Hai ca lỗi có thử thách riêng và xác nhận `INVALID_MFA`. | Chuỗi mã sai cố định kiểm tra ca mã không hợp lệ. Mã TOTP sai trên giao diện là kết quả do người học báo. |
| Nạp `scripts/use-tools.ps1`, chạy Maven `test-compile failsafe:integration-test failsafe:verify` với `-Dit.test=CommerceIT#mfaRecoveryCodesAreSingleUse+sessionBeforeMfaEnrollmentCannotBypassMfa` | Lượt đầu bị hết thời gian khi Mockito tự nạp agent trên Windows. Chạy lại với `-javaagent` nạp Mockito khi JVM khởi động đạt 2/2, 0 lỗi, 0 bỏ qua. | PostgreSQL 17.6, database riêng `gearhub_l26_test`. Đã dừng cụm test sau mỗi lượt. Ca phiên cũ gọi `GET /api/v1/orders` với fixture khách và kiểm tra HTTP 401. |
| Đối chiếu diff và báo cáo XML của Failsafe khi chốt bài | Xác nhận hai ca đã chọn đạt 2/2 trên bản assertion đã review. | Dùng kết quả lượt chạy ngày 17/12, không chạy lại. |

## Câu hỏi và việc còn dở

Đã đủ đầu ra L26. Ca mã khôi phục kiểm chứng dùng lại tuần tự. Hành vi khi có hai yêu cầu đồng thời được review qua transaction và điều kiện đếm hàng trong mã nguồn.

## Quyết định / phát hiện cần giữ

- Trong tình huống sản phẩm, A và B là hai trình duyệt của cùng một nhân viên. Demo dùng tài khoản khách để kiểm chứng phiên cũ cần đăng nhập lại và hoàn tất MFA. Truy cập quản lý đơn còn cần vai trò nhân viên hoặc quản trị.
- Chỉ dùng dữ liệu test. Giữ bí mật TOTP, mã khôi phục và token ngoài commit, log và ghi chú. Nếu chạy integration test, dùng PostgreSQL test riêng theo [README](../../README.md).

## Điểm tiếp tục

Bàn giao session chính. Bài tiếp theo theo [PLAN](../../PLAN.md#danh-sách-bài-học) là L27 về Dockerfile, Compose và cấu hình môi trường.

## Nhật ký các buổi

- 16/12/2026 — Nhận bàn giao L25 và mở L26. Dừng ở câu hỏi đầu bài trước phần đối chiếu code và thực hành.
- 16/12/2026 — Người học chốt quy tắc cho B. Đã lập bảng hành vi và đối chiếu backend. Chờ kết quả demo và assertion do người học viết.
- 17/12/2026 — Người học báo đã hoàn thành demo A/B với tài khoản khách. Tiếp tục bài kiểm thử mã khôi phục.
- 17/12/2026 — Review đạt hai phép kiểm do người học bổ sung. Hai ca tích hợp đạt trên PostgreSQL test riêng. Giữ `IN_PROGRESS` để review phần giải thích và chốt bài.
- 17/12/2026 — Review đạt phần giải thích tiêu thụ mã nguyên tử. Đối chiếu báo cáo Failsafe và chuyển L26 sang `DONE`.
