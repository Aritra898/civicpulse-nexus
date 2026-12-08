import { useEffect, useState } from 'react'
import { serviceApi, certNumber } from '../api/serviceApi.js'
import { ErrorBox, StatusBadge } from './Badges.jsx'

export default function Applications({ actor }) {
  const staff = actor.role !== 'CITIZEN'
  const canApprove = actor.role === 'COMMISSIONER' || actor.role === 'ADMIN'
  const [list, setList] = useState([])
  const [selected, setSelected] = useState(null)
  const [detail, setDetail] = useState(null)
  const [history, setHistory] = useState([])
  const [error, setError] = useState(null)

  const loadList = () => (staff ? serviceApi.queue() : serviceApi.mine()).then(setList).catch(setError)
  const loadDetail = (no) => Promise.all([serviceApi.get(no), serviceApi.history(no)])
    .then(([d, h]) => { setDetail(d); setHistory(h) }).catch(setError)

  useEffect(() => { loadList() }, [])
  useEffect(() => { if (selected) loadDetail(selected) }, [selected])

  const run = async (fn) => {
    setError(null)
    try { await fn(); await loadDetail(selected); await loadList() } catch (err) { setError(err) }
  }

  const verifyDoc = (d, status) => {
    let reason
    if (status === 'REJECTED') {
      reason = window.prompt('Reason for rejecting this document?')
      if (!reason) return
    }
    run(() => serviceApi.verifyDoc(d.id, status, reason))
  }
  const decide = (decision) => {
    let comment = decision === 'APPROVE' ? 'Approved' : window.prompt('Reason for rejecting this application?')
    if (!comment) return
    run(() => serviceApi.decide(selected, decision, comment))
  }

  return (
    <>
      <ErrorBox error={error} />
      <div className="split">
        <div className="card">
          <h3>{staff ? 'Work queue' : 'My applications'} ({list.length})</h3>
          <table>
            <thead><tr><th>No.</th><th>Applicant</th><th>Service</th><th>Status</th><th>SLA</th></tr></thead>
            <tbody>
              {list.map((a) => (
                <tr key={a.applicationNumber} onClick={() => setSelected(a.applicationNumber)}
                    className={`clickable ${a.applicationNumber === selected ? 'selected' : ''}`}>
                  <td>{a.applicationNumber}</td><td>{a.applicantName}</td><td>{a.serviceType}</td>
                  <td><StatusBadge status={a.status} /></td>
                  <td>{a.slaBreached ? 'BREACHED' : 'OK'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {detail && (
          <div className="card">
            <h3>{detail.applicationNumber} <StatusBadge status={detail.status} /></h3>
            <p>{detail.applicantName} | {detail.serviceType} | Dept: {detail.departmentCode}</p>
            {detail.remarks && <p>Remarks: {detail.remarks}</p>}

            <h4>Documents</h4>
            {detail.documents.length === 0 && <p>No documents uploaded.</p>}
            {detail.documents.map((d) => (
              <div key={d.id} className="row">
                <span>{d.documentType} - {d.originalName} <StatusBadge status={d.status} />
                  {d.rejectionReason && ` (${d.rejectionReason})`}</span>
                {staff && d.status === 'PENDING' && (
                  <span>
                    <button onClick={() => verifyDoc(d, 'VERIFIED')}>Verify</button>
                    <button onClick={() => verifyDoc(d, 'REJECTED')}>Reject</button>
                  </span>
                )}
              </div>
            ))}

            {staff && detail.status === 'VERIFIED' && (
              <div className="row">
                {canApprove && <button onClick={() => decide('APPROVE')}>Approve and issue</button>}
                <button onClick={() => decide('REJECT')}>Reject application</button>
              </div>
            )}
            {detail.status === 'ISSUED' && (
              <button onClick={() => run(() => serviceApi.download(certNumber(detail)))}>
                Download certificate {certNumber(detail)}
              </button>
            )}

            <h4>Timeline</h4>
            <ul>
              {history.map((h, i) => (
                <li key={i}>{h.from ?? 'START'} → <b>{h.to}</b> by {h.by} ({h.role})
                  {h.comment && ` - ${h.comment}`}</li>
              ))}
            </ul>
          </div>
        )}
      </div>
    </>
  )
}