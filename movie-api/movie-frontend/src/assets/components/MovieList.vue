<template>
  <div class="movie-list-container">
    <div class="header">
      <h2>Movie Catalog</h2>
      <div class="controls">
        <div class="search-box">
          <i class="fas fa-search"></i>
          <input 
            v-model="searchQuery" 
            @input="debounceSearch"
            placeholder="Search movies..."
            type="text"
          >
        </div>
        <select v-model="selectedGenre" @change="filterByGenre" class="genre-filter">
          <option value="">All Genres</option>
          <option v-for="genre in genres" :key="genre" :value="genre">{{ genre }}</option>
        </select>
        <select v-model="sortBy" @change="sortMovies" class="sort-filter">
          <option value="title">Title A-Z</option>
          <option value="-title">Title Z-A</option>
          <option value="-averageRating">Highest Rated</option>
          <option value="-totalRatings">Most Ratings</option>
          <option value="-releaseYear">Newest</option>
          <option value="releaseYear">Oldest</option>
        </select>
      </div>
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading movies...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <i class="fas fa-exclamation-triangle"></i>
      <p>{{ error }}</p>
      <button @click="fetchMovies" class="retry-btn">Retry</button>
    </div>

    <div v-else-if="filteredMovies.length === 0" class="no-results">
      <i class="fas fa-film"></i>
      <p>No movies found matching your criteria.</p>
    </div>

    <div v-else class="movies-grid">
      <div 
        v-for="movie in filteredMovies" 
        :key="movie.id" 
        class="movie-card"
        @click="viewMovie(movie.id)"
      >
        <div class="movie-poster">
          <div class="poster-placeholder">
            <i class="fas fa-film"></i>
          </div>
          <div class="rating-badge" :class="getRatingClass(movie.averageRating)">
            {{ movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A' }}
          </div>
        </div>
        
        <div class="movie-info">
          <h3 class="movie-title">{{ movie.title }}</h3>
          <p class="movie-director">
            <i class="fas fa-user"></i> {{ movie.director }}
          </p>
          <p class="movie-year">
            <i class="fas fa-calendar"></i> {{ movie.releaseYear }}
          </p>
          <p class="movie-genre">
            <i class="fas fa-tag"></i> {{ movie.genre }}
          </p>
          
          <div class="stats">
            <div class="stat">
              <i class="fas fa-star"></i>
              <span>{{ movie.totalRatings || 0 }} ratings</span>
            </div>
            <div v-if="movie.recentRatings" class="stat">
              <i class="fas fa-clock"></i>
              <span>{{ movie.recentRatings }} recent</span>
            </div>
          </div>
          
          <button 
            @click.stop="rateMovie(movie.id, movie.title)"
            class="rate-btn"
            :disabled="!isAuthenticated"
            :title="!isAuthenticated ? 'Please login to rate movies' : 'Rate this movie'"
          >
            <i class="fas fa-star"></i> Rate
          </button>
        </div>
      </div>
    </div>

    <div v-if="!loading && filteredMovies.length > 0" class="pagination">
      <button 
        @click="prevPage" 
        :disabled="currentPage === 1"
        class="page-btn"
      >
        <i class="fas fa-chevron-left"></i> Previous
      </button>
      <span class="page-info">Page {{ currentPage }} of {{ totalPages }}</span>
      <button 
        @click="nextPage" 
        :disabled="currentPage === totalPages"
        class="page-btn"
      >
        Next <i class="fas fa-chevron-right"></i>
      </button>
    </div>

    <div class="stats-summary">
      <div class="stat-card">
        <i class="fas fa-film"></i>
        <h3>{{ totalMovies }}</h3>
        <p>Total Movies</p>
      </div>
      <div class="stat-card">
        <i class="fas fa-star"></i>
        <h3>{{ averageOverallRating.toFixed(1) }}</h3>
        <p>Average Rating</p>
      </div>
      <div class="stat-card">
        <i class="fas fa-users"></i>
        <h3>{{ totalRatings }}</h3>
        <p>Total Ratings</p>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import _ from 'lodash';

export default {
  name: 'MovieList',
  data() {
    return {
      searchQuery: '',
      selectedGenre: '',
      sortBy: '-averageRating',
      currentPage: 1,
      pageSize: 12,
      debouncedSearch: null
    };
  },
  computed: {
    ...mapState({
      movies: state => state.movies.movies,
      loading: state => state.movies.loading,
      error: state => state.movies.error,
      isAuthenticated: state => state.auth.isAuthenticated,
      user: state => state.auth.user
    }),
    
    genres() {
      const genres = new Set();
      this.movies.forEach(movie => {
        if (movie.genre) {
          genres.add(movie.genre);
        }
      });
      return Array.from(genres).sort();
    },
    
    filteredMovies() {
      let filtered = [...this.movies];
      
      // Filter by search query
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase();
        filtered = filtered.filter(movie => 
          movie.title.toLowerCase().includes(query) ||
          movie.director.toLowerCase().includes(query) ||
          movie.genre.toLowerCase().includes(query)
        );
      }
      
      // Filter by genre
      if (this.selectedGenre) {
        filtered = filtered.filter(movie => 
          movie.genre === this.selectedGenre
        );
      }
      
      // Sort movies
      if (this.sortBy) {
        const sortField = this.sortBy.startsWith('-') ? this.sortBy.slice(1) : this.sortBy;
        const order = this.sortBy.startsWith('-') ? -1 : 1;
        
        filtered.sort((a, b) => {
          let aVal = a[sortField];
          let bVal = b[sortField];
          
          // Handle null/undefined values
          if (aVal == null) aVal = '';
          if (bVal == null) bVal = '';
          
          if (typeof aVal === 'string' && typeof bVal === 'string') {
            return aVal.localeCompare(bVal) * order;
          }
          return (aVal - bVal) * order;
        });
      }
      
      // Pagination
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return filtered.slice(start, end);
    },
    
    totalPages() {
      let filtered = [...this.movies];
      if (this.searchQuery || this.selectedGenre) {
        if (this.searchQuery) {
          const query = this.searchQuery.toLowerCase();
          filtered = filtered.filter(movie => 
            movie.title.toLowerCase().includes(query) ||
            movie.director.toLowerCase().includes(query) ||
            movie.genre.toLowerCase().includes(query)
          );
        }
        if (this.selectedGenre) {
          filtered = filtered.filter(movie => 
            movie.genre === this.selectedGenre
          );
        }
      }
      return Math.ceil(filtered.length / this.pageSize);
    },
    
    totalMovies() {
      return this.movies.length;
    },
    
    averageOverallRating() {
      if (this.movies.length === 0) return 0;
      const moviesWithRatings = this.movies.filter(m => m.averageRating > 0);
      if (moviesWithRatings.length === 0) return 0;
      const sum = moviesWithRatings.reduce((acc, movie) => acc + movie.averageRating, 0);
      return sum / moviesWithRatings.length;
    },
    
    totalRatings() {
      return this.movies.reduce((acc, movie) => acc + (movie.totalRatings || 0), 0);
    }
  },
  created() {
    this.fetchMovies();
  },
  methods: {
    ...mapActions('movies', ['fetchMovies']),
    
    getRatingClass(rating) {
      if (!rating || rating === 0) return 'no-rating';
      if (rating >= 4) return 'high-rating';
      if (rating >= 3) return 'medium-rating';
      return 'low-rating';
    },
    
    debounceSearch: _.debounce(function() {
      this.currentPage = 1;
    }, 300),
    
    filterByGenre() {
      this.currentPage = 1;
    },
    
    sortMovies() {
      this.currentPage = 1;
    },
    
    viewMovie(movieId) {
      this.$router.push(`/movie/${movieId}`);
    },
    
    rateMovie(movieId, movieTitle) {
      if (!this.isAuthenticated) {
        this.$router.push('/login');
        return;
      }
      this.$emit('rate-movie', { movieId, movieTitle });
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
    }
  }
};
</script>

<style scoped>
.movie-list-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 20px;
}

.header h2 {
  color: #333;
  font-size: 28px;
  font-weight: 600;
  margin: 0;
}

.controls {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  min-width: 250px;
}

.search-box i {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #666;
}

.search-box input {
  width: 100%;
  padding: 12px 15px 12px 45px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.genre-filter,
.sort-filter {
  padding: 12px 15px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  cursor: pointer;
  min-width: 150px;
}

.genre-filter:focus,
.sort-filter:focus {
  outline: none;
  border-color: #667eea;
}

.movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
  margin-bottom: 30px;
}

.movie-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.movie-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.movie-poster {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-placeholder {
  color: white;
  font-size: 60px;
  opacity: 0.8;
}

.rating-badge {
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

.rating-badge.high-rating {
  color: #27ae60;
  border: 2px solid #27ae60;
}

.rating-badge.medium-rating {
  color: #f39c12;
  border: 2px solid #f39c12;
}

.rating-badge.low-rating {
  color: #e74c3c;
  border: 2px solid #e74c3c;
}

.rating-badge.no-rating {
  color: #95a5a6;
  border: 2px solid #95a5a6;
}

.movie-info {
  padding: 20px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.movie-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.3;
}

.movie-director,
.movie-year,
.movie-genre {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 8px;
}

.movie-director i,
.movie-year i,
.movie-genre i {
  width: 16px;
  color: #667eea;
}

.stats {
  display: flex;
  justify-content: space-between;
  margin: 15px 0;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.stat {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #777;
}

.stat i {
  color: #f39c12;
}

.rate-btn {
  margin-top: auto;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 12px;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.rate-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.rate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading,
.error-message,
.no-results {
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

.error-message i {
  font-size: 50px;
  color: #e74c3c;
  margin-bottom: 20px;
}

.error-message p {
  font-size: 16px;
  margin-bottom: 20px;
}

.retry-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 10px 25px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
}

.no-results i {
  font-size: 50px;
  color: #95a5a6;
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin: 40px 0;
}

.page-btn {
  background: white;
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

.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 40px;
}

.stat-card {
  background: white;
  padding: 25px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.stat-card i {
  font-size: 40px;
  color: #667eea;
  margin-bottom: 15px;
}

.stat-card h3 {
  margin: 0;
  font-size: 32px;
  color: #333;
  font-weight: 600;
}

.stat-card p {
  margin: 5px 0 0 0;
  color: #666;
  font-size: 14px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header h2 {
    text-align: center;
  }
  
  .controls {
    flex-direction: column;
  }
  
  .search-box,
  .genre-filter,
  .sort-filter {
    width: 100%;
  }
  
  .movies-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
  
  .stats-summary {
    grid-template-columns: 1fr;
  }
}
</style>