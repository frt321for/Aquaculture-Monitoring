<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface ConfigRecord { configKey: string; configName: string; configValue: string; configGroup: string; remark: string | null; }
const records = ref<ConfigRecord[]>([]);
const loading = ref(false);
async function loadConfigs() {
  loading.value = true;
  try { const response = await request<{ data: ConfigRecord[] }>('/api/system/manage/configs'); records.value = response.data; } finally { loading.value = false; }
}
onMounted(loadConfigs);
</script>
<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero"><div><p class="page-placeholder__label">真实接口</p><h2>系统配置</h2><p>当前页面已接入 `/api/system/manage/configs`。</p></div><el-button type="primary" :loading="loading" @click="loadConfigs">刷新配置</el-button></div>
    <section class="placeholder-card"><el-table v-loading="loading" :data="records" stripe><el-table-column prop="configGroup" label="分组" min-width="120" /><el-table-column prop="configName" label="配置项" min-width="160" /><el-table-column prop="configKey" label="配置键" min-width="220" /><el-table-column prop="configValue" label="当前值" min-width="120" /><el-table-column prop="remark" label="说明" min-width="220" show-overflow-tooltip /></el-table></section>
  </div>
</template>
