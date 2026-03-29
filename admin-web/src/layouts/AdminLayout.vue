<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { featureRoutes } from '@/router';

const route = useRoute();
const router = useRouter();

const activeMenu = computed(() => {
  const currentPath = route.path.replace(/^\//, '');
  const matched = featureRoutes.find((item) => currentPath === item.path || currentPath.startsWith(`${item.path}/`));
  return matched ? `/${matched.path}` : '/overview';
});

const pageTitle = computed(() => String(route.meta.title ?? '管理后台'));
const pageDescription = computed(() => String(route.meta.description ?? '按统一基线逐步接入 API 与业务能力。'));

function goTo(path: string) {
  router.push(path);
}
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand-block">
        <div class="brand-logo">A</div>
        <div>
          <div class="brand-title">智慧水产养殖</div>
          <div class="brand-subtitle">Admin Console</div>
        </div>
      </div>

      <el-menu :default-active="activeMenu" class="admin-menu" @select="goTo">
        <el-menu-item v-for="item in featureRoutes.filter((route) => !String(route.path).includes(':'))" :key="item.path" :index="`/${item.path}`">
          {{ item.meta.title }}
        </el-menu-item>
      </el-menu>
    </aside>

    <main class="admin-main">
      <header class="admin-header">
        <div>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageDescription }}</p>
        </div>
        <div class="header-status">
          <span class="status-dot"></span>
          本地开发态
        </div>
      </header>

      <section class="admin-content">
        <router-view />
      </section>
    </main>
  </div>
</template>
