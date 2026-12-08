import { useState } from 'react'
import { keycloak } from '../auth/keycloak.js'
import ApplyService from './ApplyService.jsx'
import Applications from './Applications.jsx'
import Permits from './Permits.jsx'
import VerifyCertificate from './VerifyCertificate.jsx'

const ROLE_ORDER = ['ADMIN', 'COMMISSIONER', 'OFFICER', 'CITIZEN']

// Who is logged in, read from the Keycloak token.
function currentActor() {
  const t = keycloak.tokenParsed || {}
  const roles = t.realm_access?.roles || []
  const role = ROLE_ORDER.find((r) => roles.includes(r)) || 'CITIZEN'
  return {
    user: t.preferred_username,
    role,
    citizenId: t.citizen_id ?? null,
    name: t.name || t.preferred_username,
  }
}

export default function Services() {
  const [tab, setTab] = useState('apply')
  const actor = currentActor()
  const isCitizen = actor.role === 'CITIZEN'

  const tabs = isCitizen
    ? [['apply', 'Apply'], ['apps', 'My Applications'], ['verify', 'Verify Certificate']]
    : [['apps', 'Officer Queue'], ['permits', 'Permits'], ['verify', 'Verify Certificate']]
  const current = tabs.some(([k]) => k === tab) ? tab : tabs[0][0]

  return (
    <>
      <h1>Certificate &amp; Permit Services</h1>
      <div className="card row">
        <span>Logged in as <b>{actor.name}</b> ({actor.role})&nbsp;</span>
        <span>
          {tabs.map(([k, label]) => (
            <button key={k} className={current === k ? 'active' : ''} onClick={() => setTab(k)}>{label}</button>
          ))}
        </span>
      </div>

      <div key={actor.user + current}>
        {current === 'apply' && <ApplyService actor={actor} onDone={() => setTab('apps')} />}
        {current === 'apps' && <Applications actor={actor} />}
        {current === 'permits' && <Permits />}
        {current === 'verify' && <VerifyCertificate />}
      </div>
    </>
  )
}