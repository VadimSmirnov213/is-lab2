const storageKey = 'city-system-auth'
export const sessionExpiredEvent = 'city-system-session-expired'

export function readStoredAuth() {
  try {
    return JSON.parse(localStorage.getItem(storageKey))
  } catch {
    return null
  }
}

export function saveStoredAuth(value) {
  if (value) localStorage.setItem(storageKey, JSON.stringify(value))
  else localStorage.removeItem(storageKey)
}
