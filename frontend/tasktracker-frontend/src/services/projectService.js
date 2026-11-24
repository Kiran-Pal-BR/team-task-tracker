import httpClient from '../api/httpClient';

export const projectService = {
  getAll: (params = {}) => httpClient.get('/projects', { params }),
  getById: (id) => httpClient.get(`/projects/${id}`),
  create: (data) => httpClient.post('/projects', data),
  update: (id, data) => httpClient.put(`/projects/${id}`, data),
  patch: (id, data) => httpClient.patch(`/projects/${id}`, data),
  delete: (id) => httpClient.delete(`/projects/${id}`)
};