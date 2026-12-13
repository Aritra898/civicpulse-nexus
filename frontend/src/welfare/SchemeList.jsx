import { useEffect, useState } from 'react'
import { welfareApi } from '../api/gateway.js'
import { money } from '../utils/money.js'

export default function SchemeList({ selectedId, onSelect, refreshKey }) {
  const [schemes, setSchemes] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let alive = true
    ;(async () => {
      try {
        const list = await welfareApi.schemes()
        // one extra call per scheme: beneficiaries, allocated, disbursed, percent
        const withSummary = await Promise.all(
          list.map(async (s) => ({ ...s, summary: await welfareApi.summary(s.id) }))
        )
        if (alive) setSchemes(withSummary)
      } catch (e) {
        if (alive) setError(e.message)
      }
    })()
    return () => { alive = false }
  }, [refreshKey])

  if (error) return <div className="error">{error}</div>
  if (!schemes) return <p className="muted">Loading schemes...</p>
  if (schemes.length === 0) return <p className="muted">No welfare schemes yet.</p>

  return (
    <div className="cards">
      {schemes.map(({ id, name, department, status, summary }) => (
        <div
          key={id}
          className={`scheme-card ${selectedId === id ? 'selected' : ''}`}
          onClick={() => onSelect(id)}
        >
          <h3>{name}</h3>
          <small>{department} | <span className={`badge st-${status}`}>{status}</span></small>
          <div className="kpis">
            <div><b>{summary.beneficiaries.toLocaleString()}</b><span>Beneficiaries</span></div>
            <div><b>{money(summary.allocated)}</b><span>Allocated</span></div>
            <div><b>{money(summary.disbursed)}</b><span>Disbursed</span></div>
            <div><b>{summary.utilizationPercent}%</b><span>Utilized</span></div>
          </div>
          <div className="bar"><div className="fill" style={{ width: `${Math.min(100, summary.utilizationPercent)}%` }} /></div>
        </div>
      ))}
    </div>
  )
}