<template>
  <section>
    <div class="page-title">
      <div>
        <h1>借閱紀錄</h1>
        <div class="muted">依使用者、ISBN、館藏或狀態篩選</div>
      </div>
    </div>

    <div class="toolbar">
      <input v-model.trim="filters.phoneNumber" class="input" placeholder="手機號碼" maxlength="10" />
      <input v-model.trim="filters.isbn" class="input" placeholder="ISBN" maxlength="20" />
      <input v-model.number="filters.inventoryId" class="input" placeholder="館藏 ID" type="number" min="1" />
      <select v-model="filters.status" class="select">
        <option value="">全部狀態</option>
        <option value="BORROWING">借閱中</option>
        <option value="RETURNED">已歸還</option>
      </select>
      <button class="primary-button" type="button" @click="loadRecords">查詢</button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="panel">
      <table class="data-table">
        <thead>
          <tr>
            <th>紀錄 ID</th>
            <th>使用者</th>
            <th>書籍</th>
            <th>館藏 ID</th>
            <th>借閱時間</th>
            <th>歸還時間</th>
            <th>狀態</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in records" :key="record.recordId">
            <td>{{ record.recordId }}</td>
            <td>{{ record.userName }}<br /><span class="muted">{{ record.phoneNumber }}</span></td>
            <td>{{ record.bookName }}<br /><span class="muted">{{ record.isbn }}</span></td>
            <td>{{ record.inventoryId }}</td>
            <td>{{ formatDate(record.borrowingTime) }}</td>
            <td>{{ formatDate(record.returnTime) || '-' }}</td>
            <td>
              <span class="status" :class="statusClass(record.status)">
                {{ borrowingStatusText[record.status] || record.status }}
              </span>
            </td>
          </tr>
          <tr v-if="records.length === 0 && !loading">
            <td colspan="7" class="muted">查無資料</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getAdminBorrowings } from '../../api/adminApi'
import { errorMessage } from '../../api/httpClient'
import { borrowingStatusText, statusClass } from '../../utils/statusText'

const records = ref([])
const loading = ref(false)
const error = ref('')
const filters = reactive({
  phoneNumber: '',
  isbn: '',
  inventoryId: null,
  status: ''
})

async function loadRecords() {
  error.value = ''
  loading.value = true
  try {
    records.value = await getAdminBorrowings({
      phoneNumber: filters.phoneNumber || undefined,
      isbn: filters.isbn || undefined,
      inventoryId: filters.inventoryId || undefined,
      status: filters.status || undefined
    })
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
