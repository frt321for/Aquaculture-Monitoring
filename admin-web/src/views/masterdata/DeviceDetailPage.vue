<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { fetchDeviceDetail, type DeviceRecord } from '@/services/masterdata';

const route = useRoute();
const deviceId = computed(() => String(route.params.id ?? '--'));
const loading = ref(false);
const errorMessage = ref('');
const record = ref<DeviceRecord | null>(null);

const overviewItems = computed(() => {
  if (!record.value) {
    return [];
  }

  return [
    { label: '设备 Key', value: record.value.deviceKey },
    { label: '设备名称', value: record.value.deviceName },
    { label: '设备类型', value: record.value.deviceType },
    { label: '功能编码', value: record.value.functionCode }
  ];
});

const relationItems = computed(() => {
  if (!record.value) {
    return [];
  }

  return [
    { label: '所属区域', value: record.value.areaName ?? '--' },
    { label: '所属池塘', value: record.value.pondName ?? '--' },
    { label: '通信协议', value: record.value.protocolType },
    { label: '最近心跳', value: record.value.lastHeartbeatAt ?? '暂无心跳' }
  ];
});

const statusItems = computed(() => {
  if (!record.value) {
    return [];
  }

  return [
    { label: '在线状态', value: record.value.onlineStatus },
    { label: '运行状态', value: record.value.runningStatus },
    { label: '备注', value: record.value.remark ?? '无' }
  ];
});

async function loadDeviceDetail() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchDeviceDetail(deviceId.value);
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
  <div class="device-detail-page">
    <section class="device-detail-hero">
      <div>
        <p class="device-detail-kicker">Device Detail</p>
        <h2>{{ record?.deviceName || `设备详情 #${deviceId}` }}</h2>
        <p class="device-detail-subtitle">展示设备档案、归属关系和运行状态，便于从设备视角回看主数据与控制链路。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadDeviceDetail">刷新详情</el-button>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section v-if="record" class="device-detail-grid">
      <article class="device-detail-card">
        <span class="device-detail-card__eyebrow">基本信息</span>
        <h3>设备档案</h3>
        <dl>
          <div v-for="item in overviewItems" :key="item.label">
            <dt>{{ item.label }}</dt>
            <dd>{{ item.value }}</dd>
          </div>
        </dl>
      </article>

      <article class="device-detail-card">
        <span class="device-detail-card__eyebrow">归属关系</span>
        <h3>部署位置</h3>
        <dl>
          <div v-for="item in relationItems" :key="item.label">
            <dt>{{ item.label }}</dt>
            <dd>{{ item.value }}</dd>
          </div>
        </dl>
      </article>

      <article class="device-detail-card device-detail-card--wide">
        <span class="device-detail-card__eyebrow">运行状态</span>
        <h3>状态快照</h3>
        <dl>
          <div v-for="item in statusItems" :key="item.label">
            <dt>{{ item.label }}</dt>
            <dd>{{ item.value }}</dd>
          </div>
        </dl>
      </article>
    </section>

    <section v-else-if="!loading" class="device-detail-card device-detail-card--empty">
      <el-empty description="未获取到设备详情" />
    </section>
  </div>
</template>

<style scoped>
.device-detail-page {
  display: grid;
  gap: 18px;
}

.device-detail-hero,
.device-detail-card {
  border-radius: 24px;
  border: 1px solid rgba(173, 193, 214, 0.14);
  background: linear-gradient(180deg, rgba(16, 31, 46, 0.9), rgba(10, 22, 33, 0.96));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.03), 0 20px 40px rgba(2, 10, 16, 0.24);
}

.device-detail-hero,
.device-detail-card {
  padding: 22px 24px;
}

.device-detail-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.device-detail-kicker,
.device-detail-card__eyebrow {
  margin: 0 0 8px;
  color: #86a9b3;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.device-detail-hero h2,
.device-detail-card h3 {
  margin: 0;
  color: #edf4f7;
}

.device-detail-subtitle {
  margin: 10px 0 0;
  max-width: 820px;
  color: #afc0cb;
  line-height: 1.8;
}

.device-detail-grid {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.device-detail-card--wide {
  grid-column: 1 / -1;
}

.device-detail-card dl {
  margin: 18px 0 0;
  display: grid;
  gap: 14px;
}

.device-detail-card dl div {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 16px;
  border: 1px solid rgba(173, 193, 214, 0.1);
  background: rgba(255, 255, 255, 0.03);
}

.device-detail-card dt {
  color: #8197a5;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.device-detail-card dd {
  margin: 0;
  color: #edf4f7;
  font-size: 15px;
  line-height: 1.7;
}

.device-detail-card--empty {
  display: grid;
  place-items: center;
  min-height: 220px;
}

@media (max-width: 960px) {
  .device-detail-hero {
    flex-direction: column;
  }

  .device-detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
