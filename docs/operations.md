# Vận hành và tích hợp

Các lệnh VPS dưới đây chạy trên Ubuntu với Docker Engine + Compose v2, Nginx, curl, Python 3, Git. Chúng là runbook để thực hành; cần ghi kết quả thực tế trước khi coi đã hoàn thành deploy/restore.

## Cấu hình môi trường

Copy `.env.example` thành `.env` (ngoài Git). Tạo `JWT_SECRET`, `ENCRYPTION_KEY` bằng `openssl rand -base64 32`; password database/admin dùng giá trị ngẫu nhiên riêng. Trên Linux có thể dùng đoạn tạo secrets trong `scripts/ci-e2e.sh` như tham khảo, nhưng không chạy script CI trên dữ liệu thật vì nó dọn volume của project CI.

Staging và demo dùng thư mục `/opt/gearhub/staging`, `/opt/gearhub/demo`, project Compose khác nhau (`gearhub-staging`, `gearhub-demo`), `.env`, secrets và volumes riêng. Đổi `HTTP_PORT` lần lượt 8088/8089. PostgreSQL/Elasticsearch chỉ ở mạng Compose. Mailpit UI chỉ bind loopback; khi dùng hai stack, đổi cổng Mailpit bằng override hoặc bỏ publish UI.

Trên VPS: `PUBLIC_URL=https://...`, `SECURE_COOKIE=true`, `MOCK_PAYMENTS=false` cho demo VNPAY; cấu hình SMTP thật nếu muốn gửi email ra ngoài. Bootstrap chỉ tạo admin khi email chưa tồn tại, không đặt lại mật khẩu khi restart. Sau khi tạo admin và bật MFA, có thể bỏ `BOOTSTRAP_PASSWORD` khỏi môi trường.

## HTTPS

Tạo DNS tới VPS, cấp chứng chỉ bằng ACME/Certbot, chỉnh `infra/nginx/https.conf.example` theo hostname/cổng. Kiểm tra `nginx -t` rồi reload. Reverse proxy HTTPS vào cổng loopback của frontend Compose. Backend không expose ra internet. SSE yêu cầu `proxy_buffering off`; chuyển tiếp scheme/host đúng để OAuth redirect dùng HTTPS.

## Google OIDC

1. Tạo OAuth client Web application trong Google Cloud, cấu hình consent/test users.
2. Authorized redirect URI phải trùng **`<PUBLIC_URL>/login/oauth2/code/google`**.
3. Đặt `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `SPRING_PROFILES_ACTIVE=google`, restart backend.
4. Test tài khoản Google mới; thử trùng email đã đăng ký: phải yêu cầu liên kết thủ công khi đã đăng nhập.
5. Bật MFA rồi test cả password và Google đều yêu cầu TOTP/backup code.

## VNPAY sandbox

Đặt `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET` từ tài khoản sandbox. Đăng ký IPN URL public HTTPS: `<PUBLIC_URL>/api/v1/payments/vnpay/ipn`. Backend tạo Return URL `<PUBLIC_URL>/payment-return?order=...` và ký tham số. Giá trị `vnp_Amount` là VND ×100. Mốc thời gian theo Asia/Ho_Chi_Minh.

Test chữ ký/số tiền sai, callback lặp, failure và thanh toán trễ bằng test tự động trước khi thử sandbox. Không xác nhận paid từ redirect. Merchant sandbox/IPN thực tế cần được nhà cung cấp cho phép; test chữ ký nội bộ không thay thế thử nghiệm kết nối thật.

Tài liệu chính thức: [VNPAY Pay](https://sandbox.vnpayment.vn/apis/docs/thanh-toan-pay/pay.html), [Spring Security OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html).

## Jenkins

Tạo Jenkins controller local và **agent Linux riêng** nhãn `gearhub-linux`, có JDK 21, Node 24, Docker/Compose, Python3, curl, Git. Cài Pipeline, Git, Credentials Binding, SSH Agent, JUnit. Tạo Multibranch Pipeline dùng `Jenkinsfile`; polling mỗi 5 phút. GHCR/VPS chưa cấu hình thì `PUBLISH=false`: chỉ build/test.

Pipeline chạy Maven unit + PostgreSQL Testcontainers → frontend typecheck/build/Vitest → Docker Compose E2E desktop/mobile. Sau E2E, đúng image vừa kiểm thử được tag bằng full commit SHA và đẩy GHCR. Không rebuild image giữa test và push.

Credentials cần cấu hình ở job/folder phát hành tin cậy:

| ID / biến | Mục đích |
|---|---|
| `gearhub-ghcr` username/password | token GHCR có quyền push package |
| `gearhub-staging-ssh` | SSH staging |
| `gearhub-demo-ssh` | SSH demo |
| `REGISTRY_NAMESPACE` parameter | ví dụ `owner/gearhub` (chữ thường) |
| `STAGING_HOST/DIRECTORY/URL` | SSH user@host, `/opt/gearhub/staging`, HTTPS URL |
| `DEMO_HOST/DIRECTORY/URL` | tương tự demo |

Chỉ main và tag trên repository tin cậy được publish. PR job phải chạy agent cô lập và **không có quyền sử dụng credentials phát hành**; điều kiện `when` trong Jenkinsfile không tự tạo ranh giới bảo mật. Dùng folder/job trust và credential scope của Jenkins. Host keys phải được cài sẵn vào known_hosts, không tắt kiểm tra SSH.

Chuẩn bị trên VPS: `.env`, `compose.yaml`, scripts deploy/smoke, registry login chỉ-read để pull private packages. Người SSH có quyền Docker; quyền này tương đương quyền quản trị host. Khi đổi file deploy/Compose, cập nhật chúng ở VPS trước release.

Main deploy staging. Tag cần duyệt bởi tài khoản/nhóm `gearhub-release`, rồi deploy demo. Image tag là SHA; `scripts/deploy.sh` lưu `release.env` và `previous.env`. Smoke lỗi sẽ tự quay về image trước nếu có, lưu `deploy-failure.log`, rồi smoke lại. Deploy đầu tiên chưa có bản trước để rollback sẽ báo lỗi và giữ log.

Tài liệu: [Jenkins Pipeline](https://www.jenkins.io/doc/book/pipeline/).

## Rollback thủ công

```bash
docker compose --env-file .env --env-file previous.env up -d --no-build
bash scripts/smoke.sh https://your-host.example
```

Không chạy migration ngược tự động. Thay đổi schema phải theo expand/contract, bản trước vẫn đọc được. Trước migration phá vỡ tương thích, chuẩn bị kế hoạch downtime/khôi phục riêng và backup đã thử restore.

## Backup và restore

`bash scripts/backup.sh`: tạm dừng backend, pg_dump custom format, snapshot uploads, tự bật backend lại. Đầu ra trong `backups/`, quyền riêng tư qua umask 077. Chuyển bản backup sang storage khác, mã hóa và giữ `ENCRYPTION_KEY` an toàn (cần giải mã MFA sau restore).

```bash
bash scripts/restore.sh backups/<stamp>.dump gearhub_restore_drill1
```

Script chỉ tạo database **mới** có prefix `gearhub_restore_`, không đè DB đang dùng. Tạo một stack thử nghiệm riêng trỏ DB đó, restore archive ảnh vào volume uploads của stack thử, rồi kiểm tra số đơn, FK, tổng tiền, đăng nhập, MFA, tải ảnh và đặt đơn mới. Reindex Elasticsearch từ PostgreSQL.

Ví dụ restore ảnh trong **stack thử nghiệm đã tắt backend**, đứng tại thư mục của stack thử:

```bash
docker compose run --rm --no-deps --user root --entrypoint tar backend -C /data -xzf - < backups/<stamp>-uploads.tgz
```

Xác nhận stack/volume đích trước khi chạy vì lệnh giải nén có thể ghi đè ảnh cùng tên. Giữ stack chính chạy độc lập. Ghi số bản ghi trước/sau, kiểm tra các SKU/đơn mẫu, ảnh và thời gian khôi phục. Không coi chỉ `pg_restore` exit 0 là toàn bộ bài diễn tập thành công.

## Theo dõi và thử lỗi

- `/actuator/health` qua backend nội bộ; smoke kiểm tra frontend, product API và CSRF.
- `docker compose logs --since 10m backend`; đối chiếu traceId khi có lỗi API.
- Kiểm tra disk/volume, số outbox tồn và tuổi event cũ nhất, request latency và lỗi thanh toán.
- Tắt Elasticsearch, sửa sản phẩm, bật lại; xác nhận outbox hết và kết quả search mới.
- Ngắt mạng trình duyệt, đổi trạng thái ở trình duyệt khác, nối lại; xác nhận notifications/đơn khớp DB.
- Load test nhỏ trước: 5–10 người dùng, đọc catalog và checkout dữ liệu riêng, theo dõi p95/lỗi/lock. Không bắn tải vào provider sandbox.
