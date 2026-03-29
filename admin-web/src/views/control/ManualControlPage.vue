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
  <div class="control-page">
    <section class="control-hero">
      <div>
        <p class="control-kicker">运行控制</p>
        <h2>手动控制</h2>
        <p class="control-subtitle">
          通过 MQTT 命令链路向执行器下发操作指令，并观察模拟器回执是否按预期返回。
        </p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDevices">刷新设备</el-button>
    </section>

    <section class="control-grid">
      <article class="control-panel">
        <div class="control-panel__header">
          <div>
            <span class="control-panel__eyebrow">命令下发</span>
            <h3>命令下发</h3>
          </div>
        </div>
        <el-form label-width="96px">
          <el-form-item label="设备">
            <el-select v-model="form.deviceKey" style="width: 100%">
              <el-option
                v-for="item in devices"
                :key="item.deviceKey"
                :label="`${item.deviceName} (${item.deviceKey})`"
                :value="item.deviceKey"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="指令">
            <el-select v-model="form.commandCode" style="width: 100%">
              <el-option label="START" value="START" />
              <el-option label="STOP" value="STOP" />
              <el-option label="READ" value="READ" />
            </el-select>
          </el-form-item>
          <el-button type="primary" :loading="submitting" @click="sendCommand">发送命令</el-button>
        </el-form>
      </article>

      <article class="control-panel control-panel--result">
        <div class="control-panel__header">
          <div>
            <span class="control-panel__eyebrow">回执结果</span>
            <h3>回执结果</h3>
          </div>
        </div>
        <el-empty v-if="!resultMessage" description="发送命令后将在这里展示结果" />
        <div v-else class="control-result-card">
          <span>回执信息</span>
          <strong>{{ resultMessage }}</strong>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.control-page {
  display: grid;
  gap: 18px;
}

.control-hero,
.control-panel {
  border-radius: 24px;
  border: 1px solid rgba(173, 193, 214, 0.12);
  background: linear-gradient(180deg, rgba(18, 34, 50, 0.88), rgba(10, 22, 33, 0.94));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.03), inset 0 0 0 1px rgba(108, 141, 130, 0.05), 0 20px 40px rgba(2, 10, 16, 0.24);
}

.control-hero,
.control-panel {
  padding: 22px 24px;
}

.control-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  flex-wrap: wrap;
}

.control-kicker,
.control-panel__eyebrow {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #86a9b3;
}

.control-hero h2,
.control-panel h3 {
  margin: 0;
  color: #edf4f7;
}

.control-subtitle {
  margin: 10px 0 0;
  max-width: 820px;
  color: #afc0cb;
  line-height: 1.8;
}

.control-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(320px, 0.9fr);
  gap: 18px;
}

.control-panel__header {
  margin-bottom: 18px;
}

.control-result-card {
  display: grid;
  gap: 8px;
  padding: 16px 18px;
  border-radius: 16px;
  border: 1px solid rgba(173, 193, 214, 0.12);
  background: rgba(255, 255, 255, 0.03);
}

.control-result-card span {
  color: #8197a5;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.control-result-card strong {
  color: #edf4f7;
  line-height: 1.7;
}

@media (max-width: 1080px) {
  .control-grid {
    grid-template-columns: 1fr;
  }
}
</style>
