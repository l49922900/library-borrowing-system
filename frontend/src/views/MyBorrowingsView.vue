<template>
  <section>
    <div class="page-title">
      <div>
        <h1>我的借閱</h1>
        <div class="muted">目前借閱與歷史歸還紀錄</div>
      </div>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="message" class="message">{{ message }}</p>

    <div class="panel">
      <table class="data-table">
        <thead>
          <tr>
            <th>紀錄 ID</th>
            <th>書名</th>
            <th>館藏 ID</th>
            <th>借閱時間</th>
            <th>歸還時間</th>
            <th>狀態</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in records" :key="record.recordId">
            <td>{{ record.recordId }}</td>
            <td>{{ record.bookName }}</td>
            <td>{{ record.inventoryId }}</td>
            <td>{{ formatDate(record.borrowingTime) }}</td>
            <td>{{ formatDate(record.returnTime) || '-' }}</td>
            <td>
              <span class="status" :class="statusClass(record.status)">
                {{ borrowingStatusText[record.status] || record.status }}
              </span>
            </td>
            <td>
              <button
                class="primary-button"
                type="button"
                :disabled="record.status !== 'BORROWING' || loading"
                @click="returnRecord(record.recordId)"
              >
                還書
              </button>
            </td>
          </tr>
          <tr v-if="records.length === 0 && !loading">
            <td colspan="7" class="muted">尚無借閱紀錄</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMyBorrowings, returnBook } from '../api/borrowingApi'
import { errorMessage } from '../api/httpClient'
import { borrowingStatusText, statusClass } from '../utils/statusText'

const records = ref([])
const loading = ref(false)
const error = ref('')
const message = ref('')

async function loadRecords() {
  error.value = ''
  loading.value = true
  try {
    records.value = await getMyBorrowings()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

async function returnRecord(recordId) {
  error.value = ''
  message.value = ''
  loading.value = true
  try {
    await returnBook(recordId)
    message.value = '還書成功'
    await loadRecords()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString('zh-TW') : ''
}

onMounted(loadRecords)
</script>
