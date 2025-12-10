import api from '../../services/api';

export default {
  namespaced: true,
  
  state: {
    ratings: [],
    userRatings: [],
    currentRating: null,
    ratingsLoading: false,
    userRatingsLoading: false,
    ratingsError: null,
    userRatingsError: null,
    ratingPage: 1,
    ratingPageSize: 10,
    totalRatingPages: 0
  },
  
  getters: {
    ratings: state => state.ratings,
    userRatings: state => state.userRatings,
    currentRating: state => state.currentRating,
    ratingsLoading: state => state.ratingsLoading,
    userRatingsLoading: state => state.userRatingsLoading,
    ratingsError: state => state.ratingsError,
    userRatingsError: state => state.userRatingsError,
    ratingPage: state => state.ratingPage,
    ratingPageSize: state => state.ratingPageSize,
    totalRatingPages: state => state.totalRatingPages,
    
    // Get rating by ID
    getRatingById: (state) => (id) => {
      return [...state.ratings, ...state.userRatings].find(rating => rating.id === id);
    },
    
    // Get ratings for movie
    getRatingsForMovie: (state) => (movieId) => {
      return state.ratings.filter(rating => rating.movieId === movieId);
    },
    
    // Get user rating for movie
    getUserRatingForMovie: (state, getters, rootState) => (movieId) => {
      const userId = rootState.auth.user?.id;
      if (!userId) return null;
      
      return state.userRatings.find(rating => 
        rating.movieId === movieId && rating.userId === userId
      );
    },
    
    // Get average rating for movie
    getAverageForMovie: (state) => (movieId) => {
      const movieRatings = state.ratings.filter(rating => rating.movieId === movieId);
      if (movieRatings.length === 0) return 0;
      
      const sum = movieRatings.reduce((acc, rating) => acc + rating.stars, 0);
      return sum / movieRatings.length;
    },
    
    // Get recent ratings
    recentRatings: (state) => (limit = 10) => {
      return [...state.ratings]
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .slice(0, limit);
    },
    
    // Get user's average rating
    userAverageRating: (state) => {
      if (state.userRatings.length === 0) return 0;
      
      const sum = state.userRatings.reduce((acc, rating) => acc + rating.stars, 0);
      return sum / state.userRatings.length;
    }
  },
  
  mutations: {
    SET_RATINGS(state, ratings) {
      state.ratings = ratings;
    },
    
    ADD_RATING(state, rating) {
      state.ratings.unshift(rating);
      // Also add to userRatings if it's the current user's rating
      if (rating.userId === this.state.auth.user?.id) {
        state.userRatings.unshift(rating);
      }
    },
    
    UPDATE_RATING(state, updatedRating) {
      // Update in ratings array
      const ratingIndex = state.ratings.findIndex(r => r.id === updatedRating.id);
      if (ratingIndex !== -1) {
        state.ratings.splice(ratingIndex, 1, updatedRating);
      }
      
      // Update in userRatings array
      const userRatingIndex = state.userRatings.findIndex(r => r.id === updatedRating.id);
      if (userRatingIndex !== -1) {
        state.userRatings.splice(userRatingIndex, 1, updatedRating);
      }
      
      // Update current rating if it's the same
      if (state.currentRating && state.currentRating.id === updatedRating.id) {
        state.currentRating = updatedRating;
      }
    },
    
    DELETE_RATING(state, id) {
      state.ratings = state.ratings.filter(rating => rating.id !== id);
      state.userRatings = state.userRatings.filter(rating => rating.id !== id);
      
      if (state.currentRating && state.currentRating.id === id) {
        state.currentRating = null;
      }
    },
    
    SET_USER_RATINGS(state, ratings) {
      state.userRatings = ratings;
    },
    
    SET_CURRENT_RATING(state, rating) {
      state.currentRating = rating;
    },
    
    SET_RATINGS_LOADING(state, loading) {
      state.ratingsLoading = loading;
    },
    
    SET_USER_RATINGS_LOADING(state, loading) {
      state.userRatingsLoading = loading;
    },
    
    SET_RATINGS_ERROR(state, error) {
      state.ratingsError = error;
    },
    
    SET_USER_RATINGS_ERROR(state, error) {
      state.userRatingsError = error;
    },
    
    CLEAR_ERROR(state) {
      state.ratingsError = null;
      state.userRatingsError = null;
    },
    
    SET_RATING_PAGINATION(state, { totalPages, currentPage }) {
      if (totalPages !== undefined) state.totalRatingPages = totalPages;
      if (currentPage !== undefined) state.ratingPage = currentPage;
    },
    
    CLEAR_CURRENT_RATING(state) {
      state.currentRating = null;
    },
    
    CLEAR_RATINGS(state) {
      state.ratings = [];
      state.userRatings = [];
      state.currentRating = null;
    }
  },
  
  actions: {
    // Fetch ratings for a movie
    async fetchMovieRatings({ commit }, { movieId, page = 1, size = 10, sort = '-createdAt' } = {}) {
      try {
        commit('SET_RATINGS_LOADING', true);
        commit('CLEAR_ERROR');
        
        const response = await api.ratings.getByMovie(movieId, {
          page: page - 1,
          size,
          sort
        });
        
        commit('SET_RATINGS', response.data.content || response.data);
        commit('SET_RATING_PAGINATION', {
          totalPages: response.data.totalPages || 1,
          currentPage: page
        });
        
        commit('SET_RATINGS_LOADING', false);
        return response.data;
      } catch (error) {
        commit('SET_RATINGS_LOADING', false);
        commit('SET_RATINGS_ERROR', error.response?.data?.message || 'Failed to fetch ratings');
        throw error;
      }
    },
    
    // Fetch user's ratings
    async fetchUserRatings({ commit }) {
      try {
        commit('SET_USER_RATINGS_LOADING', true);
        commit('CLEAR_ERROR');
        
        const response = await api.ratings.getMyRatings();
        commit('SET_USER_RATINGS', response.data);
        commit('SET_USER_RATINGS_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_USER_RATINGS_LOADING', false);
        commit('SET_USER_RATINGS_ERROR', error.response?.data?.message || 'Failed to fetch your ratings');
        throw error;
      }
    },
    
    // Add a new rating
    async addRating({ commit, dispatch }, ratingData) {
      try {
        const response = await api.ratings.add(ratingData);
        
        commit('ADD_RATING', response.data);
        
        // Update movie average rating in movies module
        dispatch('movies/fetchMovieById', ratingData.movieId, { root: true });
        
        // Show success notification
        dispatch('addNotification', {
          type: 'success',
          title: 'Rating added',
          message: 'Your rating has been submitted successfully.'
        }, { root: true });
        
        return response.data;
      } catch (error) {
        throw error;
      }
    },
    
    // Update an existing rating
    async updateRating({ commit, dispatch }, { ratingId, ratingData }) {
      try {
        const response = await api.ratings.update(ratingId, ratingData);
        
        commit('UPDATE_RATING', response.data);
        
        // Update movie average rating in movies module
        const movieId = response.data.movieId || ratingData.movieId;
        if (movieId) {
          dispatch('movies/fetchMovieById', movieId, { root: true });
        }
        
        // Show success notification
        dispatch('addNotification', {
          type: 'success',
          title: 'Rating updated',
          message: 'Your rating has been updated successfully.'
        }, { root: true });
        
        return response.data;
      } catch (error) {
        throw error;
      }
    },
    
    // Delete a rating
    async deleteRatingById({ commit, dispatch }, ratingId) {
      try {
        // First get the rating to know which movie it belongs to
        const rating = this.getters['getRatingById'](ratingId);
        const movieId = rating?.movieId;
        
        await api.ratings.delete(ratingId);
        
        commit('DELETE_RATING', ratingId);
        
        // Update movie average rating in movies module
        if (movieId) {
          dispatch('movies/fetchMovieById', movieId, { root: true });
        }
        
        // Show success notification
        dispatch('addNotification', {
          type: 'success',
          title: 'Rating deleted',
          message: 'Your rating has been deleted successfully.'
        }, { root: true });
        
        return true;
      } catch (error) {
        throw error;
      }
    },
    
    // Fetch recent ratings
    async fetchRecentRatings({ commit }, limit = 20) {
      try {
        commit('SET_RATINGS_LOADING', true);
        
        const response = await api.ratings.getRecent(limit);
        commit('SET_RATINGS', response.data);
        commit('SET_RATINGS_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_RATINGS_LOADING', false);
        commit('SET_RATINGS_ERROR', error.response?.data?.message || 'Failed to fetch recent ratings');
        throw error;
      }
    },
    
    // Clear current rating
    clearCurrentRating({ commit }) {
      commit('CLEAR_CURRENT_RATING');
    },
    
    // Clear all ratings
    clearRatings({ commit }) {
      commit('CLEAR_RATINGS');
    },
    
    // Clear errors
    clearError({ commit }) {
      commit('CLEAR_ERROR');
    }
  }
};