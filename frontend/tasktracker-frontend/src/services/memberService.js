import httpClient from '../api/httpClient';

export const memberService = {
  addMember: (projectId, userId) => httpClient.post('/project-members', null, {
    params: { projectId, userId }
  }),
  getMembersByProject: (projectId) => httpClient.get('/project-members', {
    params: { projectId }
  }),
  getProjectsByUser: (userId) => httpClient.get('/project-members', {
    params: { userId }
  }),
  removeMember: (projectId, userId) => httpClient.delete('/project-members', {
    params: { projectId, userId }
  })
};