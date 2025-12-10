import axios from 'axios';

const apiClient = axios.create({
  baseURL: '/api', // Use a relative URL, will be proxied by Nginx
});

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

export const login = (username, password) => {
  return apiClient.post('/auth/signin', { username, password });
};

export const getMovies = () => {
  return apiClient.get('/movies');
};

export const getMovie = (id) => {
  return apiClient.get(`/movies/${id}`);
};

export const getRatingsForMovie = (id) => {
  return apiClient.get(`/ratings/movie/${id}`);
};

export const addRating = (ratingData) => {
  return apiClient.post('/ratings', ratingData);
};

export default apiClient;
