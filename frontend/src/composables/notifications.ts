import { ref, watch, onUnmounted } from "vue";
import { accessToken, api, refresh } from "../api";
import { useAuth } from "../stores/auth";
import type { Notification } from "../types";
export function useNotifications() {
  const auth = useAuth(),
    items = ref<Notification[]>([]),
    unread = ref(0),
    connected = ref(false);
  let controller: AbortController | null = null,
    last = "0",
    timer: ReturnType<typeof setTimeout> | undefined;
  async function reload() {
    const result = await api<{ items: Notification[]; unread: number }>(
      "/notifications",
    );
    items.value = result.items;
    unread.value = result.unread;
  }
  async function connect(signal: AbortSignal) {
    try {
      await reload(); // Reconcile durable state on every reconnect.
      window.dispatchEvent(new Event("gearhub-update"));
      const response = await fetch("/api/v1/notifications/stream", {
        headers: {
          Authorization: `Bearer ${accessToken()}`,
          "Last-Event-ID": last,
        },
        signal,
      });
      if (response.status === 401) {
        await refresh();
        throw new Error("Reconnect with new token");
      }
      if (!response.ok || !response.body) throw new Error("SSE unavailable");
      connected.value = true;
      const reader = response.body.getReader(),
        decoder = new TextDecoder();
      let buffer = "";
      while (!signal.aborted) {
        const chunk = await reader.read();
        if (chunk.done) break;
        buffer += decoder
          .decode(chunk.value, { stream: true })
          .replace(/\r/g, "");
        let boundary: number;
        while ((boundary = buffer.indexOf("\n\n")) >= 0) {
          const event = buffer.slice(0, boundary);
          buffer = buffer.slice(boundary + 2);
          const id = event
            .split("\n")
            .find((line) => line.startsWith("id:"))
            ?.slice(3)
            .trim();
          if (id) {
            last = id;
            await reload();
            window.dispatchEvent(new Event("gearhub-update"));
          }
        }
      }
    } catch {
      /* Transient outages retry below; durable notifications are loaded again. */
    } finally {
      connected.value = false;
      if (!signal.aborted) timer = setTimeout(() => void connect(signal), 3000);
    }
  }
  function stop() {
    controller?.abort();
    clearTimeout(timer);
    connected.value = false;
  }
  watch(
    () => auth.user?.id,
    (id) => {
      stop();
      last = "0";
      items.value = [];
      unread.value = 0;
      if (id) {
        controller = new AbortController();
        void connect(controller.signal);
      }
    },
    { immediate: true },
  );
  onUnmounted(stop);
  async function read() {
    await api("/notifications/read", "POST");
    await reload();
  }
  return { items, unread, connected, read };
}
