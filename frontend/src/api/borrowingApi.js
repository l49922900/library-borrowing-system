import { httpClient, unwrap } from './httpClient'

export async function borrowBook(inventoryId) {
  return unwrap(await httpClient.post('/api/borrowings', { inventoryId }))
}

export async function returnBook(recordId) {
  return unwrap(await httpClient.post(`/api/borrowings/${recordId}/return`))
}

export async function getMyBorrowings() {
  return unwrap(await httpClient.get('/api/me/borrowings'))
}
