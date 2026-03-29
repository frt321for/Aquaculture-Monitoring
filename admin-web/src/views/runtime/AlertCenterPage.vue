<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface AlertRecord {
  alertTitle: string;
  alertLevel: string;
  areaCode: string;
  pondCode: string;
  deviceKey: string;
  metricCode: string;
  metricName: string;
  currentValue: string;
  collectedAt: string;
}

const records = ref<AlertRecord[]>([]);
const loading = ref(false);

async function loadAlerts() {
  loading.value = true;
  try {
    const response = await request<{ data: AlertRecord[] }>('/api/alerts/active');
    records.value = response.data;
  } finally {
    loading.value = false;
  }
}

onMounted(loadAlerts);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>告警中心</h2>
        <p>当前页面已接入 `/api/alerts/active`，基于实时快照规则展示活动告警。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadAlerts">刷新告警</el-button>
    </div>

    <section class="placeholder-card">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="alertTitle" label="告警标题" min-width="160" />
        <el-table-column prop="alertLevel" label="级别" min-width="90" />
        <el-table-column prop="areaCode" label="区域" min-width="100" />
        <el-table-column prop="pondCode" label="池塘" min-width="100" />
        <el-table-column prop="deviceKey" label="设备" min-width="120" />
        <el-table-column prop="currentValue" label="当前值" min-width="120" />
        <el-table-column prop="collectedAt" label="时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>
