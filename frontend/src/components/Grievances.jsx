import { useEffect, useState } from 'react'
import { citizenApi, grievanceApi } from '../api/api.js'
import { ErrorBox, StatusBadge, SlaBadge } from './Badges.jsx'
import GrievanceDetail from './GrievanceDetail.jsx'

const EMPTY = { citizenId: '', category: 'WATER_SUPPLY', severity: 'HIGH', title: '', description: '', location: '' }

export default function Grievances({ focusId }) {
  const [meta, setMeta] = useState(null)
  const [citizens, setCitizens] = useState([])
  const [list, setList] = useState([])
  const [filter, setFilter] = useState('')
  const [form, setForm] = useState(EMPTY)
  const [selectedId, setSelectedId] = useState(focusId)
  const [error, setError] = useState(null)

  const load = () => grievanceApi.list(filter).then(setList).catch(setError)

  useEffect(() => {
    grievanceApi.meta().then(setMeta).catch(setError)
    citizenApi.list().then(setCitizens).catch(() => {})
  }, [])
  useEffect(() => { load() }, [filter])

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(null)
    try {
      const saved = await grievanceApi.register({ ...form, citizenId: Number(form.citizenId) })
      setForm(EMPTY)
      setSelectedId(saved.id)
      load()
    } catch (err) { setError(err) }
  }

  return (
    <>
      <h1>Grievance Redressal</h1>

      <form className="card grid" onSubmit={onSubmit}>
        <label>Citizen
          <select name="citizenId" value={form.citizenId} onChange={onChange}>
            <option value="">-- select --</option>
            {citizens.map((c) => <option key={c.id} value={c.id}>{c.fullName} ({c.citizenCode})</option>)}
          </select>
        </label>
        <label>Category
          <select name="category" value={form.category} onChange={onChange}>
            {meta?.categories.map((c) => <option key={c}>{c}</option>)}
          </select>
        </label>
        <label>Severity
          <select name="severity" value={form.severity} onChange={onChange}>
            {meta?.severities.map((s) => <option key={s}>{s}</option>)}
          </select>
        </label>
        <label>Location<input name="location" value={form.location} onChange={onChange} /></label>
        <label className="wide">Title<input name="title" value={form.title} onChange={onChange} /></label>
        <label className="wide">Description<textarea name="description" rows="2" value={form.description} onChange={onChange} /></label>
        <div className="wide"><button type="submit">Register Grievance</button></div>
      </form>
      <ErrorBox error={error} />

      <div className="split">
        <div className="card">
          <div className="row">
            <h3>Grievances ({list.length})</h3>
            <select value={filter} onChange={(e) => setFilter(e.target.value)}>
              <option value="">All statuses</option>
              {meta?.statuses.map((s) => <option key={s}>{s}</option>)}
            </select>
          </div>
          <table>
            <thead><tr><th>No.</th><th>Citizen</th><th>Category</th><th>Status</th><th>Esc.</th><th>SLA</th></tr></thead>
            <tbody>
              {list.map((g) => (
                <tr key={g.id} onClick={() => setSelectedId(g.id)}
                    className={`clickable ${g.id === selectedId ? 'selected' : ''}`}>
                  <td>{g.grievanceNumber}</td><td>{g.citizenName}</td><td>{g.category}</td>
                  <td><StatusBadge status={g.status} /></td><td>L{g.escalationLevel}</td>
                  <td><SlaBadge sla={g.slaStatus} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {selectedId && (
          <GrievanceDetail id={selectedId} departments={meta?.departments || []} onChanged={load} />
        )}
      </div>
    </>
  )
}