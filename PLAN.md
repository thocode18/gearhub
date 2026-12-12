# GearHub — Kế hoạch học theo session

Phiên bản 2, cập nhật ngày 29/11/2026 (Asia/Bangkok).

## Mục tiêu đã thống nhất

Học quy trình phân tích, thiết kế, lập trình, kiểm thử và triển khai thông qua GearHub. Người học dùng ứng dụng mẫu để quan sát, tự giải thích, sửa code và làm bài tập. Nhịp tham khảo 8–12 giờ/tuần; tiến độ dựa vào kết quả học, không dựa vào số buổi đã mở.

Stack: Java 21/Spring Boot, PostgreSQL, Vue 3 Composition API/TypeScript, Git, testing, Jenkins, Docker, Elasticsearch, SSE, JWT/OIDC/MFA và thanh toán sandbox. Phạm vi nghiệp vụ ở [product.md](docs/product.md); thiết kế ở [architecture.md](docs/architecture.md). Lộ trình 12 chặng ban đầu vẫn là định hướng trong [learning.md](docs/learning.md).

Repository là `D:\Project\gearhub`, độc lập với `my-app`. Code mẫu đã có nhiều chức năng chạy local. Google/VNPAY thật, Jenkins/VPS và diễn tập vận hành vẫn cần hoàn tất; đối chiếu [verification.md](docs/verification.md). Trạng thái triển khai và tiến độ học là hai việc khác nhau.

## Vai trò các session và các file

| Thành phần | Vai trò |
|---|---|
| Session chính | Điều phối, thống nhất thay đổi kế hoạch, review kết quả và chọn bài tiếp theo |
| Session bài học | Một chủ đề có mã `Lxx`; dùng để học, hỏi đáp, debug, làm bài tập và tự review |
| `PLAN.md` | Mục tiêu, danh sách bài, phạm vi và điều kiện hoàn thành |
| `PROGRESS.md` | Trạng thái hiện tại, bài nên học tiếp, liên kết bằng chứng và nhật ký bàn giao |
| `docs/sessions/Lxx-<chu-de>.md` | Nội dung học, kết quả thực hành, câu hỏi, kiểm chứng và điểm tiếp tục của bài |
| `docs/sessions/README.md` | Hướng dẫn mở/tiếp tục/kết thúc session và các prompt dùng lại |
| `AGENTS.md` | Hướng dẫn cho trợ giảng trong các session của repository này |

Một bài có thể kéo dài nhiều buổi; tiếp tục trong cùng session và cùng file ghi chú. Khi chuyển bài mới, mở session mới. Khi một bài cần chia nhỏ hơn, ghi phần còn lại trong ghi chú; session chính có thể bổ sung bài với ID mới mà không đổi ID các bài đã học.

Các session dùng chung thư mục sẽ đọc cùng file đã lưu. Nếu chọn worktree/checkout khác, phải mang theo commit tài liệu mới nhất; tên project giống nhau không bảo đảm nội dung file giống nhau. Thực hành tuần tự: chỉ một session sửa code hoặc tiến độ tại một thời điểm.

## Cách học trong từng bài

1. Đọc tiến độ, mục tiêu bài và ghi chú liên quan; xác nhận đúng thư mục.
2. Thử hành vi hoặc nêu vấn đề, viết dự đoán bằng lời của mình.
3. Đọc lượng code/tài liệu cần thiết, hỏi đáp và kiểm tra dự đoán.
4. Tự làm bài tập; trợ giảng gợi ý, review và giải thích. Khi người học yêu cầu viết/sửa code, thực hiện trong phạm vi được giao.
5. Chạy kiểm tra phù hợp hoặc review sản phẩm phân tích/thiết kế.
6. Ghi kết quả, điều còn vướng và bước tiếp theo vào ghi chú rồi cập nhật `PROGRESS.md`.

Mục tiêu ban đầu là hiểu luồng nhỏ; độ sâu và bài tập có thể điều chỉnh theo nền tảng được thể hiện trong session. Không cần học hết framework trước khi thực hành. Chỉ đọc các file liên quan đến chủ đề đang học.

## Từ L16 — Từ bài toán sản phẩm đến code

Mỗi bài bắt đầu bằng một yêu cầu cụ thể của GearHub. Dùng bản mẫu để quan sát nhanh hành vi đang có và đối chiếu thiết kế. Dành phần chính của bài cho quyết định kỹ thuật và thực hành. Với bài hạ tầng, áp dụng cùng cách học cho cấu hình, script, cách kiểm chứng và phục hồi.

1. **Chốt hành vi.** Xác định ai cần tính năng, vì sao họ cần, điều kiện thành công và những gì hệ thống phải bảo đảm. Viết tiêu chí chấp nhận trước khi sửa code.
2. **Phân tích tình huống thực tế.** Chọn luồng thành công và các trường hợp có thể làm sai dữ liệu hoặc gây khó cho người dùng. Với từng ca, ghi điều kiện, phản hồi mong đợi và dữ liệu phải giữ đúng. Chọn tình huống phù hợp với bài, chẳng hạn tồn kho thay đổi, request lặp, dữ liệu cũ, thiếu quyền hoặc dịch vụ gián đoạn.
3. **Thiết kế và chọn giải pháp.** So sánh các cách xử lý có đánh đổi đáng kể. Xác định nơi chịu trách nhiệm, dữ liệu đọc/ghi, API và trạng thái UI cần thiết, rồi phác thảo điều kiện hoặc pseudocode trước khi xem lời giải đầy đủ. Với mỗi quy tắc, chỉ ra đoạn code, cấu hình hoặc ràng buộc sẽ thực thi nó.
4. **Tự triển khai một phần nhỏ chạy được.** Chia tính năng thành các bước, chọn phần vừa sức đi qua các lớp liên quan. Người học viết trước, trợ giảng gợi ý, review diff và giải thích cơ chế như validation, constraint, transaction hoặc cache khi chúng xuất hiện trong bài.
5. **Kiểm chứng và review.** Chạy test hoặc làm phép kiểm phù hợp cho hành vi mong muốn và ca lỗi quan trọng. Giải thích test phát hiện lỗi gì, điều gì sẽ xảy ra nếu bỏ phần bảo vệ và còn đánh đổi nào. Ghi quyết định, code/config đã làm, bằng chứng thật và bước tiếp tục.

Các đầu ra theo từng bài trong bảng vẫn áp dụng cùng phương pháp này. Với bài kỹ thuật, bằng chứng phải có phần thực hành do người học thực hiện, như diff code/config hoặc phép kiểm có chủ đích, kèm lý do thiết kế và kết quả kiểm chứng. Dùng phạm vi thử nghiệm nhỏ khi tính năng đầy đủ đã có trong bản mẫu hoặc cần thêm hạ tầng.

## Danh sách bài học

Thứ tự mặc định từ trên xuống; session chính có thể điều chỉnh dựa trên bằng chứng học tập và điều kiện môi trường. Đây là các chủ đề, không phải lịch cam kết mỗi bài kết thúc trong hai giờ.

| Mã | Chủ đề của session | Chặng gốc | Bài tập / bằng chứng để hoàn thành |
|---|---|---|---|
| L01 | Khám phá GearHub và mô tả sản phẩm | 1 | Demo luồng mua hàng, tự viết product brief một trang và giải thích product/SKU |
| L02 | User stories, acceptance criteria và luồng lỗi | 1 | Ít nhất 3 user stories; tiêu chí Given/When/Then cho mua hàng, hết hàng và hủy đơn |
| L03 | Môi trường Java/Vue/PostgreSQL và portable | 0 | Tự chạy/dừng ứng dụng, kiểm tra phiên bản, tìm log và giải thích cấu hình kết nối |
| L04 | HTTP, REST, JSON và Network | 0, 3 | Theo dõi API chi tiết sản phẩm; giải thích request/response và thử slug không tồn tại |
| L05 | ERD, SQL, product/SKU và tồn kho | 2 | Vẽ quan hệ cốt lõi, đọc dữ liệu SKU, giải thích `stock`, `reserved`, `available` |
| L06 | Thiết kế UI và API contract | 2 | Phác thảo trang sản phẩm/checkout, trạng thái UI; viết input/output/lỗi của một API |
| L07 | Git: quy trình cá nhân và làm việc nhóm | 3 | Phần cơ bản đã đạt; hoàn thành các tình huống Git mở rộng bên dưới trước L08 |
| L08 | Đọc Vue theo luồng chi tiết sản phẩm | 3, 5 | Giải thích route, ref/computed/watch, API client và các trạng thái giao diện |
| L09 | Đọc Java từ controller tới database | 3, 5 | Theo được Controller → Service → Repository/SQL → DTO; thử breakpoint hoặc log |
| L10 | Thay đổi đầu tiên và component test | 3, 5 | Tự thêm nhãn sắp hết hàng theo `available` 1–3; test các mốc 0, 1, 3, 4 |
| L11 | Unit test Java và cách đọc coverage | 3, 6 | Đọc PricingTest, bổ sung một tình huống có ý nghĩa; giải thích branch coverage |
| L12 | Đăng ký, xác minh email và reset mật khẩu | 4 | Demo Mailpit, thử link dùng lại/hết hạn; giải thích dữ liệu và lỗi của luồng |
| L13 | JWT, refresh rotation và thu hồi phiên | 4 | Theo dõi cookie/token, chứng minh logout/revoke/reuse; phân biệt phiên và JWT |
| L14 | Phân quyền và quyền sở hữu dữ liệu | 4 | Chứng minh khách A không đọc/sửa đơn khách B; viết hoặc mở rộng test liên quan |
| L15 | Quản trị sản phẩm, SKU, ảnh và xung đột sửa | 5 | Tạo/sửa sản phẩm nhiều SKU, thử ảnh lỗi và version cũ; review validation/UI |
| L16 | Giỏ hàng và địa chỉ của khách | 6 | Thiết kế và tự làm một cải tiến giỏ hàng qua Vue/API/DB, kiểm chứng số lượng sai hoặc tồn thay đổi, giải thích cách ràng buộc địa chỉ với tài khoản |
| L17 | Tính tiền, coupon và snapshot giá | 6 | Tự tính tổng một đơn, thử coupon không hợp lệ và giá giả mạo; có test nghiệp vụ |
| L18 | Checkout, transaction và cạnh tranh tồn kho | 6 | Đọc/giải thích test hai người mua chiếc cuối; vẽ thứ tự khóa và rollback |
| L19 | Idempotency khi đặt hàng | 6 | Gửi lại cùng key, đổi payload cùng key; giải thích tại sao chỉ một đơn được tạo |
| L20 | Vòng đời đơn, hết hạn và hoàn tiền mô phỏng | 6, 7 | Vẽ trạng thái đơn/tiền riêng; demo hủy, giải phóng kho và thanh toán trễ |
| L21 | Cổng giả lập và VNPAY sandbox | 7 | Test callback lỗi/lặp; cấu hình và nhận IPN sandbox thật, lưu bằng chứng đã che secrets |
| L22 | Elasticsearch: mapping, tìm kiếm và bộ lọc | 8 | Thử có/không dấu, gõ sai, lọc/sắp xếp; giải thích khác biệt với truy vấn PostgreSQL |
| L23 | Outbox, retry và reindex | 8 | Tắt ES, sửa sản phẩm, bật lại; chứng minh dữ liệu tìm kiếm phục hồi |
| L24 | SSE, thông báo bền vững và reconnect | 9 | Hai phiên trình duyệt thấy cập nhật; mất mạng rồi nối lại vẫn khớp dữ liệu |
| L25 | Google OIDC và liên kết tài khoản | 10 | Đăng nhập Google thật, thử email trùng, liên kết khi đã xác thực và yêu cầu MFA |
| L26 | TOTP, mã khôi phục và mức xác thực của phiên | 10 | Tự bật MFA, thử mã sai/dùng lại; chứng minh phiên cũ không vượt yêu cầu MFA |
| L27 | Dockerfile, Compose và cấu hình môi trường | 3, 7, 11 | Build/chạy container thật; giải thích network, volume, secrets và dữ liệu bền vững |
| L28 | Jenkins CI và kiểm tra chất lượng | 3, 11 | Pipeline thật chạy build/test; một test cố ý lỗi làm job đỏ rồi sửa lại xanh |
| L29 | VPS staging, Nginx và HTTPS | 7, 11 | Triển khai staging thật, smoke API/SSE qua HTTPS, kiểm tra dịch vụ nội bộ |
| L30 | GHCR, release và rollback ứng dụng | 11 | Publish image theo SHA, deploy/release và diễn tập smoke lỗi rồi rollback |
| L31 | Backup và restore dữ liệu/ảnh | 11 | Restore vào môi trường riêng; kiểm tra dữ liệu, liên kết nghiệp vụ và ảnh |
| L32 | E2E, tải nhỏ và demo tổng kết | 11 | Chạy hành trình lỗi quan trọng, đo tải có giới hạn và tự demo theo tiêu chí tốt nghiệp |

L01–L02 ưu tiên hiểu sản phẩm. Khi cần để tiếp tục bài hiện tại, có thể mở bài môi trường sớm hơn. Các bài provider/hạ tầng chỉ hoàn thành sau khi thử thật; có code/config mẫu không thay thế bằng chứng.

## Bài mở đầu theo cách mới — L16

Bài toán đề xuất: khách mở giỏ khi SKU còn 5 chiếc. Trước khi khách lưu số lượng 5, tồn có thể mua giảm còn 2. Khách cần biết chuyện gì xảy ra và phải làm gì để tiếp tục đặt hàng.

- Chốt yêu cầu: lưu số lượng mong muốn và cảnh báo, hoặc từ chối lưu nếu vượt lượng có thể mua tại lúc kiểm tra. So sánh ảnh hưởng tới trải nghiệm khi tồn thay đổi và cách UI giữ/khôi phục số lượng đã lưu. Chốt phạm vi trước khi viết code.
- Đọc bản mẫu ở `CartView.vue`, `CartController`, các bảng `cart_items`/`addresses` và nhánh checkout trong `OrderService`. Bản mẫu hiện có giới hạn số lượng 1–99 và kiểm tra SKU đang bán khi cập nhật giỏ, UI cảnh báo khi số lượng vượt tồn, còn checkout kiểm tra lại tồn trước khi giữ hàng. Dựa vào các điểm đó để phác thảo request, response, dữ liệu phải giữ đúng và trạng thái UI.
- Tự làm một thay đổi theo phương án đã chọn. Kiểm tra ca lưu số lượng hợp lệ và ca tồn giảm. Giải thích và đối chiếu nơi server kiểm tra địa chỉ được chọn thuộc tài khoản hiện tại. Khi review, giải thích vì sao checkout vẫn cần kiểm tra tồn sau một lần cập nhật giỏ thành công.

## L07 — Phạm vi mở rộng trước L08

Theo yêu cầu người học ngày 08/11/2026, tiếp tục L07 trong cùng ghi chú; giữ bằng chứng phần cơ bản đã đạt (tạo nhánh, commit nhỏ, đọc diff và tự review). Các phần dưới đây học qua dự đoán, tự chạy lệnh, đọc kết quả và giải thích:

| Phần | Nội dung | Bằng chứng hoàn thành |
|---|---|---|
| 1 | Đọc lịch sử, HEAD, so sánh nhánh | Đọc log dạng graph; chỉ ra commit chung và thay đổi riêng giữa hai nhánh |
| 2 | Sửa sai: restore, bỏ stage, amend, revert, reset | Thực hành từng tình huống trên dữ liệu tập; giải thích tác động tới working tree/staging/lịch sử, phân biệt sửa commit local và hoàn tác commit đã chia sẻ |
| 3 | Merge và conflict | Tạo hai nhánh sửa cùng đoạn, tự giải quyết conflict và kiểm tra kết quả merge |
| 4 | Remote, upstream, fetch/pull/push | Đồng bộ hai bản sao qua remote tập local; giải thích fetch khác pull, upstream và xử lý push bị từ chối do lịch sử phân kỳ |
| 5 | Pull request và review | Đọc mẫu .github, soạn mô tả PR, review diff và sửa theo một góp ý; có thể mô phỏng trong ghi chú, tạo PR GitHub thật khi được yêu cầu |
| 6 | Rebase, cherry-pick, reflog | Rebase nhánh tập, lấy một commit sang nhánh khác, tìm và khôi phục commit bằng reflog; giải thích khi nào tránh viết lại lịch sử đã chia sẻ |

Học đúng thứ tự 1–6 trong bảng theo lựa chọn của người học: lịch sử/so sánh nhánh → sửa sai → merge/conflict → remote → PR/review → rebase/cherry-pick/reflog. Các thao tác hoàn tác/viết lại lịch sử thực hành trong repository tập riêng dưới GearHub, không dùng ghi chú thật hoặc nhánh đã chia sẻ làm dữ liệu bỏ đi. Chỉ đánh dấu L07 DONE khi cả phần cơ bản và các đầu ra mở rộng được review đạt. Không yêu cầu push/publish hay PR GitHub thật để hoàn thành bài; khi người học muốn thực hành trên GitHub, xác định rõ hành động trước khi thực hiện.

## Điều kiện hoàn thành và bàn giao

Một bài được đánh dấu `DONE` khi người học giải thích được ý chính, hoàn thành đầu ra trong bảng, có kiểm tra phù hợp và ghi chú đủ để tiếp tục. Với bài phân tích, kiểm tra là review brief/user story/sơ đồ; không bắt buộc chạy test code. Với bài sửa code, ghi rõ test đã chạy, kết quả và giới hạn.

Kết thúc buổi mà còn câu hỏi hoặc bài tập thì giữ `IN_PROGRESS`. Khi người học chủ động tạm dừng bài, dùng `PAUSED` và ghi điều kiện tiếp tục. Bài đã làm nhưng cần review thì dùng `NEEDS_REVIEW`. Không suy ra đã học xong từ code mẫu hay báo cáo test cũ. Trạng thái chi tiết ở `PROGRESS.md`.

Ở session chính, đọc tiến độ và ghi chú mới nhất, review đầu ra trước khi đề xuất bài tiếp theo. Không tự chuyển sang triển khai các tính năng ngoài chủ đề chỉ vì đã đóng buổi học. Những phát hiện ngoài phạm vi được ghi vào backlog của tiến độ.

## Bài bắt đầu

Đề xuất **L01 — Khám phá GearHub và mô tả sản phẩm**. Phiếu bài đã chuẩn bị tại [L01](docs/sessions/L01-kham-pha-san-pham.md). Chưa ghi nhận kết quả học nào từ người học tại thời điểm lập kế hoạch.

## Lịch sử quyết định

- 29/11/2026 — Theo phản hồi của người học sau L15, từ L16 học theo bài toán sản phẩm, tình huống thực tế, thiết kế, tự triển khai và kiểm chứng. Mỗi bài vẫn có một session riêng.
- 08/11/2026: Theo yêu cầu người học, mở rộng L07 với sửa sai, lịch sử/so sánh nhánh, merge/conflict, remote, PR/review, rebase/cherry-pick/reflog trước L08. Giữ kết quả cơ bản đã đạt; L07 trở lại IN_PROGRESS do tăng phạm vi.
- 01/11/2026: Người học đề xuất session chính điều phối; mỗi bài một session riêng; cuối bài lưu ghi chú và cập nhật tiến độ. Chuẩn hóa các file để hỗ trợ quy trình đó.
- Các mã L01–L32 là cách chia nhỏ lộ trình hiện có; có thể điều chỉnh ở session chính khi biết rõ nền tảng và kết quả thực hành.
