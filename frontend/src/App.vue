<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="brand" to="/books">線上圖書借閱系統</RouterLink>
      <nav class="nav-links">
        <RouterLink to="/books">書籍</RouterLink>
        <RouterLink v-if="auth.isAuthenticated" to="/me/borrowings">我的借閱</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin/books">書籍管理</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin/inventories">館藏管理</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin/borrowings">借閱紀錄</RouterLink>
      </nav>
      <div class="account-area">
        <span v-if="auth.user" class="user-name">{{ auth.user.userName }}</span>
        <button v-if="auth.isAuthenticated" class="ghost-button" type="button" @click="logout">登出</button>
        <RouterLink v-else class="primary-link" to="/login">登入</RouterLink>
      </div>
    </header>

    <main class="page">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useAuthStore } from './stores/authStore'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>
