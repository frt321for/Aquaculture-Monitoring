<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface ConfigRecord {
  configKey: string;
  configName: string;
  configValue: string;
  configGroup: string;
  remark: string | null;
}

const records = ref<ConfigRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');
const summary = computed(() => ({
  total: records.value.length,
  groups: new Set(records.value.map((item) => item.configGroup)).size
}));

async function loadConfigs() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<{ data: ConfigRecord[] }>('/api/system/manage/configs');
    records.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载系统配置失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadConfigs);
</script>

<template>
  <div class="gov-page">
    <section class="gov-hero">
      <div>
        <p class="gov-kicker">System Policy</p>
        <h2>系统配置</h2>
        <p class="gov-subtitle">集中查看平台配置项、配置分组和备注信息，为运维联调和策略核对提供统一入口。</p>
      </div>
      <div class="gov-actions">
        <el-button type="primary" :loading="loading" @click="loadConfigs">刷新配置</el-button>
      </div>
    </section>

    <section class="gov-summary">
      <article><span>配置总数</span><strong>{{ summary.total }}</strong></article>
      <article><span>配置分组</span><strong>{{ summary.groups }}</strong></article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="gov-panel">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="configGroup" label="分组" min-width="120" />
        <el-table-column prop="configName" label="配置名称" min-width="180" />
        <el-table-column prop="configKey" label="配置键" min-width="240" />
        <el-table-column prop="configValue" label="配置值" min-width="160" />
        <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
      </el-table>
    </section>
  </div>
</template>
