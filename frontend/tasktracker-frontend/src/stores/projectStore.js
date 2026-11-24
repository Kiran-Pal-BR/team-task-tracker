import { defineStore } from 'pinia';
import { projectService } from '../services/projectService';

export const useProjectStore = defineStore('projects', {
  state: () => ({
    projects: [],
    currentProject: null,
    loading: false,
    pagination: {
      page: 0,
      size: 5,
      totalElements: 0,
      totalPages: 0
    }
  }),
  
  actions: {
    async fetchProjects(params = {}) {
      this.loading = true;
      try {
        const response = await projectService.getAll({
          page: params.page || 0,
          size: params.size || 5,
          sort: params.sort || 'name,asc',
          name: params.name || ''
        });
        this.projects = response.data.content;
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
    
    async fetchProjectById(id) {
      const response = await projectService.getById(id);
      this.currentProject = response.data;
    },
    
    async createProject(data) {
      const response = await projectService.create(data);
      await this.fetchProjects();
      return response.data;
    },
    
    async updateProject(id, data) {
      await projectService.update(id, data);
      await this.fetchProjects();
    },
    
    async deleteProject(id) {
      await projectService.delete(id);
      await this.fetchProjects();
    }
  }
});