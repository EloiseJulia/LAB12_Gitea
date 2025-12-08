<template>
  <div class="movie-detail">
    <router-link to="/" class="back-link">← Back to Movies</router-link>
    
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading movie details...</p>
    </div>
    
    <div v-else-if="error" class="alert alert-error">
      {{ error }}
    </div>
    
    <template v-else>
      <div class="movie-detail-header card">
        <h1>{{ movie.title }}</h1>
        <div class="movie-meta">
          <span class="movie-tag">{{ movie.genre || 'N/A' }}</span>
          <span class="movie-tag">{{ movie.releaseDate }}</span>
        </div>
        <p class="director">Directed by <strong>{{ movie.director }}</strong></p>
        <p class="description">{{ movie.description }}</p>
        
        <div class="movie-stats">
          <div class="stat">
            <div class="stat-value">⭐ {{ formatRating(movie.averageRating) }}</div>
            <div class="stat-label">Average Rating</div>
          </div>
          <div class="stat">
            <div class="stat-value">{{ movie.ratingCount || 0 }}</div>
            <div class="stat-label">Total Ratings</div>
          </div>
        </div>
      </div>
      
      <div class="ratings-section">
        <h2>Reviews & Ratings</h2>
        
        <!-- Rating Form (only if logged in) -->
        <div v-if="isLoggedIn" class="rating-form">
          <h3>Add Your Rating</h3>
          <div class="form-group">
            <label>Score (1-10)</label>
            <input 
              type="number" 
              v-model.number="newRating.score" 
              min="1" 
              max="10" 
              class="form-input"
              placeholder="Enter score (1-10)"
            >
          </div>
          <div class="form-group">
            <label>Comment (optional)</label>
            <textarea 
              v-model="newRating.comment" 
              class="form-input"
              rows="3"
              placeholder="Share your thoughts..."
            ></textarea>
          </div>
          <button @click="submitRating" class="btn btn-accent" :disabled="submitting">
            {{ submitting ? 'Submitting...' : 'Submit Rating' }}
          </button>
          <div v-if="ratingError" class="alert alert-error" style="margin-top: 1rem;">
            {{ ratingError }}
          </div>
          <div v-if="ratingSuccess" class="alert alert-success" style="margin-top: 1rem;">
            {{ ratingSuccess }}
          </div>
        </div>
        
        <div v-else class="card">
          <p>Please <router-link to="/login">login</router-link> to rate this movie.</p>
        </div>
        
        <!-- Existing Ratings -->
        <div v-if="ratings.length > 0" class="ratings-list">
          <div v-for="rating in ratings" :key="rating.id" class="rating-card">
            <div class="rating-header">
              <span class="rating-score">⭐ {{ rating.score }}/10</span>
              <span class="rating-user">{{ rating.username }}</span>
            </div>
            <p v-if="rating.comment" class="rating-comment">{{ rating.comment }}</p>
            <p v-else class="rating-comment" style="font-style: italic; color: var(--color-text-secondary);">
              No comment provided
            </p>
          </div>
        </div>
        
        <div v-else class="no-ratings card">
          <p>No ratings yet. Be the first to rate this movie!</p>
        </div>
      </div>
    </template>
  </div>
</template>

<script>
import { moviesApi, ratingsApi } from '../services/api'

export default {
  name: 'MovieDetailView',
  data() {
    return {
      movie: {},
      ratings: [],
      loading: true,
      error: null,
      newRating: {
        score: 8,
        comment: ''
      },
      submitting: false,
      ratingError: null,
      ratingSuccess: null
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('token')
    }
  },
  async mounted() {
    await this.fetchMovieData()
  },
  methods: {
    async fetchMovieData() {
      try {
        this.loading = true
        this.error = null
        
        const movieId = this.$route.params.id
        
        const [movieRes, ratingsRes] = await Promise.all([
          moviesApi.getById(movieId),
          ratingsApi.getByMovie(movieId)
        ])
        
        this.movie = movieRes.data
        this.ratings = ratingsRes.data
      } catch (err) {
        this.error = 'Failed to load movie details. Please try again.'
        console.error('Error:', err)
      } finally {
        this.loading = false
      }
    },
    formatRating(rating) {
      return rating ? rating.toFixed(1) : '0.0'
    },
    async submitRating() {
      if (this.newRating.score < 1 || this.newRating.score > 10) {
        this.ratingError = 'Score must be between 1 and 10'
        return
      }
      
      try {
        this.submitting = true
        this.ratingError = null
        this.ratingSuccess = null
        
        await ratingsApi.create({
          movieId: this.movie.id,
          score: this.newRating.score,
          comment: this.newRating.comment
        })
        
        this.ratingSuccess = 'Rating submitted successfully!'
        this.newRating = { score: 8, comment: '' }
        
        // Refresh data
        await this.fetchMovieData()
      } catch (err) {
        this.ratingError = err.response?.data?.message || 'Failed to submit rating. Please try again.'
        console.error('Error submitting rating:', err)
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.director {
  color: var(--color-text-secondary);
  margin: 1rem 0;
}

.description {
  color: var(--color-text-primary);
  line-height: 1.8;
}

.rating-form h3 {
  margin-bottom: 1rem;
}

textarea.form-input {
  resize: vertical;
  min-height: 80px;
}

.ratings-list {
  margin-top: 1rem;
}

.no-ratings {
  text-align: center;
  color: var(--color-text-secondary);
}
</style>

