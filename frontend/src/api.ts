import type { SessionResponse } from "./types";
let token = "";
let listener: (session: SessionResponse | null) => void = () => undefined;
let refreshing: Promise<SessionResponse> | null = null;
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
    public code = "",
  ) {
    super(message);
  }
}
export function onSession(fn: typeof listener) {
  listener = fn;
}
export function accessToken() {
  return token;
}
export function setSession(session: SessionResponse | null) {
  token = session?.accessToken ?? "";
  listener(session);
}
async function csrf() {
  const response = await fetch("/api/v1/auth/csrf", {
    credentials: "same-origin",
  });
  if (!response.ok)
    throw new ApiError(response.status, "Không lấy được mã bảo vệ phiên.");
  return ((await response.json()) as { token: string }).token;
}
async function decode<T>(response: Response): Promise<T> {
  const text = await response.text();
  let data: unknown;
  try {
    data = text ? JSON.parse(text) : undefined;
  } catch {
    throw new ApiError(response.status, "Máy chủ trả về dữ liệu không hợp lệ.");
  }
  if (!response.ok) {
    const error = data as { message?: string; code?: string } | undefined;
    throw new ApiError(
      response.status,
      error?.message ??
        (response.status === 403
          ? "Bạn chưa có quyền thực hiện thao tác này. Nhân viên cần bật MFA."
          : "Không thể xử lý yêu cầu."),
      error?.code,
    );
  }
  return data as T;
}
export function refresh(): Promise<SessionResponse> {
  if (!refreshing) {
    const run = async () => {
      const response = await fetch("/api/v1/auth/refresh", {
        method: "POST",
        credentials: "same-origin",
        headers: { "X-XSRF-TOKEN": await csrf() },
      });
      const session = await decode<SessionResponse>(response);
      setSession(session);
      return session;
    };
    // Serialize refreshes across tabs sharing the same rotating cookie.
    refreshing = Promise.resolve(
      navigator.locks ? navigator.locks.request("gearhub-refresh", run) : run(),
    )
      .then((result) => result)
      .catch((error) => {
        setSession(null);
        throw error;
      })
      .finally(() => {
        refreshing = null;
      });
  }
  return refreshing;
}
export async function api<T>(
  path: string,
  method = "GET",
  body?: unknown,
  extraHeaders: Record<string, string> = {},
  retry = true,
): Promise<T> {
  const headers: Record<string, string> = { ...extraHeaders };
  const publicAuth = [
    "/auth/login",
    "/auth/register",
    "/auth/verify",
    "/auth/forgot-password",
    "/auth/reset-password",
    "/auth/refresh",
    "/auth/mfa/challenge",
    "/auth/oauth/exchange",
  ];
  if (token && !publicAuth.includes(path))
    headers.Authorization = `Bearer ${token}`;
  if (body !== undefined && !(body instanceof FormData))
    headers["Content-Type"] = "application/json";
  if (method !== "GET" && path.startsWith("/auth/"))
    headers["X-XSRF-TOKEN"] = await csrf();
  const response = await fetch(`/api/v1${path}`, {
    method,
    credentials: "same-origin",
    headers,
    body:
      body === undefined
        ? undefined
        : body instanceof FormData
          ? body
          : JSON.stringify(body),
  });
  if (response.status === 401 && retry && !publicAuth.includes(path)) {
    await refresh();
    return api<T>(path, method, body, extraHeaders, false);
  }
  return decode<T>(response);
}
