<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h1>Dashboard</h1>
      <p>Welcome back, {{ username }}! Here's your movie rating activity.</p>
    </div>
    
    <div class="dashboard-content">
      <!-- User Stats -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-star"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ userRatings.length }}</div>
            <div class="stat-label">Movies Rated</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-chart-line"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ userAverageRating.toFixed(1) }}</div>
            <div class="stat-label">Average Rating</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-comment"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ reviewsCount }}</div>
            <div class="stat-label">Reviews Written</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-calendar"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ daysActive }}</div>
            <div class="stat-label">Days Active</div>
          </div>
        </div>
      </div>
      
      <!-- Recent Activity -->
      <div class="activity-section">
        <h2>Recent Activity</h2>
        
        <div v-if="recentActivityLoading" class="loading">
          <div class="spinner"></div>
          <p>Loading activity...</p>
        </div>
        
        <div v-else-if="recentActivityError" class="error">
          <i class="fas fa-exclamation-triangle"></i>
          <p>{{ recentActivityError }}</p>
        </div>
        
        <div v-else-if="recentActivity.length === 0" class="no-activity">
          <i class="fas fa-clock"></i>
          <p>No recent activity</p>
          <router-link to="/movies" class="btn btn-primary">
            <i class="fas fa-film"></i> Browse Movies
          </router-link>
        </div>
        
        <div v-else class="activity-timeline">
          <div 
            v-for="activity in recentActivity" 
            :key="activity.id"
            class="activity-item"
          >
            <div class="activity-icon" :class="activity.type">
              <i :class="activity.icon"></i>
            </div>
            
            <div class="activity-content">
              <div class="activity-text">{{ activity.text }}</div>
              <div class="activity-time">{{ formatTimeAgo(activity.time) }}</div>
            </div>
            
            <div v-if="activity.movieId" class="activity-action">
              <button 
                @click="viewMovie(activity.movieId)"
                class="btn btn-sm btn-outline"
              >
                View
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Your Ratings -->
      <div class="ratings-section">
        <div class="section-header">
          <h2>Your Ratings</h2>
          <div class="section-actions">
            <select v-model="ratingSort" class="sort-select">
              <option value="-createdAt">Most Recent</option>
              <option value="createdAt">Oldest First</option>
              <option value="-stars">Highest Rated</option>
              <option value="stars">Lowest Rated</option>
            </select>
            <router-link to="/rate" class="btn btn-primary">
              <i class="fas fa-plus"></i> Add Rating
            </router-link>
          </div>
        </div>
        
        <div v-if="userRatingsLoading" class="loading">
          <div class="spinner"></div>
          <p>Loading your ratings...</p>
        </div>
        
        <div v-else-if="userRatingsError" class="error">
          <i class="fas fa-exclamation-triangle"></i>
          <p>{{ userRatingsError }}</p>
          <button @click="loadUserRatings" class="retry-btn">Retry</button>
        </div>
        
        <div v-else-if="filteredUserRatings.length === 0" class="no-ratings">
          <i class="fas fa-star"></i>
          <h3>No Ratings Yet</h3>
          <p>Start by rating your first movie!</p>
          <router-link to="/movies" class="btn btn-primary">
            <i class="fas fa-film"></i> Browse Movies
          </router-link>
        </div>
        
        <div v-else class="ratings-grid">
          <div 
            v-for="rating in paginatedUserRatings" 
            :key="rating.id"
            class="rating-card"
          >
            <div class="rating-header">
              <div class="movie-title" @click="viewMovie(rating.movieId)">
                {{ rating.movieTitle }}
              </div>
              <div class="rating-stars">
                <span v-for="n in 5" :key="n" class="star">
                  <i :class="n <= rating.stars ? 'fas fa-star' : 'far fa-star'"></i>
                </span>
                <span class="stars-value">{{ rating.stars }}.0</span>
              </div>
            </div>
            
            <div v-if="rating.comment" class="rating-comment">
              {{ truncateText(rating.comment, 150) }}
            </div>
            
            <div class="rating-footer">
              <div class="rating-time">
                {{ formatDate(rating.createdAt) }}
              </div>
              <div class="rating-actions">
                <button 
                  @click="editRating(rating)"
                  class="btn btn-sm btn-outline"
                >
                  <i class="fas fa-edit"></i> Edit
                </button>
                <button 
                  @click="deleteRating(rating.id)"
                  class="btn btn-sm btn-danger"
                >
                  <i class="fas fa-trash"></i>
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Pagination -->
        <div v-if="filteredUserRatings.length > pageSize" class="pagination">
          <button 
            @click="prevPage" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            <i class="fas fa-chevron-left"></i>
          </button>
          
          <div class="page-numbers">
            <button 
              v-for="page in visiblePages" 
              :key="page"
              @click="goToPage(page)"
              :class="{ active: page === currentPage }"
              class="page-number"
            >
              {{ page }}
            </button>
            
            <span v-if="showEllipsis" class="ellipsis">...</span>
          </div>
          
          <button 
            @click="nextPage" 
            :disabled="currentPage === totalPages"
            class="page-btn"
          >
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
      
      <!-- Recommendations -->
      <div v-if="recommendations.length > 0" class="recommendations-section">
        <h2>Recommended For You</h2>
        
        <div class="recommendations-grid">
          <div 
            v-for="movie in recommendations" 
            :key="movie.id"
            class="recommendation-card"
            @click="viewMovie(movie.id)"
          >
            <div class="recommendation-poster">
              <div class="poster-placeholder">
                <i class="fas fa-film"></i>
              </div>
            </div>
            
            <div class="recommendation-info">
              <h3 class="movie-title">{{ movie.title }}</h3>
              <p class="movie-meta">{{ movie.director }} • {{ movie.releaseYear }}</p>
              <p class="movie-genre">{{ movie.genre }}</p>
              
              <div class="recommendation-reason">
                <i class="fas fa-lightbulb"></i>
                Based on your {{ movie.reason }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Profile Actions -->
      <div class="profile-actions">
        <h2>Account Settings</h2>
        
        <div class="action-cards">
          <div class="action-card">
            <div class="action-icon">
              <i class="fas fa-user-edit"></i>
            </div>
            <h3>Edit Profile</h3>
            <p>Update your personal information</p>
            <button @click="editProfile" class="btn btn-outline">
              Edit Profile
            </button>
          </div>
          
          <div class="action-card">
            <div class="action-icon">
              <i class="fas fa-lock"></i>
            </div>
            <h3>Change Password</h3>
            <p>Update your password for security</p>
            <button @click="changePassword" class="btn btn-outline">
              Change Password
            </button>
          </div>
          
          <div class="action-card">
            <div class="action-icon">
              <i class="fas fa-chart-pie"></i>
            </div>
            <h3>View Stats</h3>
            <p>See detailed statistics about your ratings</p>
            <button @click="viewStats" class="btn btn-outline">
              View Stats
            </button>
          </div>
          
          <div class="action-card">
            <div class="action-icon">
              <i class="fas fa-download"></i>
            </div>
            <h3>Export Data</h3>
            <p>Download your ratings and reviews</p>
            <button @click="exportData" class="btn btn-outline">
              Export Data
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions, mapGetters } from 'vuex';
import moment from 'moment';
import _ from 'lodash';

export default {
  name: 'Dashboard',
  data() {
    return {
      ratingSort: '-createdAt',
      currentPage: 1,
      pageSize: 6,
      recentActivity: [],
      recentActivityLoading: false,
      recentActivityError: null,
      recommendations: []
    };
  },
  computed: {
    ...mapState({
      user: state => state.auth.user,
      userRatings: state => state.ratings.userRatings,
      userRatingsLoading: state => state.ratings.userRatingsLoading,
      userRatingsError: state => state.ratings.userRatingsError
    }),
    
    ...mapGetters('ratings', ['userAverageRating']),
    
    username() {
      return this.user?.username || 'User';
    },
    
    reviewsCount() {
      return this.userRatings.filter(r => r.comment && r.comment.trim().length > 0).length;
    },
    
    daysActive() {
      if (!this.user?.createdAt) return 0;
      const created = moment(this.user.createdAt);
      const now = moment();
      return now.diff(created, 'days');
    },
    
    filteredUserRatings() {
      let ratings = [...this.userRatings];
      
      // Sort ratings
      if (this.ratingSort) {
        const sortField = this.ratingSort.startsWith('-') ? this.ratingSort.slice(1) : this.ratingSort;
        const order = this.ratingSort.startsWith('-') ? -1 : 1;
        
        ratings.sort((a, b) => {
          let aVal = a[sortField];
          let bVal = b[sortField];
          
          if (sortField === 'createdAt') {
            aVal = new Date(aVal);
            bVal = new Date(bVal);
          }
          
          if (aVal < bVal) return -1 * order;
          if (aVal > bVal) return 1 * order;
          return 0;
        });
      }
      
      return ratings;
    },
    
    totalPages() {
      return Math.ceil(this.filteredUserRatings.length / this.pageSize);
    },
    
    paginatedUserRatings() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return this.filteredUserRatings.slice(start, end);
    },
    
    visiblePages() {
      const pages = [];
      const maxVisible = 5;
      
      if (this.totalPages <= maxVisible) {
        for (let i = 1; i <= this.totalPages; i++) {
          pages.push(i);
        }
      } else {
        let start = Math.max(1, this.currentPage - 2);
        let end = Math.min(this.totalPages, start + maxVisible - 1);
        
        if (end - start + 1 < maxVisible) {
          start = end - maxVisible + 1;
        }
        
        for (let i = start; i <= end; i++) {
          pages.push(i);
        }
      }
      
      return pages;
    },
    
    showEllipsis() {
      return this.totalPages > 5 && this.currentPage < this.totalPages - 2;
    }
  },
  created() {
    this.loadUserRatings();
    this.loadRecentActivity();
    this.loadRecommendations();
  },
  watch: {
    ratingSort() {
      this.currentPage = 1;
    }
  },
  methods: {
    ...mapActions('ratings', ['fetchUserRatings', 'deleteRatingById']),
    
    formatTimeAgo(time) {
      return moment(time).fromNow();
    },
    
    formatDate(date) {
      return moment(date).format('MMM D, YYYY');
    },
    
    truncateText(text, length) {
      if (!text) return '';
      if (text.length <= length) return text;
      return text.substring(0, length) + '...';
    },
    
    async loadUserRatings() {
      try {
        await this.fetchUserRatings();
      } catch (error) {
        console.error('Failed to load user ratings:', error);
      }
    },
    
    async loadRecentActivity() {
      this.recentActivityLoading = true;
      
      try {
        // Simulate loading activity
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // Generate mock activity based on user ratings
        const activities = [];
        
        // Add rating activities
        this.userRatings.slice(0, 5).forEach(rating => {
          activities.push({
            id: `rating_${rating.id}`,
            type: 'rating',
            icon: 'fas fa-star',
            text: `You rated "${rating.movieTitle}" ${rating.stars} stars`,
            time: rating.createdAt,
            movieId: rating.movieId
          });
        });
        
        // Add review activities
        this.userRatings
          .filter(r => r.comment)
          .slice(0, 3)
          .forEach(rating => {
            activities.push({
              id: `review_${rating.id}`,
              type: 'review',
              icon: 'fas fa-comment',
              text: `You reviewed "${rating.movieTitle}"`,
              time: rating.updatedAt || rating.createdAt,
              movieId: rating.movieId
            });
          });
        
        // Sort by time
        activities.sort((a, b) => new Date(b.time) - new Date(a.time));
        
        this.recentActivity = activities;
      } catch (error) {
        this.recentActivityError = 'Failed to load recent activity';
        console.error('Activity error:', error);
      } finally {
        this.recentActivityLoading = false;
      }
    },
    
    async loadRecommendations() {
      try {
        // Simulate recommendations based on user's ratings
        await new Promise(resolve => setTimeout(resolve, 500));
        
        // Mock recommendations (in real app, this would come from API)
        const mockRecommendations = [
          {
            id: 101,
            title: 'The Shawshank Redemption',
            director: 'Frank Darabont',
            releaseYear: 1994,
            genre: 'Drama',
            reason: 'love for drama movies'
          },
          {
            id: 102,
            title: 'The Dark Knight',
            director: 'Christopher Nolan',
            releaseYear: 2008,
            genre: 'Action',
            reason: 'high ratings for action films'
          },
          {
            id: 103,
            title: 'Pulp Fiction',
            director: 'Quentin Tarantino',
            releaseYear: 1994,
            genre: 'Crime',
            reason: 'interest in crime dramas'
          }
        ];
        
        this.recommendations = mockRecommendations;
      } catch (error) {
        console.error('Recommendations error:', error);
      }
    },
    
    viewMovie(movieId) {
      this.$router.push(`/movie/${movieId}`);
    },
    
    editRating(rating) {
      this.$router.push(`/movie/${rating.movieId}`);
    },
    
    async deleteRating(ratingId) {
      if (!confirm('Are you sure you want to delete this rating?')) {
        return;
      }
      
      try {
        await this.deleteRatingById(ratingId);
        this.$notify({
          title: 'Success',
          text: 'Rating deleted successfully',
          type: 'success'
        });
      } catch (error) {
        this.$notify({
          title: 'Error',
          text: 'Failed to delete rating',
          type: 'error'
        });
      }
    },
    
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
      }
    },
    
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
      }
    },
    
    goToPage(page) {
      this.currentPage = page;
    },
    
    editProfile() {
      this.$notify({
        title: 'Coming Soon',
        text: 'Profile editing will be available soon!',
        type: 'info'
      });
    },
    
    changePassword() {
      this.$notify({
        title: 'Coming Soon',
        text: 'Password change will be available soon!',
        type: 'info'
      });
    },
    
    viewStats() {
      this.$notify({
        title: 'Coming Soon',
        text: 'Detailed statistics will be available soon!',
        type: 'info'
      });
    },
    
    exportData() {
      this.$notify({
        title: 'Coming Soon',
        text: 'Data export will be available soon!',
        type: 'info'
      });
    }
  }
};
</script>

<style scoped>
.dashboard-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.dashboard-header {
  margin-bottom: 40px;
}

.dashboard-header h1 {
  font-size: 36px;
  color: #333;
  margin-bottom: 10px;
}

.dashboard-header p {
  color: #666;
  font-size: 18px;
  margin: 0;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stat-info {
  flex-grow: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  line-height: 1;
  margin-bottom: 5px;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

/* Activity Section */
.activity-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 40px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.activity-section h2 {
  margin: 0 0 25px 0;
  color: #333;
  font-size: 24px;
}

.loading,
.error,
.no-activity,
.no-ratings {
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
.no-activity i,
.no-ratings i {
  font-size: 50px;
  margin-bottom: 20px;
}

.error i {
  color: #e74c3c;
}

.no-activity i,
.no-ratings i {
  color: #95a5a6;
}

.no-activity h3,
.no-ratings h3 {
  margin: 10px 0;
  color: #333;
}

.no-activity p,
.no-ratings p {
  margin-bottom: 20px;
}

.activity-timeline {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.activity-icon.rating {
  background: #fff8e1;
  color: #f39c12;
  border: 2px solid #f39c12;
}

.activity-icon.review {
  background: #e8f4fc;
  color: #3498db;
  border: 2px solid #3498db;
}

.activity-content {
  flex-grow: 1;
}

.activity-text {
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
}

.activity-time {
  font-size: 12px;
  color: #999;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 13px;
}

.btn-outline {
  background: transparent;
  color: #667eea;
  border: 2px solid #667eea;
}

.btn-outline:hover {
  background: #667eea;
  color: white;
}

.btn-danger {
  background: #e74c3c;
  color: white;
  border: none;
}

.btn-danger:hover {
  background: #c0392b;
}

/* Ratings Section */
.ratings-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 40px;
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

.section-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.sort-select {
  padding: 10px 15px;
  border: 2px solid #e1e5eb;
  border-radius: 6px;
  font-size: 14px;
  background: white;
  cursor: pointer;
  min-width: 150px;
}

.ratings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.rating-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  border-left: 4px solid #667eea;
  transition: all 0.3s;
}

.rating-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  gap: 10px;
}

.movie-title {
  font-weight: 600;
  color: #333;
  cursor: pointer;
  flex-grow: 1;
}

.movie-title:hover {
  color: #667eea;
  text-decoration: underline;
}

.rating-stars {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-shrink: 0;
}

.rating-stars .star i {
  font-size: 14px;
  color: #f39c12;
}

.stars-value {
  font-weight: 600;
  color: #333;
  font-size: 14px;
  margin-left: 5px;
}

.rating-comment {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 15px;
  padding: 10px;
  background: white;
  border-radius: 6px;
}

.rating-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #e1e5eb;
}

.rating-time {
  font-size: 12px;
  color: #999;
}

.rating-actions {
  display: flex;
  gap: 8px;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
}

.page-btn {
  background: white;
  border: 2px solid #e1e5eb;
  color: #333;
  width: 40px;
  height: 40px;
  border-radius: 6px;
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

.page-numbers {
  display: flex;
  gap: 5px;
}

.page-number {
  background: white;
  border: 2px solid #e1e5eb;
  color: #333;
  width: 40px;
  height: 40px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.page-number:hover {
  border-color: #667eea;
}

.page-number.active {
  background: #667eea;
  border-color: #667eea;
  color: white;
}

.ellipsis {
  display: flex;
  align-items: center;
  padding: 0 10px;
  color: #666;
}

/* Recommendations */
.recommendations-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 40px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.recommendations-section h2 {
  margin: 0 0 25px 0;
  color: #333;
  font-size: 24px;
}

.recommendations-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.recommendation-card {
  background: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.recommendation-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.recommendation-poster {
  height: 150px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-placeholder {
  color: white;
  font-size: 40px;
  opacity: 0.8;
}

.recommendation-info {
  padding: 20px;
}

.recommendation-info .movie-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.3;
}

.movie-meta {
  margin: 0 0 8px 0;
  color: #666;
  font-size: 13px;
}

.movie-genre {
  margin: 0 0 15px 0;
  color: #667eea;
  font-size: 12px;
  font-weight: 500;
}

.recommendation-reason {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #666;
  padding: 8px;
  background: white;
  border-radius: 4px;
  border-left: 3px solid #f39c12;
}

.recommendation-reason i {
  color: #f39c12;
}

/* Profile Actions */
.profile-actions {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.profile-actions h2 {
  margin: 0 0 25px 0;
  color: #333;
  font-size: 24px;
}

.action-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.action-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 25px;
  text-align: center;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.action-card:hover {
  border-color: #667eea;
  transform: translateY(-3px);
}

.action-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  margin: 0 auto 20px;
}

.action-card h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 18px;
}

.action-card p {
  margin: 0 0 20px 0;
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .section-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .sort-select {
    width: 100%;
  }
  
  .ratings-grid {
    grid-template-columns: 1fr;
  }
  
  .recommendations-grid {
    grid-template-columns: 1fr;
  }
  
  .action-cards {
    grid-template-columns: 1fr;
  }
}
</style>