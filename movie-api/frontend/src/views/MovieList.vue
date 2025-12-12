<template>
  <div>
    <h1 class="page-title">Movies</h1>
    
    <div v-if="loading" class="loading">Loading movies...</div>
    <div v-else-if="error" class="alert alert-error">{{ error }}</div>
    
    <div class="movie-grid">
      <MovieCard 
        v-for="movie in movies" 
        :key="movie.id" 
        :movie="movie"
        @rate="openRatingModal"
        @view-ratings="openRatingsModal"
      />
    </div>

    <!-- Rating Modal -->
    <div v-if="showRatingModal" class="modal-overlay" @click.self="closeRatingModal">
      <div class="modal">
        <h3 class="modal-title">Rate: {{ selectedMovie?.title }}</h3>
        
        <div v-if="!token" class="alert alert-error">
          Please login to add ratings
        </div>
        
        <form v-else @submit.prevent="submitRating">
          <div class="form-group">
            <label class="form-label">Your Rating</label>
            <div class="rating-input">
              <span 
                v-for="star in 5" 
                :key="star" 
                class="rating-star"
                @click="newRating.stars = star"
              >
                {{ star <= newRating.stars ? '⭐' : '☆' }}
              </span>
            </div>
          </div>
          
          <div class="form-group">
            <label class="form-label">Your Name</label>
            <input 
              v-model="newRating.userName" 
              type="text" 
              class="form-input" 
              required
              minlength="2"
            />
          </div>
          
          <div class="form-group">
            <label class="form-label">Comment (optional)</label>
            <input 
              v-model="newRating.comment" 
              type="text" 
              class="form-input"
            />
          </div>
          
          <div v-if="ratingError" class="alert alert-error">{{ ratingError }}</div>
          <div v-if="ratingSuccess" class="alert alert-success">Rating added!</div>
          
          <div style="display: flex; gap: 1rem; margin-top: 1rem;">
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              {{ submitting ? 'Submitting...' : 'Submit Rating' }}
            </button>
            <button type="button" @click="closeRatingModal" class="btn btn-secondary">
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Ratings Modal -->
    <div v-if="showRatingsModal" class="modal-overlay" @click.self="closeRatingsModal">
      <div class="modal">
        <h3 class="modal-title">Comments: {{ selectedMovie?.title }}</h3>
        <RatingList :movieId="selectedMovie?.id" />
        <div style="text-align: center; margin-top: 1rem;">
          <button @click="closeRatingsModal" class="btn btn-secondary">
            Close
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { movieService, ratingService } from '../services/api.js'
import MovieCard from '../components/MovieCard.vue'
import RatingList from '../components/RatingList.vue'

export default {
  components: { MovieCard, RatingList },
  props: ['token'],
  data() {
    return {
      movies: [],
      loading: true,
      error: null,
      showRatingModal: false,
      showRatingsModal: false,
      selectedMovie: null,
      newRating: {
        stars: 5,
        userName: '',
        comment: ''
      },
      submitting: false,
      ratingError: null,
      ratingSuccess: false
    }
  },
  async created() {
    await this.loadMovies()
  },
  methods: {
    async loadMovies() {
      try {
        this.loading = true
        const response = await movieService.getAllMovies()
        this.movies = response.data
      } catch (err) {
        this.error = 'Failed to load movies'
        console.error(err)
      } finally {
        this.loading = false
      }
    },
    openRatingModal(movie) {
      this.selectedMovie = movie
      this.showRatingModal = true
      this.ratingError = null
      this.ratingSuccess = false
      this.newRating = { stars: 5, userName: '', comment: '' }
    },
    closeRatingModal() {
      this.showRatingModal = false
      this.selectedMovie = null
    },
    openRatingsModal(movie) {
      this.selectedMovie = movie
      this.showRatingsModal = true
    },
    closeRatingsModal() {
      this.showRatingsModal = false
      this.selectedMovie = null
    },
    async submitRating() {
      this.submitting = true
      this.ratingError = null
      this.ratingSuccess = false
      
      try {
        await ratingService.addRating({
          movieId: this.selectedMovie.id,
          userName: this.newRating.userName,
          stars: this.newRating.stars,
          comment: this.newRating.comment || null
        })
        this.ratingSuccess = true
        await this.loadMovies()
        setTimeout(() => this.closeRatingModal(), 1500)
      } catch (err) {
        this.ratingError = err.response?.data?.message || 'Failed to add rating'
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>
