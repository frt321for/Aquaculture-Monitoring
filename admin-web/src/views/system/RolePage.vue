<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { request } from '@/services/http';

interface RoleRecord {
  id: number;
  roleCode: string;
  roleName: string;
  permissionCodes: string[];
}

const records = ref<RoleRecord[]>([]);
const loading = ref(false);
const errorMessage = ref('');
const summary = computed(() => ({
  total: records.value.length,
  permissions: new Set(records.value.flatMap((item) => item.permissionCodes)).size
}));

async function loadRoles() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await request<{ data: RoleRecord[] }>('/api/system/manage/roles');
    records.value = response.data;
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载角色数据失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadRoles);
</script>

<template>
  <div class="gov-page">
    <section class="gov-hero">
      <div>
        <p class="gov-kicker">Governance</p>
        <h2>角色权限</h2>
        <p class="gov-subtitle">集中查看平台内置角色、权限编码以及 RBAC 授权边界，便于后续补充页面级权限映射。</p>
      </div>
      <div class="gov-actions">
        <el-button type="primary" :loading="loading" @click="loadRoles">刷新角色</el-button>
      </div>
    </section>

    <section class="gov-summary gov-summary--triple">
      <article><span>角色总数</span><strong>{{ summary.total }}</strong></article>
      <article><span>权限编码</span><strong>{{ summary.permissions }}</strong></article>
      <article><span>授权模型</span><strong>RBAC</strong></article>
    </section>

    <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" />

    <section class="gov-panel">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="roleCode" label="角色编码" min-width="160" />
        <el-table-column prop="roleName" label="角色名称" min-width="160" />
        <el-table-column label="权限集合" min-width="420">
          <template #default="scope">
            <div class="chip-wrap">
              <el-tag v-for="item in scope.row.permissionCodes" :key="item" effect="plain">{{ item }}</el-tag>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.chip-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
