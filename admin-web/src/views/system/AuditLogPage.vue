<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface AuditLogRecord {
  actionCode: string;
  actionName: string;
  operatorName: string;
  targetType: string;
  targetId: string;
  success: number;
  detail: string;
  createdAt: string;
}

const records = ref<AuditLogRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');
const summary = computed(() => ({
  total: records.value.length,
  success: records.value.filter((item) => item.success === 1).length,
  failed: records.value.filter((item) => item.success !== 1).length
}));

async function loadLogs() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<{ data: AuditLogRecord[] }>('/api/system/manage/audit-logs');
    records.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载审计日志失败';
  } finally {
    loading.value = false;
  }
}

function resultTagType(success: number) {
  return success === 1 ? 'success' : 'danger';
}

function resultLabel(success: number) {
  return success === 1 ? '成功' : '失败';
}

onMounted(loadLogs);
</script>

<template>
  <div class="gov-page">
    <section class="gov-hero">
      <div>
        <p class="gov-kicker">Audit Trail</p>
        <h2>审计日志</h2>
        <p class="gov-subtitle">集中查看登录、控制、规则和治理操作的全过程记录，确保关键动作全链路可追溯。</p>
      </div>
      <div class="gov-actions">
        <el-button type="primary" :loading="loading" @click="loadLogs">刷新日志</el-button>
      </div>
    </section>

    <section class="gov-summary gov-summary--triple">
      <article><span>日志总数</span><strong>{{ summary.total }}</strong></article>
      <article><span>成功记录</span><strong>{{ summary.success }}</strong></article>
      <article><span>失败记录</span><strong>{{ summary.failed }}</strong></article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="gov-panel">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="actionCode" label="动作编码" min-width="140" />
        <el-table-column prop="actionName" label="动作名称" min-width="150" />
        <el-table-column prop="operatorName" label="操作人" min-width="120" />
        <el-table-column prop="targetType" label="目标类型" min-width="110" />
        <el-table-column prop="targetId" label="目标 ID" min-width="120" />
        <el-table-column label="结果" min-width="100">
          <template #default="scope">
            <el-tag :type="resultTagType(scope.row.success)">{{ resultLabel(scope.row.success) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" min-width="220" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>
