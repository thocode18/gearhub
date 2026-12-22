# L27 — Dockerfile, Compose và cấu hình môi trường

## Thông tin

- Trạng thái `DONE`.
- Bắt đầu ngày 19/12/2026, hoàn thành ngày 22/12/2026 (Asia/Bangkok).
- Repository `D:\Project\gearhub`, nhánh `main`, commit `6900b83` khi mở bài.
- Đầu ra theo [PLAN](../../PLAN.md#danh-sách-bài-học) gồm build và chạy container thật, giải thích network, volume, secrets và dữ liệu bền vững. Chuẩn bị nền tảng cho L28 (Jenkins) và L29 (staging).

## Phạm vi và kiến thức cần ôn

- Theo [bàn giao L26](L26-totp-ma-khoi-phuc-muc-xac-thuc.md), người học đã thực hành MFA và bổ sung hai phép kiểm tích hợp. L26 đã DONE.
- Ôn môi trường Java, Node, PostgreSQL và cấu hình kết nối từ L03. Học image, container, Dockerfile nhiều stage, layer cache, runtime image, Compose, healthcheck, readiness và cách đưa cấu hình/secrets vào từng service.
- Đã trao đổi các chủ đề trên, tự sửa cấu hình healthcheck và thực hành Compose local.

## Từ bài toán đến giải pháp (từ L16)

- Nhu cầu: GearHub chạy tốt trên máy người học, nhưng người khác clone repository và có môi trường JDK, Node, PostgreSQL khác. Họ cần cách đóng gói và khởi chạy cùng phiên bản ứng dụng.
- Cần chốt thành phần đóng gói thành image, dữ liệu cần bền vững, địa chỉ liên lạc giữa service, cấu hình theo môi trường và điều kiện khởi động.
- Người học sẽ tự chọn cách xử lý trước khi đối chiếu Dockerfile và Compose hiện có. Bài thực hành dự kiến là một phần cấu hình có ý nghĩa, chẳng hạn volume hoặc healthcheck và điều kiện khởi động.
- Kiểm chứng dự kiến gồm build image, chạy stack local với project/volume test riêng, thử frontend/backend/database, health và sự tồn tại của dữ liệu test sau khi thay thế container app. Chỉ dùng cấu hình bí mật ngoài Git.

## Kết quả học và bài làm

- Người học đề xuất đóng gói frontend và backend từ mã nguồn, dùng image có sẵn cho PostgreSQL và khởi chạy bằng Compose. Đã đối chiếu cả năm service trong `compose.yaml`.
- Người học giải thích cần lưu dữ liệu PostgreSQL; sau trao đổi, xác nhận file ảnh sẽ mất khi thay container backend nếu không gắn volume `uploads`. Dự đoán đúng khả năng reindex Elasticsearch từ PostgreSQL.
- Dự đoán đúng backend kết nối `postgres:5432` và PostgreSQL không cần mở cổng ra host. Đã sửa nhầm lẫn về phạm vi phân giải tên `backend` từ trình duyệt và đối chiếu proxy Nginx.
- Người học chọn truyền cấu hình khi khởi chạy. Đã giải thích `.env`, `env_file`, `environment` và ánh xạ `POSTGRES_PASSWORD` sang `DATABASE_PASSWORD`.
- Người học giải thích vai trò JRE và dự đoán đúng cache dependency Maven khi chỉ sửa mã nguồn. Đã đối chiếu stage Node/Vite và Nginx của frontend.
- Người học dự đoán backend lỗi kết nối nếu PostgreSQL chưa sẵn sàng. Tự sửa [`compose.yaml`](../../compose.yaml): lần đầu dùng `service_started`; sau review, bổ sung healthcheck HTTP của backend và chuyển điều kiện khởi động frontend sang `service_healthy`.
- Người học tự build 2/2 image, khởi chạy cả năm service trong project `gearhub-l27` và gửi kết quả. Trợ giảng đối chiếu trực tiếp image và stack đang chạy.
- Người học tự ghi `L27-test` vào file `/data/uploads/l27-test.txt`, thay backend bằng container mới và xác nhận file còn. Giải thích đúng vai trò volume. Trợ giảng xác nhận ID thay đổi và nội dung file không đổi, API sản phẩm vẫn hoạt động.
- Người học chạy ca lỗi với override healthcheck sai cổng, dự đoán đúng frontend không khởi chạy vì `service_healthy`. Trợ giảng quan sát backend `unhealthy` dù endpoint thực trả `UP`, frontend `Exited`; phục hồi cấu hình đúng và kiểm tra stack, API, file dữ liệu test.
- Review cuối: người học dự đoán đúng Compose không tự dừng frontend đang chạy khi backend chuyển thành `unhealthy`. Điều kiện `service_healthy` được sử dụng khi khởi động service phụ thuộc; healthcheck vẫn cập nhật trạng thái về sau.

## Bài tập và điều kiện hoàn thành

- [x] Người học giải thích được image, container, build/runtime, network, volume, cấu hình và secrets qua hỏi đáp và phép kiểm thực tế có hướng dẫn.
- [x] Người học tự viết hoặc điều chỉnh một phần Dockerfile/Compose có ý nghĩa và giải thích lý do. Tự bổ sung healthcheck và sửa điều kiện dependency sau review.
- [x] Review diff, build và chạy container thật trên môi trường local, kiểm chứng ca thành công, ca lỗi quan trọng và dữ liệu bền vững bằng stack test riêng.
- [x] Ghi lại kết quả, giới hạn kiểm chứng và cập nhật [tiến độ](../../PROGRESS.md) khi chốt bài.

## Thay đổi và kiểm chứng

| Việc hoặc lệnh thực sự đã chạy | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| `git status --short --branch` và `git rev-parse --short HEAD` | Working tree sạch trên `main` tại `6900b83`. | Trước khi cập nhật tài liệu. Chưa kiểm tra trạng thái remote trực tiếp. |
| Đọc AGENTS, PLAN, PROGRESS, README session, TEMPLATE và ghi chú L26 | Xác nhận đầu ra và điểm bàn giao của bài. | Chưa đọc Dockerfile/Compose, chưa kiểm tra Docker, chưa build/chạy container. |
| Đọc `compose.yaml`, `compose.dev.yaml`, hai Dockerfile, hai `.dockerignore`, `frontend/nginx.conf`, cấu hình Spring và danh sách tên biến trong `.env.example` | Đối chiếu các service, volume, network, proxy, build/runtime, biến môi trường và endpoint `/actuator/health`. | Đọc mã nguồn; không đọc giá trị secrets trong `.env`. |
| `git diff -- compose.yaml backend/Dockerfile` và `git diff --check` | Hai thay đổi healthcheck backend và điều kiện frontend `service_healthy` đã được người học thực hiện; không có lỗi whitespace. | Review tĩnh, Docker Compose config và hành vi chạy thực tế chưa kiểm chứng. |
| `Get-Command docker`, `docker version`, `docker compose version`, kiểm tra đường dẫn cài Docker Desktop | Chưa nhận diện lệnh Docker, không thấy bộ cài tại các thư mục mặc định. | Chưa có daemon chạy được trong session. |
| `wsl --status`, `wsl --list --verbose`; đọc kiến trúc và build Windows từ registry | WSL chưa được cài; kiến trúc X64. | Truy vấn CIM về phần cứng bị từ chối, chưa xác nhận ảo hóa và tài nguyên thực tế. |
| Ảnh lỗi Docker Desktop do người học gửi; `wsl --version`, `Get-Command docker` | Sau khi người học cài đặt, đã nhận diện WSL 3.0.5.0 và Docker CLI. Docker Desktop báo `Virtual Machine Platform is not enabled`. | `wsl --status` báo access denied trong session, kiểm tra Windows feature cần quyền nâng cao. Chờ người học bật feature và khởi động lại Windows. |
| `docker desktop start`, `docker version`, `docker compose version`, `docker info` và `docker run --rm hello-world` | Docker Desktop 4.103.0, Engine 29.10.2 Linux amd64, Compose v5.8.1; `hello-world` thành công. | Người học đã chuẩn bị máy theo hướng dẫn; trợ giảng khởi động Desktop và kiểm chứng Engine thực tế. |
| Tạo `.env.l27` và `.runtime/l27/compose.test.yaml`, `git check-ignore`, `docker compose -p gearhub-l27 --env-file .env.l27 -f compose.yaml -f .runtime/l27/compose.test.yaml config --quiet` và kiểm tra các trường đã chọn | Cấu hình hợp lệ, file test được Git bỏ qua, database `gearhub_l27`, cổng frontend 18088 và Mailpit 18025, tag image `l27` và ba volume riêng mang tên project. Kiểm tra khớp secrets test và không có secret provider thật. | Chưa tạo stack GearHub; chỉ kiểm chứng cấu hình đã phân giải, chưa build/chạy. |
| Người học chạy `docker compose ... build`; trợ giảng kiểm tra `docker image ls` và `docker run --rm --entrypoint curl gearhub-api:l27 --version` | Build thành công 2/2: `gearhub-api:l27` (ID `63e0cd926e66`, 564 MB), `gearhub-web:l27` (ID `2f873001da02`, 74 MB). Runtime backend có curl. | Kết quả build do người học gửi; image và curl được kiểm tra trực tiếp. |
| Người học chạy `docker compose ... up -d --no-build` và `ps -a`; trợ giảng kiểm tra `ps -a`, frontend `/healthz`, trang chủ, API sản phẩm, backend `/actuator/health`, truy vấn `SELECT count(*) FROM products` trong PostgreSQL test | Cả năm container chạy; backend và postgres healthy; frontend health, trang chủ và API HTTP 200; backend UP; có 6 sản phẩm. | Chỉ smoke các endpoint và kết nối được chọn. Database test `gearhub_l27`. |
| Người học tạo file `l27-test.txt`, `cat` và `docker compose ... up -d --no-deps --no-build --force-recreate backend`; trợ giảng `docker inspect`, `docker exec ... cat` và gọi API sản phẩm trước/sau | Backend ID từ `838a7d210d35` sang `2472caf907ee`; cùng mount `gearhub-l27_uploads:/data/uploads`, file còn `L27-test`, backend healthy và API HTTP 200, 6 sản phẩm. | Chứng minh dữ liệu file volume tồn tại qua thay backend. PostgreSQL container chưa thay thế trong phép kiểm này. |
| Người học dừng frontend và chạy `docker compose ... -f .runtime/l27/compose.unhealthy.yaml up -d --no-build`; trợ giảng `ps -a`, inspect health và curl cổng đúng | Backend unhealthy, các probe exit 1, frontend Exited (0). Endpoint thực tại cổng 8080 vẫn UP; probe cố ý gọi 18081. | Ca lỗi được tạo bằng override test ngoài Git, kiểm chứng điều kiện khởi động với healthcheck thất bại. |
| Trợ giảng `docker compose ... up -d --no-build` với hai file bình thường rồi kiểm tra health, API, dữ liệu | PostgreSQL healthy, backend trở lại healthy, frontend khởi động sau backend, API và `/healthz` HTTP 200, 6 sản phẩm; file `L27-test` còn. | Stack test hoạt động trở lại. |
| Người học chuyển Disk image location từ ổ C sang ổ D bằng Docker Desktop; trợ giảng đọc đường dẫn, dung lượng, `docker info`, `ps -a`, image/volume, HTTP và dữ liệu | Ổ đĩa Docker ở `D:\DockerData\DockerDesktopWSL\disk\docker_data.vhdx` (~6,40 GiB), đường dẫn cũ không còn file; C còn 13,45 GiB so với 6,98 GiB trước. Cả năm container chạy, image ID cũ và ba volume còn. Trang chủ, `/healthz`, API sản phẩm, tìm kiếm Elasticsearch và Mailpit HTTP 200; backend UP, DB có 6 sản phẩm, file `L27-test` còn. | Kiểm chứng smoke và dữ liệu test sau di chuyển, không phải kiểm thử toàn bộ tính năng. |
| `docker compose -p gearhub-l27 --env-file .env.l27 -f compose.yaml -f .runtime/l27/compose.test.yaml stop`, `ps -a`, `docker ps` theo nhãn project, `docker volume ls` và `docker image ls` | Đã dừng 5/5 container theo yêu cầu. Không còn container chạy thuộc project này. Ba volume `gearhub-l27_postgres-data`, `gearhub-l27_elastic-data`, `gearhub-l27_uploads` và hai image tag `l27` vẫn tồn tại. | Stack đã dừng vào lúc chốt bài. Giữ cấu hình test ngoài Git để có thể khởi chạy lại. |

## Câu hỏi và việc còn dở

- Đã đủ đầu ra theo PLAN. Kiểm chứng dữ liệu qua thay backend và di chuyển ổ đĩa Docker đạt. Kiểm chứng riêng thay container PostgreSQL, toàn bộ luồng nghiệp vụ và môi trường staging chưa thực hiện trong L27.
- Stack `gearhub-l27` đã dừng. Khi cần chạy lại, dùng hai file Compose và `.env.l27` đã lưu trong repository local với `up -d --no-build`.

## Quyết định / phát hiện cần giữ

- Dùng Compose project và volume test riêng để giữ dữ liệu đang dùng. Giữ secrets ngoài Git và ghi chú.
- L21 tiếp tục `PAUSED` cho đến khi có staging HTTPS sau L29.

## Điểm tiếp tục

- Bàn giao session chính. Bài tiếp theo theo [PLAN](../../PLAN.md#danh-sách-bài-học) là L28 — Jenkins CI và kiểm tra chất lượng. L21 tạm dừng đến khi có staging sau L29.

## Nhật ký các buổi

- 19/12/2026 — Nhận bàn giao L26, mở L27 theo mẫu. Dừng ở câu hỏi đầu bài trước phần đối chiếu cấu hình và thực hành.
- 19/12/2026 — Đã học qua Compose và Dockerfile; review đạt cấu hình healthcheck do người học sửa. Phát hiện Docker và WSL chưa khả dụng, chuyển sang chuẩn bị môi trường để thực hành thật.
- 22/12/2026 — Người học đã cài đặt môi trường; Docker Engine chạy, `hello-world` thành công. Trợ giảng chuẩn bị project test riêng và xác nhận cấu hình phân giải hợp lệ. Chờ build image GearHub.
- 22/12/2026 — Người học build và chạy stack thực tế thành công, kiểm chứng file volume qua thay backend, thử healthcheck sai cổng. Trợ giảng xác nhận ca thành công, ca lỗi và phục hồi. Chờ chốt phần giải thích cuối.
- 22/12/2026 — Người học di chuyển ổ đĩa Docker sang D qua Settings. Trợ giảng xác nhận đường dẫn mới, dung lượng C tăng và stack, image, volume, API, file test vẫn hoạt động.
- 22/12/2026 — Người học chốt bài. Đã review đạt phần giải thích, diff tự làm, build/chạy thật và các ca kiểm chứng. Dừng stack test và kiểm tra giữ lại volume/image. Chuyển L27 sang `DONE`, bàn giao session chính.
