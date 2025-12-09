<template>
  <div class="home">
    <header class="hero">
      <h1>Discover & Rate Movies</h1>
      <p>Browse our collection and share your ratings</p>
    </header>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading movies...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="fetchMovies" class="btn btn-retry">Retry</button>
    </div>

    <div v-else class="movies-grid">
      <MovieCard 
        v-for="movie in movies" 
        :key="movie.id" 
        :movie="movie"
        @rate="openRatingModal"
      />
    </div>

    <!-- Rating Modal -->
    <div v-if="showRatingModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <h2>Rate: {{ selectedMovie?.title }}</h2>
        <form @submit.prevent="submitRating">
          <div class="form-group">
            <label>Your Rating</label>
            <div class="star-rating">
              <button 
                v-for="star in 5" 
                :key="star" 
                type="button"
                @click="newRating.stars = star"
                :class="{ active: star <= newRating.stars }"
                class="star-btn"
              >
                ★
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>Your Name</label>
            <input v-model="newRating.userName" type="text" required placeholder="Enter your name">
          </div>
          <div class="form-group">
            <label>Comment (optional)</label>
            <textarea v-model="newRating.comment" placeholder="Write your review..."></textarea>
          </div>
          <div class="modal-actions">
            <button type="button" @click="closeModal" class="btn btn-cancel">Cancel</button>
            <button type="submit" class="btn btn-submit" :disabled="submitting">
              {{ submitting ? 'Submitting...' : 'Submit Rating' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { moviesApi, ratingsApi } from '../services/api.js'
import MovieCard from '../components/MovieCard.vue'

export default {
  name: 'Home',
  components: {
    MovieCard
  },
  data() {
    return {
      movies: [],
      loading: true,
      error: null,
      showRatingModal: false,
      selectedMovie: null,
      submitting: false,
      newRating: {
        stars: 5,
        userName: '',
        comment: ''
      }
    }
  },
  mounted() {
    this.fetchMovies()
  },
  methods: {
    async fetchMovies() {
      this.loading = true
      this.error = null
      try {
        const response = await moviesApi.getAll()
        this.movies = response.data
      } catch (err) {
        this.error = 'Failed to load movies. Please try again.'
        console.error('Error fetching movies:', err)
      } finally {
        this.loading = false
      }
    },
    openRatingModal(movie) {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$router.push('/login')
        return
      }
      this.selectedMovie = movie
      this.newRating = {
        stars: 5,
        userName: localStorage.getItem('username') || '',
        comment: ''
      }
      this.showRatingModal = true
    },
    closeModal() {
      this.showRatingModal = false
      this.selectedMovie = null
    },
    async submitRating() {
      this.submitting = true
      try {
        await ratingsApi.add({
          movieId: this.selectedMovie.id,
          userName: this.newRating.userName,
          stars: this.newRating.stars,
          comment: this.newRating.comment
        })
        this.closeModal()
        this.fetchMovies()
      } catch (err) {
        alert('Failed to submit rating. Please try again.')
        console.error('Error submitting rating:', err)
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.home {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.hero {
  text-align: center;
  margin-bottom: 3rem;
}

.hero h1 {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
  background: linear-gradient(90deg, #fff, #e94560);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero p {
  color: #888;
  font-size: 1.1rem;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(233, 69, 96, 0.3);
  border-top-color: #e94560;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-message {
  text-align: center;
  padding: 2rem;
  color: #e94560;
}

.btn-retry {
  margin-top: 1rem;
  background: #e94560;
  color: white;
  padding: 0.75rem 1.5rem;
}

.movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: #1a1a2e;
  border-radius: 16px;
  padding: 2rem;
  width: 100%;
  max-width: 450px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.modal h2 {
  margin-bottom: 1.5rem;
  color: #e94560;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  color: #fff;
  font-family: inherit;
}

.form-group textarea {
  min-height: 100px;
  resize: vertical;
}

.star-rating {
  display: flex;
  gap: 0.5rem;
}

.star-btn {
  background: none;
  border: none;
  font-size: 2rem;
  color: #555;
  cursor: pointer;
  transition: color 0.2s, transform 0.2s;
}

.star-btn:hover,
.star-btn.active {
  color: #ffd700;
  transform: scale(1.1);
}

.modal-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1.5rem;
}

.btn-cancel {
  flex: 1;
  background: transparent;
  color: #888;
  border: 1px solid #888;
}

.btn-submit {
  flex: 1;
  background: #e94560;
  color: white;
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>

