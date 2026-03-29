<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { fetchScreenDashboard, type ScreenDashboard } from '@/services/screen';

const loading = ref(false);
const errorMessage = ref('');
const dashboard = ref<ScreenDashboard | null>(null);
let timer: number | undefined;

const metrics = computed(() => {
  if (!dashboard.value) {
    return [];
  }
  return [
    { label: '在线设备', value: String(dashboard.value.summary.onlineDeviceCount), description: `设备总数 ${dashboard.value.summary.deviceCount}` },
    { label: '活跃告警', value: String(dashboard.value.summary.activeAlertCount), description: `离线设备 ${dashboard.value.summary.offlineDeviceCount}` },
    { label: '遥测频率', value: dashboard.value.summary.telemetryFrequency, description: `区域 ${dashboard.value.summary.areaCount} / 池塘 ${dashboard.value.summary.pondCount}` },
    { label: '控制闭环', value: dashboard.value.controls.length > 0 ? 'Ready' : 'Idle', description: '命令回执来自模拟器闭环' }
  ];
});

async function loadDashboard() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchScreenDashboard();
    dashboard.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载大屏数据失败';
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  await loadDashboard();
  timer = window.setInterval(loadDashboard, 10000);
});

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer);
  }
});
</script>

<template>
  <div class="screen-shell">
    <header class="screen-header hud-panel">
      <div>
        <p class="screen-kicker">LIVE MONITORING</p>
        <h1>智慧水产养殖监控与联动平台</h1>
        <p class="screen-subtitle">当前大屏已接入后端实时汇总、模拟器遥测快照与命令回执。</p>
      </div>
      <div class="screen-header__meta">
        <span>模式：SIMULATION</span>
        <span>链路：LOCAL → SSH → SERVER</span>
      </div>
    </header>

    <section v-if="errorMessage" class="hud-panel side-panel">
      <div class="panel-heading">
        <h2>数据异常</h2>
        <span>{{ errorMessage }}</span>
      </div>
    </section>

    <section class="screen-grid screen-grid--metrics">
      <article class="hud-panel metric-card" v-for="item in metrics" :key="item.label">
        <p>{{ item.label }}</p>
        <strong>{{ item.value }}</strong>
        <span>{{ item.description }}</span>
      </article>
    </section>

    <section class="screen-grid screen-grid--main" v-if="dashboard">
      <article class="hud-panel chart-panel">
        <div class="panel-heading">
          <h2>遥测趋势</h2>
          <span>溶氧最近 {{ dashboard.trend.length }} 个点位</span>
        </div>
        <div class="chart-list">
          <div class="chart-row" v-for="point in dashboard.trend" :key="point.time">
            <span>{{ point.time }}</span>
            <strong>{{ point.value.toFixed(2) }}</strong>
          </div>
        </div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>告警滚动</h2>
          <span>实时状态流</span>
        </div>
        <ul class="event-list">
          <li v-for="item in dashboard.alerts" :key="item.title + item.description">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>

      <article class="hud-panel topology-panel">
        <div class="panel-heading">
          <h2>区域池塘拓扑</h2>
          <span>区域、池塘与设备分布</span>
        </div>
        <div class="topology-placeholder">
          <div class="topology-node" v-for="item in dashboard.topology" :key="item.areaCode">
            <strong>{{ item.areaName }}</strong>
            <span>{{ item.pondCount }} 个池塘 / {{ item.deviceCount }} 台设备</span>
          </div>
        </div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>最近控制</h2>
          <span>命令回执时间线</span>
        </div>
        <ul class="event-list">
          <li v-for="item in dashboard.controls" :key="item.title + item.description">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>
    </section>
  </div>
</template>
