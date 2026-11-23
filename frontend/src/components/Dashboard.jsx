import { useEffect, useState } from 'react'
import { dashboardApi, grievanceApi } from '../api/api.js'
import { StatCard, StatusBadge, SlaBadge, ErrorBox } from './Badges.jsx'

export default function Dashboard({ onOpen }) {
  const [summary, setSummary] = useState(null)
  const [latest, setLatest] = useState([])
  const [error, setError] = useState(null)

  useEffect(() => {
    Promise.all([dashboardApi.summary(), grievanceApi.list()])
      .then(([s, list]) => { setSummary(s); setLatest(list.slice(0, 5)) })
      .catch(setError)
  }, [])

  if (error) return <ErrorBox error={error} />
  if (!summary) return <p>Loading dashboard...</p>

  const g = latest[0]
  return (
    <>
      <h1>Registration &amp; Redressal</h1>

      <div className="stats">
        <StatCard label="Registered Citizens" value={summary.registeredCitizens < 0 ? 'n/a' : summary.registeredCitizens} hint="citizens" />
        <StatCard label="Grievances / Month" value={summary.grievancesThisMonth} hint="this month" />
        <StatCard label="Resolution Rate" value={`${summary.resolutionRate}%`} hint="resolved + closed" tone="good" />
        <StatCard label="Open" value={summary.openGrievances} hint="needs action" />
        <StatCard label="SLA Breached" value={summary.slaBreachedOpen} hint="open & overdue" tone="bad" />
        <StatCard label="SLA Compliance" value={`${summary.slaCompliance}%`} hint="resolved in time" tone="good" />
      </div>

      {g && (
        <div className="card">
          <h3>Citizen Service - Grievance Management</h3>
          <p>Citizen: <b>{g.citizenName}</b> | ID: {g.citizenCode} | Ward {g.wardNumber}</p>
          <p>Grievance: {g.grievanceNumber} | Category: {g.category} | Severity: {g.severity}</p>
          <p>Status: <StatusBadge status={g.status} /> | Assigned: {g.departmentName}
            {g.assignedOfficer ? ` (${g.assignedOfficer})` : ''} | SLA: {g.slaHours / 24} days <SlaBadge sla={g.slaStatus} /></p>
          <p>Description: {g.description}</p>
          <p>Escalation: Level {g.escalationLevel} | Due: {new Date(g.slaDueAt).toLocaleString()}</p>
          <button onClick={() => onOpen(g.id)}>View Details</button>
        </div>
      )}

      <div className="card">
        <h3>Latest grievances</h3>
        <table>
          <thead><tr><th>No.</th><th>Citizen</th><th>Category</th><th>Dept</th><th>Status</th><th>SLA</th></tr></thead>
          <tbody>
            {latest.map((x) => (
              <tr key={x.id} onClick={() => onOpen(x.id)} className="clickable">
                <td>{x.grievanceNumber}</td><td>{x.citizenName}</td><td>{x.category}</td>
                <td>{x.departmentName}</td><td><StatusBadge status={x.status} /></td><td><SlaBadge sla={x.slaStatus} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}