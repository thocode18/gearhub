<script setup lang="ts">
import { ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { api } from "../api";
import { useAuth } from "../stores/auth";
import type { Product, CartItem } from "../types";
import { money } from "../types";
import ProductArt from "../components/ProductArt.vue";
const route = useRoute(),
  router = useRouter(),
  auth = useAuth(),
  product = ref<Product | null>(null),
  skuId = ref(""),
  quantity = ref(1),
  error = ref(""),
  message = ref(""),
  busy = ref(false);
const selected = computed(() =>
  product.value?.skus.find((sku) => sku.id === skuId.value),
);
watch(
  () => route.params.slug,
  async (slug) => {
    product.value = null;
    error.value = "";
    try {
      product.value = await api<Product>("/products/" + slug);
      skuId.value = product.value.skus[0]?.id ?? "";
    } catch (e) {
      error.value = (e as Error).message;
    }
  },
  { immediate: true },
);
async function add() {
  if (!auth.user) {
    await router.push({ path: "/login", query: { next: route.fullPath } });
    return;
  }
  if (!selected.value) return;
  busy.value = true;
  error.value = "";
  try {
    const cart = await api<CartItem[]>("/cart");
    const count =
      (cart.find((item) => item.sku_id === skuId.value)?.quantity ?? 0) +
      quantity.value;
    await api("/cart/" + skuId.value, "PUT", { quantity: count });
    message.value = "Đã thêm vào giỏ hàng.";
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
</script>
<template>
  <section class="section">
    <RouterLink to="/" class="muted">← Tất cả sản phẩm</RouterLink>
    <p v-if="error" class="alert error" role="alert">{{ error }}</p>
    <div v-if="product" class="product-detail">
      <ProductArt
        :category="product.category"
        :name="product.name"
        :image="product.image_url"
      />
      <div>
        <span class="eyebrow"
          >{{ product.brand }} / {{ product.category }}</span
        >
        <h1>{{ product.name }}</h1>
        <p class="price">{{ money(selected?.price) }}</p>
        <p class="description">{{ product.description }}</p>
        <fieldset>
          <legend>Chọn phiên bản</legend>
          <label
            v-for="sku in product.skus"
            :key="sku.id"
            class="variant"
            :class="{ selected: skuId === sku.id }"
            ><input v-model="skuId" type="radio" :value="sku.id" />{{
              sku.label
            }}
            <span class="muted">{{ money(sku.price) }}</span></label
          >
        </fieldset>
        <p class="small muted">
          {{
            selected?.available
              ? `Còn ${selected.available} sản phẩm`
              : "Tạm hết hàng"
          }}
          · SKU {{ selected?.code }}
          <span v-if="selected && selected.available > 0 && selected.available < 4">Sắp hết hàng</span>
        </p>
        <form class="row" @submit.prevent="add">
          <label
            >Số lượng
            <input
              v-model.number="quantity"
              class="quantity"
              type="number"
              min="1"
              :max="Math.min(99, selected?.available ?? 0)"
              required /></label
          ><button
            class="button primary"
            :disabled="busy || !selected?.available"
          >
            {{ busy ? "Đang thêm…" : "Thêm vào giỏ hàng" }} ↗
          </button>
        </form>
        <p v-if="message" class="alert success">
          {{ message }} <RouterLink to="/cart">Xem giỏ hàng →</RouterLink>
        </p>
        <div class="detail-note">
          Giá và tồn kho sẽ được kiểm tra lại khi bạn đặt hàng.<br />Đây là sản
          phẩm minh họa của dự án học tập.
        </div>
      </div>
    </div>
    <p v-else-if="!error" class="empty">Đang tải sản phẩm…</p>
  </section>
</template>
