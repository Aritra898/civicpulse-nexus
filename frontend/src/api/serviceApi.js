let actor = null
export const setActor = (a) => { actor = a }

const authHeaders = () => {
  const h = {}
  if (actor) {
    h['X-User'] = actor.user
    h['X-Roles'] = actor.role
    if (actor.citizenId) h['X-Citizen-Id'] = String(actor.citizenId)
  }
  return h
}

async function request(url, { method = 'GET', body, form } = {}) {
  const headers = authHeaders()
  let payload
  if (form) payload = form
  else if (body !== undefined) { headers['Content-Type'] = 'application/json'; payload = JSON.stringify(body) }

  const res = await fetch(url, { method, headers, body: payload })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { data = null }

  if (!res.ok) {
    const err = new Error(data?.message || `HTTP ${res.status}`)
    err.fieldErrors = data?.fieldErrors || {}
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
  submit:   (data) => request('/api/applications', { method: 'POST', body: data }),
  upload:   (appNo, documentType, file) => {
    const form = new FormData()
    form.append('file', file)
    return request(`/api/applications/${appNo}/documents?documentType=${documentType}`, { method: 'POST', form })
  },
  mine:     () => request('/api/applications/my'),
  queue:    () => request('/api/applications/queue').then((d) => (Array.isArray(d) ? d : d.content)),
  get:      (no) => request(`/api/applications/${no}`),
  history:  (no) => request(`/api/applications/${no}/history`),
  verifyDoc:(id, status, reason) => request(`/api/documents/${id}/verify`, { method: 'PUT', body: { status, reason } }),
  decide:   (no, decision, comment) => request(`/api/applications/${no}/decision`, { method: 'POST', body: { decision, comment } }),
  verifyCert: (num) => request(`/api/certificates/${num}/verify`),
  permits:  (status) => request(`/api/permits?status=${status}`),
  renew:    (num) => request(`/api/permits/${num}/renew`, { method: 'POST' }),

  async download(num) {
    const res = await fetch(`/api/certificates/${num}/download`, { headers: authHeaders() })
    if (!res.ok) {
      let msg = `HTTP ${res.status}`
      try { msg = (await res.json()).message || msg } catch { /* ignore */ }
      const err = new Error(msg); err.fieldErrors = {}; throw err
    }
    const url = URL.createObjectURL(await res.blob())
    const a = document.createElement('a')
    a.href = url; a.download = `${num}.pdf`; a.click()
    URL.revokeObjectURL(url)
  },
}