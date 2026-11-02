# L01 — Khám phá GearHub và mô tả sản phẩm

## Thông tin

- Trạng thái: DONE
- Ngày hoàn thành review: 02/11/2026 (Asia/Bangkok)
- Ngày chuẩn bị phiếu: 01/11/2026 (Asia/Bangkok)
- Ngày bắt đầu: 01/11/2026 (Asia/Bangkok)
- Session bài học: L01 — Khám phá GearHub và mô tả sản phẩm
- Thư mục / nhánh / commit khi bắt đầu: `D:\Project\gearhub` / `main` / `6e827f9`

Mục tiêu theo [PLAN](../../PLAN.md): trải nghiệm luồng mua hàng, tự viết product brief một trang và giải thích product/SKU. Bản brief và phần bổ sung đã được review ngày 02/11/2026, đạt tiêu chí L01.

## Đầu ra cần đạt

- [x] Tự trải nghiệm xem sản phẩm, chọn SKU và luồng mua hàng MOCK (người học báo cáo; xem kiểm chứng).
- [x] Tự mô tả người dùng, vấn đề, luồng chính và ranh giới phiên bản đầu (đã đính chính phạm vi provider trong review).
- [x] Giải thích product và SKU bằng một ví dụ đã quan sát.
- [x] Nêu ít nhất hai tình huống thất bại/câu hỏi nghiệp vụ để chuyển sang L02: dùng lại link xác minh; phản hồi sau thêm giỏ; phân biệt COD/MOCK.
- [x] Review bản mô tả, ghi điều đã sửa và cập nhật tiến độ.

## Bước thực hành

1. Mở website local; nếu chưa chạy, xem [README](../../README.md). Không mặc định dịch vụ vẫn chạy từ buổi trước.
2. Chọn một sản phẩm, đổi biến thể, quan sát giá và số lượng có thể mua.
3. Đăng ký khách, xác minh qua Mailpit, thêm vào giỏ và nhập địa chỉ.
4. Đặt một đơn MOCK, mô phỏng thành công, theo dõi trạng thái và thông báo; thử hủy nếu đơn còn cho phép.
5. Ghi những gì đã thấy và điều chưa hiểu. Đối chiếu [product brief tham khảo](../product.md) sau khi đã viết bản đầu bằng lời mình.

Gợi ý thời lượng buổi đầu: 90–120 phút, điều chỉnh theo nhu cầu hỏi đáp. Nếu gặp lỗi môi trường, ghi đúng triệu chứng và bước tái hiện; trợ giảng hướng dẫn phần cần thiết hoặc đề xuất mở L03 sớm. Không ghi là đã demo nếu chưa làm được.

## Bài làm của người học

### Bản nháp người học gửi ngày 02/11/2026 (tóm lược giữ ý)

1. GearHub giúp khách tìm và mua đồ công nghệ cho góc làm việc: bàn phím, chuột, tai nghe, phụ kiện.
2. Khách xem/tìm/lọc sản phẩm và biến thể; quản trị có quyền STAFF cộng tạo nhân viên, đổi quyền/khóa tài khoản, cấu hình, audit.
3. Xem Keychron K2 → chọn phiên bản, số lượng → thêm giỏ → xem giỏ và tổng tiền → thêm/chọn địa chỉ (có thể lưu nhiều địa chỉ) → nhập coupon, chọn thanh toán → đặt hàng → xem chi tiết tiền, giao đến, trạng thái đơn và thanh toán; có lựa chọn hủy đơn.
4. Product là mặt hàng vật lý hoặc dịch vụ; SKU là mã quản lý hàng tồn kho, định danh duy nhất do cửa hàng tạo.
5. Người học thấy chức năng phiên bản đầu phù hợp để học, mong muốn hoàn thiện dần.
6. Đề xuất thông báo sau thêm giỏ hoặc chuyển sang giỏ; cải thiện menu; phản ánh bộ lọc làm trang cuộn lên đầu; hỏi việc thấy thông tin đăng nhập trong payload có rủi ro bảo mật không.

### Phần bổ sung và kết quả review ngày 02/11/2026

- Người học mô tả đúng CUSTOMER: giỏ, địa chỉ, đặt/hủy đơn của mình, thanh toán, bảo mật tài khoản; STAFF: sản phẩm/SKU, tồn kho, coupon, giao hàng, hoàn tiền mô phỏng; ADMIN: quyền STAFF cộng quản lý nhân viên, quyền/khóa tài khoản, cấu hình, audit.
- Người học xác định Keychron K2 có `K2-BROWN` và `K2-RED`; khi giao một chiếc Brown switch chỉ tồn `K2-BROWN` giảm vì mã gắn với biến thể Brown. Review làm rõ SKU đại diện biến thể, không phải từng chiếc vật lý riêng lẻ.
- Người học chọn đăng ký, đăng nhập, đặt hàng trong phạm vi bản đầu; chọn Google/VNPAY là phần chưa làm. Trợ giảng đính chính: dự án đã có code tích hợp, nhưng provider thật chưa hoàn tất cấu hình/kiểm chứng; đây là giới hạn demo đã kiểm chứng, không khẳng định chưa có code.
- Luồng MOCK đã được người học báo cáo: Chờ xác nhận / Đã thanh toán. Review phân biệt trạng thái đơn với trạng thái tiền, giỏ với đơn đã đặt, và hủy phụ thuộc trạng thái.
- Đủ đầu ra L01 theo PLAN qua bài làm, trả lời bổ sung và review. Không suy ra đã hoàn thành các bài provider, bảo mật hoặc môi trường.

Buổi sau L02 sẽ chuyển các nhận định này thành user stories và Given/When/Then.

## Kiểm chứng và review

- Người học báo đã chạy ứng dụng, mở Mailpit, thử xác minh email lần hai và gặp lỗi mã đã dùng. Chưa kiểm tra database để xác nhận nguyên nhân mã.
- Ảnh người học gửi ngày 01/11 cho thấy đơn Keychron K2, Xám · Brown switch, COD, Chờ xác nhận / Chưa thanh toán. Không chép địa chỉ hoặc điện thoại trong ảnh vào ghi chú.
- Sau hướng dẫn tạo đơn MOCK, người học báo mô phỏng thành công và đọc đúng hai trạng thái: Chờ xác nhận / Đã thanh toán. Đây là báo cáo của người học, không phải trợ giảng chạy lại giao dịch.
- Review 02/11: mục tiêu và luồng chính đã rõ. Cần phân biệt giỏ với đơn đã đặt; hủy phụ thuộc trạng thái; bổ sung phân vai CUSTOMER/STAFF/ADMIN; giải thích một product có nhiều SKU với giá/tồn riêng; nêu ranh giới có/không có của phiên bản đầu. Bổ sung kết quả MOCK vào luồng.
- Code frontend được đọc: `stores/auth.ts` gửi email/password bằng POST; `api.ts` gửi JSON trong body. Việc DevTools hiển thị request chưa chứng minh lộ dữ liệu cho người ngoài. Chưa audit HTTPS, log hay toàn bộ bảo mật.
- Chẩn đoán môi trường trước đó: log npm báo EPERM khi unlink native binding Rolldown, nghi frontend đang giữ file; hướng dẫn stop rồi start, chưa có xác nhận kết quả sau hướng dẫn. Chạy thử start-local từ công cụ thất bại vì không mở được postgres.log (Permission denied), không phải bằng chứng tái hiện lỗi npm. `pg_ctl status` trong môi trường công cụ báo no server running; không suy rộng sang mọi tiến trình của phiên người dùng. Lệnh `pg_isready.exe` không chạy được vì không có executable tại đường dẫn đã thử.
- Chưa sửa code hoặc chạy test ứng dụng. Chỉ cập nhật tài liệu và kiểm tra diff.

## Câu hỏi còn lại

- Không còn bổ sung bắt buộc cho L01 sau phần trả lời và review trên.
- Câu hỏi bảo mật: phân biệt dữ liệu nhìn thấy trong trình duyệt với mã hóa đường truyền HTTPS; để đào sâu tại L04/L12/L29.
- Các đề xuất UI và lỗi khởi động được ghi backlog; chưa triển khai hoặc tái hiện lỗi cuộn trang.

## Điểm tiếp tục

L01 DONE. Bàn giao session chính review ghi chú và chọn L02 — User stories, acceptance criteria và luồng lỗi. L02 chưa bắt đầu; không tự mở session mới. Backlog UI, môi trường và provider vẫn chưa hoàn tất.

## Nhật ký các buổi

### 02/11/2026 — Hoàn thành review L01

- Người học bổ sung đúng phân vai, hai SKU và lý do tồn Brown giảm riêng khi giao hàng.
- Đã ghi đính chính phạm vi Google/VNPAY; chốt brief cùng bằng chứng thực hành được báo cáo, chuyển L01 sang DONE.
- Chỉ sửa ghi chú/tiến độ; kiểm tra `git diff --check`, không chạy test ứng dụng hoặc giao dịch mới.
- Bước đề xuất tiếp theo: session chính chọn L02. Các nhận xét UI và lỗi npm giữ trong backlog.

### 02/11/2026 — Nhận và review bản brief

- Ghi lại bản nháp và bằng chứng thực hành được người học báo cáo từ 01/11.
- Đã đối chiếu PLAN, product brief tham khảo và code gửi request đăng nhập.
- Đưa các đề xuất cải thiện vào backlog, chưa tự thực hiện thay đổi tính năng.
- L01 giữ IN_PROGRESS vì cần bổ sung ranh giới sản phẩm và làm rõ product/SKU, vai trò.

### 01/11/2026 — Bắt đầu L01

- Đã đọc AGENTS, PLAN, PROGRESS, hướng dẫn session, phiếu L01, TEMPLATE và README của repository.
- `git status --short`: sạch trước khi cập nhật ghi chú; `git branch --show-current` và `git rev-parse --short HEAD`: `main`, `6e827f9`.
- Bước đầu được giao: mở website local, chọn một sản phẩm, đổi biến thể và ghi lại tên, lựa chọn, giá, số lượng có thể mua.
- Chưa có bài làm hoặc kết quả thực hành từ người học; chưa kiểm tra dịch vụ đang chạy, chưa chạy test ứng dụng.
- Điểm tiếp tục: chờ quan sát của người học hoặc triệu chứng lỗi khi mở website để hướng dẫn tiếp.
