import httpClient from '../api/httpClient';
import type { ProjectMember } from '../types';

export const memberService = {
  addMember: (projectId: string, userId: string) =>
    httpClient.post<ProjectMember>('/project-members', { projectId, userId }),
  getMembersByProject: (projectId: string) =>
    httpClient.get<ProjectMember[]>('/project-members', {
      params: { projectId }
    }),
  getProjectsByUser: (userId: string) =>
    httpClient.get<ProjectMember[]>('/project-members', {
      params: { userId }
    }),
  removeMember: (projectId: string, userId: string) =>
    httpClient.delete('/project-members', {
      params: { projectId, userId }
    })
};
