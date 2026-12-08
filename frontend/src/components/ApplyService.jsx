import { useState } from 'react'
import { serviceApi } from '../api/serviceApi.js'
import { ErrorBox } from './Badges.jsx'

const FIELDS = {
  BIRTH_CERTIFICATE: ['childName', 'dateOfBirth', 'placeOfBirth', 'fatherName', 'motherName'],
  DEATH_CERTIFICATE: ['deceasedName', 'dateOfDeath', 'placeOfDeath', 'informantName'],
  INCOME_CERTIFICATE: ['annualIncome', 'occupation', 'purpose'],
  RESIDENCE_CERTIFICATE: ['address', 'ward', 'residingSinceYear'],
  TRADE_LICENSE: ['businessName', 'tradeCategory', 'businessAddress'],
}
const DOC_TYPES = ['HOSPITAL_RECORD', 'ID_PROOF', 'ADDRESS_PROOF', 'SUPPORTING_PROOF']
const label = (k) => k.replace(/([A-Z])/g, ' $1').replace(/^./, (c) => c.toUpperCase())

export default function ApplyService({ actor, onDone }) {
  const [type, setType] = useState('BIRTH_CERTIFICATE')
  const [form, setForm] = useState({})
  const [docType, setDocType] = useState('HOSPITAL_RECORD')
  const [file, setFile] = useState(null)
  const [result, setResult] = useState(null)
  const [error, setError] = useState(null)

    const MAX_BYTES = 5 * 1024 * 1024

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(null)
    if (file && file.size > MAX_BYTES) {
      setError(new Error('File must be 5 MB or smaller'))
      return
    }
    try {
      const app = await serviceApi.submit({
        citizenId: actor.citizenId, applicantName: actor.name, serviceType: type, formData: form,
      })
      if (file) await serviceApi.upload(app.applicationNumber, docType, file)
      setResult(app)
      setForm({}); setFile(null)
    } catch (err) { setError(err) }
  }

  return (
    <>
      <form className="card grid" onSubmit={onSubmit}>
        <label>Service
          <select value={type} onChange={(e) => { setType(e.target.value); setForm({}) }}>
            {Object.keys(FIELDS).map((t) => <option key={t} value={t}>{label(t)}</option>)}
          </select>
        </label>
        {FIELDS[type].map((f) => (
          <label key={f}>{label(f)}
            <input required value={form[f] ?? ''} type={f.startsWith('date') ? 'date' : 'text'}
                   onChange={(e) => setForm({ ...form, [f]: e.target.value })} />
          </label>
        ))}
        <label>Proof type
          <select value={docType} onChange={(e) => setDocType(e.target.value)}>
            {DOC_TYPES.map((d) => <option key={d}>{d}</option>)}
          </select>
        </label>
        <label>Proof document (PDF/JPG/PNG, max 5 MB)
          <input type="file" accept=".pdf,.jpg,.jpeg,.png" onChange={(e) => setFile(e.target.files[0])} />
        </label>
        <div className="wide"><button type="submit">Submit application</button></div>
      </form>
      <ErrorBox error={error} />
      {result && (
        <div className="card">
          Application <b>{result.applicationNumber}</b> submitted. Department: {result.departmentCode}.
          SLA due: {result.slaDueAt}. <button onClick={onDone}>View my applications</button>
        </div>
      )}
    </>
  )
}