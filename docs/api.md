# API contract

OpenAPI nằm ở `backend/src/main/resources/static/openapi.json`, backend phục vụ tại `/openapi.json`. Import file vào công cụ OpenAPI/Postman để khám phá schema. API nghiệp vụ dùng `/api/v1`.

## Quy ước

- Input DTO dùng camelCase; nhiều response hiện dùng snake_case từ SQL, được định nghĩa bằng interface TypeScript ở `frontend/src/types.ts`.
- Tiền là integer VND, không float. Backend bỏ qua giá/tổng client gửi, tự đọc giá SKU và tính lại.
- Phân trang bắt đầu 0. Product mặc định 12, tối đa 48; đơn khách 20; đơn staff 30. Accounts/audit là 200 bản mới nhất ở bản mẫu.
- Product/search: `q`, `category`, `brand`, `sort=price-asc|price-desc|newest|relevance`, `page`, `size`.
- Lỗi nghiệp vụ `{code,message}`. 400 dữ liệu/quy tắc; 401 phiên; 403 quyền/CSRF/MFA; 404 thiếu dữ liệu/không sở hữu; 409 xung đột; 429 rate limit. Lỗi bất ngờ có `traceId` đối chiếu log.
- Địa chỉ và đơn của người khác được trả 404. Không dựa vào tính khó đoán của UUID để phân quyền.

## Đăng nhập qua cookie + JWT

1. `GET /auth/csrf`, giữ cookie và đọc `token`.
2. `POST /auth/login` với JSON email/password và `X-XSRF-TOKEN`.
3. Nếu `mfaRequired=true`, `POST /auth/mfa/challenge` với challenge/code. Cùng bước này được áp dụng sau Google OIDC exchange.
4. Giữ `accessToken` trong bộ nhớ; gọi API với `Authorization: Bearer ...`.
5. `POST /auth/refresh` có cookie và CSRF để xoay refresh. Không gửi refresh trong JSON/URL.
6. `POST /auth/logout` dùng Bearer + CSRF, thu hồi phiên và xóa cookie.

Các thao tác ghi `/auth/*` đều yêu cầu CSRF. Cookie Secure phải bật trên HTTPS; local HTTP dùng false. Google dùng `/oauth2/authorization/google`, callback `/login/oauth2/code/google`; ứng dụng nhận mã một lần ở fragment rồi đổi qua `/auth/oauth/exchange`.

## Checkout

```http
POST /api/v1/orders
Authorization: Bearer <access-token>
Idempotency-Key: 93696b96-9967-453b-b68a-c100ccff96c3
Content-Type: application/json

{
  "addressId": "uuid-cua-dia-chi-thuoc-khach",
  "method": "MOCK",
  "coupon": "WELCOME10",
  "items": [{"skuId": "20000000-0000-0000-0000-000000000001", "quantity": 1}]
}
```

Response là đơn có `id`, `status`, `payment_status`, snapshot `items/address`, `subtotal/discount/shipping/total`. Tái gửi cùng key/nội dung trả cùng đơn. Nếu request timeout không biết đã tạo hay chưa, giữ key cũ. Không tạo key mới cho cùng một lần xác nhận.

`POST /payments/{orderId}/link` tạo URL VNPAY đã ký. `GET /payments/vnpay/ipn` xác minh chữ ký, merchant, số tiền và trạng thái trước khi cập nhật. Return URL chỉ đọc `GET /orders/{id}`. Không tin `vnp_ResponseCode` trên URL trình duyệt.

## SSE

`GET /notifications/stream` với Bearer và tùy chọn `Last-Event-ID`. Event tên `notification`, `id` là notification ID, `data` gồm message/order_id/created_at. Có comment heartbeat; kết nối khoảng 55 giây rồi nối lại. Fetch streaming được chọn vì native EventSource không nhận Authorization header tùy ý.

Client luôn tải lại `GET /notifications` và trạng thái đơn sau reconnect. Không coi event là nguồn sự thật duy nhất. Nginx tắt proxy buffering và timeout lớn hơn thời gian kết nối.
