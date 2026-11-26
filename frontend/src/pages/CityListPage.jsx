import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { useCityEvents } from '../useCityEvents.js'
import EditCityDialog from '../components/EditCityDialog.jsx'
import ErrorBanner from '../components/ErrorBanner.jsx'

const climates = ['TROPICAL_SAVANNA', 'HUMIDSUBTROPICAL', 'HUMIDCONTINENTAL', 'OCEANIC', 'STEPPE']
const governments = ['DEMARCHY', 'PUPPET_STATE', 'MONARCHY', 'THALASSOCRACY', 'JUNTA']
const livingStandards = ['ULTRA_HIGH', 'HIGH', 'MEDIUM', 'VERY_LOW', 'ULTRA_LOW']

function text(value) {
  return value ?? '—'
}

export default function CityListPage() {
  const revision = useCityEvents()
  const [result, setResult] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 10 })
  const [params, setParams] = useState({ page: 0, size: 10, sort: 'id', direction: 'ASC' })
  const [draftFilters, setDraftFilters] = useState({ name: '', climate: '', government: '', standardOfLiving: '', governorName: '' })
  const [filters, setFilters] = useState(draftFilters)
  const [editing, setEditing] = useState(null)
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(true)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      setResult(await api.cities({ ...params, ...filters }))
      setError(null)
    } catch (caught) {
      setError(caught)
    } finally {
      setLoading(false)
    }
  }, [params, filters])

  useEffect(() => { load() }, [load, revision])

  function sortBy(field) {
    setParams((current) => ({
      ...current,
      page: 0,
      sort: field,
      direction: current.sort === field && current.direction === 'ASC' ? 'DESC' : 'ASC',
    }))
  }

  function sortMark(field) {
    return params.sort === field ? (params.direction === 'ASC' ? ' ↑' : ' ↓') : ''
  }

  async function remove(city) {
    if (!window.confirm(`Delete ${city.name} and its linked objects?`)) return
    try {
      await api.deleteCity(city.id)
      await load()
    } catch (caught) {
      setError(caught)
    }
  }

  return (
    <section className="page wide-page">
      <div className="page-heading">
        <div><span className="eyebrow">All objects</span><h2>Cities</h2></div>
        <Link className="button primary" to="/cities/new">Add city</Link>
      </div>

      <form className="filter-panel" onSubmit={(event) => { event.preventDefault(); setFilters(draftFilters); setParams((value) => ({ ...value, page: 0 })) }}>
        <label>Exact name <input value={draftFilters.name} onChange={(event) => setDraftFilters({ ...draftFilters, name: event.target.value })} /></label>
        <label>Climate <select value={draftFilters.climate} onChange={(event) => setDraftFilters({ ...draftFilters, climate: event.target.value })}><option value="">Any</option>{climates.map((item) => <option key={item}>{item}</option>)}</select></label>
        <label>Government <select value={draftFilters.government} onChange={(event) => setDraftFilters({ ...draftFilters, government: event.target.value })}><option value="">Any</option>{governments.map((item) => <option key={item}>{item}</option>)}</select></label>
        <label>Standard <select value={draftFilters.standardOfLiving} onChange={(event) => setDraftFilters({ ...draftFilters, standardOfLiving: event.target.value })}><option value="">Any</option>{livingStandards.map((item) => <option key={item}>{item}</option>)}</select></label>
        <label>Exact governor <input value={draftFilters.governorName} onChange={(event) => setDraftFilters({ ...draftFilters, governorName: event.target.value })} /></label>
        <div className="filter-actions">
          <button className="primary" type="submit">Apply</button>
          <button type="button" onClick={() => { const empty = { name: '', climate: '', government: '', standardOfLiving: '', governorName: '' }; setDraftFilters(empty); setFilters(empty); setParams((value) => ({ ...value, page: 0 })) }}>Clear</button>
        </div>
      </form>

      <ErrorBanner error={error} />
      <div className="table-wrap">
        <table>
          <thead><tr>
            <th><button onClick={() => sortBy('id')}>ID{sortMark('id')}</button></th>
            <th><button onClick={() => sortBy('name')}>Name{sortMark('name')}</button></th>
            <th>Coordinates</th>
            <th><button onClick={() => sortBy('creationDate')}>Created{sortMark('creationDate')}</button></th>
            <th><button onClick={() => sortBy('area')}>Area{sortMark('area')}</button></th>
            <th><button onClick={() => sortBy('population')}>Population{sortMark('population')}</button></th>
            <th><button onClick={() => sortBy('establishmentDate')}>Established{sortMark('establishmentDate')}</button></th>
            <th><button onClick={() => sortBy('capital')}>Capital{sortMark('capital')}</button></th>
            <th><button onClick={() => sortBy('metersAboveSeaLevel')}>Elevation{sortMark('metersAboveSeaLevel')}</button></th>
            <th><button onClick={() => sortBy('climate')}>Climate{sortMark('climate')}</button></th>
            <th><button onClick={() => sortBy('government')}>Government{sortMark('government')}</button></th>
            <th><button onClick={() => sortBy('standardOfLiving')}>Standard{sortMark('standardOfLiving')}</button></th>
            <th>Governor</th><th>Actions</th>
          </tr></thead>
          <tbody>
            {!loading && result.content.length === 0 && <tr><td colSpan="14" className="empty-cell">No cities match the current filters.</td></tr>}
            {result.content.map((city) => (
              <tr key={city.id}>
                <td>{city.id}</td><td><Link to={`/cities/${city.id}`}>{city.name}</Link></td>
                <td>({city.coordinates.x}, {city.coordinates.y})</td><td>{new Date(city.creationDate).toLocaleString()}</td>
                <td>{city.area}</td><td>{city.population}</td><td>{text(city.establishmentDate)}</td>
                <td>{city.capital ? 'Yes' : 'No'}</td><td>{text(city.metersAboveSeaLevel)}</td>
                <td>{text(city.climate)}</td><td>{text(city.government)}</td><td>{text(city.standardOfLiving)}</td>
                <td>{city.governor?.name ?? '—'}</td>
                <td><div className="row-actions"><button onClick={() => setEditing(city)}>Modify</button><button className="danger-text" onClick={() => remove(city)}>Delete</button></div></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="pagination">
        <span>{result.totalElements} object{result.totalElements === 1 ? '' : 's'}</span>
        <div>
          <button disabled={result.page <= 0} onClick={() => setParams({ ...params, page: params.page - 1 })}>Previous</button>
          <span>Page {result.totalPages === 0 ? 0 : result.page + 1} of {result.totalPages}</span>
          <button disabled={result.page + 1 >= result.totalPages} onClick={() => setParams({ ...params, page: params.page + 1 })}>Next</button>
        </div>
        <label>Rows <select value={params.size} onChange={(event) => setParams({ ...params, page: 0, size: Number(event.target.value) })}><option>5</option><option>10</option><option>20</option></select></label>
      </div>

      {editing && <EditCityDialog city={editing} onClose={() => setEditing(null)} onSave={async (payload) => { await api.updateCity(editing.id, payload); setEditing(null); await load() }} />}
    </section>
  )
}
