import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/authStore'
import BookListView from '../views/BookListView.vue'
import BookDetailView from '../views/BookDetailView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import MyBorrowingsView from '../views/MyBorrowingsView.vue'
import AdminBooksView from '../views/admin/AdminBooksView.vue'
import AdminInventoriesView from '../views/admin/AdminInventoriesView.vue'
import AdminBorrowingsView from '../views/admin/AdminBorrowingsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/books' },
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    { path: '/books', component: BookListView },
    { path: '/books/:isbn', component: BookDetailView },
    { path: '/me/borrowings', component: MyBorrowingsView, meta: { requiresAuth: true } },
    { path: '/admin/books', component: AdminBooksView, meta: { requiresAuth: true, requiresAdmin: true } },
    { path: '/admin/inventories', component: AdminInventoriesView, meta: { requiresAuth: true, requiresAdmin: true } },
    { path: '/admin/borrowings', component: AdminBorrowingsView, meta: { requiresAuth: true, requiresAdmin: true } }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return '/login'
  }
  if (to.meta.requiresAdmin && !auth.isAdmin) {
    return '/books'
  }
})

export default router
