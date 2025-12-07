<template>
  <div class="movie-card">
    <div class="movie-content">
      <h3 class="movie-title">{{ movie.title }}</h3>
      <p class="movie-info">
        <strong>Director:</strong> {{ movie.director || 'Unknown' }}
      </p>
      <p class="movie-info">
        <strong>Year:</strong> {{ movie.releaseYear || 'N/A' }} | 
        <strong>Genre:</strong> {{ movie.genre || 'N/A' }}
      </p>
      <div class="movie-rating">
        <div class="stars">
          <span 
            v-for="star in 5" 
            :key="star" 
            class="star"
            :class="{ empty: star > Math.round(movie.averageRating || 0) }"
          >
            ★
          </span>
        </div>
        <span>{{ formatRating(movie.averageRating) }}</span>
      </div>
      <button @click="$emit('rate', movie)" class="btn btn-primary" style="margin-top: 1rem; width: 100%">
        Rate This Movie
      </button>
    </div>
  </div>
</template>

<script>
export default {
  props: ['movie'],
  emits: ['rate'],
  methods: {
    formatRating(rating) {
      if (!rating || rating === 0) return 'No ratings'
      return rating.toFixed(1) + ' / 5'
    }
  }
}
</script>
