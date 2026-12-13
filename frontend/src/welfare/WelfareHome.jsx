import { useState } from 'react'
import SchemeList from './SchemeList.jsx'
import EnrollForm from './EnrollForm.jsx'
import BeneficiaryTable from './BeneficiaryTable.jsx'
import Disbursements from './Disbursements.jsx'

const TABS = [
  ['enroll', 'Eligibility and Enrollment'],
  ['people', 'Beneficiaries'],
  ['pay', 'Fund Disbursement'],
]

export default function WelfareHome() {
  const [schemeId, setSchemeId] = useState(null)
  const [tab, setTab] = useState('enroll')
  const [refresh, setRefresh] = useState(0)

  return (
    <>
      <h1>Welfare Schemes</h1>
      <SchemeList selectedId={schemeId} onSelect={setSchemeId} refreshKey={refresh} />

      {!schemeId && <p className="muted">Click a scheme card to manage it.</p>}
      {schemeId && (
        <>
          <div className="card row">
            <span>Scheme #{schemeId}&nbsp;</span>
            <span>
              {TABS.map(([k, label]) => (
                <button key={k} className={tab === k ? '' : 'secondary'} onClick={() => setTab(k)}>{label}</button>
              ))}
            </span>
          </div>
          <div key={`${schemeId}-${tab}`}>
            {tab === 'enroll' && <EnrollForm schemeId={schemeId} onEnrolled={() => setRefresh((r) => r + 1)} />}
            {tab === 'people' && <BeneficiaryTable schemeId={schemeId} refreshKey={refresh} />}
            {tab === 'pay' && <Disbursements schemeId={schemeId} />}
          </div>
        </>
      )}
    </>
  )
}