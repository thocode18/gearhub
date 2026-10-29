# GearHub — product brief

GearHub giúp khách tìm và mua đồ công nghệ cho góc làm việc: bàn phím, chuột, tai nghe, phụ kiện. Mục tiêu học tập là đi từ yêu cầu đến thiết kế, triển khai, kiểm thử và vận hành một hệ thống có transaction, phân quyền và tích hợp ngoài.

Một cửa hàng, một kho, tiếng Việt, tiền VND nguyên. Khách đăng nhập mới đặt hàng. Mỗi SKU có giá/tồn riêng. Nhân viên cập nhật giao hàng thủ công. Đơn dùng tối đa một coupon. Phí giao hàng lấy từ cấu hình lúc checkout. Không có marketplace, chat, đánh giá, giao vận thật hay microservices trong bản mẫu.

## Vai trò

| Vai trò | Quyền |
|---|---|
| Khách vãng lai | Xem/tìm/lọc sản phẩm và biến thể |
| CUSTOMER | Giỏ, địa chỉ, đặt/hủy đơn của mình, thanh toán, bảo mật tài khoản |
| STAFF | Sản phẩm/SKU, tồn kho, coupon, xử lý giao hàng, hoàn tiền mô phỏng |
| ADMIN | Quyền STAFF + tạo nhân viên, đổi quyền/khóa tài khoản, cấu hình, audit |

Nhân viên chưa bật MFA chỉ được vào phần thiết lập tài khoản. Quyền được kiểm tra tại server, không phụ thuộc nút ẩn/hiện trên giao diện.

## Acceptance criteria cốt lõi

| Tình huống | Kết quả |
|---|---|
| Đăng ký email/mật khẩu hợp lệ | Tạo khách chưa xác minh, gửi link dùng một lần; chưa thể đăng nhập |
| Email trùng, mật khẩu yếu, link cũ | Báo lỗi; không tạo phiên |
| Đăng nhập đúng | Có JWT ngắn hạn; cookie refresh HttpOnly; MFA nếu đã bật |
| Dùng lại refresh cũ | Thu hồi cả phiên; token mới cùng phiên cũng vô hiệu |
| Google trùng email có sẵn | Không tự gộp; đăng nhập tài khoản cũ để liên kết |
| Mã TOTP/khôi phục đã dùng | Từ chối lần dùng tiếp theo |
| Khách đổi ID đơn sang người khác | 404; không lộ dữ liệu và không sửa được đơn |
| Nhân viên sửa sản phẩm phiên bản cũ | 409, yêu cầu tải lại; tránh ghi đè thay đổi người khác |
| Ảnh không phải PNG/JPEG hoặc quá lớn | Từ chối; tên file do server tạo |
| Giá bị sửa trong request | Giá từ database quyết định tổng; lưu snapshot đơn |
| SKU hết hàng / không còn bán | 409; không tạo đơn và không thay đổi kho |
| Hai khách mua SKU còn một | Một người thành công; người còn lại nhận lỗi tồn kho |
| Gửi checkout cùng key/cùng nội dung | Trả cùng đơn; khác nội dung cùng key bị 409 |
| Coupon hết hạn / hết lượt / chưa đủ tối thiểu | Báo lỗi, không dùng coupon |
| Thanh toán online quá 15 phút | Đóng đơn, giải phóng giữ hàng đúng một lần |
| Callback sai chữ ký hoặc số tiền | Không ghi nhận đã thanh toán |
| Callback thành công lặp | Không ghi nhận tiền hoặc tồn lần hai |
| Thành công sau hủy/hết hạn | REFUND_REQUIRED, không mở lại đơn |
| Đơn đã giao | Trừ tồn vật lý, giải phóng giữ; không được hủy |
| Elasticsearch lỗi | Dữ liệu PostgreSQL vẫn ghi; tìm bằng PostgreSQL; outbox thử lại |
| SSE ngắt | Nối lại, gửi Last-Event-ID và tải danh sách bền vững |

## Quy tắc bổ sung của bản mẫu

- Coupon tính lượt tại lúc tạo đơn, không trả lượt khi hủy (đơn giản hóa chống lạm dụng).
- Một đơn online có một payment attempt; thất bại thì hủy, khách tạo đơn mới.
- SKU bỏ khỏi form được ẩn, không xóa lịch sử đơn. Tồn vật lý không được thấp hơn lượng đang giữ.
- Danh mục/thương hiệu hiện là tên trên sản phẩm; chưa có cây danh mục độc lập.
- Tài khoản customer có thể đặt như khách hàng ngay cả khi mang vai trò STAFF/ADMIN và đã MFA.
- Hoàn tiền do nhân viên ghi nhận mô phỏng; không gọi API refund thật.

## Definition of done

Mỗi thay đổi có issue/user story, tiêu chí vào/ra và tình huống lỗi; code + test phù hợp; demo loading/rỗng/lỗi/thành công/thiếu quyền; PR được tự review; tài liệu và quyết định thiết kế cập nhật. Chỉ đánh dấu triển khai/restore thành công sau khi chạy và lưu bằng chứng.
