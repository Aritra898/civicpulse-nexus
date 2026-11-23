export function StatCard({ label, value, hint, tone = '' }) {
  return (
    <div className={`stat ${tone}`}>
      <div className="stat-label">{label}</div>
      <div className="stat-value">{value}</div>
      {hint && <div className="stat-hint">{hint}</div>}
    </div>
  )
}

export function StatusBadge({ status }) {
  return <span className={`badge st-${status}`}>{status?.replace('_', ' ')}</span>
}

export function SlaBadge({ sla }) {
  return <span className={`badge sla-${sla}`}>{sla?.replace('_', ' ')}</span>
}

export function ErrorBox({ error }) {
  if (!error) return null
  const fields = Object.entries(error.fieldErrors || {})
  return (
    <div className="error">
      <strong>{error.message}</strong>
      {fields.length > 0 && (
        <ul>{fields.map(([f, m]) => <li key={f}><b>{f}</b>: {m}</li>)}</ul>
      )}
    </div>
  )
}