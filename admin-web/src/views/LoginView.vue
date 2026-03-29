<template>
  <div class="login-page">
    <div class="login-panel">
      <div>
        <p class="login-kicker">智慧水产养殖监控与联动平台</p>
        <h1>管理后台登录</h1>
        <p class="login-description">当前为阶段骨架页面，后续接入 JWT 双令牌登录与 RBAC。</p>
      </div>

      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-button class="login-button" type="primary" size="large">登录</el-button>
      </el-form>
    </div>
  </div>
</template>
