<template>
  <div>
    <h1>Movie List</h1>
    <div v-if="!token">
      <input v-model="username" placeholder="username" />
      <input v-model="password" placeholder="password" type="password" />
      <button @click="login">Login</button>
      <button @click="register">Register</button>
    </div>
    <div v-else>
      <button @click="logout">Logout</button>
    </div>
    <ul>
      <li v-for="m in movies" :key="m.id">
        <router-link :to="`/movie/${m.id}`">{{ m.title }}</router-link>
        ({{ m.releaseYear }}) - Avg: {{ m.averageRating ?? 'N/A' }}
      </li>
    </ul>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '../api.js'

const movies = ref([])
const token = ref(localStorage.getItem('token'))
const username = ref('')
const password = ref('')

async function load() {
  const { data } = await api.get('/movies')
  movies.value = data
}
async function login() {
  const { data } = await api.post('/auth/login', { username: username.value, password: password.value })
  localStorage.setItem('token', data.token)
  token.value = data.token
  await load()
}
async function register() {
  await api.post('/auth/register', { username: username.value, password: password.value })
  await login()
}
function logout() {
  localStorage.removeItem('token')
  token.value = null
}

onMounted(load)
</script>