import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import { request } from '@/services/http';

interface LoginResponse {
  success: boolean;
  code: string;
  message: string;
  data: {
    accessToken: string;
    refreshToken: string;
    tokenType: string;
    expiresIn: number;
    userId: number;
    username: string;
    displayName: string;
    roleCodes: string[];
  };
  traceId: string | null;
}

const ACCESS_TOKEN_KEY = 'aqua_access_token';
const REFRESH_TOKEN_KEY = 'aqua_refresh_token';
const DISPLAY_NAME_KEY = 'aqua_display_name';

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref(localStorage.getItem(ACCESS_TOKEN_KEY) ?? '');
  const refreshToken = ref(localStorage.getItem(REFRESH_TOKEN_KEY) ?? '');
  const displayName = ref(localStorage.getItem(DISPLAY_NAME_KEY) ?? '');

  const isLoggedIn = computed(() => Boolean(accessToken.value));

  async function login(username: string, password: string) {
    const response = await request<LoginResponse>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    });
    accessToken.value = response.data.accessToken;
    refreshToken.value = response.data.refreshToken;
    displayName.value = response.data.displayName;
    localStorage.setItem(ACCESS_TOKEN_KEY, accessToken.value);
    localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken.value);
    localStorage.setItem(DISPLAY_NAME_KEY, displayName.value);
  }

  function logout() {
    accessToken.value = '';
    refreshToken.value = '';
    displayName.value = '';
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(DISPLAY_NAME_KEY);
  }

  return {
    accessToken,
    refreshToken,
    displayName,
    isLoggedIn,
    login,
    logout
  };
});
