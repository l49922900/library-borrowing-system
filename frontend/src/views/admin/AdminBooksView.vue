<template>
  <section>
    <div class="page-title">
      <div>
        <h1>書籍管理</h1>
        <div class="muted">新增與查詢書籍資料</div>
      </div>
    </div>

    <div class="split">
      <form class="panel section-body" @submit.prevent="submit">
        <h2>{{ editing ? '修改書籍' : '新增書籍' }}</h2>
        <div class="form-grid">
          <div class="field">
            <label>ISBN</label>
            <input v-model.trim="form.isbn" class="input" :disabled="editing" maxlength="20" />
          </div>
          <div class="field">
            <label>作者</label>
            <input v-model.trim="form.author" class="input" maxlength="100" />
          </div>
          <div class="field full">
            <label>書名</label>
            <input v-model.trim="form.name" class="input" maxlength="200" />
          </div>
          <div class="field full">
            <label>簡介</label>
            <textarea v-model.trim="form.introduction" class="textarea" maxlength="2000"></textarea>
          </div>
        </div>
        <p v-if="error" class="error">{{ error }}</p>
        <p v-if="message" class="message">{{ message }}</p>
        <button class="primary-button" type="submit" :disabled="loading">{{ editing ? '儲存' : '新增' }}</button>
        <button v-if="editing" class="ghost-button" type="button" @click="resetForm">取消</button>
      </form>

      <section class="panel section-body">
        <div class="toolbar">
          <input v-model.trim="keyword" class="input" placeholder="查詢書籍" @keyup.enter="loadBooks" />
          <button class="ghost-button" type="button" @click="loadBooks">查詢</button>
        </div>
        <table class="data-table">
          <thead>
            <tr>
              <th>ISBN</th>
              <th>書名</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="book in books" :key="book.isbn">
              <td>{{ book.isbn }}</td>
              <td>{{ book.name }}</td>
              <td><button class="ghost-button" type="button" @click="edit(book)">編輯</button></td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getBooks } from '../../api/bookApi'
import { createBook, updateBook } from '../../api/adminApi'
import { errorMessage } from '../../api/httpClient'

const books = ref([])
const keyword = ref('')
const editing = ref(false)
const loading = ref(false)
const error = ref('')
const message = ref('')
const form = reactive({
  isbn: '',
  name: '',
  author: '',
  introduction: ''
})

async function loadBooks() {
  books.value = await getBooks(keyword.value)
}

function edit(book) {
  editing.value = true
  Object.assign(form, book)
}

function resetForm() {
  editing.value = false
  Object.assign(form, { isbn: '', name: '', author: '', introduction: '' })
}

async function submit() {
  error.value = ''
  message.value = ''
  loading.value = true
  try {
    if (editing.value) {
      await updateBook(form.isbn, form)
      message.value = '書籍已更新'
    } else {
      await createBook(form)
      message.value = '書籍已新增'
    }
    resetForm()
    await loadBooks()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

onMounted(loadBooks)
</script>
