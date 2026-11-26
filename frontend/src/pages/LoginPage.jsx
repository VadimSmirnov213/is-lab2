import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { useAuth } from '../auth.jsx'
import ErrorBanner from '../components/ErrorBanner.jsx'

export default function LoginPage() {
  const { isAuthenticated, setAuth } = useAuth()
  const navigate = useNavigate()
  const [mode, setMode] = useState('login')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  if (isAuthenticated) return <Navigate to="/cities" replace />

  async function submit(event) {
    event.preventDefault()
    setSaving(true)
    setError(null)
    try {
      const response = mode === 'login'
        ? await api.login({ username, password })
        : await api.register({ username, password })
      setAuth(response)
      navigate('/cities')
    } catch (caught) {
      setError(caught)
      setSaving(false)
    }
  }

  return (
    <section className="page narrow-page">
      <div className="page-heading">
        <div>
          <span className="eyebrow">Access</span>
          <h2>{mode === 'login' ? 'Sign in' : 'Register'}</h2>
        </div>
      </div>
      <form className="panel auth-form" onSubmit={submit}>
        <ErrorBanner error={error} />
        <label>Username <input value={username} onChange={(event) => setUsername(event.target.value)} required minLength={3} /></label>
        <label>Password <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} required minLength={3} /></label>
        <div className="form-actions">
          <button className="primary" type="submit" disabled={saving}>{saving ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
          <button type="button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(null) }}>
            {mode === 'login' ? 'Need an account?' : 'Already registered?'}
          </button>
        </div>
      </form>
    </section>
  )
}
