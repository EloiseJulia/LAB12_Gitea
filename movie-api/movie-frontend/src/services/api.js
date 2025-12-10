import axios from 'axios';

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  }
});

// Request interceptor to add auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    // Handle common errors
    if (error.response) {
      const { status, data } = error.response;
      
      switch (status) {
        case 401:
          // Unauthorized - clear token and redirect to login
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login?error=session_expired';
          break;
          
        case 403:
          // Forbidden
          console.error('Forbidden:', data);
          break;
          
        case 404:
          // Not found
          console.error('Resource not found:', data);
          break;
          
        case 422:
          // Validation error
          console.error('Validation error:', data);
          break;
          
        case 429:
          // Rate limited
          console.error('Rate limited:', data);
          break;
          
        case 500:
          // Server error
          console.error('Server error:', data);
          break;
      }
    } else if (error.request) {
      // The request was made but no response was received
      console.error('No response received:', error.request);
    } else {
      // Something happened in setting up the request
      console.error('Request setup error:', error.message);
    }
    
    return Promise.reject(error);
  }
);

// API endpoints
const api = {
  // Auth endpoints
  auth: {
    login: (credentials) => apiClient.post('/auth/login', credentials),
    register: (userData) => apiClient.post('/auth/register', userData),
    getCurrentUser: () => apiClient.get('/auth/me'),
    changePassword: (passwordData) => apiClient.post('/auth/change-password', passwordData),
    deactivateAccount: () => apiClient.post('/auth/deactivate')
  },
  
  // Movie endpoints
  movies: {
    getAll: (params) => apiClient.get('/movies', { params }),
    getById: (id) => apiClient.get(`/movies/${id}`),
    getAverageRating: (id) => apiClient.get(`/movies/${id}/average`),
    search: (query, limit = 10) => apiClient.get(`/movies/search?query=${query}&limit=${limit}`),
    getByGenre: (genre) => apiClient.get(`/movies/genre/${genre}`),
    getTrending: (period = 'week', limit = 10) => apiClient.get(`/movies/trending?period=${period}&limit=${limit}`),
    create: (movieData) => apiClient.post('/movies', movieData),
    update: (id, movieData) => apiClient.put(`/movies/${id}`, movieData),
    delete: (id) => apiClient.delete(`/movies/${id}`)
  },
  
  // Rating endpoints
  ratings: {
    add: (ratingData) => apiClient.post('/ratings', ratingData),
    getByMovie: (movieId, params) => apiClient.get(`/ratings/movie/${movieId}`, { params }),
    getMyRatings: () => apiClient.get('/ratings/my-ratings'),
    update: (ratingId, ratingData) => apiClient.put(`/ratings/${ratingId}`, ratingData),
    delete: (ratingId) => apiClient.delete(`/ratings/${ratingId}`),
    getRecent: (limit = 20) => apiClient.get(`/ratings/recent?limit=${limit}`)
  },
  
  // User endpoints (admin only)
  users: {
    getAll: () => apiClient.get('/admin/users'),
    getById: (id) => apiClient.get(`/admin/users/${id}`),
    update: (id, userData) => apiClient.put(`/admin/users/${id}`, userData),
    delete: (id) => apiClient.delete(`/admin/users/${id}`)
  },
  
  // Stats endpoints
  stats: {
    getOverview: () => apiClient.get('/stats/overview'),
    getUserStats: (userId) => apiClient.get(`/stats/user/${userId}`),
    getMovieStats: (movieId) => apiClient.get(`/stats/movie/${movieId}`)
  }
};

// Helper function to set auth token
export const setAuthToken = (token) => {
  if (token) {
    apiClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    localStorage.setItem('token', token);
  } else {
    delete apiClient.defaults.headers.common['Authorization'];
    localStorage.removeItem('token');
  }
};

// Helper function to clear auth
export const clearAuth = () => {
  delete apiClient.defaults.headers.common['Authorization'];
  localStorage.removeItem('token');
  localStorage.removeItem('user');
};

export default api;