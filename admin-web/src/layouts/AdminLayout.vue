<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { featureRoutes } from '@/router';
import { useAppStore } from '@/stores/app';

const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const nowLabel = ref('');
let timer: number | undefined;
const SIDEBAR_STORAGE_KEY = 'aqua_sidebar_collapsed';

const markerMap: Record<string, string> = {
  overview: 'OV',
  areas: 'AR',
  ponds: 'PD',
  devices: 'DV',
  telemetry: 'TM',
  control: 'CT',
  rules: 'RL',
  alerts: 'AL',
  'control-logs': 'LG',
  'audit-logs': 'AT',
  users: 'US',
  roles: 'RB',
  settings: 'CF'
};

const navigationGroups = computed(() => {
  const groupRules = [
    { key: 'overview', title: '总览态势', matcher: ['overview'] },
    { key: 'masterdata', title: '主数据', matcher: ['areas', 'ponds', 'devices'] },
    { key: 'runtime', title: '运行控制', matcher: ['telemetry', 'control', 'rules', 'alerts', 'control-logs'] },
    { key: 'governance', title: '治理审计', matcher: ['audit-logs', 'users', 'roles', 'settings'] }
  ];

  return groupRules
    .map((group) => ({
      ...group,
      items: featureRoutes.filter((item) => group.matcher.includes(String(item.path)))
    }))
    .filter((group) => group.items.length > 0);
});

const activeMenu = computed(() => {
  const currentPath = route.path.replace(/^\//, '');
  const matched = featureRoutes.find((item) => currentPath === item.path || currentPath.startsWith(String(item.path) + '/'));
  return matched ? '/' + matched.path : '/overview';
});

const isOverviewRoute = computed(() => activeMenu.value === '/overview');
const pageTitle = computed(() => String(route.meta.title ?? '管理后台'));
const pageDescription = computed(() => String(route.meta.description ?? '围绕监控、控制与审计的一体化运营后台。'));
const currentSection = computed(() => {
  const currentPath = route.path.replace(/^\//, '');
  const matchedGroup = navigationGroups.value.find((group) =>
    group.items.some((item) => currentPath === item.path || currentPath.startsWith(String(item.path) + '/'))
  );
  return matchedGroup?.title ?? '运营总览';
});

function formatNow() {
  nowLabel.value = new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  }).format(new Date());
}

function goTo(path: string) {
  router.push(path);
}

function toggleSidebar() {
  appStore.toggleSidebar();
  localStorage.setItem(SIDEBAR_STORAGE_KEY, String(appStore.sidebarCollapsed));
}

onMounted(() => {
  appStore.sidebarCollapsed = true;
  localStorage.setItem(SIDEBAR_STORAGE_KEY, 'true');
  formatNow();
  timer = window.setInterval(formatNow, 60000);
});

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer);
  }
});
</script>

<template>
  <div class="admin-shell" :class="{ 'admin-shell--collapsed': appStore.sidebarCollapsed }">
    <aside class="admin-sidebar" :class="{ 'admin-sidebar--collapsed': appStore.sidebarCollapsed }">
      <div class="brand-block">
        <div class="brand-logo">A</div>
        <div v-if="!appStore.sidebarCollapsed" class="brand-copy">
          <div class="brand-eyebrow">Marine Operations Console</div>
          <div class="brand-title">智慧水产养殖平台</div>
          <div class="brand-subtitle">监控联动中枢 / Industrial Operations Console</div>
        </div>
        <button class="sidebar-toggle" type="button" @click="toggleSidebar">
          {{ appStore.sidebarCollapsed ? '展开' : '收起' }}
        </button>
      </div>

      <section v-if="!appStore.sidebarCollapsed" class="sidebar-summary-card">
        <div class="sidebar-summary-card__head">
          <span>当前时间</span>
          <strong>{{ nowLabel }}</strong>
        </div>
        <dl class="sidebar-summary-grid">
          <div>
            <dt>部署</dt>
            <dd>LOCAL / DEV</dd>
          </div>
          <div>
            <dt>链路</dt>
            <dd>SSH Tunnel</dd>
          </div>
          <div>
            <dt>模式</dt>
            <dd>Simulation</dd>
          </div>
          <div>
            <dt>状态</dt>
            <dd>Stable</dd>
          </div>
        </dl>
      </section>

      <section v-for="group in navigationGroups" :key="group.key" class="sidebar-section">
        <header v-if="!appStore.sidebarCollapsed" class="sidebar-section__header">
          <span>{{ group.title }}</span>
        </header>
        <el-menu :default-active="activeMenu" class="admin-menu" @select="goTo">
          <el-menu-item
            v-for="item in group.items"
            :key="item.path"
            :index="'/' + item.path"
            class="admin-menu__item"
            :title="appStore.sidebarCollapsed ? item.meta.title : ''"
          >
            <span class="admin-menu__icon">{{ markerMap[String(item.path)] ?? '?' }}</span>
            <span v-if="!appStore.sidebarCollapsed" class="admin-menu__label">{{ item.meta.title }}</span>
          </el-menu-item>
        </el-menu>
      </section>
    </aside>

    <main class="admin-main">
      <section class="admin-content">
        <router-view />
      </section>
    </main>
  </div>
</template>
