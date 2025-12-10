<template>
  <div class="movie-detail-container">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading movie details...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <i class="fas fa-exclamation-triangle"></i>
      <p>{{ error }}</p>
      <button @click="fetchMovie" class="retry-btn">Retry</button>
      <router-link to="/" class="back-link">Back to Movies</router-link>
    </div>

    <div v-else-if="movie" class="movie-detail">
      <div class="back-nav">
        <button @click="goBack" class="back-btn">
          <i class="fas fa-arrow-left"></i> Back to Movies
        </button>
      </div>

      <div class="movie-header">
        <div class="poster-section">
          <div class="movie-poster-large">
            <div class="poster-placeholder">
              <i class="fas fa-film"></i>
            </div>
            <div class="rating-overall" :class="getRatingClass(movie.averageRating)">
              <div class="rating-value">{{ movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A' }}</div>
              <div class="rating-label">Average</div>
            </div>
          </div>
          
          <div class="action-buttons">
            <button 
              @click="toggleRatingModal"
              class="action-btn rate-action"
              :disabled="!isAuthenticated"
              :title="!isAuthenticated ? 'Please login to rate this movie' : 'Rate this movie'"
            >
              <i class="fas fa-star"></i> Rate This Movie
            </button>
            <button 
              v-if="hasRated && userRating"
              @click="editRating"
              class="action-btn edit-action"
            >
              <i class="fas fa-edit"></i> Edit Your Rating
            </button>
          </div>
        </div>

        <div class="movie-info-section">
          <h1 class="movie-title">{{ movie.title }}</h1>
          
          <div class="movie-meta">
            <div class="meta-item">
              <i class="fas fa-user"></i>
              <span>Directed by <strong>{{ movie.director }}</strong></span>
            </div>
            <div class="meta-item">
              <i class="fas fa-calendar"></i>
              <span>Released in <strong>{{ movie.releaseYear }}</strong></span>
            </div>
            <div class="meta-item">
              <i class="fas fa-tag"></i>
              <span>Genre: <strong>{{ movie.genre }}</strong></span>
            </div>
            <div class="meta-item">
              <i class="fas fa-clock"></i>
              <span>Added on <strong>{{ formatDate(movie.createdAt) }}</strong></span>
            </div>
          </div>

          <div class="rating-stats">
            <div class="stat-item">
              <div class="stat-value">{{ movie.totalRatings || 0 }}</div>
              <div class="stat-label">Total Ratings</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ movie.recentRatings || 0 }}</div>
              <div class="stat-label">Recent Ratings</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ movie.averageRating ? movie.averageRating.toFixed(1) : '0.0' }}</div>
              <div class="stat-label">Average Rating</div>
            </div>
          </div>

          <div v-if="ratingDistribution.length > 0" class="distribution-chart">
            <h3>Rating Distribution</h3>
            <div class="distribution-bars">
              <div 
                v-for="item in ratingDistribution" 
                :key="item.stars"
                class="distribution-item"
              >
                <div class="stars">
                  <span v-for="n in 5" :key="n" class="star">
                    <i :class="n <= item.stars ? 'fas fa-star' : 'far fa-star'"></i>
                  </span>
                </div>
                <div class="bar-container">
                  <div 
                    class="bar" 
                    :style="{ width: item.percentage + '%' }"
                    :class="'bar-' + item.stars"
                  ></div>
                </div>
                <div class="count">{{ item.count }} ({{ item.percentage }}%)</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="movie-content">
        <div class="ratings-section">
          <div class="section-header">
            <h2>User Ratings ({{ ratings.length }})</h2>
            <div class="sort-ratings">
              <select v-model="ratingSort" @change="sortRatings" class="sort-select">
                <option value="-createdAt">Most Recent</option>
                <option value="createdAt">Oldest First</option>
                <option value="-stars">Highest Rated</option>
                <option value="stars">Lowest Rated</option>
              </select>
            </div>
          </div>

          <div v-if="ratingsLoading" class="loading-ratings">
            <div class="small-spinner"></div>
            <p>Loading ratings...</p>
          </div>

          <div v-else-if="ratingsError" class="error-ratings">
            <i class="fas fa-exclamation-circle"></i>
            <p>{{ ratingsError }}</p>
          </div>

          <div v-else-if="ratings.length === 0" class="no-ratings">
            <i class="fas fa-comment-slash"></i>
            <p>No ratings yet. Be the first to rate this movie!</p>
          </div>

          <div v-else class="ratings-list">
            <div 
              v-for="rating in ratings" 
              :key="rating.id"
              class="rating-card"
              :class="{ 'user-rating': rating.userId === user?.id }"
            >
              <div class="rating-header">
                <div class="user-info">
                  <div class="avatar">
                    <i class="fas fa-user"></i>
                  </div>
                  <div class="user-details">
                    <div class="user-name">{{ rating.userName }}</div>
                    <div class="rating-date">{{ formatDate(rating.createdAt) }}</div>
                  </div>
                </div>
                <div class="rating-stars">
                  <span v-for="n in 5" :key="n" class="star">
                    <i :class="n <= rating.stars ? 'fas fa-star' : 'far fa-star'"></i>
                  </span>
                  <span class="stars-value">{{ rating.stars }}.0</span>
                </div>
              </div>
              
              <div v-if="rating.comment" class="rating-comment">
                {{ rating.comment }}
              </div>
              
              <div v-if="rating.userId === user?.id" class="rating-actions">
                <button @click="editUserRating(rating)" class="edit-btn">
                  <i class="fas fa-edit"></i> Edit
                </button>
                <button @click="deleteRating(rating.id)" class="delete-btn">
                  <i class="fas fa-trash"></i> Delete
                </button>
              </div>
            </div>
          </div>

          <div v-if="ratings.length > 0 && totalRatingPages > 1" class="ratings-pagination">
            <button 
              @click="prevRatingPage" 
              :disabled="ratingPage === 1"
              class="page-btn"
            >
              <i class="fas fa-chevron-left"></i>
            </button>
            <span class="page-info">Page {{ ratingPage }} of {{ totalRatingPages }}</span>
            <button 
              @click="nextRatingPage" 
              :disabled="ratingPage === totalRatingPages"
              class="page-btn"
            >
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </div>

        <div class="similar-movies">
          <h2>Similar Movies</h2>
          <div v-if="similarMoviesLoading" class="loading-similar">
            <div class="small-spinner"></div>
          </div>
          <div v-else-if="similarMovies.length === 0" class="no-similar">
            <p>No similar movies found.</p>
          </div>
          <div v-else class="similar-list">
            <div 
              v-for="similar in similarMovies" 
              :key="similar.id"
              class="similar-card"
              @click="viewMovie(similar.id)"
            >
              <div class="similar-title">{{ similar.title }}</div>
              <div class="similar-info">
                <span class="similar-rating">
                  <i class="fas fa-star"></i> {{ similar.averageRating ? similar.averageRating.toFixed(1) : 'N/A' }}
                </span>
                <span class="similar-year">{{ similar.releaseYear }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Rating Modal -->
    <div v-if="showRatingModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ isEditingRating ? 'Edit Your Rating' : 'Rate This Movie' }}</h2>
          <button @click="closeRatingModal" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="movie-info-modal">
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.director }} • {{ movie.releaseYear }} • {{ movie.genre }}</p>
          </div>
          
          <div class="rating-stars-selector">
            <h4>Your Rating</h4>
            <div class="stars-input">
              <span 
                v-for="n in 5" 
                :key="n" 
                class="star-selector"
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
            <div class="stars-label">
              {{ getStarsLabel(selectedStars) }}
            </div>
          </div>
          
          <div class="comment-input">
            <h4>Your Review (Optional)</h4>
            <textarea 
              v-model="comment" 
              placeholder="Share your thoughts about this movie..."
              rows="4"
            ></textarea>
            <div class="char-count">{{ comment.length }}/500</div>
          </div>
          
          <div v-if="ratingError" class="rating-error">
            <i class="fas fa-exclamation-circle"></i>
            {{ ratingError }}
          </div>
        </div>
        
        <div class="modal-footer">
          <button @click="closeRatingModal" class="cancel-btn">
            Cancel
          </button>
          <button 
            @click="submitRating" 
            :disabled="!selectedStars || submitting"
            class="submit-btn"
          >
            <span v-if="submitting">
              <i class="fas fa-spinner fa-spin"></i> {{ isEditingRating ? 'Updating...' : 'Submitting...' }}
            </span>
            <span v-else>
              {{ isEditingRating ? 'Update Rating' : 'Submit Rating' }}
            </span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import moment from 'moment';

export default {
  name: 'MovieDetail',
  props: {
    id: {
      type: [String, Number],
      required: true
    }
  },
  data() {
    return {
      ratingPage: 1,
      ratingPageSize: 10,
      ratingSort: '-createdAt',
      showRatingModal: false,
      selectedStars: 0,
      hoverRating: 0,
      comment: '',
      submitting: false,
      ratingError: null,
      isEditingRating: false,
      currentRatingId: null
    };
  },
  computed: {
    ...mapState({
      movie: state => state.movies.currentMovie,
      loading: state => state.movies.movieLoading,
      error: state => state.movies.movieError,
      ratings: state => state.movies.ratings,
      ratingsLoading: state => state.movies.ratingsLoading,
      ratingsError: state => state.movies.ratingsError,
      similarMovies: state => state.movies.similarMovies,
      similarMoviesLoading: state => state.movies.similarMoviesLoading,
      userRatings: state => state.movies.userRatings,
      isAuthenticated: state => state.auth.isAuthenticated,
      user: state => state.auth.user
    }),
    
    totalRatingPages() {
      return Math.ceil(this.ratings.length / this.ratingPageSize);
    },
    
    paginatedRatings() {
      const start = (this.ratingPage - 1) * this.ratingPageSize;
      const end = start + this.ratingPageSize;
      return this.ratings.slice(start, end);
    },
    
    hasRated() {
      if (!this.user || !this.userRatings) return false;
      return this.userRatings.some(rating => rating.movieId === parseInt(this.id));
    },
    
    userRating() {
      if (!this.userRatings) return null;
      return this.userRatings.find(rating => rating.movieId === parseInt(this.id));
    },
    
    ratingDistribution() {
      if (!this.ratings || this.ratings.length === 0) return [];
      
      const distribution = {};
      for (let i = 1; i <= 5; i++) {
        distribution[i] = 0;
      }
      
      this.ratings.forEach(rating => {
        distribution[rating.stars]++;
      });
      
      return Object.keys(distribution).map(stars => {
        const count = distribution[stars];
        const percentage = ((count / this.ratings.length) * 100).toFixed(1);
        return {
          stars: parseInt(stars),
          count,
          percentage
        };
      }).reverse();
    }
  },
  watch: {
    id: {
      immediate: true,
      handler(newId) {
        if (newId) {
          this.fetchMovie();
          this.fetchRatings();
          this.fetchSimilarMovies();
          if (this.isAuthenticated) {
            this.fetchUserRatings();
          }
        }
      }
    }
  },
  methods: {
    ...mapActions('movies', [
      'fetchMovieById',
      'fetchMovieRatings',
      'fetchSimilarMoviesByGenre',
      'fetchUserRatings',
      'addRating',
      'updateRating',
      'deleteRatingById'
    ]),
    
    fetchMovie() {
      this.fetchMovieById(this.id);
    },
    
    fetchRatings() {
      this.fetchMovieRatings({
        movieId: this.id,
        page: this.ratingPage,
        size: this.ratingPageSize,
        sort: this.ratingSort
      });
    },
    
    fetchSimilarMovies() {
      if (this.movie && this.movie.genre) {
        this.fetchSimilarMoviesByGenre(this.movie.genre);
      }
    },
    
    goBack() {
      this.$router.go(-1);
    },
    
    formatDate(date) {
      if (!date) return 'N/A';
      return moment(date).format('MMMM DD, YYYY');
    },
    
    getRatingClass(rating) {
      if (!rating || rating === 0) return 'no-rating';
      if (rating >= 4) return 'high-rating';
      if (rating >= 3) return 'medium-rating';
      return 'low-rating';
    },
    
    getStarsLabel(stars) {
      const labels = {
        1: 'Poor',
        2: 'Fair',
        3: 'Good',
        4: 'Very Good',
        5: 'Excellent'
      };
      return labels[stars] || 'Select rating';
    },
    
    toggleRatingModal() {
      if (!this.isAuthenticated) {
        this.$router.push('/login');
        return;
      }
      
      if (this.hasRated && this.userRating) {
        this.isEditingRating = true;
        this.selectedStars = this.userRating.stars;
        this.comment = this.userRating.comment || '';
        this.currentRatingId = this.userRating.id;
      } else {
        this.isEditingRating = false;
        this.selectedStars = 0;
        this.comment = '';
        this.currentRatingId = null;
      }
      
      this.showRatingModal = true;
      this.ratingError = null;
    },
    
    closeRatingModal() {
      this.showRatingModal = false;
      this.ratingError = null;
    },
    
    editRating() {
      this.toggleRatingModal();
    },
    
    editUserRating(rating) {
      this.isEditingRating = true;
      this.selectedStars = rating.stars;
      this.comment = rating.comment || '';
      this.currentRatingId = rating.id;
      this.showRatingModal = true;
      this.ratingError = null;
    },
    
    async submitRating() {
      if (!this.selectedStars) {
        this.ratingError = 'Please select a rating';
        return;
      }
      
      if (this.comment.length > 500) {
        this.ratingError = 'Comment must be 500 characters or less';
        return;
      }
      
      this.submitting = true;
      this.ratingError = null;
      
      try {
        const ratingData = {
          movieId: parseInt(this.id),
          stars: this.selectedStars,
          comment: this.comment
        };
        
        if (this.isEditingRating && this.currentRatingId) {
          await this.updateRating({
            ratingId: this.currentRatingId,
            ratingData
          });
        } else {
          await this.addRating(ratingData);
        }
        
        // Refresh data
        this.fetchMovie();
        this.fetchRatings();
        this.fetchUserRatings();
        
        this.closeRatingModal();
        this.$notify({
          title: 'Success',
          text: this.isEditingRating ? 'Rating updated successfully!' : 'Rating submitted successfully!',
          type: 'success'
        });
      } catch (error) {
        this.ratingError = error.response?.data?.message || 'An error occurred. Please try again.';
      } finally {
        this.submitting = false;
      }
    },
    
    async deleteRating(ratingId) {
      if (!confirm('Are you sure you want to delete this rating?')) {
        return;
      }
      
      try {
        await this.deleteRatingById(ratingId);
        
        // Refresh data
        this.fetchMovie();
        this.fetchRatings();
        this.fetchUserRatings();
        
        this.$notify({
          title: 'Success',
          text: 'Rating deleted successfully!',
          type: 'success'
        });
      } catch (error) {
        this.$notify({
          title: 'Error',
          text: error.response?.data?.message || 'Failed to delete rating',
          type: 'error'
        });
      }
    },
    
    sortRatings() {
      this.ratingPage = 1;
      this.fetchRatings();
    },
    
    prevRatingPage() {
      if (this.ratingPage > 1) {
        this.ratingPage--;
        this.fetchRatings();
      }
    },
    
    nextRatingPage() {
      if (this.ratingPage < this.totalRatingPages) {
        this.ratingPage++;
        this.fetchRatings();
      }
    },
    
    viewMovie(movieId) {
      this.$router.push(`/movie/${movieId}`);
    }
  }
};
</script>

<style scoped>
.movie-detail-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.back-nav {
  margin-bottom: 30px;
}

.back-btn {
  background: none;
  border: none;
  color: #667eea;
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 0;
  transition: color 0.3s;
}

.back-btn:hover {
  color: #764ba2;
}

.movie-header {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 40px;
  margin-bottom: 40px;
}

@media (max-width: 900px) {
  .movie-header {
    grid-template-columns: 1fr;
  }
}

.poster-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.movie-poster-large {
  position: relative;
  height: 400px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-placeholder {
  color: white;
  font-size: 100px;
  opacity: 0.8;
}

.rating-overall {
  position: absolute;
  bottom: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.95);
  padding: 15px;
  border-radius: 12px;
  text-align: center;
  min-width: 80px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.rating-overall.high-rating {
  border: 3px solid #27ae60;
}

.rating-overall.medium-rating {
  border: 3px solid #f39c12;
}

.rating-overall.low-rating {
  border: 3px solid #e74c3c;
}

.rating-overall.no-rating {
  border: 3px solid #95a5a6;
}

.rating-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.rating-label {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.action-btn {
  padding: 15px;
  border-radius: 8px;
  border: none;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  transition: all 0.3s;
  font-size: 16px;
}

.rate-action {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.rate-action:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.rate-action:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.edit-action {
  background: #f8f9fa;
  color: #333;
  border: 2px solid #e1e5eb;
}

.edit-action:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.movie-info-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.movie-title {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  margin: 0;
  line-height: 1.2;
}

.movie-meta {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #666;
  font-size: 16px;
}

.meta-item i {
  width: 20px;
  color: #667eea;
}

.rating-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 10px;
}

.stat-item {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  border: 2px solid #e1e5eb;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.distribution-chart {
  background: white;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  margin-top: 20px;
}

.distribution-chart h3 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 18px;
}

.distribution-item {
  display: grid;
  grid-template-columns: 100px 1fr 80px;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.stars {
  display: flex;
  gap: 2px;
}

.star i {
  font-size: 14px;
  color: #f39c12;
}

.bar-container {
  height: 20px;
  background: #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
}

.bar {
  height: 100%;
  border-radius: 10px;
  transition: width 0.5s ease;
}

.bar-5 { background: linear-gradient(to right, #27ae60, #2ecc71); }
.bar-4 { background: linear-gradient(to right, #3498db, #2980b9); }
.bar-3 { background: linear-gradient(to right, #f39c12, #f1c40f); }
.bar-2 { background: linear-gradient(to right, #e67e22, #d35400); }
.bar-1 { background: linear-gradient(to right, #e74c3c, #c0392b); }

.count {
  text-align: right;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.movie-content {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 40px;
}

@media (max-width: 900px) {
  .movie-content {
    grid-template-columns: 1fr;
  }
}

.ratings-section {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
}

.section-header h2 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.sort-select {
  padding: 10px 15px;
  border: 2px solid #e1e5eb;
  border-radius: 6px;
  font-size: 14px;
  background: white;
  cursor: pointer;
}

.loading-ratings,
.error-ratings,
.no-ratings {
  text-align: center;
  padding: 40px 20px;
  color: #666;
}

.small-spinner {
  border: 3px solid #f3f3f3;
  border-top: 3px solid #667eea;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}

.error-ratings i,
.no-ratings i {
  font-size: 40px;
  margin-bottom: 15px;
}

.error-ratings i {
  color: #e74c3c;
}

.no-ratings i {
  color: #95a5a6;
}

.ratings-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.rating-card {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.rating-card.user-rating {
  background: #fff8e1;
  border-left-color: #f39c12;
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 40px;
  height: 40px;
  background: #667eea;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  color: #333;
}

.rating-date {
  font-size: 12px;
  color: #666;
}

.rating-stars {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stars-value {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.rating-comment {
  background: white;
  padding: 15px;
  border-radius: 6px;
  margin: 15px 0;
  line-height: 1.6;
  color: #555;
  border-left: 3px solid #e1e5eb;
}

.rating-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.edit-btn,
.delete-btn {
  padding: 8px 15px;
  border-radius: 4px;
  border: none;
  font-size: 13px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: all 0.3s;
}

.edit-btn {
  background: #3498db;
  color: white;
}

.edit-btn:hover {
  background: #2980b9;
}

.delete-btn {
  background: #e74c3c;
  color: white;
}

.delete-btn:hover {
  background: #c0392b;
}

.ratings-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e1e5eb;
}

.page-btn {
  background: white;
  border: 2px solid #e1e5eb;
  color: #333;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  border-color: #667eea;
  color: #667eea;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.similar-movies {
  background: white;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  height: fit-content;
}

.similar-movies h2 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 20px;
}

.loading-similar {
  text-align: center;
  padding: 20px;
}

.similar-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.similar-card {
  padding: 15px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.similar-card:hover {
  border-color: #667eea;
  background: #f8f9fa;
  transform: translateX(5px);
}

.similar-title {
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
  font-size: 15px;
}

.similar-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
}

.similar-rating {
  color: #f39c12;
  font-weight: 500;
}

.similar-year {
  color: #667eea;
  font-weight: 500;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  animation: modalSlide 0.3s ease;
}

@keyframes modalSlide {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #e1e5eb;
}

.modal-header h2 {
  margin: 0;
  color: #333;
  font-size: 22px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  color: #666;
  cursor: pointer;
  padding: 5px;
  transition: color 0.3s;
}

.close-btn:hover {
  color: #e74c3c;
}

.modal-body {
  padding: 25px;
}

.movie-info-modal h3 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 18px;
}

.movie-info-modal p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.rating-stars-selector {
  margin: 25px 0;
}

.rating-stars-selector h4 {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 16px;
}

.stars-input {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.star-selector {
  font-size: 40px;
  color: #ddd;
  cursor: pointer;
  transition: all 0.2s;
}

.star-selector:hover {
  transform: scale(1.2);
}

.star-selector i.selected {
  color: #f39c12;
}

.stars-label {
  text-align: center;
  font-size: 18px;
  color: #333;
  font-weight: 500;
  min-height: 27px;
}

.comment-input {
  margin: 25px 0;
}

.comment-input h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.comment-input textarea {
  width: 100%;
  padding: 15px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  font-family: inherit;
  font-size: 14px;
  resize: vertical;
  transition: border-color 0.3s;
}

.comment-input textarea:focus {
  outline: none;
  border-color: #667eea;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.rating-error {
  background: #fee;
  color: #e74c3c;
  padding: 12px;
  border-radius: 6px;
  margin: 15px 0;
  display: flex;
  align-items: center;
  gap: 10px;
  border-left: 3px solid #e74c3c;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding: 20px 25px;
  border-top: 1px solid #e1e5eb;
}

.cancel-btn,
.submit-btn {
  padding: 12px 25px;
  border-radius: 8px;
  border: none;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 16px;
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
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading {
  text-align: center;
  padding: 100px 20px;
  color: #666;
}

.loading .spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  width: 60px;
  height: 60px;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

.error-message {
  text-align: center;
  padding: 100px 20px;
  color: #666;
}

.error-message i {
  font-size: 60px;
  color: #e74c3c;
  margin-bottom: 20px;
}

.error-message p {
  font-size: 18px;
  margin-bottom: 30px;
}

.retry-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  margin-bottom: 15px;
  display: inline-block;
}

.back-link {
  display: block;
  color: #667eea;
  text-decoration: none;
  margin-top: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>