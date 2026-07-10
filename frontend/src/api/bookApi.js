import { httpClient, unwrap } from './httpClient'

export async function getBooks(keyword = '') {
  return unwrap(await httpClient.get('/api/books', { params: { keyword } }))
}

export async function getBook(isbn) {
  return unwrap(await httpClient.get(`/api/books/${isbn}`))
}

export async function getInventories(isbn) {
  return unwrap(await httpClient.get(`/api/books/${isbn}/inventories`))
}
