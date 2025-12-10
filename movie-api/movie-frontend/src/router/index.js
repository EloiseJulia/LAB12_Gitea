import { createRouter, createWebHistory } from 'vue-router';
import store from '../store';

// Lazy load components for better performance
const Home = () => import('../views/Home.vue');
const Dashboard = () => import('../views/Dashboard.vue');
const Login = () => import('../components/Login.vue');
const Register = () => import('../components/Register.vue');
const MovieList = () => import('../components/MovieList.vue');
const MovieDetail = () => import('../components/MovieDetail.vue');
const AddRating = () => import('../components/AddRating.vue');

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: {
      title: 'Movie Ratings - Home'
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: {
      requiresAuth: true,
      title: 'Dashboard - My Movie Ratings'
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: {
      requiresGuest: true,
      title: 'Login - Movie Ratings'
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: {
      requiresGuest: true,
      title: 'Register - Movie Ratings'
    }
  },
  {
    path: '/movies',
    name: 'Movies',
    component: MovieList,
    meta: {
      title: 'Movie Catalog'
    }
  },
  {
    path: '/movie/:id',
    name: 'MovieDetail',
    component: MovieDetail,
    props: true,
    meta: {
      title: 'Movie Details'
    }
  },
  {
    path: '/rate',
    name: 'RateMovie',
    component: AddRating,
    meta: {
      requiresAuth: true,
      title: 'Rate a Movie'
    }
  },
  {
    path: '/rate/:movieId',
    name: 'RateSpecificMovie',
    component: AddRating,
    props: true,
    meta: {
      requiresAuth: true,
      title: 'Rate Movie'
    }
  },
  // Redirects for old routes
  {
    path: '/movies/:id',
    redirect: to => `/movie/${to.params.id}`
  },
  // 404 page
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: {
      title: 'Page Not Found'
    }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    } else {
      return { top: 0 };
    }
  }
});

// Global navigation guard
router.beforeEach((to, from, next) => {
  // Update document title
  document.title = to.meta.title || 'Movie Ratings';
  
  // Check if route requires authentication
  if (to.meta.requiresAuth && !store.getters['auth/isAuthenticated']) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    });
    return;
  }
  
  // Check if route requires guest (non-authenticated)
  if (to.meta.requiresGuest && store.getters['auth/isAuthenticated']) {
    next('/dashboard');
    return;
  }
  
  next();
});

// Route change error handler
router.onError((error) => {
  console.error('Router error:', error);
});

export default router;