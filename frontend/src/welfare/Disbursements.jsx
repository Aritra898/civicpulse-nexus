import { useEffect, useState } from 'react'
import { welfareApi, hasRole } from '../api/gateway.js'
import { money } from '../utils/money.js'

export default function Disbursements({ schemeId }) {
  const [rows, setRows] = useState(null)
  const [form, setForm] = useState({ beneficiaryId: '', paymentPeriod: '2026-11' })
  const [compliance, setCompliance] = useState(null)
  const [msg, setMsg] = useState('')
  const [error, setError] = useState('')
  const [tick, setTick] = useState(0)
  const canCreate = hasRole('ADMIN', 'OFFICER')
  const canApprove = hasRole('COMMISSIONER') // button hidden for other roles

  useEffect(() => {
    let alive = true
    welfareApi.disbursements(schemeId)
      .then((d) => { if (alive) setRows(d) })
      .catch((e) => { if (alive) setError(e.message) })
    return () => { alive = false }
  }, [schemeId, tick])

  const body = () => ({ beneficiaryId: Number(form.beneficiaryId), paymentPeriod: form.paymentPeriod })
  const reload = () => setTick((t) => t + 1)
  const edit = (patch) => { setForm({ ...form, ...patch }); setCompliance(null) }
  const clear = () => { setMsg(''); setError('') }

  async function runCompliance() {
    clear()
    try { setCompliance(await welfareApi.compliance(body())) }
    catch (e) { setError(e.message) }
  }
  async function create() {
    clear()
    try { await welfareApi.createDisbursement(body()); setMsg('Created (PENDING). Waiting for commissioner approval.'); reload() }
    catch (e) { setError(e.message) } // shows "Compliance failed: ..."
  }
  async function approve(id) {
    clear()
    try { await welfareApi.approve(id); setMsg(`Payment ${id} approved and PAID.`); reload() }
    catch (e) { setError(e.message) }
  }

  return (
    <div>
      <div className="card">
        <h3>Fund disbursement and compliance</h3>
        {!canCreate && <p className="muted">Only officers create payments. Commissioners approve them below.</p>}
        <div className="row">
          <input placeholder="Beneficiary ID" value={form.beneficiaryId}
            onChange={(e) => edit({ beneficiaryId: e.target.value })} />
          <input placeholder="Period YYYY-MM" value={form.paymentPeriod}
            onChange={(e) => edit({ paymentPeriod: e.target.value })} />
          <button onClick={runCompliance} disabled={!form.beneficiaryId}>Compliance check</button>
          <button onClick={create} disabled={!canCreate || !form.beneficiaryId}>Create payment</button>
        </div>
        {compliance && (
          <p className={compliance.compliant ? 'ok' : 'fail'}>
            {compliance.compliant ? 'Compliant' : compliance.violations.join(' | ')}
          </p>
        )}
        {msg && <div className="success">{msg}</div>}
        {error && <div className="error">{error}</div>}
      </div>

      <div className="card">
        {rows === null && !error && <p className="muted">Loading payments...</p>}
        {rows && rows.length === 0 && <p className="muted">No payments for this scheme yet.</p>}
        {rows && rows.length > 0 && (
          <table>
            <thead>
              <tr><th>ID</th><th>Beneficiary</th><th>Period</th><th>Amount</th><th>Status</th>
                <th>Reference</th><th>Created by</th><th>Approved by</th><th /></tr>
            </thead>
            <tbody>
              {rows.map((d) => (
                <tr key={d.id}>
                  <td>{d.id}</td><td>{d.beneficiaryId}</td><td>{d.paymentPeriod}</td>
                  <td>{money(d.amount)}</td>
                  <td><span className={`badge st-${d.status}`}>{d.status}</span></td>
                  <td>{d.reference}</td><td>{d.createdBy}</td><td>{d.approvedBy}</td>
                  <td>{canApprove && d.status === 'PENDING' &&
                    <button onClick={() => approve(d.id)}>Approve</button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}