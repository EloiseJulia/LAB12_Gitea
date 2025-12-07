<template>
  <div class="app">
    <header class="header">
      <div class="container header-content">
        <div class="logo">🎬 Movie Ratings</div>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">Movies</router-link>
          <template v-if="isLoggedIn">
            <span class="user-info">👤 {{ username }}</span>
            <button @click="logout" class="btn btn-secondary">Logout</button>
          </template>
          <template v-else>
            <router-link to="/login" class="btn btn-primary">Login</router-link>
          </template>
        </nav>
      </div>
    </header>
    <main class="container">
      <router-view :token="token" @login="handleLogin" />
    </main>
  </div>
</template>

<script>
export default {
  data() {
    return {
      token: localStorage.getItem('token') || '',
      username: localStorage.getItem('username') || ''
    }
  },
  computed: {
    isLoggedIn() {
      return !!this.token
    }
  },
  methods: {
    handleLogin({ token, username }) {
      this.token = token
      this.username = username
      localStorage.setItem('token', token)
      localStorage.setItem('username', username)
      this.$router.push('/')
    },
    logout() {
      this.token = ''
      this.username = ''
      localStorage.removeItem('token')
      localStorage.removeItem('username')
    }
  }
}
</script>
