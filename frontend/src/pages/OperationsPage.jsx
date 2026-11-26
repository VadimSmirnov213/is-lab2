import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import ErrorBanner from '../components/ErrorBanner.jsx'

const governments = ['DEMARCHY', 'PUPPET_STATE', 'MONARCHY', 'THALASSOCRACY', 'JUNTA']
const livingStandards = ['ULTRA_HIGH', 'HIGH', 'MEDIUM', 'VERY_LOW', 'ULTRA_LOW']
const displayName = (value) => value.replaceAll('_', ' ').toLowerCase().replace(/^./, (letter) => letter.toUpperCase())

export default function OperationsPage() {
  const [government, setGovernment] = useState(governments[0])
  const [standard, setStandard] = useState(livingStandards[0])
  const [result, setResult] = useState(null)
  const [error, setError] = useState(null)

  async function run(title, action) {
    setError(null)
    try { setResult({ title, value: await action() }) } catch (caught) { setError(caught); setResult(null) }
  }

  return (
    <section className="page narrow-page">
      <div className="page-heading"><div><span className="eyebrow">Business logic</span><h2>Special operations</h2></div></div>
      <p className="muted">Choose an operation to calculate a result using the cities currently stored in the system.</p>
      <ErrorBanner error={error} />
      <div className="operation-list">
        <article><div><h3>City with the first name alphabetically</h3><p>Finds the city whose name comes first in alphabetical order.</p></div><button onClick={() => run('First city alphabetically', () => api.operation('minimum-name'))}>Find</button></article>
        <article><div><h3>Count cities by government type</h3><p>Counts cities whose government type is listed below the selected type.</p></div><div className="operation-controls"><select aria-label="Government type" value={government} onChange={(event) => setGovernment(event.target.value)}>{governments.map((item) => <option key={item} value={item}>{displayName(item)}</option>)}</select><button onClick={() => run('Number of matching cities', () => api.operation('government-greater/count', { value: government }))}>Count</button></div></article>
        <article><div><h3>Find cities by standard of living</h3><p>Shows cities whose standard of living is listed below the selected level.</p></div><div className="operation-controls"><select aria-label="Standard of living" value={standard} onChange={(event) => setStandard(event.target.value)}>{livingStandards.map((item) => <option key={item} value={item}>{displayName(item)}</option>)}</select><button onClick={() => run('Cities matching the selected level', () => api.operation('standard-of-living-greater', { value: standard }))}>Find</button></div></article>
        <article><div><h3>Distance to the largest city</h3><p>Shows how far the city with the largest area is from the map starting point (X = 0, Y = 0).</p></div><button onClick={() => run('Distance to the city with the largest area', () => api.operation('distance/largest-area'))}>Calculate</button></article>
        <article><div><h3>Distance to the most populated city</h3><p>Shows how far the city with the largest population is from the map starting point (X = 0, Y = 0).</p></div><button onClick={() => run('Distance to the most populated city', () => api.operation('distance/maximum-population'))}>Calculate</button></article>
      </div>
      {result && <ResultCard result={result} />}
    </section>
  )
}

function ResultCard({ result }) {
  const value = result.value
  return (
    <section className="result-card">
      <span className="eyebrow">Result</span><h3>{result.title}</h3>
      {typeof value?.count === 'number' && <p className="large-result">{value.count}</p>}
      {typeof value?.distance === 'number' && <p className="large-result">{value.distance.toFixed(3)} <small>to <Link to={`/cities/${value.cityId}`}>{value.cityName}</Link></small></p>}
      {value?.id && !value.distance && <p><Link to={`/cities/${value.id}`}>#{value.id} — {value.name}</Link></p>}
      {Array.isArray(value) && (value.length ? <ul>{value.map((city) => <li key={city.id}><Link to={`/cities/${city.id}`}>#{city.id} — {city.name}</Link></li>)}</ul> : <p>No matching cities.</p>)}
    </section>
  )
}
