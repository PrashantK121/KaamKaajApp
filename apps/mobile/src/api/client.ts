import Constants from 'expo-constants';
import * as SecureStore from 'expo-secure-store';

const extra = (Constants.expoConfig?.extra ?? {}) as { apiBaseUrl?: string; aiBaseUrl?: string };
export const API_BASE = extra.apiBaseUrl ?? 'http://10.0.2.2:8080';
export const AI_BASE = extra.aiBaseUrl ?? 'http://10.0.2.2:8000';

const TOKEN_KEY = 'kk_access_token';

export async function saveToken(token: string) {
  await SecureStore.setItemAsync(TOKEN_KEY, token);
}

async function request<T>(base: string, path: string, init: RequestInit = {}): Promise<T> {
  const token = await SecureStore.getItemAsync(TOKEN_KEY);
  const res = await fetch(`${base}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(init.headers ?? {}),
    },
  });
  if (!res.ok) throw new Error(`HTTP ${res.status} on ${path}`);
  return (res.status === 204 ? undefined : await res.json()) as T;
}

export const coreApi = <T>(path: string, init?: RequestInit) => request<T>(API_BASE, path, init);
export const aiApi = <T>(path: string, init?: RequestInit) => request<T>(AI_BASE, path, init);
