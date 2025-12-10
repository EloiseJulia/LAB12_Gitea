import api, { setAuthToken, clearAuth } from './api';
import store from '../store';

class AuthService {
  // Login user
  async login(credentials) {
    try {
      const response = await api.auth.login(credentials);
      const { token, ...userData } = response.data;
      
      // Set token and user data
      setAuthToken(token);
      this.setUserData(userData);
      
      return userData;
    } catch (error) {
      throw error;
    }
  }
  
  // Register new user
  async register(userData) {
    try {
      const response = await api.auth.register(userData);
      return response.data;
    } catch (error) {
      throw error;
    }
  }
  
  // Get current user info
  async getCurrentUser() {
    try {
      const response = await api.auth.getCurrentUser();
      return response.data;
    } catch (error) {
      if (error.response?.status === 401) {
        // Token expired or invalid
        clearAuth();
      }
      throw error;
    }
  }
  
  // Change password
  async changePassword(passwordData) {
    try {
      const response = await api.auth.changePassword(passwordData);
      return response.data;
    } catch (error) {
      throw error;
    }
  }
  
  // Deactivate account
  async deactivateAccount() {
    try {
      const response = await api.auth.deactivateAccount();
      clearAuth();
      return response.data;
    } catch (error) {
      throw error;
    }
  }
  
  // Logout user
  logout() {
    clearAuth();
    store.dispatch('auth/logout');
  }
  
  // Check if user is authenticated
  isAuthenticated() {
    const token = localStorage.getItem('token');
    return !!token;
  }
  
  // Get user data from localStorage
  getUserData() {
    const userData = localStorage.getItem('user');
    return userData ? JSON.parse(userData) : null;
  }
  
  // Set user data to localStorage and store
  setUserData(userData) {
    localStorage.setItem('user', JSON.stringify(userData));
    store.dispatch('auth/setUser', userData);
  }
  
  // Initialize auth from localStorage
  initializeAuth() {
    const token = localStorage.getItem('token');
    const userData = this.getUserData();
    
    if (token && userData) {
      setAuthToken(token);
      store.dispatch('auth/setUser', userData);
      return true;
    }
    
    return false;
  }
  
  // Check if user has role
  hasRole(role) {
    const user = this.getUserData();
    if (!user || !user.roles) return false;
    
    const roleName = role.startsWith('ROLE_') ? role : `ROLE_${role.toUpperCase()}`;
    return user.roles.includes(roleName);
  }
  
  // Check if user has any of the roles
  hasAnyRole(roles) {
    return roles.some(role => this.hasRole(role));
  }
  
  // Check if user has all roles
  hasAllRoles(roles) {
    return roles.every(role => this.hasRole(role));
  }
  
  // Get user ID
  getUserId() {
    const user = this.getUserData();
    return user ? user.id : null;
  }
  
  // Get username
  getUsername() {
    const user = this.getUserData();
    return user ? user.username : null;
  }
  
  // Refresh token (if using refresh tokens)
  async refreshToken() {
    // This would be implemented if using refresh tokens
    // For now, we'll just clear auth and require re-login
    clearAuth();
    throw new Error('Session expired. Please login again.');
  }
}

export default new AuthService();