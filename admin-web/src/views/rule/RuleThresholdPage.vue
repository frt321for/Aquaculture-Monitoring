<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface RuleRecord {
  id: number;
  ruleCode: string;
  ruleName: string;
  metricCode: string;
  operatorCode: string;
  thresholdValue: number;
  durationSeconds: number;
  cooldownSeconds: number;
  actionCommand: string;
  status: string;
  remark: string | null;
}

const records = ref<RuleRecord[]>([]);
const loading = ref(false);

async function loadRules() {
  loading.value = true;
  try {
    const response = await request<{ data: RuleRecord[] }>('/api/rules/thresholds');
    records.value = response.data;
  } finally {
    loading.value = false;
  }
}

onMounted(loadRules);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>规则管理</h2>
        <p>当前页面已接入 `/api/rules/thresholds`，展示阈值规则与联动动作基础信息。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadRules">刷新规则</el-button>
    </div>

    <section class="placeholder-card">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="ruleCode" label="规则编码" min-width="130" />
        <el-table-column prop="ruleName" label="规则名称" min-width="180" />
        <el-table-column prop="metricCode" label="指标编码" min-width="150" />
        <el-table-column prop="operatorCode" label="比较符" min-width="90" />
        <el-table-column prop="thresholdValue" label="阈值" min-width="90" />
        <el-table-column prop="durationSeconds" label="持续时长" min-width="100" />
        <el-table-column prop="cooldownSeconds" label="冷却时长" min-width="100" />
        <el-table-column prop="actionCommand" label="动作" min-width="90" />
        <el-table-column prop="status" label="状态" min-width="90" />
      </el-table>
    </section>
  </div>
</template>
