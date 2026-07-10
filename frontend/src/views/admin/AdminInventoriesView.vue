<template>
  <section>
    <div class="page-title">
      <div>
        <h1>館藏管理</h1>
        <div class="muted">新增館藏與調整館藏狀態</div>
      </div>
    </div>

    <div class="split">
      <form class="panel section-body" @submit.prevent="create">
        <h2>新增館藏</h2>
        <div class="form-grid single">
          <div class="field">
            <label>ISBN</label>
            <input v-model.trim="createForm.isbn" class="input" maxlength="20" />
          </div>
          <div class="field">
            <label>狀態</label>
            <select v-model="createForm.status" class="select">
              <option v-for="item in statuses" :key="item" :value="item">{{ inventoryStatusText[item] }}</option>
            </select>
          </div>
        </div>
        <button class="primary-button" type="submit" :disabled="loading">新增館藏</button>
      </form>

      <form class="panel section-body" @submit.prevent="updateStatus">
        <h2>修改狀態</h2>
        <div class="form-grid single">
          <div class="field">
            <label>館藏 ID</label>
            <input v-model.number="statusForm.inventoryId" class="input" type="number" min="1" />
          </div>
          <div class="field">
            <label>狀態</label>
            <select v-model="statusForm.status" class="select">
              <option v-for="item in statuses" :key="item" :value="item">{{ inventoryStatusText[item] }}</option>
            </select>
          </div>
        </div>
        <button class="primary-button" type="submit" :disabled="loading">更新狀態</button>
      </form>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="message" class="message">{{ message }}</p>

    <section class="panel section-body">
      <div class="toolbar">
        <input v-model.trim="isbn" class="input" placeholder="輸入 ISBN 查詢館藏" @keyup.enter="loadInventories" />
        <button class="ghost-button" type="button" @click="loadInventories">查詢</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th>館藏 ID</th>
            <th>ISBN</th>
            <th>入庫時間</th>
            <th>狀態</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in inventories" :key="item.inventoryId">
            <td>{{ item.inventoryId }}</td>
            <td>{{ item.isbn }}</td>
            <td>{{ formatDate(item.storeTime) }}</td>
            <td>
              <span class="status" :class="statusClass(item.status)">
                {{ inventoryStatusText[item.status] || item.status }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { getInventories } from '../../api/bookApi'
import { createInventory, updateInventoryStatus } from '../../api/adminApi'
import { errorMessage } from '../../api/httpClient'
import { inventoryStatusText, statusClass } from '../../utils/statusText'

const statuses = ['AVAILABLE', 'PROCESSING', 'LOST', 'DAMAGED', 'DISCARDED']
const loading = ref(false)
const error = ref('')
const message = ref('')
const isbn = ref('')
const inventories = ref([])
const createForm = reactive({ isbn: '', status: 'AVAILABLE' })
const statusForm = reactive({ inventoryId: null, status: 'AVAILABLE' })

async function create() {
  error.value = ''
  message.value = ''
  loading.value = true
  try {
    await createInventory(createForm)
    message.value = '館藏已新增'
    isbn.value = createForm.isbn
    await loadInventories()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

async function updateStatus() {
  error.value = ''
  message.value = ''
  loading.value = true
  try {
    await updateInventoryStatus(statusForm.inventoryId, statusForm.status)
    message.value = '館藏狀態已更新'
    if (isbn.value) await loadInventories()
  } catch (err) {
    error.value = errorMessage(err)
  } finally {
    loading.value = false
  }
}

async function loadInventories() {
  if (!isbn.value) return
  inventories.value = await getInventories(isbn.value)
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString('zh-TW') : ''
}
</script>
