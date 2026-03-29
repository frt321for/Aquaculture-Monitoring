<script setup lang="ts">
import * as echarts from 'echarts';
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import { fetchScreenDashboard, type ScreenDashboard } from '@/services/screen';

const loading = ref(false);
const errorMessage = ref('');
const dashboard = ref<ScreenDashboard | null>(null);
const trendChartRef = ref<HTMLDivElement | null>(null);
let timer: number | undefined;
let trendChart: echarts.ECharts | null = null;
const nowText = ref('');
const lastLoadedAt = ref<Date | null>(null);

const metrics = computed(() => {
  if (!dashboard.value) return [];

  return [
    {
      label: '在线设备',
      value: String(dashboard.value.summary.onlineDeviceCount),
      description: `设备总数 ${dashboard.value.summary.deviceCount}`
    },
    {
      label: '活跃告警',
      value: String(dashboard.value.summary.activeAlertCount),
      description: `离线设备 ${dashboard.value.summary.offlineDeviceCount}`
    },
    {
      label: '遥测频率',
      value: dashboard.value.summary.telemetryFrequency,
      description: `区域 ${dashboard.value.summary.areaCount} / 池塘 ${dashboard.value.summary.pondCount}`
    },
    {
      label: '控制链路',
      value: dashboard.value.controls.length > 0 ? 'Ready' : 'Idle',
      description: '模拟器回执已纳入事件链路'
    }
  ];
});

function updateClock() {
  nowText.value = new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  }).format(new Date());
}

const freshnessText = computed(() => {
  if (!lastLoadedAt.value) return '等待刷新';
  const seconds = Math.max(0, Math.floor((Date.now() - lastLoadedAt.value.getTime()) / 1000));
  return seconds < 2 ? '刚刚更新' : `${seconds}s 前更新`;
});

function looksCorrupted(value: string) {
  const normalized = value.trim();
  return !normalized || normalized.includes('?') || /^UI/i.test(normalized);
}

function inferAlertTitle(description: string) {
  if (description.includes('pH')) return 'pH 异常告警';
  if (description.includes('mg/L')) return '溶氧异常告警';
  if (description.includes('℃')) return '水温异常告警';
  return '指标异常告警';
}

function normalizeDescription(description: string) {
  const cleaned = description.replace(/\?+/g, '').replace(/\s+/g, ' ').trim();
  return cleaned || '设备指标触发异常，请立即检查。';
}

const alerts = computed(() =>
  (dashboard.value?.alerts ?? []).map((item) => ({
    ...item,
    title: looksCorrupted(item.title) ? inferAlertTitle(item.description) : item.title,
    description: normalizeDescription(item.description)
  }))
);

const controls = computed(() =>
  (dashboard.value?.controls ?? []).map((item) => ({
    ...item,
    title: looksCorrupted(item.title) ? '控制命令回执' : item.title,
    description: normalizeDescription(item.description)
  }))
);

function renderTrendChart() {
  if (!trendChartRef.value || !dashboard.value) return;
  if (!trendChart) trendChart = echarts.init(trendChartRef.value);
  trendChart.setOption({
    backgroundColor: 'transparent',
    grid: { left: 36, right: 20, top: 36, bottom: 24 },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(8, 15, 28, 0.96)',
      borderColor: 'rgba(34, 211, 238, 0.25)',
      textStyle: { color: '#e2f4ff' }
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dashboard.value.trend.map((item) => item.time),
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.24)' } },
      axisLabel: { color: '#9fb6cf' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.12)' } },
      axisLabel: { color: '#9fb6cf' }
    },
    series: [
      {
        type: 'line',
        smooth: true,
        showSymbol: true,
        symbolSize: 8,
        lineStyle: { width: 3, color: '#39c3ff' },
        itemStyle: { color: '#7ef7c5' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(57, 195, 255, 0.35)' },
            { offset: 1, color: 'rgba(57, 195, 255, 0.02)' }
          ])
        },
        data: dashboard.value.trend.map((item) => Number(item.value.toFixed(2)))
      }
    ]
  });
}

function resizeTrendChart() {
  trendChart?.resize();
}

async function loadDashboard() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchScreenDashboard();
    dashboard.value = response.data;
    lastLoadedAt.value = new Date();
    await nextTick();
    renderTrendChart();
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '大屏数据加载失败';
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  updateClock();
  await loadDashboard();
  window.addEventListener('resize', resizeTrendChart);
  timer = window.setInterval(() => {
    updateClock();
    loadDashboard();
  }, 10000);
});

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer);
  window.removeEventListener('resize', resizeTrendChart);
  trendChart?.dispose();
  trendChart = null;
});
</script>

<template>
  <div class="screen-shell">
    <header class="screen-header hud-panel">
      <div>
        <p class="screen-kicker">AQUA OPERATIONS CENTER</p>
        <h1>智慧水产养殖监控与联动平台</h1>
        <p class="screen-subtitle">聚合区域、池塘、设备、告警与控制回执，实时掌握联调态势与运行风险。</p>
      </div>
      <div class="screen-header__meta screen-header__meta--cards">
        <div class="meta-pill"><span>当前时间</span><strong>{{ nowText }}</strong></div>
        <div class="meta-pill"><span>数据新鲜度</span><strong>{{ freshnessText }}</strong></div>
        <div class="meta-pill"><span>链路模式</span><strong>LOCAL / SSH / SERVER</strong></div>
      </div>
    </header>

    <section v-if="errorMessage" class="hud-panel side-panel stage-error">
      <div class="panel-heading">
        <h2>加载异常</h2>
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
          <h2>指标曲线</h2>
          <span>最近 {{ dashboard.trend.length }} 个采样点</span>
        </div>
        <div ref="trendChartRef" class="chart-canvas"></div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>告警滚动</h2>
          <span>按最近触发时间排序</span>
        </div>
        <ul class="event-list">
          <li v-for="item in alerts" :key="item.title + item.description">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>

      <article class="hud-panel topology-panel">
        <div class="panel-heading">
          <h2>区域池塘拓扑</h2>
          <span>区域、池塘与设备拓扑概览</span>
        </div>
        <div class="topology-placeholder">
          <div class="topology-node" v-for="item in dashboard.topology" :key="item.areaCode">
            <strong>{{ item.areaName }}</strong>
            <span>{{ item.areaCode }}</span>
            <span>{{ item.pondCount }} 个池塘 / {{ item.deviceCount }} 台设备</span>
          </div>
        </div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>最近控制</h2>
          <span>模拟器命令回执</span>
        </div>
        <ul class="event-list">
          <li v-for="item in controls" :key="item.title + item.description">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>
    </section>
  </div>
</template>

<style scoped>
.chart-canvas {
  height: 320px;
  width: 100%;
}

.screen-header__meta--cards {
  grid-template-columns: 1fr;
  min-width: 280px;
}

.meta-pill {
  padding: 12px 14px;
  border-radius: 14px;
  border: 1px solid rgba(34, 211, 238, 0.16);
  background: rgba(2, 6, 23, 0.42);
  display: grid;
  gap: 6px;
}

.meta-pill span {
  color: #94a3b8;
  font-size: 12px;
}

.meta-pill strong {
  color: #e2f4ff;
}

.stage-error {
  min-height: auto;
}
</style>
