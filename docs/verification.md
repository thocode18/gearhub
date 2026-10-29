# Kết quả kiểm chứng — 29/10/2026

Đây là kết quả thực thi trên Windows, không phải danh sách kiểm tra dự kiến. Môi trường: Java 21.0.12.1, Spring Boot 4.1.2, Node 24.22.1, PostgreSQL 17.6 portable, Elasticsearch 9.1.0, Java client 9.1.12 và Mailpit 1.32.0. Không thay đổi Java/Node mặc định của máy.

## Đã chạy thành công

| Kiểm tra | Kết quả |
|---|---|
| Maven `clean verify` | **33 bài qua**: 6 unit + 27 integration, không bỏ qua bài nào trong lần chạy có `TEST_ELASTIC_URL` |
| PostgreSQL integration | Database `gearhub_test` riêng; Flyway V1–V3, constraint, transaction và cạnh tranh dữ liệu thật |
| Elasticsearch integration | Index test riêng, outbox → index → tìm không dấu/gõ sai; xóa index test sau bài test |
| Vue type-check + production build | Qua; TypeScript strict, Vite build thành công |
| Vitest | **4 bài qua**: API/session/CSRF/error và hiển thị trạng thái |
| Playwright Chromium | **4 bài qua**: 2 hành trình × desktop/mobile; không có tràn ngang ở trang danh mục |
| API smoke | Health UP, danh mục, OpenAPI và tìm kiếm qua proxy frontend hoạt động |
| Elasticsearch ngừng rồi bật lại | Search trả PostgreSQL khi ES ngừng; trả Elasticsearch sau khi ES hoạt động lại |
| Tải nhỏ local | 5 worker, 100 request chỉ đọc catalog/search, **0 lỗi**; p50 41 ms, p95 121 ms, lớn nhất 182 ms |
| Docker Compose | `config --quiet` qua cho cấu hình mặc định và development override |
| Shell/PowerShell | Bash syntax qua cho các script; các script khởi tạo/chạy local đã được dùng trên máy này |

Số đo tải chỉ mô tả lần chạy local này; không suy ra năng lực VPS hay mức tải sản xuất.

Các bài nghiệp vụ kiểm tra tính lại giá, khách không đọc đơn của người khác, hai người mua chiếc cuối, idempotency, callback lặp/sai chữ ký/sai số tiền, thanh toán trễ, hủy/hoàn tiền giả lập, luồng giao hàng, coupon, phiên thu hồi, refresh reuse, MFA, mã khôi phục và OIDC không tự gộp email. Outbox retry được thử với HTTP server trả lỗi rồi phục hồi, bên cạnh bài tích hợp Elasticsearch thật.

Playwright đi qua đăng ký → email Mailpit → xác minh → đăng nhập → SKU → địa chỉ/coupon → checkout MOCK. Một phiên trình duyệt thứ hai thanh toán; phiên đầu nhận thông báo và cập nhật đơn qua SSE. Sau đó phiên đầu mất mạng, phiên thứ hai hủy đơn đã trả tiền; nối mạng lại phải hiển thị CANCELLED và REFUND_REQUIRED. Tải lại trang cũng phải khôi phục phiên từ refresh cookie HttpOnly.

## Branch coverage của nghiệp vụ cốt lõi

| Lớp | Nhánh đã chạy / tổng | Coverage |
|---|---:|---:|
| `Pricing` | 19 / 19 | 100% |
| `OrderService` | 83 / 94 | 88,3% |
| `AuthService` | 46 / 52 | 88,5% |
| `PaymentService` | 32 / 38 | 84,2% |

Đây không phải tỷ lệ coverage của toàn repository. Báo cáo chi tiết tại `backend/target/site/jacoco/index.html`; JUnit XML trong `backend/target/surefire-reports` và `failsafe-reports`; báo cáo trình duyệt tại `frontend/playwright-report/index.html`. Các báo cáo được sinh lại, không commit vào Git.

## Chạy lại

Từ thư mục dự án, sau khi khởi động local và Elasticsearch:

```powershell
. .\scripts\use-tools.ps1
$env:TEST_DATABASE_URL='jdbc:postgresql://127.0.0.1:55432/gearhub_test'
$env:TEST_ELASTIC_URL='http://127.0.0.1:59200'
cd backend
.\mvnw.cmd clean verify
cd ..\frontend
npm run build
npm test
npm run test:e2e
cd ..
node scripts/load-smoke.mjs
```

`TEST_DATABASE_URL` phải là database test riêng vì fixture xóa dữ liệu. Khi không đặt biến này, test dùng PostgreSQL Testcontainers; cần Docker Engine. Nếu không đặt `TEST_ELASTIC_URL`, chỉ bài tích hợp ES thật được bỏ qua, còn bài retry/fallback vẫn chạy. CI cũng kiểm tra tìm kiếm ES thật trong stack Compose trước khi chạy Playwright.

## Những phần cần môi trường của bạn

- **Docker images/Jenkins:** đã có Dockerfile, Compose và pipeline nhưng máy hiện tại không có Docker Engine. Chưa chạy build container hay một Jenkins job thật; cấu hình hợp lệ không chứng minh container chạy được.
- **Google OIDC:** đã có backend, UI liên kết và kiểm thử handler/nhánh MFA. Chưa đăng nhập Google thật vì chưa có OAuth client của bạn.
- **VNPAY:** đã có tạo URL ký, xác minh IPN, chống callback lặp và test tình huống lỗi. Chưa nhận IPN thật từ VNPAY sandbox vì chưa có merchant/secret và HTTPS public.
- **VPS/HTTPS/GHCR:** đã có cấu hình và runbook; chưa push registry, cấp chứng chỉ hay deploy lên hạ tầng bên ngoài.
- **Backup/restore/rollback:** đã có script và hướng dẫn diễn tập; chưa chạy với Docker/VPS. Chưa chứng minh phục hồi dữ liệu/ảnh trong môi trường triển khai thật.
- **Git hosting:** repository nằm local; chưa có remote, pull request hay release tag. Không tạo lịch sử giả cho các chặng học.

## Giới hạn của bản tham khảo

Một cửa hàng, một kho, một instance backend. Category/brand hiện là tên trong sản phẩm, chưa là danh mục độc lập có vòng đời riêng. MFA nhập khóa thủ công vào ứng dụng TOTP; chưa có QR hoặc quy trình tắt/reset MFA qua hỗ trợ. Chưa có gửi lại email xác minh, phân trang màn hình quản trị quy mô lớn, lịch sử thay đổi địa chỉ, hay hệ thống metrics/alert tập trung. Hoàn tiền và giao hàng vẫn là mô phỏng/thao tác thủ công theo phạm vi học tập.

Checkout lấy giá/tồn mới nhất từ server khi tạo đơn; có thể bổ sung endpoint báo giá trước checkout làm bài tập. Chưa có chat, đánh giá, nhiều người bán, tích hợp vận chuyển hay khuyến nghị AI.

## Một lỗi đáng học từ lần triển khai này

Elasticsearch 9.1.0 Java client giải nén gzip hai lần khi kết hợp HTTP client do Spring Boot quản lý, làm phản hồi HTTP 200/201 vẫn bị báo lỗi đọc JSON. Bài test với server HTTP giả không phát hiện vì không nén phản hồi. Bài test ES thật tái hiện được; nâng **Java client lên 9.1.12**, giữ server 9.1.0, giải quyết lỗi. Tham khảo [issue của Elastic](https://github.com/elastic/elasticsearch-java/issues/1134) và [bản sửa upstream](https://github.com/elastic/elasticsearch-java/pull/1143). Bài học: phải kiểm tra đường đi thực tế giữa các dependency, không chỉ nhìn HTTP status hoặc mock test.
