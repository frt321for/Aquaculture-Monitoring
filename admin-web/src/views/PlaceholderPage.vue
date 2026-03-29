<template>
  <div class="page-grid">
    <section class="panel-card hero-panel">
      <div class="eyebrow">{{ route.meta.title }}</div>
      <h2 class="hero-title">{{ route.meta.description }}</h2>
      <p class="hero-copy">
        当前页面已完成路由、布局和信息骨架。后续会按“契约冻结 → API 接入 → 状态流转 → 浏览器回归”的顺序逐步完善。
      </p>
    </section>

    <section class="panel-card stats-panel">
      <div class="section-title">本页交付内容</div>
      <ul class="bullet-list">
        <li>统一筛选区 / 操作区 / 表格区 / 分页区结构</li>
        <li>统一表单行为与权限、审计、异常态占位</li>
        <li>为后续 API、日志和导出功能预留结构位置</li>
      </ul>
    </section>

    <section class="panel-card table-panel">
      <div class="section-title">预留区域</div>
      <div class="placeholder-table">
        <div class="placeholder-row" v-for="index in 5" :key="index">
          <span class="placeholder-cell large"></span>
          <span class="placeholder-cell"></span>
          <span class="placeholder-cell"></span>
          <span class="placeholder-cell short"></span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router';

const route = useRoute();
</script>

