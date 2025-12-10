import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';
import Notifications from '@kyvg/vue3-notification';

// Import global CSS
import './assets/global.css';

// Import fontawesome
import { library } from '@fortawesome/fontawesome-svg-core';
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome';
import {
  faHome,
  faFilm,
  faStar,
  faUser,
  faSearch,
  faCalendar,
  faTag,
  faClock,
  faComment,
  faHeart,
  faUsers,
  faTachometerAlt,
  faSignInAlt,
  faUserPlus,
  faSignOutAlt,
  faEdit,
  faTrash,
  faTimes,
  faBars,
  faChevronDown,
  faChevronLeft,
  faChevronRight,
  faArrowLeft,
  faArrowRight,
  faExchangeAlt,
  faPlus,
  faCheck,
  faExclamationTriangle,
  faExclamationCircle,
  faInfoCircle,
  faSpinner,
  faEye,
  faEyeSlash,
  faEnvelope,
  faLock,
  faCog,
  faDownload,
  faChartLine,
  faChartPie,
  faLightbulb,
  faTrophy,
  faCommentSlash,
  faUserEdit,
  faCheckCircle,
  faTimesCircle,
  faCircle,
  faFilm as faFilmSolid
} from '@fortawesome/free-solid-svg-icons';

import {
  faStar as faStarRegular,
  faFilm as faFilmRegular,
  faCircle as faCircleRegular
} from '@fortawesome/free-regular-svg-icons';

import {
  faTwitter,
  faFacebookF,
  faInstagram,
  faGithub,
  faGoogle
} from '@fortawesome/free-brands-svg-icons';

// Add icons to library
library.add(
  // Solid icons
  faHome,
  faFilm,
  faStar,
  faUser,
  faSearch,
  faCalendar,
  faTag,
  faClock,
  faComment,
  faHeart,
  faUsers,
  faTachometerAlt,
  faSignInAlt,
  faUserPlus,
  faSignOutAlt,
  faEdit,
  faTrash,
  faTimes,
  faBars,
  faChevronDown,
  faChevronLeft,
  faChevronRight,
  faArrowLeft,
  faArrowRight,
  faExchangeAlt,
  faPlus,
  faCheck,
  faExclamationTriangle,
  faExclamationCircle,
  faInfoCircle,
  faSpinner,
  faEye,
  faEyeSlash,
  faEnvelope,
  faLock,
  faCog,
  faDownload,
  faChartLine,
  faChartPie,
  faLightbulb,
  faTrophy,
  faCommentSlash,
  faUserEdit,
  faCheckCircle,
  faTimesCircle,
  faCircle,
  faFilmSolid,
  
  // Regular icons
  faStarRegular,
  faFilmRegular,
  faCircleRegular,
  
  // Brand icons
  faTwitter,
  faFacebookF,
  faInstagram,
  faGithub,
  faGoogle
);

// Create Vue app
const app = createApp(App);

// Global components
app.component('font-awesome-icon', FontAwesomeIcon);

// Global properties
app.config.globalProperties.$filters = {
  formatDate(value) {
    if (!value) return '';
    return new Date(value).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  },
  
  formatDateTime(value) {
    if (!value) return '';
    return new Date(value).toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  },
  
  truncate(text, length) {
    if (!text) return '';
    if (text.length <= length) return text;
    return text.substring(0, length) + '...';
  },
  
  capitalize(text) {
    if (!text) return '';
    return text.charAt(0).toUpperCase() + text.slice(1).toLowerCase();
  }
};

// Global error handler
app.config.errorHandler = (err, vm, info) => {
  console.error('Vue error:', err, info);
  store.dispatch('addNotification', {
    type: 'error',
    title: 'Application Error',
    message: 'An unexpected error occurred. Please try again.'
  });
};

// Global mixin for common functionality
app.mixin({
  methods: {
    $notify(notification) {
      store.dispatch('addNotification', notification);
    },
    
    $formatRating(rating) {
      if (!rating || rating === 0) return 'N/A';
      return rating.toFixed(1);
    },
    
    $getRatingClass(rating) {
      if (!rating || rating === 0) return 'no-rating';
      if (rating >= 4) return 'high-rating';
      if (rating >= 3) return 'medium-rating';
      return 'low-rating';
    }
  }
});

// Use plugins
app.use(store);
app.use(router);
app.use(Notifications);

// Mount app
app.mount('#app');

// Initialize auth
store.dispatch('auth/initialize');

// Handle token expiration
setInterval(() => {
  const token = localStorage.getItem('token');
  if (token) {
    // Check if token is expired (you would need to decode JWT in a real app)
    // For now, we'll just keep the token valid
  }
}, 5 * 60 * 1000); // Check every 5 minutes

// Export for potential debugging
window.app = app;