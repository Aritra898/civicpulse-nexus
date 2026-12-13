import { useState } from 'react'
import Dashboard from './components/Dashboard.jsx'
import Citizens from './components/Citizens.jsx'
import Grievances from './components/Grievances.jsx'
import Services from './components/Services.jsx'          // add with the other imports
import WelfareHome from './welfare/WelfareHome.jsx'
import BudgetDashboard from './budget/BudgetDashboard.jsx'
import { keycloak } from './auth/keycloak.js'

const MENU = [
  { key: 'dashboard', label: 'Dashboard' },
  { key: 'citizens',   label: 'Citizens' },
  { key: 'grievances', label: 'Grievances' },
  { key: 'services', label: 'Services' },
  { key: 'welfare',  label: 'Welfare' },
  { key: 'budget',   label: 'Budget' },
  { key: 'reports',  label: 'Reports (M4)',  disabled: true },
]

export default function App() {
  const [page, setPage] = useState('dashboard')
  const [focusId, setFocusId] = useState(null)

  const openGrievance = (id) => { setFocusId(id); setPage('grievances') }

  return (
    <div className="app">
      <header className="topbar">
        <span className="brand">CivicPulse Nexus</span>
       <span className="title">Milestones 1 to 3: Citizen, Grievance, Certificate &amp; Permit Management,welfare and budget management</span>
        <span className="user">
   {keycloak.tokenParsed?.name || keycloak.tokenParsed?.preferred_username} |{' '}
     <a href="#" onClick={(e) => { e.preventDefault(); keycloak.logout({ redirectUri: window.location.origin + '/' }) }}>Logout</a>
     </span>
      </header>

      <div className="body">
        <nav className="sidebar">
          {MENU.map((m) => (
            <button
              key={m.key}
              disabled={m.disabled}
              className={page === m.key ? 'active' : ''}
              onClick={() => setPage(m.key)}
            >
              {m.label}
            </button>
          ))}
        </nav>

        <main className="content">
          {page === 'dashboard' && <Dashboard onOpen={openGrievance} />}
          {page === 'citizens' && <Citizens />}
          {page === 'grievances' && <Grievances focusId={focusId} />}
           {page === 'services' && <Services />} 
          {page === 'welfare' && <WelfareHome />}
          {page === 'budget' && <BudgetDashboard />}
        </main>
      </div>
    </div>
  )
}