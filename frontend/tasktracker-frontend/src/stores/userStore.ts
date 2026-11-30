import { defineStore } from 'pinia';
import { userService } from '../services/userService';
import type { User, UserCreateRequest, UserUpdateRequest, UserPatchRequest, UserQueryParams, PaginationMeta } from '../types';

export const useUserStore = defineStore('users', {
  state: () => ({
    users: [] as User[],
    currentUser: null as User | null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    } as PaginationMeta
  }),

  actions: {
    async fetchUsers(params: UserQueryParams = {}) {
      this.loading = true;
      try {
        const queryParams: UserQueryParams = {
          page: params.page ?? 0,
          size: params.size ?? 5,
          sort: params.sort ?? 'username,asc',
        };
        if (params.username && params.username.trim() !== '') {
          queryParams.username = params.username.trim();
        }
        const response = await userService.getAll(queryParams);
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

    async fetchUserById(id: string) {
      const response = await userService.getById(id);
      this.currentUser = response.data;
    },

    async createUser(data: UserCreateRequest) {
      const response = await userService.create(data);
      await this.fetchUsers();
      return response.data;
    },

    async updateUser(id: string, data: UserUpdateRequest) {
      await userService.update(id, data);
      await this.fetchUsers();
    },

    async patchUser(id: string, data: UserPatchRequest) {
      await userService.patch(id, data);
      await this.fetchUsers();
    },

    async deleteUser(id: string) {
      await userService.delete(id);
    }
  }
});
