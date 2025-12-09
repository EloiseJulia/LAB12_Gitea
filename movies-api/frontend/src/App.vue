<template>
  <div id="app">
    <nav class="navbar">
      <div class="nav-brand">
        <span class="logo">🎬</span>
        <span class="brand-text">Movie Ratings</span>
      </div>
      <div class="nav-links">
        <router-link to="/" class="nav-link">Home</router-link>
        <template v-if="isLoggedIn">
          <span class="user-info">{{ username }}</span>
          <button @click="logout" class="btn btn-logout">Logout</button>
        </template>
        <router-link v-else to="/login" class="nav-link">Login</router-link>
      </div>
    </nav>
    <main class="main-content">
      <router-view :key="$route.fullPath" @login="handleLogin" />
    </main>
    <footer class="footer">
      <p>Movie Rating API © 2024 - System Administration Final Exam</p>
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
      const username = localStorage.getItem('username')
      if (token && username) {
        this.isLoggedIn = true
        this.username = username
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
      this.$router.push('/login')
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Poppins', sans-serif;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  min-height: 100vh;
  color: #e0e0e0;
}

#app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.logo {
  font-size: 1.8rem;
}

.brand-text {
  font-size: 1.5rem;
  font-weight: 600;
  background: linear-gradient(90deg, #e94560, #ff6b6b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-link {
  color: #e0e0e0;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.nav-link:hover {
  color: #e94560;
}

.user-info {
  color: #e94560;
  font-weight: 500;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s;
}

.btn-logout {
  background: transparent;
  color: #e94560;
  border: 1px solid #e94560;
}

.btn-logout:hover {
  background: #e94560;
  color: white;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.footer {
  text-align: center;
  padding: 1rem;
  background: rgba(0, 0, 0, 0.3);
  color: #888;
  font-size: 0.875rem;
}
</style>

