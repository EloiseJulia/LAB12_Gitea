<template>
  <div class="form-container">
    <div class="card">
      <div class="page-header" style="text-align: center;">
        <h1>Welcome Back</h1>
        <p>Login to rate movies</p>
      </div>
      
      <form @submit.prevent="handleLogin">
        <div v-if="error" class="alert alert-error">
          {{ error }}
        </div>
        
        <div class="form-group">
          <label for="username">Username</label>
          <input 
            type="text" 
            id="username" 
            v-model="credentials.username" 
            class="form-input"
            placeholder="Enter your username"
            required
          >
        </div>
        
        <div class="form-group">
          <label for="password">Password</label>
          <input 
            type="password" 
            id="password" 
            v-model="credentials.password" 
            class="form-input"
            placeholder="Enter your password"
            required
          >
        </div>
        
        <button type="submit" class="btn btn-accent btn-full" :disabled="loading">
          {{ loading ? 'Logging in...' : 'Login' }}
        </button>
      </form>
      
      <p style="text-align: center; margin-top: 1.5rem; color: var(--color-text-secondary);">
        Don't have an account? 
        <router-link to="/register" style="color: var(--color-accent);">Sign up</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { authApi } from '../services/api'

export default {
  name: 'LoginView',
  data() {
    return {
      credentials: {
        username: '',
        password: ''
      },
      loading: false,
      error: null
    }
  },
  methods: {
    async handleLogin() {
      try {
        this.loading = true
        this.error = null
        
        const response = await authApi.login(this.credentials)
        const { token, username, role } = response.data
        
        // Store auth data
        localStorage.setItem('token', token)
        localStorage.setItem('username', username)
        localStorage.setItem('role', role)
        
        // Emit login event to parent
        this.$emit('login', { username, role })
        
        // Redirect to home
        this.$router.push('/')
      } catch (err) {
        this.error = err.response?.data?.message || 'Invalid username or password'
        console.error('Login error:', err)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

