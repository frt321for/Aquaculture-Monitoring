<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { request } from '@/services/http';

interface RuleRecord {
  id: number;
  ruleCode: string;
  ruleName: string;
  metricCode: string;
  operatorCode: string;
  thresholdValue: number;
  durationSeconds: number;
  cooldownSeconds: number;
  actionCommand: string;
  status: string;
  remark: string | null;
}

interface RuleFormModel {
  ruleCode: string;
  ruleName: string;
  metricCode: string;
  operatorCode: string;
  thresholdValue: number;
  durationSeconds: number;
  cooldownSeconds: number;
  actionCommand: string;
  status: string;
  remark: string;
}

const records = ref<RuleRecord[]>([]);
const loading = ref(false);
const saving = ref(false);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = ref<RuleFormModel>(createDefaultForm());

const metricOptions = [
  { label: '溶氧', value: 'DISSOLVED_OXYGEN' },
  { label: 'pH', value: 'PH' },
  { label: '水温', value: 'WATER_TEMPERATURE' }
];
const operatorOptions = [
  { label: '大于', value: 'GT' },
  { label: '小于', value: 'LT' },
  { label: '大于等于', value: 'GE' },
  { label: '小于等于', value: 'LE' }
];
const actionOptions = [
  { label: '只读/告警', value: 'READ' },
  { label: '启动设备', value: 'START' },
  { label: '停止设备', value: 'STOP' }
];

const metricLabelMap: Record<string, string> = {
  DISSOLVED_OXYGEN: '溶氧',
  PH: 'pH',
  WATER_TEMPERATURE: '水温'
};

const operatorLabelMap: Record<string, string> = {
  GT: '大于',
  LT: '小于',
  GE: '大于等于',
  LE: '小于等于'
};

const actionLabelMap: Record<string, string> = {
  READ: '只读/告警',
  START: '启动设备',
  STOP: '停止设备'
};

const dialogTitle = computed(() => (editingId.value == null ? '新建规则' : '编辑规则'));

function looksCorrupted(value: string | null | undefined) {
  return !value || /\?{2,}|�/.test(value) || /^UI/.test(value);
}

function inferRuleName(record: Pick<RuleRecord, 'metricCode' | 'actionCommand'>) {
  const metricCode = String(record.metricCode).toUpperCase();
  if (metricCode.includes('DISSOLVED_OXYGEN') && record.actionCommand === 'START') {
    return '溶氧过低联动增氧';
  }
  if (metricCode.includes('WATER_TEMPERATURE')) {
    return '水温过高预警';
  }
  if (metricCode.includes('PH')) {
    return 'pH 偏高预警';
  }
  return '阈值联动规则';
}

function normalizeText(value: string | null | undefined, fallback = '') {
  const cleaned = String(value ?? '')
    .replace(/\?+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
  return cleaned || fallback;
}

function normalizeRemark(value: string | null | undefined) {
  const normalized = normalizeText(value, '默认规则样例');
  if (/ui regression smoke/i.test(normalized)) {
    return '联调回归样例';
  }
  if (/smoke-updated/i.test(normalized)) {
    return '联调烟测更新';
  }
  return normalized;
}

const displayRecords = computed(() => records.value.map((record) => ({
  ...record,
  displayRuleName: looksCorrupted(record.ruleName) ? inferRuleName(record) : record.ruleName,
  displayMetricName: metricLabelMap[record.metricCode] ?? record.metricCode,
  displayOperatorLabel: operatorLabelMap[record.operatorCode] ?? record.operatorCode,
  displayActionLabel: actionLabelMap[record.actionCommand] ?? record.actionCommand,
  displayRemark: normalizeRemark(record.remark)
})));

function createDefaultForm(): RuleFormModel {
  return {
    ruleCode: '',
    ruleName: '',
    metricCode: 'DISSOLVED_OXYGEN',
    operatorCode: 'LT',
    thresholdValue: 6,
    durationSeconds: 60,
    cooldownSeconds: 300,
    actionCommand: 'START',
    status: 'ENABLED',
    remark: ''
  };
}

function fillForm(record: RuleRecord) {
  form.value = {
    ruleCode: record.ruleCode,
    ruleName: looksCorrupted(record.ruleName) ? inferRuleName(record) : record.ruleName,
    metricCode: record.metricCode,
    operatorCode: record.operatorCode,
    thresholdValue: Number(record.thresholdValue),
    durationSeconds: record.durationSeconds,
    cooldownSeconds: record.cooldownSeconds,
    actionCommand: record.actionCommand,
    status: record.status,
    remark: normalizeText(record.remark)
  };
}

async function loadRules() {
  loading.value = true;
  try {
    const response = await request<{ data: RuleRecord[] }>('/api/rules/thresholds');
    records.value = response.data;
  } finally {
    loading.value = false;
  }
}

function openCreateDialog() {
  editingId.value = null;
  form.value = createDefaultForm();
  dialogVisible.value = true;
}

function openEditDialog(record: RuleRecord) {
  editingId.value = record.id;
  fillForm(record);
  dialogVisible.value = true;
}

async function submitRule() {
  saving.value = true;
  try {
    const payload = {
      ...form.value,
      remark: form.value.remark.trim() || null
    };
    if (editingId.value == null) {
      await request<{ data: RuleRecord }>('/api/rules/thresholds', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      ElMessage.success('规则创建成功');
    } else {
      await request<{ data: RuleRecord }>(`/api/rules/thresholds/${editingId.value}`, {
        method: 'PUT',
        body: JSON.stringify(payload)
      });
      ElMessage.success('规则更新成功');
    }
    dialogVisible.value = false;
    await loadRules();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '规则保存失败');
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(record: RuleRecord) {
  const targetStatus = record.status === 'ENABLED' ? 'DISABLED' : 'ENABLED';
  const targetStatusLabel = targetStatus === 'ENABLED' ? '启用' : '停用';
  try {
    await ElMessageBox.confirm(
      `确定将规则「${record.ruleName}」切换为${targetStatusLabel}吗？`,
      '变更规则状态',
      { type: 'warning' }
    );
    await request<{ data: RuleRecord }>(`/api/rules/thresholds/${record.id}`, {
      method: 'PUT',
      body: JSON.stringify({
        ruleCode: record.ruleCode,
        ruleName: record.ruleName,
        metricCode: record.metricCode,
        operatorCode: record.operatorCode,
        thresholdValue: record.thresholdValue,
        durationSeconds: record.durationSeconds,
        cooldownSeconds: record.cooldownSeconds,
        actionCommand: record.actionCommand,
        status: targetStatus,
        remark: record.remark
      })
    });
    ElMessage.success('规则状态更新成功');
    await loadRules();
  } catch (error) {
    if (error === 'cancel') {
      return;
    }
    ElMessage.error(error instanceof Error ? error.message : '规则状态更新失败');
  }
}

function statusTagType(status: string) {
  return status === 'ENABLED' ? 'success' : 'info';
}

function statusLabel(status: string) {
  return status === 'ENABLED' ? '启用' : '停用';
}

onMounted(loadRules);
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">真实接口</p>
        <h2>规则管理</h2>
        <p>当前页面已接入 `/api/rules/thresholds`，支持查看、创建、编辑和启停阈值规则。</p>
      </div>
      <div class="page-placeholder__hero-actions">
        <el-button type="primary" plain @click="openCreateDialog">新建规则</el-button>
        <el-button type="primary" :loading="loading" @click="loadRules">刷新规则</el-button>
      </div>
    </div>

    <section class="placeholder-card placeholder-card--table rule-table-card">
      <el-table v-loading="loading" :data="displayRecords" stripe table-layout="auto" class="rule-table">
        <el-table-column prop="ruleCode" label="规则编码" min-width="150" show-overflow-tooltip />
        <el-table-column prop="displayRuleName" label="规则名称" min-width="180" />
        <el-table-column prop="displayMetricName" label="指标" min-width="120" />
        <el-table-column prop="displayOperatorLabel" label="比较符" min-width="100" />
        <el-table-column prop="thresholdValue" label="阈值" min-width="90" />
        <el-table-column prop="durationSeconds" label="持续时长" min-width="100" />
        <el-table-column prop="cooldownSeconds" label="冷却时长" min-width="100" />
        <el-table-column prop="displayActionLabel" label="动作命令" min-width="120" />
        <el-table-column label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="displayRemark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" min-width="130" align="left">
          <template #default="scope">
            <div class="rule-actions">
              <el-button link type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
              <el-button link :type="scope.row.status === 'ENABLED' ? 'warning' : 'success'" @click="toggleStatus(scope.row)">
                {{ scope.row.status === 'ENABLED' ? '停用' : '启用' }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="640px">
      <el-form label-width="110px">
        <el-form-item label="规则编码">
          <el-input v-model="form.ruleCode" placeholder="例：RULE-DO-LOW" />
        </el-form-item>
        <el-form-item label="规则名称">
          <el-input v-model="form.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="指标编码">
          <el-select v-model="form.metricCode" style="width: 100%;">
            <el-option v-for="item in metricOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="比较符">
          <el-select v-model="form.operatorCode" style="width: 100%;">
            <el-option v-for="item in operatorOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="阈值">
          <el-input-number v-model="form.thresholdValue" :min="0" :precision="2" :step="0.1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="持续时长">
          <el-input-number v-model="form.durationSeconds" :min="0" :step="10" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="冷却时长">
          <el-input-number v-model="form.cooldownSeconds" :min="0" :step="10" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="动作命令">
          <el-select v-model="form.actionCommand" style="width: 100%;">
            <el-option v-for="item in actionOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则状态">
          <el-radio-group v-model="form.status">
            <el-radio-button label="ENABLED">启用</el-radio-button>
            <el-radio-button label="DISABLED">停用</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入规则备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.rule-table-card {
  overflow: visible;
}

.rule-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.rule-table :deep(.cell) {
  word-break: break-word;
}
</style>
