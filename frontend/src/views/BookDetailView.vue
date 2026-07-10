<template>
  <section>
    <div class="page-title">
      <div>
        <h1>{{ book?.name || '書籍詳細資料' }}</h1>
        <div class="muted">{{ book?.isbn }}</div>
      </div>
      <RouterLink class="ghost-button" to="/books">返回清單</RouterLink>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="message" class="message">{{ message }}</p>

    <div class="split">
      <section class="panel section-body">
        <h2>書籍資料</h2>
        <p><strong>作者：</strong>{{ book?.author }}</p>
        <p><strong>可借閱館藏：</strong>{{ book?.availableInventoryCount }} / {{ book?.totalInventoryCount }}</p>
        <p class="muted">{{ book?.introduction || '無簡介' }}</p>
      </section>

      <section class="panel section-body">
        <h2>館藏狀態</h2>
        <table class="data-table">
          <thead>
            <tr>
              <th>館藏 ID</th>
              <th>狀態</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in inventories" :key="item.inventoryId">
              <td>{{ item.inventoryId }}</td>
              <td>
                <span class="status" :class="statusClass(item.status)">
                  {{ inventoryStatusText[item.status] || item.status }}
                </span>
              </td>
              <td>
                <button
                  class="primary-button"
                  type="button"
                  :disabled="item.status !== 'AVAILABLE' || !auth.isAuthenticated || loading"
                  @click="borrow(item.inventoryId)"
                >
                  借閱
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { getBook, getInventories } from '../api/bookApi'
import { borrowBook } from '../api/borrowingApi'
import { errorMessage } from '../api/httpClient'
import { useAuthStore } from '../stores/authStore'
import { inventoryStatusText, statusClass } from '../utils/statusText'

const route = useRoute()
const auth = useAuthStore()
const book = ref(null)
const inventories = ref([])
const loading = ref(false)
const error = ref('')
const message = ref('')

async function loadData() {
  error.value = ''
  try {
    const isbn = route.params.isbn
    book.value = await getBook(isbn)
    inventories.value = await getInventories(isbn)
  } catch (err) {
    error.value = errorMessage(err)
  }
}

async function borrow(inventoryId) {
  error.value = ''
  message.value = ''
  loading.value = true
  try {
    await borrowBook(inventoryId)
    message.value = '借閱成功'
    await loadData()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
