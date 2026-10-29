import { mount } from "@vue/test-utils";
import { describe, expect, it } from "vitest";
import StatusBadge from "./StatusBadge.vue";
describe("Order status", () => {
  it("identifies a late-payment refund", () => {
    const badge = mount(StatusBadge, { props: { status: "REFUND_REQUIRED" } });
    expect(badge.text()).toBe("Chờ hoàn tiền");
    expect(badge.classes()).toContain("refund_required");
  });
});
