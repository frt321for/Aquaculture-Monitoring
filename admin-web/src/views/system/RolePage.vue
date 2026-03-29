<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface RoleRecord { id: number; roleCode: string; roleName: string; permissionCodes: string[]; }
const records = ref<RoleRecord[]>([]);
const loading = ref(false);
async function loadRoles() {
  loading.value = true;
  try { const response = await request<{ data: RoleRecord[] }>('/api/system/manage/roles'); records.value = response.data; } finally { loading.value = false; }
}
onMounted(loadRoles);
</script>
<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero"><div><p class="page-placeholder__label">真实接口</p><h2>角色权限</h2><p>当前页面已接入 `/api/system/manage/roles`。</p></div><el-button type="primary" :loading="loading" @click="loadRoles">刷新角色</el-button></div>
    <section class="placeholder-card"><el-table v-loading="loading" :data="records" stripe><el-table-column prop="roleCode" label="角色编码" min-width="140" /><el-table-column prop="roleName" label="角色名称" min-width="140" /><el-table-column label="权限点" min-width="320"><template #default="scope">{{ scope.row.permissionCodes.join(', ') }}</template></el-table-column></el-table></section>
  </div>
</template>
