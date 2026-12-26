# GearHub — Tiến độ học

Cập nhật: 26/12/2026 (Asia/Bangkok).

## Điểm tiếp tục

- Đã hoàn thành [L28 — Jenkins CI và kiểm tra chất lượng](docs/sessions/L28-jenkins-ci.md). Tiếp theo là L29 — VPS staging, Nginx và HTTPS. Bắt đầu bằng yêu cầu truy cập staging và kiểm tra hạ tầng hiện có.
- Đã hoàn thành [L27 — Dockerfile, Compose và cấu hình môi trường](docs/sessions/L27-dockerfile-compose-cau-hinh-moi-truong.md) ngày 22/12. Người học tự bổ sung healthcheck và điều kiện chờ `service_healthy`, build 2/2 image, chạy năm container, kiểm chứng file volume qua thay backend và ca healthcheck lỗi/phục hồi. GearHub cũng qua smoke sau khi chuyển ổ đĩa Docker sang D. Đã dừng stack test, giữ volume và image. Bàn giao session chính chọn L28 theo PLAN.
- Đã hoàn thành [L26 — TOTP, mã khôi phục và mức xác thực của phiên](docs/sessions/L26-totp-ma-khoi-phuc-muc-xac-thuc.md). Người học tự bật MFA, thử phiên cũ trên hai trình duyệt với tài khoản khách, tự thêm hai phép kiểm và giải thích đúng cơ chế tiêu thụ mã khôi phục. Hai ca tích hợp đạt 2/2 trên PostgreSQL test riêng. Bàn giao session chính. Bài tiếp theo theo PLAN là L27.
- Đã hoàn thành [L25 — Google OIDC và liên kết tài khoản](docs/sessions/L25-google-oidc-lien-ket-tai-khoan.md). Review đạt phần nhận diện danh tính và MFA. Ca tích hợp đạt 1/1 trên PostgreSQL test riêng, người học báo cả bốn ca với Google thật đều đạt.
- Đã hoàn thành [L24 — SSE, thông báo bền vững và reconnect](docs/sessions/L24-sse-thong-bao-ben-vung-reconnect.md). Người học giải thích được rollback, sự kiện lặp và hết hạn phiên, đồng thời tự thêm phép kiểm số chưa đọc. Ca hủy đơn Playwright với hai phiên local đạt `1/1`. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L23 — Outbox, retry và reindex](docs/sessions/L23-outbox-retry-reindex.md). Ca tắt và bật lại Elasticsearch test đạt. Người học tự sửa hai assertion sau review, đạt 6/6 ca khi chạy với hai phản hồi thật đã lưu và bốn ca đối chứng. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L22 — Elasticsearch: mapping, tìm kiếm và bộ lọc](docs/sessions/L22-elasticsearch-mapping-tim-kiem-bo-loc.md) ngày 12/12. Người học giải thích đúng cơ chế và tự chỉnh hai tham số truy vấn. Ba ca trên index thử và test tích hợp được chọn đều đạt.
- Tạm dừng [L21 — Cổng giả lập và VNPAY sandbox](docs/sessions/L21-cong-gia-lap-vnpay-sandbox.md). Đã review hai phép kiểm thông báo do người học tự viết và chạy đạt 4/4 ca tích hợp được chọn trên PostgreSQL test riêng. Phần thực hành với VNPAY sandbox chưa bắt đầu, quay lại khi có staging HTTPS sau L29.
- Đã hoàn thành [L20 — Vòng đời đơn, hết hạn và hoàn tiền mô phỏng](docs/sessions/L20-vong-doi-don-het-han-hoan-tien.md) ngày 08/12. Người học lập bảng trạng thái, tự viết ba assertion cho ca thu tiền trễ và dự đoán đúng kết quả khi thanh toán đúng hạn commit trước. 5/5 ca tích hợp được chọn đạt trên PostgreSQL test riêng. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L19 — Idempotency khi đặt hàng](docs/sessions/L19-idempotency-khi-dat-hang.md) ngày 07/12. Người học bổ sung phép kiểm `409 KEY_REUSED` và lượng giữ tồn sau lượt bị từ chối. Test lượt gửi lại đạt trên PostgreSQL test riêng, ca đồng thời được review qua mã nguồn.
- Đã hoàn thành [L18 — Checkout, transaction và cạnh tranh tồn kho](docs/sessions/L18-checkout-transaction-canh-tranh-ton-kho.md) ngày 04/12. Hai sơ đồ khóa, commit và rollback đã được review. Test hai khách mua chiếc cuối đạt trên PostgreSQL test riêng ngày 03/12.
- Đã hoàn thành [L17 — Tính tiền, coupon và snapshot giá](docs/sessions/L17-tinh-tien-coupon-snapshot-gia.md) ngày 01/12. Người học chọn đúng nguồn giá theo chính sách giữ giá, tự tính tổng và viết hai assertion cho ca coupon dưới ngưỡng. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L16 — Giỏ hàng và địa chỉ của khách](docs/sessions/L16-gio-hang-dia-chi.md) ngày 29/11. Người học tự sửa cảnh báo thiếu tồn, đạt 4/4 ca component với API giả lập, giải thích cần kiểm tra lại tồn khi checkout và dự đoán đúng địa chỉ khác tài khoản bị từ chối. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L15 — Quản trị sản phẩm, SKU, ảnh và xung đột sửa](docs/sessions/L15-quan-tri-san-pham-sku-anh-xung-dot.md) ngày 29/11. Người học tạo và sửa sản phẩm hai SKU, thử ảnh lỗi, quan sát form cũ bị từ chối và giải thích đúng cách tải lại dữ liệu để áp dụng chỉnh sửa mà vẫn giữ tồn kho mới. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L14 — Phân quyền và quyền sở hữu dữ liệu](docs/sessions/L14-phan-quyen-quyen-so-huu-du-lieu.md) ngày 27/11. Người học giải thích đúng `404` khi khách khác xem đơn và `403` khi khách gọi API nhân viên. Ca hồi quy do người học mở rộng đã đạt trên database test riêng. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L13 — JWT, refresh rotation và thu hồi phiên](docs/sessions/L13-jwt-refresh-thu-hoi-phien.md) ngày 25/11. Người học theo dõi token và cookie trong Network, kiểm chứng đăng xuất và thu hồi từng phiên trên GearHub local, rồi giải thích JWT, phiên và refresh reuse qua review có hướng dẫn. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L12 — Đăng ký, xác minh email và reset mật khẩu](docs/sessions/L12-dang-ky-xac-minh-email-reset-mat-khau.md) ngày 19/11. Người học đã demo qua Mailpit, giải thích vì sao liên kết đã dùng bị từ chối, thử đăng nhập bằng mật khẩu cũ/mới và phân biệt hai loại token cùng cách kiểm tra hash. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L11 — Unit test Java và cách đọc coverage](docs/sessions/L11-java-unit-test-coverage.md) ngày 18/11. Người học tự thêm test `FIXED`, chạy `PricingTest` đạt 7/7 và xác định đúng nhánh còn thiếu khi bỏ ca `value < 0`. Bàn giao session chính chọn bài tiếp theo.
- Đã hoàn thành [L10 — Thay đổi đầu tiên và component test](docs/sessions/L10-nhan-ton-kho-component-test.md) ngày 17/11.
- Đã hoàn thành [L09 — Đọc Java từ controller tới database](docs/sessions/L09-java-controller-database.md) ngày 15/11.
- Bài trước: [L07 — Git cơ bản và mở rộng](docs/sessions/L07-git-issue-branch-commit-review.md), DONE ngày 13/11/2026. Đạt phần cơ bản và cả sáu phần mở rộng qua thực hành có hướng dẫn; mức hỗ trợ và các nhầm lẫn đã sửa lưu trong ghi chú.
- Bằng chứng L07 (13/11): rebase 18cc4b1 → ab0e98a trên nền fc67f50; cherry-pick tạo 77ae0ce, không mang theo guideline.txt; đọc reflog và khôi phục nhánh codex/l07-recovered-review tại 18cc4b1, nội dung đúng, working tree sạch.
- Đã hoàn thành [L08 — Đọc Vue theo luồng chi tiết sản phẩm](docs/sessions/L08-vue-chi-tiet-san-pham.md). Review đạt ngày 14/11 qua đọc code và dự đoán hành vi. Bàn giao session chính chọn L09. Khi mở bài, working tree sạch ở `36559af` trên nhánh `codex/l07-git-practice`.
- Quan sát lúc mở rộng: working tree sạch, HEAD `7609bfe`, nhánh `codex/l07-git-practice` có upstream `origin/codex/l07-git-practice`. Thông tin local đã thay đổi so với cuối phần cơ bản; chưa fetch hoặc kiểm tra trực tiếp GitHub.
- Câu hỏi đào sâu về request đăng nhập/HTTPS chuyển sang L04/L12/L29; các đề xuất UI giữ ở backlog.

`NOT_STARTED` bên dưới có nghĩa chưa có kết quả học được ghi nhận. Người học có thể đã biết một phần; cần thể hiện bằng giải thích/bài tập để cập nhật.

## Quy ước trạng thái

| Trạng thái | Ý nghĩa |
|---|---|
| NOT_STARTED | Chưa bắt đầu bài trong quy trình này |
| IN_PROGRESS | Đang học hoặc còn bài tập/câu hỏi |
| PAUSED | Người học chủ động tạm dừng bài và đã ghi điều kiện tiếp tục |
| NEEDS_REVIEW | Có đầu ra nhưng chưa đủ review để kết luận hoàn thành |
| DONE | Đã đạt điều kiện trong PLAN và có bằng chứng |
| BLOCKED | Chưa thể tiếp tục vì phụ thuộc cụ thể; ghi nguyên nhân và cách gỡ |

## Bảng theo dõi

Tên chủ đề và đầu ra thuộc `PLAN.md`. Chỉ tạo thêm file ghi chú khi bắt đầu bài; không tạo sẵn kết quả cho bài chưa học.

| Bài | Trạng thái | Bắt đầu | Hoàn thành | Ghi chú / bằng chứng |
|---|---|---|---|---|
| L01 | DONE | 01/11/2026 | 02/11/2026 | [Brief, thực hành và review](docs/sessions/L01-kham-pha-san-pham.md); đạt đầu ra theo PLAN |
| L02 | DONE | 03/11/2026 | 04/11/2026 | [Bài làm và review](docs/sessions/L02-user-stories-acceptance-criteria.md); 3 stories, Given/When/Then mua hàng, hết hàng, hủy đơn |
| L03 | DONE | 05/11/2026 | 05/11/2026 | [Môi trường portable và review](docs/sessions/L03-moi-truong-portable.md); đủ đầu ra theo PLAN, mức hỗ trợ và giới hạn đã ghi |
| L04 | DONE | 06/11/2026 | 06/11/2026 | [HTTP, REST, JSON và Network](docs/sessions/L04-http-rest-json-network.md) |
| L05 | DONE | 07/11/2026 | 07/11/2026 | [Bài làm và review ERD, SQL, tồn kho](docs/sessions/L05-erd-sql-ton-kho.md); mức hỗ trợ và kết quả SQL đã ghi |
| L06 | DONE | 07/11/2026 | 08/11/2026 | [Bài làm và review UI/API contract](docs/sessions/L06-ui-api-contract.md); đạt đầu ra qua phác thảo bằng chữ và review mã nguồn |
| L07 | DONE | 08/11/2026 | 13/11/2026 | [Bài làm Git và review](docs/sessions/L07-git-issue-branch-commit-review.md); đạt cơ bản và 6 phần mở rộng có hướng dẫn, đầy đủ mốc thực hành |
| L08 | DONE | 14/11/2026 | 14/11/2026 | [Ghi chú L08](docs/sessions/L08-vue-chi-tiet-san-pham.md) |
| L09 | DONE | 15/11/2026 | 15/11/2026 | [Ghi chú L09](docs/sessions/L09-java-controller-database.md) |
| L10 | DONE | 16/11/2026 | 17/11/2026 | [Nhãn tồn kho và component test](docs/sessions/L10-nhan-ton-kho-component-test.md) |
| L11 | DONE | 18/11/2026 | 18/11/2026 | [Ghi chú L11](docs/sessions/L11-java-unit-test-coverage.md); 7/7 test, 19/19 nhánh cho `Pricing`, review đạt có hướng dẫn |
| L12 | DONE | 19/11/2026 | 19/11/2026 | [Ghi chú L12](docs/sessions/L12-dang-ky-xac-minh-email-reset-mat-khau.md); demo Mailpit, thử liên kết đã dùng và đặt lại mật khẩu, review token/hash có hướng dẫn |
| L13 | DONE | 22/11/2026 | 25/11/2026 | [Ghi chú L13](docs/sessions/L13-jwt-refresh-thu-hoi-phien.md), thực hành Network và thu hồi phiên, review test hồi quy có sẵn |
| L14 | DONE | 27/11/2026 | 27/11/2026 | [Ghi chú L14](docs/sessions/L14-phan-quyen-quyen-so-huu-du-lieu.md), review đạt, 1/1 ca tích hợp đã chọn đạt trên database test riêng |
| L15 | DONE | 29/11/2026 | 29/11/2026 | [Thực hành và review L15](docs/sessions/L15-quan-tri-san-pham-sku-anh-xung-dot.md), kiểm chứng chỉ đọc trạng thái sau xung đột |
| L16 | DONE | 29/11/2026 | 29/11/2026 | [Thực hành và review L16](docs/sessions/L16-gio-hang-dia-chi.md), 4/4 ca component với API giả lập |
| L17 | DONE | 30/11/2026 | 01/12/2026 | [Thực hành và review L17](docs/sessions/L17-tinh-tien-coupon-snapshot-gia.md), 3/3 ca CommerceIT được chọn và 7/7 PricingTest đạt |
| L18 | DONE | 03/12/2026 | 04/12/2026 | [Ghi chú L18](docs/sessions/L18-checkout-transaction-canh-tranh-ton-kho.md), ca hai khách mua chiếc cuối đạt 1/1 với assertion mới |
| L19 | DONE | 07/12/2026 | 07/12/2026 | [Thực hành và review L19](docs/sessions/L19-idempotency-khi-dat-hang.md), ca tích hợp lượt gửi lại đạt 1/1 với assertion mới |
| L20 | DONE | 08/12/2026 | 08/12/2026 | [Thực hành và review L20](docs/sessions/L20-vong-doi-don-het-han-hoan-tien.md), 5/5 ca tích hợp được chọn đạt trên PostgreSQL test riêng |
| L21 | PAUSED | 09/12/2026 | — | [Ghi chú L21](docs/sessions/L21-cong-gia-lap-vnpay-sandbox.md), phần giao dịch và IPN sandbox chưa bắt đầu, tạm hoãn đến sau L29 |
| L22 | DONE | 12/12/2026 | 12/12/2026 | [Thực hành và review L22](docs/sessions/L22-elasticsearch-mapping-tim-kiem-bo-loc.md), giải thích đạt, 3/3 ca trên index thử và 1/1 CommerceIT được chọn |
| L23 | DONE | 13/12/2026 | 13/12/2026 | [Ghi chú L23](docs/sessions/L23-outbox-retry-reindex.md), ca gián đoạn thật đạt và bản assertion cuối đạt 6/6 ca |
| L24 | DONE | 13/12/2026 | 13/12/2026 | [Ghi chú L24](docs/sessions/L24-sse-thong-bao-ben-vung-reconnect.md), hỏi đáp đạt, assertion người học tự thêm và ca Playwright hai phiên đạt `1/1` |
| L25 | DONE | 14/12/2026 | 15/12/2026 | [Ghi chú L25](docs/sessions/L25-google-oidc-lien-ket-tai-khoan.md), review đạt, test tích hợp đạt 1/1, người học báo đạt 4/4 ca với Google thật |
| L26 | DONE | 16/12/2026 | 17/12/2026 | [Ghi chú L26](docs/sessions/L26-totp-ma-khoi-phuc-muc-xac-thuc.md), demo A/B với tài khoản khách, review đạt phần giải thích và assertion, 2/2 ca tích hợp |
| L27 | DONE | 19/12/2026 | 22/12/2026 | [Ghi chú L27](docs/sessions/L27-dockerfile-compose-cau-hinh-moi-truong.md), review đạt, build 2/2, smoke, kiểm chứng volume và ca healthcheck lỗi/phục hồi đạt trên stack test |
| L28 | DONE | 24/12/2026 | 26/12/2026 | [Ghi chú L28](docs/sessions/L28-jenkins-ci.md), Jenkins thật xanh → đỏ → xanh, build #8 đạt 36/36 gồm Elasticsearch |
| L29 | NOT_STARTED | — | — | — |
| L30 | NOT_STARTED | — | — | — |
| L31 | NOT_STARTED | — | — | — |
| L32 | NOT_STARTED | — | — | — |

## Trạng thái ứng dụng tham khảo

- Mốc mã nguồn đã kiểm tra khi thiết lập quy trình: `211cea8` — bản mẫu GearHub.
- Bằng chứng kiểm chứng cũ: [verification.md](docs/verification.md), ngày 29/10/2026. Không phải kết quả chạy lại ngày 01/11/2026 hoặc bằng chứng người học đã hoàn thành bài.
- Các phần provider/hạ tầng chưa kiểm chứng vẫn giữ nguyên giới hạn trong báo cáo đó.

## Backlog ngoài bài đang học

- Đã đóng phát hiện L17 về chữ `Sẻ` trước chuỗi truy vấn SKU. Khi chốt bài, diff của OrderService.java đã rỗng.

- L05 → môi trường terminal: nhãn tiếng Việt trong output psql bị lỗi hiển thị; chưa kiểm tra encoding/client hoặc dữ liệu gốc, chưa sửa. Không kết luận dữ liệu lưu bị hỏng.

- L01 → L06/L16: L06 đã chọn toast sau thêm giỏ và số trên giỏ đếm SKU khác nhau; chưa triển khai hoặc kiểm chứng UI hiện tại. Chi tiết cùng các đề xuất ảnh slide, so sánh/đánh giá và checkout ở ghi chú L06; API chi tiết hiện có một image_url, cần bổ sung dữ liệu nếu triển khai slide nhiều ảnh.
- L01 → L06/L08: người học thấy menu sơ sài, bộ lọc làm cuộn lên đầu; chưa tái hiện, cần xác định hành vi mong muốn.
- L01 → L03: start-local chạy npm ci khi frontend có thể vẫn giữ native binding; log npm xác nhận EPERM, nguyên nhân khóa file là giả thuyết. Xem xét dừng đúng frontend trước cài thư viện; chưa sửa script.
- L01 → L04/L12/L29: giải thích request đăng nhập, HTTPS và lưu mật khẩu; việc thấy payload trong DevTools không tự chứng minh có lỗ hổng. Chưa audit triển khai.
- L03 → bảo trì môi trường: stop-local bỏ qua Java/Node khi Path trống, không báo rõ; lần dừng PostgreSQL thứ hai báo thiếu postmaster.pid. Đã thực hành dừng thành công sau khi đọc được Path ở cửa sổ mới, chưa sửa script. Kiểm tra trước đó là PowerShell 5.1 64-bit, IsAdmin=False; chưa xác nhận dùng PowerShell 7. Xem L03 trước khi xử lý tiếp.
- L03 → điều tra khi tái hiện: PostgreSQL từng gián đoạn rồi phục hồi theo log 05/11; chưa xác định nguyên nhân. Không đồng nhất với giả thuyết EPERM. Lần npm ci người học gửi thành công, nhưng không chứng minh lỗi EPERM cũ đã được sửa.
- L03 → rà soát dependency: npm báo 5 moderate severity vulnerabilities trong output người học gửi; chưa đọc báo cáo audit chi tiết, chưa chạy audit fix hoặc nâng phiên bản.

## Nhật ký bàn giao

### 26/12/2026 — Chốt L28

- Người học tự dựng controller và agent Linux, viết stage, tạo lỗi assertion trên bản sao backend rồi sửa. Jenkins ghi nhận #1 đạt, #2 thất bại đúng dòng 27, #3 đạt lại. Đã đóng gói JAR và chạy Maven verify.
- Người học sửa kết nối Testcontainers, đọc ca bị bỏ qua và bổ sung Elasticsearch riêng. Đối chiếu báo cáo #8 đạt 7 unit test và 29 integration test. Review đạt điều kiện phát hành và cách đọc báo cáo. Job thực hành chạy backend riêng.
- Bàn giao L29, giữ L21 PAUSED đến khi có staging HTTPS sau L29.

### 22/12/2026 — Chốt L27

- Người học tự bổ sung healthcheck backend và điều kiện `service_healthy` cho frontend sau review. Tự build hai image, chạy năm container và kiểm chứng file trên volume vẫn tồn tại qua thay backend.
- Đã kiểm chứng ca healthcheck sai cổng: backend unhealthy, frontend không khởi động. Phục hồi cấu hình đúng đem lại backend healthy, frontend hoạt động và API HTTP 200. Người học giải thích đúng phạm vi điều kiện khởi động.
- Người học chuyển ổ đĩa Docker từ C sang D, trợ giảng xác nhận image, volume, health, API và file test còn. Dừng 5/5 container test theo yêu cầu, giữ ba volume và hai image tag `l27`. Chốt `DONE`, bàn giao session chính chọn L28. L21 tiếp tục PAUSED đến sau L29.

### 22/12/2026 — Chuẩn bị thực hành L27

- Người học đã cài Docker Desktop và WSL 2 theo hướng dẫn. Trợ giảng khởi động Desktop, xác nhận Linux Engine/Compose và chạy thành công `hello-world`.
- Cấu hình test riêng `gearhub-l27` đã qua `docker compose config --quiet`; kiểm tra cổng, image, volume và secrets test. Tiếp tục build và chạy GearHub. Giữ `IN_PROGRESS`.

### 19/12/2026 — Mở bài L27

- Working tree sạch trên `main` tại `6900b83` trước khi cập nhật tài liệu. Nhận bàn giao L26 đã DONE, giữ L21 PAUSED đến khi có staging sau L29.
- Mở ghi chú theo mẫu và chuyển L27 sang `IN_PROGRESS`. Chờ người học đề xuất cách đóng gói và khởi chạy hệ thống. Chưa kiểm tra Docker hay build/chạy container.

### 17/12/2026 — Chốt L26

- Người học tự bật MFA và quan sát phiên cũ về trang đăng nhập trên trình duyệt B. Đã review hai phép kiểm mã sai và mã khôi phục dùng lại do người học thêm. Hai ca tích hợp đã chọn đạt trên PostgreSQL test riêng.
- Người học giải thích đúng vai trò của kết quả lệnh xóa khi hai yêu cầu cùng dùng một mã khôi phục. Chuyển L26 sang `DONE` và bàn giao session chính.

### 16/12/2026 — Mở bài L26

- Nhận bàn giao L25. Working tree sạch trên `main` tại `fa34a0c` trước khi cập nhật tài liệu. Đã mở ghi chú L26 theo mẫu và đặt câu hỏi về hai trình duyệt. Chưa chạy test L26.

### 15/12/2026 — Chốt L25

- Người học giải thích đúng vì sao tài khoản đã liên kết vẫn được nhận diện khi đổi email và khi nào GearHub cấp phiên đầy đủ cho tài khoản có MFA.
- Ca tích hợp có assertion do người học bổ sung đạt 1/1. Người học báo bốn ca với Google thật đều đạt sau khi sửa callback theo địa chỉ công khai của GearHub. Chuyển L25 sang `DONE` và bàn giao session chính.

### 15/12/2026 — Hoàn thành phần thực hành L25

- Người học báo đăng nhập Google A thành công. Với B, GearHub từ chối đăng nhập khi trùng email, cho vào đúng tài khoản sau liên kết và yêu cầu MFA ở lượt đăng nhập mới. Mã sai bị từ chối, mã đúng mở tài khoản B.
- Đã review phép kiểm tài khoản đích do người học bổ sung và chạy đạt ca tích hợp trên PostgreSQL test riêng. Tiếp tục phần giải thích trước khi chốt bài.

### 14/12/2026 — Mở bài L25

- Working tree sạch trên `main` tại `314ae06` trước khi cập nhật tài liệu. L24 đã `DONE` theo ghi chú bàn giao.
- Mở ghi chú L25 theo mẫu và chuyển sang `IN_PROGRESS`. Bước đầu là chốt hành vi khi Google trả về email đã có tài khoản GearHub. Phần đối chiếu code, bài tự làm và kiểm chứng sẽ tiếp tục sau khi người học trả lời.

### 13/12/2026 — Chốt L24

- Người học tự thêm phép kiểm lấy số chưa đọc trước khi ngắt mạng và chờ số đó tăng đúng một sau khi nối lại. Playwright desktop đạt `1/1` với hai phiên đăng nhập riêng. Phiên bị ngắt thấy đơn **Đã hủy** và chuông tăng đúng một sau khi online.
- Review đạt phần giải thích rollback, sự kiện lặp và hết hạn phiên. Các ca chuyển sang **Đang giao**, rollback, lặp sự kiện, hết hạn phiên và đồng bộ qua API khi SSE còn ngắt chưa được diễn tập riêng. Chuyển `DONE` theo đầu ra trong PLAN và bàn giao session chính.

### 13/12/2026 — Review bài thực hành L24

- Người học thêm phép kiểm số trên chuông sau khi kết nối lại. Ca Playwright desktop đạt `1/1` trên GearHub local với hai phiên trình duyệt. Phiên offline thấy đơn **Đã hủy** và số chưa đọc tăng đúng một sau khi online lại.
- Giữ `IN_PROGRESS`. Ca sự kiện lặp và hết hạn phiên đã được đối chiếu qua mã nguồn, còn phần người học giải thích và chốt bài.

### 13/12/2026 — Mở bài L24

- Working tree sạch trên `main` tại `1901833` trước khi cập nhật tài liệu. Commit đã chứa ghi chú L23 với trạng thái `DONE`.
- Mở ghi chú L24 theo mẫu và chuyển sang `IN_PROGRESS`. Chờ người học chốt hành vi khi khách có mạng lại. Phần đọc code, bài thực hành và kiểm chứng local sẽ thực hiện sau bước này.

### 13/12/2026 — Review đạt L23

- Người học tự sửa `Assert-Search.ps1` sau gợi ý về `Where-Object`. Script đạt với hai phản hồi thật đã lưu và bốn ca đối chứng, gồm sản phẩm đúng ở vị trí thứ hai, sai engine, ID và tên thuộc hai item khác nhau, và danh sách rỗng.
- Kết hợp phần giải thích transaction, retry, reindex với ca gián đoạn thật và bài assertion đạt, chuyển L23 sang `DONE`. Bản assertion được chạy lại trên phản hồi đã lưu. Ca tắt và bật Elasticsearch thật đã thực hiện ở lượt kiểm chứng trước.

### 13/12/2026 — Kiểm chứng gián đoạn L23

- Đã chạy ca sửa tên Keychron K2 khi Elasticsearch test dừng trên PostgreSQL 17.6 và Elasticsearch 9.1.0 test riêng. Sau khi bật lại cùng index, worker tự đồng bộ. Tên mới có trong Elasticsearch và truy vấn trả một sản phẩm cùng ID, outbox từ 1 về 0. Đã dừng các dịch vụ test.
- Người học tự viết phần kiểm tra `engine`, ID và tên. Đã review và chạy thử script trên hai phản hồi thật. Cả hai lượt dừng ở `Should` vì script chạy ngoài Pester. Phần kiểm tra sản phẩm vẫn lấy `items[0]`. Chờ bản sửa để chạy lại trên phản hồi đã lưu.

### 13/12/2026 — Mở bài L23

- Working tree sạch trên `main` tại `fc1dcb4` trước khi cập nhật tài liệu. Commit đã chứa hai thay đổi truy vấn của người học và ghi chú bàn giao L22.
- Mở ghi chú L23 theo mẫu và chuyển sang `IN_PROGRESS`. Chờ người học chốt hành vi lưu và tìm kiếm khi Elasticsearch gián đoạn. Chưa có bài làm hoặc kết quả chạy test L23.

### 12/12/2026 — Review đạt L22

- Người học chốt các ca tìm kiếm, tự thêm `operator: and` và đổi `AUTO` thành `AUTO:4,6` sau hướng dẫn. Review cuối buổi xác nhận người học giải thích đúng khác biệt với `ILIKE`, điều kiện khớp token, dung sai theo độ dài và vai trò của `brand`/`price` trong mapping.
- Đã kiểm tra tìm có dấu và không dấu ở lần đo ban đầu. Sau thay đổi, 3/3 ca trên index Elasticsearch riêng đạt, cùng 1/1 CommerceIT được chọn và 7/7 PricingTest trên lần chạy tích hợp với PostgreSQL test riêng. Mức hỗ trợ và giới hạn của từng phép kiểm nằm trong ghi chú L22.
- Chuyển L22 sang `DONE`. Bài làm trong working tree trên `main` tại `e4bf88b`. Bàn giao phần đồng bộ tìm kiếm cho L23 theo PLAN.

### 12/12/2026 — Mở bài L22

- Quan sát trước khi cập nhật tài liệu: working tree sạch trên `main` tại `e4bf88b`. Mở ghi chú L22 theo mẫu và chuyển bài sang `IN_PROGRESS`.
- Bắt đầu từ tiêu chí trả về sản phẩm khi khách gõ không dấu. Chưa có bài làm hoặc lần kiểm thử Elasticsearch của L22.

### 12/12/2026 — Tạm dừng L21 trước thực hành sandbox

- Người học chọn quay lại phần giao dịch và IPN VNPAY sandbox khi đã triển khai staging ở L29. Ban đầu ghi `IN_PROGRESS` vì phần luồng thanh toán và test local đã có bằng chứng. Chưa thực hiện giao dịch thử hoặc nhận IPN từ máy chủ VNPAY.
- Sau khi người học yêu cầu đặt trạng thái tạm dừng riêng, chuyển L21 sang `PAUSED` và ghi điều kiện tiếp tục trong ghi chú.
- L22 là bài tiếp theo theo PLAN và có thể thực hành với Elasticsearch local.

### 09/12/2026 — Mở bài L21

- Working tree sạch trên `main` tại `9ab1e12` trước khi cập nhật tài liệu. Mở ghi chú L21 theo mẫu và chuyển sang `IN_PROGRESS`.
- Bắt đầu với quyết định về trải nghiệm khách và trạng thái thanh toán khi trình duyệt về trước IPN. Chưa có bài làm, lần chạy test hay giao dịch sandbox của L21.

### 08/12/2026 — Review đạt L20

- Người học hoàn thành bảng trạng thái đơn và thanh toán cho hủy, hết hạn và thu tiền trễ. Đã đối chiếu khóa dòng đơn và điều kiện tác vụ hết hạn qua mã nguồn. Người học dự đoán đúng ca thanh toán đúng hạn commit trước.
- Người học tự viết ba assertion chứng minh đơn A vẫn hết hạn, khoản thu trễ chờ hoàn và B giữ chiếc cuối. Ca mới và bốn ca liên quan đạt trên PostgreSQL 17.6 test riêng, cùng 7/7 PricingTest. Chuyển L20 sang `DONE` theo yêu cầu chốt bài.

### 08/12/2026 — Mở bài L20

- Working tree sạch trên `main` tại `6bde6e0` trước khi cập nhật tài liệu. Commit này chứa các assertion L19 về `409 KEY_REUSED` và lượng giữ tồn trong `CommerceIT`.
- Mở ghi chú L20 theo mẫu và chuyển sang `IN_PROGRESS`. Chờ quyết định xử lý đơn đầu tiên trong ca thanh toán đến trễ. Chưa có bài làm hoặc kết quả kiểm thử L20.

### 07/12/2026 — Review đạt L19

- Người học chốt hành vi thử lại, đối chiếu key và hash với checkout GearHub, giải thích lượng giữ tồn vẫn là một chiếc khi hai request gửi cùng nội dung. Review có hướng dẫn về khóa dòng tài khoản và thời điểm trả đơn đã lưu.
- Người học tự sửa test để kiểm tra `409 KEY_REUSED` và lượng giữ tồn sau khi đổi nội dung. Bản sửa đạt 1/1 CommerceIT và 7/7 PricingTest trên lần chạy với PostgreSQL test riêng. Chuyển L19 sang `DONE`.

### 07/12/2026 — Mở bài L19

- Đọc bàn giao L18 về thứ tự khóa, rollback và phép đếm số đơn. Working tree sạch trên `main` tại `8f5a22d` trước khi ghi tài liệu.
- Mở L19 ở trạng thái `IN_PROGRESS`. Chờ người học dự đoán kết quả khi thử lại sau mất kết nối. Chưa có kết quả thực hành L19.

### 04/12/2026 — Review đạt L18

- Người học hoàn thành sơ đồ hai khách tranh chiếc cuối và sơ đồ rollback khi SKU thứ hai hết hàng. Phép kiểm số đơn người học hoàn thiện đã đạt trên PostgreSQL test riêng trong lần chạy ngày 03/12. Chuyển L18 sang `DONE` và kết thúc session tại đây.

### 03/12/2026 — Mở bài L18

- Xác nhận L17 đã `DONE` và đối chiếu ghi chú về hai assertion do người học viết. Working tree sạch trên `main` tại `ec184f0` trước khi cập nhật tài liệu.
- Mở ghi chú L18 ở trạng thái `IN_PROGRESS`. Chờ người học dự đoán kết quả đơn của An, đơn của Bình và số lượng còn có thể bán. Chưa có bài làm hoặc kết quả kiểm thử L18.

### 01/12/2026 — Review đạt L17

- Người học áp dụng đúng quy tắc tiền hàng tối thiểu, giữ lượt coupon khi checkout bị từ chối và làm tròn tiền giảm theo VND. Ở câu cuối, người học chọn đơn giá 500.000 ₫ từ giỏ hàng trong tình huống server đã lưu giá cam kết.
- Test do người học điền hai assertion và hai ca phòng thủ sẵn có đều đạt trên PostgreSQL test riêng trong lần chạy ngày 01/12. Đã cập nhật L17 thành `DONE`.

### 30/11/2026 — Mở bài L17

- Xác nhận L16 đã `DONE`. Working tree sạch trên `main` tại `69bc875` trước khi cập nhật tài liệu.
- Chuyển L17 sang `IN_PROGRESS`. Chờ người học chọn giá áp dụng và thời điểm báo khách khi giá danh mục đổi trước lúc đặt đơn.

### 29/11/2026 — Review đạt L16

- Người học chọn lưu số lượng mong muốn và tự sửa cảnh báo để hiển thị số có thể mua. Kiểm tra kiểu, 5 test frontend sẵn có và 4 ca component với API giả lập đều đạt trên bản sửa cuối.
- Người học giải thích backend cần kiểm tra lại `available` ở checkout và dự đoán đúng địa chỉ của tài khoản khác không khớp truy vấn nên checkout dừng. Đối chiếu mã nguồn xác nhận phản hồi `404 NOT_FOUND` cho ca địa chỉ này. L16 đạt tiêu chí theo PLAN và bàn giao session chính.

### 29/11/2026 — Mở bài L16

- Working tree sạch trên `main` tại `022a24d` khi mở bài. Đọc phiếu L16 và phần bàn giao L15.
- Mở ghi chú L16 và chuyển sang `IN_PROGRESS`. Giao quyết định về số lượng lưu trong giỏ khi tồn giảm từ 5 xuống 2.

### 29/11/2026 — Review đạt L15

- Người học giải thích đúng rằng form cũ có thể ghi tồn `Green` từ 26 về 25 nếu bỏ kiểm tra `version`. Người học chọn tải lại trang trước khi lưu giá `Red` để giữ dữ liệu mới. Trợ giảng làm rõ cần mở lại form và áp dụng lại thay đổi giá trên dữ liệu vừa tải.
- L15 đạt các đầu ra theo PLAN qua thực hành trên UI, kiểm tra trạng thái chỉ đọc và review mã nguồn có hướng dẫn. Bàn giao session chính chọn bài tiếp theo.

### 29/11/2026 — Hoàn thành thực hành L15, chờ review cuối

- Người học báo tệp ảnh lỗi bị từ chối và tab B hiện cảnh báo sản phẩm đã thay đổi. Đọc PostgreSQL local xác nhận tồn `Green` là 26, giá `Red` là 100.000 ₫ và `version` là 2.
- Đối chiếu validation và cách UI hiển thị thông báo với mã nguồn. Trạng thái `NEEDS_REVIEW`, chờ người học giải thích rủi ro ghi đè từ form cũ và cách lưu lại trên dữ liệu mới.

### 29/11/2026 — Mở bài L15

- Working tree sạch trên `main` tại `74d99ab` khi mở bài. Đọc bàn giao L14 và đối chiếu hướng dẫn chạy local, điều kiện truy cập `/admin` và luồng lưu sản phẩm trong mã nguồn.
- Mở ghi chú L15 và chuyển sang `IN_PROGRESS`. Chờ người học tự kiểm tra `/admin`. Chưa kiểm chứng hành vi trên ứng dụng đang chạy.

### 27/11/2026 — Review đạt L14

- Sau khi mở rộng kiểm thử GET, người học giải thích đúng `404` theo quyền sở hữu đơn và `403` theo vai trò. Kết hợp kết quả chạy ca hồi quy trên database test riêng, L14 đủ điều kiện `DONE` theo PLAN.
- Bàn giao session chính chọn bài tiếp theo.

### 27/11/2026 — Kiểm chứng bài làm L14

- Người học dự đoán đúng quyền theo vai trò và chủ đơn, sau đó tự bổ sung hai assertion cho phản hồi GET của khách không sở hữu đơn.
- `CommerceIT.otherCustomerCannotReadOrCancelOrder` đạt trên database PostgreSQL mới tạo dành riêng cho test. Chờ người học giải thích sự khác nhau giữa phản hồi `404` và `403`.

### 27/11/2026 — Mở bài L14

- Xác nhận L13 đã hoàn thành ngày 25/11. Working tree sạch khi mở bài trên `main` tại `c247236`.
- Đọc mã xử lý xác thực, vai trò và quyền sở hữu đơn, ca kiểm thử `otherCustomerCannotReadOrCancelOrder` và hướng dẫn dùng database test riêng. Chưa chạy integration test.
- Mở L14 với tình huống hai khách và một đơn thử nghiệm. Bước tiếp theo là review dự đoán của người học rồi nối từng trường hợp với mã nguồn.

### 25/11/2026 — Review đạt L13

- Người học tìm thấy `accessToken` và `gh_refresh`, quan sát `refresh` trả `200`, rồi kiểm chứng đăng xuất và thu hồi phiên ẩn danh mà phiên thường vẫn hoạt động.
- Sau hướng dẫn, người học xác định API lấy đơn dùng `accessToken`, dự đoán đúng JWT bị từ chối khi phiên đã thu hồi và giải thích vì sao refresh token mới mất hiệu lực khi phiên bị thu hồi. Báo cáo Failsafe có sẵn ghi nhận `refreshReuseRevokesWholeSession` và `revokedJwtAndMissingCsrfAreRejected` đạt. Chưa chạy lại integration test.
- Chuyển L13 sang `DONE` theo PLAN. Bàn giao session chính chọn bài tiếp theo.

### 25/11/2026 — Tiếp tục L13

- Bài mở ngày 22/11 trong chat khi workspace chỉ đọc. Ngày 25/11 đã xác nhận commit L12 `ba921f9` và lưu ghi chú cùng điểm tiếp tục L13.
- Trạng thái `IN_PROGRESS`. Chờ người học quan sát phản hồi đăng nhập của tài khoản thử nghiệm trong Network.

### 19/11/2026 — Review đạt L12

- Sau khi đọc code theo gợi ý, người học xác định đúng mục đích và thời hạn của `VERIFY` và `RESET`, trường `verified` được cập nhật khi xác minh, cùng hai giá trị GearHub dùng để kiểm tra mật khẩu khi đăng nhập.
- Trợ giảng làm rõ tên cột `password_hash` và việc `consume()` dò dòng theo `hash`, `purpose` và thời hạn rồi xóa dòng và lấy `account_id`. Đủ tiêu chí theo PLAN qua demo local người học báo và review có hướng dẫn. Bàn giao session chính chọn bài tiếp theo.

### 19/11/2026 — Thực hành Mailpit và đổi mật khẩu trong L12

- Người học báo đã đăng ký, xác minh email qua Mailpit, thấy lỗi khi dùng lại liên kết và giải thích mã cũ bị xóa sau lần xác minh thành công. Đã yêu cầu đặt lại mật khẩu, dùng thư Mailpit để đổi, thử đăng nhập với mật khẩu cũ bị từ chối và mật khẩu mới thành công.
- Đã đối chiếu hành vi với code. Tiếp tục bài giải thích `VERIFY`, `RESET` và cách GearHub lưu, kiểm tra hash.

### 19/11/2026 — Bắt đầu L12

- Quan sát local lúc mở bài: working tree sạch trên `main` tại `8a6ce2d`, commit đã chứa bài làm và ghi chú L11 nhắc trong bàn giao ngày 18/11.
- Bước đầu là người học tự mở GearHub và Mailpit local, đăng ký tài khoản thử nghiệm và mô tả kết quả trước khi bấm liên kết xác minh. Chưa có kết quả thực hành L12.

### 18/11/2026 — Review đạt L11

- Người học bổ sung `discountLessThanSubtotal` và tự chạy lại `PricingTest`. Báo cáo Surefire xác nhận 7 test đạt; JaCoCo ghi 19/19 nhánh cho `Pricing` cả trước và sau khi thêm test.
- Sau khi tách câu hỏi thành từng bước, người học giải thích khi nào Java xét vế phải của `||` và xác định sẽ thiếu kết quả `true` của `value < 0` nếu bỏ ca giá trị âm. Ghi chú lưu mức hỗ trợ và phạm vi kiểm chứng.
- Bài làm và ghi chú L11 ở working tree trên `main`, HEAD `5bc240f`. Bàn giao session chính chọn bài tiếp theo.

### 18/11/2026 — Bắt đầu L11

- Quan sát local lúc mở bài: working tree sạch trên `main` tại `5bc240f` (`L10 nhan ton kho component test`). Bản ghi ngày 17/11 mô tả trạng thái tại buổi L10.
- Đã đọc `PricingTest`, `Pricing` và cấu hình JaCoCo. Bài đầu tiên là tự diễn giải phép tính và kỳ vọng trong `percentageRoundsDown`.

### 17/11/2026 — Review đạt L10

- Người học thêm điều kiện theo SKU đang chọn và kiểm tra chuyển qua bốn mốc trên cùng component. Sau gợi ý, giải thích đúng nhãn ẩn khi đổi sang SKU còn 6 chiếc. Mức hỗ trợ và bài làm ghi trong phiếu L10.
- Trợ giảng đã chạy Vitest đạt 5/5 cùng type-check và build. Người học thử thêm Brown vào giỏ và báo số lượng của phiên bản đó tăng từ 1 lên 2. Thay đổi L10 đang ở working tree trên nhánh `main`.

### 15/11/2026 — Review đạt L09

- Người học theo được request chi tiết từ controller qua service tới JPA/SQL và Map phản hồi. Log ở đầu service xác nhận slug và staff đúng dự đoán. Mức hỗ trợ và bài làm được ghi trong phiếu L09.

### 13/11/2026 — Review đạt toàn bộ L07 mở rộng

- Người học thực hành rebase nhánh review, cherry-pick riêng một commit, dự đoán đúng không mang theo file của commit cha; tìm vị trí cũ bằng reflog và tạo nhánh khôi phục 18cc4b1.
- Trợ giảng đối chiếu nhánh/log/reflog/nội dung file với output người học; review đạt phần 6 và toàn bộ phạm vi PLAN mở rộng. Đã giải thích việc viết lại lịch sử chia sẻ không tự chuyển công việc đồng đội sang nền mới.
- L07 DONE có hướng dẫn: trợ giảng cung cấp lệnh, gợi ý và mẫu PR theo yêu cầu; người học tự thực thi, sửa conflict/review và trả lời câu hỏi. Không khẳng định đã làm độc lập hoặc kiểm chứng UI/provider.
- Alice hiện ở codex/l07-recovered-review/18cc4b1, sạch; các nhánh review, base và cherry-pick được giữ để ôn. Chỉ cập nhật tài liệu tổng kết, chưa commit/push; bàn giao session chính chọn L08.

### 12/11/2026 — L07: review đạt phần PR

- Người học yêu cầu mẫu PR ngắn; trợ giảng cung cấp theo mẫu .github, ghi rõ tài liệu chưa triển khai UI. Người học thực hành sửa theo góp ý trên nhánh review riêng.
- Sau hai lần chỉnh câu mô tả và newline cuối file, người học kiểm tra diff/cached diff, commit 18cc4b1 và tự viết mục Kiểm chứng: chỉ thêm một dòng, diff check không lỗi, chưa thử chuyển trang trên ứng dụng.
- Kiểm tra local xác nhận Alice sạch ở 18cc4b1, commit chỉ thêm một dòng. Review phần 5 đạt có mẫu/gợi ý; chưa tạo PR GitHub. Tiếp tục phần 6 theo PLAN, chưa thực thi rebase/cherry-pick/reflog thay người học.

### 12/11/2026 — L07: review remote và chuyển sang PR

- 11/11: Alice commit a5392a9 rồi push; Bob quan sát trạng thái cũ, fetch thấy behind 1 nhưng file chưa đổi, pull --ff-only đưa nhánh và file tới commit mới.
- 12/11: Bob có a3d565a chưa push, Alice push 3277e01; Bob push bị từ chối fetch first, fetch thấy phân kỳ 1/1, merge thành 31d544a, giữ cả alice.txt/bob.txt, push thành công; Alice pull fast-forward tới cùng commit.
- Đã giải thích lại fetch/merge khác pull, origin là tên remote, origin/nhánh là tham chiếu local theo dõi remote, upstream giúp so sánh ahead/behind. Người học xác nhận Alice push không tự cập nhật origin/nhánh tại Bob.
- Kiểm tra đọc local xác nhận hai clone sạch và remote cùng 31d544a; không truy cập GitHub. Phần 4 đạt có hỗ trợ; phần 5–6 còn thiếu. Đã đọc mẫu PR/feature/bug, giao bài mô tả PR giả lập cho a5392a9.

### 10/11/2026 — L07: review merge/conflict

- Hai nhánh cùng xuất phát ce674ef: toast-short ở 0a35fa5, toast-detail ở bcda384. Người học merge short vào detail, tự sửa conflict, stage và tạo merge commit 93e1056.
- Review phát hiện mất newline cuối file; người học sửa, diff cached rỗng nhưng merge commit vẫn ghi nhận hai cha. Ban đầu nhầm gộp hai file và diff phản ánh lịch sử; đã giải thích lại, người học xác nhận hai commit khác nhau có thể có diff rỗng. Cần tiếp tục củng cố trong phần remote.
- Kiểm tra local xác nhận hai cha, nội dung chi tiết và working tree sạch. Chưa thực hành remote tập; bước tiếp theo chuẩn bị bare repository cùng hai clone local.

### 10/11/2026 — L07: review phần sửa sai

- Người học tự chạy các lệnh trong repository tập; có output status/diff/nội dung/log xác nhận bỏ stage giữ file, restore bỏ sửa, amend đổi commit, revert thêm commit hoàn tác và reset ba chế độ.
- Các mốc: 0849a01 bản gốc; amend 3db3b85 → 9c0085d; revert ce674ef; commit tập 669acad rồi reset soft về ce674ef, mixed/hard giữ cùng HEAD. Trợ giảng kiểm tra lại status/log/reflog và note.txt, khớp bằng chứng.
- Đã chỉnh hiểu nhầm hard luôn về commit trước và revert tự cập nhật remote; người học xác nhận chưa push thì remote chưa có commit hoàn tác. Review phần 2 đạt với hướng dẫn; phần 3–6 còn thiếu.
- Tiếp tục merge/conflict trong repository tập; chưa tạo nhánh hay merge cho bài này. Chỉ cập nhật tài liệu GearHub, không làm thay thao tác thực hành.

### 09/11/2026 — L07: lịch sử, so sánh nhánh và chuyển sang sửa sai

- Người học gửi output log/diff, xác nhận đã merge PR trên GitHub; sau fetch, origin/main ở merge commit f9cdaed, main local vẫn 05e2cae, nhánh học tập 7609bfe.
- Đã review A..B theo hai chiều, phân biệt lịch sử commit với nội dung file: nhánh học tập và origin/main có diff rỗng; so với main local có 2 file, 107 dòng thêm/4 dòng xóa.
- Người học giải thích đúng local/remote-tracking sau gợi ý; chọn staging area cho bài giữ nội dung nhưng bỏ khỏi commit tiếp theo. Chưa thực hành hoàn tác; tiếp tục theo thứ tự PLAN.

### 08/11/2026 — Mở rộng L07 theo yêu cầu người học

- Người học muốn học đủ các tình huống Git thường gặp trước L08. Cập nhật PLAN với đầu ra lịch sử/so sánh nhánh, sửa sai, merge/conflict, remote, PR/review, rebase/cherry-pick/reflog.
- Chuyển L07 từ DONE sang IN_PROGRESS do tăng phạm vi, không hủy kết quả phần cơ bản. Tiếp tục cùng chat/ghi chú, chưa mở L08.
- Kiểm tra mới: working tree sạch trước sửa tài liệu, HEAD 7609bfe, upstream origin/codex/l07-git-practice. Không suy ra trạng thái mới nhất trên server; chưa fetch/push.
- Ban đầu đề xuất sửa sai trước; người học yêu cầu giữ thứ tự bảng. Đã điều chỉnh để học lịch sử/so sánh nhánh trước, sửa sai sau; chưa có bài làm mở rộng.

### 08/11/2026 — Review đạt L07

- Người học thực hành trên nhánh `codex/l07-git-practice`, viết issue tài liệu phản hồi thêm giỏ, stage riêng file L07 và tạo commit `0ae8690` (một file, 75 dòng).
- Giải thích đúng working tree/staging, nhánh không tự commit, file chưa stage không vào commit, và commit chưa push chưa được gửi lên remote. Tự review phạm vi, lý do, cách kiểm tra và xác nhận chỉ thay đổi tài liệu.
- Trợ giảng kiểm tra local và review đủ đầu ra PLAN; hướng dẫn lệnh, chỉnh issue theo yêu cầu, mức hỗ trợ và giới hạn bằng chứng ghi trong L07. Không chạy test ứng dụng hoặc kiểm tra GitHub.
- Chuyển L07 DONE; ghi chú hoàn thành và PROGRESS chưa commit. Chưa push, merge hoặc mở L08; bàn giao session chính.

### 08/11/2026 — Mở bài L07

- Nhận bàn giao sau L06; đọc hướng dẫn, PLAN, tiến độ, README session, TEMPLATE và ghi chú L06.
- Quan sát trước cập nhật: working tree sạch, nhánh `main`, commit `05e2cae`; status hiển thị upstream `origin/main`. Chưa kiểm tra remote trực tiếp hoặc fetch.
- Tạo ghi chú L07, chuyển IN_PROGRESS; chưa có bài làm Git của người học. Bước đầu là tự chạy và giải thích `git status`.
- Chỉ sửa tài liệu tiến độ; giữ nguyên L06. Các thao tác tạo nhánh, sửa bài tập, stage và commit dành cho người học thực hành từng bước.

### 08/11/2026 — Review đạt L06

- Người học hoàn thiện phác thảo sản phẩm/checkout bằng chữ, trạng thái loading/rỗng/lỗi/thành công/phiên hết hạn và contract GET chi tiết sản phẩm với 200/404.
- Giải thích được vai trò wireframe và thỏa thuận FE/BE; mức gợi ý, lỗi ban đầu và review lưu trong L06. Đủ đầu ra PLAN, chuyển DONE.
- Chỉ cập nhật tài liệu; đối chiếu CatalogController/CatalogService và types.ts, chưa chạy API hoặc test ứng dụng. Đề xuất UX chưa triển khai.
- Bàn giao session chính; L07 tiếp theo theo PLAN, chưa tự mở bài hoặc tạo chat.

### 07/11/2026 — Mở bài L06

- Nhận bàn giao từ session chính sau L05; đọc hướng dẫn, kế hoạch, tiến độ, mẫu ghi chú, L02/L04/L05 và docs/api.md.
- Working tree sạch trước cập nhật; nhánh `main`, commit `a269af1`. Tạo ghi chú L06 theo TEMPLATE, chuyển IN_PROGRESS.
- Bắt đầu bằng lựa chọn thông tin/thao tác cho trang Keychron K2; chưa có bài làm L06. Tiếp theo là phác thảo sản phẩm/checkout, trạng thái UI và contract một API.
- Chỉ cập nhật tài liệu, chưa chạy ứng dụng, SQL hoặc test; các kết quả L02/L04/L05 là bằng chứng lịch sử.

### 07/11/2026 — Review đạt L05

- Người học biểu diễn đúng bốn quan hệ 1–N cốt lõi và khóa nối orders/skus với order_items sau ví dụ và gợi ý. Các nhầm lẫn ban đầu và mức hỗ trợ lưu trong L05.
- Có output SQL Keychron K2 do người học gửi; giải thích đúng stock/reserved/available qua tình huống giữ và xuất hàng. Đủ đầu ra PLAN, chuyển DONE.
- Chỉ cập nhật tài liệu, không chạy test ứng dụng hoặc chạy lại SQL của người học. Lỗi hiển thị tiếng Việt giữ ở backlog; bàn giao session chính, chưa mở L06.

### 07/11/2026 — Mở bài L05

- Đọc ngữ cảnh, bàn giao L04, architecture và migration V1; working tree sạch, nhánh `main` tại `06bc64a`.
- Tạo ghi chú L05 theo TEMPLATE, chuyển IN_PROGRESS. Chưa có bài làm L05; bắt đầu từ dự đoán quan hệ Keychron K2 và biến thể.
- Chỉ cập nhật tài liệu; chưa truy vấn database, kiểm tra dịch vụ hoặc chạy test ứng dụng.

### 06/11/2026 — Review đạt L04

- Đã review request thành công, JSON lỗi 404, header và query theo kết quả người học gửi. Chi tiết trong ghi chú L04.

### 06/11/2026 — Mở bài L04

- Đã đối chiếu slug mẫu và đường dẫn API chi tiết. Chờ kết quả kiểm tra cổng đầu buổi của người học.

### 05/11/2026 — L03 đạt tiêu chí sau review

- Người học tự chạy lệnh kiểm tra Java/Node portable, start-local, đọc log, kiểm tra PID/Path và stop-local; kiểm tra cuối 5173/8080/55432 đều False. Hướng dẫn chẩn đoán và giới hạn bằng chứng lưu trong L03.
- Giải thích đúng host/port/database, tình huống thiếu DATABASE_URL dùng mặc định 5432 và proxy cần đổi theo cổng backend. Trợ giảng đã giải thích application.yml, quá trình đặt/kế thừa biến môi trường và chuỗi lỗi kết nối.
- Đủ đầu ra L03 theo PLAN; chỉ cập nhật tài liệu, kiểm tra diff và liên kết, không sửa code hoặc chạy test tự động. Không coi lỗi script/provider/hạ tầng đã được khắc phục.
- L01/L02 giữ DONE; bàn giao session chính chọn L04, chưa tự mở bài hoặc tạo chat mới.

### 05/11/2026 — Bắt đầu L03

- Người học yêu cầu bắt đầu; đọc ngữ cảnh, README, bàn giao L02 và script chọn công cụ portable.
- Working tree sạch trước cập nhật; nhánh `main`, commit `c872248`.
- Tạo ghi chú L03, chuyển IN_PROGRESS; chưa có kết quả thực hành của người học.
- Chỉ cập nhật tài liệu; chưa chạy công cụ môi trường, dịch vụ hay test. EPERM là triệu chứng lịch sử; giả thuyết frontend giữ file chưa được xác nhận.
- Bước tiếp theo: kiểm tra phiên bản Java/Node và đường dẫn lệnh, rồi học chạy/dừng, đọc log và cấu hình kết nối.

### 04/11/2026 — L02 đạt tiêu chí sau review

- Có 3 user stories và tiêu chí MOCK thành công, hết hàng, hủy đơn chưa thanh toán, từ chối hủy đơn đã giao, đặt mua COD thành công.
- Người học giải thích được story và acceptance criteria; tự sửa bản COD sau review thành Đặt hàng thành công / Chờ xác nhận / Chưa thanh toán. Cần tiếp tục củng cố phân biệt đặt hàng với thanh toán ở các bài sau.
- Các tiêu chí là hành vi mong muốn, chưa có kiểm chứng ứng dụng mới. Review phân tích đủ điều kiện DONE theo PLAN; mức hỗ trợ của trợ giảng được ghi trong L02.
- Chỉ cập nhật tài liệu, giữ nguyên bằng chứng L01 và backlog. Bàn giao session chính chọn bài tiếp theo; chưa mở L03.

### 03/11/2026 — Bắt đầu L02

- Đọc hướng dẫn, kế hoạch, tiến độ, mẫu ghi chú và bàn giao L01; giữ nguyên trạng thái và bằng chứng L01.
- Working tree sạch khi bắt đầu; nhánh `main`, commit `e3321e5`.
- Tạo ghi chú L02, chuyển sang IN_PROGRESS. Chưa có bài làm L02; bước đầu là tự viết user story mua hàng từ brief L01.
- Chỉ cập nhật tài liệu; không khởi động hệ thống, sửa code hay chạy test ứng dụng. Backlog giữ nguyên.

### 02/11/2026 — L01 đạt tiêu chí sau bổ sung

- Người học giải thích đúng vai trò, hai SKU Keychron K2 và tồn Brown giảm riêng khi giao một chiếc Brown.
- Brief đã có luồng mua và phạm vi; review đính chính Google/VNPAY đã có code nhưng chưa kiểm chứng provider thật.
- Kết hợp báo cáo MOCK và câu hỏi/tình huống thực tế, L01 chuyển DONE. Chỉ cập nhật tài liệu và kiểm tra diff; không có kiểm chứng triển khai mới.
- Đề xuất L02 cho session chính; không tự mở bài hoặc session tiếp theo. Backlog giữ nguyên.

### 02/11/2026 — Review bản brief L01

- Người học báo hoàn thành MOCK: đơn Chờ xác nhận, tiền Đã thanh toán; có ảnh đơn COD trước đó.
- Đã nhận brief, review và ghi các đề xuất cải thiện; giữ IN_PROGRESS vì còn nội dung cần bổ sung.
- Chưa sửa code, chưa chạy test ứng dụng; không đánh dấu lỗi môi trường đã được khắc phục.

### 01/11/2026 — Thiết lập quy trình session

- Tạo PLAN, tiến độ, hướng dẫn trợ giảng, mẫu ghi chú và phiếu L01.
- Chỉ chuẩn bị quy trình; chưa mở session bài học hoặc ghi nhận bài làm.
- Danh sách project của Codex tại thời điểm kiểm tra chưa có GearHub; cần chọn đúng thư mục để các session sau đọc được cùng tài liệu.
- Bước tiếp theo: mở session L01. Chưa tự đánh dấu bất kỳ bài nào `DONE`.

### 01/11/2026 — Bắt đầu session L01

- Đã đọc ngữ cảnh trong repository, ghi nhận nhánh `main` tại `6e827f9`; working tree sạch trước cập nhật tài liệu.
- L01 chuyển sang `IN_PROGRESS`; chưa có bằng chứng hoàn thành đầu ra học tập.
- Bước tiếp theo: người học quan sát một sản phẩm và các biến thể trên website local. Chưa kiểm chứng trạng thái dịch vụ trong buổi này.

Khi cập nhật, thêm một mục ngày/bài gồm kết quả thực tế, ghi chú, câu hỏi còn lại và bước tiếp theo. Giữ lịch sử; nếu kết quả cũ sai, thêm mục đính chính và sửa trạng thái tóm tắt.
