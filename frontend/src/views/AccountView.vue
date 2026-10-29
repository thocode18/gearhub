<script setup lang="ts">
import { ref, onMounted } from "vue";
import { api } from "../api";
import { useAuth } from "../stores/auth";
import type { Session } from "../types";
const auth = useAuth(),
  sessions = ref<Session[]>([]),
  secret = ref(""),
  code = ref(""),
  codes = ref<string[]>([]),
  error = ref(""),
  message = ref(""),
  busy = ref(false);
async function load() {
  try {
    sessions.value = await api<Session[]>("/auth/sessions");
  } catch (e) {
    error.value = (e as Error).message;
  }
}
async function setup() {
  busy.value = true;
  error.value = "";
  try {
    secret.value = (
      await api<{ secret: string }>("/auth/mfa/setup", "POST")
    ).secret;
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function confirm() {
  busy.value = true;
  error.value = "";
  try {
    codes.value = (
      await api<{ recoveryCodes: string[] }>("/auth/mfa/confirm", "POST", {
        code: code.value,
      })
    ).recoveryCodes;
    secret.value = "";
    await auth.reload();
    message.value = "MFA đã được bật. Lưu mã khôi phục trước khi rời trang.";
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
async function revoke(id: string) {
  try {
    await api("/auth/sessions/" + id, "DELETE");
    await load();
    message.value =
      "Đã thu hồi phiên. Nếu là phiên hiện tại, hãy đăng nhập lại.";
  } catch (e) {
    error.value = (e as Error).message;
  }
}
async function link() {
  try {
    window.location.assign(
      (await api<{ url: string }>("/auth/oauth/link", "POST")).url,
    );
  } catch (e) {
    error.value = (e as Error).message;
  }
}
onMounted(load);
</script>
<template>
  <section class="section narrow">
    <span class="eyebrow">ACCOUNT & SECURITY</span>
    <h1>Xin chào, {{ auth.user?.name }}.</h1>
    <p class="muted">{{ auth.user?.email }} · {{ auth.user?.role }}</p>
    <p v-if="error" class="alert error" role="alert">{{ error }}</p>
    <p v-if="message" class="alert success">{{ message }}</p>
    <div class="card stack">
      <h2>Xác thực hai bước</h2>
      <p v-if="auth.staff && !auth.user?.mfa_enabled" class="alert">
        Tài khoản nhân viên cần bật MFA trước khi sử dụng trang quản trị.
      </p>
      <p>
        {{
          auth.user?.mfa_enabled
            ? "MFA đang bật."
            : "Thêm một lớp bảo vệ bằng mã TOTP từ ứng dụng xác thực."
        }}
      </p>
      <button
        v-if="!auth.user?.mfa_enabled && !secret"
        class="button primary"
        :disabled="busy"
        @click="setup"
      >
        Thiết lập MFA
      </button>
      <form v-if="secret" class="stack" @submit.prevent="confirm">
        <p>
          Trong Google Authenticator, Aegis hoặc ứng dụng TOTP, chọn nhập khóa
          thủ công, loại theo thời gian:
        </p>
        <code class="secret">{{ secret }}</code
        ><label
          >Mã 6 số<input
            v-model="code"
            pattern="[0-9]{6}"
            inputmode="numeric"
            autocomplete="one-time-code"
            required /></label
        ><button class="button primary" :disabled="busy">
          Xác nhận và bật MFA
        </button>
      </form>
      <div v-if="codes.length">
        <h3>Mã khôi phục dùng một lần</h3>
        <p>Lưu ở nơi riêng tư. Những mã này chỉ hiển thị lần này.</p>
        <div class="recovery-codes">
          <code v-for="item in codes" :key="item">{{ item }}</code>
        </div>
      </div>
    </div>
    <div class="card stack">
      <h2>Đăng nhập Google</h2>
      <p>
        Liên kết Google với tài khoản đang đăng nhập. Hệ thống không tự gộp tài
        khoản trùng email.
      </p>
      <button class="button" @click="link">Liên kết tài khoản Google ↗</button>
    </div>
    <div class="card">
      <h2>Các phiên đăng nhập</h2>
      <div v-for="session in sessions" :key="session.id" class="session-row">
        <div>
          <strong>{{ session.id.slice(0, 8) }}</strong>
          <p class="muted small">
            Tạo {{ new Date(session.created_at).toLocaleString("vi-VN")
            }}<br />Hết hạn
            {{ new Date(session.expires_at).toLocaleString("vi-VN") }}
          </p>
        </div>
        <span v-if="session.revoked" class="muted">Đã thu hồi</span
        ><button v-else class="text-button" @click="revoke(session.id)">
          Thu hồi
        </button>
      </div>
    </div>
  </section>
</template>
