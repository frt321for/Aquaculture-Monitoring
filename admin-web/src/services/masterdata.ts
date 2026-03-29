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

export interface AreaQuery {
  keyword?: string;
  status?: string;
  pageNo?: number;
  pageSize?: number;
}

export interface PondQuery {
  keyword?: string;
  areaId?: number;
  status?: string;
  pageNo?: number;
  pageSize?: number;
}

export interface DeviceQuery {
  keyword?: string;
  areaId?: number;
  pondId?: number;
  deviceType?: string;
  onlineStatus?: string;
  pageNo?: number;
  pageSize?: number;
}

function buildQuery(params: Record<string, string | number | undefined | null>) {
  const searchParams = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      searchParams.set(key, String(value));
    }
  });
  return searchParams.toString();
}

export async function fetchAreas(params: AreaQuery = {}) {
  const query = buildQuery({
    keyword: params.keyword,
    status: params.status,
    pageNo: params.pageNo ?? 1,
    pageSize: params.pageSize ?? 20
  });
  return request<ApiResponse<PageResponse<AreaRecord>>>('/api/areas?' + query);
}

export async function fetchAreaOptions() {
  return request<ApiResponse<AreaRecord[]>>('/api/areas/all');
}

export async function createArea(payload: {
  areaCode: string;
  areaName: string;
  areaManager?: string | null;
  contactPhone?: string | null;
  status: string;
  remark?: string | null;
}) {
  return request<ApiResponse<AreaRecord>>('/api/areas', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function fetchPonds(params: PondQuery = {}) {
  const query = buildQuery({
    keyword: params.keyword,
    areaId: params.areaId,
    status: params.status,
    pageNo: params.pageNo ?? 1,
    pageSize: params.pageSize ?? 20
  });
  return request<ApiResponse<PageResponse<PondRecord>>>('/api/ponds?' + query);
}

export async function fetchPondOptions() {
  return request<ApiResponse<PondRecord[]>>('/api/ponds/all');
}

export async function createPond(payload: {
  pondCode: string;
  pondName: string;
  areaId: number;
  waterDepth?: number | null;
  areaSize?: number | null;
  status: string;
  remark?: string | null;
}) {
  return request<ApiResponse<PondRecord>>('/api/ponds', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function fetchDevices(params: DeviceQuery = {}) {
  const query = buildQuery({
    keyword: params.keyword,
    areaId: params.areaId,
    pondId: params.pondId,
    deviceType: params.deviceType,
    onlineStatus: params.onlineStatus,
    pageNo: params.pageNo ?? 1,
    pageSize: params.pageSize ?? 20
  });
  return request<ApiResponse<PageResponse<DeviceRecord>>>('/api/devices?' + query);
}

export async function fetchDeviceOptions() {
  return request<ApiResponse<DeviceRecord[]>>('/api/devices/all');
}

export async function fetchDeviceDetail(id: string | number) {
  return request<ApiResponse<DeviceRecord>>('/api/devices/' + id);
}

export async function createDevice(payload: {
  deviceKey: string;
  deviceName: string;
  pondId: number;
  areaId: number;
  deviceType: string;
  functionCode: string;
  protocolType: string;
  onlineStatus: string;
  runningStatus: string;
  remark?: string | null;
}) {
  return request<ApiResponse<DeviceRecord>>('/api/devices', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}
