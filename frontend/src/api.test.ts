import { afterEach, describe, expect, it, vi } from "vitest";
import { api, setSession } from "./api";
describe("API session and CSRF", () => {
  afterEach(() => {
    setSession(null);
    vi.unstubAllGlobals();
  });
  it("sends in-memory access token without persisting it", async () => {
    const fetch = vi
      .fn()
      .mockResolvedValue(new Response(JSON.stringify({ items: [] })));
    vi.stubGlobal("fetch", fetch);
    setSession({ accessToken: "short-lived" });
    await api("/orders");
    expect(fetch.mock.calls[0]?.[1].headers.Authorization).toBe(
      "Bearer short-lived",
    );
    expect(localStorage.length).toBe(0);
  });
  it("obtains CSRF before mutating cookie endpoints", async () => {
    const fetch = vi
      .fn()
      .mockResolvedValueOnce(
        new Response(JSON.stringify({ token: "csrf-test" })),
      )
      .mockResolvedValueOnce(new Response("{}"));
    vi.stubGlobal("fetch", fetch);
    await api("/auth/login", "POST", {
      email: "a@example.test",
      password: "example",
    });
    expect(fetch.mock.calls[0]?.[0]).toBe("/api/v1/auth/csrf");
    expect(fetch.mock.calls[1]?.[1].headers["X-XSRF-TOKEN"]).toBe("csrf-test");
  });
  it("preserves the backend error for forms", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        new Response(
          JSON.stringify({
            code: "OUT_OF_STOCK",
            message: "Không đủ tồn kho",
          }),
          { status: 409 },
        ),
      ),
    );
    await expect(api("/orders", "POST", {})).rejects.toMatchObject({
      status: 409,
      code: "OUT_OF_STOCK",
      message: "Không đủ tồn kho",
    });
  });
});
