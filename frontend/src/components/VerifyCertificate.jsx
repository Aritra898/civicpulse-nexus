import { useState } from 'react'
import { serviceApi } from '../api/serviceApi.js'
import { ErrorBox } from './Badges.jsx'

export default function VerifyCertificate() {
  const [number, setNumber] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState(null)

  const check = async (e) => {
    e.preventDefault()
    setError(null)
    setResult(null)
    try {
      setResult(await serviceApi.verifyCert(number.trim()))
    } catch (err) {
      setError(err)
    }
  }

  return (
    <div className="card">
      <h3>Verify a certificate</h3>
      <form onSubmit={check} className="row">
        <input value={number} onChange={(e) => setNumber(e.target.value)}
               placeholder="e.g. BC-2026-1002" required />
        <button type="submit">Verify</button>
      </form>
      <ErrorBox error={error} />
      {result && (
        <p>
          <b>{result.valid ? 'VALID' : 'NOT VALID'}</b> - {result.message}
          {result.issuedTo && ` | Issued to: ${result.issuedTo}`}
          {result.issuedAt && ` | Issued: ${result.issuedAt}`}
        </p>
      )}
    </div>
  )
}