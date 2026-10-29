<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useAuth } from "./stores/auth";
import { useNotifications } from "./composables/notifications";
const auth = useAuth(),
  router = useRouter(),
  showNotifications = ref(false);
const { items, unread, connected, read } = useNotifications();
async function logout() {
  await auth.logout();
  await router.push("/");
}
</script>
<template>
  <div class="announcement">
    Không gian tốt hơn. Ý tưởng lớn hơn. <span>GearHub · Dự án học tập</span>
  </div>
  <header class="site-header">
    <RouterLink to="/" class="logo">gearhub<span>®</span></RouterLink>
    <nav aria-label="Điều hướng chính">
      <RouterLink to="/">Khám phá</RouterLink
      ><RouterLink v-if="auth.user" to="/orders">Đơn hàng</RouterLink
      ><RouterLink v-if="auth.staff" to="/admin">Quản trị</RouterLink>
    </nav>
    <div class="header-actions">
      <button
        v-if="auth.user"
        class="icon-button"
        aria-label="Thông báo"
        @click="showNotifications = !showNotifications"
      >
        ♧ <span v-if="unread" class="count">{{ unread }}</span></button
      ><RouterLink v-if="auth.user" to="/account" class="account-link">{{
        auth.user.name.split(" ").at(-1)
      }}</RouterLink
      ><RouterLink v-else to="/login">Đăng nhập</RouterLink
      ><RouterLink class="cart-link" to="/cart"
        >Giỏ hàng <span>↗</span></RouterLink
      >
    </div>
  </header>
  <aside
    v-if="showNotifications && auth.user"
    class="notifications"
    aria-label="Thông báo"
  >
    <div class="row between">
      <strong>Thông báo</strong
      ><button class="text-button" @click="showNotifications = false">
        Đóng
      </button>
    </div>
    <p class="muted small">
      {{ connected ? "● Đang kết nối realtime" : "Đang kết nối lại…" }}
    </p>
    <button class="text-button" @click="read">Đánh dấu đã đọc</button>
    <p v-if="!items.length" class="muted">Chưa có thông báo.</p>
    <RouterLink
      v-for="item in items"
      :key="item.id"
      :to="
        item.order_id
          ? auth.staff
            ? '/admin'
            : '/orders/' + item.order_id
          : '/account'
      "
      class="notification"
      @click="showNotifications = false"
      ><span v-if="!item.read_at">● </span>{{ item.message
      }}<small>{{
        new Date(item.created_at).toLocaleString("vi-VN")
      }}</small></RouterLink
    >
  </aside>
  <main id="main"><RouterView /></main>
  <footer>
    <div>
      <RouterLink class="logo" to="/">gearhub<span>®</span></RouterLink>
      <p>Đồ công nghệ cho những điều bạn yêu.</p>
    </div>
    <div>
      <p>Java · PostgreSQL · Vue 3</p>
      <p class="small muted">
        Ứng dụng mẫu. Giá minh họa, không giao dịch tiền thật.
      </p>
      <button v-if="auth.user" class="text-button" @click="logout">
        Đăng xuất
      </button>
    </div>
  </footer>
</template>
