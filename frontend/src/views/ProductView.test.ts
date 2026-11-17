import type { Product, Sku } from "../types";
import { it, vi, expect } from "vitest";
import { api } from "../api";
import { flushPromises, mount } from "@vue/test-utils";
import ProductView from "./ProductView.vue";

vi.mock("../api", () => ({ api: vi.fn() }));

vi.mock("vue-router", () => ({
  useRoute: () => ({ params: { slug: "ban-phim-test" } }),
  useRouter: () => ({ push: vi.fn() }),
}));

vi.mock("../stores/auth", () => ({
  useAuth: () => ({ user: null }),
}));

const sku3: Sku = {
  id: "sku-3",
  code: "SKU003",
  label: "SKU 3",
  price: 300,
  stock: 5,
  reserved: 2,
  active: true,
  available: 3
};

const sku4: Sku = {
  ...sku3,
  id: "sku-4",
  code: "SKU004",
  label: "SKU 4",
  reserved: 1,
  available: 4,
};

const sku0: Sku = {
  ...sku3,
  id: "sku-0",
  code: "SKU000",
  label: "SKU 0",
  reserved: 5,
  available: 0,
};

const sku1: Sku = {
  ...sku3,
  id: "sku-1",
  code: "SKU001",
  label: "SKU 1",
  reserved: 4,
  available: 1,
};

const product: Product = {
  id: "product-1",
  slug: "ban-phim-test",
  name: "Bàn phím test",
  description: "Sản phẩm dùng cho component test",
  category: "Bàn phím",
  brand: "GearHub",
  image_url: null,
  active: true,
  version: 1,
  price: 300,
  available: 8,
  skus: [sku3, sku4, sku0, sku1],
};

it("Cập nhật nhãn Sắp hết hàng khi chuyển SKU qua các mốc 3, 4, 1, 0", async () => {
  vi.mocked(api).mockResolvedValueOnce(product);

  const wrapper = mount(ProductView, {
    global: { stubs: { RouterLink: true } },
  });
  await flushPromises();

  expect(wrapper.text().includes("Sắp hết hàng")).toBe(true);

  await wrapper.get('input[type="radio"][value="sku-4"]').setValue();
  expect(wrapper.text().includes("Sắp hết hàng")).toBe(false);

  await wrapper.get('input[type="radio"][value="sku-1"]').setValue();
  expect(wrapper.text().includes("Sắp hết hàng")).toBe(true);

  await wrapper.get('input[type="radio"][value="sku-0"]').setValue();
  expect(wrapper.text().includes("Sắp hết hàng")).toBe(false);

});