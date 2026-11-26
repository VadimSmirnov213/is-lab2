async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  })

  if (response.status === 204) return null
  const body = await response.json().catch(() => null)
  if (!response.ok) {
    const error = new Error(body?.message || `Request failed (${response.status})`)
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
}

