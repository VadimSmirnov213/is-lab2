import { useEffect, useState } from 'react'
import { api } from '../api.js'
import ErrorBanner from './ErrorBanner.jsx'

const climates = ['TROPICAL_SAVANNA', 'HUMIDSUBTROPICAL', 'HUMIDCONTINENTAL', 'OCEANIC', 'STEPPE']
const governments = ['DEMARCHY', 'PUPPET_STATE', 'MONARCHY', 'THALASSOCRACY', 'JUNTA']
const livingStandards = ['ULTRA_HIGH', 'HIGH', 'MEDIUM', 'VERY_LOW', 'ULTRA_LOW']

function blankToNull(value) {
  return value === '' ? null : value
}

export default function CityForm({ initial, submitLabel, onSubmit, onCancel }) {
  const [form, setForm] = useState(() => ({
    name: initial?.name ?? '',
    area: initial?.area ?? '',
    population: initial?.population ?? '',
    establishmentDate: initial?.establishmentDate ?? '',
    capital: initial?.capital ?? false,
    metersAboveSeaLevel: initial?.metersAboveSeaLevel ?? '',
    climate: initial?.climate ?? '',
    government: initial?.government ?? '',
    standardOfLiving: initial?.standardOfLiving ?? '',
    coordinateX: initial?.coordinates?.x ?? '',
    coordinateY: initial?.coordinates?.y ?? '',
    coordinateId: initial?.coordinates?.id ?? '',
    governorName: initial?.governor?.name ?? '',
    governorAge: initial?.governor?.age ?? '',
    governorHeight: initial?.governor?.height ?? '',
    governorId: initial?.governor?.id ?? '',
  }))
  const [coordinateMode, setCoordinateMode] = useState(initial?.coordinates ? 'existing' : 'new')
  const [governorMode, setGovernorMode] = useState(initial?.governor ? 'existing' : 'none')
  const [coordinates, setCoordinates] = useState([])
  const [humans, setHumans] = useState([])
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    Promise.all([api.coordinates(), api.humans()])
      .then(([coordinateItems, humanItems]) => {
        setCoordinates(coordinateItems.filter((item) => !item.linked || item.id === initial?.coordinates?.id))
        setHumans(humanItems.filter((item) => !item.linked || item.id === initial?.governor?.id))
      })
      .catch(setError)
  }, [initial])

  function update(event) {
    const { name, value, type, checked } = event.target
    setForm((current) => ({ ...current, [name]: type === 'checkbox' ? checked : value }))
  }

  async function submit(event) {
    event.preventDefault()
    setError(null)
    setSaving(true)
    const payload = {
      version: initial?.version,
      name: form.name,
      area: Number(form.area),
      population: Number(form.population),
      establishmentDate: blankToNull(form.establishmentDate),
      capital: form.capital,
      metersAboveSeaLevel: form.metersAboveSeaLevel === '' ? null : Number(form.metersAboveSeaLevel),
      climate: blankToNull(form.climate),
      government: blankToNull(form.government),
      standardOfLiving: blankToNull(form.standardOfLiving),
      coordinateId: coordinateMode === 'existing' ? Number(form.coordinateId) : null,
      coordinates: coordinateMode === 'new'
        ? { x: Number(form.coordinateX), y: Number(form.coordinateY) }
        : null,
      governorId: governorMode === 'existing' ? Number(form.governorId) : null,
      governor: governorMode === 'new'
        ? {
            name: form.governorName,
            age: Number(form.governorAge),
            height: form.governorHeight === '' ? null : Number(form.governorHeight),
          }
        : null,
    }

    try {
      await onSubmit(payload)
    } catch (caught) {
      setError(caught)
      setSaving(false)
    }
  }

  return (
    <form className="city-form" onSubmit={submit}>
      <ErrorBanner error={error} />
      <fieldset>
        <legend>City</legend>
        <label>Name <input name="name" value={form.name} onChange={update} required /></label>
        <label>Area <input name="area" type="number" min="1" value={form.area} onChange={update} required /></label>
        <label>Population <input name="population" type="number" min="1" value={form.population} onChange={update} required /></label>
        <label>Establishment date <input name="establishmentDate" type="date" value={form.establishmentDate} onChange={update} /></label>
        <label>Meters above sea level <input name="metersAboveSeaLevel" type="number" value={form.metersAboveSeaLevel} onChange={update} /></label>
        <label>Climate
          <select name="climate" value={form.climate} onChange={update}>
            <option value="">Not specified</option>
            {climates.map((value) => <option key={value}>{value}</option>)}
          </select>
        </label>
        <label>Government
          <select name="government" value={form.government} onChange={update}>
            <option value="">Not specified</option>
            {governments.map((value) => <option key={value}>{value}</option>)}
          </select>
        </label>
        <label>Standard of living
          <select name="standardOfLiving" value={form.standardOfLiving} onChange={update}>
            <option value="">Not specified</option>
            {livingStandards.map((value) => <option key={value}>{value}</option>)}
          </select>
        </label>
        <label className="checkbox-label">
          <input name="capital" type="checkbox" checked={form.capital} onChange={update} /> Capital
        </label>
      </fieldset>

      <fieldset>
        <legend>Coordinates</legend>
        <div className="mode-switch">
          <label><input type="radio" checked={coordinateMode === 'new'} onChange={() => setCoordinateMode('new')} /> Enter values</label>
          <label><input type="radio" checked={coordinateMode === 'existing'} onChange={() => setCoordinateMode('existing')} /> Use existing</label>
        </div>
        {coordinateMode === 'new' ? (
          <div className="inline-fields">
            <label>X <input name="coordinateX" type="number" min="-891" value={form.coordinateX} onChange={update} required /></label>
            <label>Y <input name="coordinateY" type="number" value={form.coordinateY} onChange={update} required /></label>
          </div>
        ) : (
          <label>Coordinate object
            <select name="coordinateId" value={form.coordinateId} onChange={update} required>
              <option value="">Select coordinates</option>
              {coordinates.map((item) => <option key={item.id} value={item.id}>#{item.id}: ({item.x}, {item.y})</option>)}
            </select>
          </label>
        )}
      </fieldset>

      <fieldset>
        <legend>Governor (optional)</legend>
        <div className="mode-switch">
          <label><input type="radio" checked={governorMode === 'none'} onChange={() => setGovernorMode('none')} /> None</label>
          <label><input type="radio" checked={governorMode === 'new'} onChange={() => setGovernorMode('new')} /> Enter values</label>
          <label><input type="radio" checked={governorMode === 'existing'} onChange={() => setGovernorMode('existing')} /> Use existing</label>
        </div>
        {governorMode === 'new' && (
          <div className="inline-fields three">
            <label>Name <input name="governorName" value={form.governorName} onChange={update} required /></label>
            <label>Age <input name="governorAge" type="number" min="1" value={form.governorAge} onChange={update} required /></label>
            <label>Height <input name="governorHeight" type="number" min="0.01" step="0.01" value={form.governorHeight} onChange={update} /></label>
          </div>
        )}
        {governorMode === 'existing' && (
          <label>Governor object
            <select name="governorId" value={form.governorId} onChange={update} required>
              <option value="">Select a governor</option>
              {humans.map((item) => <option key={item.id} value={item.id}>#{item.id}: {item.name}, age {item.age}</option>)}
            </select>
          </label>
        )}
      </fieldset>

      <div className="form-actions">
        <button className="primary" type="submit" disabled={saving}>{saving ? 'Saving…' : submitLabel}</button>
        {onCancel && <button type="button" onClick={onCancel}>Cancel</button>}
      </div>
    </form>
  )
}

