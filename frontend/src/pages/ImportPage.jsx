import { useCallback, useEffect, useState } from 'react'
import { api } from '../api.js'
import { useAuth } from '../auth.jsx'
import ErrorBanner from '../components/ErrorBanner.jsx'

export default function ImportPage() {
  const { isAdmin } = useAuth()
  const [file, setFile] = useState(null)
  const [importError, setImportError] = useState(null)
  const [historyError, setHistoryError] = useState(null)
  const [message, setMessage] = useState(null)
  const [uploading, setUploading] = useState(false)
  const [result, setResult] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 })
  const [page, setPage] = useState(0)

  const load = useCallback(async () => {
    try {
      setResult(await api.imports({ page, size: 10 }))
      setHistoryError(null)
    } catch (caught) {
      setHistoryError(caught)
    }
  }, [page])

  useEffect(() => { load() }, [load])

  async function submit(event) {
    event.preventDefault()
    if (!file) {
      setImportError(new Error('Choose a JSON file to import.'))
      return
    }
    setUploading(true)
    setImportError(null)
    setMessage(null)
    try {
      const response = await api.importCities(file)
      setMessage(`Import #${response.id} completed. Added ${response.addedCount} cities.`)
      setFile(null)
      event.target.reset()
      await load()
    } catch (caught) {
      setImportError(caught)
      await load()
    } finally {
      setUploading(false)
    }
  }

  return (
    <section className="page">
      <div className="page-heading">
        <div>
          <span className="eyebrow">Bulk operations</span>
          <h2>City import</h2>
        </div>
      </div>

      <form className="panel import-form" onSubmit={submit}>
        <p className="muted">
          Upload a JSON array. Nested coordinates and optional governor must be provided in the same object as the city.
          The whole file is applied in one transaction.
        </p>
        <label>
          JSON file
          <input type="file" accept="application/json,.json" onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
        </label>
        <div className="form-actions">
          <button className="primary" type="submit" disabled={uploading}>{uploading ? 'Importing…' : 'Import cities'}</button>
        </div>
      </form>

      <ErrorBanner error={importError} />
      {message && <div className="success-banner">{message}</div>}

      <div className="page-heading" style={{ marginTop: '2rem' }}>
        <div>
          <span className="eyebrow">Audit</span>
          <h2>{isAdmin ? 'All import operations' : 'My import operations'}</h2>
        </div>
      </div>

      <ErrorBanner error={historyError} />
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Status</th>
              <th>User</th>
              <th>Added</th>
              <th>Created</th>
              <th>Details</th>
            </tr>
          </thead>
          <tbody>
            {result.content.length === 0 && <tr><td colSpan="6" className="empty-cell">No import operations yet.</td></tr>}
            {result.content.map((item) => (
              <tr key={item.id}>
                <td>{item.id}</td>
                <td><span className={`status ${item.status === 'FAILED' ? 'failed' : ''}`}>{item.status}</span></td>
                <td>{item.username}</td>
                <td>{item.status === 'SUCCESS' ? item.addedCount : '—'}</td>
                <td>{new Date(item.createdAt).toLocaleString()}</td>
                <td>{item.errorMessage ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="pagination">
        <span>{result.totalElements} operation{result.totalElements === 1 ? '' : 's'}</span>
        <div>
          <button disabled={result.page <= 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {result.totalPages === 0 ? 0 : result.page + 1} of {result.totalPages}</span>
          <button disabled={result.page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>
    </section>
  )
}
