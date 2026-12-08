import { keycloak } from '../auth/keycloak.js'

// Every request carries the Keycloak access token (refreshed when it is about to expire).
const authHeaders = async () => {
  try {
    await keycloak.updateToken(30)
  } catch {
    keycloak.login()
  }
  return keycloak.token ? { Authorization: `Bearer ${keycloak.token}` } : {}
}

async function request(url, { method = 'GET', body, form } = {}) {
  const headers = await authHeaders()
  let payload
  if (form) payload = form
  else if (body !== undefined) { headers['Content-Type'] = 'application/json'; payload = JSON.stringify(body) }

  const res = await fetch(url, { method, headers, body: payload })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { data = null }

  if (!res.ok) {
    const err = new Error(data?.detail || data?.message || `HTTP ${res.status}`)
    err.fieldErrors = data?.errors || data?.fieldErrors || {}
    err.status = res.status
    throw err
  }
  return data
}

export const CERT_PREFIX = {
  BIRTH_CERTIFICATE: 'BC', DEATH_CERTIFICATE: 'DC', INCOME_CERTIFICATE: 'IC',
  RESIDENCE_CERTIFICATE: 'RC', TRADE_LICENSE: 'TL',
}
// APP-2026-1000 + BIRTH_CERTIFICATE -> BC-2026-1000
export const certNumber = (app) => `${CERT_PREFIX[app.serviceType]}-${app.applicationNumber.slice(4)}`

export const serviceApi = {
  submit:   (data) => request('/api/v1/applications', { method: 'POST', body: data }),
  upload:   (appNo, documentType, file) => {
    const form = new FormData()
    form.append('file', file)
    return request(`/api/v1/applications/${appNo}/documents?documentType=${documentType}`, { method: 'POST', form })
  },
  mine:     () => request('/api/v1/applications/my'),
  queue:    () => request('/api/v1/applications/queue').then((d) => (Array.isArray(d) ? d : d.content)),
  get:      (no) => request(`/api/v1/applications/${no}`),
  history:  (no) => request(`/api/v1/applications/${no}/history`),
  verifyDoc:(id, status, reason) => request(`/api/v1/documents/${id}/verify`, { method: 'PUT', body: { status, reason } }),
  decide:   (no, decision, comment) => request(`/api/v1/applications/${no}/decision`, { method: 'POST', body: { decision, comment } }),
  verifyCert: (num) => request(`/api/v1/certificates/${num}/verify`),
  permits:  (status) => request(`/api/v1/permits?status=${status}`),
  renew:    (num) => request(`/api/v1/permits/${num}/renew`, { method: 'POST' }),

  async download(num) {
    const res = await fetch(`/api/v1/certificates/${num}/download`, { headers: await authHeaders() })
    if (!res.ok) {
      let msg = `HTTP ${res.status}`
      try { const d = await res.json(); msg = d.detail || d.message || msg } catch { /* ignore */ }
      const err = new Error(msg); err.fieldErrors = {}; throw err
    }
    const url = URL.createObjectURL(await res.blob())
    const a = document.createElement('a')
    a.href = url; a.download = `${num}.pdf`; a.click()
    URL.revokeObjectURL(url)
  },
}