<template>
  <div class="home-container">
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">Rate, Review, Discover Movies</h1>
        <p class="hero-subtitle">Join our community of movie lovers and share your opinions on thousands of films</p>
        
        <div class="hero-actions">
          <router-link to="/movies" class="btn btn-primary">
            <i class="fas fa-film"></i> Browse Movies
          </router-link>
          <router-link v-if="!isAuthenticated" to="/register" class="btn btn-secondary">
            <i class="fas fa-user-plus"></i> Join Free
          </router-link>
          <router-link v-else to="/rate" class="btn btn-secondary">
            <i class="fas fa-star"></i> Rate a Movie
          </router-link>
        </div>
      </div>
      
      <div class="hero-stats">
        <div class="stat">
          <div class="stat-number">{{ formatNumber(stats.movies) }}</div>
          <div class="stat-label">Movies</div>
        </div>
        <div class="stat">
          <div class="stat-number">{{ formatNumber(stats.ratings) }}</div>
          <div class="stat-label">Ratings</div>
        </div>
        <div class="stat">
          <div class="stat-number">{{ stats.users }}+</div>
          <div class="stat-label">Users</div>
        </div>
        <div class="stat">
          <div class="stat-number">{{ stats.averageRating }}</div>
          <div class="stat-label">Avg Rating</div>
        </div>
      </div>
    </section>
    
    <!-- Featured Movies -->
    <section class="featured-section">
      <div class="section-header">
        <h2>Featured Movies</h2>
        <router-link to="/movies" class="view-all">
          View All <i class="fas fa-arrow-right"></i>
        </router-link>
      </div>
      
      <div v-if="featuredLoading" class="loading">
        <div class="spinner"></div>
        <p>Loading featured movies...</p>
      </div>
      
      <div v-else-if="featuredError" class="error">
        <i class="fas fa-exclamation-triangle"></i>
        <p>{{ featuredError }}</p>
        <button @click="loadFeaturedMovies" class="retry-btn">Retry</button>
      </div>
      
      <div v-else class="featured-grid">
        <div 
          v-for="movie in featuredMovies" 
          :key="movie.id"
          class="featured-card"
          @click="viewMovie(movie.id)"
        >
          <div class="featured-poster">
            <div class="poster-placeholder">
              <i class="fas fa-film"></i>
            </div>
            <div class="featured-rating" :class="getRatingClass(movie.averageRating)">
              {{ movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A' }}
            </div>
          </div>
          
          <div class="featured-info">
            <h3 class="featured-title">{{ movie.title }}</h3>
            <p class="featured-meta">{{ movie.director }} • {{ movie.releaseYear }}</p>
            <p class="featured-genre">{{ movie.genre }}</p>
            
            <div class="featured-stats">
              <span class="stat">
                <i class="fas fa-star"></i>
                {{ movie.totalRatings || 0 }} ratings
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- How It Works -->
    <section class="how-it-works">
      <h2>How It Works</h2>
      <div class="steps">
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-icon">
            <i class="fas fa-search"></i>
          </div>
          <h3>Find Movies</h3>
          <p>Browse our extensive collection or search for specific films</p>
        </div>
        
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-icon">
            <i class="fas fa-star"></i>
          </div>
          <h3>Rate & Review</h3>
          <p>Share your ratings and write detailed reviews</p>
        </div>
        
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-icon">
            <i class="fas fa-users"></i>
          </div>
          <h3>Connect</h3>
          <p>See what others are watching and discover new favorites</p>
        </div>
        
        <div class="step">
          <div class="step-number">4</div>
          <div class="step-icon">
            <i class="fas fa-chart-line"></i>
          </div>
          <h3>Track</h3>
          <p>Keep track of your ratings and movie watching history</p>
        </div>
      </div>
    </section>
    
    <!-- Recent Ratings -->
    <section class="recent-ratings">
      <div class="section-header">
        <h2>Recent Ratings</h2>
        <router-link to="/movies" class="view-all">
          View All <i class="fas fa-arrow-right"></i>
        </router-link>
      </div>
      
      <div v-if="recentRatingsLoading" class="loading">
        <div class="spinner"></div>
        <p>Loading recent ratings...</p>
      </div>
      
      <div v-else-if="recentRatingsError" class="error">
        <i class="fas fa-exclamation-triangle"></i>
        <p>{{ recentRatingsError }}</p>
      </div>
      
      <div v-else-if="recentRatings.length === 0" class="no-data">
        <i class="fas fa-comment-slash"></i>
        <p>No recent ratings yet</p>
      </div>
      
      <div v-else class="ratings-list">
        <div 
          v-for="rating in recentRatings" 
          :key="rating.id"
          class="rating-item"
          @click="viewMovie(rating.movieId)"
        >
          <div class="user-avatar">
            <i class="fas fa-user"></i>
          </div>
          
          <div class="rating-content">
            <div class="rating-header">
              <span class="user-name">{{ rating.userName }}</span>
              <span class="rating-stars">
                <span v-for="n in 5" :key="n" class="star">
                  <i :class="n <= rating.stars ? 'fas fa-star' : 'far fa-star'"></i>
                </span>
              </span>
            </div>
            
            <div class="movie-title">{{ rating.movieTitle }}</div>
            
            <div v-if="rating.comment" class="rating-comment">
              {{ truncateText(rating.comment, 100) }}
            </div>
            
            <div class="rating-time">
              {{ formatTimeAgo(rating.createdAt) }}
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- CTA Section -->
    <section class="cta-section">
      <div class="cta-content">
        <h2>Ready to Share Your Movie Opinions?</h2>
        <p>Join our growing community and start rating movies today</p>
        
        <div class="cta-actions">
          <router-link v-if="!isAuthenticated" to="/register" class="btn btn-large btn-primary">
            <i class="fas fa-user-plus"></i> Sign Up Free
          </router-link>
          <router-link v-else to="/rate" class="btn btn-large btn-primary">
            <i class="fas fa-star"></i> Rate a Movie
          </router-link>
          
          <router-link to="/movies" class="btn btn-large btn-outline">
            <i class="fas fa-film"></i> Browse Movies
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import moment from 'moment';

export default {
  name: 'Home',
  data() {
    return {
      stats: {
        movies: 1250,
        ratings: 54320,
        users: 8500,
        averageRating: 4.2
      },
      featuredLoading: false,
      featuredError: null,
      recentRatingsLoading: false,
      recentRatingsError: null
    };
  },
  computed: {
    ...mapState({
      isAuthenticated: state => state.auth.isAuthenticated,
      featuredMovies: state => state.movies.trendingMovies(6),
      recentRatings: state => state.ratings.recentRatings(8)
    })
  },
  created() {
    this.loadFeaturedMovies();
    this.loadRecentRatings();
  },
  methods: {
    ...mapActions('movies', ['fetchTrendingMovies']),
    ...mapActions('ratings', ['fetchRecentRatings']),
    
    formatNumber(num) {
      if (num >= 1000000) {
        return (num / 1000000).toFixed(1) + 'M';
      }
      if (num >= 1000) {
        return (num / 1000).toFixed(1) + 'K';
      }
      return num.toLocaleString();
    },
    
    getRatingClass(rating) {
      if (!rating || rating === 0) return 'no-rating';
      if (rating >= 4) return 'high-rating';
      if (rating >= 3) return 'medium-rating';
      return 'low-rating';
    },
    
    truncateText(text, length) {
      if (text.length <= length) return text;
      return text.substring(0, length) + '...';
    },
    
    formatTimeAgo(date) {
      return moment(date).fromNow();
    },
    
    viewMovie(movieId) {
      this.$router.push(`/movie/${movieId}`);
    },
    
    async loadFeaturedMovies() {
      this.featuredLoading = true;
      this.featuredError = null;
      
      try {
        await this.fetchTrendingMovies({ limit: 6 });
      } catch (error) {
        this.featuredError = 'Failed to load featured movies';
        console.error('Featured movies error:', error);
      } finally {
        this.featuredLoading = false;
      }
    },
    
    async loadRecentRatings() {
      this.recentRatingsLoading = true;
      this.recentRatingsError = null;
      
      try {
        await this.fetchRecentRatings(8);
      } catch (error) {
        this.recentRatingsError = 'Failed to load recent ratings';
        console.error('Recent ratings error:', error);
      } finally {
        this.recentRatingsLoading = false;
      }
    }
  }
};
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* Hero Section */
.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 60px 40px;
  color: white;
  text-align: center;
  margin-bottom: 60px;
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" preserveAspectRatio="none"><path d="M0,0 L100,0 L100,100 Z" fill="rgba(255,255,255,0.1)"/></svg>');
  background-size: cover;
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto 40px;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  line-height: 1.2;
}

.hero-subtitle {
  font-size: 20px;
  opacity: 0.9;
  margin-bottom: 40px;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 15px 30px;
  border-radius: 10px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s;
  font-size: 16px;
  border: none;
  cursor: pointer;
}

.btn-primary {
  background: white;
  color: #667eea;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  max-width: 800px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

@media (max-width: 768px) {
  .hero-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

.stat {
  background: rgba(255, 255, 255, 0.1);
  padding: 20px;
  border-radius: 10px;
  backdrop-filter: blur(10px);
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* Featured Section */
.featured-section,
.recent-ratings {
  margin-bottom: 60px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-header h2 {
  font-size: 32px;
  color: #333;
  margin: 0;
}

.view-all {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
}

.view-all:hover {
  text-decoration: underline;
}

.loading,
.error,
.no-data {
  text-align: center;
  padding: 60px 20px;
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
.no-data i {
  font-size: 50px;
  margin-bottom: 20px;
}

.error i {
  color: #e74c3c;
}

.no-data i {
  color: #95a5a6;
}

.retry-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 10px 25px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  margin-top: 15px;
}

.featured-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 25px;
}

.featured-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  cursor: pointer;
}

.featured-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.featured-poster {
  position: relative;
  height: 180px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-placeholder {
  color: white;
  font-size: 50px;
  opacity: 0.8;
}

.featured-rating {
  position: absolute;
  top: 15px;
  right: 15px;
  background: rgba(255, 255, 255, 0.95);
  padding: 8px 12px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.featured-rating.high-rating {
  color: #27ae60;
  border: 2px solid #27ae60;
}

.featured-rating.medium-rating {
  color: #f39c12;
  border: 2px solid #f39c12;
}

.featured-rating.low-rating {
  color: #e74c3c;
  border: 2px solid #e74c3c;
}

.featured-rating.no-rating {
  color: #95a5a6;
  border: 2px solid #95a5a6;
}

.featured-info {
  padding: 20px;
}

.featured-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.3;
}

.featured-meta {
  margin: 0 0 8px 0;
  color: #666;
  font-size: 14px;
}

.featured-genre {
  margin: 0 0 15px 0;
  color: #667eea;
  font-size: 13px;
  font-weight: 500;
}

.featured-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.featured-stats .stat {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #777;
  background: none;
  padding: 0;
  backdrop-filter: none;
}

.featured-stats .stat i {
  color: #f39c12;
}

/* How It Works */
.how-it-works {
  background: #f8f9fa;
  border-radius: 20px;
  padding: 60px 40px;
  margin-bottom: 60px;
  text-align: center;
}

.how-it-works h2 {
  font-size: 32px;
  color: #333;
  margin-bottom: 50px;
}

.steps {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 40px;
  max-width: 1000px;
  margin: 0 auto;
}

.step {
  position: relative;
}

.step-number {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 50px;
  background: #667eea;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.step-icon {
  width: 80px;
  height: 80px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 25px;
  color: #667eea;
  font-size: 32px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.step h3 {
  font-size: 20px;
  color: #333;
  margin-bottom: 15px;
}

.step p {
  color: #666;
  line-height: 1.6;
  margin: 0;
}

/* Recent Ratings */
.ratings-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.rating-item {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.rating-item:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.user-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  flex-shrink: 0;
}

.rating-content {
  flex-grow: 1;
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: wrap;
  gap: 10px;
}

.user-name {
  font-weight: 600;
  color: #333;
}

.rating-stars {
  display: flex;
  gap: 2px;
}

.star i {
  font-size: 14px;
  color: #f39c12;
}

.movie-title {
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  font-size: 16px;
}

.rating-comment {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 8px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 6px;
  border-left: 3px solid #e1e5eb;
}

.rating-time {
  font-size: 12px;
  color: #999;
}

/* CTA Section */
.cta-section {
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  border-radius: 20px;
  padding: 60px 40px;
  text-align: center;
  color: white;
}

.cta-content {
  max-width: 600px;
  margin: 0 auto;
}

.cta-content h2 {
  font-size: 36px;
  margin-bottom: 20px;
}

.cta-content p {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 40px;
  line-height: 1.6;
}

.cta-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn-large {
  padding: 18px 35px;
  font-size: 18px;
}

.btn-outline {
  background: transparent;
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: white;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
  }
  
  .hero-subtitle {
    font-size: 18px;
  }
  
  .section-header h2 {
    font-size: 28px;
  }
  
  .how-it-works {
    padding: 40px 20px;
  }
  
  .steps {
    grid-template-columns: 1fr;
    gap: 60px;
  }
  
  .cta-content h2 {
    font-size: 28px;
  }
  
  .cta-content p {
    font-size: 16px;
  }
}
</style>