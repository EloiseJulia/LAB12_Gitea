<template>
  <div class="home">
    <div class="page-header">
      <h1>Discover Movies</h1>
      <p>Browse and rate your favorite films</p>
    </div>
    
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading movies...</p>
    </div>
    
    <div v-else-if="error" class="alert alert-error">
      {{ error }}
    </div>
    
    <div v-else class="movies-grid">
      <div 
        v-for="movie in movies" 
        :key="movie.id" 
        class="card movie-card"
        @click="goToMovie(movie.id)"
      >
        <h3>{{ movie.title }}</h3>
        <div class="movie-meta">
          <span class="movie-tag">{{ movie.genre || 'N/A' }}</span>
          <span class="movie-tag">{{ movie.releaseDate?.substring(0, 4) || 'N/A' }}</span>
        </div>
        <div class="movie-rating">
          <span>⭐</span>
          <span>{{ formatRating(movie.averageRating) }}</span>
          <span class="rating-count">({{ movie.ratingCount || 0 }} ratings)</span>
        </div>
        <p class="movie-description">{{ movie.description || 'No description available.' }}</p>
        <p class="movie-director">Directed by {{ movie.director }}</p>
      </div>
    </div>
    
    <div v-if="!loading && !error && movies.length === 0" class="no-movies">
      <p>No movies found. Be the first to add one!</p>
    </div>
  </div>
</template>

<script>
import { moviesApi } from '../services/api'

export default {
  name: 'HomeView',
  data() {
    return {
      movies: [],
      loading: true,
      error: null
    }
  },
  async mounted() {
    await this.fetchMovies()
  },
  methods: {
    async fetchMovies() {
      try {
        this.loading = true
        this.error = null
        const response = await moviesApi.getAll()
        this.movies = response.data
      } catch (err) {
        this.error = 'Failed to load movies. Please try again later.'
        console.error('Error fetching movies:', err)
      } finally {
        this.loading = false
      }
    },
    goToMovie(id) {
      this.$router.push(`/movie/${id}`)
    },
    formatRating(rating) {
      return rating ? rating.toFixed(1) : '0.0'
    }
  }
}
</script>

<style scoped>
.rating-count {
  color: var(--color-text-secondary);
  font-weight: normal;
  font-size: 0.875rem;
}

.movie-director {
  color: var(--color-text-secondary);
  font-size: 0.875rem;
  margin-top: 0.75rem;
  font-style: italic;
}

.no-movies {
  text-align: center;
  padding: 3rem;
  color: var(--color-text-secondary);
}
</style>

