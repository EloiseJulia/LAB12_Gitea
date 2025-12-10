import { createRouter, createWebHistory } from 'vue-router'
import MovieList from '../components/MovieList.vue'
import MovieDetail from '../components/MovieDetail.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: MovieList },
    { path: '/movie/:id', component: MovieDetail, props: true }
  ]
})