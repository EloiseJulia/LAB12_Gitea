<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="logo">
          <i class="fas fa-film"></i>
          <span>MovieRatings</span>
        </div>
        <h1>Create Account</h1>
        <p>Join our community of movie lovers</p>
      </div>
      
      <div class="register-body">
        <form @submit.prevent="handleRegister">
          <div class="form-row">
            <div class="form-group">
              <label for="username">
                <i class="fas fa-user"></i> Username *
              </label>
              <input
                id="username"
                v-model="formData.username"
                type="text"
                placeholder="Choose a username"
                required
                :class="{ 'error': errors.username }"
                @blur="validateUsername"
              />
              <div v-if="errors.username" class="error-message">
                <i class="fas fa-exclamation-circle"></i> {{ errors.username }}
              </div>
              <div v-if="usernameAvailable !== null && !errors.username" class="availability">
                <i :class="usernameAvailable ? 'fas fa-check-circle success' : 'fas fa-times-circle error'"></i>
                <span :class="usernameAvailable ? 'success' : 'error'">
                  {{ usernameAvailable ? 'Username available' : 'Username taken' }}
                </span>
              </div>
            </div>
            
            <div class="form-group">
              <label for="email">
                <i class="fas fa-envelope"></i> Email *
              </label>
              <input
                id="email"
                v-model="formData.email"
                type="email"
                placeholder="your@email.com"
                required
                :class="{ 'error': errors.email }"
                @blur="validateEmail"
              />
              <div v-if="errors.email" class="error-message">
                <i class="fas fa-exclamation-circle"></i> {{ errors.email }}
              </div>
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label for="password">
                <i class="fas fa-lock"></i> Password *
              </label>
              <div class="password-input">
                <input
                  id="password"
                  v-model="formData.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="Create a strong password"
                  required
                  :class="{ 'error': errors.password }"
                  @input="validatePassword"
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
              
              <div class="password-strength">
                <div class="strength-meter">
                  <div 
                    class="strength-bar" 
                    :class="passwordStrengthClass"
                    :style="{ width: passwordStrength + '%' }"
                  ></div>
                </div>
                <div class="strength-label">{{ passwordStrengthLabel }}</div>
              </div>
              
              <div class="password-requirements">
                <p>Password must contain:</p>
                <ul>
                  <li :class="{ 'met': passwordRequirements.length }">
                    <i :class="passwordRequirements.length ? 'fas fa-check' : 'fas fa-circle'"></i>
                    6-40 characters
                  </li>
                  <li :class="{ 'met': passwordRequirements.lowercase }">
                    <i :class="passwordRequirements.lowercase ? 'fas fa-check' : 'fas fa-circle'"></i>
                    Lowercase letter
                  </li>
                  <li :class="{ 'met': passwordRequirements.uppercase }">
                    <i :class="passwordRequirements.uppercase ? 'fas fa-check' : 'fas fa-circle'"></i>
                    Uppercase letter
                  </li>
                  <li :class="{ 'met': passwordRequirements.number }">
                    <i :class="passwordRequirements.number ? 'fas fa-check' : 'fas fa-circle'"></i>
                    Number
                  </li>
                </ul>
              </div>
            </div>
            
            <div class="form-group">
              <label for="confirmPassword">
                <i class="fas fa-lock"></i> Confirm Password *
              </label>
              <div class="password-input">
                <input
                  id="confirmPassword"
                  v-model="formData.confirmPassword"
                  :type="showConfirmPassword ? 'text' : 'password'"
                  placeholder="Confirm your password"
                  required
                  :class="{ 'error': errors.confirmPassword }"
                  @input="validateConfirmPassword"
                />
                <button
                  type="button"
                  class="toggle-password"
                  @click="showConfirmPassword = !showConfirmPassword"
                >
                  <i :class="showConfirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button>
              </div>
              <div v-if="errors.confirmPassword" class="error-message">
                <i class="fas fa-exclamation-circle"></i> {{ errors.confirmPassword }}
              </div>
            </div>
          </div>
          
          <div class="form-group">
            <label class="checkbox-label">
              <input
                v-model="formData.agreeTerms"
                type="checkbox"
                required
              />
              <span>I agree to the <a href="#">Terms of Service</a> and <a href="#">Privacy Policy</a> *</span>
            </label>
          </div>
          
          <div class="form-group">
            <label class="checkbox-label">
              <input
                v-model="formData.receiveUpdates"
                type="checkbox"
              />
              <span>Send me movie recommendations and updates (optional)</span>
            </label>
          </div>
          
          <button
            type="submit"
            class="register-btn"
            :disabled="loading"
          >
            <span v-if="loading">
              <i class="fas fa-spinner fa-spin"></i> Creating Account...
            </span>
            <span v-else>
              <i class="fas fa-user-plus"></i> Create Account
            </span>
          </button>
          
          <div v-if="serverError" class="server-error">
            <i class="fas fa-exclamation-triangle"></i>
            <p>{{ serverError }}</p>
          </div>
        </form>
        
        <div class="divider">
          <span>or sign up with</span>
        </div>
        
        <div class="social-register">
          <button class="social-btn google" @click="socialRegister('google')">
            <i class="fab fa-google"></i> Google
          </button>
          <button class="social-btn github" @click="socialRegister('github')">
            <i class="fab fa-github"></i> GitHub
          </button>
        </div>
        
        <div class="login-link">
          <p>Already have an account? <router-link to="/login">Sign in</router-link></p>
        </div>
      </div>
    </div>
    
    <div class="benefits">
      <h2>Why Join MovieRatings?</h2>
      <div class="benefits-grid">
        <div class="benefit">
          <div class="benefit-icon">
            <i class="fas fa-star"></i>
          </div>
          <h3>Rate & Review</h3>
          <p>Share your opinions on all your favorite movies</p>
        </div>
        <div class="benefit">
          <div class="benefit-icon">
            <i class="fas fa-heart"></i>
          </div>
          <h3>Personal Feed</h3>
          <p>Get personalized recommendations based on your taste</p>
        </div>
        <div class="benefit">
          <div class="benefit-icon">
            <i class="fas fa-users"></i>
          </div>
          <h3>Join Community</h3>
          <p>Connect with other movie lovers and share insights</p>
        </div>
        <div class="benefit">
          <div class="benefit-icon">
            <i class="fas fa-trophy"></i>
          </div>
          <h3>Earn Badges</h3>
          <p>Unlock achievements for your movie watching activity</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex';
import _ from 'lodash';

export default {
  name: 'Register',
  data() {
    return {
      formData: {
        username: '',
        email: '',
        password: '',
        confirmPassword: '',
        agreeTerms: false,
        receiveUpdates: false
      },
      showPassword: false,
      showConfirmPassword: false,
      loading: false,
      errors: {},
      serverError: null,
      usernameAvailable: null,
      passwordStrength: 0,
      passwordRequirements: {
        length: false,
        lowercase: false,
        uppercase: false,
        number: false
      },
      checkUsernameAvailability: null
    };
  },
  computed: {
    passwordStrengthLabel() {
      if (this.passwordStrength < 25) return 'Very Weak';
      if (this.passwordStrength < 50) return 'Weak';
      if (this.passwordStrength < 75) return 'Fair';
      if (this.passwordStrength < 100) return 'Strong';
      return 'Very Strong';
    },
    
    passwordStrengthClass() {
      if (this.passwordStrength < 25) return 'very-weak';
      if (this.passwordStrength < 50) return 'weak';
      if (this.passwordStrength < 75) return 'fair';
      if (this.passwordStrength < 100) return 'strong';
      return 'very-strong';
    }
  },
  created() {
    // Initialize debounced username check
    this.checkUsernameAvailability = _.debounce(async (username) => {
      if (username.length < 3) {
        this.usernameAvailable = null;
        return;
      }
      
      try {
        // In a real app, this would be an API call
        // For demo, we'll simulate checking
        await new Promise(resolve => setTimeout(resolve, 500));
        
        // Simulate taken usernames
        const takenUsernames = ['admin', 'user', 'test', 'movie', 'rating'];
        this.usernameAvailable = !takenUsernames.includes(username.toLowerCase());
      } catch (error) {
        console.error('Username check failed:', error);
      }
    }, 500);
  },
  methods: {
    ...mapActions('auth', ['register']),
    
    validateUsername() {
      this.errors.username = '';
      
      if (!this.formData.username.trim()) {
        this.errors.username = 'Username is required';
        return false;
      }
      
      if (this.formData.username.length < 3) {
        this.errors.username = 'Username must be at least 3 characters';
        return false;
      }
      
      if (this.formData.username.length > 20) {
        this.errors.username = 'Username must be less than 20 characters';
        return false;
      }
      
      if (!/^[a-zA-Z0-9_]+$/.test(this.formData.username)) {
        this.errors.username = 'Username can only contain letters, numbers, and underscores';
        return false;
      }
      
      // Check availability
      if (this.formData.username.length >= 3) {
        this.checkUsernameAvailability(this.formData.username);
      }
      
      return true;
    },
    
    validateEmail() {
      this.errors.email = '';
      
      if (!this.formData.email.trim()) {
        this.errors.email = 'Email is required';
        return false;
      }
      
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(this.formData.email)) {
        this.errors.email = 'Please enter a valid email address';
        return false;
      }
      
      return true;
    },
    
    validatePassword() {
      this.errors.password = '';
      
      if (!this.formData.password) {
        this.errors.password = 'Password is required';
        return false;
      }
      
      // Check requirements
      this.passwordRequirements.length = this.formData.password.length >= 6 && this.formData.password.length <= 40;
      this.passwordRequirements.lowercase = /[a-z]/.test(this.formData.password);
      this.passwordRequirements.uppercase = /[A-Z]/.test(this.formData.password);
      this.passwordRequirements.number = /[0-9]/.test(this.formData.password);
      
      // Calculate strength
      let strength = 0;
      if (this.passwordRequirements.length) strength += 25;
      if (this.passwordRequirements.lowercase) strength += 25;
      if (this.passwordRequirements.uppercase) strength += 25;
      if (this.passwordRequirements.number) strength += 25;
      
      this.passwordStrength = strength;
      
      // Check if all requirements met
      const allMet = Object.values(this.passwordRequirements).every(req => req);
      
      if (!allMet) {
        this.errors.password = 'Password does not meet all requirements';
        return false;
      }
      
      return true;
    },
    
    validateConfirmPassword() {
      this.errors.confirmPassword = '';
      
      if (!this.formData.confirmPassword) {
        this.errors.confirmPassword = 'Please confirm your password';
        return false;
      }
      
      if (this.formData.password !== this.formData.confirmPassword) {
        this.errors.confirmPassword = 'Passwords do not match';
        return false;
      }
      
      return true;
    },
    
    validateForm() {
      const validations = [
        this.validateUsername(),
        this.validateEmail(),
        this.validatePassword(),
        this.validateConfirmPassword()
      ];
      
      return validations.every(v => v === true);
    },
    
    async handleRegister() {
      if (!this.validateForm()) {
        return;
      }
      
      if (!this.formData.agreeTerms) {
        this.errors.agreeTerms = 'You must agree to the terms and conditions';
        return;
      }
      
      this.loading = true;
      this.serverError = null;
      
      try {
        const userData = {
          username: this.formData.username,
          email: this.formData.email,
          password: this.formData.password
        };
        
        if (this.formData.receiveUpdates) {
          userData.receiveUpdates = true;
        }
        
        await this.register(userData);
        
        // Show success notification
        this.$notify({
          title: 'Welcome aboard!',
          text: 'Your account has been created successfully.',
          type: 'success'
        });
        
        // Redirect to login
        this.$router.push('/login');
        
      } catch (error) {
        if (error.response?.status === 409) {
          if (error.response.data?.includes('Username')) {
            this.errors.username = 'Username is already taken';
          } else if (error.response.data?.includes('Email')) {
            this.errors.email = 'Email is already registered';
          } else {
            this.serverError = error.response?.data?.message || 'Registration failed';
          }
        } else {
          this.serverError = error.response?.data?.message || 'An error occurred. Please try again.';
        }
      } finally {
        this.loading = false;
      }
    },
    
    socialRegister(provider) {
      // In a real app, this would redirect to OAuth provider
      this.$notify({
        title: 'Coming Soon',
        text: `${provider.charAt(0).toUpperCase() + provider.slice(1)} registration will be available soon!`,
        type: 'info'
      });
    }
  },
  watch: {
    'formData.username'(newUsername) {
      if (newUsername && !this.errors.username) {
        this.checkUsernameAvailability(newUsername);
      }
    }
  }
};
</script>

<style scoped>
.register-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  gap: 40px;
  align-items: center;
}

@media (max-width: 1024px) {
  .register-container {
    grid-template-columns: 1fr;
    padding: 40px 20px;
  }
}

.register-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
  max-width: 600px;
  margin: 0 auto;
  width: 100%;
}

.register-header {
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

.register-header h1 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 32px;
  font-weight: 600;
}

.register-header p {
  margin: 0;
  color: #666;
  font-size: 16px;
}

.register-body {
  margin-bottom: 30px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 25px;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }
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
.form-group input[type="email"],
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

.availability {
  font-size: 13px;
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.availability .success {
  color: #27ae60;
}

.availability .error {
  color: #e74c3c;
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

.password-strength {
  margin-top: 15px;
}

.strength-meter {
  height: 6px;
  background: #e1e5eb;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 5px;
}

.strength-bar {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s, background 0.3s;
}

.strength-bar.very-weak {
  background: #e74c3c;
}

.strength-bar.weak {
  background: #e67e22;
}

.strength-bar.fair {
  background: #f39c12;
}

.strength-bar.strong {
  background: #27ae60;
}

.strength-bar.very-strong {
  background: #2ecc71;
}

.strength-label {
  font-size: 12px;
  color: #666;
  text-align: right;
}

.password-requirements {
  margin-top: 15px;
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.password-requirements p {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #333;
  font-weight: 500;
}

.password-requirements ul {
  margin: 0;
  padding-left: 20px;
  list-style: none;
}

.password-requirements li {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.password-requirements li.met {
  color: #27ae60;
}

.password-requirements li i {
  font-size: 10px;
}

.password-requirements li.met i.fa-check {
  color: #27ae60;
}

.checkbox-label {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  font-size: 14px;
  color: #555;
  line-height: 1.4;
}

.checkbox-label input[type="checkbox"] {
  margin-top: 3px;
  cursor: pointer;
}

.checkbox-label a {
  color: #667eea;
  text-decoration: none;
}

.checkbox-label a:hover {
  text-decoration: underline;
}

.register-btn {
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

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.register-btn:disabled {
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

.social-register {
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

.login-link {
  text-align: center;
  color: #666;
  font-size: 15px;
}

.login-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}

.benefits {
  max-width: 400px;
  margin: 0 auto;
}

.benefits h2 {
  color: white;
  text-align: center;
  font-size: 28px;
  margin-bottom: 40px;
  font-weight: 600;
}

.benefits-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 25px;
}

.benefit {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  padding: 25px;
  color: white;
  text-align: center;
  transition: transform 0.3s;
}

.benefit:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.15);
}

.benefit-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.benefit-icon i {
  font-size: 24px;
  color: white;
}

.benefit h3 {
  margin: 0 0 10px 0;
  font-size: 20px;
  font-weight: 600;
}

.benefit p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .register-card {
    padding: 30px 20px;
  }
  
  .benefits {
    max-width: 100%;
  }
  
  .benefits-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  .social-register {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .benefits-grid {
    grid-template-columns: 1fr;
  }
}
</style>