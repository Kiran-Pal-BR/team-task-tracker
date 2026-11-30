import httpClient from '../api/httpClient';
import type {
  User,
  UserCreateRequest,
  UserUpdateRequest,
  UserPatchRequest,
  UserQueryParams,
  PaginatedResponse
} from '../types';

export const userService = {
  getAll: (params: UserQueryParams = {}) =>
    httpClient.get<PaginatedResponse<User>>('/users', { params }),
  getById: (id: string) => httpClient.get<User>(`/users/${id}`),
  create: (data: UserCreateRequest) =>
    httpClient.post<User>('/users', data),
  update: (id: string, data: UserUpdateRequest) =>
    httpClient.put<User>(`/users/${id}`, data),
  patch: (id: string, data: UserPatchRequest) =>
    httpClient.patch<User>(`/users/${id}`, data),
  delete: (id: string) => httpClient.delete(`/users/${id}`)
};
