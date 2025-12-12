<template>
  <div class="rating-list">
    <h4>Comments & Ratings</h4>
    
    <div v-if="loading" class="loading">Loading comments...</div>
    <div v-else-if="error" class="alert alert-error">{{ error }}</div>
    
    <div v-else-if="ratings.content.length === 0" class="no-ratings">
      No comments yet. Be the first to rate this movie!
    </div>
    
    <div v-else>
      <div v-for="rating in ratings.content" :key="rating.id" class="rating-item">
        <div class="rating-header">
          <div class="rating-stars">
            <span 
              v-for="star in 5" 
              :key="star" 
              class="star"
              :class="{ empty: star > rating.stars }"
            >
              ★
            </span>
          </div>
          <span class="rating-date">{{ formatDate(rating.createdAt) }}</span>
        </div>
        <div class="rating-user">{{ rating.userName }}</div>
        <div v-if="rating.comment" class="rating-comment">{{ rating.comment }}</div>
      </div>
      
      <!-- Pagination -->
      <div v-if="ratings.totalPages > 1" class="pagination">
        <button 
          @click="loadPage(currentPage - 1)" 
          :disabled="currentPage === 0"
          class="btn btn-secondary"
        >
          Previous
        </button>
        <span class="page-info">
          Page {{ currentPage + 1 }} of {{ ratings.totalPages }}
        </span>
        <button 
          @click="loadPage(currentPage + 1)" 
          :disabled="currentPage >= ratings.totalPages - 1"
          class="btn btn-secondary"
        >
          Next
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ratingService } from '../services/api.js'

export default {
  props: ['movieId'],
  data() {
    return {
      ratings: { content: [], totalPages: 0 },
      loading: true,
      error: null,
      currentPage: 0
    }
  },
  async created() {
    await this.loadRatings()
  },
  watch: {
    movieId() {
      this.currentPage = 0
      this.loadRatings()
    }
  },
  methods: {
    async loadRatings() {
      try {
        this.loading = true
        const response = await ratingService.getRatingsByMovie(this.movieId, this.currentPage)
        this.ratings = response.data
      } catch (err) {
        this.error = 'Failed to load comments'
        console.error(err)
      } finally {
        this.loading = false
      }
    },
    async loadPage(page) {
      this.currentPage = page
      await this.loadRatings()
    },
    formatDate(dateString) {
      return new Date(dateString).toLocaleDateString()
    }
  }
}
</script>

<style scoped>
.rating-list {
  margin-top: 1rem;
}

.rating-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1rem;
  background: #f9f9f9;
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.rating-stars {
  display: flex;
  gap: 2px;
}

.star {
  color: #ffc107;
  font-size: 1.2rem;
}

.star.empty {
  color: #ddd;
}

.rating-user {
  font-weight: bold;
  color: #333;
  margin-bottom: 0.5rem;
}

.rating-comment {
  color: #666;
  line-height: 1.4;
}

.rating-date {
  font-size: 0.9rem;
  color: #999;
}

.no-ratings {
  text-align: center;
  color: #666;
  font-style: italic;
  padding: 2rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  margin-top: 1rem;
}

.page-info {
  color: #666;
  font-size: 0.9rem;
}

.loading {
  text-align: center;
  color: #666;
  padding: 1rem;
}
</style>
