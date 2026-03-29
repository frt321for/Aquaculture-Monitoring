import { request } from './http';

export interface ApiResponse<T> {
  success: boolean;
  code: string;
  message: string;
  data: T;
  traceId: string | null;
}

export interface PageResponse<T> {
  records: T[];
  total: number;
  pageNo: number;
  pageSize: number;
}

export interface AreaRecord {
  id: number;
  areaCode: string;
  areaName: string;
  areaManager: string | null;
  contactPhone: string | null;
  status: string;
  remark: string | null;
}

export interface PondRecord {
  id: number;
  pondCode: string;
  pondName: string;
  areaId: number;
  areaName: string | null;
  waterDepth: number | null;
  areaSize: number | null;
  status: string;
  remark: string | null;
}

export interface DeviceRecord {
  id: number;
  deviceKey: string;
  deviceName: string;
  areaId: number;
  areaName: string | null;
  pondId: number;
  pondName: string | null;
  deviceType: string;
  functionCode: string;
  protocolType: string;
  onlineStatus: string;
  runningStatus: string;
  lastHeartbeatAt: string | null;
  remark: string | null;
}

export async function fetchAreas() {
  return request<ApiResponse<PageResponse<AreaRecord>>>('/api/areas?pageNo=1&pageSize=20');
}

export async function fetchPonds() {
  return request<ApiResponse<PageResponse<PondRecord>>>('/api/ponds?pageNo=1&pageSize=20');
}

export async function fetchDevices() {
  return request<ApiResponse<PageResponse<DeviceRecord>>>('/api/devices?pageNo=1&pageSize=20');
}

export async function fetchDeviceDetail(id: string | number) {
  return request<ApiResponse<DeviceRecord>>(`/api/devices/${id}`);
}
