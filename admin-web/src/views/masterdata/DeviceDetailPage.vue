<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { request } from '@/services/http';
import type { DeviceRecord, ApiResponse } from '@/services/masterdata';

const route = useRoute();
const loading = ref(false);
const errorMessage = ref('');
const record = ref<DeviceRecord | null>(null);

async function loadDeviceDetail() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<ApiResponse<DeviceRecord>>(`/api/devices/${route.params.id}`);
    record.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载设备详情失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadDeviceDetail);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>设备详情</h2>
        <p>当前详情页已接入 `/api/devices/:id`，后续继续补遥测趋势、最近告警与控制日志。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDeviceDetail">刷新详情</el-button>
    </div>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <div v-if="record" class="placeholder-grid">
      <section class="placeholder-card">
        <h3>基础信息</h3>
        <p>设备标识：{{ record.deviceKey }}</p>
        <p>设备名称：{{ record.deviceName }}</p>
        <p>设备类型：{{ record.deviceType }}</p>
        <p>功能编码：{{ record.functionCode }}</p>
      </section>
      <section class="placeholder-card">
        <h3>所属关系</h3>
        <p>所属区域：{{ record.areaName }}</p>
        <p>所属池塘：{{ record.pondName }}</p>
        <p>协议类型：{{ record.protocolType }}</p>
        <p>最近心跳：{{ record.lastHeartbeatAt ?? '暂无' }}</p>
      </section>
      <section class="placeholder-card">
        <h3>当前状态</h3>
        <p>在线状态：{{ record.onlineStatus }}</p>
        <p>运行状态：{{ record.runningStatus }}</p>
        <p>备注：{{ record.remark ?? '无' }}</p>
      </section>
    </div>
  </div>
</template>
