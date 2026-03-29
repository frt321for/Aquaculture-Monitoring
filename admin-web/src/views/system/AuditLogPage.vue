<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface AuditLogRecord { actionCode: string; actionName: string; operatorName: string; targetType: string; targetId: string; success: number; detail: string; createdAt: string; }
const records = ref<AuditLogRecord[]>([]);
const loading = ref(false);
async function loadLogs() {
  loading.value = true;
  try { const response = await request<{ data: AuditLogRecord[] }>('/api/system/manage/audit-logs'); records.value = response.data; } finally { loading.value = false; }
}
onMounted(loadLogs);
</script>
<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero"><div><p class="page-placeholder__label">真实接口</p><h2>审计日志</h2><p>当前页面已接入 `/api/system/manage/audit-logs`。</p></div><el-button type="primary" :loading="loading" @click="loadLogs">刷新审计</el-button></div>
    <section class="placeholder-card"><el-table v-loading="loading" :data="records" stripe><el-table-column prop="actionCode" label="动作编码" min-width="130" /><el-table-column prop="actionName" label="动作名称" min-width="140" /><el-table-column prop="operatorName" label="操作人" min-width="120" /><el-table-column prop="targetType" label="目标类型" min-width="100" /><el-table-column prop="targetId" label="目标标识" min-width="120" /><el-table-column prop="detail" label="详情" min-width="220" show-overflow-tooltip /><el-table-column prop="createdAt" label="时间" min-width="180" /></el-table></section>
  </div>
</template>
