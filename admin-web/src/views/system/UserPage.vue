<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface UserRecord {
  id: number;
  username: string;
  displayName: string;
  status: string;
}

const records = ref<UserRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');
const summary = computed(() => ({
  total: records.value.length,
  enabled: records.value.filter((item) => item.status === 'ENABLED').length,
  disabled: records.value.filter((item) => item.status !== 'ENABLED').length
}));

async function loadUsers() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<{ data: UserRecord[] }>('/api/system/manage/users');
    records.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载用户数据失败';
  } finally {
    loading.value = false;
  }
}

function statusTagType(status: string) {
  return status === 'ENABLED' ? 'success' : 'info';
}

onMounted(loadUsers);
</script>

<template>
  <div class="gov-page">
    <section class="gov-hero">
      <div>
        <p class="gov-kicker">Governance</p>
        <h2>用户管理</h2>
        <p class="gov-subtitle">集中查看平台用户、账号状态和当前治理域内的身份配置。</p>
      </div>
      <div class="gov-actions">
        <el-button type="primary" :loading="loading" @click="loadUsers">刷新用户</el-button>
      </div>
    </section>

    <section class="gov-summary gov-summary--triple">
      <article><span>用户总数</span><strong>{{ summary.total }}</strong></article>
      <article><span>启用账号</span><strong>{{ summary.enabled }}</strong></article>
      <article><span>禁用账号</span><strong>{{ summary.disabled }}</strong></article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="gov-panel">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="displayName" label="显示名" min-width="180" />
        <el-table-column label="状态" min-width="110">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
