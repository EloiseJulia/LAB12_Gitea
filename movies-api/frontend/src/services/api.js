import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Add auth token to requests
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Auth API
export const authApi = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData)
}

// Movies API
export const moviesApi = {
  getAll: () => api.get('/movies'),
  getById: (id) => api.get(`/movies/${id}`),
  getAverageRating: (id) => api.get(`/movies/${id}/average`)
}

// Ratings API
export const ratingsApi = {
  getByMovie: (movieId) => api.get(`/ratings/movie/${movieId}`),
  add: (ratingData) => api.post('/ratings', ratingData)
}

export default api

