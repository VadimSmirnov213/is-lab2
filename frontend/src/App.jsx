import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './auth.jsx'
import CityListPage from './pages/CityListPage.jsx'
import CityDetailsPage from './pages/CityDetailsPage.jsx'
import CreateCityPage from './pages/CreateCityPage.jsx'
import ReferencesPage from './pages/ReferencesPage.jsx'
import OperationsPage from './pages/OperationsPage.jsx'
import ImportPage from './pages/ImportPage.jsx'
import LoginPage from './pages/LoginPage.jsx'

function Protected({ children }) {
  const { isAuthenticated } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return children
}

function Shell() {
  const { isAuthenticated, username, role, logout } = useAuth()

  return (
    <div className="app-shell">
      <header>
        <div>
          <span className="eyebrow">Information system</span>
          <h1>City registry</h1>
        </div>
        <nav aria-label="Main navigation">
          {isAuthenticated ? (
            <>
              <NavLink to="/cities">Cities</NavLink>
              <NavLink to="/cities/new">Add city</NavLink>
              <NavLink to="/imports">Import</NavLink>
              <NavLink to="/references">Related objects</NavLink>
              <NavLink to="/operations">Special operations</NavLink>
              <span className="nav-user">{username} · {role}</span>
              <button type="button" onClick={logout}>Sign out</button>
            </>
          ) : (
            <NavLink to="/login">Sign in</NavLink>
          )}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/" element={<Navigate to="/cities" replace />} />
          <Route path="/cities" element={<Protected><CityListPage /></Protected>} />
          <Route path="/cities/new" element={<Protected><CreateCityPage /></Protected>} />
          <Route path="/cities/:id" element={<Protected><CityDetailsPage /></Protected>} />
          <Route path="/imports" element={<Protected><ImportPage /></Protected>} />
          <Route path="/references" element={<Protected><ReferencesPage /></Protected>} />
          <Route path="/operations" element={<Protected><OperationsPage /></Protected>} />
          <Route path="*" element={<Navigate to="/cities" replace />} />
        </Routes>
      </main>
    </div>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <Shell />
    </AuthProvider>
  )
}
