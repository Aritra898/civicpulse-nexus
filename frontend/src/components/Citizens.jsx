import { useEffect, useState } from 'react'
import { citizenApi } from '../api/api.js'
import { ErrorBox } from './Badges.jsx'

const EMPTY = {
  fullName: '', email: '', phone: '', aadhaarNumber: '',
  gender: 'MALE', dateOfBirth: '', wardNumber: '', address: '',
}

export default function Citizens() {
  const [form, setForm] = useState(EMPTY)
  const [citizens, setCitizens] = useState([])
  const [search, setSearch] = useState('')
  const [error, setError] = useState(null)
  const [message, setMessage] = useState('')

  const load = (name) => citizenApi.list(name).then(setCitizens).catch(setError)
  useEffect(() => { load() }, [])

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(null); setMessage('')
    try {
      const saved = await citizenApi.register({ ...form, wardNumber: Number(form.wardNumber) })
      setMessage(`Registered ${saved.fullName} as ${saved.citizenCode}`)
      setForm(EMPTY)
      load()
    } catch (err) {
      setError(err)
    }
  }

  return (
    <>
      <h1>Citizen Registration</h1>
      <form className="card grid" onSubmit={onSubmit}>
        <label>Full name<input name="fullName" value={form.fullName} onChange={onChange} /></label>
        <label>Email<input name="email" type="email" value={form.email} onChange={onChange} /></label>
        <label>Phone<input name="phone" value={form.phone} onChange={onChange} placeholder="10 digits" /></label>
        <label>Aadhaar<input name="aadhaarNumber" value={form.aadhaarNumber} onChange={onChange} placeholder="12 digits" /></label>
        <label>Gender
          <select name="gender" value={form.gender} onChange={onChange}>
            <option>MALE</option><option>FEMALE</option><option>OTHER</option>
          </select>
        </label>
        <label>Date of birth<input name="dateOfBirth" type="date" value={form.dateOfBirth} onChange={onChange} /></label>
        <label>Ward no.<input name="wardNumber" type="number" value={form.wardNumber} onChange={onChange} /></label>
        <label className="wide">Address<input name="address" value={form.address} onChange={onChange} /></label>
        <div className="wide"><button type="submit">Register Citizen</button></div>
      </form>

      {message && <div className="success">{message}</div>}
      <ErrorBox error={error} />

      <div className="card">
        <div className="row">
          <h3>Registered citizens ({citizens.length})</h3>
          <input placeholder="Search by name" value={search} onChange={(e) => setSearch(e.target.value)} />
          <button onClick={() => load(search)}>Search</button>
        </div>
        <table>
          <thead><tr><th>ID</th><th>Code</th><th>Name</th><th>Phone</th><th>Aadhaar</th><th>Ward</th></tr></thead>
          <tbody>
            {citizens.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td><td>{c.citizenCode}</td><td>{c.fullName}</td>
                <td>{c.phone}</td><td>{c.maskedAadhaar}</td><td>{c.wardNumber}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}