<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <i class="fas fa-film"></i>
          <span>MovieRatings</span>
        </div>
        <h1>Welcome Back</h1>
        <p>Sign in to rate movies and access your profile</p>
      </div>
      
      <div class="login-body">
        <form @submit.prevent="handleLogin">
          <div class="form-group">
            <label for="username">
              <i class="fas fa-user"></i> Username
            </label>
            <input
              id="username"
              v-model="username"
              type="text"
              placeholder="Enter your username"
              required
              :class="{ 'error': errors.username }"
            />
            <div v-if="errors.username" class="error-message">
              <i class="fas fa-exclamation-circle"></i> {{ errors.username }}
            </div>
          </div>
          
          <div class="form-group">
            <div class="password-header">
              <label for="password">
                <i class="fas fa-lock"></i> Password
              </label>
              <router-link to="/forgot-password" class="forgot-link">
                Forgot password?
              </router-link>
            </div>
            <div class="password-input">
              <input
                id="password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="Enter your password"
                required
                :class="{ 'error': errors.password }"
              />
              <button
                type="button"
                class="toggle-password"
                @click="showPassword = !showPassword"
              >
                <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
              </button>
            </div>
            <div v-if="errors.password" class="error-message">
              <i class="fas fa-exclamation-circle"></i> {{ errors.password }}
            </div>
          </div>
          
          <div class="form-group remember-me">
            <input
              id="remember"
              v-model="rememberMe"
              type="checkbox"
            />
            <label for="remember">Remember me</label>
          </div>
          
          <button
            type="submit"
            class="login-btn"
            :disabled="loading"
          >
            <span v-if="loading">
              <i class="fas fa-spinner fa-spin"></i> Signing in...
            </span>
            <span v-else>
              <i class="fas fa-sign-in-alt"></i> Sign In
            </span>
          </button>
          
          <div v-if="serverError" class="server-error">
            <i class="fas fa-exclamation-triangle"></i>
            <p>{{ serverError }}</p>
          </div>
        </form>
        
        <div class="divider">
          <span>or continue with</span>
        </div>
        
        <div class="social-login">
          <button class="social-btn google" @click="socialLogin('google')">
            <i class="fab fa-google"></i> Google
          </button>
          <button class="social-btn github" @click="socialLogin('github')">
            <i class="fab fa-github"></i> GitHub
          </button>
        </div>
        
        <div class="register-link">
          <p>Don't have an account? <router-link to="/register">Sign up now</router-link></p>
        </div>
      </div>
      
      <div class="login-footer">
        <p>By signing in, you agree to our <a href="#">Terms of Service</a> and <a href="#">Privacy Policy</a></p>
      </div>
    </div>
    
    <div class="features">
      <div class="feature">
        <i class="fas fa-star"></i>
        <h3>Rate Movies</h3>
        <p>Share your opinions on thousands of movies</p>
      </div>
      <div class="feature">
        <i class="fas fa-comments"></i>
        <h3>Write Reviews</h3>
        <p>Share detailed reviews and read others' opinions</p>
      </div>
      <div class="feature">
        <i class="fas fa-heart"></i>
        <h3>Personalized</h3>
        <p>Get recommendations based on your ratings</p>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapState } from 'vuex';

export default {
  name: 'Login',
  data() {
    return {
      username: '',
      password: '',
      rememberMe: false,
      showPassword: false,
      loading: false,
      errors: {},
      serverError: null
    };
  },
  computed: {
    ...mapState({
      isAuthenticated: state => state.auth.isAuthenticated
    })
  },
  created() {
    // Redirect if already logged in
    if (this.isAuthenticated) {
      this.$router.push('/');
    }
  },
  methods: {
    ...mapActions('auth', ['login']),
    
    validateForm() {
      this.errors = {};
      let isValid = true;
      
      // Username validation
      if (!this.username.trim()) {
        this.errors.username = 'Username is required';
        isValid = false;
      } else if (this.username.length < 3) {
        this.errors.username = 'Username must be at least 3 characters';
        isValid = false;
      } else if (this.username.length > 20) {
        this.errors.username = 'Username must be less than 20 characters';
        isValid = false;
      }
      
      // Password validation
      if (!this.password) {
        this.errors.password = 'Password is required';
        isValid = false;
      } else if (this.password.length < 6) {
        this.errors.password = 'Password must be at least 6 characters';
        isValid = false;
      }
      
      return isValid;
    },
    
    async handleLogin() {
      if (!this.validateForm()) {
        return;
      }
      
      this.loading = true;
      this.serverError = null;
      
      try {
        const credentials = {
          username: this.username,
          password: this.password
        };
        
        await this.login(credentials);
        
        // Store remember me preference
        if (this.rememberMe) {
          localStorage.setItem('rememberMe', 'true');
        }
        
        // Show success notification
        this.$notify({
          title: 'Welcome back!',
          text: 'Successfully logged in.',
          type: 'success'
        });
        
        // Redirect to home or intended route
        const redirectTo = this.$route.query.redirect || '/';
        this.$router.push(redirectTo);
        
      } catch (error) {
        if (error.response?.status === 401) {
          this.serverError = 'Invalid username or password';
        } else if (error.response?.status === 429) {
          this.serverError = 'Too many login attempts. Please try again later.';
        } else {
          this.serverError = 'An error occurred. Please try again.';
        }
      } finally {
        this.loading = false;
      }
    },
    
    socialLogin(provider) {
      // In a real app, this would redirect to OAuth provider
      this.$notify({
        title: 'Coming Soon',
        text: `${provider.charAt(0).toUpperCase() + provider.slice(1)} login will be available soon!`,
        type: 'info'
      });
    }
  }
};
</script>

<style scoped>
.login-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  gap: 40px;
  align-items: center;
}

@media (max-width: 1024px) {
  .login-container {
    grid-template-columns: 1fr;
    padding: 40px 20px;
  }
}

.login-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
  max-width: 480px;
  margin: 0 auto;
  width: 100%;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #667eea;
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
}

.logo i {
  font-size: 32px;
}

.login-header h1 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 32px;
  font-weight: 600;
}

.login-header p {
  margin: 0;
  color: #666;
  font-size: 16px;
}

.login-body {
  margin-bottom: 30px;
}

.form-group {
  margin-bottom: 25px;
}

.form-group label {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
  font-size: 14px;
}

.form-group label i {
  color: #667eea;
  width: 20px;
}

.form-group input[type="text"],
.form-group input[type="password"] {
  width: 100%;
  padding: 15px 20px;
  border: 2px solid #e1e5eb;
  border-radius: 10px;
  font-size: 16px;
  transition: all 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input.error {
  border-color: #e74c3c;
}

.form-group input.error:focus {
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.1);
}

.error-message {
  color: #e74c3c;
  font-size: 13px;
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.password-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.forgot-link {
  color: #667eea;
  font-size: 13px;
  text-decoration: none;
  font-weight: 500;
}

.forgot-link:hover {
  text-decoration: underline;
}

.password-input {
  position: relative;
}

.password-input input {
  padding-right: 50px;
}

.toggle-password {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 5px;
  font-size: 18px;
  transition: color 0.3s;
}

.toggle-password:hover {
  color: #333;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 10px;
}

.remember-me input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.remember-me label {
  margin: 0;
  cursor: pointer;
  font-size: 14px;
  color: #555;
}

.login-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.server-error {
  background: #fee;
  color: #e74c3c;
  padding: 15px;
  border-radius: 8px;
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-left: 4px solid #e74c3c;
}

.server-error i {
  font-size: 20px;
}

.server-error p {
  margin: 0;
  font-size: 14px;
}

.divider {
  display: flex;
  align-items: center;
  margin: 30px 0;
  color: #999;
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e1e5eb;
}

.divider span {
  padding: 0 15px;
}

.social-login {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-bottom: 30px;
}

.social-btn {
  padding: 14px;
  border: 2px solid #e1e5eb;
  border-radius: 8px;
  background: white;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 15px;
}

.social-btn.google {
  color: #db4437;
}

.social-btn.google:hover {
  background: #f8f8f8;
  border-color: #db4437;
}

.social-btn.github {
  color: #333;
}

.social-btn.github:hover {
  background: #f8f8f8;
  border-color: #333;
}

.register-link {
  text-align: center;
  color: #666;
  font-size: 15px;
}

.register-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
}

.register-link a:hover {
  text-decoration: underline;
}

.login-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #e1e5eb;
  font-size: 12px;
  color: #999;
}

.login-footer a {
  color: #667eea;
  text-decoration: none;
}

.login-footer a:hover {
  text-decoration: underline;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 30px;
  max-width: 400px;
  margin: 0 auto;
}

.feature {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  padding: 30px;
  color: white;
  text-align: center;
  transition: transform 0.3s;
}

.feature:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.15);
}

.feature i {
  font-size: 40px;
  margin-bottom: 20px;
  color: white;
}

.feature h3 {
  margin: 0 0 10px 0;
  font-size: 22px;
  font-weight: 600;
}

.feature p {
  margin: 0;
  font-size: 15px;
  opacity: 0.9;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .login-card {
    padding: 30px 20px;
  }
  
  .features {
    max-width: 100%;
  }
  
  .feature {
    padding: 20px;
  }
  
  .social-login {
    grid-template-columns: 1fr;
  }
}
</style>