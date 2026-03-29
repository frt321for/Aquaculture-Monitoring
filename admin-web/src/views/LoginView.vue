<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const authStore = useAuthStore();
const loading = ref(false);
const form = ref({
  username: 'admin',
  password: 'Admin@123456'
});
const errorMessage = ref('');

async function handleLogin() {
  loading.value = true;
  errorMessage.value = '';
  try {
    await authStore.login(form.value.username, form.value.password);
    await router.push('/overview');
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败';
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-panel">
      <div>
        <p class="login-kicker">智慧水产养殖监控与联动平台</p>
        <h1>管理后台登录</h1>
        <p class="login-description">当前为阶段骨架页面，后续接入 JWT 双令牌登录与 RBAC。</p>
      </div>

      <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" style="margin-bottom: 16px" />

      <el-form label-position="top" @submit.prevent="handleLogin">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" placeholder="请输入密码" type="password" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button class="login-button" type="primary" size="large" :loading="loading" @click="handleLogin">登录</el-button>
      </el-form>
    </div>
  </div>
</template>
