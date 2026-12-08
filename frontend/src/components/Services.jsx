import { useState } from 'react'
import { setActor } from '../api/serviceApi.js'
import ApplyService from './ApplyService.jsx'
import Applications from './Applications.jsx'
import Permits from './Permits.jsx'
import VerifyCertificate from './VerifyCertificate.jsx'

const ACTORS = [
  { label: 'kiran Roy (Citizen)', user: 'kiran', role: 'CITIZEN', citizenId: 4, name: 'kiran Roy' },  
  { label: 'Aritra Roy (Citizen)',  user: 'aritra',         role: 'CITIZEN',      citizenId: 3, name: 'Aritra Roy' },
  { label: 'Priya Sharma (Citizen)',  user: 'priya',         role: 'CITIZEN',      citizenId: 2, name: 'Priya Sharma' },
  { label: 'Ramesh Kumar (Citizen)',  user: 'ramesh',        role: 'CITIZEN',      citizenId: 1, name: 'Ramesh Kumar' },
  { label: 'officer1 (Officer)',      user: 'officer1',      role: 'OFFICER' },
  { label: 'commissioner1 (Commissioner)', user: 'commissioner1', role: 'COMMISSIONER' },
]

export default function Services() {
  const [idx, setIdx] = useState(0)
  const [tab, setTab] = useState('apply')
  const actor = ACTORS[idx]
  setActor(actor)   // set before children render so their requests carry the right headers
  const isCitizen = actor.role === 'CITIZEN'

    const tabs = isCitizen
    ? [['apply', 'Apply'], ['apps', 'My Applications'], ['verify', 'Verify Certificate']]
    : [['apps', 'Officer Queue'], ['permits', 'Permits'], ['verify', 'Verify Certificate']]
  const current = tabs.some(([k]) => k === tab) ? tab : tabs[0][0]

  return (
    <>
      <h1>Certificate &amp; Permit Services</h1>
      <div className="card row">
        <label>Acting as&nbsp;
          <select value={idx} onChange={(e) => setIdx(Number(e.target.value))}>
            {ACTORS.map((a, i) => <option key={a.user} value={i}>{a.label}</option>)}
          </select>
        </label>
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