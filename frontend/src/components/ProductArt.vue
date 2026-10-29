<script setup lang="ts">
defineProps<{ category: string; name: string; image?: string | null }>();
</script>
<template>
  <div class="product-art" :data-category="category">
    <img v-if="image" :src="image" :alt="name" loading="lazy" />
    <svg
      v-else-if="category === 'Bàn phím'"
      viewBox="0 0 320 220"
      role="img"
      :aria-label="name"
    >
      <g transform="translate(35 65) rotate(-7 120 50)">
        <rect width="250" height="112" rx="12" fill="#303c39" />
        <rect x="7" y="7" width="236" height="96" rx="7" fill="#d7ddd3" />
        <g v-for="row in 4" :key="row">
          <rect
            v-for="col in 12"
            :key="col"
            :x="13 + (col - 1) * 19"
            :y="13 + (row - 1) * 18"
            width="15"
            height="14"
            rx="3"
            :fill="col === 1 ? '#d38e63' : '#f5f4ec'"
          />
        </g>
        <rect x="62" y="86" width="118" height="13" rx="3" fill="#f5f4ec" />
      </g>
    </svg>
    <svg
      v-else-if="category === 'Chuột'"
      viewBox="0 0 320 220"
      role="img"
      :aria-label="name"
    >
      <g transform="rotate(-18 160 110)">
        <path
          d="M110 160 Q92 94 119 53 Q135 33 170 40 Q213 45 214 100 L208 153 Q195 187 152 182 Q123 182 110 160"
          fill="#3f4c47"
        />
        <path d="M158 43 L156 112" stroke="#9ba89d" stroke-width="2" />
        <rect x="149" y="63" width="13" height="34" rx="6" fill="#bdc9bc" />
        <path d="M107 125 L128 104 L126 163" fill="#62756a" />
      </g>
    </svg>
    <svg
      v-else-if="category === 'Tai nghe'"
      viewBox="0 0 320 220"
      role="img"
      :aria-label="name"
    >
      <path
        d="M99 129 V103 C99 25 220 25 220 103 V129"
        fill="none"
        stroke="#424d48"
        stroke-width="20"
      />
      <rect
        x="78"
        y="103"
        width="45"
        height="77"
        rx="20"
        fill="#697a6c"
        transform="rotate(-9 100 140)"
      />
      <rect
        x="197"
        y="103"
        width="45"
        height="77"
        rx="20"
        fill="#697a6c"
        transform="rotate(9 220 140)"
      />
    </svg>
    <svg v-else viewBox="0 0 320 220" role="img" :aria-label="name">
      <g transform="translate(62 55) rotate(-12 100 55)">
        <rect width="200" height="114" rx="18" fill="#8b9e85" />
        <rect
          x="12"
          y="12"
          width="176"
          height="90"
          rx="10"
          fill="none"
          stroke="#c5d1bb"
          stroke-dasharray="3 4"
        />
        <text
          x="100"
          y="64"
          text-anchor="middle"
          fill="#e5ebdf"
          font-size="18"
          font-family="sans-serif"
        >
          gearhub.
        </text>
      </g>
    </svg>
  </div>
</template>
