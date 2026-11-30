import httpClient from '../api/httpClient';
import type {
  Task,
  TaskCreateRequest,
  TaskUpdateRequest,
  TaskPatchRequest,
  TaskQueryParams,
  PaginatedResponse
} from '../types';

export const taskService = {
  getAll: (params: TaskQueryParams = {}) =>
    httpClient.get<PaginatedResponse<Task>>('/tasks', { params }),
  getById: (id: string) => httpClient.get<Task>(`/tasks/${id}`),
  create: (data: TaskCreateRequest) =>
    httpClient.post<Task>('/tasks', data),
  update: (id: string, data: TaskUpdateRequest) =>
    httpClient.put<Task>(`/tasks/${id}`, data),
  patch: (id: string, data: TaskPatchRequest) =>
    httpClient.patch<Task>(`/tasks/${id}`, data),
  delete: (id: string) => httpClient.delete(`/tasks/${id}`)
};
