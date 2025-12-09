<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <h1>{{ isLogin ? 'Welcome Back' : 'Create Account' }}</h1>
        <p>{{ isLogin ? 'Sign in to rate movies' : 'Join us to start rating movies' }}</p>
      </div>

      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="username">Username</label>
          <input 
            id="username"
            v-model="form.username" 
            type="text" 
            required 
            placeholder="Enter username"
            :disabled="loading"
          >
        </div>

        <div v-if="!isLogin" class="form-group">
          <label for="email">Email (optional)</label>
          <input 
            id="email"
            v-model="form.email" 
            type="email" 
            placeholder="Enter email"
            :disabled="loading"
          >
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input 
            id="password"
            v-model="form.password" 
            type="password" 
            required 
            placeholder="Enter password"
            :disabled="loading"
            minlength="6"
          >
        </div>

        <div v-if="error" class="error-alert">
          {{ error }}
        </div>

        <button type="submit" class="btn btn-primary" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Please wait...' : (isLogin ? 'Sign In' : 'Create Account') }}
        </button>
      </form>

      <div class="auth-footer">
        <p v-if="isLogin">
          Don't have an account? 
          <button @click="toggleMode" class="link-btn">Sign Up</button>
        </p>
        <p v-else>
          Already have an account? 
          <button @click="toggleMode" class="link-btn">Sign In</button>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { authApi } from '../services/api.js'

export default {
  name: 'Login',
  emits: ['login'],
  data() {
    return {
      isLogin: true,
      loading: false,
      error: null,
      form: {
        username: '',
        email: '',
        password: ''
      }
    }
  },
  methods: {
    toggleMode() {
      this.isLogin = !this.isLogin
      this.error = null
      this.form = {
        username: '',
        email: '',
        password: ''
      }
    },
    async handleSubmit() {
      this.loading = true
      this.error = null

      try {
        let response
        if (this.isLogin) {
          response = await authApi.login({
            username: this.form.username,
            password: this.form.password
          })
        } else {
          response = await authApi.register({
            username: this.form.username,
            email: this.form.email || undefined,
            password: this.form.password
          })
        }

        const { token, username } = response.data
        localStorage.setItem('token', token)
        localStorage.setItem('username', username)
        
        this.$emit('login', { username })
        this.$router.push('/')
      } catch (err) {
        if (err.response?.data?.message) {
          this.error = err.response.data.message
        } else if (err.response?.status === 401) {
          this.error = 'Invalid username or password'
        } else {
          this.error = this.isLogin 
            ? 'Failed to sign in. Please try again.'
            : 'Failed to create account. Please try again.'
        }
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 70vh;
}

.auth-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 2.5rem;
  width: 100%;
  max-width: 420px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  animation: slideUp 0.5s ease;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.auth-header {
  text-align: center;
  margin-bottom: 2rem;
}

.auth-header h1 {
  font-size: 1.75rem;
  margin-bottom: 0.5rem;
  background: linear-gradient(90deg, #fff, #e94560);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.auth-header p {
  color: #888;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #ccc;
}

.form-group input {
  width: 100%;
  padding: 0.875rem 1rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  color: #fff;
  font-size: 1rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #e94560;
  box-shadow: 0 0 0 3px rgba(233, 69, 96, 0.2);
}

.form-group input::placeholder {
  color: #666;
}

.form-group input:disabled {
  opacity: 0.6;
}

.error-alert {
  background: rgba(233, 69, 96, 0.15);
  border: 1px solid rgba(233, 69, 96, 0.3);
  border-radius: 8px;
  padding: 0.75rem 1rem;
  color: #e94560;
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.btn-primary {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  border: none;
  border-radius: 10px;
  color: white;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: transform 0.2s, box-shadow 0.2s;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(233, 69, 96, 0.4);
}

.btn-primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.auth-footer {
  text-align: center;
  margin-top: 1.5rem;
  color: #888;
}

.link-btn {
  background: none;
  border: none;
  color: #e94560;
  font-weight: 600;
  cursor: pointer;
  text-decoration: underline;
}

.link-btn:hover {
  color: #ff6b6b;
}
</style>

