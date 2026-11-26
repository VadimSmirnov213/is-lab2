import CityForm from './CityForm.jsx'

export default function EditCityDialog({ city, onSave, onClose }) {
  if (!city) return null
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="edit-title">
        <div className="modal-heading">
          <div>
            <span className="eyebrow">City #{city.id}</span>
            <h2 id="edit-title">Modify city</h2>
          </div>
          <button className="icon-button" type="button" onClick={onClose} aria-label="Close">×</button>
        </div>
        <CityForm initial={city} submitLabel="Save changes" onSubmit={onSave} onCancel={onClose} />
      </section>
    </div>
  )
}

