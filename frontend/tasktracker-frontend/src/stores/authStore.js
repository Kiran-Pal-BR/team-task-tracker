import { defineStore } from 'pinia';
import { initKeycloak, logout, getKeycloakInstance } from '../services/authService';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isAuthenticated: false,
    user: null,
    roles: []
  }),
  
  actions: {
    async login() {
      try {
        await initKeycloak();
        this.isAuthenticated = true;
        const keycloak = getKeycloakInstance();
        this.user = keycloak.tokenParsed.preferred_username;
        this.roles = keycloak.tokenParsed.realm_access?.roles || [];
      } catch (error) {
        this.isAuthenticated = false;
        throw error;
      }
    },
    
    async logout() {
      logout();
      this.isAuthenticated = false;
      this.user = null;
      this.roles = [];
    },
    
    hasRole(role) {
      return this.roles.includes(role);
    }
  }
});