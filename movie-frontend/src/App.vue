<template>
  <div class="app">
    <nav class="navbar">
      <div class="nav-brand">
        <router-link to="/">🎬 Movie Ratings</router-link>
      </div>
      <div class="nav-links">
        <router-link to="/" class="nav-link">Home</router-link>
        <template v-if="!isLoggedIn">
          <router-link to="/login" class="nav-link">Login</router-link>
          <router-link to="/register" class="nav-link btn-primary">Sign Up</router-link>
        </template>
        <template v-else>
          <span class="user-info">{{ username }}</span>
          <button @click="logout" class="nav-link btn-logout">Logout</button>
        </template>
      </div>
    </nav>
    
    <main class="main-content">
      <router-view @login="handleLogin" />
    </main>
    
    <footer class="footer">
      <p>Movie Rating API - System Administration Final Exam</p>
      <p>Student ID: 2023901707</p>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      isLoggedIn: false,
      username: ''
    }
  },
  mounted() {
    this.checkAuth()
  },
  methods: {
    checkAuth() {
      const token = localStorage.getItem('token')
      const storedUsername = localStorage.getItem('username')
      if (token && storedUsername) {
        this.isLoggedIn = true
        this.username = storedUsername
      }
    },
    handleLogin(userData) {
      this.isLoggedIn = true
      this.username = userData.username
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      this.isLoggedIn = false
      this.username = ''
      this.$router.push('/')
    }
  }
}
</script>

