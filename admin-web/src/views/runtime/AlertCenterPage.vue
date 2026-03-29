<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { request } from '@/services/http';

interface AlertRecord {
  id: number;
  ruleCode: string | null;
  alertTitle: string;
  alertLevel: string;
  alertStatus: string;
  sourceType: string;
  areaCode: string | null;
  pondCode: string | null;
  deviceKey: string;
  metricCode: string | null;
  metricName: string | null;
  currentValue: string;
  firstTriggeredAt: string;
  lastTriggeredAt: string;
  acknowledgedAt: string | null;
  recoveredAt: string | null;
  closedAt: string | null;
  detail: string | null;
}

const records = ref<AlertRecord[]>([]);
const loading = ref(false);
const statusFilter = ref('');
const actionLoadingId = ref<number | null>(null);

const statusOptions = [
  { label: '全部状态', value: '' },
  { label: 'ACTIVE', value: 'ACTIVE' },
  { label: 'ACKNOWLEDGED', value: 'ACKNOWLEDGED' },
  { label: 'RECOVERED', value: 'RECOVERED' },
  { label: 'CLOSED', value: 'CLOSED' }
];

async function loadAlerts() {
  loading.value = true;
  try {
    const query = statusFilter.value ? `?status=${statusFilter.value}&pageNo=1&pageSize=50` : '?pageNo=1&pageSize=50';
    const response = await request<{ data: { records: AlertRecord[] } }>(`/api/alerts${query}`);
    records.value = response.data.records;
  } finally {
    loading.value = false;
  }
}

async function acknowledge(record: AlertRecord) {
  actionLoadingId.value = record.id;
  try {
    await request(`/api/alerts/${record.id}/acknowledge`, { method: 'POST' });
    ElMessage.success('告警已确认');
    await loadAlerts();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '确认告警失败');
  } finally {
    actionLoadingId.value = null;
  }
}

async function closeAlert(record: AlertRecord) {
  actionLoadingId.value = record.id;
  try {
    await request(`/api/alerts/${record.id}/close`, { method: 'POST' });
    ElMessage.success('告警已关闭');
    await loadAlerts();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '关闭告警失败');
  } finally {
    actionLoadingId.value = null;
  }
}

function statusTagType(status: string) {
  if (status === 'ACTIVE') return 'danger';
  if (status === 'ACKNOWLEDGED') return 'warning';
  if (status === 'RECOVERED') return 'success';
  return 'info';
}

function levelTagType(level: string) {
  return level === 'ERROR' ? 'danger' : 'warning';
}

onMounted(loadAlerts);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>告警中心</h2>
        <p>当前页面已接入状态化告警查询、确认和关闭接口，不再依赖纯快照推导。</p>
      </div>
      <div class="page-placeholder__actions">
        <el-select v-model="statusFilter" style="width: 180px" @change="loadAlerts">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="loadAlerts">刷新告警</el-button>
      </div>
    </div>

    <section class="placeholder-card">
      <el-table v-loading="loading" :data="records" stripe row-key="id">
        <el-table-column prop="alertTitle" label="告警标题" min-width="170" />
        <el-table-column label="级别" min-width="90">
          <template #default="scope">
            <el-tag :type="levelTagType(scope.row.alertLevel)">{{ scope.row.alertLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="130">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.alertStatus)">{{ scope.row.alertStatus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceType" label="来源" min-width="130" />
        <el-table-column prop="areaCode" label="区域" min-width="100" />
        <el-table-column prop="pondCode" label="池塘" min-width="100" />
        <el-table-column prop="deviceKey" label="设备" min-width="130" />
        <el-table-column prop="currentValue" label="当前值" min-width="120" />
        <el-table-column prop="firstTriggeredAt" label="首次触发" min-width="180" />
        <el-table-column prop="lastTriggeredAt" label="最近触发" min-width="180" />
        <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="scope">
            <el-space>
              <el-button
                v-if="scope.row.alertStatus === 'ACTIVE'"
                link
                type="primary"
                :loading="actionLoadingId === scope.row.id"
                @click="acknowledge(scope.row)"
              >确认</el-button>
              <el-button
                v-if="scope.row.alertStatus !== 'CLOSED'"
                link
                type="warning"
                :loading="actionLoadingId === scope.row.id"
                @click="closeAlert(scope.row)"
              >关闭</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.page-placeholder__actions {
  display: flex;
  gap: 12px;
}
</style>