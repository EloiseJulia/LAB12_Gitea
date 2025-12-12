import axios from 'axios'

const API_BASE = '/api'

const api = axios.create({
  baseURL: API_BASE,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Add auth token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const movieService = {
  getAllMovies() {
    return api.get('/movies')
  },
  
  getMovieById(id) {
    return api.get(`/movies/${id}`)
  },
  
  getAverageRating(id) {
    return api.get(`/movies/${id}/average`)
  }
}

export const ratingService = {
  getRatingsByMovie(movieId, page = 0, size = 5) {
    return api.get(`/ratings/movie/${movieId}?page=${page}&size=${size}`)
  },
  
  addRating(rating) {
    return api.post('/ratings', rating)
  }
}

export const authService = {
  login(username, password) {
    return api.post('/auth/login', { username, password })
  },
  
  register(username, password) {
    return api.post('/auth/register', { username, password })
  }
}

export default api
