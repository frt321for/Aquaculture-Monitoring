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
    errorMessage.value = error instanceof Error ? error.message : '登录失败，请检查账号或网络状态';
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="login-intro">
        <p class="login-kicker">Aqua Control Suite</p>
        <h1>智慧水产养殖监控与联动平台</h1>
        <p class="login-description">
          面向区域、池塘、设备、遥测、告警与控制闭环的一体化运营后台，
          将实时态势、规则联动与审计追踪汇聚到同一套高密度控制室视图。
        </p>

        <div class="login-storyboard">
          <article>
            <span>01</span>
            <div>
              <strong>实时态势</strong>
              <p>统一查看区域、池塘、设备与运行指标，快速识别异常波动。</p>
            </div>
          </article>
          <article>
            <span>02</span>
            <div>
              <strong>规则联动</strong>
              <p>围绕阈值、持续时长、冷却时间与控制动作形成闭环响应。</p>
            </div>
          </article>
          <article>
            <span>03</span>
            <div>
              <strong>审计追踪</strong>
              <p>所有关键操作、命令回执和告警流转都有记录可查、有据可依。</p>
            </div>
          </article>
        </div>
      </section>

      <section class="login-panel">
        <div class="login-panel__header">
          <p class="login-kicker">Access Control</p>
          <h2>登录平台</h2>
          <p class="login-description">请输入平台账号，进入统一控制台。</p>
        </div>

        <el-alert v-if="errorMessage" type="error" :closable="false" :title="errorMessage" style="margin-bottom: 16px" />

        <el-form label-position="top" class="login-form" @submit.prevent="handleLogin">
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" placeholder="请输入密码" type="password" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-button class="login-button" type="primary" size="large" :loading="loading" @click="handleLogin">进入后台</el-button>
        </el-form>

        <div class="login-hint-card">
          <div>
            <span>默认账号</span>
            <strong>admin / Admin@123456</strong>
          </div>
          <div>
            <span>当前模式</span>
            <strong>本地开发联调</strong>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>
