import { defineStore } from 'pinia';

export const useAppStore = defineStore('app', {
  state: () => ({
    projectName: '智慧水产养殖监控与联动平台',
    sidebarCollapsed: false
  }),
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed;
    }
  }
});

