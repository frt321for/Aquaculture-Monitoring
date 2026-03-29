<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface TelemetryRecord {
  deviceKey: string;
  metricCode: string;
  metricName: string;
  metricValue: number;
  metricUnit: string | null;
  quality: string | null;
  areaCode: string;
  pondCode: string;
  collectedAt: string;
}

const records = ref<TelemetryRecord[]>([]);
const loading = ref(false);

async function loadTelemetry() {
  loading.value = true;
  try {
    const response = await request<{ data: { records: TelemetryRecord[] } }>('/api/telemetry/records?pageNo=1&pageSize=20');
    records.value = response.data.records;
  } finally {
    loading.value = false;
  }
}

onMounted(loadTelemetry);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>实时数据</h2>
        <p>当前页面已接入 `/api/telemetry/records`，展示模拟器实时上报的遥测记录。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadTelemetry">刷新数据</el-button>
    </div>

    <section class="placeholder-card">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="deviceKey" label="设备标识" min-width="130" />
        <el-table-column prop="metricName" label="指标名称" min-width="140" />
        <el-table-column prop="metricValue" label="数值" min-width="100" />
        <el-table-column prop="metricUnit" label="单位" min-width="90" />
        <el-table-column prop="areaCode" label="区域" min-width="100" />
        <el-table-column prop="pondCode" label="池塘" min-width="100" />
        <el-table-column prop="quality" label="质量" min-width="90" />
        <el-table-column prop="collectedAt" label="采集时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>
