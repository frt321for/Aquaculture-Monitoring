export async function request<T>(input: string, init?: RequestInit): Promise<T> {
  const accessToken = localStorage.getItem('aqua_access_token');
  const response = await fetch(input, {
    headers: {
      'Content-Type': 'application/json',
      ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...(init?.headers ?? {})
    },
    ...init
  });

  if (!response.ok) {
    throw new Error(`请求失败: ${response.status}`);
  }

  return response.json() as Promise<T>;
}
