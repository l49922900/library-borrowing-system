<template>
  <section class="auth-layout">
    <form class="panel auth-panel" @submit.prevent="submit">
      <div class="page-title">
        <h1>登入</h1>
        <RouterLink class="muted" to="/register">建立帳號</RouterLink>
      </div>

      <div class="form-grid single">
        <div class="field">
          <label for="phoneNumber">手機號碼</label>
          <input id="phoneNumber" v-model.trim="form.phoneNumber" class="input" autocomplete="username" maxlength="10" />
        </div>
        <div class="field">
          <label for="password">密碼</label>
          <input id="password" v-model="form.password" class="input" type="password" autocomplete="current-password" />
        </div>
      </div>

      <p v-if="error" class="error">{{ error }}</p>
      <button class="primary-button" type="submit" :disabled="loading">{{ loading ? '登入中' : '登入' }}</button>
    </form>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { login } from '../api/authApi'
import { errorMessage } from '../api/httpClient'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({
  phoneNumber: '',
  password: ''
})

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const result = await login(form)
    auth.setSession(result)
    router.push('/books')
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}
</script>
