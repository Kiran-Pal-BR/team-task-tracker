import { defineStore } from 'pinia';
import { taskService } from '../services/taskService';
import type { Task, TaskCreateRequest, TaskUpdateRequest, TaskPatchRequest, TaskQueryParams, PaginationMeta } from '../types';

export const useTaskStore = defineStore('tasks', {
  state: () => ({
    tasks: [] as Task[],
    currentTask: null as Task | null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    } as PaginationMeta
  }),

  actions: {
    async fetchTasks(params: TaskQueryParams = {}) {
      this.loading = true;
      try {
        const queryParams: TaskQueryParams = {
          page: params.page ?? 0,
          size: params.size ?? 5,
          sort: params.sort ?? 'title,asc',
        };
        if (params.title && params.title.trim() !== '') {
          queryParams.title = params.title.trim();
        }
        if (params.projectId && params.projectId.trim() !== '') {
          queryParams.projectId = params.projectId.trim();
        }
        if (params.status && params.status.trim() !== '') {
          queryParams.status = params.status.trim();
        }
        if (params.priority && params.priority.trim() !== '') {
          queryParams.priority = params.priority.trim();
        }
        const response = await taskService.getAll(queryParams);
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

    async fetchTaskById(id: string) {
      const response = await taskService.getById(id);
      this.currentTask = response.data;
    },

    async createTask(data: TaskCreateRequest) {
      const response = await taskService.create(data);
      return response.data;
    },

    async updateTask(id: string, data: TaskUpdateRequest) {
      await taskService.update(id, data);
    },

    async patchTask(id: string, data: TaskPatchRequest) {
      await taskService.patch(id, data);
    },

    async deleteTask(id: string) {
      await taskService.delete(id);
    }
  }
});
