<script setup>
import { ref, onMounted } from 'vue'

const movies = ref([])
const token = ref('')
const username = ref('')
const password = ref('')
const message = ref('')

const fetchMovies = async () => {
  try {
    const res = await fetch('http://localhost:8080/api/movies')
    const data = await res.json()
    
    movies.value = data.map(movie => ({
      ...movie,
      draftStars: 5, 
      draftComment: ''
    }))
  } catch (e) {
    console.error(e)
  }
}

const login = async () => {
  try {
    const res = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    if (res.ok) {
      const data = await res.json()
      token.value = data.token
      message.value = 'Login Success!'
    } else {
      message.value = 'Login Failed'
    }
  } catch (e) {
    message.value = 'Error connecting to server'
  }
}

const submitRating = async (movie) => {
  if (!token.value) {
    alert('Please login first!')
    return
  }
  try {
    const res = await fetch('http://localhost:8080/api/ratings', {
      method: 'POST',
      headers: { 
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token.value}`
      },
      body: JSON.stringify({
        movieId: movie.id,
        userName: username.value,
        stars: movie.draftStars,      
        comment: movie.draftComment  
      })
    })
    
    if (res.ok) {
      alert('Rating added!')

      await fetchMovies() 
    } else {

      const errorData = await res.json()
      alert('Failed: ' + (errorData.message || 'Unknown error'))
    }
  } catch (e) {
    console.error(e)
    alert('Network error')
  }
}

onMounted(() => {
  fetchMovies()
})
</script>

<template>
  <div class="container">
    <h1>🎬 Movie Rating App</h1>
    
    <div class="box login-box" v-if="!token">
      <h3>Login</h3>
      <input v-model="username" placeholder="Username" />
      <input v-model="password" type="password" placeholder="Password" />
      <button @click="login">Login</button>
      <p>{{ message }}</p>
    </div>
    <div v-else class="box">
      <p>Welcome, <strong>{{ username }}</strong>! (Logged in)</p>
    </div>

    <div class="movie-list">
      <div v-for="movie in movies" :key="movie.id" class="movie-card">
        <div class="movie-info">
          <h2>{{ movie.title }} <small>({{ movie.releaseYear }})</small></h2>
          <p><strong>Genre:</strong> {{ movie.genre }}</p>
          <p><strong>Director:</strong> {{ movie.director }}</p>
          <p class="avg-rating">⭐ Avg Rating: {{ movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A' }} <span class="count">({{ movie.totalRatings }} votes)</span></p>
        </div>
        
        <div class="rating-form" v-if="token">
          <hr>
          <label>Your Rating:</label>
          <div class="form-row">
            <select v-model="movie.draftStars">
              <option :value="1">1 Star</option>
              <option :value="2">2 Stars</option>
              <option :value="3">3 Stars</option>
              <option :value="4">4 Stars</option>
              <option :value="5">5 Stars</option>
            </select>
            <input v-model="movie.draftComment" placeholder="Write a comment..." />
            <button @click="submitRating(movie)">Submit</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.container { max-width: 800px; margin: 0 auto; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; padding: 20px; color: #333; }
.box { background: #f8f9fa; padding: 20px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #e9ecef; }
.login-box { text-align: center; }
.movie-card { background: white; border: 1px solid #ddd; padding: 20px; margin-bottom: 20px; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.movie-info h2 { margin-top: 0; color: #2c3e50; }
.avg-rating { font-size: 1.1em; color: #e67e22; font-weight: bold; }
.count { font-size: 0.8em; color: #7f8c8d; font-weight: normal; }
.rating-form { margin-top: 15px; }
.form-row { display: flex; gap: 10px; }
input, select { padding: 10px; border: 1px solid #ddd; border-radius: 6px; font-size: 14px; }
input { flex-grow: 1; }
button { background: #3498db; color: white; border: none; cursor: pointer; padding: 10px 20px; border-radius: 6px; font-weight: bold; transition: background 0.2s; }
button:hover { background: #2980b9; }
</style>