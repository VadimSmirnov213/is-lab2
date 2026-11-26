export default function ErrorBanner({ error }) {
  if (!error) return null
  return (
    <div className="error-banner" role="alert">
      <strong>{error.message}</strong>
      {error.fieldErrors && Object.keys(error.fieldErrors).length > 0 && (
        <ul>
          {Object.entries(error.fieldErrors).map(([field, message]) => (
            <li key={field}><code>{field}</code>: {message}</li>
          ))}
        </ul>
      )}
    </div>
  )
}

