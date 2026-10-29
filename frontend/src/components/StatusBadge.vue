<script setup lang="ts">
import { label } from "../types";
defineProps<{ status: string }>();
</script>
<template>
  <span class="badge" :class="status.toLowerCase()">{{ label(status) }}</span>
</template>
