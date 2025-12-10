<template>
  <div>
    <h2>{{ movie.title }}</h2>
    <p>Director: {{ movie.director }}</p>
    <p>Year: {{ movie.releaseYear }}</p>
    <p>Genre: {{ movie.genre }}</p>
    <p>Average Rating: {{ movie.averageRating ?? 'N/A' }}</p>

    <h3>Ratings</h3>
    <ul>
      <li v-for="r in ratings" :key="r.id">
        <strong>{{ r.userName }}</strong> - {{ r.stars }} stars
        <p v-if="r.comment">{{ r.comment }}</p>
      </li>
    </ul>

    <h3>Add Your Rating</h3>
    <form @submit.prevent="addRating">
      <input v-model="userName" placeholder="Your name" required />
      <select v-model="stars" required>
        <option :value="1">1</option>
        <option :value="2">2</option>
        <option :value="3">3</option>
        <option :value="4">4</option>
        <option :value="5">5</option>
      </select>
      <textarea v-model="comment" placeholder="Comment (optional)"></textarea>
      <button type="submit">Submit</button>
    </form>

    <router-link to="/">Back to list</router-link>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api.js'

const route = useRoute()
const movie = ref({})
const ratings = ref([])
const userName = ref('')
const stars = ref(5)
const comment = ref('')

async function load() {
  const id = route.params.id
  const [{ data: m }, { data: r }] = await Promise.all([
    api.get(`/movies/${id}`),
    api.get(`/ratings/movie/${id}`)
  ])
  movie.value = m
  ratings.value = r
}
async function addRating() {
  await api.post('/ratings', {
    movieId: movie.value.id,
    userName: userName.value,
    stars: stars.value,
    comment: comment.value
  })
  await load()
}

onMounted(load)
</script>