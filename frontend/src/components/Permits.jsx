import { useEffect, useState } from 'react'
import { serviceApi } from '../api/serviceApi.js'
import { ErrorBox } from './Badges.jsx'

const STATUSES = ['ACTIVE', 'EXPIRING_SOON', 'EXPIRED', 'SUSPENDED']

export default function Permits() {
  const [status, setStatus] = useState('ACTIVE')
  const [list, setList] = useState([])
  const [error, setError] = useState(null)

  const load = () => serviceApi.permits(status).then(setList).catch(setError)
  useEffect(() => { load() }, [status])

  const renew = async (num) => {
    setError(null)
    try { await serviceApi.renew(num); load() } catch (err) { setError(err) }
  }

  return (
    <div className="card">
      <div className="row">
        <h3>Trade licenses ({list.length})</h3>
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          {STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
      </div>
      <ErrorBox error={error} />
      <table>
        <thead><tr><th>Permit</th><th>Business</th><th>Category</th><th>Fee</th><th>Valid from</th><th>Valid until</th><th>Status</th><th></th></tr></thead>
        <tbody>
          {list.map((p) => (
            <tr key={p.permitNumber}>
              <td>{p.permitNumber}</td><td>{p.businessName}</td><td>{p.tradeCategory}</td>
              <td>{p.feeAmount}</td><td>{p.validFrom}</td><td>{p.validUntil}</td><td>{p.status}</td>
              <td>{(p.status === 'EXPIRING_SOON' || p.status === 'EXPIRED') &&
                <button onClick={() => renew(p.permitNumber)}>Renew</button>}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}