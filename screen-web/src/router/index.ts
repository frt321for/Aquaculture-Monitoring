import { createRouter, createWebHistory } from 'vue-router';
import ScreenDashboardView from '@/views/ScreenDashboardView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'screen-dashboard',
      component: ScreenDashboardView,
      meta: { title: '实时大屏' }
    }
  ]
});

router.afterEach((to) => {
  document.title = `${String(to.meta.title ?? '实时大屏')} - 智慧水产养殖监控与联动平台`;
});

export default router;
