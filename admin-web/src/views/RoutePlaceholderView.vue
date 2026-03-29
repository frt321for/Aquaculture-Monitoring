<script setup lang="ts">
defineProps<{
  title: string;
  description: string;
}>();
</script>

<template>
  <div class="page-placeholder">
    <div class="page-placeholder__hero">
      <div>
        <p class="page-placeholder__label">模块占位</p>
        <h2>{{ title }}</h2>
        <p>{{ description }}</p>
      </div>
      <el-button type="primary">等待接口接入</el-button>
    </div>

    <div class="placeholder-grid">
      <section class="placeholder-card">
        <h3>筛选区</h3>
        <p>固定保留关键字、状态、时间范围与业务维度筛选位。</p>
      </section>
      <section class="placeholder-card">
        <h3>主体内容</h3>
        <p>后续根据模块类型接入表格、图表、详情抽屉或控制面板。</p>
      </section>
      <section class="placeholder-card">
        <h3>联调关注点</h3>
        <p>本模块将按统一 API 契约、统一状态色和统一审计规则实现。</p>
      </section>
    </div>
  </div>
</template>
