import httpClient from '../api/httpClient';
import type {
  Project,
  ProjectCreateRequest,
  ProjectUpdateRequest,
  ProjectPatchRequest,
  ProjectQueryParams,
  PaginatedResponse
} from '../types';

export const projectService = {
  getAll: (params: ProjectQueryParams = {}) =>
    httpClient.get<PaginatedResponse<Project>>('/projects', { params }),
  getById: (id: string) => httpClient.get<Project>(`/projects/${id}`),
  create: (data: ProjectCreateRequest) =>
    httpClient.post<Project>('/projects', data),
  update: (id: string, data: ProjectUpdateRequest) =>
    httpClient.put<Project>(`/projects/${id}`, data),
  patch: (id: string, data: ProjectPatchRequest) =>
    httpClient.patch<Project>(`/projects/${id}`, data),
  delete: (id: string) => httpClient.delete(`/projects/${id}`)
};
