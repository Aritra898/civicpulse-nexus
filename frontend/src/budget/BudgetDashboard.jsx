import { useEffect, useState } from 'react'
import { budgetApi } from '../api/gateway.js'
import { money } from '../utils/money.js'

const color = { HEALTHY: '#2e7d4f', WATCH: '#e0a31f', CRITICAL: '#b83b3b' } // traffic light

export default function BudgetDashboard() {
  const [report, setReport] = useState(null)
  const [error, setError] = useState('')
  const [picked, setPicked] = useState(null) // {row, expenses, categories}

  useEffect(() => {
    let alive = true
    budgetApi.report('2026-27')
      .then((r) => { if (alive) setReport(r) })
      .catch((e) => { if (alive) setError(e.message) })
    return () => { alive = false }
  }, [])

  async function pick(row) {
    setError('')
    try {
      const [expenses, categories] = await Promise.all([budgetApi.expenses(row.budgetId), budgetApi.categories(row.budgetId)])
      setPicked({ row, expenses, categories })
    } catch (e) { setError(e.message) }
  }

  if (error && !report) return <div className="error">{error}</div>
  if (!report) return <p className="muted">Loading...</p>

  return (
    <>
      <h1>Budget {report.fiscalYear}</h1>
      {error && <div className="error">{error}</div>}
      <div className="stats">
        <div className="stat"><div className="stat-label">Overall utilization</div>
          <div className="stat-value">{report.overallPercent}%</div></div>
        <div className="stat"><div className="stat-label">Total spent</div>
          <div className="stat-value">{money(report.totalSpent)}</div></div>
        <div className="stat"><div className="stat-label">Total allocated</div>
          <div className="stat-value">{money(report.totalAllocated)}</div></div>
      </div>

      <div className="card">
        <h3>Utilization monitoring</h3>
        {report.rows.length === 0 && <p className="muted">No budgets for this year.</p>}
        <table>
          <thead><tr><th>Department</th><th>Allocated</th><th>Spent</th><th>Remaining</th><th>Utilization</th></tr></thead>
          <tbody>
            {report.rows.map((r) => (
              <tr key={r.budgetId} className={`clickable ${picked?.row.budgetId === r.budgetId ? 'selected' : ''}`}
                onClick={() => pick(r)}>
                <td>{r.department}</td><td>{money(r.allocated)}</td><td>{money(r.spent)}</td><td>{money(r.remaining)}</td>
                <td>
                  <div className="bar">
                    <div className="fill" style={{ width: `${Math.min(100, r.utilizationPercent)}%`, background: color[r.status] }} />
                  </div>
                  {r.utilizationPercent}% - {r.status}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <p className="muted">Click a department to see its expenses.</p>
      </div>

      {picked && (
        <div className="split">
          <div className="card">
            <h3>{picked.row.department}: expenses</h3>
            {picked.expenses.length === 0 && <p className="muted">No expenses yet.</p>}
            {picked.expenses.length > 0 && (
              <table>
                <thead><tr><th>Reference</th><th>Category</th><th>Amount</th><th>Source</th><th>Date</th></tr></thead>
                <tbody>
                  {picked.expenses.map((e) => (
                    <tr key={e.id}>
                      <td>{e.sourceRef}</td><td>{e.category}</td><td>{money(e.amount)}</td>
                      <td>{e.sourceType}</td><td>{new Date(e.createdAt).toLocaleString()}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
          <div className="card">
            <h3>By category</h3>
            {picked.categories.length === 0 && <p className="muted">No data.</p>}
            <table>
              <tbody>
                {picked.categories.map((c) => (
                  <tr key={c.category}><td>{c.category}</td><td>{money(c.total)}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  )
}