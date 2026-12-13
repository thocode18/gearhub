# GearHub

Ứng dụng mẫu cửa hàng đồ công nghệ để học Java 21, Spring Boot 4.1.2, PostgreSQL 17, Vue 3 Composition API và TypeScript. Đây là dự án riêng tại `D:\Project\gearhub`, không sử dụng mã nguồn `my-app`.

## Chạy ngay trên máy hiện tại (Windows)

Dùng **PowerShell 7**. Các công cụ portable nằm trong `.tools`, không đổi Java/Node toàn máy.

```powershell
cd D:\Project\gearhub
# Lần đầu trên máy mới: tải JDK, Node, Maven, PostgreSQL, Mailpit.
.\scripts\bootstrap-local.ps1
# Sinh secrets một lần; không ghi đè .env đã có.
.\scripts\setup.ps1
# Build và chạy PostgreSQL, API, Vue, Mailpit.
.\scripts\start-local.ps1
```

- Website: http://127.0.0.1:5173
- API: http://127.0.0.1:8080/api/v1/products
- Email thử nghiệm: http://127.0.0.1:8025
- Quản trị: lấy `BOOTSTRAP_EMAIL` và `BOOTSTRAP_PASSWORD` từ `.env` trên máy, đăng nhập rồi bật MFA tại `/account`. Không có mật khẩu quản trị mặc định trong Git.
- Dừng: `./scripts/stop-local.ps1`. Nhật ký: `.runtime/`.

Chế độ portable dùng PostgreSQL tại `127.0.0.1:55432`, xác thực trust chỉ cho thực hành local; không dùng cấu hình này trên VPS. Mailpit chỉ bắt email, không gửi ra người nhận thật.

### Chuyển chế độ tìm kiếm local

Chạy các lệnh dưới đây trong PowerShell 7 tại thư mục GearHub. `-SkipBuild` dùng lại bản build backend và các gói frontend đã cài. Nếu chưa có bản build local, bỏ `-SkipBuild`.

**Bật tìm kiếm Elasticsearch**

Script `start-search.ps1` khởi động Elasticsearch 9.1.0 tại `127.0.0.1:59200` với heap 512 MB và tải bản portable nếu cần. Sau đó `-WithSearch` khởi động backend với Elasticsearch và worker đồng bộ index.

```powershell
.\scripts\start-search.ps1
.\scripts\start-local.ps1 -SkipBuild -WithSearch
```

**Quay về tìm kiếm PostgreSQL**

Khởi động lại backend với cấu hình tìm kiếm mặc định. Lệnh này dùng được khi Elasticsearch vẫn đang chạy.

```powershell
.\scripts\start-local.ps1 -SkipBuild
```

**Kiểm tra chế độ đang dùng**

Sau khi backend khởi động, API trả `elasticsearch` hoặc `postgresql` trong trường `engine`.

```powershell
(Invoke-RestMethod 'http://127.0.0.1:8080/api/v1/search?q=keychron').engine
```

PostgreSQL lưu dữ liệu sản phẩm ở cả hai chế độ. Khi truy vấn Elasticsearch gặp lỗi, GearHub dùng PostgreSQL để tìm kiếm.

## Chạy toàn bộ bằng Docker Compose

Cần Docker Engine/Desktop với Linux containers, Compose v2, khoảng 4–6 GB RAM dành cho Docker.

```powershell
.\scripts\setup.ps1
docker compose up -d --build
```

Mở http://localhost:8088 và Mailpit http://localhost:8025. Elasticsearch có trong cấu hình này. PostgreSQL và Elasticsearch không mở cổng ra host. Để tự chạy Java/Vue trong IDE, dùng:

```powershell
docker compose -f compose.yaml -f compose.dev.yaml up -d postgres elasticsearch mailpit
.\scripts\dev.ps1 backend
# Terminal khác:
.\scripts\dev.ps1 frontend
```

Không chạy Docker Mailpit và Mailpit portable cùng cổng. Đừng chạy `docker compose down -v` nếu muốn giữ dữ liệu.

## Luồng demo

1. Đăng ký tài khoản khách, mở Mailpit, bấm liên kết và xác nhận email.
2. Đăng nhập, mở sản phẩm, chọn SKU và thêm vào giỏ.
3. Tạo địa chỉ, nhập `WELCOME10` (giảm 10% cho đơn từ 500.000đ), chọn COD hoặc MOCK.
4. Với MOCK, chọn kết quả thành công/thất bại trên chi tiết đơn. Thử tải lại trang và kiểm tra thông báo.
5. Đăng nhập quản trị, thiết lập TOTP bằng ứng dụng xác thực và lưu mã khôi phục. Mở `/admin` để xử lý đơn, sửa SKU/tồn kho, mã giảm giá, tài khoản, phí giao hàng và nhật ký.
6. Kiểm thử callback lặp, thanh toán trễ và hai người mua chiếc cuối cùng nằm trong `CommerceIT`.

Giá, mô tả và minh họa sản phẩm chỉ là dữ liệu mẫu. Hoàn tiền là mô phỏng. Google/VNPAY cần tài khoản sandbox riêng; xem [cấu hình tích hợp](docs/operations.md).

## Mã nguồn

```text
backend/src/main/java/dev/gearhub/
  auth/           JWT, phiên, refresh rotation, Google OIDC, TOTP
  catalog/        sản phẩm, SKU, ảnh; JPA và SQL truy vấn
  commerce/       giỏ hàng, địa chỉ, đơn, giữ kho, thanh toán
  search/         Elasticsearch, outbox, retry, reindex
  notifications/  thông báo bền vững và SSE
  admin/          tài khoản, mã giảm giá, cấu hình, bootstrap
  common/         lỗi API, JSON/JDBC adapter, transaction
backend/src/main/resources/db/migration/  schema và dữ liệu minh họa
frontend/src/     Vue views, Pinia, API client, SSE, component
scripts/          setup, chạy local, smoke, deploy, backup, restore
docs/             yêu cầu, kiến trúc, học tập và vận hành
```

Điểm bắt đầu đọc: `OrderService.checkout` → `settle` → `CommerceIT`. Sau đó đọc `AuthService.refresh`, `BearerFilter`, `frontend/src/api.ts`. SQL rõ ràng giúp quan sát lock/transaction; JPA được dùng cho đọc chi tiết danh mục. API không trả entity trực tiếp.

## Kiểm thử

```powershell
. .\scripts\use-tools.ps1
cd backend
.\mvnw.cmd verify # PostgreSQL Testcontainers: yêu cầu Docker đang chạy
```

Nếu dùng PostgreSQL portable thay cho Docker:

```powershell
$env:TEST_DATABASE_URL='jdbc:postgresql://127.0.0.1:55432/gearhub_test'
# Tùy chọn: thêm integration test với Elasticsearch portable đang chạy.
$env:TEST_ELASTIC_URL='http://127.0.0.1:59200'
.\mvnw.cmd verify
```

**Chỉ trỏ `TEST_DATABASE_URL` vào database test dùng riêng.** Integration test xóa dữ liệu tài khoản và đơn trong database đó để tạo fixture. Mặc định Testcontainers tự tạo container riêng.

```powershell
cd ..\frontend
npm ci
npm run build
npm test
npx playwright install chromium
npm run test:e2e # Cần API + Vue + Mailpit đang chạy
```

E2E dùng database ứng dụng local để đăng ký khách mẫu và đặt đơn, không xóa dữ liệu cũ. `E2E_BASE_URL` và `MAILPIT_URL` cho phép đổi địa chỉ. Báo cáo JaCoCo: `backend/target/site/jacoco/index.html`; Playwright: `frontend/playwright-report/index.html`.

## Tài liệu học

- [Kế hoạch học theo từng session](PLAN.md), [tiến độ](PROGRESS.md) và [prompt mở/kết thúc bài](docs/sessions/README.md)
- [Mô tả sản phẩm và acceptance criteria](docs/product.md)
- [Kiến trúc, ERD, transaction và quyết định thiết kế](docs/architecture.md)
- [API contract](docs/api.md), [OpenAPI JSON](backend/src/main/resources/static/openapi.json)
- [Lộ trình 12 chặng và bài thực hành](docs/learning.md)
- [Jenkins, VPS, Google, VNPAY, backup/restore](docs/operations.md)
- [Kết quả kiểm chứng và giới hạn](docs/verification.md)

Repo cung cấp bản mẫu và bài tập để học từ mã nguồn. Chưa kết nối tài khoản Google/VNPAY của bạn, chưa chạy Jenkins hay triển khai lên VPS thật. Các bước đó cần credentials/hạ tầng do bạn cấu hình; không coi file pipeline là bằng chứng đã triển khai.
