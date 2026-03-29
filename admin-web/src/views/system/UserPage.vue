<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface UserRecord { id: number; username: string; displayName: string; status: string; }
const records = ref<UserRecord[]>([]);
const loading = ref(false);
async function loadUsers() {
  loading.value = true;
  try { const response = await request<{ data: UserRecord[] }>('/api/system/manage/users'); records.value = response.data; } finally { loading.value = false; }
}
onMounted(loadUsers);
</script>
<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero"><div><p class="page-placeholder__label">真实接口</p><h2>用户管理</h2><p>当前页面已接入 `/api/system/manage/users`。</p></div><el-button type="primary" :loading="loading" @click="loadUsers">刷新用户</el-button></div>
    <section class="placeholder-card"><el-table v-loading="loading" :data="records" stripe><el-table-column prop="username" label="用户名" min-width="120" /><el-table-column prop="displayName" label="显示名" min-width="140" /><el-table-column prop="status" label="状态" min-width="100" /></el-table></section>
  </div>
</template>
