import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: 'http://localhost:8180',
  realm: 'tasktracker',
  clientId: 'tasktracker-client'
});

export const initKeycloak = async () => {
  try {
    const authenticated = await keycloak.init({
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
      checkLoginIframe: false
    });
    
    if (!authenticated) {
      await keycloak.login();
    }
    
    return keycloak.token;
  } catch (error) {
    console.error('Keycloak initialization failed:', error);
    throw error;
  }
};

export const refreshToken = () => {
  return keycloak.updateToken(70); // Refresh if expires in 70 seconds
};

export const logout = () => {
  keycloak.logout();
};

export const getToken = () => {
  return keycloak.token;
};

export const getKeycloakInstance = () => {
  return keycloak;
};

export default keycloak;