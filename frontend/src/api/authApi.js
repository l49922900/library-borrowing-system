import { httpClient, unwrap } from './httpClient'

export async function register(payload) {
  return unwrap(await httpClient.post('/api/auth/register', payload))
}

export async function login(payload) {
  return unwrap(await httpClient.post('/api/auth/login', payload))
}

export async function me() {
  return unwrap(await httpClient.get('/api/auth/me'))
}
