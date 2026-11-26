import { createContext, useContext, useEffect, useState } from 'react'
import { readStoredAuth, saveStoredAuth, sessionExpiredEvent } from './session.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(readStoredAuth)

  function saveAuth(value) {
    saveStoredAuth(value)
    setAuth(value)
  }

  useEffect(() => {
    function onSessionExpired() {
      setAuth(null)
    }
    window.addEventListener(sessionExpiredEvent, onSessionExpired)
    return () => window.removeEventListener(sessionExpiredEvent, onSessionExpired)
  }, [])

  const value = {
    username: auth?.username ?? null,
    role: auth?.role ?? null,
    isAdmin: auth?.role === 'ADMIN',
    isAuthenticated: Boolean(auth?.token),
    setAuth: saveAuth,
    logout: () => saveAuth(null),
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('AuthProvider is missing')
  return value
}
