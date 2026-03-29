<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { fetchDevices, type DeviceRecord } from '@/services/masterdata';

const router = useRouter();
const loading = ref(false);
const records = ref<DeviceRecord[]>([]);
const errorMessage = ref('');

async function loadDevices() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchDevices();
    records.value = response.data.records;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载设备数据失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadDevices);

function openDetail(id: number) {
  router.push(`/devices/${id}`);
}
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>设备管理</h2>
        <p>当前页面已接入 `/api/devices`，后续继续补详情、控制入口、状态筛选和批量操作。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDevices">刷新数据</el-button>
    </div>

    <section class="placeholder-card">
      <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="deviceKey" label="设备标识" min-width="130" />
        <el-table-column prop="deviceName" label="设备名称" min-width="180" />
        <el-table-column prop="areaName" label="区域" min-width="120" />
        <el-table-column prop="pondName" label="池塘" min-width="140" />
        <el-table-column prop="deviceType" label="设备类型" min-width="110" />
        <el-table-column prop="functionCode" label="功能编码" min-width="160" />
        <el-table-column prop="onlineStatus" label="在线状态" min-width="100" />
        <el-table-column prop="runningStatus" label="运行状态" min-width="100" />
        <el-table-column label="操作" min-width="120" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="openDetail(scope.row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
