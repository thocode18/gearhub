# Học từ bản mẫu

Quy trình mỗi bài một session nằm ở [PLAN.md](../PLAN.md), chia lộ trình bên dưới thành L01–L32. Đọc [PROGRESS.md](../PROGRESS.md) để biết điểm tiếp tục và dùng [hướng dẫn session](sessions/README.md) để mở, tạm dừng hoặc bàn giao bài học. Tài liệu này giữ vai trò định hướng 12 chặng; tiến độ thực tế chỉ cập nhật trong PROGRESS.

Nhịp tham khảo 8–12 giờ/tuần, tổng 360–480 giờ. Không cần đua tiến độ. Mỗi tuần dành khoảng 2 giờ đọc/thiết kế, 5 giờ tự code, 2 giờ test/debug, 1 giờ review/ghi chép.

Từ L16, bắt đầu mỗi bài bằng một yêu cầu sản phẩm và các tình huống thực tế. Chốt hành vi, chọn cách thiết kế, tự triển khai một phần nhỏ và kiểm chứng. Dùng bản mẫu khi cần đối chiếu kỹ thuật hoặc kết quả. Xem quy trình chi tiết trong [PLAN.md](../PLAN.md#từ-l16--từ-bài-toán-sản-phẩm-đến-code).

| Chặng | Đọc / thực hành 1–3 giờ mỗi đầu việc | Điều kiện qua |
|---|---|---|
| 0. Môi trường | Chạy setup; xem một request trong Network; SELECT một SKU; giải thích HTTP/JSON/transaction | Vue gọi Java và PostgreSQL hoạt động |
| 1. Yêu cầu | Viết lại product brief 1 trang; thêm Given/When/Then cho hủy đơn và hết hàng | Có happy path và failure path rõ |
| 2. Thiết kế | Vẽ lại ERD; giải thích stock/reserved; phác thảo checkout/mobile/loading/error; đi qua UI bằng 1 khách | Tự nối yêu cầu → data → API → UI |
| 3. Khung/Git/CI | Clone riêng; đọc Flyway/error handling/API client; tạo nhánh `codex/first-exercise`; chạy Jenkins local | Test cố ý lỗi làm pipeline đỏ, sửa lại xanh |
| 4. Tài khoản | Đăng ký/xác minh/reset; theo dõi cookie HttpOnly; đọc refresh test; thêm test tài khoản disabled | Không truy cập được dữ liệu khách khác |
| 5. Danh mục | Tạo sản phẩm 2 SKU; thử stale version; kiểm tra ảnh sai; tự thêm một bộ lọc có test | Form/mobile/error hoạt động |
| 6. Giỏ/đơn/kho | Tự viết bảng chuyển trạng thái trước khi đọc service; chạy test 2 người mua chiếc cuối; thêm case coupon hết hạn | Giải thích được lock/rollback/idempotency |
| 7. Thanh toán | Thử MOCK thành công/lỗi; viết test IPN ký đúng nhưng amount sai; sau đó cấu hình VNPAY staging | Phân biệt Return URL với IPN |
| 8. Elasticsearch | Bật Compose; tìm không dấu/gõ sai; tắt ES; sửa sản phẩm; bật lại; reindex | Outbox phục hồi, DB không mất dữ liệu |
| 9. Realtime | Mở hai trình duyệt khách/nhân viên; đổi trạng thái; bật offline rồi online trong DevTools | UI khớp DB sau reconnect |
| 10. OIDC/MFA | Thiết lập Google; thử trùng email; bật TOTP; dùng lại recovery code; thu hồi phiên | Cả password và Google đều yêu cầu MFA |
| 11. Vận hành | Deploy commit SHA; tạo bản lỗi để smoke fail; rollback; backup và restore DB/ảnh vào môi trường khác | Thực hiện được chỉ dựa runbook |

## Bản phát hành học tập

- v0.1: tài khoản, danh mục, quản trị.
- v0.2: COD, tồn kho, coupon.
- v0.3: thanh toán/staging.
- v0.4: Elasticsearch/SSE.
- v1.0: OAuth/MFA, kiểm thử và vận hành được kiểm chứng.

Repository hiện là bản tham khảo tổng hợp, không giả lập lịch sử đã làm từng release. Bạn tạo nhánh/bài tập và tag riêng sau khi qua tiêu chí.

## Git cần thực hành

1. Issue → nhánh ngắn → commit nhỏ → PR → tự review → merge main.
2. Hai nhánh sửa cùng một đoạn README để học giải quyết conflict.
3. Tạo commit làm test đỏ, dùng `git revert` để sửa lịch sử công khai.
4. Cherry-pick một bản sửa lỗi sang nhánh release; phân biệt với merge.
5. Tag có chú thích, viết release notes kèm test/deploy evidence.

Mẫu issue và PR nằm trong `.github`. Không push secrets, `.tools`, `.runtime`, database hay ảnh upload lên Git.

## Nhật ký sau mỗi chặng

Ghi: mục tiêu → điều đã thử → lỗi thực tế → nguyên nhân gốc → bản sửa → test chứng minh → đánh đổi còn lại. Tự giải thích bằng lời của mình trước khi đọc hướng dẫn tiếp.

## Bài mở rộng có giá trị

- Email transactional outbox và resend verification; tránh lỗi SMTP sau khi tài khoản đã tạo.
- Chuẩn hóa category/brand thành bảng riêng, không phá API hiện tại.
- Quote endpoint để hiển thị tổng/coupon chính xác trước khi xác nhận COD.
- MFA recovery/re-enrollment với step-up authentication và audit.
- Coverage mục tiêu 80% branch cho logic nghiệp vụ, đồng thời giữ test tình huống quan trọng.
- Elasticsearch alias/versioned reindex; retry jitter; quan sát tuổi outbox.
- S3, đa instance SSE, hạn mức request phân tán, theo dõi tải có dữ liệu đo thật.

Chỉ coi tốt nghiệp khi một người khác clone và chạy được, và bạn tự demo được các trường hợp lỗi của đơn/kho/thanh toán/quyền cùng deploy/rollback/restore.
