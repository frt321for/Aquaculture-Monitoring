<script setup lang="ts">
import * as echarts from 'echarts';
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { request } from '@/services/http';
import type { DeviceRecord, ApiResponse } from '@/services/masterdata';

const route = useRoute();
const loading = ref(false);
const errorMessage = ref('');
const record = ref<DeviceRecord | null>(null);
const trend = ref<Array<{ time: string; value: number }>>([]);
const chartRef = ref<HTMLDivElement | null>(null);
let trendChart: echarts.ECharts | null = null;

function renderTrendChart() {
  if (!chartRef.value || trend.value.length === 0) {
    return;
  }
  if (!trendChart) {
    trendChart = echarts.init(chartRef.value);
  }
  trendChart.setOption({
    grid: { left: 32, right: 16, top: 24, bottom: 24 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trend.value.map((item) => item.time)
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(80, 104, 164, 0.15)' } }
    },
    series: [
      {
        type: 'line',
        smooth: true,
        lineStyle: { width: 3, color: '#2563eb' },
        areaStyle: { color: 'rgba(37, 99, 235, 0.12)' },
        data: trend.value.map((item) => Number(item.value.toFixed(2)))
      }
    ]
  });
}

async function loadDeviceDetail() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<ApiResponse<DeviceRecord>>(`/api/devices/${route.params.id}`);
    record.value = response.data;
    const trendResponse = await request<ApiResponse<Array<{ time: string; value: number }>>>(`/api/devices/${route.params.id}/telemetry-trend`);
    trend.value = trendResponse.data;
    await nextTick();
    renderTrendChart();
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载设备详情失败';
  } finally {
    loading.value = false;
  }
}

function resizeTrendChart() {
  trendChart?.resize();
}

onMounted(() => {
  loadDeviceDetail();
  window.addEventListener('resize', resizeTrendChart);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeTrendChart);
  trendChart?.dispose();
  trendChart = null;
});
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>设备详情</h2>
        <p>当前详情页已接入 `/api/devices/:id` 与 `/api/devices/:id/telemetry-trend`，展示设备档案与最近趋势。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDeviceDetail">刷新详情</el-button>
    </div>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <div v-if="record" class="placeholder-grid">
      <section class="placeholder-card">
        <h3>基础信息</h3>
        <p>设备标识：{{ record.deviceKey }}</p>
        <p>设备名称：{{ record.deviceName }}</p>
        <p>设备类型：{{ record.deviceType }}</p>
        <p>功能编码：{{ record.functionCode }}</p>
      </section>
      <section class="placeholder-card">
        <h3>所属关系</h3>
        <p>所属区域：{{ record.areaName }}</p>
        <p>所属池塘：{{ record.pondName }}</p>
        <p>协议类型：{{ record.protocolType }}</p>
        <p>最近心跳：{{ record.lastHeartbeatAt ?? '暂无' }}</p>
      </section>
      <section class="placeholder-card">
        <h3>当前状态</h3>
        <p>在线状态：{{ record.onlineStatus }}</p>
        <p>运行状态：{{ record.runningStatus }}</p>
        <p>备注：{{ record.remark ?? '无' }}</p>
      </section>
      <section class="placeholder-card trend-card">
        <h3>最近趋势</h3>
        <el-empty v-if="trend.length === 0" description="暂无趋势数据" />
        <div v-else ref="chartRef" class="device-trend-chart"></div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.trend-card {
  grid-column: span 2;
}

.device-trend-chart {
  width: 100%;
  height: 320px;
}
</style>