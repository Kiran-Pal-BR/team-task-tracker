import { defineStore } from 'pinia';
import { userService } from '../services/userService';

export const useUserStore = defineStore('users', {
  state: () => ({
    users: [],
    currentUser: null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    }
  }),

  actions: {
    async fetchUsers(params = {}) {
      this.loading = true;
      try {
        const response = await userService.getAll({
          page: params.page || 0,
          size: params.size || 5,
          sort: params.sort || 'username,asc',
          username: params.username || ''
        });
        this.users = response.data.content;
        this.pagination = {
          page: response.data.number,
          size: response.data.size,
          totalElements: response.data.totalElements,
          totalPages: response.data.totalPages
        };
      } finally {
        this.loading = false;
      }
    },

    async fetchUserById(id) {
      const response = await userService.getById(id);
      this.currentUser = response.data;
    },

    async createUser(data) {
      const response = await userService.create(data);
      await this.fetchUsers();
      return response.data;
    },

    async updateUser(id, data) {
      await userService.update(id, data);
      await this.fetchUsers();
    },

    async patchUser(id, data) {
      await userService.patch(id, data);
      await this.fetchUsers();
    },

    async deleteUser(id) {
      await userService.delete(id);
      await this.fetchUsers();
    }
  }
});