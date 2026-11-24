import { defineStore } from 'pinia';
import { memberService } from '../services/memberService';

export const useMemberStore = defineStore('members', {
  state: () => ({
    members: [],
    loading: false
  }),

  actions: {
    async fetchMembersByProject(projectId) {
      this.loading = true;
      try {
        const response = await memberService.getMembersByProject(projectId);
        this.members = response.data;
      } finally {
        this.loading = false;
      }
    },

    async fetchProjectsByUser(userId) {
      this.loading = true;
      try {
        const response = await memberService.getProjectsByUser(userId);
        return response.data;
      } finally {
        this.loading = false;
      }
    },

    async addMember(projectId, userId) {
      await memberService.addMember(projectId, userId);
      await this.fetchMembersByProject(projectId);
    },

    async removeMember(projectId, userId) {
      await memberService.removeMember(projectId, userId);
      await this.fetchMembersByProject(projectId);
    }
  }
});