<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface OverviewSummary {
  areaCount: number;
  pondCount: number;
  deviceCount: number;
  onlineDeviceCount: number;
  offlineDeviceCount: number;
  sensorCount: number;
  actuatorCount: number;
}

interface ApiResponse<T> {
  success: boolean;
  code: string;
  message: string;
  data: T;
  traceId: string | null;
}

const loading = ref(false);
const errorMessage = ref('');
const summary = ref<OverviewSummary | null>(null);

const headlineCards = computed(() => {
  if (!summary.value) {
    return [];
  }

  return [
    {
      label: '在线设备',
      value: summary.value.onlineDeviceCount,
      secondary: `设备总数 ${summary.value.deviceCount}`,
      tone: 'primary'
    },
    {
      label: '池塘规模',
      value: summary.value.pondCount,
      secondary: `区域 ${summary.value.areaCount}`,
      tone: 'info'
    },
    {
      label: '执行器 / 传感器',
      value: `${summary.value.actuatorCount} / ${summary.value.sensorCount}`,
      secondary: `设备总数 ${summary.value.deviceCount}`,
      tone: 'success'
    }
  ];
});

const onlineRate = computed(() => {
  if (!summary.value || summary.value.deviceCount === 0) {
    return 0;
  }
  return Math.round((summary.value.onlineDeviceCount / summary.value.deviceCount) * 100);
});

async function loadSummary() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<ApiResponse<OverviewSummary>>('/api/overview/summary');
    summary.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载总览失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadSummary);
</script>

<template>
  <div class="ops-page overview-page">
    <section class="ops-hero ops-hero--dense">
      <div>
        <p class="ops-kicker">Operations Overview</p>
        <h2>运营总览</h2>
        <p class="ops-subtitle">集中观察区域、池塘、设备与健康状态，为告警联动与控制闭环提供统一的指挥起点。</p>
      </div>
      <div class="ops-actions">
        <div class="ops-chip">真实接口已接通</div>
        <el-button class="ops-action-button" type="primary" :loading="loading" @click="loadSummary">刷新数据</el-button>
      </div>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <template v-if="summary">
      <section class="overview-grid overview-grid--headline">
        <article v-for="item in headlineCards" :key="item.label" class="overview-stat-card" :data-tone="item.tone">
          <span class="overview-stat-card__label">{{ item.label }}</span>
          <strong class="overview-stat-card__value">{{ item.value }}</strong>
          <span class="overview-stat-card__meta">{{ item.secondary }}</span>
        </article>
      </section>

      <section class="overview-grid overview-grid--detail">
        <article class="overview-panel overview-panel--wide">
          <div class="overview-panel__header">
            <div>
              <span class="overview-panel__eyebrow">Fleet Health</span>
              <h3>设备健康概览</h3>
            </div>
            <el-tag :type="summary.offlineDeviceCount > 0 ? 'warning' : 'success'" effect="dark">
              {{ summary.offlineDeviceCount > 0 ? '存在离线设备' : '状态稳定' }}
            </el-tag>
          </div>
          <div class="overview-progress-track">
            <div class="overview-progress-bar" :style="{ width: `${onlineRate}%` }"></div>
          </div>
          <div class="overview-metrics-row">
            <div>
              <span>在线率</span>
              <strong>{{ onlineRate }}%</strong>
            </div>
            <div>
              <span>在线设备</span>
              <strong>{{ summary.onlineDeviceCount }}</strong>
            </div>
            <div>
              <span>离线设备</span>
              <strong>{{ summary.offlineDeviceCount }}</strong>
            </div>
            <div>
              <span>池塘覆盖</span>
              <strong>{{ summary.pondCount }}</strong>
            </div>
          </div>
        </article>

        <article class="overview-panel">
          <div class="overview-panel__header">
            <div>
              <span class="overview-panel__eyebrow">Asset Structure</span>
              <h3>资产结构</h3>
            </div>
          </div>
          <ul class="overview-list">
            <li>
              <span>区域组织</span>
              <strong>{{ summary.areaCount }} 个区域</strong>
            </li>
            <li>
              <span>池塘结构</span>
              <strong>{{ summary.pondCount }} 个池塘</strong>
            </li>
            <li>
              <span>设备密度</span>
              <strong>{{ summary.deviceCount }} 台设备</strong>
            </li>
          </ul>
        </article>

        <article class="overview-panel">
          <div class="overview-panel__header">
            <div>
              <span class="overview-panel__eyebrow">Command Center</span>
              <h3>本轮重点</h3>
            </div>
          </div>
          <ul class="overview-bullet-list">
            <li>优先回归规则、告警、控制与大屏四条关键链路。</li>
            <li>重点观察设备在线率、池塘覆盖与执行器分布是否稳定。</li>
            <li>所有异常值都应可在告警中心和控制日志中形成闭环追踪。</li>
          </ul>
        </article>
      </section>
    </template>
  </div>
</template>
