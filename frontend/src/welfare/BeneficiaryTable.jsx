import { useEffect, useState } from 'react'
import { welfareApi, hasRole } from '../api/gateway.js'
import { money } from '../utils/money.js'

export default function BeneficiaryTable({ schemeId, refreshKey }) {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [status, setStatus] = useState('')
  const [tick, setTick] = useState(0)
  const [error, setError] = useState('')
  const [msg, setMsg] = useState('')
  const canActivate = hasRole('ADMIN', 'OFFICER')
  const canSuspend = hasRole('ADMIN', 'COMMISSIONER')

  useEffect(() => {
    let alive = true
    welfareApi.beneficiaries(schemeId, page, status)
      .then((d) => { if (alive) setData(d) })
      .catch((e) => { if (alive) setError(e.message) })
    return () => { alive = false }
  }, [schemeId, page, status, tick, refreshKey])

  async function change(fn, id, label) {
    setError(''); setMsg('')
    try { await fn(id); setMsg(`Beneficiary ${id} ${label}`); setTick((t) => t + 1) }
    catch (e) { setError(e.message) } // e.g. 422 "Cannot move REJECTED to ACTIVE"
  }

  const rows = data?.content ?? []
  const totalPages = data?.totalPages ?? data?.page?.totalPages ?? 1

  return (
    <div className="card">
      <div className="row">
        <h3>Beneficiary management</h3>
        <select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0) }}>
          <option value="">All statuses</option>
          <option>ELIGIBLE</option><option>ACTIVE</option>
          <option>REJECTED</option><option>SUSPENDED</option>
        </select>
      </div>
      {error && <div className="error">{error}</div>}
      {msg && <div className="success">{msg}</div>}
      {!data && !error && <p className="muted">Loading...</p>}
      {data && rows.length === 0 && <p className="muted">No beneficiaries found.</p>}
      {rows.length > 0 && (
        <table>
          <thead><tr><th>ID</th><th>Citizen</th><th>Income</th><th>Status</th><th>Reason</th><th /></tr></thead>
          <tbody>
            {rows.map((b) => (
              <tr key={b.id}>
                <td>{b.id}</td>
                <td>{b.citizenName} (#{b.citizenId})</td>
                <td>{money(b.declaredIncome)}</td>
                <td><span className={`badge st-${b.status}`}>{b.status}</span></td>
                <td>{b.rejectionReason || ''}</td>
                <td>
                  {canActivate && b.status !== 'ACTIVE' &&
                    <button onClick={() => change(welfareApi.activate, b.id, 'activated')}>Activate</button>}
                  {canSuspend && b.status === 'ACTIVE' &&
                    <button className="warn" onClick={() => change(welfareApi.suspend, b.id, 'suspended')}>Suspend</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <div className="row">
        <button className="secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
        <span>Page {page + 1} of {totalPages}</span>
        <button className="secondary" disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </div>
  )
}