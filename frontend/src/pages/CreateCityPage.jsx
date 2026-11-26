import { useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import CityForm from '../components/CityForm.jsx'

export default function CreateCityPage() {
  const navigate = useNavigate()
  return (
    <section className="page narrow-page">
      <div className="page-heading">
        <div><span className="eyebrow">Create operation</span><h2>Add a city</h2></div>
      </div>
      <CityForm
        submitLabel="Create city"
        onSubmit={async (payload) => {
          const city = await api.createCity(payload)
          navigate(`/cities/${city.id}`)
        }}
        onCancel={() => navigate('/cities')}
      />
    </section>
  )
}

