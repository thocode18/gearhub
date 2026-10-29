import { computed, ref } from "vue";
import { defineStore } from "pinia";
import { api, onSession, refresh, setSession } from "../api";
import type { User, SessionResponse } from "../types";
export const useAuth = defineStore("auth", () => {
  const user = ref<User | null>(null);
  const initialized = ref(false);
  onSession((session) => {
    user.value = session?.user ?? null;
  });
  const staff = computed(
    () => user.value?.role === "STAFF" || user.value?.role === "ADMIN",
  );
  async function init() {
    if (initialized.value) return;
    try {
      await refresh();
    } catch {
      /* Guest sessions are normal. */
    } finally {
      initialized.value = true;
    }
  }
  async function login(email: string, password: string) {
    const result = await api<SessionResponse>("/auth/login", "POST", {
      email,
      password,
    });
    if (result.accessToken) setSession(result);
    return result;
  }
  async function logout() {
    try {
      await api("/auth/logout", "POST");
    } finally {
      setSession(null);
    }
  }
  async function reload() {
    user.value = await api<User>("/auth/me");
  }
  return { user, staff, initialized, init, login, logout, reload };
});
