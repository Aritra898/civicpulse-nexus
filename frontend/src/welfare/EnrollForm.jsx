import { useState } from 'react'
import { welfareApi, hasRole } from '../api/gateway.js'

export default function EnrollForm({ schemeId, onEnrolled }) {
  const [citizenId, setCitizenId] = useState('')
  const [income, setIncome] = useState('')
  const [result, setResult] = useState(null) // {eligible, reasons[]}
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const canWrite = hasRole('ADMIN', 'OFFICER')

  const body = { citizenId: Number(citizenId), declaredIncome: Number(income) }
  const reset = () => { setResult(null); setMessage(''); setError('') }

  // Button 1: dry run, nothing is saved
  async function check() {
    reset()
    try { setResult(await welfareApi.eligibility(schemeId, body)) }
    catch (e) { setError(e.message) }
  }

  // Button 2: real enrollment, saves ELIGIBLE or REJECTED
  async function enroll() {
    setError('')
    try {
      const data = await welfareApi.enroll(schemeId, body)
      setMessage(`Saved: ${data.citizenName} is ${data.status}`)
      onEnrolled?.()
    } catch (e) { setError(e.message) }
  }

  return (
    <div className="card">
      <h3>Eligibility verification</h3>
      {!canWrite && <p className="muted">Your role can view this screen only. Log in as an officer to enroll.</p>}
      <div className="row">
        <input placeholder="Citizen ID" value={citizenId}
          onChange={(e) => { setCitizenId(e.target.value); reset() }} />
        <input placeholder="Annual income" value={income}
          onChange={(e) => { setIncome(e.target.value); reset() }} />
        <button onClick={check} disabled={!canWrite || !citizenId || !income}>Check eligibility</button>
        <button onClick={enroll} disabled={!canWrite || !result?.eligible}>Enroll</button>
      </div>

      {result && (
        <div className={result.eligible ? 'ok' : 'fail'}>
          {result.eligible ? 'ELIGIBLE' : 'NOT ELIGIBLE'}
          <ul>{result.reasons.map((r) => <li key={r}>{r}</li>)}</ul>
        </div>
      )}
      {message && <div className="success">{message}</div>}
      {error && <div className="error">{error}</div>}
    </div>
  )
}