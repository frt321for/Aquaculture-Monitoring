<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';
import { fetchDevices, type DeviceRecord } from '@/services/masterdata';

const devices = ref<DeviceRecord[]>([]);
const loading = ref(false);
const submitting = ref(false);
const resultMessage = ref('');
const form = ref({
  deviceKey: '',
  commandCode: 'START'
});

async function loadDevices() {
  const response = await fetchDevices();
  devices.value = response.data.records;
  if (!form.value.deviceKey && devices.value.length > 0) {
    form.value.deviceKey = devices.value[0].deviceKey;
  }
}

async function sendCommand() {
  submitting.value = true;
  resultMessage.value = '';
  try {
    const response = await request<{ data: { commandId: string; traceId: string; status: string } }>('/api/control/commands', {
      method: 'POST',
      body: JSON.stringify(form.value)
    });
    resultMessage.value = `命令已发送：${response.data.commandId}`;
  } catch (error) {
    resultMessage.value = error instanceof Error ? error.message : '命令发送失败';
  } finally {
    submitting.value = false;
  }
}

onMounted(async () => {
  loading.value = true;
  try {
    await loadDevices();
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>手动控制</h2>
        <p>当前页面已接入 `/api/control/commands`，通过 EMQX 下发命令并等待模拟器回执。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDevices">刷新设备</el-button>
    </div>

    <section class="placeholder-card">
      <el-form label-width="96px">
        <el-form-item label="设备">
          <el-select v-model="form.deviceKey" style="width: 100%">
            <el-option v-for="item in devices" :key="item.deviceKey" :label="`${item.deviceName} (${item.deviceKey})`" :value="item.deviceKey" />
          </el-select>
        </el-form-item>
        <el-form-item label="命令">
          <el-select v-model="form.commandCode" style="width: 100%">
            <el-option label="START" value="START" />
            <el-option label="STOP" value="STOP" />
            <el-option label="READ" value="READ" />
          </el-select>
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="sendCommand">发送命令</el-button>
        <p v-if="resultMessage" style="margin-top: 16px">{{ resultMessage }}</p>
      </el-form>
    </section>
  </div>
</template>
