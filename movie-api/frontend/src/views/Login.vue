<template>
  <div class="login-container">
    <div class="login-card">
      <h2 class="login-title">{{ isRegister ? 'Create Account' : 'Login' }}</h2>
      
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label class="form-label">Username</label>
          <input 
            v-model="username" 
            type="text" 
            class="form-input" 
            required
            minlength="3"
          />
        </div>
        
        <div class="form-group">
          <label class="form-label">Password</label>
          <div style="position: relative;">
            <input 
              v-model="password" 
              :type="showPassword ? 'text' : 'password'" 
              class="form-input" 
              required
              minlength="6"
              style="padding-right: 2.5rem;"
            />
            <button 
              type="button"
              @click="showPassword = !showPassword"
              style="position: absolute; right: 0.5rem; top: 50%; transform: translateY(-50%); background: none; border: none; cursor: pointer; font-size: 1.2rem; color: var(--text-muted);"
            >
              {{ showPassword ? '👁️' : '👁️‍🗨️' }}
            </button>
          </div>
        </div>
        
        <div v-if="isRegister" class="form-group">
          <label class="form-label">Confirm Password</label>
          <input 
            v-model="confirmPassword" 
            type="password" 
            class="form-input" 
            required
          />
        </div>
        
        <div v-if="error" class="alert alert-error">{{ error }}</div>
        
        <button type="submit" class="btn btn-primary" style="width: 100%" :disabled="loading">
          {{ loading ? 'Please wait...' : (isRegister ? 'Register' : 'Login') }}
        </button>
      </form>
      
      <p style="text-align: center; margin-top: 1rem; color: var(--text-muted)">
        {{ isRegister ? 'Already have an account?' : "Don't have an account?" }}
        <a href="#" @click.prevent="isRegister = !isRegister" style="color: var(--primary)">
          {{ isRegister ? 'Login' : 'Register' }}
        </a>
      </p>
    </div>
  </div>
</template>

<script>
import { authService } from '../services/api.js'

export default {
  emits: ['login'],
  data() {
    return {
      username: '',
      password: '',
      confirmPassword: '',
      isRegister: false,
      error: null,
      loading: false,
      showPassword: false
    }
  },
  methods: {
    async handleSubmit() {
      this.error = null
      
      if (this.isRegister && this.password !== this.confirmPassword) {
        this.error = 'Passwords do not match'
        return
      }
      
      this.loading = true
      
      try {
        const response = this.isRegister 
          ? await authService.register(this.username, this.password)
          : await authService.login(this.username, this.password)
        
        if (response.data.token) {
          this.$emit('login', {
            token: response.data.token,
            username: response.data.username
          })
        } else {
          this.error = response.data.message || 'Authentication failed'
        }
      } catch (err) {
        this.error = err.response?.data?.message || 'Authentication failed'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
