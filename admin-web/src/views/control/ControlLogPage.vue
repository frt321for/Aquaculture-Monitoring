<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface ControlLogRecord {
  title: string;
  description: string;
}

const records = ref<ControlLogRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');

async function loadLogs() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<{ data: { records: ControlLogRecord[] } }>('/api/control/logs?pageNo=1&pageSize=20');
    records.value = response.data.records;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载控制日志失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadLogs);
</script>

<template>
  <div class="log-page">
    <section class="log-hero">
      <div>
        <p class="log-kicker">Execution Trail</p>
        <h2>控制日志</h2>
        <p class="log-subtitle">查看命令下发、执行结果与失败原因，确认控制链路在联调环境中完整闭环。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadLogs">刷新日志</el-button>
    </section>

    <section class="log-panel">
      <div class="log-panel__header">
        <div>
          <span class="log-panel__eyebrow">Command Records</span>
          <h3>回执日志</h3>
        </div>
      </div>

      <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" style="margin-bottom: 16px" />

      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="title" label="事件标题" min-width="180" />
        <el-table-column prop="description" label="回执描述" min-width="260" />
      </el-table>
    </section>
  </div>
</template>
