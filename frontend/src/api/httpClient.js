import axios from 'axios'
import { useAuthStore } from '../stores/authStore'

export const httpClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || ''
})

httpClient.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

httpClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const auth = useAuthStore()
      auth.logout()
    }
    return Promise.reject(error)
  }
)

export function unwrap(response) {
  return response.data.data
}

export function errorMessage(error) {
  return error.response?.data?.message || error.response?.data?.code || '操作失敗'
}
