import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: 'http://localhost:8180',
  realm: 'tasktracker',
  clientId: 'tasktracker-client'
});

let initialization: Promise<boolean> | undefined;

export const initKeycloak = async (): Promise<string | undefined> => {
  try {
    initialization ??= keycloak.init({
      onLoad: 'check-sso',
      checkLoginIframe: false,
      silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`
    });
    return (await initialization) ? keycloak.token : undefined;
  } catch (error) {
    console.error('Keycloak initialization failed:', error);
    throw error;
  }
};

export const login = (): void => {
  void keycloak.login({ redirectUri: window.location.href });
};

export const register = (): void => {
  void keycloak.register({ redirectUri: window.location.href });
};

export const refreshToken = (): Promise<boolean> => {
  return keycloak.updateToken(70);
};

export const logout = (): void => {
  keycloak.logout();
};

export const getToken = (): string | undefined => {
  return keycloak.token;
};

export const getKeycloakInstance = (): Keycloak.KeycloakInstance => {
  return keycloak;
};

export default keycloak;
