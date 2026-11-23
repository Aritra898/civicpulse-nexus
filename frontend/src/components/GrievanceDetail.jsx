import { useEffect, useState } from 'react'
import { grievanceApi } from '../api/api.js'
import { ErrorBox, StatusBadge, SlaBadge } from './Badges.jsx'

export default function GrievanceDetail({ id, departments, onChanged }) {
  const [g, setG] = useState(null)
  const [history, setHistory] = useState([])
  const [officer, setOfficer] = useState('')
  const [dept, setDept] = useState('')
  const [notes, setNotes] = useState('')
  const [error, setError] = useState(null)

  const load = () => {
    grievanceApi.get(id).then(setG).catch(setError)
    grievanceApi.history(id).then(setHistory).catch(setError)
  }
  useEffect(() => { setError(null); load() }, [id])

  const run = async (fn) => {
    setError(null)
    try { await fn(); load(); onChanged() } catch (err) { setError(err) }
  }

  if (!g) return <div className="card">Loading...</div>
  const s = g.status

  return (
    <div className="card detail">
      <h3>{g.grievanceNumber} <StatusBadge status={s} /></h3>
      <p><b>{g.title}</b></p>
      <p>{g.description}</p>
      <p>Citizen: {g.citizenName} ({g.citizenCode}) | Ward {g.wardNumber}</p>
      <p>Department: {g.departmentName} | Officer: {g.assignedOfficer || '-'}</p>
      <p>SLA: {g.slaHours}h | Due {new Date(g.slaDueAt).toLocaleString()} | <SlaBadge sla={g.slaStatus} /> ({g.hoursRemaining}h left)</p>
      <p>Escalation level: {g.escalationLevel}</p>
      {g.resolutionNotes && <p>Resolution: {g.resolutionNotes}</p>}

      {(s === 'REGISTERED' || s === 'ASSIGNED') && (
        <div className="row">
          <input placeholder="Officer name" value={officer} onChange={(e) => setOfficer(e.target.value)} />
          <select value={dept} onChange={(e) => setDept(e.target.value)}>
            <option value="">Keep department</option>
            {departments.map((d) => <option key={d}>{d}</option>)}
          </select>
          <button onClick={() => run(() => grievanceApi.assign(id, { officerName: officer, department: dept || null }))}>Assign</button>
        </div>
      )}
      <div className="row">
        {s === 'ASSIGNED' && <button onClick={() => run(() => grievanceApi.status(id, { status: 'IN_PROGRESS', remarks: 'Work started' }))}>Start Work</button>}
        {s === 'RESOLVED' && <button onClick={() => run(() => grievanceApi.status(id, { status: 'CLOSED', remarks: 'Citizen confirmed' }))}>Close</button>}
        {s === 'RESOLVED' && <button className="secondary" onClick={() => run(() => grievanceApi.status(id, { status: 'IN_PROGRESS', remarks: 'Reopened by citizen' }))}>Reopen</button>}
        {['REGISTERED', 'ASSIGNED', 'IN_PROGRESS'].includes(s) && (
          <>
            <button className="warn" onClick={() => run(() => grievanceApi.escalate(id, 'Manual escalation'))}>Escalate</button>
            <button className="secondary" onClick={() => run(() => grievanceApi.simulateBreach(id))}>Simulate SLA breach</button>
          </>
        )}
      </div>
      {(s === 'IN_PROGRESS' || s === 'REGISTERED' || s === 'ASSIGNED') && (
        <div className="row">
          <input className="grow" placeholder="Resolution notes / reject reason" value={notes} onChange={(e) => setNotes(e.target.value)} />
          {s === 'IN_PROGRESS' && <button onClick={() => run(() => grievanceApi.status(id, { status: 'RESOLVED', resolutionNotes: notes }))}>Resolve</button>}
          {s !== 'IN_PROGRESS' && <button className="danger" onClick={() => run(() => grievanceApi.status(id, { status: 'REJECTED', remarks: notes }))}>Reject</button>}
        </div>
      )}
      <ErrorBox error={error} />

      <h4>Timeline (audit log)</h4>
      <ul className="timeline">
        {history.map((h, i) => (
          <li key={i}>
            <span className="time">{new Date(h.at).toLocaleString()}</span>
            <b>{h.action}</b> {h.fromStatus && `${h.fromStatus} -> `}{h.toStatus} - {h.remarks}
            <i> ({h.performedBy})</i>
          </li>
        ))}
      </ul>
    </div>
  )
}