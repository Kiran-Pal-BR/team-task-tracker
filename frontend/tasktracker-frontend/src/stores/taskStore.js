import { defineStore } from 'pinia';
import { taskService } from '../services/taskService';

export const useTaskStore = defineStore('tasks', {
  state: () => ({
    tasks: [],
    currentTask: null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    }
  }),

  actions: {
    async fetchTasks(params = {}) {
      this.loading = true;
      try {
        const response = await taskService.getAll({
          page: params.page || 0,
          size: params.size || 5,
          sort: params.sort || 'name,asc',
          projectId: params.projectId || '',
          status: params.status || ''
        });
        this.tasks = response.data.content;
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

    async fetchTaskById(id) {
      const response = await taskService.getById(id);
      this.currentTask = response.data;
    },

    async createTask(data) {
      const response = await taskService.create(data);
      await this.fetchTasks();
      return response.data;
    },

    async updateTask(id, data) {
      await taskService.update(id, data);
      await this.fetchTasks();
    },

    async patchTask(id, data) {
      await taskService.patch(id, data);
      await this.fetchTasks();
    },

    async deleteTask(id) {
      await taskService.delete(id);
      await this.fetchTasks();
    }
  }
});