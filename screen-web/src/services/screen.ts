import { request } from './http';

export interface ApiResponse<T> {
  success: boolean;
  code: string;
  message: string;
  data: T;
  traceId: string | null;
}

export interface ScreenDashboard {
  summary: {
    onlineDeviceCount: number;
    offlineDeviceCount: number;
    activeAlertCount: number;
    telemetryFrequency: string;
    areaCount: number;
    pondCount: number;
    deviceCount: number;
  };
  alerts: Array<{
    title: string;
    description: string;
    level: string;
  }>;
  controls: Array<{
    title: string;
    description: string;
  }>;
  trend: Array<{
    time: string;
    value: number;
  }>;
  topology: Array<{
    areaCode: string;
    areaName: string;
    pondCount: number;
    deviceCount: number;
  }>;
}

export async function fetchScreenDashboard() {
  return request<ApiResponse<ScreenDashboard>>('/api/screen/dashboard');
}
