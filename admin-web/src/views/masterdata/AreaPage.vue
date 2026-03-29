<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { fetchAreas, type AreaRecord } from '@/services/masterdata';

const loading = ref(false);
const records = ref<AreaRecord[]>([]);
const errorMessage = ref('');

async function loadAreas() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchAreas();
    records.value = response.data.records;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载区域数据失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadAreas);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>区域管理</h2>
        <p>当前页面已接入 `/api/areas`，后续继续补筛选、创建、编辑和删除能力。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadAreas">刷新数据</el-button>
    </div>

    <section class="placeholder-card placeholder-card--table">
      <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="areaCode" label="区域编码" min-width="120" />
        <el-table-column prop="areaName" label="区域名称" min-width="140" />
        <el-table-column prop="areaManager" label="负责人" min-width="120" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="140" />
        <el-table-column prop="status" label="状态" min-width="100" />
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
      </el-table>
    </section>
  </div>
</template>
