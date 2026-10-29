<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { api } from "../api";
import { useAuth } from "../stores/auth";
import type { Product, Page, Order } from "../types";
import { money, label } from "../types";
const auth = useAuth(),
  tab = ref("products"),
  error = ref(""),
  message = ref(""),
  busy = ref(false),
  loading = ref(false),
  page = ref(0);
const products = ref<Product[]>([]),
  orders = ref<Order[]>([]),
  selectedOrder = ref<Order | null>(null);
interface Row {
  id: string;
  email: string;
  name: string;
  role: string;
  enabled: boolean;
  mfa_enabled: boolean;
  code: string;
  kind: string;
  value: string;
  key: string;
  used: number;
  max_uses: number;
  expires_at: string;
  created_at: string;
  actor_email: string;
  action: string;
  target: string;
}
const rows = ref<Row[]>([]);
const tabs = computed(() => [
  { id: "products", name: "Sản phẩm" },
  { id: "orders", name: "Đơn hàng" },
  { id: "coupons", name: "Mã giảm giá" },
  ...(auth.user?.role === "ADMIN"
    ? [
        { id: "accounts", name: "Tài khoản" },
        { id: "settings", name: "Cấu hình" },
        { id: "audit", name: "Nhật ký" },
      ]
    : []),
]);
interface SkuForm {
  id?: string;
  code: string;
  label: string;
  price: number;
  stock: number;
  active: boolean;
}
interface ProductForm {
  id?: string;
  slug: string;
  name: string;
  description: string;
  category: string;
  brand: string;
  imageUrl: string;
  active: boolean;
  version: number;
  skus: SkuForm[];
}
const blank = (): ProductForm => ({
  slug: "",
  name: "",
  description: "",
  category: "Bàn phím",
  brand: "",
  imageUrl: "",
  active: true,
  version: 0,
  skus: [{ code: "", label: "", price: 100000, stock: 10, active: true }],
});
const product = ref<ProductForm | null>(null),
  staff = ref({ email: "", name: "", password: "", role: "STAFF" }),
  shipping = ref(30000);
const coupon = ref({
  code: "",
  kind: "PERCENT",
  value: 10,
  minimum: 0,
  maxUses: 100,
  expiresAt: "2030-12-31T23:59",
  active: true,
});
async function load() {
  loading.value = true;
  error.value = "";
  try {
    if (tab.value === "products")
      products.value = (
        await api<Page<Product>>("/staff/products?page=" + page.value)
      ).items;
    else if (tab.value === "orders")
      orders.value = await api<Order[]>("/staff/orders?page=" + page.value);
    else {
      rows.value = await api<Row[]>(
        tab.value === "coupons" ? "/staff/coupons" : "/admin/" + tab.value,
      );
      if (tab.value === "settings")
        shipping.value = Number(
          rows.value.find((row) => row.key === "shipping_fee")?.value ?? 30000,
        );
    }
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    loading.value = false;
  }
}
function switchTab(value: string) {
  tab.value = value;
  page.value = 0;
  product.value = null;
  selectedOrder.value = null;
  message.value = "";
  void load();
}
async function run(work: () => Promise<unknown>, success = "Đã lưu thay đổi.") {
  busy.value = true;
  error.value = "";
  message.value = "";
  try {
    await work();
    message.value = success;
    await load();
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function edit(item: Product) {
  await run(async () => {
    const data = await api<Product>("/staff/products/" + item.slug);
    product.value = {
      id: data.id,
      slug: data.slug,
      name: data.name,
      description: data.description,
      category: data.category,
      brand: data.brand,
      imageUrl: data.image_url ?? "",
      active: data.active,
      version: data.version,
      skus: data.skus.map((sku) => ({
        id: sku.id,
        code: sku.code,
        label: sku.label,
        price: sku.price,
        stock: sku.stock,
        active: sku.active,
      })),
    };
  }, "");
}
async function saveProduct() {
  await run(async () => {
    const value = product.value!;
    await api(
      "/staff/products" + (value.id ? "/" + value.id : ""),
      value.id ? "PUT" : "POST",
      value,
    );
    product.value = null;
  });
}
async function upload(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;
  await run(async () => {
    const data = new FormData();
    data.append("file", file);
    const result = await api<{ url: string }>("/staff/uploads", "POST", data);
    if (product.value) product.value.imageUrl = result.url;
  }, "Đã tải ảnh. Lưu sản phẩm để áp dụng.");
}
async function openOrder(id: string) {
  await run(async () => {
    selectedOrder.value = await api<Order>("/staff/orders/" + id);
  }, "");
}
async function transition(status: string) {
  const id = selectedOrder.value!.id;
  await run(async () => {
    await api("/staff/orders/" + id, "PATCH", { status });
    selectedOrder.value = await api<Order>("/staff/orders/" + id);
  });
}
const transitions = computed(() => {
  const states: Record<string, string[]> = {
    PLACED: ["CONFIRMED", "CANCELLED"],
    CONFIRMED: ["SHIPPING", "CANCELLED"],
    SHIPPING: ["DELIVERED"],
    PENDING_PAYMENT: ["CANCELLED"],
  };
  return states[selectedOrder.value?.status ?? ""] ?? [];
});
async function refund() {
  const id = selectedOrder.value!.id;
  await run(async () => {
    await api(`/staff/orders/${id}/refund`, "POST");
    selectedOrder.value = await api<Order>("/staff/orders/" + id);
  });
}
async function saveCoupon() {
  await run(() =>
    api("/staff/coupons", "POST", {
      ...coupon.value,
      expiresAt: new Date(coupon.value.expiresAt).toISOString(),
    }),
  );
}
async function createStaff() {
  await run(async () => {
    await api("/admin/accounts", "POST", staff.value);
    staff.value = { email: "", name: "", password: "", role: "STAFF" };
  });
}
async function permissions(row: Row) {
  await run(() =>
    api("/admin/accounts/" + row.id, "PATCH", {
      role: row.role,
      enabled: row.enabled,
    }),
  );
}
function onUpdate() {
  if (tab.value === "orders" && !busy.value) {
    void load();
    if (selectedOrder.value)
      void api<Order>("/staff/orders/" + selectedOrder.value.id)
        .then((value) => {
          selectedOrder.value = value;
        })
        .catch(() => undefined);
  }
}
onMounted(() => {
  void load();
  window.addEventListener("gearhub-update", onUpdate);
});
onUnmounted(() => window.removeEventListener("gearhub-update", onUpdate));
</script>
<template>
  <section class="section">
    <span class="eyebrow">GEARHUB OPERATIONS</span>
    <h1>Quản lý cửa hàng.</h1>
    <div class="category-tabs">
      <button
        v-for="item in tabs"
        :key="item.id"
        :class="{ active: tab === item.id }"
        @click="switchTab(item.id)"
      >
        {{ item.name }}
      </button>
    </div>
    <p v-if="error" class="alert error" role="alert">{{ error }}</p>
    <p v-if="message" class="alert success" role="status">{{ message }}</p>
    <p v-if="loading" class="muted" aria-live="polite">Đang tải dữ liệu…</p>
    <template v-if="tab === 'products'"
      ><div class="row between">
        <h2>Danh mục sản phẩm</h2>
        <div class="row">
          <button
            class="button"
            :disabled="busy"
            @click="
              run(
                () => api('/staff/search/reindex', 'POST'),
                'Đã xếp hàng đồng bộ tìm kiếm.',
              )
            "
          >
            Đồng bộ tìm kiếm</button
          ><button class="button primary" @click="product = blank()">
            + Thêm sản phẩm
          </button>
        </div>
      </div>
      <form v-if="product" class="card stack" @submit.prevent="saveProduct">
        <h3>{{ product.id ? "Chỉnh sửa sản phẩm" : "Sản phẩm mới" }}</h3>
        <div class="form-grid">
          <label
            >Tên<input v-model="product.name" required maxlength="200" /></label
          ><label
            >Slug<input
              v-model="product.slug"
              required
              pattern="[a-z0-9]+(-[a-z0-9]+)*"
              placeholder="ban-phim-moi" /></label
          ><label
            >Danh mục<input
              v-model="product.category"
              required
              maxlength="100"
              list="categories" /></label
          ><datalist id="categories">
            <option>Bàn phím</option>
            <option>Chuột</option>
            <option>Tai nghe</option>
            <option>Phụ kiện</option></datalist
          ><label
            >Thương hiệu<input v-model="product.brand" required maxlength="100"
          /></label>
        </div>
        <label
          >Mô tả<textarea
            v-model="product.description"
            maxlength="10000"
            rows="3"
          ></textarea></label
        ><label
          >Ảnh PNG/JPEG, tối đa 5 MB<input
            type="file"
            accept="image/png,image/jpeg"
            @change="upload" /></label
        ><img
          v-if="product.imageUrl"
          :src="product.imageUrl"
          alt="Ảnh sản phẩm"
          class="upload-preview"
        /><label class="check"
          ><input v-model="product.active" type="checkbox" />Hiển thị sản
          phẩm</label
        >
        <h3>Biến thể / SKU</h3>
        <div v-for="(sku, index) in product.skus" :key="index" class="sku-form">
          <label>SKU<input v-model="sku.code" required maxlength="80" /></label
          ><label
            >Phiên bản<input
              v-model="sku.label"
              required
              maxlength="150" /></label
          ><label
            >Giá VND<input
              v-model.number="sku.price"
              type="number"
              min="1"
              max="1000000000"
              required /></label
          ><label
            >Tồn kho vật lý<input
              v-model.number="sku.stock"
              type="number"
              min="0"
              required /></label
          ><label class="check"
            ><input v-model="sku.active" type="checkbox" />Đang bán</label
          ><button
            type="button"
            class="text-button"
            :disabled="product.skus.length === 1"
            @click="product.skus.splice(index, 1)"
          >
            Bỏ
          </button>
        </div>
        <p class="small muted">
          Tồn kho vật lý gồm cả hàng đang giữ. Không thể giảm dưới số đang giữ.
        </p>
        <button
          type="button"
          class="button"
          @click="
            product.skus.push({
              code: '',
              label: '',
              price: 100000,
              stock: 0,
              active: true,
            })
          "
        >
          + Thêm biến thể
        </button>
        <div class="row">
          <button class="button primary" :disabled="busy">Lưu sản phẩm</button
          ><button type="button" class="button" @click="product = null">
            Đóng
          </button>
        </div>
      </form>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Sản phẩm</th>
              <th>Thương hiệu</th>
              <th>Giá từ</th>
              <th>Có thể bán</th>
              <th>Trạng thái</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in products" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.brand }}</td>
              <td>{{ money(item.price) }}</td>
              <td>{{ item.available }}</td>
              <td>{{ item.active ? "Đang bán" : "Ẩn" }}</td>
              <td>
                <button class="text-button" @click="edit(item)">Sửa</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div></template
    >
    <template v-if="tab === 'orders'"
      ><h2>Xử lý đơn hàng</h2>
      <div v-if="selectedOrder" class="card stack">
        <div class="row between">
          <h3>
            #{{ selectedOrder.id.slice(0, 8) }} ·
            {{ label(selectedOrder.status) }}
          </h3>
          <button class="text-button" @click="selectedOrder = null">
            Đóng
          </button>
        </div>
        <p>
          {{ selectedOrder.address.recipient }} ·
          {{ selectedOrder.address.phone }} · {{ selectedOrder.address.line }}
        </p>
        <p v-for="item in selectedOrder.items" :key="item.sku_id">
          {{ item.quantity }} × {{ item.product_name }} — {{ item.sku_label }}
        </p>
        <strong
          >{{ money(selectedOrder.total) }} ·
          {{ label(selectedOrder.payment_status) }}</strong
        >
        <div class="row wrap">
          <button
            v-for="state in transitions"
            :key="state"
            class="button"
            :disabled="busy"
            @click="transition(state)"
          >
            {{ label(state) }}</button
          ><button
            v-if="selectedOrder.payment_status === 'REFUND_REQUIRED'"
            class="button"
            :disabled="busy"
            @click="refund"
          >
            Ghi nhận hoàn tiền mô phỏng
          </button>
        </div>
      </div>
      <p v-if="!orders.length && !loading" class="empty">Chưa có đơn hàng.</p>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Mã đơn</th>
              <th>Trạng thái</th>
              <th>Thanh toán</th>
              <th>Tổng</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in orders" :key="order.id">
              <td>{{ order.id.slice(0, 8) }}</td>
              <td>{{ label(order.status) }}</td>
              <td>{{ label(order.payment_status) }}</td>
              <td>{{ money(order.total) }}</td>
              <td>
                <button class="text-button" @click="openOrder(order.id)">
                  Xử lý
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div></template
    >
    <template v-if="tab === 'coupons'"
      ><h2>Mã giảm giá</h2>
      <form class="card stack" @submit.prevent="saveCoupon">
        <div class="form-grid">
          <label
            >Mã<input
              v-model="coupon.code"
              required
              pattern="[A-Z0-9_-]{3,40}" /></label
          ><label
            >Loại<select v-model="coupon.kind">
              <option value="PERCENT">Phần trăm</option>
              <option value="FIXED">Số tiền VND</option>
            </select></label
          ><label
            >Giá trị<input
              v-model.number="coupon.value"
              type="number"
              min="1"
              :max="coupon.kind === 'PERCENT' ? 100 : 1000000000"
              required /></label
          ><label
            >Đơn tối thiểu<input
              v-model.number="coupon.minimum"
              type="number"
              min="0"
              required /></label
          ><label
            >Tổng lượt sử dụng<input
              v-model.number="coupon.maxUses"
              type="number"
              min="1"
              required /></label
          ><label
            >Hết hạn<input
              v-model="coupon.expiresAt"
              type="datetime-local"
              required
          /></label>
        </div>
        <label class="check"
          ><input v-model="coupon.active" type="checkbox" />Cho phép sử
          dụng</label
        ><button class="button primary" :disabled="busy">
          Lưu mã (trùng mã sẽ cập nhật)
        </button>
      </form>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Mã</th>
              <th>Giá trị</th>
              <th>Đã dùng / tối đa</th>
              <th>Hết hạn</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.code">
              <td>{{ row.code }}</td>
              <td>
                {{ row.value }} {{ row.kind === "PERCENT" ? "%" : "VND" }}
              </td>
              <td>{{ row.used }} / {{ row.max_uses }}</td>
              <td>{{ row.expires_at }}</td>
            </tr>
          </tbody>
        </table>
      </div></template
    >
    <template v-if="tab === 'accounts'"
      ><h2>Tài khoản và quyền</h2>
      <form class="card stack" @submit.prevent="createStaff">
        <h3>Tạo nhân viên</h3>
        <div class="form-grid">
          <label
            >Email<input v-model="staff.email" type="email" required /></label
          ><label
            >Họ tên<input
              v-model="staff.name"
              required
              maxlength="100" /></label
          ><label
            >Mật khẩu tạm<input
              v-model="staff.password"
              type="password"
              minlength="12"
              maxlength="72"
              autocomplete="new-password"
              required /></label
          ><label
            >Vai trò<select v-model="staff.role">
              <option>STAFF</option>
              <option>ADMIN</option>
            </select></label
          >
        </div>
        <p class="small muted">
          Nhân viên phải thiết lập MFA khi đăng nhập lần đầu.
        </p>
        <button class="button primary" :disabled="busy">Tạo tài khoản</button>
      </form>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Email</th>
              <th>Vai trò</th>
              <th>Hoạt động</th>
              <th>MFA</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.email }}</td>
              <td>
                <select v-model="row.role" :disabled="row.id === auth.user?.id">
                  <option>CUSTOMER</option>
                  <option>STAFF</option>
                  <option>ADMIN</option>
                </select>
              </td>
              <td>
                <input
                  v-model="row.enabled"
                  type="checkbox"
                  aria-label="Hoạt động"
                  :disabled="row.id === auth.user?.id"
                />
              </td>
              <td>{{ row.mfa_enabled ? "Bật" : "Tắt" }}</td>
              <td>
                <button
                  class="text-button"
                  :disabled="busy || row.id === auth.user?.id"
                  @click="permissions(row)"
                >
                  Lưu & thu hồi phiên
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div></template
    >
    <form
      v-if="tab === 'settings'"
      class="card stack"
      @submit.prevent="
        run(() => api('/admin/settings', 'PUT', { shippingFee: shipping }))
      "
    >
      <h2>Cấu hình cửa hàng</h2>
      <label
        >Phí vận chuyển (VND)<input
          v-model.number="shipping"
          type="number"
          min="0"
          max="10000000"
          required /></label
      ><button class="button primary" :disabled="busy">Lưu cấu hình</button>
    </form>
    <template v-if="tab === 'audit'"
      ><h2>Nhật ký thao tác</h2>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Thời gian</th>
              <th>Người thao tác</th>
              <th>Hành động</th>
              <th>Đối tượng</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.created_at }}</td>
              <td>{{ row.actor_email }}</td>
              <td>{{ row.action }}</td>
              <td>{{ row.target }}</td>
            </tr>
          </tbody>
        </table>
      </div></template
    >
    <div v-if="['products', 'orders'].includes(tab)" class="pagination">
      <button
        :disabled="page === 0 || loading"
        @click="
          page--;
          load();
        "
      >
        ← Trước</button
      ><span>Trang {{ page + 1 }}</span
      ><button
        :disabled="
          loading ||
          (tab === 'products' ? products.length < 48 : orders.length < 30)
        "
        @click="
          page++;
          load();
        "
      >
        Sau →
      </button>
    </div>
  </section>
</template>
