import { defineStore } from 'pinia';
import { memberService } from '../services/memberService';
import type { ProjectMember } from '../types';

export const useMemberStore = defineStore('members', {
  state: () => ({
    members: [] as ProjectMember[],
    loading: false,
    error: null as string | null
  }),

  actions: {
    async fetchMembersByProject(projectId: string) {
      if (!projectId) {
        this.members = [];
        return;
      }
      this.loading = true;
      this.error = null;
      try {
        const response = await memberService.getMembersByProject(projectId);
        this.members = response.data || [];
      } catch (err: any) {
        this.error = err.response?.data?.message || err.message || 'Failed to fetch members';
        this.members = [];
        throw err;
      } finally {
        this.loading = false;
      }
    },

    async fetchProjectsByUser(userId: string) {
      if (!userId) return [];
      this.loading = true;
      try {
        const response = await memberService.getProjectsByUser(userId);
        return response.data || [];
      } finally {
        this.loading = false;
      }
    },

    async addMember(projectId: string, userId: string) {
      if (!projectId || !userId) return;
      await memberService.addMember(projectId, userId);
      await this.fetchMembersByProject(projectId);
    },

    async removeMember(projectId: string, userId: string) {
      if (!projectId || !userId) return;
      await memberService.removeMember(projectId, userId);
      await this.fetchMembersByProject(projectId);
    }
  }
});
