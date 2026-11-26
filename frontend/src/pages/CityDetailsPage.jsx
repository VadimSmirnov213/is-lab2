import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api.js'
import { useCityEvents } from '../useCityEvents.js'
import CitySummary from '../components/CitySummary.jsx'
import EditCityDialog from '../components/EditCityDialog.jsx'
import ErrorBanner from '../components/ErrorBanner.jsx'

export default function CityDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const revision = useCityEvents()
  const [city, setCity] = useState(null)
  const [editing, setEditing] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    let active = true
    api.city(id).then((result) => {
      if (!active) return
      setCity(result)
      setError(null)
    }).catch((caught) => {
      if (active) setError(caught)
    })
    return () => { active = false }
  }, [id, revision])

  async function remove() {
    if (!window.confirm(`Delete ${city.name} and its linked objects?`)) return
    try {
      await api.deleteCity(city.id)
      navigate('/cities')
    } catch (caught) {
      setError(caught)
    }
  }

  if (error) return <section className="page"><ErrorBanner error={error} /><Link to="/cities">Back to cities</Link></section>
  if (!city) return <section className="page"><p>Loading…</p></section>

  return (
    <section className="page narrow-page">
      <div className="page-heading">
        <div><span className="eyebrow">Read operation</span><h2>{city.name}</h2></div>
        <div className="button-row">
          <button className="primary" onClick={() => setEditing(city)}>Modify</button>
          <button className="danger" onClick={remove}>Delete</button>
        </div>
      </div>
      <CitySummary city={city} />
      <p><Link to="/cities">← Back to all cities</Link></p>
      {editing && (
        <EditCityDialog
          city={editing}
          onClose={() => setEditing(null)}
          onSave={async (payload) => {
            const updated = await api.updateCity(editing.id, payload)
            setCity(updated)
            setEditing(null)
          }}
        />
      )}
    </section>
  )
}

