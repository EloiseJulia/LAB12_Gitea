<template>
  <div class="add-rating-container">
    <div v-if="!movie" class="movie-selection">
      <h2>Rate a Movie</h2>
      <p>Select a movie to rate:</p>
      
      <div class="search-container">
        <div class="search-box">
          <i class="fas fa-search"></i>
          <input 
            v-model="movieSearch" 
            @input="searchMovies"
            placeholder="Search movies..."
            type="text"
          >
        </div>
      </div>
      
      <div v-if="searchLoading" class="loading">
        <div class="spinner"></div>
        <p>Searching movies...</p>
      </div>
      
      <div v-else-if="searchError" class="error">
        <i class="fas fa-exclamation-triangle"></i>
        <p>{{ searchError }}</p>
      </div>
      
      <div v-else-if="searchedMovies.length === 0 && movieSearch" class="no-results">
        <i class="fas fa-film"></i>
        <p>No movies found matching "{{ movieSearch }}"</p>
      </div>
      
      <div v-else class="movie-options">
        <div 
          v-for="movieOption in searchedMovies" 
          :key="movieOption.id"
          class="movie-option"
          @click="selectMovie(movieOption)"
        >
          <div class="option-poster">
            <i class="fas fa-film"></i>
          </div>
          <div class="option-info">
            <h4>{{ movieOption.title }}</h4>
            <p>{{ movieOption.director }} • {{ movieOption.releaseYear }} • {{ movieOption.genre }}</p>
            <div class="option-rating">
              <i class="fas fa-star"></i>
              <span>{{ movieOption.averageRating ? movieOption.averageRating.toFixed(1) : 'No ratings yet' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="rating-form">
      <div class="form-header">
        <h2>Rate: {{ movie.title }}</h2>
        <button @click="cancelRating" class="change-movie-btn">
          <i class="fas fa-exchange-alt"></i> Change Movie
        </button>
      </div>
      
      <div class="movie-info">
        <div class="info-item">
          <i class="fas fa-user"></i>
          <span>Director: {{ movie.director }}</span>
        </div>
        <div class="info-item">
          <i class="fas fa-calendar"></i>
          <span>Year: {{ movie.releaseYear }}</span>
        </div>
        <div class="info-item">
          <i class="fas fa-tag"></i>
          <span>Genre: {{ movie.genre }}</span>
        </div>
        <div v-if="movie.averageRating" class="info-item">
          <i class="fas fa-star"></i>
          <span>Current Rating: {{ movie.averageRating.toFixed(1) }} ({{ movie.totalRatings }} ratings)</span>
        </div>
      </div>
      
      <div class="rating-section">
        <h3>Your Rating</h3>
        <div class="stars-selector">
          <div class="stars-display">
            <span 
              v-for="n in 5" 
              :key="n" 
              class="star"
              @mouseenter="hoverRating = n"
              @mouseleave="hoverRating = 0"
              @click="selectedStars = n"
            >
              <i :class="[
                'fas',
                n <= (hoverRating || selectedStars) ? 'fa-star' : 'far fa-star',
                n <= (hoverRating || selectedStars) ? 'selected' : ''
              ]"></i>
            </span>
          </div>
          <div class="stars-label">{{ getStarsLabel(selectedStars) }}</div>
          <div class="stars-description">{{ getStarsDescription(selectedStars) }}</div>
        </div>
      </div>
      
      <div class="comment-section">
        <h3>Your Review (Optional)</h3>
        <textarea 
          v-model="comment" 
          placeholder="Share your thoughts about this movie... What did you like or dislike? Would you recommend it?"
          rows="5"
          maxlength="500"
        ></textarea>
        <div class="char-count">{{ comment.length }}/500</div>
        
        <div class="review-tips">
          <h4><i class="fas fa-lightbulb"></i> Review Tips:</h4>
          <ul>
            <li>Be specific about what you liked or disliked</li>
            <li>Compare to similar movies if relevant</li>
            <li>Avoid spoilers or use spoiler warnings</li>
            <li>Keep it respectful and constructive</li>
          </ul>
        </div>
      </div>
      
      <div v-if="error" class="error-message">
        <i class="fas fa-exclamation-circle"></i>
        {{ error }}
      </div>
      
      <div class="form-actions">
        <button @click="cancelRating" class="cancel-btn">
          Cancel
        </button>
        <button 
          @click="submitRating" 
          :disabled="!selectedStars || submitting"
          class="submit-btn"
        >
          <span v-if="submitting">
            <i class="fas fa-spinner fa-spin"></i> Submitting...
          </span>
          <span v-else>
            <i class="fas fa-star"></i> Submit Rating
          </span>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapState } from 'vuex';
import _ from 'lodash';

export default {
  name: 'AddRating',
  data() {
    return {
      movie: null,
      movieSearch: '',
      searchedMovies: [],
      searchLoading: false,
      searchError: null,
      selectedStars: 0,
      hoverRating: 0,
      comment: '',
      submitting: false,
      error: null,
      debouncedSearch: null
    };
  },
  computed: {
    ...mapState({
      isAuthenticated: state => state.auth.isAuthenticated,
      user: state => state.auth.user
    })
  },
  created() {
    if (!this.isAuthenticated) {
      this.$router.push('/login');
      return;
    }
    
    // Initialize debounced search
    this.debouncedSearch = _.debounce(this.performSearch, 300);
    
    // Load initial movies
    this.searchMovies();
  },
  methods: {
    ...mapActions('movies', ['searchMoviesByQuery', 'addRating']),
    
    async searchMovies() {
      if (!this.movieSearch) {
        this.searchedMovies = [];
        return;
      }
      
      this.searchLoading = true;
      this.searchError = null;
      
      try {
        const movies = await this.searchMoviesByQuery(this.movieSearch);
        this.searchedMovies = movies.slice(0, 10); // Limit to 10 results
      } catch (error) {
        this.searchError = 'Failed to search movies. Please try again.';
        console.error('Search error:', error);
      } finally {
        this.searchLoading = false;
      }
    },
    
    performSearch() {
      if (this.movieSearch.length >= 2) {
        this.searchMovies();
      } else {
        this.searchedMovies = [];
      }
    },
    
    selectMovie(movie) {
      this.movie = movie;
      // Check if user already rated this movie
      this.checkExistingRating();
    },
    
    async checkExistingRating() {
      // This would typically be an API call to check if user already rated
      // For now, we'll assume no existing rating
    },
    
    cancelRating() {
      this.movie = null;
      this.selectedStars = 0;
      this.comment = '';
      this.error = null;
    },
    
    getStarsLabel(stars) {
      const labels = {
        0: 'Select your rating',
        1: 'Poor',
        2: 'Fair',
        3: 'Good',
        4: 'Very Good',
        5: 'Excellent'
      };
      return labels[stars];
    },
    
    getStarsDescription(stars) {
      const descriptions = {
        1: 'Not my cup of tea',
        2: 'Had some issues',
        3: 'Pretty good overall',
        4: 'Really enjoyed it',
        5: 'Absolutely loved it'
      };
      return descriptions[stars] || '';
    },
    
    async submitRating() {
      if (!this.selectedStars) {
        this.error = 'Please select a rating';
        return;
      }
      
      if (this.comment.length > 500) {
        this.error = 'Review must be 500 characters or less';
        return;
      }
      
      this.submitting = true;
      this.error = null;
      
      try {
        const ratingData = {
          movieId: this.movie.id,
          stars: this.selectedStars,
          comment: this.comment
        };
        
        await this.addRating(ratingData);
        
        // Show success message
        this.$notify({
          title: 'Success!',
          text: `Your rating for "${this.movie.title}" has been submitted.`,
          type: 'success'
        });
        
        // Navigate to movie detail page
        this.$router.push(`/movie/${this.movie.id}`);
      } catch (error) {
        if (error.response?.status === 409) {
          this.error = 'You have already rated this movie. You can edit your existing rating from the movie page.';
        } else {
          this.error = error.response?.data?.message || 'Failed to submit rating. Please try again.';
        }
      } finally {
        this.submitting = false;
      }
    }
  },
  watch: {
    movieSearch(newValue) {
      if (newValue.length >= 2) {
        this.debouncedSearch();
      } else {
        this.searchedMovies = [];
      }
    }
  }
};
</script>

<style scoped>
.add-rating-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.movie-selection h2 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 28px;
  font-weight: 600;
}

.movie-selection p {
  color: #666;
  margin-bottom: 25px;
  font-size: 16px;
}

.search-container {
  margin-bottom: 30px;
}

.search-box {
  position: relative;
}

.search-box i {
  position: absolute;
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  color: #666;
  font-size: 18px;
}

.search-box input {
  width: 100%;
  padding: 15px 20px 15px 55px;
  border: 2px solid #e1e5eb;
  border-radius: 10px;
  font-size: 16px;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.loading,
.error,
.no-results {
  text-align: center;
  padding: 40px 20px;
  color: #666;
}

.loading .spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  width: 50px;
  height: 50px;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

.error i,
.no-results i {
  font-size: 50px;
  margin-bottom: 20px;
}

.error i {
  color: #e74c3c;
}

.no-results i {
  color: #95a5a6;
}

.movie-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
  max-height: 400px;
  overflow-y: auto;
  padding-right: 10px;
}

.movie-option {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.movie-option:hover {
  border-color: #667eea;
  background: #f8f9fa;
  transform: translateX(5px);
}

.option-poster {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  flex-shrink: 0;
}

.option-info {
  flex-grow: 1;
}

.option-info h4 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.option-info p {
  margin: 0 0 8px 0;
  color: #666;
  font-size: 14px;
}

.option-rating {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #f39c12;
  font-weight: 500;
  font-size: 14px;
}

.rating-form {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.form-header h2 {
  margin: 0;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.change-movie-btn {
  background: #f8f9fa;
  border: 2px solid #e1e5eb;
  color: #333;
  padding: 10px 20px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
  font-size: 14px;
}

.change-movie-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
  color: #667eea;
}

.movie-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #555;
  font-size: 15px;
}

.info-item i {
  color: #667eea;
  width: 20px;
  text-align: center;
}

.rating-section h3,
.comment-section h3 {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

.stars-selector {
  text-align: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
  border: 2px solid #e1e5eb;
}

.stars-display {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-bottom: 15px;
}

.star {
  font-size: 50px;
  color: #ddd;
  cursor: pointer;
  transition: all 0.2s;
}

.star:hover {
  transform: scale(1.2);
}

.star i.selected {
  color: #f39c12;
}

.stars-label {
  font-size: 24px;
  color: #333;
  font-weight: 600;
  margin-bottom: 10px;
}

.stars-description {
  font-size: 16px;
  color: #666;
  font-style: italic;
}

.comment-section textarea {
  width: 100%;
  padding: 15px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  font-family: inherit;
  font-size: 15px;
  line-height: 1.6;
  resize: vertical;
  transition: border-color 0.3s;
}

.comment-section textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.char-count {
  text-align: right;
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.review-tips {
  background: #e8f4fc;
  padding: 20px;
  border-radius: 8px;
  margin-top: 20px;
  border-left: 4px solid #3498db;
}

.review-tips h4 {
  margin: 0 0 10px 0;
  color: #2c3e50;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-tips h4 i {
  color: #f39c12;
}

.review-tips ul {
  margin: 0;
  padding-left: 20px;
  color: #555;
}

.review-tips li {
  margin-bottom: 5px;
  font-size: 14px;
}

.error-message {
  background: #fee;
  color: #e74c3c;
  padding: 15px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-left: 4px solid #e74c3c;
  margin: 10px 0;
}

.error-message i {
  font-size: 20px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding-top: 20px;
  border-top: 2px solid #f0f0f0;
}

.cancel-btn,
.submit-btn {
  padding: 14px 30px;
  border-radius: 8px;
  border: none;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-width: 150px;
}

.cancel-btn {
  background: #f8f9fa;
  color: #333;
  border: 2px solid #e1e5eb;
}

.cancel-btn:hover {
  background: #e9ecef;
}

.submit-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .add-rating-container {
    padding: 20px;
    margin: 0 10px;
  }
  
  .form-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .movie-info {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .cancel-btn,
  .submit-btn {
    width: 100%;
  }
  
  .stars-display {
    gap: 10px;
  }
  
  .star {
    font-size: 40px;
  }
}
</style>