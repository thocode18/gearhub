<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { api } from "../api";
import type { Page, Product } from "../types";
import { money } from "../types";
import ProductArt from "../components/ProductArt.vue";
const route = useRoute(),
  router = useRouter();
const q = ref(String(route.query.q ?? "")),
  category = ref(String(route.query.category ?? "")),
  brand = ref(""),
  sort = ref("relevance"),
  page = ref(0);
const result = ref<Page<Product>>({ items: [], total: 0, page: 0, size: 12 }),
  categories = ref<{ name: string }[]>([]),
  brands = ref<{ name: string }[]>([]);
const loading = ref(true),
  error = ref("");
let generation = 0;
async function load() {
  const current = ++generation;
  loading.value = true;
  error.value = "";
  try {
    const params = new URLSearchParams({
      q: q.value,
      category: category.value,
      brand: brand.value,
      sort: sort.value,
      page: String(page.value),
    });
    const data = await api<Page<Product>>(`/search?${params}`);
    if (current === generation) result.value = data;
    await router.replace({
      query: { q: q.value || undefined, category: category.value || undefined },
    });
  } catch (e) {
    if (current === generation) error.value = (e as Error).message;
  } finally {
    if (current === generation) loading.value = false;
  }
}
function search() {
  page.value = 0;
  void load();
}
watch([category, brand, sort], search);
onMounted(async () => {
  void load();
  try {
    const facets = await api<{
      categories: { name: string }[];
      brands: { name: string }[];
    }>("/products/facets");
    categories.value = facets.categories;
    brands.value = facets.brands;
  } catch {
    /* Search still works without facets. */
  }
});
</script>
<template>
  <section class="hero">
    <div class="hero-copy">
      <span class="eyebrow">THIẾT KẾ CHO NHỊP LÀM VIỆC CỦA BẠN</span>
      <h1>Một góc nhỏ.<br /><em>Nhiều cảm hứng.</em></h1>
      <p>
        Tìm những món đồ công nghệ khiến mỗi ngày<br class="desktop" />
        làm việc và sáng tạo trở nên thú vị hơn.
      </p>
      <a href="#collection" class="button primary"
        >Khám phá bộ sưu tập <span>↗</span></a
      >
      <div class="hero-note">01 / WORKSPACE ESSENTIALS</div>
    </div>
    <div class="hero-art">
      <div class="orbit"></div>
      <ProductArt category="Bàn phím" name="Minh họa bàn phím cơ" />
      <div class="floating-label">
        <span>ÍT CHI TIẾT. NHIỀU TRẢI NGHIỆM.</span
        ><strong>Built for your everyday.</strong>
      </div>
      <div class="art-tag">THE DESK EDIT<br />2026</div>
    </div>
  </section>
  <section class="benefits">
    <span>↗ Thiết bị cho góc làm việc</span
    ><span>◎ Biến thể phù hợp với bạn</span
    ><span>↺ Trải nghiệm mua sắm mô phỏng</span>
  </section>
  <section id="collection" class="section">
    <div class="section-title">
      <div>
        <span class="eyebrow">CHỌN ĐỒ THEO CÁCH CỦA BẠN</span>
        <h2>Những món đồ đáng có.</h2>
      </div>
      <span class="muted">{{ result.total }} sản phẩm</span>
    </div>
    <div class="filters">
      <form class="search-form" @submit.prevent="search">
        <label class="sr-only" for="search">Tìm sản phẩm</label
        ><input
          id="search"
          v-model="q"
          placeholder="Tìm bàn phím, chuột, tai nghe…"
          maxlength="200"
        /><button aria-label="Tìm kiếm">⌕</button>
      </form>
      <label
        ><span class="sr-only">Thương hiệu</span
        ><select v-model="brand">
          <option value="">Tất cả thương hiệu</option>
          <option v-for="item in brands" :key="item.name">
            {{ item.name }}
          </option>
        </select></label
      ><label
        ><span class="sr-only">Sắp xếp</span
        ><select v-model="sort">
          <option value="relevance">Phù hợp nhất</option>
          <option value="newest">Mới nhất</option>
          <option value="price-asc">Giá tăng dần</option>
          <option value="price-desc">Giá giảm dần</option>
        </select></label
      >
    </div>
    <div class="category-tabs">
      <button :class="{ active: !category }" @click="category = ''">
        Tất cả</button
      ><button
        v-for="item in categories"
        :key="item.name"
        :class="{ active: category === item.name }"
        @click="category = item.name"
      >
        {{ item.name }}
      </button>
    </div>
    <div v-if="loading" class="empty" aria-live="polite">
      Đang tìm những món đồ cho bạn…
    </div>
    <div v-else-if="error" class="alert error" role="alert">
      {{ error }} <button @click="load">Thử lại</button>
    </div>
    <div v-else-if="!result.items.length" class="empty">
      <h3>Chưa tìm thấy sản phẩm.</h3>
      <p>Thử từ khóa ngắn hơn hoặc thay đổi bộ lọc.</p>
      <button
        class="button"
        @click="
          q = '';
          category = '';
          brand = '';
          search();
        "
      >
        Xóa bộ lọc
      </button>
    </div>
    <div v-else class="product-grid">
      <RouterLink
        v-for="product in result.items"
        :key="product.id"
        :to="'/products/' + product.slug"
        class="product-card"
        ><div class="card-visual">
          <ProductArt
            :category="product.category"
            :name="product.name"
            :image="product.image_url"
          /><span v-if="!product.available" class="stock-tag">Hết hàng</span
          ><span class="card-arrow">↗</span>
        </div>
        <div class="row between">
          <span class="eyebrow">{{ product.brand }}</span
          ><span class="small muted">{{ product.category }}</span>
        </div>
        <h3>{{ product.name }}</h3>
        <p>
          {{ money(product.price) }} <span class="muted small">/ từ</span>
        </p></RouterLink
      >
    </div>
    <div class="pagination">
      <button
        :disabled="page === 0 || loading"
        @click="
          page--;
          load();
        "
      >
        ← Trước</button
      ><span>Trang {{ page + 1 }}</span
      ><button
        :disabled="(page + 1) * result.size >= result.total || loading"
        @click="
          page++;
          load();
        "
      >
        Sau →
      </button>
    </div>
    <p v-if="result.engine === 'postgresql'" class="small muted">
      Đang tìm bằng PostgreSQL. Tìm không dấu và sửa lỗi gõ có khi bật
      Elasticsearch.
    </p>
  </section>
  <section class="editorial">
    <span class="eyebrow">A LITTLE LESS. A LITTLE BETTER.</span>
    <h2>Góc làm việc của bạn,<br />theo cách của bạn.</h2>
    <p>Bắt đầu từ một món đồ nhỏ mà bạn yêu thích.</p>
  </section>
</template>
