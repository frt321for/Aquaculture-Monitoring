<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-title">智慧水产养殖监控与联动平台</div>
      <div class="login-subtitle">阶段 0 占位页：后续接入双令牌登录鉴权</div>
      <el-form label-position="top">
        <el-form-item label="账号">
          <el-input placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" class="full-width" @click="$router.push('/overview')">进入占位首页</el-button>
      </el-form>
    </div>
  </div>
</template>

