<template>
  <section>
    <div class="page-title">
      <div>
        <h1>書籍清單</h1>
        <div class="muted">查詢書籍與目前可借閱館藏數</div>
      </div>
    </div>

    <div class="toolbar">
      <input v-model.trim="keyword" class="input" placeholder="書名、作者或 ISBN" @keyup.enter="loadBooks" />
      <button class="primary-button" type="button" @click="loadBooks">查詢</button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="panel">
      <table class="data-table">
        <thead>
          <tr>
            <th>ISBN</th>
            <th>書名</th>
            <th>作者</th>
            <th>館藏</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in books" :key="book.isbn">
            <td>{{ book.isbn }}</td>
            <td>{{ book.name }}</td>
            <td>{{ book.author }}</td>
            <td>{{ book.availableInventoryCount }} / {{ book.totalInventoryCount }}</td>
            <td>
              <RouterLink class="ghost-button" :to="`/books/${book.isbn}`">查看</RouterLink>
            </td>
          </tr>
          <tr v-if="books.length === 0 && !loading">
            <td colspan="5" class="muted">查無資料</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { getBooks } from '../api/bookApi'
import { errorMessage } from '../api/httpClient'

const books = ref([])
const keyword = ref('')
const loading = ref(false)
const error = ref('')

async function loadBooks() {
  error.value = ''
  loading.value = true
  try {
    books.value = await getBooks(keyword.value)
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

onMounted(loadBooks)
</script>
