import { createStore } from 'vuex';
import createPersistedState from 'vuex-persistedstate';
import auth from './modules/auth';
import movies from './modules/movies';
import ratings from './modules/ratings';

// Create store
const store = createStore({
  modules: {
    auth,
    movies,
    ratings
  },
  
  // Global state
  state: {
    appName: 'Movie Ratings',
    version: '1.0.0',
    loading: false,
    error: null,
    notifications: []
  },
  
  // Global getters
  getters: {
    appName: state => state.appName,
    version: state => state.version,
    isLoading: state => state.loading,
    getError: state => state.error,
    getNotifications: state => state.notifications
  },
  
  // Global mutations
  mutations: {
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    
    SET_ERROR(state, error) {
      state.error = error;
    },
    
    CLEAR_ERROR(state) {
      state.error = null;
    },
    
    ADD_NOTIFICATION(state, notification) {
      state.notifications.push({
        ...notification,
        id: Date.now()
      });
    },
    
    REMOVE_NOTIFICATION(state, id) {
      state.notifications = state.notifications.filter(n => n.id !== id);
    },
    
    CLEAR_NOTIFICATIONS(state) {
      state.notifications = [];
    }
  },
  
  // Global actions
  actions: {
    setLoading({ commit }, loading) {
      commit('SET_LOADING', loading);
    },
    
    setError({ commit }, error) {
      commit('SET_ERROR', error);
    },
    
    clearError({ commit }) {
      commit('CLEAR_ERROR');
    },
    
    addNotification({ commit }, notification) {
      commit('ADD_NOTIFICATION', notification);
    },
    
    removeNotification({ commit }, id) {
      commit('REMOVE_NOTIFICATION', id);
    },
    
    clearNotifications({ commit }) {
      commit('CLEAR_NOTIFICATIONS');
    },
    
    // Handle API errors
    handleApiError({ commit, dispatch }, error) {
      let errorMessage = 'An unexpected error occurred';
      
      if (error.response) {
        const { status, data } = error.response;
        
        switch (status) {
          case 400:
            errorMessage = data.message || 'Bad request';
            break;
          case 401:
            errorMessage = 'Session expired. Please login again.';
            dispatch('auth/logout', null, { root: true });
            break;
          case 403:
            errorMessage = 'You do not have permission to perform this action';
            break;
          case 404:
            errorMessage = 'Resource not found';
            break;
          case 409:
            errorMessage = data.message || 'Conflict occurred';
            break;
          case 422:
            errorMessage = 'Validation failed';
            break;
          case 429:
            errorMessage = 'Too many requests. Please try again later.';
            break;
          case 500:
            errorMessage = 'Server error. Please try again later.';
            break;
          default:
            errorMessage = data.message || `Error ${status}`;
        }
      } else if (error.request) {
        errorMessage = 'Network error. Please check your connection.';
      } else {
        errorMessage = error.message;
      }
      
      commit('SET_ERROR', errorMessage);
      dispatch('addNotification', {
        type: 'error',
        title: 'Error',
        message: errorMessage
      });
      
      return errorMessage;
    }
  },
  
  // Plugins
  plugins: [
    createPersistedState({
      key: 'movie-ratings-store',
      paths: ['auth'],
      storage: window.localStorage
    })
  ]
});

export default store;