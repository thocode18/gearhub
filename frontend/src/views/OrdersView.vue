<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
import { api } from "../api";
import type { Order } from "../types";
import { money } from "../types";
import StatusBadge from "../components/StatusBadge.vue";
const orders = ref<Order[]>([]),
  page = ref(0),
  loading = ref(true),
  error = ref("");
async function load() {
  loading.value = true;
  try {
    orders.value = await api<Order[]>("/orders?page=" + page.value);
    error.value = "";
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    loading.value = false;
  }
}
onMounted(() => {
  void load();
  window.addEventListener("gearhub-update", load);
});
onUnmounted(() => window.removeEventListener("gearhub-update", load));
</script>
<template>
  <section class="section">
    <span class="eyebrow">YOUR ORDERS</span>
    <h1>Hành trình của những món đồ.</h1>
    <p v-if="error" class="alert error">{{ error }}</p>
    <p v-if="loading" class="muted" aria-live="polite">Đang tải…</p>
    <div v-if="!orders.length && !loading" class="empty">
      <h2>Chưa có đơn hàng.</h2>
      <RouterLink to="/" class="button">Khám phá cửa hàng</RouterLink>
    </div>
    <RouterLink
      v-for="order in orders"
      :key="order.id"
      :to="'/orders/' + order.id"
      class="order-row"
      ><div>
        <strong>#{{ order.id.slice(0, 8).toUpperCase() }}</strong>
        <p class="small muted">
          {{ new Date(order.created_at).toLocaleString("vi-VN") }}
        </p>
      </div>
      <StatusBadge :status="order.status" /><span>{{ money(order.total) }}</span
      ><span>Chi tiết ↗</span></RouterLink
    >
    <div class="pagination">
      <button
        :disabled="!page || loading"
        @click="
          page--;
          load();
        "
      >
        ← Trước</button
      ><span>Trang {{ page + 1 }}</span
      ><button
        :disabled="orders.length < 20 || loading"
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
