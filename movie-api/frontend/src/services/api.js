import axios from 'axios';

// Configure base URL - use environment variable or default
// Note: In Docker, browser makes requests, so use localhost:8080 (not app:8080)
// The API container exposes port 8080 to the host
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include JWT token
api.interceptors.request.use(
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

// Add response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - clear token and redirect to login
      localStorage.removeItem('token');
      localStorage.removeItem('username');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const register = async (username, password, email) => {
  const response = await api.post('/auth/register', {
    username,
    password,
    email,
  });
  return response.data;
};

export const login = async (username, password) => {
  const response = await api.post('/auth/login', {
    username,
    password,
  });
  return response.data;
};

// Movie API
export const getAllMovies = async () => {
  const response = await api.get('/movies');
  return response.data;
};

export const getMovieById = async (id) => {
  const response = await api.get(`/movies/${id}`);
  return response.data;
};

export const getAverageRating = async (id) => {
  const response = await api.get(`/movies/${id}/average`);
  return response.data;
};

// Rating API
export const addRating = async (movieId, userName, stars, comment = '') => {
  const response = await api.post('/ratings', {
    movieId,
    userName,
    stars,
    comment,
  });
  return response.data;
};

export const getRatingsByMovie = async (movieId) => {
  const response = await api.get(`/ratings/movie/${movieId}`);
  return response.data;
};

export default api;

