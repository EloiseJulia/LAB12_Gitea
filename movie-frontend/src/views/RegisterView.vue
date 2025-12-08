<template>
  <div class="form-container">
    <div class="card">
      <div class="page-header" style="text-align: center;">
        <h1>Create Account</h1>
        <p>Join to start rating movies</p>
      </div>
      
      <form @submit.prevent="handleRegister">
        <div v-if="error" class="alert alert-error">
          {{ error }}
        </div>
        
        <div v-if="success" class="alert alert-success">
          {{ success }}
        </div>
        
        <div class="form-group">
          <label for="username">Username</label>
          <input 
            type="text" 
            id="username" 
            v-model="userData.username" 
            class="form-input"
            placeholder="Choose a username"
            minlength="3"
            required
          >
        </div>
        
        <div class="form-group">
          <label for="email">Email</label>
          <input 
            type="email" 
            id="email" 
            v-model="userData.email" 
            class="form-input"
            placeholder="Enter your email"
            required
          >
        </div>
        
        <div class="form-group">
          <label for="password">Password</label>
          <input 
            type="password" 
            id="password" 
            v-model="userData.password" 
            class="form-input"
            placeholder="Create a password (min 6 chars)"
            minlength="6"
            required
          >
        </div>
        
        <button type="submit" class="btn btn-accent btn-full" :disabled="loading">
          {{ loading ? 'Creating account...' : 'Sign Up' }}
        </button>
      </form>
      
      <p style="text-align: center; margin-top: 1.5rem; color: var(--color-text-secondary);">
        Already have an account? 
        <router-link to="/login" style="color: var(--color-accent);">Login</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { authApi } from '../services/api'

export default {
  name: 'RegisterView',
  data() {
    return {
      userData: {
        username: '',
        email: '',
        password: ''
      },
      loading: false,
      error: null,
      success: null
    }
  },
  methods: {
    async handleRegister() {
      try {
        this.loading = true
        this.error = null
        this.success = null
        
        const response = await authApi.register(this.userData)
        const { token, username, role } = response.data
        
        // Store auth data
        localStorage.setItem('token', token)
        localStorage.setItem('username', username)
        localStorage.setItem('role', role)
        
        // Emit login event to parent
        this.$emit('login', { username, role })
        
        this.success = 'Account created successfully!'
        
        // Redirect after a short delay
        setTimeout(() => {
          this.$router.push('/')
        }, 1000)
      } catch (err) {
        this.error = err.response?.data?.message || 'Failed to create account. Please try again.'
        console.error('Registration error:', err)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

