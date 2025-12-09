import axios from 'axios';
import type { AxiosRequestHeaders } from 'axios';
import type { CreateReservationRequest, LoginRequest, RegisterRequest } from '../types/api';

const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

const api = axios.create({
  baseURL,
});

api.interceptors.request.use((config) => {
  const stored = localStorage.getItem('reservation_auth');
  if (stored) {
    try {
      const { token } = JSON.parse(stored);
      if (token) {
        const headers: AxiosRequestHeaders = config.headers || {};
        headers.Authorization = `Bearer ${token}`;
        config.headers = headers;
      }
    } catch {
      // ignore parse errors
    }
  }
  return config;
});

export const authApi = {
  login: (data: LoginRequest) => api.post('/api/auth/login', data),
  register: (data: RegisterRequest) => api.post('/api/auth/register', data),
};

export const restaurantsApi = {
  list: () => api.get('/api/restaurants'),
  get: (id: number) => api.get(`/api/restaurants/${id}`),
};

export const reservationsApi = {
  create: (payload: CreateReservationRequest) => api.post('/api/reservations', payload),
  byCustomer: (customerId: number) => api.get(`/api/customers/${customerId}/reservations`),
  cancel: (id: number) => api.post(`/api/reservations/${id}/cancel`),
};

export default api;

