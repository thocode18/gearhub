import { createRouter, createWebHistory } from "vue-router";
import { useAuth } from "./stores/auth";
const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: "/", component: () => import("./views/CatalogView.vue") },
    {
      path: "/products/:slug",
      component: () => import("./views/ProductView.vue"),
    },
    ...[
      "login",
      "register",
      "forgot-password",
      "reset-password",
      "verify",
      "oauth/callback",
    ].map((path) => ({
      path: `/${path}`,
      component: () => import("./views/AuthView.vue"),
    })),
    {
      path: "/cart",
      component: () => import("./views/CartView.vue"),
      meta: { auth: true },
    },
    {
      path: "/orders",
      component: () => import("./views/OrdersView.vue"),
      meta: { auth: true },
    },
    {
      path: "/orders/:id",
      component: () => import("./views/OrderView.vue"),
      meta: { auth: true },
    },
    {
      path: "/payment-return",
      component: () => import("./views/OrderView.vue"),
      meta: { auth: true },
    },
    {
      path: "/account",
      component: () => import("./views/AccountView.vue"),
      meta: { auth: true },
    },
    {
      path: "/admin",
      component: () => import("./views/AdminView.vue"),
      meta: { auth: true, staff: true },
    },
    {
      path: "/:pathMatch(.*)*",
      component: () => import("./views/NotFoundView.vue"),
    },
  ],
});
router.beforeEach(async (to) => {
  const auth = useAuth();
  await auth.init();
  if (to.meta.auth && !auth.user)
    return { path: "/login", query: { next: to.fullPath } };
  if (to.meta.staff && (!auth.staff || !auth.user?.mfa_enabled))
    return "/account";
});
export default router;
