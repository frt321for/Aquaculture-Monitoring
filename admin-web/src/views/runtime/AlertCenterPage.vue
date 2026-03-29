<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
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
  detail: string | null;
}

const records = ref<AlertRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');
const statusFilter = ref('');
const actionLoadingId = ref<number | null>(null);
const detailVisible = ref(false);
const currentAlert = ref<(AlertRecord & { displayTitle: string; displayDetail: string }) | null>(null);

const statusOptions = [
  { label: '全部状态', value: '' },
  { label: 'ACTIVE', value: 'ACTIVE' },
  { label: 'ACKNOWLEDGED', value: 'ACKNOWLEDGED' },
  { label: 'RECOVERED', value: 'RECOVERED' },
  { label: 'CLOSED', value: 'CLOSED' }
];

const summary = computed(() => ({
  total: records.value.length,
  active: records.value.filter((item) => item.alertStatus === 'ACTIVE').length,
  high: records.value.filter((item) => item.alertLevel === 'ERROR').length
}));

function looksCorrupted(value: string | null | undefined) {
  return !value || /\?{2,}|�/.test(value) || /^UI/.test(value);
}

function normalizeText(value: string | null | undefined, fallback: string) {
  const cleaned = String(value ?? '')
    .replace(/\?+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
  return cleaned || fallback;
}

function inferAlertTitle(record: AlertRecord) {
  const metricCode = String(record.metricCode ?? '').toUpperCase();
  if (metricCode.includes('DISSOLVED_OXYGEN')) {
    return '溶氧过低联动增氧';
  }
  if (metricCode.includes('WATER_TEMPERATURE')) {
    return '水温过高预警';
  }
  if (metricCode.includes('PH')) {
    return 'pH 偏高预警';
  }
  return '指标异常告警';
}

const displayRecords = computed(() => records.value.map((record) => ({
  ...record,
  displayTitle: looksCorrupted(record.alertTitle) ? inferAlertTitle(record) : record.alertTitle,
  displayDetail: looksCorrupted(record.detail)
    ? `规则 ${record.ruleCode ?? '--'} 触发告警，请检查设备 ${record.deviceKey} 当前状态。`
    : normalizeText(record.detail, `规则 ${record.ruleCode ?? '--'} 触发告警，请检查设备 ${record.deviceKey} 当前状态。`)
})));

async function loadAlerts() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const query = statusFilter.value
      ? `?status=${statusFilter.value}&pageNo=1&pageSize=50`
      : '?pageNo=1&pageSize=50';
    const response = await request<{ data: { records: AlertRecord[] } }>(`/api/alerts${query}`);
    records.value = response.data.records;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载告警列表失败';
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
    ElMessage.error(error instanceof Error ? error.message : '告警确认失败');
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
    ElMessage.error(error instanceof Error ? error.message : '告警关闭失败');
  } finally {
    actionLoadingId.value = null;
  }
}

function openDetail(record: AlertRecord & { displayTitle: string; displayDetail: string }) {
  currentAlert.value = record;
  detailVisible.value = true;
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
  <div class="gov-page">
    <section class="gov-hero">
      <div>
        <p class="gov-kicker">Alert Center</p>
        <h2>告警中心</h2>
        <p class="gov-subtitle">
          统一查看告警状态、来源设备、触发时间与处置动作，确保异常从发现到关闭都可追踪。
        </p>
      </div>
      <div class="gov-actions">
        <el-select v-model="statusFilter" style="width: 180px" placeholder="筛选状态" @change="loadAlerts">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="loadAlerts">刷新告警</el-button>
      </div>
    </section>

    <section class="gov-summary gov-summary--triple">
      <article>
        <span>告警总数</span>
        <strong>{{ summary.total }}</strong>
      </article>
      <article>
        <span>活跃告警</span>
        <strong>{{ summary.active }}</strong>
      </article>
      <article>
        <span>高优先级</span>
        <strong>{{ summary.high }}</strong>
      </article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="gov-panel">
      <el-table v-loading="loading" :data="displayRecords" stripe row-key="id">
        <el-table-column prop="displayTitle" label="告警标题" min-width="180" />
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
        <el-table-column prop="deviceKey" label="设备标识" min-width="130" />
        <el-table-column prop="currentValue" label="当前值" min-width="120" />
        <el-table-column prop="lastTriggeredAt" label="最近触发" min-width="180" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="scope">
            <div class="alert-actions">
              <el-button link type="info" @click="openDetail(scope.row)">详情</el-button>
              <el-button
                v-if="scope.row.alertStatus === 'ACTIVE'"
                link
                type="primary"
                :loading="actionLoadingId === scope.row.id"
                @click="acknowledge(scope.row)"
              >
                确认
              </el-button>
              <el-button
                v-if="scope.row.alertStatus !== 'CLOSED'"
                link
                type="warning"
                :loading="actionLoadingId === scope.row.id"
                @click="closeAlert(scope.row)"
              >
                关闭
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-drawer v-model="detailVisible" title="告警详情" size="420px">
      <div v-if="currentAlert" class="alert-detail-grid">
        <div><span>告警标题</span><strong>{{ currentAlert.displayTitle }}</strong></div>
        <div><span>级别</span><strong>{{ currentAlert.alertLevel }}</strong></div>
        <div><span>状态</span><strong>{{ currentAlert.alertStatus }}</strong></div>
        <div><span>来源类型</span><strong>{{ currentAlert.sourceType }}</strong></div>
        <div><span>区域</span><strong>{{ currentAlert.areaCode || '--' }}</strong></div>
        <div><span>池塘</span><strong>{{ currentAlert.pondCode || '--' }}</strong></div>
        <div><span>设备标识</span><strong>{{ currentAlert.deviceKey }}</strong></div>
        <div><span>当前值</span><strong>{{ currentAlert.currentValue }}</strong></div>
        <div><span>首次触发</span><strong>{{ currentAlert.firstTriggeredAt }}</strong></div>
        <div><span>最近触发</span><strong>{{ currentAlert.lastTriggeredAt }}</strong></div>
        <div class="alert-detail-grid__wide"><span>详情说明</span><strong>{{ currentAlert.displayDetail }}</strong></div>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.gov-page {
  display: grid;
  gap: 18px;
}

.gov-hero,
.gov-panel,
.gov-summary article {
  border-radius: 24px;
  border: 1px solid rgba(205, 223, 233, 0.12);
  background: linear-gradient(180deg, rgba(18, 34, 50, 0.88), rgba(10, 22, 33, 0.94));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.03), inset 0 0 0 1px rgba(108, 141, 130, 0.05), 0 20px 40px rgba(2, 10, 16, 0.24);
}

.gov-hero,
.gov-panel {
  padding: 22px 24px;
}

.gov-hero {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.gov-kicker {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #86a9b3;
}

.gov-hero h2 {
  margin: 0;
  color: #edf4f7;
}

.gov-subtitle {
  margin: 10px 0 0;
  color: #afc0cb;
  line-height: 1.8;
  max-width: 820px;
}

.gov-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.alert-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.alert-detail-grid {
  display: grid;
  gap: 14px;
}

.alert-detail-grid div {
  display: grid;
  gap: 6px;
  padding: 12px 14px;
  border-radius: 14px;
  border: 1px solid rgba(205, 223, 233, 0.08);
  background: rgba(255, 255, 255, 0.03);
}

.alert-detail-grid span {
  color: #8197a5;
  font-size: 12px;
}

.alert-detail-grid strong {
  color: #edf4f7;
  line-height: 1.7;
}

.alert-detail-grid__wide {
  grid-column: 1 / -1;
}

.gov-summary {
  display: grid;
  gap: 18px;
}

.gov-summary--triple {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.gov-summary article {
  padding: 20px 22px;
}

.gov-summary span {
  display: block;
  color: #8197a5;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.gov-summary strong {
  display: block;
  margin-top: 14px;
  font-size: 36px;
  font-family: 'JetBrains Mono', monospace;
  color: #edf4f7;
}

:deep(.el-select__wrapper),
:deep(.el-input__wrapper) {
  background: rgba(9, 18, 30, 0.92);
  box-shadow: none;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-border-color: rgba(205, 223, 233, 0.08);
  --el-table-header-bg-color: rgba(255, 255, 255, 0.02);
  --el-table-header-text-color: #afc0cb;
  --el-table-text-color: #edf4f7;
  --el-table-row-hover-bg-color: rgba(108, 141, 130, 0.08);
}

:deep(.el-table th.el-table__cell) {
  background: rgba(10, 23, 36, 0.94) !important;
}

:deep(.el-table tr),
:deep(.el-table td.el-table__cell),
:deep(.el-table__expanded-cell) {
  background: transparent !important;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(255, 255, 255, 0.03) !important;
}

:deep(.el-table__body tr:hover > td.el-table__cell) {
  background: rgba(108, 141, 130, 0.08) !important;
}

@media (max-width: 1080px) {
  .gov-hero {
    flex-direction: column;
  }

  .gov-summary--triple {
    grid-template-columns: 1fr;
  }
}
</style>
