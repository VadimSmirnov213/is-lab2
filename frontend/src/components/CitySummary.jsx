function show(value) {
  return value === null || value === undefined || value === '' ? '—' : String(value)
}

export default function CitySummary({ city }) {
  return (
    <dl className="details-grid">
      <div><dt>ID</dt><dd>{city.id}</dd></div>
      <div><dt>Name</dt><dd>{city.name}</dd></div>
      <div><dt>Coordinates</dt><dd>({city.coordinates.x}, {city.coordinates.y})</dd></div>
      <div><dt>Creation date</dt><dd>{new Date(city.creationDate).toLocaleString()}</dd></div>
      <div><dt>Area</dt><dd>{city.area}</dd></div>
      <div><dt>Population</dt><dd>{city.population}</dd></div>
      <div><dt>Establishment date</dt><dd>{show(city.establishmentDate)}</dd></div>
      <div><dt>Capital</dt><dd>{city.capital ? 'Yes' : 'No'}</dd></div>
      <div><dt>Meters above sea level</dt><dd>{show(city.metersAboveSeaLevel)}</dd></div>
      <div><dt>Climate</dt><dd>{show(city.climate)}</dd></div>
      <div><dt>Government</dt><dd>{show(city.government)}</dd></div>
      <div><dt>Standard of living</dt><dd>{show(city.standardOfLiving)}</dd></div>
      <div className="span-two"><dt>Governor</dt><dd>{city.governor ? `${city.governor.name}, age ${city.governor.age}, height ${show(city.governor.height)}` : '—'}</dd></div>
    </dl>
  )
}
