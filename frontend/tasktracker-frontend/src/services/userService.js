import httpClient from '../api/httpClient';

export const userService = {
  getAll: (params = {}) => httpClient.get('/users', { params }),
  getById: (id) => httpClient.get(`/users/${id}`),
  create: (data) => httpClient.post('/users', data),
  update: (id, data) => httpClient.put(`/users/${id}`, data),
  patch: (id, data) => httpClient.patch(`/users/${id}`, data),
  delete: (id) => httpClient.delete(`/users/${id}`)
};