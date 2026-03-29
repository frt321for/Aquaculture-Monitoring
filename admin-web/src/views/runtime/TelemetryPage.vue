<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { request } from '@/services/http';

interface TelemetryRecord {
  deviceKey: string;
  metricCode: string;
  metricName: string;
  metricValue: number;
  metricUnit: string | null;
  quality: string | null;
  areaCode: string;
  pondCode: string;
  collectedAt: string;
}

const records = ref<TelemetryRecord[]>([]);
const total = ref(0);
const loading = ref(false);
const errorMessage = ref('');
const filters = reactive({
  deviceKey: '',
  metricCode: '',
  areaCode: '',
  pondCode: '',
  pageNo: 1,
  pageSize: 20
});

const summary = computed(() => {
  const metrics = new Set(records.value.map((item) => item.metricCode));
  return {
    count: records.value.length,
    metrics: metrics.size,
    latest: records.value[0]?.collectedAt ?? '--'
  };
});

const metricLabelMap: Record<string, string> = {
  DISSOLVED_OXYGEN: '溶氧',
  PH: 'pH',
  WATER_TEMPERATURE: '水温'
};

const qualityLabelMap: Record<string, string> = {
  GOOD: '良好',
  BAD: '异常',
  UNKNOWN: '未知'
};

async function loadTelemetry() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const params = new URLSearchParams({
      pageNo: String(filters.pageNo),
      pageSize: String(filters.pageSize)
    });
    if (filters.deviceKey) params.set('deviceKey', filters.deviceKey);
    if (filters.metricCode) params.set('metricCode', filters.metricCode);
    if (filters.areaCode) params.set('areaCode', filters.areaCode);
    if (filters.pondCode) params.set('pondCode', filters.pondCode);

    const response = await request<{ data: { records: TelemetryRecord[]; total: number } }>(
      '/api/telemetry/records?' + params.toString()
    );
    records.value = response.data.records;
    total.value = response.data.total;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载遥测记录失败';
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  filters.pageNo = 1;
  loadTelemetry();
}

function handleReset() {
  filters.deviceKey = '';
  filters.metricCode = '';
  filters.areaCode = '';
  filters.pondCode = '';
  filters.pageNo = 1;
  loadTelemetry();
}

function handlePageChange(page: number) {
  filters.pageNo = page;
  loadTelemetry();
}

function qualityTagType(quality: string | null) {
  if (quality === 'GOOD') return 'success';
  if (quality === 'BAD') return 'danger';
  return 'info';
}

function resolveMetricLabel(metricName: string, metricCode: string) {
  if (metricName && metricName !== metricCode) {
    return metricName;
  }
  return metricLabelMap[metricCode] ?? metricCode;
}

function resolveQualityLabel(quality: string | null) {
  if (!quality) {
    return qualityLabelMap.UNKNOWN;
  }
  return qualityLabelMap[quality] ?? quality;
}

function formatMetricValue(value: number) {
  return Number(value).toFixed(2).replace(/\.00$/, '');
}

function formatCollectedAt(value: string) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  }).format(date);
}

onMounted(loadTelemetry);
</script>

<template>
  <div class="telemetry-page">
    <section class="telemetry-hero">
      <div>
        <p class="telemetry-kicker">Telemetry Stream</p>
        <h2>实时数据</h2>
        <p class="telemetry-subtitle">
          查看遥测记录、质量标记、所属区域与池塘信息，快速判断上报链路是否稳定、数据是否连续。
        </p>
      </div>
      <div class="telemetry-hero__actions">
        <el-button type="primary" :loading="loading" @click="loadTelemetry">刷新数据</el-button>
      </div>
    </section>

    <section class="telemetry-summary-grid">
      <article class="telemetry-summary-card">
        <span>当前页记录</span>
        <strong>{{ summary.count }}</strong>
      </article>
      <article class="telemetry-summary-card">
        <span>指标种类</span>
        <strong>{{ summary.metrics }}</strong>
      </article>
      <article class="telemetry-summary-card">
        <span>最近采集</span>
        <strong class="telemetry-summary-card__text">{{ summary.latest }}</strong>
      </article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="telemetry-panel telemetry-panel--filters">
      <div class="telemetry-filter-grid">
        <el-input v-model="filters.deviceKey" placeholder="设备标识" clearable @keyup.enter="handleSearch" />
        <el-input v-model="filters.metricCode" placeholder="指标编码" clearable @keyup.enter="handleSearch" />
        <el-input v-model="filters.areaCode" placeholder="区域编码" clearable @keyup.enter="handleSearch" />
        <el-input v-model="filters.pondCode" placeholder="池塘编码" clearable @keyup.enter="handleSearch" />
        <div class="telemetry-actions">
          <el-button @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>
    </section>

    <section class="telemetry-panel">
      <div class="telemetry-panel__header">
        <div>
          <span class="telemetry-panel__eyebrow">Live Records</span>
          <h3>遥测记录</h3>
        </div>
        <span class="telemetry-panel__meta">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="records" stripe class="telemetry-table">
        <el-table-column prop="deviceKey" label="设备标识" min-width="140" />
        <el-table-column label="指标" min-width="180">
          <template #default="scope">
            <div class="telemetry-metric-cell">
              <strong>{{ resolveMetricLabel(scope.row.metricName, scope.row.metricCode) }}</strong>
              <span>{{ scope.row.metricCode }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数值" min-width="120">
          <template #default="scope">
            <div class="telemetry-value-cell">
              <strong>{{ formatMetricValue(scope.row.metricValue) }}</strong>
              <span>{{ scope.row.metricUnit || '--' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="areaCode" label="区域" min-width="110" />
        <el-table-column prop="pondCode" label="池塘" min-width="110" />
        <el-table-column label="质量" min-width="110">
          <template #default="scope">
            <el-tag :type="qualityTagType(scope.row.quality)" effect="light">
              {{ resolveQualityLabel(scope.row.quality) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="采集时间" min-width="180">
          <template #default="scope">
            {{ formatCollectedAt(scope.row.collectedAt) }}
          </template>
        </el-table-column>
      </el-table>

      <div class="telemetry-pagination">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :current-page="filters.pageNo"
          :page-size="filters.pageSize"
          @current-change="handlePageChange"
        />
      </div>
    </section>
  </div>
</template>

<style scoped>
.telemetry-page {
  display: grid;
  gap: 18px;
}

.telemetry-hero,
.telemetry-panel,
.telemetry-summary-card {
  border-radius: 24px;
  border: 1px solid rgba(173, 193, 214, 0.14);
  background: linear-gradient(180deg, rgba(16, 31, 46, 0.9), rgba(10, 22, 33, 0.96));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.03), 0 20px 40px rgba(2, 10, 16, 0.24);
}

.telemetry-hero,
.telemetry-panel {
  padding: 22px 24px;
}

.telemetry-hero {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.telemetry-kicker,
.telemetry-panel__eyebrow {
  margin: 0 0 8px;
  color: #86a9b3;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.telemetry-hero h2,
.telemetry-panel__header h3 {
  margin: 0;
  color: #edf4f7;
}

.telemetry-subtitle {
  margin: 10px 0 0;
  max-width: 880px;
  color: #afc0cb;
  line-height: 1.8;
}

.telemetry-summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.telemetry-summary-card {
  padding: 20px 22px;
}

.telemetry-summary-card span {
  display: block;
  color: #8197a5;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.telemetry-summary-card strong {
  display: block;
  margin-top: 14px;
  color: #edf4f7;
  font-size: 34px;
  font-family: 'JetBrains Mono', monospace;
}

.telemetry-summary-card__text {
  font-size: 20px !important;
  line-height: 1.5;
}

.telemetry-filter-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
}

.telemetry-actions {
  display: flex;
  gap: 10px;
}

.telemetry-panel__header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.telemetry-panel__meta {
  color: #8fa4b7;
  font-size: 13px;
}

.telemetry-metric-cell,
.telemetry-value-cell {
  display: grid;
  gap: 4px;
}

.telemetry-metric-cell strong,
.telemetry-value-cell strong {
  color: #edf4f7;
}

.telemetry-metric-cell span,
.telemetry-value-cell span {
  color: #8fa4b7;
  font-size: 12px;
}

.telemetry-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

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
  background: rgba(95, 183, 166, 0.08) !important;
}

@media (max-width: 1200px) {
  .telemetry-filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 960px) {
  .telemetry-hero,
  .telemetry-panel__header {
    flex-direction: column;
  }

  .telemetry-summary-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .telemetry-filter-grid {
    grid-template-columns: 1fr;
  }

  .telemetry-actions {
    flex-wrap: wrap;
  }
}
</style>
