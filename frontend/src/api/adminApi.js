import { httpClient, unwrap } from './httpClient'

export async function createBook(payload) {
  return unwrap(await httpClient.post('/api/admin/books', payload))
}

export async function updateBook(isbn, payload) {
  return unwrap(await httpClient.put(`/api/admin/books/${isbn}`, payload))
}

export async function createInventory(payload) {
  return unwrap(await httpClient.post('/api/admin/inventories', payload))
}

export async function updateInventoryStatus(inventoryId, status) {
  return unwrap(await httpClient.put(`/api/admin/inventories/${inventoryId}/status`, { status }))
}

export async function getAdminBorrowings(params) {
  return unwrap(await httpClient.get('/api/admin/borrowings', { params }))
}
