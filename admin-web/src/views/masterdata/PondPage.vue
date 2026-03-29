<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { fetchPonds, type PondRecord } from '@/services/masterdata';

const loading = ref(false);
const records = ref<PondRecord[]>([]);
const errorMessage = ref('');

async function loadPonds() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchPonds();
    records.value = response.data.records;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载池塘数据失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadPonds);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>养殖池管理</h2>
        <p>当前页面已接入 `/api/ponds`，后续继续补筛选、编辑、关联设备与详情能力。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadPonds">刷新数据</el-button>
    </div>

    <section class="placeholder-card placeholder-card--table">
      <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="pondCode" label="池塘编码" min-width="120" />
        <el-table-column prop="pondName" label="池塘名称" min-width="140" />
        <el-table-column prop="areaName" label="所属区域" min-width="120" />
        <el-table-column prop="waterDepth" label="水深(m)" min-width="100" />
        <el-table-column prop="areaSize" label="面积(㎡)" min-width="100" />
        <el-table-column prop="status" label="状态" min-width="100" />
      </el-table>
    </section>
  </div>
</template>
