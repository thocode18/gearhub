<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api";
import type { CartItem, Address, Order } from "../types";
import { money } from "../types";
const router = useRouter(),
  items = ref<CartItem[]>([]),
  addresses = ref<Address[]>([]),
  addressId = ref(""),
  coupon = ref(""),
  method = ref("COD"),
  loading = ref(true),
  busy = ref(false),
  error = ref("");
const address = ref({ recipient: "", phone: "", line: "" }),
  key = ref(crypto.randomUUID()),
  payload = ref("");
const subtotal = computed(() =>
  items.value.reduce((sum, item) => sum + item.price * item.quantity, 0),
);
async function load() {
  try {
    [items.value, addresses.value] = await Promise.all([
      api<CartItem[]>("/cart"),
      api<Address[]>("/addresses"),
    ]);
    if (!addressId.value) addressId.value = addresses.value[0]?.id ?? "";
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    loading.value = false;
  }
}
async function update(item: CartItem) {
  busy.value = true;
  try {
    await api("/cart/" + item.sku_id, "PUT", { quantity: item.quantity });
    await load();
  } catch (e) {
    error.value = (e as Error).message;
    await load();
  } finally {
    busy.value = false;
  }
}
async function remove(id: string) {
  busy.value = true;
  try {
    await api("/cart/" + id, "DELETE");
    await load();
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function addAddress() {
  busy.value = true;
  error.value = "";
  try {
    const result = await api<{ id: string }>(
      "/addresses",
      "POST",
      address.value,
    );
    addressId.value = result.id;
    await load();
    address.value = { recipient: "", phone: "", line: "" };
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function checkout() {
  busy.value = true;
  error.value = "";
  const body = {
    addressId: addressId.value,
    method: method.value,
    coupon: coupon.value,
    items: items.value.map((item) => ({
      skuId: item.sku_id,
      quantity: item.quantity,
    })),
  };
  const serialized = JSON.stringify(body);
  if (payload.value && payload.value !== serialized)
    key.value = crypto.randomUUID();
  payload.value = serialized;
  // Keep the same key after an ambiguous network failure; retry cannot create another order.
  try {
    const order = await api<Order>("/orders", "POST", body, {
      "Idempotency-Key": key.value,
    });
    await router.push("/orders/" + order.id);
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
onMounted(load);
</script>
<template>
  <section class="section">
    <span class="eyebrow">YOUR EVERYDAY ESSENTIALS</span>
    <h1>Giỏ hàng của bạn.</h1>
    <p v-if="error" class="alert error" role="alert">{{ error }}</p>
    <p v-if="loading" class="empty">Đang tải giỏ hàng…</p>
    <div v-else-if="!items.length" class="empty">
      <h2>Một góc mới đang chờ bạn.</h2>
      <p>Giỏ hàng hiện chưa có sản phẩm.</p>
      <RouterLink to="/" class="button primary">Khám phá sản phẩm →</RouterLink>
    </div>
    <div v-else class="checkout-layout">
      <div>
        <div v-for="item in items" :key="item.sku_id" class="cart-row">
          <div>
            <RouterLink :to="'/products/' + item.slug"
              ><h3>{{ item.name }}</h3></RouterLink
            >
            <p class="muted small">
              {{ item.label }} · {{ money(item.price) }}
            </p>
            <p
              v-if="!item.active"
              class="error-text"
            >
              Sản phẩm không còn đủ số lượng.
            </p>
            <p
              v-else-if="item.available < item.quantity"
              class="error-text"
            >
              Hiện chỉ có thể mua {{item.available}} chiếc. Hãy giảm số lượng để tiếp tục.
            </p>
          </div>
          <label
            ><span class="sr-only">Số lượng {{ item.name }}</span
            ><input
              v-model.number="item.quantity"
              class="quantity"
              type="number"
              min="1"
              max="99"
              :disabled="busy"
              @change="update(item)" /></label
          ><strong>{{ money(item.price * item.quantity) }}</strong
          ><button
            class="text-button"
            :disabled="busy"
            @click="remove(item.sku_id)"
          >
            Xóa
          </button>
        </div>
        <h2>Địa chỉ giao hàng</h2>
        <div class="stack">
          <label v-for="item in addresses" :key="item.id" class="address-option"
            ><input v-model="addressId" type="radio" :value="item.id" /><span
              ><strong>{{ item.recipient }} · {{ item.phone }}</strong
              ><br />{{ item.line }}</span
            ></label
          >
        </div>
        <details :open="!addresses.length">
          <summary>+ Thêm địa chỉ mới</summary>
          <form class="stack card" @submit.prevent="addAddress">
            <label
              >Người nhận<input
                v-model="address.recipient"
                required
                maxlength="100" /></label
            ><label
              >Số điện thoại<input
                v-model="address.phone"
                required
                pattern="[+0-9 ()\-]{8,20}"
                maxlength="20"
                autocomplete="tel" /></label
            ><label
              >Địa chỉ đầy đủ<textarea
                v-model="address.line"
                required
                maxlength="500"
                autocomplete="street-address"
              ></textarea></label
            ><button class="button" :disabled="busy">Lưu địa chỉ</button>
          </form>
        </details>
      </div>
      <form class="checkout-summary card stack" @submit.prevent="checkout">
        <h2>Đơn hàng</h2>
        <div class="row between">
          <span>Tạm tính</span><strong>{{ money(subtotal) }}</strong>
        </div>
        <p class="muted small">
          Phí giao hàng và giảm giá được máy chủ tính lại khi tạo đơn. Bạn xem
          tổng chính xác trước khi thanh toán online.
        </p>
        <label
          >Mã giảm giá<input
            v-model="coupon"
            maxlength="40"
            placeholder="WELCOME10" /></label
        ><label
          >Thanh toán<select v-model="method" aria-label="Thanh toán">
            <option value="COD">COD mô phỏng</option>
            <option value="MOCK">Thanh toán giả lập (local)</option>
            <option value="VNPAY">VNPAY sandbox</option>
          </select></label
        >
        <p class="small muted">
          Đơn online giữ hàng trong 15 phút. Không dùng thông tin thanh toán
          thật.
        </p>
        <button
          class="button primary wide"
          :disabled="
            busy ||
            !addressId ||
            items.some((item) => !item.active || item.quantity > item.available)
          "
        >
          {{ busy ? "Đang tạo đơn…" : "Đặt hàng →" }}
        </button>
      </form>
    </div>
  </section>
</template>
