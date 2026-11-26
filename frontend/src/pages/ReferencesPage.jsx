import { useCallback, useEffect, useState } from 'react'
import { api } from '../api.js'
import ErrorBanner from '../components/ErrorBanner.jsx'

export default function ReferencesPage() {
  const [coordinates, setCoordinates] = useState([])
  const [humans, setHumans] = useState([])
  const [coordinateForm, setCoordinateForm] = useState({ x: '', y: '' })
  const [humanForm, setHumanForm] = useState({ name: '', age: '', height: '' })
  const [error, setError] = useState(null)

  const load = useCallback(async () => {
    try {
      const [coordinateItems, humanItems] = await Promise.all([api.coordinates(), api.humans()])
      setCoordinates(coordinateItems)
      setHumans(humanItems)
      setError(null)
    } catch (caught) { setError(caught) }
  }, [])

  useEffect(() => { load() }, [load])

  async function addCoordinates(event) {
    event.preventDefault()
    try {
      await api.createCoordinates({ x: Number(coordinateForm.x), y: Number(coordinateForm.y) })
      setCoordinateForm({ x: '', y: '' })
      await load()
    } catch (caught) { setError(caught) }
  }

  async function addHuman(event) {
    event.preventDefault()
    try {
      await api.createHuman({ name: humanForm.name, age: Number(humanForm.age), height: humanForm.height === '' ? null : Number(humanForm.height) })
      setHumanForm({ name: '', age: '', height: '' })
      await load()
    } catch (caught) { setError(caught) }
  }

  async function remove(action) {
    try { await action(); await load() } catch (caught) { setError(caught) }
  }

  return (
    <section className="page">
      <div className="page-heading"><div><span className="eyebrow">Reusable relationships</span><h2>Related objects</h2></div></div>
      <p className="muted">Create unlinked coordinates or people here, then select them while creating a city. A linked object is removed automatically with its city.</p>
      <ErrorBanner error={error} />
      <div className="reference-grid">
        <article className="panel">
          <h3>Coordinates</h3>
          <form className="compact-form" onSubmit={addCoordinates}>
            <label>X <input type="number" min="-891" required value={coordinateForm.x} onChange={(event) => setCoordinateForm({ ...coordinateForm, x: event.target.value })} /></label>
            <label>Y <input type="number" required value={coordinateForm.y} onChange={(event) => setCoordinateForm({ ...coordinateForm, y: event.target.value })} /></label>
            <button className="primary" type="submit">Create</button>
          </form>
          <table><thead><tr><th>ID</th><th>X</th><th>Y</th><th>Status</th><th /></tr></thead>
            <tbody>{coordinates.map((item) => <tr key={item.id}><td>{item.id}</td><td>{item.x}</td><td>{item.y}</td><td><span className={`status ${item.linked ? 'linked' : ''}`}>{item.linked ? 'Linked' : 'Available'}</span></td><td>{!item.linked && <button className="danger-text" onClick={() => remove(() => api.deleteCoordinates(item.id))}>Delete</button>}</td></tr>)}</tbody>
          </table>
        </article>
        <article className="panel">
          <h3>People</h3>
          <form className="compact-form" onSubmit={addHuman}>
            <label>Name <input required value={humanForm.name} onChange={(event) => setHumanForm({ ...humanForm, name: event.target.value })} /></label>
            <label>Age <input type="number" min="1" required value={humanForm.age} onChange={(event) => setHumanForm({ ...humanForm, age: event.target.value })} /></label>
            <label>Height <input type="number" min="0.01" step="0.01" value={humanForm.height} onChange={(event) => setHumanForm({ ...humanForm, height: event.target.value })} /></label>
            <button className="primary" type="submit">Create</button>
          </form>
          <table><thead><tr><th>ID</th><th>Name</th><th>Age</th><th>Height</th><th>Status</th><th /></tr></thead>
            <tbody>{humans.map((item) => <tr key={item.id}><td>{item.id}</td><td>{item.name}</td><td>{item.age}</td><td>{item.height ?? '—'}</td><td><span className={`status ${item.linked ? 'linked' : ''}`}>{item.linked ? 'Linked' : 'Available'}</span></td><td>{!item.linked && <button className="danger-text" onClick={() => remove(() => api.deleteHuman(item.id))}>Delete</button>}</td></tr>)}</tbody>
          </table>
        </article>
      </div>
    </section>
  )
}

