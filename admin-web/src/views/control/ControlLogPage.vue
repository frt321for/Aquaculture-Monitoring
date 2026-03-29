<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface ControlLogRecord {
  title: string;
  description: string;
}

const records = ref<ControlLogRecord[]>([]);
const loading = ref(false);

async function loadLogs() {
  loading.value = true;
  try {
    const response = await request<{ data: { records: ControlLogRecord[] } }>('/api/control/logs?pageNo=1&pageSize=20');
    records.value = response.data.records;
  } finally {
    loading.value = false;
  }
}

onMounted(loadLogs);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>控制日志</h2>
        <p>当前页面已接入 `/api/control/logs`，展示模拟器命令回执结果。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadLogs">刷新日志</el-button>
    </div>

    <section class="placeholder-card">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="description" label="描述" min-width="260" />
      </el-table>
    </section>
  </div>
</template>
