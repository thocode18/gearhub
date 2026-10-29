<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { useRoute } from "vue-router";
import { api } from "../api";
import type { Order } from "../types";
import { money } from "../types";
import StatusBadge from "../components/StatusBadge.vue";
const route = useRoute(),
  order = ref<Order | null>(null),
  error = ref(""),
  busy = ref(false);
const id = computed(() => String(route.params.id ?? route.query.order ?? ""));
async function load() {
  try {
    order.value = await api<Order>("/orders/" + id.value);
    error.value = "";
  } catch (e) {
    error.value = (e as Error).message;
  }
}
async function action(path: string, body?: unknown) {
  busy.value = true;
  error.value = "";
  try {
    await api(path, "POST", body);
    await load();
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function pay() {
  busy.value = true;
  try {
    const result = await api<{ url: string }>(
      `/payments/${id.value}/link`,
      "POST",
    );
    window.location.assign(result.url);
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
let interval: ReturnType<typeof setInterval>;
onMounted(() => {
  void load();
  window.addEventListener("gearhub-update", load);
  interval = setInterval(() => {
    if (order.value?.status === "PENDING_PAYMENT") void load();
  }, 15000);
});
onUnmounted(() => {
  clearInterval(interval);
  window.removeEventListener("gearhub-update", load);
});
</script>
<template>
  <section class="section">
    <RouterLink to="/orders" class="muted">← Đơn hàng của bạn</RouterLink>
    <p v-if="error" class="alert error" role="alert">{{ error }}</p>
    <template v-if="order"
      ><div class="section-title">
        <div>
          <h1>Đơn #{{ order.id.slice(0, 8).toUpperCase() }}</h1>
          <p class="muted">
            {{ new Date(order.created_at).toLocaleString("vi-VN") }}
          </p>
        </div>
        <StatusBadge :status="order.status" />
      </div>
      <p v-if="route.path === '/payment-return'" class="alert">
        Kết quả dưới đây được đọc từ máy chủ. Trang chuyển hướng không tự xác
        nhận thanh toán.
      </p>
      <div class="checkout-layout">
        <div class="card">
          <h2>Sản phẩm</h2>
          <div v-for="item in order.items" :key="item.sku_id" class="cart-row">
            <div>
              <h3>{{ item.product_name }}</h3>
              <p class="small muted">
                {{ item.sku_label }} · Số lượng {{ item.quantity }}
              </p>
            </div>
            <strong>{{ money(item.unit_price * item.quantity) }}</strong>
          </div>
          <h3>Giao đến</h3>
          <p>{{ order.address.recipient }} · {{ order.address.phone }}</p>
          <p class="muted">{{ order.address.line }}</p>
          <p class="small muted">
            Thông tin và giá đã được lưu tại thời điểm đặt hàng.
          </p>
        </div>
        <div class="card stack">
          <h2>Thanh toán</h2>
          <div class="row between">
            <span>Tạm tính</span><span>{{ money(order.subtotal) }}</span>
          </div>
          <div class="row between">
            <span>Giảm giá</span><span>− {{ money(order.discount) }}</span>
          </div>
          <div class="row between">
            <span>Phí giao hàng</span><span>{{ money(order.shipping) }}</span>
          </div>
          <div class="row between total">
            <strong>Tổng cộng</strong><strong>{{ money(order.total) }}</strong>
          </div>
          <p>
            {{ order.payment_method }} ·
            <StatusBadge :status="order.payment_status" />
          </p>
          <template v-if="order.status === 'PENDING_PAYMENT'"
            ><p class="small muted">
              Giữ hàng đến
              {{ new Date(order.expires_at!).toLocaleTimeString("vi-VN") }}
            </p>
            <template v-if="order.payment_method === 'MOCK'"
              ><p class="alert">
                Cổng giả lập: chọn kết quả để thực hành xử lý callback.
              </p>
              <button
                class="button primary"
                :disabled="busy"
                @click="action(`/payments/${id}/mock`, { success: true })"
              >
                Mô phỏng thành công</button
              ><button
                class="button"
                :disabled="busy"
                @click="action(`/payments/${id}/mock`, { success: false })"
              >
                Mô phỏng thất bại
              </button></template
            ><button
              v-else
              class="button primary"
              :disabled="busy"
              @click="pay"
            >
              Đến VNPAY sandbox ↗
            </button></template
          ><button
            v-if="['PLACED', 'PENDING_PAYMENT'].includes(order.status)"
            class="button danger"
            :disabled="busy"
            @click="action(`/orders/${id}/cancel`)"
          >
            Hủy đơn hàng</button
          ><button class="text-button" @click="load">Tải lại trạng thái</button>
        </div>
      </div></template
    >
    <p v-else-if="!error" class="empty">Đang tải đơn hàng…</p>
  </section>
</template>
