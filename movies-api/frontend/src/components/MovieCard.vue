<template>
  <div class="movie-card">
    <div class="movie-poster">
      <div class="genre-badge">{{ movie.genre }}</div>
      <div class="year-badge">{{ movie.releaseYear }}</div>
    </div>
    <div class="movie-info">
      <h3 class="movie-title">{{ movie.title }}</h3>
      <p class="movie-director">Directed by {{ movie.director }}</p>
      
      <div class="rating-section">
        <div class="stars">
          <span 
            v-for="star in 5" 
            :key="star" 
            :class="{ filled: star <= Math.round(movie.averageRating || 0) }"
          >
            ★
          </span>
        </div>
        <span class="rating-text">
          {{ movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A' }}
          <span class="rating-count">({{ movie.totalRatings }} {{ movie.totalRatings === 1 ? 'rating' : 'ratings' }})</span>
        </span>
      </div>

      <button @click="$emit('rate', movie)" class="btn btn-rate">
        Rate this movie
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MovieCard',
  props: {
    movie: {
      type: Object,
      required: true
    }
  },
  emits: ['rate']
}
</script>

<style scoped>
.movie-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.movie-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.movie-poster {
  height: 180px;
  background: linear-gradient(135deg, #16213e 0%, #0f3460 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.movie-poster::after {
  content: '🎬';
  font-size: 4rem;
  opacity: 0.3;
}

.genre-badge {
  position: absolute;
  top: 1rem;
  left: 1rem;
  background: rgba(233, 69, 96, 0.9);
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
}

.year-badge {
  position: absolute;
  top: 1rem;
  right: 1rem;
  background: rgba(0, 0, 0, 0.6);
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-size: 0.75rem;
}

.movie-info {
  padding: 1.25rem;
}

.movie-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.25rem;
  color: #fff;
}

.movie-director {
  color: #888;
  font-size: 0.875rem;
  margin-bottom: 1rem;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.stars {
  display: flex;
  gap: 2px;
}

.stars span {
  color: #444;
  font-size: 1.1rem;
}

.stars span.filled {
  color: #ffd700;
}

.rating-text {
  font-weight: 600;
  color: #fff;
}

.rating-count {
  font-weight: 400;
  color: #888;
  font-size: 0.875rem;
}

.btn-rate {
  width: 100%;
  padding: 0.75rem;
  background: transparent;
  border: 1px solid #e94560;
  border-radius: 8px;
  color: #e94560;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-rate:hover {
  background: #e94560;
  color: white;
}
</style>

