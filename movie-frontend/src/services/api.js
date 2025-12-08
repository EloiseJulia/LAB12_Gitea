import axios from 'axios'

// Create axios instance with base configuration
const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor - add auth token
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// Response interceptor - handle errors
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// Auth API
export const authApi = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData)
}

// Movies API
export const moviesApi = {
  getAll: () => api.get('/movies'),
  getById: (id) => api.get(`/movies/${id}`),
  create: (movie) => api.post('/movies', movie),
  update: (id, movie) => api.put(`/movies/${id}`, movie),
  delete: (id) => api.delete(`/movies/${id}`),
  search: (title) => api.get('/movies/search', { params: { title } })
}

// Ratings API
export const ratingsApi = {
  getByMovie: (movieId) => api.get(`/ratings/movie/${movieId}`),
  create: (rating) => api.post('/ratings', rating),
  update: (id, rating) => api.put(`/ratings/${id}`, rating),
  delete: (id) => api.delete(`/ratings/${id}`),
  getAverage: (movieId) => api.get(`/ratings/movie/${movieId}/average`)
}

export default api

