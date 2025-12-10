import authService from '../../services/auth';
import api from '../../services/api';

export default {
  namespaced: true,
  
  state: {
    user: null,
    isAuthenticated: false,
    loading: false,
    error: null
  },
  
  getters: {
    user: state => state.user,
    isAuthenticated: state => state.isAuthenticated,
    isLoading: state => state.loading,
    getError: state => state.error,
    
    // Check if user has role
    hasRole: (state) => (role) => {
      if (!state.user || !state.user.roles) return false;
      const roleName = role.startsWith('ROLE_') ? role : `ROLE_${role.toUpperCase()}`;
      return state.user.roles.includes(roleName);
    },
    
    // Check if user has any of the roles
    hasAnyRole: (state) => (roles) => {
      return roles.some(role => {
        const roleName = role.startsWith('ROLE_') ? role : `ROLE_${role.toUpperCase()}`;
        return state.user?.roles?.includes(roleName);
      });
    },
    
    // Check if user has all roles
    hasAllRoles: (state) => (roles) => {
      return roles.every(role => {
        const roleName = role.startsWith('ROLE_') ? role : `ROLE_${role.toUpperCase()}`;
        return state.user?.roles?.includes(roleName);
      });
    },
    
    // Get user ID
    userId: state => state.user?.id,
    
    // Get username
    username: state => state.user?.username
  },
  
  mutations: {
    SET_USER(state, user) {
      state.user = user;
      state.isAuthenticated = !!user;
    },
    
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    
    SET_ERROR(state, error) {
      state.error = error;
    },
    
    CLEAR_ERROR(state) {
      state.error = null;
    },
    
    CLEAR_AUTH(state) {
      state.user = null;
      state.isAuthenticated = false;
      state.error = null;
    }
  },
  
  actions: {
    // Initialize auth from localStorage
    initialize({ commit }) {
      const user = authService.getUserData();
      if (user) {
        commit('SET_USER', user);
      }
    },
    
    // Login user
    async login({ commit, dispatch }, credentials) {
      try {
        commit('SET_LOADING', true);
        commit('CLEAR_ERROR');
        
        const userData = await authService.login(credentials);
        
        commit('SET_USER', userData);
        commit('SET_LOADING', false);
        
        // Dispatch notification
        dispatch('addNotification', {
          type: 'success',
          title: 'Welcome back!',
          message: 'Successfully logged in.'
        }, { root: true });
        
        return userData;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Login failed');
        throw error;
      }
    },
    
    // Register new user
    async register({ commit, dispatch }, userData) {
      try {
        commit('SET_LOADING', true);
        commit('CLEAR_ERROR');
        
        await authService.register(userData);
        commit('SET_LOADING', false);
        
        // Dispatch notification
        dispatch('addNotification', {
          type: 'success',
          title: 'Registration successful!',
          message: 'Your account has been created. Please login.'
        }, { root: true });
        
        return true;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Registration failed');
        throw error;
      }
    },
    
    // Get current user info
    async getCurrentUser({ commit }) {
      try {
        const userData = await authService.getCurrentUser();
        commit('SET_USER', userData);
        return userData;
      } catch (error) {
        if (error.response?.status === 401) {
          commit('CLEAR_AUTH');
        }
        throw error;
      }
    },
    
    // Update user profile
    async updateProfile({ commit, dispatch }, profileData) {
      try {
        commit('SET_LOADING', true);
        
        // This would be an API call to update user profile
        // For now, we'll simulate success
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // Update user data in store
        const updatedUser = {
          ...this.state.auth.user,
          ...profileData
        };
        
        commit('SET_USER', updatedUser);
        authService.setUserData(updatedUser);
        commit('SET_LOADING', false);
        
        dispatch('addNotification', {
          type: 'success',
          title: 'Profile updated',
          message: 'Your profile has been updated successfully.'
        }, { root: true });
        
        return updatedUser;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to update profile');
        throw error;
      }
    },
    
    // Change password
    async changePassword({ commit, dispatch }, passwordData) {
      try {
        commit('SET_LOADING', true);
        
        await authService.changePassword(passwordData);
        commit('SET_LOADING', false);
        
        dispatch('addNotification', {
          type: 'success',
          title: 'Password changed',
          message: 'Your password has been changed successfully.'
        }, { root: true });
        
        return true;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to change password');
        throw error;
      }
    },
    
    // Logout user
    logout({ commit, dispatch }) {
      authService.logout();
      commit('CLEAR_AUTH');
      
      dispatch('addNotification', {
        type: 'info',
        title: 'Logged out',
        message: 'You have been logged out successfully.'
      }, { root: true });
    },
    
    // Clear error
    clearError({ commit }) {
      commit('CLEAR_ERROR');
    },
    
    // Set user (for manual updates)
    setUser({ commit }, user) {
      commit('SET_USER', user);
    }
  }
};