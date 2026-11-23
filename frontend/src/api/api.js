async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const text = await res.text()
  const data = text ? JSON.parse(text) : null

  if (!res.ok) {
    const err = new Error(data?.message || `HTTP ${res.status}`)
    err.fieldErrors = data?.fieldErrors || {}
    err.status = res.status
    throw err
  }
  return data
}

const post = (url, body) => request(url, { method: 'POST', body: JSON.stringify(body ?? {}) })
const patch = (url, body) => request(url, { method: 'PATCH', body: JSON.stringify(body) })

export const citizenApi = {
  list:     (name) => request(`/api/citizens${name ? `?name=${encodeURIComponent(name)}` : ''}`),
  get:      (id) => request(`/api/citizens/${id}`),
  register: (data) => post('/api/citizens', data),
}

export const grievanceApi = {
  list:     (status) => request(`/api/grievances${status ? `?status=${status}` : ''}`),
  get:      (id) => request(`/api/grievances/${id}`),
  meta:     () => request('/api/grievances/meta'),
  history:  (id) => request(`/api/grievances/${id}/history`),
  register: (data) => post('/api/grievances', data),
  assign:   (id, data) => post(`/api/grievances/${id}/assign`, data),
  status:   (id, data) => patch(`/api/grievances/${id}/status`, data),
  escalate: (id, reason) => post(`/api/grievances/${id}/escalate`, { reason }),
  simulateBreach: (id) => post(`/api/grievances/${id}/simulate-breach`),
}

export const dashboardApi = {
  summary: () => request('/api/dashboard/summary'),
}