# Kiến trúc và quyết định

```mermaid
flowchart LR
  B[Vue 3 / Pinia] --> N[Nginx / HTTPS]
  N --> A[Spring Boot modular monolith]
  A --> P[(PostgreSQL)]
  A --> M[Mailpit hoặc SMTP]
  A --> O[Google OIDC]
  A --> V[VNPAY sandbox]
  P --> X[Outbox worker]
  X --> E[(Elasticsearch)]
  A --> E
  A -->|SSE có Bearer| B
```

## Mô hình dữ liệu

```mermaid
erDiagram
  accounts ||--o{ sessions : owns
  sessions ||--o{ refresh_tokens : rotates
  accounts ||--o{ auth_tokens : verifies
  accounts ||--o{ recovery_codes : recovers
  accounts ||--o{ oauth_accounts : links
  accounts ||--o{ addresses : saves
  accounts ||--o{ cart_items : adds
  products ||--|{ skus : contains
  skus ||--o{ cart_items : selected
  accounts ||--o{ orders : places
  orders ||--|{ order_items : snapshots
  skus ||--o{ order_items : references
  orders ||--o| payments : attempts
  orders ||--o{ notifications : produces
  accounts ||--o{ notifications : receives
  products ||--o{ outbox : projects
  accounts ||--o{ audit_log : acts
```

Schema chính xác nằm ở các migration V1–V3. `orders.address` JSONB và giá/tên SKU trong `order_items` là snapshot. `skus.stock` là số vật lý; có thể bán = `stock - reserved`. PostgreSQL constraint là lớp bảo vệ cuối cùng cho các bất biến số lượng/giá.

## Checkout và khóa

```mermaid
sequenceDiagram
  participant UI as Vue
  participant API as OrderService
  participant DB as PostgreSQL
  UI->>API: items, addressId, method, coupon + Idempotency-Key
  API->>DB: BEGIN; lock account
  API->>DB: tìm order cùng account/key
  alt key đã dùng
    API-->>UI: đơn cũ hoặc 409 khi khác payload
  else đơn mới
    API->>DB: kiểm tra địa chỉ thuộc tài khoản; lock coupon
    API->>DB: lock SKU theo thứ tự UUID; kiểm tra tồn và giá
    API->>DB: tạo đơn + snapshot + payment + reserved
    API->>DB: notification + outbox; COMMIT
    API-->>UI: đơn và tổng do server tính
  end
```

Mọi mutation kho đi qua transaction. Checkout khóa account trước để tuần tự hóa yêu cầu của cùng khách; unique `(account_id,idempotency_key)` bổ sung bảo vệ ở database. UUID SKU được khóa cùng thứ tự giữa checkout và giải phóng kho để giảm deadlock. Không gọi nhà cung cấp thanh toán trong transaction tạo đơn.

Callback và job hết hạn khóa **order trước**, rồi payment/SKU. Vì thế cùng một đơn không thể đồng thời vừa hết hạn vừa chuyển thành PAID mà bán lại lượng hàng đã giải phóng. `settle` kiểm tra hạn trực tiếp, không phụ thuộc job 30 giây đã chạy chưa.

```mermaid
stateDiagram-v2
 [*] --> PENDING_PAYMENT: online
 [*] --> PLACED: COD
 PENDING_PAYMENT --> PLACED: thanh toán hợp lệ còn hạn
 PENDING_PAYMENT --> EXPIRED: quá hạn
 PENDING_PAYMENT --> CANCELLED: hủy / thanh toán lỗi
 PLACED --> CONFIRMED
 PLACED --> CANCELLED
 CONFIRMED --> SHIPPING
 CONFIRMED --> CANCELLED
 SHIPPING --> DELIVERED
```

Trạng thái tiền riêng: PENDING/UNPAID → PAID; khi PAID nhưng đơn hủy/hết hạn → REFUND_REQUIRED → REFUNDED (mô phỏng). Không phục hồi trạng thái đơn khi IPN đến trễ.

## ADR 001 — Modular monolith

Một deployable Java, module theo nghiệp vụ, một DB transaction. Phù hợp học trọn luồng và đảm bảo tính nhất quán; chưa cần chi phí vận hành microservices. Giới hạn: worker và API chia chung tài nguyên; khi mở rộng phải tách pool/queue.

## ADR 002 — JPA + SQL tường minh

Spring Data JPA đọc chi tiết sản phẩm; DTO/map tách entity. JDBC dùng cho truy vấn tổng hợp, `FOR UPDATE`, `SKIP LOCKED`, upsert và `RETURNING`. Cùng DataSource và Spring transaction manager. Đánh đổi là nhiều SQL PostgreSQL, đổi lại dễ nhìn các ràng buộc cạnh tranh. `open-in-view=false` và Flyway quản lý schema; Hibernate chỉ validate.

## ADR 003 — Xác thực và phiên

JWT HS256 10 phút có issuer/audience/sid, key ngẫu nhiên >=32 byte. Access token chỉ ở bộ nhớ Vue. Refresh token 7 ngày cố định theo phiên, hash SHA-256 ở DB, cookie HttpOnly/Secure/SameSite=Lax; rotation và phát hiện reuse. API tra trạng thái account/session mỗi request để thu hồi có hiệu lực ngay.

Cookie endpoints `/auth/*` dùng CSRF token/header; JWT API dùng Authorization. OIDC dùng HttpSession tạm để bảo vệ state rồi đổi mã một lần sang JWT và xóa session; không dùng cookie OAuth để xác thực API. Không gộp tài khoản theo email.

TOTP secret mã hóa AES-GCM bằng key riêng. Mã thời gian chỉ chấp nhận một lần trong cửa sổ ±1 bước; mã khôi phục lưu hash, delete-on-use. Phiên trước khi bật MFA không tự đạt mức xác minh mới. Nhân viên phải hoàn tất MFA để có quyền nghiệp vụ.

## ADR 004 — Tìm kiếm và realtime

Outbox lưu cùng transaction với thay đổi sản phẩm/kho. Worker gửi document mới nhất, xóa event sau thành công; lỗi có backoff tới 300 giây. Chạy reindex bằng cách đưa toàn bộ product ID vào outbox. Index có tokenizer standard + lowercase/asciifolding và fuzziness AUTO; giá/tồn đọc lại PostgreSQL khi trả kết quả và checkout. Kết quả tìm kiếm có thể chậm hơn dữ liệu chính.

SSE dùng fetch streaming vì cần Authorization header. Kết nối có thời hạn, heartbeat, kiểm tra session, Last-Event-ID, giới hạn kết nối/tài khoản. Notifications ở DB, frontend tải lại khi nối lại. Bản mẫu dùng một instance và worker đơn; không tuyên bố đã kiểm chứng nhiều instance.

## ADR 005 — Ảnh và vận hành

Ảnh PNG/JPEG <=5MB, giới hạn 25 megapixel, tên UUID, lưu volume. Không nhận SVG/HTML tùy ý. Backup cùng database, không gắn lifecycle với image deploy. App rollback dùng image cũ; database migration phải backward compatible, không tự reverse migration.
