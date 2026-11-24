import httpClient from '../api/httpClient';

export const taskService = {
  getAll: (params = {}) => httpClient.get('/tasks', { params }),
  getById: (id) => httpClient.get(`/tasks/${id}`),
  create: (data) => httpClient.post('/tasks', data),
  update: (id, data) => httpClient.put(`/tasks/${id}`, data),
  patch: (id, data) => httpClient.patch(`/tasks/${id}`, data),
  delete: (id) => httpClient.delete(`/tasks/${id}`)
};