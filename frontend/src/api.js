import { readStoredAuth, saveStoredAuth, sessionExpiredEvent } from './session.js'

async function request(path, options = {}) {
  const headers = { ...options.headers }
  const authToken = readStoredAuth()?.token
  if (authToken) headers.Authorization = `Bearer ${authToken}`
  if (!(options.body instanceof FormData) && !headers['Content-Type'] && options.body) {
    headers['Content-Type'] = 'application/json'
  }

  const response = await fetch(path, { ...options, headers })
  if (response.status === 204) return null
  const body = await response.json().catch(() => null)
  if (!response.ok) {
    if (response.status === 401 && authToken && readStoredAuth()?.token === authToken) {
      saveStoredAuth(null)
      window.dispatchEvent(new Event(sessionExpiredEvent))
    }
    const error = new Error(body?.message || `Request failed (${response.status})`)
    error.status = response.status
    error.fieldErrors = body?.fieldErrors || {}
    throw error
  }
  return body
}

export function query(params) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== '' && value !== null && value !== undefined) search.set(key, value)
  })
  return search.toString()
}

export const api = {
  login: (body) => request('/api/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  register: (body) => request('/api/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  me: () => request('/api/auth/me'),
  cities: (params) => request(`/api/cities?${query(params)}`),
  city: (id) => request(`/api/cities/${id}`),
  createCity: (body) => request('/api/cities', { method: 'POST', body: JSON.stringify(body) }),
  updateCity: (id, body) => request(`/api/cities/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteCity: (id) => request(`/api/cities/${id}`, { method: 'DELETE' }),
  coordinates: () => request('/api/references/coordinates'),
  createCoordinates: (body) => request('/api/references/coordinates', { method: 'POST', body: JSON.stringify(body) }),
  deleteCoordinates: (id) => request(`/api/references/coordinates/${id}`, { method: 'DELETE' }),
  humans: () => request('/api/references/humans'),
  createHuman: (body) => request('/api/references/humans', { method: 'POST', body: JSON.stringify(body) }),
  deleteHuman: (id) => request(`/api/references/humans/${id}`, { method: 'DELETE' }),
  operation: (path, params = {}) => request(`/api/operations/${path}?${query(params)}`),
  importCities: (file) => {
    const body = new FormData()
    body.append('file', file)
    return request('/api/imports', { method: 'POST', body })
  },
  imports: (params) => request(`/api/imports?${query(params)}`),
}
