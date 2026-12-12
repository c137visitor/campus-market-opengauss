import { createRouter, createWebHistory } from 'vue-router'
import { store } from '../store'

const routes = [
  { path: '/', component: () => import('../views/Home.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/goods/:id', component: () => import('../views/GoodsDetail.vue') },
  { path: '/publish', component: () => import('../views/Publish.vue'), meta: { requiresAuth: true } },
  { path: '/profile', component: () => import('../views/Profile.vue'), meta: { requiresAuth: true } },
  { path: '/admin', component: () => import('../views/Admin.vue'), meta: { requiresAuth: true, requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !store.token) {
    return '/login'
  }
  if (to.meta.requiresAdmin && store.user?.role !== 'admin') {
    return '/'
  }
  return true
})

export default router
