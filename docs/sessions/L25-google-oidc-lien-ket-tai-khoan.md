# L25 — Google OIDC và liên kết tài khoản

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu ngày 14/12/2026, hoàn thành ngày 15/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `314ae06` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) gồm đăng nhập Google thật, thử email trùng, liên kết khi đã xác thực và yêu cầu MFA.

## Phạm vi và kiến thức cần ôn

- Nhận diện danh tính Google bằng `issuer` và `subject`, xử lý trùng email, liên kết tài khoản chủ động và thực hiện MFA trước khi cấp phiên đầy đủ nếu tài khoản yêu cầu.
- Ôn vòng đời phiên từ [L13](L13-jwt-refresh-thu-hoi-phien.md). [L24](L24-sse-thong-bao-ben-vung-reconnect.md) đã hoàn thành theo ghi chú bàn giao.

## Từ bài toán đến giải pháp (từ L16)

Người học chọn từ chối lần đăng nhập Google đầu tiên nếu email đã thuộc một tài khoản GearHub. Khách đăng nhập bằng mật khẩu, hoàn tất MFA nếu tài khoản yêu cầu, rồi chủ động liên kết trong cài đặt.

| Tình huống, với danh tính Google có email đã xác minh | Hành vi và dữ liệu mong đợi |
|---|---|
| Subject mới, email chưa có, đăng nhập thông thường | Tạo tài khoản khách và liên kết Google với ID mới. |
| Subject đã liên kết, đăng nhập thông thường | Dùng tài khoản đã liên kết. Kiểm tra trạng thái tài khoản và yêu cầu MFA trước khi cấp phiên đầy đủ. |
| Subject mới, email đã có, đăng nhập thông thường | Chuyển về trang đăng nhập và hướng dẫn liên kết thủ công. Giữ nguyên tài khoản và liên kết. |
| Bắt đầu liên kết từ phiên GearHub đã xác thực | Gắn danh tính với ID đã khởi tạo liên kết. Nếu subject đã thuộc tài khoản khác, từ chối và giữ nguyên liên kết cũ. |

- Với profile `google`, [SecurityConfig](../../backend/src/main/java/dev/gearhub/auth/SecurityConfig.java#L75) cài `OAuthSuccess` làm handler. [OAuthSuccess](../../backend/src/main/java/dev/gearhub/auth/OAuthSuccess.java#L37) nhận `OidcUser`, kiểm tra `email_verified`, rồi dùng transaction để quyết định tài khoản và ghi liên kết.
- Khóa danh tính OIDC gồm `iss` và `sub`. [Mô hình GearHub](../../backend/src/main/resources/db/migration/V1__core.sql#L21) lưu `(provider, subject)` và `account_id`. Giá trị `provider='google'` đại diện cho cấu hình Google duy nhất của luồng này. Email là thuộc tính có thể thay đổi. [OpenID Connect Core §5.7](https://openid.net/specs/openid-connect-core-1_0.html#ClaimStability)
- [AuthController](../../backend/src/main/java/dev/gearhub/auth/AuthController.java#L139) đặt `linkUser` theo ID của người dùng đang xác thực vào HTTP session tạm. Sau callback, Vue đổi mã một lần của GearHub tại `/api/v1/auth/oauth/exchange`. [AuthService](../../backend/src/main/java/dev/gearhub/auth/AuthService.java#L121) trả challenge nếu đã bật MFA. Phiên, access token và refresh token mới được cấp sau khi challenge hợp lệ.

## Kết quả học và bài làm

Người học tự nêu quy tắc email trùng và quy trình liên kết chủ động trong cài đặt. Sau gợi ý, người học tự tạo tài khoản B và cho `OidcUser` trả email của B ở lượt liên kết chủ động, trong khi `linkUser` vẫn trỏ tới A. [Bài làm](../../backend/src/test/java/dev/gearhub/commerce/CommerceIT.java#L636)

- Review yêu cầu lấy giá trị `account_id` từ `Map` trả về bởi `db.one()` trước khi gọi `Db.id()`. Điều kiện truy vấn cần đủ `provider` và `subject` để đọc đúng hàng liên kết.
- Giá trị kỳ vọng là `user` (A, tài khoản khởi tạo liên kết). `secondUser` (B) chỉ cung cấp email để phân biệt hai cách chọn tài khoản.
- Người học đã sửa cách lấy `account_id` từ `Map`. Review lượt hai còn hai việc: dùng cột `subject` và truyền kết quả `identity.getSubject()` qua tham số JDBC, rồi so sánh với `user`.
- Bản cuối do người học sửa truy vấn theo `(provider, subject)`, truyền subject qua tham số JDBC và kiểm tra `account_id` bằng `user`. Review đạt. Ca tích hợp xác nhận email trùng bị từ chối khi đăng nhập, thao tác liên kết trỏ về A dù email Google thuộc B, và lượt đổi mã liên kết yêu cầu MFA. Mã đã đổi bị từ chối khi dùng lại.

### Review cuối bài

- Người học giải thích đúng rằng B vẫn vào tài khoản đã liên kết khi email thay đổi và cặp `iss`, `sub` giữ nguyên. `iss` xác định bên phát hành, còn `sub` định danh người dùng trong phạm vi bên phát hành đó. Tình huống đổi email được review qua hỏi đáp.
- Người học giải thích MFA là bước xác thực riêng của GearHub. Với tài khoản đã bật MFA, sau khi Google xác thực, GearHub chỉ cấp access token và refresh token khi mã MFA hợp lệ.

## Bài tập và điều kiện hoàn thành

- [x] Giải thích được khóa danh tính OIDC, quy tắc liên kết và thời điểm yêu cầu MFA.
- [x] Người học tự triển khai phép kiểm tài khoản đích, đã review diff và chạy đạt trên PostgreSQL test riêng.
- [x] Người học đã thử cả bốn tình huống trong PLAN với Google thật trên GearHub local.
- [x] Cập nhật ghi chú và [tiến độ](../../PROGRESS.md) khi chốt bài.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh đã chạy | Kết quả | Bằng chứng hoặc giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `314ae06` khi mở bài. | Quan sát local trước khi cập nhật tài liệu. |
| `rg` và `Get-Content` trên cấu hình Security, handler, controller, service, migration và `CommerceIT` | Đã lần theo các nhánh quyết định và điểm kiểm tra MFA. | Ca có sẵn dùng `OidcUser` giả lập và gắn `linkUser` trực tiếp vào request. Chưa chạy test trong buổi này. |
| Kiểm tra sự hiện diện của biến Google trong shell và `.env` local | Cả hai nơi đều thiếu cấu hình Google cần cho bài thử. | Chỉ kiểm tra sự hiện diện. Chưa đăng nhập Google thật. |
| Nạp `scripts/use-tools.ps1`, chạy Maven `verify` với `-Dit.test=CommerceIT#googleDoesNotMergeMatchingEmailAndStillRequiresMfa` | 7/7 `PricingTest` đạt. Dừng lượt chạy khi PostgreSQL trên Windows báo lỗi bộ nhớ chia sẻ trước khi có kết quả `CommerceIT`. | Cụm PostgreSQL test mới, tách riêng dữ liệu GearHub local. |
| Chạy Maven `test-compile failsafe:integration-test failsafe:verify` với cùng bộ lọc trên PostgreSQL 17.6 test riêng | Chạy 1 ca, lỗi tại `CommerceIT.java:643` (`INVALID_ID`). `Db.id()` nhận cả hàng thay vì giá trị `account_id`. | Ca dừng trước phép so sánh chủ sở hữu và các assertion MFA. Đã dừng PostgreSQL test sau lượt chạy. |
| Chạy lại `test-compile failsafe:integration-test failsafe:verify` với cùng bộ lọc và database test riêng sau khi người học sửa | Chạy 1 ca, lỗi `BadSqlGrammarException` tại `CommerceIT.java:643`. PostgreSQL báo thiếu cột `provider_id`. | Ca dừng tại truy vấn, trước các assertion chủ sở hữu và MFA. Đã dừng cụm PostgreSQL test. |
| Chạy lại `mvn.cmd -f backend/pom.xml -B -ntp -o '-Dit.test=CommerceIT#googleDoesNotMergeMatchingEmailAndStillRequiresMfa' '-Dfailsafe.timeout=100' test-compile failsafe:integration-test failsafe:verify` với bản cuối | `BUILD SUCCESS`, 1/1 ca đạt, 0 lỗi, 0 bỏ qua. | PostgreSQL 17.6, database `gearhub_l25_test`, đã dừng sau khi chạy. Dùng `OidcUser` giả lập, mô phỏng `linkUser` và kiểm tra yêu cầu MFA khi đổi mã. |
| Đối chiếu `traceId` của lượt bấm Google với log backend local ngày 15/12 | Backend chạy profile mặc định. `/oauth2/authorization/google` rơi vào MVC và báo `NoResourceFoundException`, được trả về dưới dạng `SERVER_ERROR`. | Lỗi xuất hiện tại GearHub trước khi trình duyệt được chuyển sang Google. |
| Khôi phục placeholder trong `application-google.yml`, chuyển Client ID vào `.env` bị Git bỏ qua và chạy `mvn.cmd -f backend/pom.xml -B -ntp -o '-DskipTests' package` | `BUILD SUCCESS`. Cần thay Client secret cũ do giá trị từng nằm trong file nguồn và xuất hiện khi đọc cấu hình. | Chưa đưa secret mới vào `.env`, chưa nạp profile `google` vào backend đang chạy. |
| Đọc tham số `redirect_uri` từ HTTP 302 ở `GET /oauth2/authorization/google`, chặn tự động đi tiếp sang Google | Tái hiện `redirect_uri` dùng cổng backend `8080` khi mở GearHub qua Vite `5173`. Sau khi đặt `redirect-uri` theo `gearhub.public-url`, build thành công, chạy lại `scripts/start-local.ps1 -SkipBuild` và xác nhận HTTP 302 dùng `http://127.0.0.1:5173/login/oauth2/code/google`. | Chỉ kiểm tra yêu cầu chuyển hướng phía GearHub. Chưa xác nhận hoàn tất đăng nhập với Google. |
| Người học thử đăng nhập trên trình duyệt với tài khoản Google A | Đăng nhập thành công với Google thật sau khi sửa callback. | Kết quả do người học báo. |
| Người học thử trùng email và liên kết chủ động với Google B | Đã xác minh email GearHub qua Mailpit. Lần đầu đăng nhập Google bị từ chối. Sau khi liên kết, đăng nhập Google mở đúng tài khoản B. | Kết quả do người học báo. |
| Người học đăng nhập bằng Google B sau khi bật MFA | GearHub hiện màn xác thực hai bước sau khi Google xác thực. Mã sai bị từ chối, mã đúng mở đúng tài khoản B. | Người học báo kết quả trên giao diện ngày 15/12/2026. |

## Câu hỏi và việc còn dở

- Đã đủ đầu ra L25. Việc vô hiệu hóa Client secret cũ trên Google Cloud Console chưa được xác nhận trong buổi học.

## Quyết định / phát hiện cần giữ

- Email trùng kích hoạt hướng dẫn liên kết thủ công. Việc liên kết phải bắt đầu từ tài khoản GearHub đã xác thực.
- [Cấu hình Google](../../backend/src/main/resources/application-google.yml#L9) dùng địa chỉ công khai `gearhub.public-url` để tạo callback. `PUBLIC_URL` đặt địa chỉ này cho cả local và môi trường triển khai. Khi cổng Vite khác cổng API, callback dùng cổng trình duyệt truy cập.

## Chuẩn bị kiểm chứng với Google thật

- Tạo project GearHub thử nghiệm ở [New Project trong Google Cloud Console](https://console.cloud.google.com/projectcreate) hoặc chọn project thử nghiệm đã có bằng bộ chọn trên thanh đầu trang. Sau đó mở [Google Auth Platform trong Cloud Console](https://console.cloud.google.com/auth/overview), chọn đúng project và bấm **Get started** nếu chưa thiết lập OAuth. [Hướng dẫn tạo project](https://docs.cloud.google.com/resource-manager/docs/creating-managing-projects#create_a_project) · [Hướng dẫn Google Auth Platform](https://support.google.com/cloud/answer/15544987?hl=en)
- Dùng OAuth client **Web application** ở chế độ **External / Testing** để thử với hai tài khoản Google. Đăng ký `http://127.0.0.1:5173/login/oauth2/code/google` ở **Authorized redirect URIs**. Sử dụng `127.0.0.1:5173` khi mở GearHub vì Vite chuyển tiếp callback tới Spring. [Quy tắc redirect URI của Google](https://support.google.com/cloud/answer/15549257?hl=en)
- Đặt `SPRING_PROFILES_ACTIVE=google`, `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET` trong `.env` đã được Git bỏ qua. Nạp lại cấu hình bằng `scripts/start-local.ps1` và mở GearHub tại `http://127.0.0.1:5173`. Đã kiểm tra `git check-ignore` nhận `.env` và `git ls-files -- .env` không trả file nào.
- Dùng tài khoản Google A với email mới để thử tạo tài khoản. Với Google B, tạo tài khoản GearHub bằng mật khẩu với đúng email B và xác minh qua Mailpit trước lần đăng nhập Google đầu tiên. Thử lượt bị từ chối, liên kết từ `/account` sau khi đăng nhập bằng mật khẩu, rồi đăng xuất và dùng lại Google B để vào tài khoản vừa liên kết.
- Bật MFA trong `/account` của B, đăng xuất GearHub rồi đăng nhập lại bằng Google. Kỳ vọng GearHub hiển thị challenge, từ chối mã sai và cấp phiên sau mã TOTP hợp lệ. Chờ mã TOTP mới nếu mã hiện tại vừa dùng để bật MFA.
- Bằng chứng chỉ cần ngày, kết quả từng ca và hành vi giao diện với nhãn A/B. Không ghi giá trị credential, mã OAuth, token, cookie, khóa TOTP hoặc mã khôi phục.

## Điểm tiếp tục

- Bàn giao session chính. Bài tiếp theo theo [PLAN](../../PLAN.md#danh-sách-bài-học) là L26 về TOTP, mã khôi phục và mức xác thực của phiên. Có thể dùng kết quả bật MFA của B làm bối cảnh để kiểm tra dùng lại mã và phiên cũ.

## Nhật ký các buổi

- 14/12/2026 — Nhận bàn giao L24 và mở L25 ở trạng thái `IN_PROGRESS`. Dừng ở câu hỏi mở bài để người học đề xuất hành vi.
- 14/12/2026 — Review bản assertion đầu tiên do người học viết. Ca tích hợp dừng ở bước đọc `account_id`. Chờ sửa phép kiểm tài khoản đích và chạy lại.
- 14/12/2026 — Review lượt hai. Cách lấy `account_id` đã đúng, còn tên cột, cách truyền subject và tài khoản kỳ vọng. Đã chạy lại và xác nhận lỗi tại truy vấn.
- 14/12/2026 — Review đạt bản assertion do người học sửa. Ca tích hợp đạt 1/1 trên PostgreSQL test riêng. L25 vẫn `IN_PROGRESS`, còn kiểm chứng Google thật.
- 14/12/2026 — Đối chiếu tài liệu Google và cấu hình Vite/Spring, ghi các bước cấu hình local và bốn ca thực hành. Kiểm tra `.env` local vẫn chưa có giá trị cho hai biến Google. Chưa chạy đăng nhập thật.
- 15/12/2026 — Chẩn đoán lỗi `SERVER_ERROR` khi bấm Google. Đã đưa lại cấu hình Spring về biến môi trường, chuyển Client ID vào `.env` và build lại backend. Chờ người học thay secret và thử lại.
- 15/12/2026 — Tái hiện cổng callback sai sau khi người học gặp `redirect_uri_mismatch`. Sửa cấu hình dùng `PUBLIC_URL`, khởi động lại và xác nhận GearHub gửi callback cổng `5173`. Chờ người học thử đăng nhập Google thật.
- 15/12/2026 — Người học báo đăng nhập Google thật thành công với A. Bước tiếp theo là thử trùng email và liên kết chủ động với B.
- 15/12/2026 — Người học báo đã xác minh email B qua Mailpit, xác nhận lần đăng nhập Google trước khi liên kết bị từ chối và lần sau liên kết mở đúng tài khoản. Bước tiếp theo là thử MFA với B.
- 15/12/2026 — Người học báo ca MFA với Google B đạt cả ba quan sát trên giao diện. Đã đủ phần thực hành, chờ review giải thích trước khi chốt L25.
- 15/12/2026 — Review đạt cả hai câu hỏi cuối bài. Đối chiếu báo cáo Failsafe đã có với kết quả 1/1 và bốn ca Google thật do người học báo. Chuyển L25 sang `DONE`.
