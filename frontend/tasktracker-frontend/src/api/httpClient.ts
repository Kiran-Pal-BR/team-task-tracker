import axios from 'axios';
import type { InternalAxiosRequestConfig } from 'axios';
import { getToken, refreshToken } from '../services/authService';

interface RetryConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

const httpClient = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Request interceptor — add Bearer token
httpClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor — handle token refresh on 401
httpClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config as RetryConfig;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      try {
        await refreshToken();
        originalRequest.headers.Authorization = `Bearer ${getToken()}`;
        return httpClient(originalRequest);
      } catch (refreshError) {
        // Token refresh failed — redirect to login
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

export default httpClient;
