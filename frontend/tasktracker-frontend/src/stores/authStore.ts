import { defineStore } from 'pinia';
import { initKeycloak, login, logout, register, getKeycloakInstance } from '../services/authService';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isAuthenticated: false,
    user: null as string | null,
    roles: [] as string[]
  }),

  actions: {
    async initialize() {
      try {
        const token = await initKeycloak();
        if (!token) {
          this.isAuthenticated = false;
          this.user = null;
          this.roles = [];
          return;
        }
        
        const keycloak = getKeycloakInstance();
        if (keycloak.authenticated) {
          this.isAuthenticated = true;
          this.user = (keycloak.tokenParsed as any)?.preferred_username ?? null;
          this.roles = (keycloak.tokenParsed as any)?.realm_access?.roles ?? [];
        } else {
          this.isAuthenticated = false;
        }
      } catch (error) {
        this.isAuthenticated = false;
        throw error;
      }
    },

    login() {
      login();
    },

    register() {
      register();
    },

    async logout() {
      logout();
      this.isAuthenticated = false;
      this.user = null;
      this.roles = [];
    },

    hasRole(role: string) {
      return this.roles.includes(role);
    }
  }
});
