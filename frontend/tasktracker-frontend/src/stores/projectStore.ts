import { defineStore } from 'pinia';
import { projectService } from '../services/projectService';
import type { Project, ProjectCreateRequest, ProjectUpdateRequest, ProjectQueryParams, PaginationMeta } from '../types';

export const useProjectStore = defineStore('projects', {
  state: () => ({
    projects: [] as Project[],
    currentProject: null as Project | null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    } as PaginationMeta
  }),

  actions: {
    async fetchProjects(params: ProjectQueryParams = {}) {
      this.loading = true;
      try {
        const queryParams: ProjectQueryParams = {
          page: params.page ?? 0,
          size: params.size ?? 5,
          sort: params.sort ?? 'name,asc',
        };
        if (params.name && params.name.trim() !== '') {
          queryParams.name = params.name.trim();
        }
        const response = await projectService.getAll(queryParams);
        const data = response.data as any;
        if (Array.isArray(data)) {
          const total = data.length;
          const pageSize = params.size ?? 5;
          const p = params.page ?? 0;
          this.pagination = {
            page: p,
            size: pageSize,
            totalElements: total,
            totalPages: Math.ceil(total / pageSize) || 1
          };
          this.projects = data.slice(p * pageSize, (p + 1) * pageSize);
        } else {
          this.projects = data?.content || [];
          this.pagination = {
            page: data?.number ?? 0,
            size: data?.size ?? 5,
            totalElements: data?.totalElements ?? 0,
            totalPages: data?.totalPages ?? 1
          };
        }
      } finally {
        this.loading = false;
      }
    },

    async fetchProjectById(id: string) {
      const response = await projectService.getById(id);
      this.currentProject = response.data;
    },

    async createProject(data: ProjectCreateRequest) {
      const response = await projectService.create(data);
      return response.data;
    },

    async updateProject(id: string, data: ProjectUpdateRequest) {
      await projectService.update(id, data);
    },

    async deleteProject(id: string) {
      await projectService.delete(id);
    }
  }
});
