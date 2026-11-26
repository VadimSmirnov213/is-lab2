import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import CityListPage from './pages/CityListPage.jsx'
import CityDetailsPage from './pages/CityDetailsPage.jsx'
import CreateCityPage from './pages/CreateCityPage.jsx'
import ReferencesPage from './pages/ReferencesPage.jsx'
import OperationsPage from './pages/OperationsPage.jsx'

export default function App() {
  return (
    <div className="app-shell">
      <header>
        <div>
          <span className="eyebrow">Information system</span>
          <h1>City registry</h1>
        </div>
        <nav aria-label="Main navigation">
          <NavLink to="/cities">Cities</NavLink>
          <NavLink to="/cities/new">Add city</NavLink>
          <NavLink to="/references">Related objects</NavLink>
          <NavLink to="/operations">Special operations</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Navigate to="/cities" replace />} />
          <Route path="/cities" element={<CityListPage />} />
          <Route path="/cities/new" element={<CreateCityPage />} />
          <Route path="/cities/:id" element={<CityDetailsPage />} />
          <Route path="/references" element={<ReferencesPage />} />
          <Route path="/operations" element={<OperationsPage />} />
          <Route path="*" element={<Navigate to="/cities" replace />} />
        </Routes>
      </main>
    </div>
  )
}
