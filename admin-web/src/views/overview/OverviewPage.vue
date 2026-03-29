<script setup lang="ts">
import { onMounted, ref } from 'vue';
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
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>首页总览</h2>
        <p>当前总览卡片已接入 `/api/overview/summary`，后续继续补告警摘要、遥测趋势与最近控制。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadSummary">刷新数据</el-button>
    </div>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <div v-if="summary" class="placeholder-grid">
      <section class="placeholder-card">
        <h3>区域与池塘</h3>
        <p>区域数：{{ summary.areaCount }}</p>
        <p>池塘数：{{ summary.pondCount }}</p>
      </section>
      <section class="placeholder-card">
        <h3>设备状态</h3>
        <p>设备总数：{{ summary.deviceCount }}</p>
        <p>在线设备：{{ summary.onlineDeviceCount }}</p>
        <p>离线设备：{{ summary.offlineDeviceCount }}</p>
      </section>
      <section class="placeholder-card">
        <h3>设备类型</h3>
        <p>传感器：{{ summary.sensorCount }}</p>
        <p>执行器：{{ summary.actuatorCount }}</p>
      </section>
    </div>
  </div>
</template>
