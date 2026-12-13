import { test, expect } from "@playwright/test";
const mail = process.env.MAILPIT_URL ?? "http://127.0.0.1:8025";
test("catalog works on the viewport and search has an empty state", async ({
  page,
}, testInfo) => {
  await page.goto("/");
  await expect(
    page.getByRole("heading", { name: "Những món đồ đáng có." }),
  ).toBeVisible();
  await expect(page.locator(".product-card")).toHaveCount(6);
  await expect
    .poll(() =>
      page.evaluate(() => document.documentElement.scrollWidth <= innerWidth),
    )
    .toBe(true);
  await page.screenshot({
    path: `test-results/catalog-${testInfo.project.name}.png`,
    fullPage: true,
  });
  await page.getByLabel("Tìm sản phẩm", { exact: true }).fill("no-product-xyz");
  await page.getByRole("button", { name: "Tìm kiếm", exact: true }).click();
  await expect(
    page.getByRole("heading", { name: "Chưa tìm thấy sản phẩm." }),
  ).toBeVisible();
});
test("checkout, payment, realtime across browsers and offline recovery", async ({
  page,
  request,
  browser,
}, testInfo) => {
  const email = `e2e-${Date.now()}-${testInfo.project.name}@example.test`;
  const password = "LearningGearHub!2026";
  await page.goto("/register");
  await page.getByLabel("Họ tên", { exact: true }).fill("Người học GearHub");
  await page.getByLabel("Email", { exact: true }).fill(email);
  await page.getByLabel(/^Mật khẩu/).fill(password);
  await page.getByRole("button", { name: "Tạo tài khoản →" }).click();
  await expect(page.getByRole("status")).toContainText("Đã gửi email xác minh");
  let id = "";
  await expect
    .poll(async () => {
      const result = await (
        await request.get(
          `${mail}/api/v1/search?query=${encodeURIComponent("to:" + email)}`,
        )
      ).json();
      id = result.messages?.[0]?.ID ?? "";
      return id;
    })
    .not.toBe("");
  const message = await (
    await request.get(`${mail}/api/v1/message/${id}`)
  ).json();
  const token = String(message.Text).match(/token=([A-Za-z0-9_-]+)/)?.[1];
  expect(token).toBeTruthy();
  await page.goto("/verify?token=" + token);
  await page.getByRole("button", { name: "Xác nhận →" }).click();
  await expect(page.getByRole("status")).toContainText(
    "Email đã được xác minh",
  );
  await page.goto("/login");
  await page.getByLabel("Email", { exact: true }).fill(email);
  await page.getByLabel(/^Mật khẩu/).fill(password);
  await page.getByRole("button", { name: "Đăng nhập →" }).click();
  await expect(page).toHaveURL(/\/$/);
  await page.goto("/products/keychron-k2");
  await page.getByRole("button", { name: "Thêm vào giỏ hàng" }).click();
  await expect(page.locator(".alert.success")).toContainText("Đã thêm");
  await page.goto("/cart");
  await page.getByLabel("Người nhận", { exact: true }).fill("Người học");
  await page.getByLabel("Số điện thoại", { exact: true }).fill("0901234567");
  await page
    .getByLabel("Địa chỉ đầy đủ", { exact: true })
    .fill("123 Đường thực hành, Hà Nội");
  await page.getByRole("button", { name: "Lưu địa chỉ", exact: true }).click();
  await page.getByLabel("Mã giảm giá", { exact: true }).fill("WELCOME10");
  await page.getByLabel("Thanh toán", { exact: true }).selectOption("MOCK");
  await page.getByRole("button", { name: "Đặt hàng →" }).click();
  await expect(page).toHaveURL(/\/orders\/[a-f0-9-]+$/);
  await expect(page.locator(".total")).toContainText("1.731.000");
  const otherContext = await browser.newContext();
  try {
    // A separate login creates its own session, as another device would.
    const other = await otherContext.newPage();
    const origin = new URL(page.url()).origin;
    await other.goto(origin + "/login");
    await other.getByLabel("Email", { exact: true }).fill(email);
    await other.getByLabel(/^Mật khẩu/).fill(password);
    await other.getByRole("button", { name: "Đăng nhập →" }).click();
    await expect(other).toHaveURL(origin + "/");
    await other.goto(page.url());
    await page.getByRole("button", { name: "Thông báo", exact: true }).click();
    await expect(page.locator(".notifications")).toContainText(
      "Đang kết nối realtime",
    );
    await other
      .getByRole("button", { name: "Mô phỏng thành công", exact: true })
      .click();
    await expect(other.locator(".badge.paid")).toBeVisible();
    // No click/reload in the first browser: the durable notification arrives by SSE.
    await expect(page.locator(".notifications")).toContainText(
      "Đã nhận thanh toán",
    );
    await expect(page.locator(".badge.paid")).toHaveText("Đã thanh toán");
    await page.reload(); // Restore a fresh JS context through HttpOnly refresh.
    await expect(page.locator(".badge.paid")).toBeVisible();

    const unreadBadge = page
      .getByRole("button", { name: "Thông báo", exact: true })
      .locator(".count");

    await expect(unreadBadge).toHaveText(/^\d+$/);
    const unreadBefore = Number(await unreadBadge.textContent());
    await page.context().setOffline(true);
    await other
      .getByRole("button", { name: "Hủy đơn hàng", exact: true })
      .click();
    await expect(other.locator(".badge.cancelled")).toBeVisible();
    await page.context().setOffline(false);
    await expect(unreadBadge).toHaveText(`${unreadBefore + 1}`, {
      timeout: 15000,
    });
    // A paid order is not polled, so reconnect must reconcile the missed change.
    await expect(page.locator(".badge.cancelled")).toBeVisible({
      timeout: 15000,
    });
    await expect(page.locator(".badge.refund_required")).toBeVisible();
  } finally {
    await page.context().setOffline(false);
    await otherContext.close();
  }
});
