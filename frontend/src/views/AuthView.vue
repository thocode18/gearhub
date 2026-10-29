<script setup lang="ts">
import { ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { api, setSession } from "../api";
import { useAuth } from "../stores/auth";
import type { SessionResponse } from "../types";
const route = useRoute(),
  router = useRouter(),
  auth = useAuth();
const email = ref(""),
  password = ref(""),
  name = ref(""),
  code = ref(""),
  challenge = ref(""),
  message = ref(""),
  error = ref(""),
  busy = ref(false);
const mode = computed(() => route.path.slice(1));
const titles: Record<string, string> = {
  login: "Chào mừng trở lại.",
  register: "Bắt đầu cùng GearHub.",
  "forgot-password": "Quên mật khẩu?",
  "reset-password": "Đặt mật khẩu mới.",
  verify: "Xác minh email.",
  "oauth/callback": "Đăng nhập Google.",
};
const title = computed(() =>
  challenge.value ? "Xác thực hai bước." : titles[mode.value],
);
async function complete(result: SessionResponse) {
  if (result.mfaRequired) {
    challenge.value = result.challenge ?? "";
    return;
  }
  setSession(result);
  const next = String(route.query.next ?? "/");
  await router.push(
    next.startsWith("/") && !next.startsWith("//") ? next : "/",
  );
}
async function submit() {
  busy.value = true;
  error.value = "";
  message.value = "";
  try {
    if (challenge.value)
      await complete(
        await api<SessionResponse>("/auth/mfa/challenge", "POST", {
          challenge: challenge.value,
          code: code.value,
        }),
      );
    else if (mode.value === "login")
      await complete(await auth.login(email.value, password.value));
    else if (mode.value === "register") {
      const result = await api<{ message: string }>("/auth/register", "POST", {
        email: email.value,
        password: password.value,
        name: name.value,
      });
      message.value =
        result.message + " Mở Mailpit ở môi trường local để lấy liên kết.";
    } else if (mode.value === "forgot-password")
      message.value = (
        await api<{ message: string }>("/auth/forgot-password", "POST", {
          email: email.value,
        })
      ).message;
    else if (mode.value === "reset-password")
      message.value = (
        await api<{ message: string }>("/auth/reset-password", "POST", {
          token: route.query.token,
          password: password.value,
        })
      ).message;
    else if (mode.value === "verify")
      message.value = (
        await api<{ message: string }>("/auth/verify", "POST", {
          token: route.query.token,
        })
      ).message;
  } catch (e) {
    error.value = (e as Error).message;
  } finally {
    busy.value = false;
  }
}
watch(
  mode,
  async (value) => {
    message.value = "";
    error.value = "";
    challenge.value = "";
    password.value = "";
    if (value === "oauth/callback") {
      busy.value = true;
      try {
        const code = new URLSearchParams(route.hash.slice(1)).get("code");
        history.replaceState(null, "", route.path);
        if (!code) throw new Error("Thiếu mã đăng nhập Google.");
        await complete(
          await api<SessionResponse>("/auth/oauth/exchange", "POST", { code }),
        );
      } catch (e) {
        error.value = (e as Error).message;
      } finally {
        busy.value = false;
      }
    }
    if (route.query.error)
      error.value =
        "Không thể đăng nhập Google. Nếu email đã có tài khoản, hãy đăng nhập rồi liên kết trong trang tài khoản.";
  },
  { immediate: true },
);
</script>
<template>
  <section class="auth-layout">
    <div class="auth-intro">
      <span class="eyebrow">YOUR NEXT GREAT SETUP</span>
      <h1>Ý tưởng hay<br />bắt đầu từ<br /><em>một góc riêng.</em></h1>
      <p>
        Tài khoản của bạn kết nối mọi trải nghiệm,<br />từ khám phá đến theo dõi
        đơn hàng.
      </p>
      <div class="auth-decoration">g.</div>
    </div>
    <div class="auth-panel">
      <span class="eyebrow">GEARHUB ACCOUNT</span>
      <h2>{{ title }}</h2>
      <p class="muted">
        {{
          challenge
            ? "Nhập mã 6 số từ ứng dụng xác thực hoặc một mã khôi phục."
            : "Mỗi món đồ, một chút cảm hứng mới."
        }}
      </p>
      <p v-if="error" class="alert error" role="alert">{{ error }}</p>
      <p v-if="message" class="alert success" role="status">
        {{ message }} <RouterLink to="/login">Đăng nhập →</RouterLink>
      </p>
      <form
        v-if="mode !== 'oauth/callback' || challenge"
        class="stack"
        @submit.prevent="submit"
      >
        <template v-if="challenge"
          ><label
            >Mã xác thực<input
              v-model="code"
              autocomplete="one-time-code"
              required
              maxlength="50"
              autofocus /></label></template
        ><template v-else
          ><label v-if="mode === 'register'"
            >Họ tên<input
              v-model="name"
              autocomplete="name"
              maxlength="100"
              required /></label
          ><label v-if="['login', 'register', 'forgot-password'].includes(mode)"
            >Email<input
              v-model="email"
              type="email"
              autocomplete="email"
              required
              maxlength="254"
              placeholder="ban@example.com" /></label
          ><label v-if="['login', 'register', 'reset-password'].includes(mode)"
            >Mật khẩu<input
              v-model="password"
              type="password"
              :autocomplete="
                mode === 'login' ? 'current-password' : 'new-password'
              "
              :minlength="mode === 'login' ? 1 : 12"
              maxlength="72"
              required
            /><small v-if="mode !== 'login'" class="muted"
              >Từ 12 ký tự; tối đa 72 byte UTF-8.</small
            ></label
          >
          <p v-if="mode === 'verify'">
            Bấm xác nhận để hoàn tất xác minh địa chỉ email.
          </p></template
        ><button class="button primary wide" :disabled="busy">
          {{
            busy
              ? "Đang xử lý…"
              : challenge
                ? "Xác nhận MFA"
                : mode === "login"
                  ? "Đăng nhập →"
                  : mode === "register"
                    ? "Tạo tài khoản →"
                    : "Xác nhận →"
          }}
        </button>
      </form>
      <template v-if="mode === 'login' && !challenge"
        ><RouterLink class="text-button" to="/forgot-password"
          >Quên mật khẩu?</RouterLink
        >
        <div class="divider">hoặc</div>
        <a class="button wide" href="/oauth2/authorization/google"
          >Tiếp tục với Google</a
        >
        <p class="small muted">
          Google cần được cấu hình trong môi trường đang chạy.
        </p>
        <p>
          Chưa có tài khoản?
          <RouterLink class="text-button" to="/register">Đăng ký</RouterLink>
        </p></template
      ><RouterLink v-else to="/login" class="text-button"
        >← Quay lại đăng nhập</RouterLink
      >
    </div>
  </section>
</template>
