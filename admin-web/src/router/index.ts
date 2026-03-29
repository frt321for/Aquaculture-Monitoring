import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import AdminLayout from '@/layouts/AdminLayout.vue';
import LoginView from '@/views/LoginView.vue';
import OverviewPage from '@/views/overview/OverviewPage.vue';
import ManualControlPage from '@/views/control/ManualControlPage.vue';
import ControlLogPage from '@/views/control/ControlLogPage.vue';
import AreaPage from '@/views/masterdata/AreaPage.vue';
import TelemetryPage from '@/views/runtime/TelemetryPage.vue';
import AlertCenterPage from '@/views/runtime/AlertCenterPage.vue';
import RuleThresholdPage from '@/views/rule/RuleThresholdPage.vue';
import UserPage from '@/views/system/UserPage.vue';
import RolePage from '@/views/system/RolePage.vue';
import AuditLogPage from '@/views/system/AuditLogPage.vue';
import SystemConfigPage from '@/views/system/SystemConfigPage.vue';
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
  { path: 'overview', name: 'overview', component: OverviewPage, meta: { title: '首页总览', description: '展示区域、池塘、设备、告警与控制闭环的总体运行态势。' } },
  { path: 'areas', name: 'areas', component: AreaPage, meta: { title: '区域管理', description: '维护养殖区域、负责人和启停状态。' } },
  { path: 'ponds', name: 'ponds', component: PondPage, meta: { title: '养殖池管理', description: '维护池塘基础属性与所属区域关系。' } },
  { path: 'devices', name: 'devices', component: DevicePage, meta: { title: '设备管理', description: '管理传感器、执行器与在线状态。' } },
  { path: 'devices/:id', name: 'device-detail', component: DeviceDetailPage, meta: { title: '设备详情', description: '展示设备实时状态、最近遥测、告警和控制历史。' } },
  { path: 'telemetry', name: 'telemetry', component: TelemetryPage, meta: { title: '实时数据', description: '查看遥测快照、历史记录与异常点位。' } },
  { path: 'control', name: 'control', component: ManualControlPage, meta: { title: '手动控制', description: '对执行器下发命令并查看回执。' } },
  { path: 'rules', name: 'rules', component: RuleThresholdPage, meta: { title: '规则管理', description: '配置阈值、持续时长、冷却时间与联动动作。' } },
  { path: 'alerts', name: 'alerts', component: AlertCenterPage, meta: { title: '告警中心', description: '查看告警状态流转、确认、恢复和关闭记录。' } },
  { path: 'control-logs', name: 'control-logs', component: ControlLogPage, meta: { title: '控制日志', description: '查看命令下发、执行回执与失败明细。' } },
  { path: 'audit-logs', name: 'audit-logs', component: AuditLogPage, meta: { title: '审计日志', description: '审计高风险操作、权限变更与配置修改。' } },
  { path: 'users', name: 'users', component: UserPage, meta: { title: '用户管理', description: '维护平台用户、账号状态与关联角色。' } },
  { path: 'roles', name: 'roles', component: RolePage, meta: { title: '角色权限', description: '维护角色、权限点、菜单和资源授权。' } },
  { path: 'settings', name: 'settings', component: SystemConfigPage, meta: { title: '系统配置', description: '维护系统参数、字典、消息与导出配置。' } }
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
