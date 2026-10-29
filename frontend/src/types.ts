export interface User {
  id: string;
  email: string;
  name: string;
  role: "CUSTOMER" | "STAFF" | "ADMIN";
  mfa_enabled: boolean;
  verified: boolean;
}
export interface SessionResponse {
  user?: User;
  accessToken?: string;
  mfaRequired?: boolean;
  challenge?: string;
}
export interface Sku {
  id: string;
  code: string;
  label: string;
  price: number;
  stock: number;
  reserved: number;
  active: boolean;
  available: number;
}
export interface Product {
  id: string;
  slug: string;
  name: string;
  description: string;
  category: string;
  brand: string;
  image_url: string | null;
  active: boolean;
  version: number;
  price: number;
  available: number;
  skus: Sku[];
}
export interface Page<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  engine?: string;
}
export interface CartItem {
  sku_id: string;
  quantity: number;
  label: string;
  price: number;
  available: number;
  name: string;
  slug: string;
  image_url: string | null;
  active: boolean;
}
export interface Address {
  id: string;
  recipient: string;
  phone: string;
  line: string;
}
export interface OrderItem {
  sku_id: string;
  product_name: string;
  sku_label: string;
  unit_price: number;
  quantity: number;
}
export interface Order {
  id: string;
  status: string;
  payment_status: string;
  payment_method: string;
  subtotal: number;
  discount: number;
  shipping: number;
  total: number;
  address: Address;
  created_at: string;
  expires_at: string | null;
  items: OrderItem[];
  payment: {
    id: string;
    provider: string;
    status: string;
    amount: number;
  } | null;
}
export interface Notification {
  id: number;
  message: string;
  order_id: string | null;
  read_at: string | null;
  created_at: string;
}
export interface Session {
  id: string;
  created_at: string;
  expires_at: string;
  revoked: boolean;
}
export const money = (value: number | null | undefined) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0,
  }).format(value ?? 0);
const labels: Record<string, string> = {
  PLACED: "Chờ xác nhận",
  PENDING_PAYMENT: "Chờ thanh toán",
  CONFIRMED: "Đã xác nhận",
  SHIPPING: "Đang giao",
  DELIVERED: "Đã giao",
  CANCELLED: "Đã hủy",
  EXPIRED: "Đã hết hạn",
  PAID: "Đã thanh toán",
  UNPAID: "Chưa thanh toán",
  PENDING: "Đang xử lý",
  FAILED: "Thất bại",
  REFUND_REQUIRED: "Chờ hoàn tiền",
  REFUNDED: "Đã hoàn tiền mô phỏng",
};
export const label = (value: string) => labels[value] ?? value;
