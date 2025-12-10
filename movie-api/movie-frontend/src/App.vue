<template>
  <div id="app">
    <!-- Navigation Header -->
    <header class="app-header" :class="{ 'scrolled': isScrolled }">
      <div class="container">
        <div class="header-content">
          <!-- Logo -->
          <router-link to="/" class="logo">
            <i class="fas fa-film"></i>
            <span>MovieRatings</span>
          </router-link>
          
          <!-- Navigation Menu -->
          <nav class="nav-menu">
            <router-link to="/" class="nav-link">
              <i class="fas fa-home"></i> Home
            </router-link>
            <router-link to="/movies" class="nav-link">
              <i class="fas fa-film"></i> Movies
            </router-link>
            <router-link v-if="isAuthenticated" to="/rate" class="nav-link">
              <i class="fas fa-star"></i> Rate
            </router-link>
            <router-link v-if="isAuthenticated" to="/dashboard" class="nav-link">
              <i class="fas fa-tachometer-alt"></i> Dashboard
            </router-link>
          </nav>
          
          <!-- User Actions -->
          <div class="user-actions">
            <div v-if="isAuthenticated" class="user-dropdown">
              <button class="user-btn" @click="toggleDropdown">
                <div class="user-avatar">
                  <i class="fas fa-user"></i>
                </div>
                <span class="user-name">{{ username }}</span>
                <i class="fas fa-chevron-down"></i>
              </button>
              
              <div v-if="showDropdown" class="dropdown-menu">
                <div class="dropdown-header">
                  <div class="dropdown-avatar">
                    <i class="fas fa-user"></i>
                  </div>
                  <div class="dropdown-user-info">
                    <div class="dropdown-username">{{ username }}</div>
                    <div class="dropdown-email">{{ user?.email }}</div>
                  </div>
                </div>
                
                <div class="dropdown-divider"></div>
                
                <router-link to="/dashboard" class="dropdown-item" @click="closeDropdown">
                  <i class="fas fa-tachometer-alt"></i> Dashboard
                </router-link>
                
                <router-link to="/profile" class="dropdown-item" @click="closeDropdown">
                  <i class="fas fa-user-edit"></i> Profile
                </router-link>
                
                <router-link to="/settings" class="dropdown-item" @click="closeDropdown">
                  <i class="fas fa-cog"></i> Settings
                </router-link>
                
                <div class="dropdown-divider"></div>
                
                <button @click="logout" class="dropdown-item logout">
                  <i class="fas fa-sign-out-alt"></i> Logout
                </button>
              </div>
            </div>
            
            <div v-else class="auth-buttons">
              <router-link to="/login" class="btn btn-outline">
                <i class="fas fa-sign-in-alt"></i> Login
              </router-link>
              <router-link to="/register" class="btn btn-primary">
                <i class="fas fa-user-plus"></i> Sign Up
              </router-link>
            </div>
          </div>
          
          <!-- Mobile Menu Toggle -->
          <button class="mobile-toggle" @click="toggleMobileMenu">
            <i class="fas fa-bars"></i>
          </button>
        </div>
        
        <!-- Mobile Menu -->
        <div v-if="showMobileMenu" class="mobile-menu">
          <router-link to="/" class="mobile-link" @click="closeMobileMenu">
            <i class="fas fa-home"></i> Home
          </router-link>
          <router-link to="/movies" class="mobile-link" @click="closeMobileMenu">
            <i class="fas fa-film"></i> Movies
          </router-link>
          <router-link v-if="isAuthenticated" to="/rate" class="mobile-link" @click="closeMobileMenu">
            <i class="fas fa-star"></i> Rate
          </router-link>
          <router-link v-if="isAuthenticated" to="/dashboard" class="mobile-link" @click="closeMobileMenu">
            <i class="fas fa-tachometer-alt"></i> Dashboard
          </router-link>
          
          <div v-if="isAuthenticated" class="mobile-user-section">
            <div class="mobile-user-info">
              <div class="mobile-user-avatar">
                <i class="fas fa-user"></i>
              </div>
              <div>
                <div class="mobile-username">{{ username }}</div>
                <div class="mobile-email">{{ user?.email }}</div>
              </div>
            </div>
            
            <div class="mobile-user-links">
              <router-link to="/profile" class="mobile-user-link" @click="closeMobileMenu">
                <i class="fas fa-user-edit"></i> Profile
              </router-link>
              <router-link to="/settings" class="mobile-user-link" @click="closeMobileMenu">
                <i class="fas fa-cog"></i> Settings
              </router-link>
              <button @click="logout" class="mobile-user-link logout">
                <i class="fas fa-sign-out-alt"></i> Logout
              </button>
            </div>
          </div>
          
          <div v-else class="mobile-auth-buttons">
            <router-link to="/login" class="btn btn-outline" @click="closeMobileMenu">
              <i class="fas fa-sign-in-alt"></i> Login
            </router-link>
            <router-link to="/register" class="btn btn-primary" @click="closeMobileMenu">
              <i class="fas fa-user-plus"></i> Sign Up
            </router-link>
          </div>
        </div>
      </div>
    </header>
    
    <!-- Main Content -->
    <main class="app-main">
      <router-view />
    </main>
    
    <!-- Footer -->
    <footer class="app-footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-section">
            <div class="footer-logo">
              <i class="fas fa-film"></i>
              <span>MovieRatings</span>
            </div>
            <p class="footer-description">
              Rate, review, and discover movies with our community of film enthusiasts.
            </p>
            <div class="social-links">
              <a href="#" class="social-link">
                <i class="fab fa-twitter"></i>
              </a>
              <a href="#" class="social-link">
                <i class="fab fa-facebook-f"></i>
              </a>
              <a href="#" class="social-link">
                <i class="fab fa-instagram"></i>
              </a>
              <a href="#" class="social-link">
                <i class="fab fa-github"></i>
              </a>
            </div>
          </div>
          
          <div class="footer-section">
            <h3>Explore</h3>
            <ul class="footer-links">
              <li><router-link to="/movies">Movies</router-link></li>
              <li><router-link to="/trending">Trending</router-link></li>
              <li><router-link to="/top-rated">Top Rated</router-link></li>
              <li><router-link to="/new-releases">New Releases</router-link></li>
            </ul>
          </div>
          
          <div class="footer-section">
            <h3>Community</h3>
            <ul class="footer-links">
              <li><router-link to="/community">Forums</router-link></li>
              <li><router-link to="/users">Top Reviewers</router-link></li>
              <li><router-link to="/badges">Badges</router-link></li>
              <li><router-link to="/events">Events</router-link></li>
            </ul>
          </div>
          
          <div class="footer-section">
            <h3>Support</h3>
            <ul class="footer-links">
              <li><router-link to="/help">Help Center</router-link></li>
              <li><router-link to="/faq">FAQ</router-link></li>
              <li><router-link to="/contact">Contact Us</router-link></li>
              <li><router-link to="/feedback">Feedback</router-link></li>
            </ul>
          </div>
        </div>
        
        <div class="footer-bottom">
          <div class="footer-copyright">
            &copy; {{ currentYear }} MovieRatings. All rights reserved.
          </div>
          <div class="footer-legal">
            <router-link to="/privacy">Privacy Policy</router-link>
            <router-link to="/terms">Terms of Service</router-link>
            <router-link to="/cookies">Cookie Policy</router-link>
          </div>
        </div>
      </div>
    </footer>
    
    <!-- Notifications -->
    <div class="notifications-container">
      <div 
        v-for="notification in notifications" 
        :key="notification.id"
        class="notification"
        :class="notification.type"
      >
        <div class="notification-icon">
          <i :class="getNotificationIcon(notification.type)"></i>
        </div>
        <div class="notification-content">
          <div class="notification-title">{{ notification.title }}</div>
          <div class="notification-message">{{ notification.message }}</div>
        </div>
        <button @click="removeNotification(notification.id)" class="notification-close">
          <i class="fas fa-times"></i>
        </button>
      </div>
    </div>
    
    <!-- Loading Overlay -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-content">
        <div class="loading-spinner"></div>
        <div class="loading-text">Loading...</div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions, mapGetters } from 'vuex';

export default {
  name: 'App',
  data() {
    return {
      isScrolled: false,
      showDropdown: false,
      showMobileMenu: false,
      currentYear: new Date().getFullYear()
    };
  },
  computed: {
    ...mapState({
      notifications: state => state.notifications,
      loading: state => state.loading,
      user: state => state.auth.user
    }),
    ...mapGetters('auth', ['isAuthenticated', 'username'])
  },
  created() {
    // Initialize auth
    this.$store.dispatch('auth/initialize');
    
    // Set up scroll listener
    window.addEventListener('scroll', this.handleScroll);
    
    // Close dropdown on click outside
    document.addEventListener('click', this.handleClickOutside);
  },
  beforeUnmount() {
    window.removeEventListener('scroll', this.handleScroll);
    document.removeEventListener('click', this.handleClickOutside);
  },
  methods: {
    ...mapActions(['removeNotification', 'addNotification']),
    ...mapActions('auth', ['logout']),
    
    handleScroll() {
      this.isScrolled = window.scrollY > 20;
    },
    
    handleClickOutside(event) {
      if (!event.target.closest('.user-dropdown')) {
        this.showDropdown = false;
      }
      if (!event.target.closest('.mobile-toggle') && !event.target.closest('.mobile-menu')) {
        this.showMobileMenu = false;
      }
    },
    
    toggleDropdown() {
      this.showDropdown = !this.showDropdown;
    },
    
    closeDropdown() {
      this.showDropdown = false;
    },
    
    toggleMobileMenu() {
      this.showMobileMenu = !this.showMobileMenu;
    },
    
    closeMobileMenu() {
      this.showMobileMenu = false;
    },
    
    getNotificationIcon(type) {
      const icons = {
        success: 'fas fa-check-circle',
        error: 'fas fa-exclamation-circle',
        warning: 'fas fa-exclamation-triangle',
        info: 'fas fa-info-circle'
      };
      return icons[type] || 'fas fa-info-circle';
    },
    
    async logout() {
      await this.$store.dispatch('auth/logout');
      this.closeDropdown();
      this.closeMobileMenu();
      if (this.$route.path !== '/') {
        this.$router.push('/');
      }
    }
  }
};
</script>

<style scoped>
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* Header Styles */
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  transition: all 0.3s;
}

.app-header.scrolled {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #667eea;
  font-size: 24px;
  font-weight: 700;
  text-decoration: none;
}

.logo i {
  font-size: 28px;
}

/* Navigation Menu */
.nav-menu {
  display: flex;
  gap: 30px;
  margin-left: 40px;
}

.nav-link {
  color: #666;
  text-decoration: none;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  position: relative;
  transition: color 0.3s;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: #667eea;
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: #667eea;
  border-radius: 3px 3px 0 0;
}

/* User Actions */
.user-actions {
  display: flex;
  align-items: center;
}

.user-dropdown {
  position: relative;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  background: none;
  border: none;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
}

.user-btn:hover {
  background: #f8f9fa;
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
}

.user-name {
  font-weight: 500;
  color: #333;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  min-width: 280px;
  overflow: hidden;
  z-index: 1001;
  animation: dropdownSlide 0.2s ease;
}

@keyframes dropdownSlide {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-header {
  padding: 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #e1e5eb;
}

.dropdown-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  margin-bottom: 15px;
}

.dropdown-user-info {
  text-align: left;
}

.dropdown-username {
  font-weight: 600;
  color: #333;
  font-size: 16px;
  margin-bottom: 5px;
}

.dropdown-email {
  color: #666;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-divider {
  height: 1px;
  background: #e1e5eb;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 20px;
  color: #333;
  text-decoration: none;
  transition: background 0.3s;
  border: none;
  background: none;
  width: 100%;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
}

.dropdown-item:hover {
  background: #f8f9fa;
}

.dropdown-item.logout {
  color: #e74c3c;
}

.dropdown-item.logout:hover {
  background: #fee;
}

.auth-buttons {
  display: flex;
  gap: 15px;
}

/* Mobile Menu Toggle */
.mobile-toggle {
  display: none;
  background: none;
  border: none;
  font-size: 24px;
  color: #333;
  cursor: pointer;
  padding: 8px;
}

/* Mobile Menu */
.mobile-menu {
  display: none;
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 20px;
  border-top: 1px solid #e1e5eb;
}

.mobile-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 0;
  color: #333;
  text-decoration: none;
  font-weight: 500;
  border-bottom: 1px solid #f0f0f0;
}

.mobile-link:last-child {
  border-bottom: none;
}

.mobile-link:hover {
  color: #667eea;
}

.mobile-user-section {
  margin: 20px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
}

.mobile-user-info {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.mobile-user-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
}

.mobile-username {
  font-weight: 600;
  color: #333;
  font-size: 16px;
  margin-bottom: 5px;
}

.mobile-email {
  color: #666;
  font-size: 14px;
}

.mobile-user-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.mobile-user-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 15px;
  color: #333;
  text-decoration: none;
  background: white;
  border-radius: 8px;
  border: none;
  width: 100%;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
}

.mobile-user-link:hover {
  background: #f0f0f0;
}

.mobile-user-link.logout {
  color: #e74c3c;
}

.mobile-auth-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 20px;
}

/* Main Content */
.app-main {
  flex: 1;
  margin-top: 70px;
  min-height: calc(100vh - 70px - 400px);
}

/* Footer */
.app-footer {
  background: #2c3e50;
  color: white;
  padding: 60px 0 30px;
  margin-top: auto;
}

.footer-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 40px;
  margin-bottom: 40px;
}

.footer-section h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  color: white;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
  color: white;
}

.footer-description {
  color: #bdc3c7;
  line-height: 1.6;
  margin-bottom: 20px;
}

.social-links {
  display: flex;
  gap: 15px;
}

.social-link {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-decoration: none;
  transition: all 0.3s;
}

.social-link:hover {
  background: #667eea;
  transform: translateY(-3px);
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-links li {
  margin-bottom: 12px;
}

.footer-links a {
  color: #bdc3c7;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
  text-decoration: underline;
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 30px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  flex-wrap: wrap;
  gap: 20px;
}

.footer-copyright {
  color: #95a5a6;
  font-size: 14px;
}

.footer-legal {
  display: flex;
  gap: 20px;
}

.footer-legal a {
  color: #bdc3c7;
  text-decoration: none;
  font-size: 14px;
}

.footer-legal a:hover {
  color: white;
  text-decoration: underline;
}

/* Notifications */
.notifications-container {
  position: fixed;
  top: 90px;
  right: 20px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 15px;
  max-width: 400px;
}

.notification {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  animation: notificationSlide 0.3s ease;
  border-left: 4px solid #667eea;
}

@keyframes notificationSlide {
  from {
    opacity: 0;
    transform: translateX(100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.notification.success {
  border-left-color: #27ae60;
}

.notification.error {
  border-left-color: #e74c3c;
}

.notification.warning {
  border-left-color: #f39c12;
}

.notification.info {
  border-left-color: #3498db;
}

.notification-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.notification.success .notification-icon {
  color: #27ae60;
}

.notification.error .notification-icon {
  color: #e74c3c;
}

.notification.warning .notification-icon {
  color: #f39c12;
}

.notification.info .notification-icon {
  color: #3498db;
}

.notification-content {
  flex-grow: 1;
}

.notification-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
  font-size: 16px;
}

.notification-message {
  color: #666;
  font-size: 14px;
  line-height: 1.4;
}

.notification-close {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  padding: 4px;
  font-size: 16px;
  transition: color 0.3s;
  flex-shrink: 0;
}

.notification-close:hover {
  color: #333;
}

/* Loading Overlay */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
}

.loading-content {
  background: white;
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.loading-spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  width: 50px;
  height: 50px;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

.loading-text {
  color: #333;
  font-weight: 500;
  font-size: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Button Styles */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 500;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  border: 2px solid transparent;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.btn-outline {
  background: transparent;
  color: #667eea;
  border-color: #667eea;
}

.btn-outline:hover {
  background: #667eea;
  color: white;
}

/* Responsive Styles */
@media (max-width: 1024px) {
  .nav-menu {
    margin-left: 20px;
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .nav-menu,
  .user-actions {
    display: none;
  }
  
  .mobile-toggle {
    display: block;
  }
  
  .mobile-menu {
    display: block;
  }
  
  .footer-content {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .footer-content {
    grid-template-columns: 1fr;
  }
  
  .footer-bottom {
    flex-direction: column;
    text-align: center;
  }
  
  .notifications-container {
    left: 20px;
    right: 20px;
    max-width: none;
  }
  
  .notification {
    flex-direction: column;
  }
  
  .notification-icon {
    align-self: flex-start;
  }
}
</style>