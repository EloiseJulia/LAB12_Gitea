import api from '../../services/api';

export default {
  namespaced: true,
  
  state: {
    movies: [],
    currentMovie: null,
    similarMovies: [],
    loading: false,
    movieLoading: false,
    error: null,
    movieError: null,
    totalPages: 0,
    currentPage: 1,
    pageSize: 20
  },
  
  getters: {
    movies: state => state.movies,
    currentMovie: state => state.currentMovie,
    similarMovies: state => state.similarMovies,
    isLoading: state => state.loading,
    movieLoading: state => state.movieLoading,
    getError: state => state.error,
    movieError: state => state.movieError,
    totalPages: state => state.totalPages,
    currentPage: state => state.currentPage,
    pageSize: state => state.pageSize,
    
    // Get movie by ID
    getMovieById: (state) => (id) => {
      return state.movies.find(movie => movie.id === id) || state.currentMovie;
    },
    
    // Get movies by genre
    getMoviesByGenre: (state) => (genre) => {
      return state.movies.filter(movie => movie.genre === genre);
    },
    
    // Get top rated movies
    topRatedMovies: (state) => (limit = 10) => {
      return [...state.movies]
        .filter(movie => movie.averageRating > 0)
        .sort((a, b) => b.averageRating - a.averageRating)
        .slice(0, limit);
    },
    
    // Get trending movies (most ratings in last week)
    trendingMovies: (state) => (limit = 10) => {
      return [...state.movies]
        .filter(movie => movie.recentRatings > 0)
        .sort((a, b) => b.recentRatings - a.recentRatings)
        .slice(0, limit);
    },
    
    // Get newest movies
    newestMovies: (state) => (limit = 10) => {
      return [...state.movies]
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .slice(0, limit);
    }
  },
  
  mutations: {
    SET_MOVIES(state, movies) {
      state.movies = movies;
    },
    
    ADD_MOVIE(state, movie) {
      state.movies.unshift(movie);
    },
    
    UPDATE_MOVIE(state, updatedMovie) {
      const index = state.movies.findIndex(m => m.id === updatedMovie.id);
      if (index !== -1) {
        state.movies.splice(index, 1, updatedMovie);
      }
      
      if (state.currentMovie && state.currentMovie.id === updatedMovie.id) {
        state.currentMovie = updatedMovie;
      }
    },
    
    DELETE_MOVIE(state, id) {
      state.movies = state.movies.filter(movie => movie.id !== id);
      if (state.currentMovie && state.currentMovie.id === id) {
        state.currentMovie = null;
      }
    },
    
    SET_CURRENT_MOVIE(state, movie) {
      state.currentMovie = movie;
    },
    
    SET_SIMILAR_MOVIES(state, movies) {
      state.similarMovies = movies;
    },
    
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    
    SET_MOVIE_LOADING(state, loading) {
      state.movieLoading = loading;
    },
    
    SET_ERROR(state, error) {
      state.error = error;
    },
    
    SET_MOVIE_ERROR(state, error) {
      state.movieError = error;
    },
    
    CLEAR_ERROR(state) {
      state.error = null;
      state.movieError = null;
    },
    
    SET_PAGINATION(state, { totalPages, currentPage }) {
      if (totalPages !== undefined) state.totalPages = totalPages;
      if (currentPage !== undefined) state.currentPage = currentPage;
    },
    
    CLEAR_CURRENT_MOVIE(state) {
      state.currentMovie = null;
    }
  },
  
  actions: {
    // Fetch all movies with pagination
    async fetchMovies({ commit, state }, { page = 1, size = 20 } = {}) {
      try {
        commit('SET_LOADING', true);
        commit('CLEAR_ERROR');
        
        const response = await api.movies.getAll({
          page: page - 1,
          size
        });
        
        commit('SET_MOVIES', response.data.content || response.data);
        commit('SET_PAGINATION', {
          totalPages: response.data.totalPages || 1,
          currentPage: page
        });
        
        commit('SET_LOADING', false);
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to fetch movies');
        throw error;
      }
    },
    
    // Fetch movie by ID
    async fetchMovieById({ commit }, id) {
      try {
        commit('SET_MOVIE_LOADING', true);
        commit('CLEAR_ERROR');
        
        const response = await api.movies.getById(id);
        commit('SET_CURRENT_MOVIE', response.data);
        commit('SET_MOVIE_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_MOVIE_LOADING', false);
        commit('SET_MOVIE_ERROR', error.response?.data?.message || 'Failed to fetch movie');
        throw error;
      }
    },
    
    // Search movies
    async searchMovies({ commit }, query) {
      try {
        commit('SET_LOADING', true);
        
        const response = await api.movies.search(query);
        commit('SET_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Search failed');
        throw error;
      }
    },
    
    // Search movies by query
    async searchMoviesByQuery({ commit }, query) {
      try {
        const response = await api.movies.search(query);
        return response.data;
      } catch (error) {
        throw error;
      }
    },
    
    // Get movies by genre
    async fetchMoviesByGenre({ commit }, genre) {
      try {
        commit('SET_LOADING', true);
        
        const response = await api.movies.getByGenre(genre);
        commit('SET_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to fetch movies by genre');
        throw error;
      }
    },
    
    // Get trending movies
    async fetchTrendingMovies({ commit }, { period = 'week', limit = 10 } = {}) {
      try {
        commit('SET_LOADING', true);
        
        const response = await api.movies.getTrending(period, limit);
        commit('SET_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to fetch trending movies');
        throw error;
      }
    },
    
    // Get similar movies by genre
    async fetchSimilarMoviesByGenre({ commit }, genre) {
      try {
        const response = await api.movies.getByGenre(genre);
        // Exclude current movie
        const similarMovies = response.data.filter(movie => 
          movie.id !== this.state.movies.currentMovie?.id
        ).slice(0, 5);
        
        commit('SET_SIMILAR_MOVIES', similarMovies);
        return similarMovies;
      } catch (error) {
        console.error('Failed to fetch similar movies:', error);
        commit('SET_SIMILAR_MOVIES', []);
        return [];
      }
    },
    
    // Create movie (admin only)
    async createMovie({ commit }, movieData) {
      try {
        commit('SET_LOADING', true);
        
        const response = await api.movies.create(movieData);
        commit('ADD_MOVIE', response.data);
        commit('SET_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to create movie');
        throw error;
      }
    },
    
    // Update movie (admin only)
    async updateMovie({ commit }, { id, movieData }) {
      try {
        commit('SET_LOADING', true);
        
        const response = await api.movies.update(id, movieData);
        commit('UPDATE_MOVIE', response.data);
        commit('SET_LOADING', false);
        
        return response.data;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to update movie');
        throw error;
      }
    },
    
    // Delete movie (admin only)
    async deleteMovie({ commit }, id) {
      try {
        commit('SET_LOADING', true);
        
        await api.movies.delete(id);
        commit('DELETE_MOVIE', id);
        commit('SET_LOADING', false);
        
        return true;
      } catch (error) {
        commit('SET_LOADING', false);
        commit('SET_ERROR', error.response?.data?.message || 'Failed to delete movie');
        throw error;
      }
    },
    
    // Get average rating for movie
    async getAverageRating({ commit }, id) {
      try {
        const response = await api.movies.getAverageRating(id);
        return response.data;
      } catch (error) {
        throw error;
      }
    },
    
    // Clear current movie
    clearCurrentMovie({ commit }) {
      commit('CLEAR_CURRENT_MOVIE');
    },
    
    // Clear errors
    clearError({ commit }) {
      commit('CLEAR_ERROR');
    }
  }
};