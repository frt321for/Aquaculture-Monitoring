import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import AdminLayout from '@/layouts/AdminLayout.vue';
import LoginView from '@/views/LoginView.vue';
import RoutePlaceholderView from '@/views/RoutePlaceholderView.vue';
import OverviewPage from '@/views/overview/OverviewPage.vue';
import ManualControlPage from '@/views/control/ManualControlPage.vue';
import ControlLogPage from '@/views/control/ControlLogPage.vue';
import AreaPage from '@/views/masterdata/AreaPage.vue';
import PondPage from '@/views/masterdata/PondPage.vue';
import DevicePage from '@/views/masterdata/DevicePage.vue';
import DeviceDetailPage from '@/views/masterdata/DeviceDetailPage.vue';

type FeatureRoute = RouteRecordRaw & {
  meta: {
    title: string;
    description: string;
  };
};

export const featureRoutes: FeatureRoute[] = [
  { path: 'overview', name: 'overview', component: OverviewPage, meta: { title: '首页总览', description: '展示平台核心指标、告警摘要、设备状态与区域总览。' } },
  { path: 'areas', name: 'areas', component: AreaPage, meta: { title: '区域管理', description: '维护养殖区域主数据、负责人、边界和状态。' } },
  { path: 'ponds', name: 'ponds', component: PondPage, meta: { title: '养殖池管理', description: '维护池塘信息、水体参数范围与设备绑定关系。' } },
  { path: 'devices', name: 'devices', component: DevicePage, meta: { title: '设备管理', description: '统一管理传感器与执行器档案、状态和绑定。' } },
  { path: 'devices/:id', name: 'device-detail', component: DeviceDetailPage, meta: { title: '设备详情', description: '展示设备实时状态、最近遥测、告警和控制历史。' } },
  { path: 'telemetry', name: 'telemetry', component: RoutePlaceholderView, props: { title: '实时数据', description: '查询遥测快照、时间序列趋势与异常点。' }, meta: { title: '实时数据', description: '查询遥测快照、时间序列趋势与异常点。' } },
  { path: 'control', name: 'control', component: ManualControlPage, meta: { title: '手动控制', description: '执行增氧机、水泵、投饵机等设备手动命令。' } },
  { path: 'rules', name: 'rules', component: RoutePlaceholderView, props: { title: '规则管理', description: '配置阈值、持续时长、冷却时间与联动动作。' }, meta: { title: '规则管理', description: '配置阈值、持续时长、冷却时间与联动动作。' } },
  { path: 'alerts', name: 'alerts', component: RoutePlaceholderView, props: { title: '告警中心', description: '查看告警状态流转、确认、恢复和关闭记录。' }, meta: { title: '告警中心', description: '查看告警状态流转、确认、恢复和关闭记录。' } },
  { path: 'control-logs', name: 'control-logs', component: ControlLogPage, meta: { title: '控制日志', description: '查看命令下发、执行回执与失败明细。' } },
  { path: 'audit-logs', name: 'audit-logs', component: RoutePlaceholderView, props: { title: '审计日志', description: '审计高风险操作、权限变更与配置修改。' }, meta: { title: '审计日志', description: '审计高风险操作、权限变更与配置修改。' } },
  { path: 'users', name: 'users', component: RoutePlaceholderView, props: { title: '用户管理', description: '维护平台用户、账号状态与关联角色。' }, meta: { title: '用户管理', description: '维护平台用户、账号状态与关联角色。' } },
  { path: 'roles', name: 'roles', component: RoutePlaceholderView, props: { title: '角色权限', description: '维护角色、权限点、菜单和资源授权。' }, meta: { title: '角色权限', description: '维护角色、权限点、菜单和资源授权。' } },
  { path: 'settings', name: 'settings', component: RoutePlaceholderView, props: { title: '系统配置', description: '维护系统参数、字典、消息与导出配置。' }, meta: { title: '系统配置', description: '维护系统参数、字典、消息与导出配置。' } }
];

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: AdminLayout,
    redirect: '/overview',
    children: featureRoutes
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.afterEach((to) => {
  document.title = `${String(to.meta.title ?? '管理后台')} - 智慧水产养殖监控与联动平台`;
});

router.beforeEach((to) => {
  const authStore = useAuthStore();
  if (to.path === '/login' && authStore.isLoggedIn) {
    return '/overview';
  }
  if (to.path !== '/login' && !authStore.isLoggedIn) {
    return '/login';
  }
  return true;
});

export default router;
