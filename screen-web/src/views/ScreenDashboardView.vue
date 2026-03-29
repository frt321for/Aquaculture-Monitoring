<template>
  <div class="screen-shell">
    <header class="screen-header hud-panel">
      <div>
        <p class="screen-kicker">LIVE MONITORING</p>
        <h1>智慧水产养殖监控与联动平台</h1>
        <p class="screen-subtitle">统一大屏骨架已建立，后续接入实时遥测、告警滚动、设备态势和控制回显。</p>
      </div>
      <div class="screen-header__meta">
        <span>模式：SIMULATION</span>
        <span>链路：LOCAL → SSH → SERVER</span>
      </div>
    </header>

    <section class="screen-grid screen-grid--metrics">
      <article class="hud-panel metric-card" v-for="item in metrics" :key="item.label">
        <p>{{ item.label }}</p>
        <strong>{{ item.value }}</strong>
        <span>{{ item.description }}</span>
      </article>
    </section>

    <section class="screen-grid screen-grid--main">
      <article class="hud-panel chart-panel">
        <div class="panel-heading">
          <h2>遥测趋势</h2>
          <span>待接入 ECharts 实时曲线</span>
        </div>
        <div class="chart-placeholder"></div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>告警滚动</h2>
          <span>实时状态流</span>
        </div>
        <ul class="event-list">
          <li v-for="item in alerts" :key="item.title">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>

      <article class="hud-panel topology-panel">
        <div class="panel-heading">
          <h2>区域池塘拓扑</h2>
          <span>待接入区域、池塘与设备联动视图</span>
        </div>
        <div class="topology-placeholder">
          <div class="topology-node">区域 A</div>
          <div class="topology-node">区域 B</div>
          <div class="topology-node">区域 C</div>
        </div>
      </article>

      <article class="hud-panel side-panel">
        <div class="panel-heading">
          <h2>最近控制</h2>
          <span>命令回执时间线</span>
        </div>
        <ul class="event-list">
          <li v-for="item in controls" :key="item.title">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </li>
        </ul>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
const metrics = [
  { label: '在线设备', value: '36', description: '固定模型总设备数' },
  { label: '活跃告警', value: '05', description: '待接入告警流' },
  { label: '遥测频率', value: '10s', description: '传感器上报周期' },
  { label: '控制闭环', value: 'Ready', description: '待接入命令回执' }
];

const alerts = [
  { title: '溶氧偏低', description: '区域 A / 池塘 01 / 持续 03:12' },
  { title: '水温突刺', description: '区域 B / 池塘 02 / 需要复核' },
  { title: '设备离线', description: '区域 C / 增氧机 03 / 心跳超时' }
];

const controls = [
  { title: '增氧机开启', description: '命令待回执 / 目标池塘 A-01' },
  { title: '水泵停机', description: '计划联动 / 规则触发' },
  { title: '投饵机执行', description: '等待设备结果反馈' }
];
</script>
