<template>
  <section class="auth-layout">
    <form class="panel auth-panel" @submit.prevent="submit">
      <div class="page-title">
        <h1>註冊</h1>
        <RouterLink class="muted" to="/login">已有帳號</RouterLink>
      </div>

      <div class="form-grid single">
        <div class="field">
          <label for="userName">使用者名稱</label>
          <input id="userName" v-model.trim="form.userName" class="input" maxlength="100" />
        </div>
        <div class="field">
          <label for="phoneNumber">手機號碼</label>
          <input id="phoneNumber" v-model.trim="form.phoneNumber" class="input" maxlength="10" autocomplete="username" />
        </div>
        <div class="field">
          <label for="password">密碼</label>
          <input id="password" v-model="form.password" class="input" type="password" autocomplete="new-password" />
        </div>
      </div>

      <p v-if="error" class="error">{{ error }}</p>
      <button class="primary-button" type="submit" :disabled="loading">{{ loading ? '建立中' : '建立帳號' }}</button>
    </form>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { register } from '../api/authApi'
import { errorMessage } from '../api/httpClient'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({
  userName: '',
  phoneNumber: '',
  password: ''
})

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const result = await register(form)
    auth.setSession(result)
    router.push('/books')
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}
</script>
