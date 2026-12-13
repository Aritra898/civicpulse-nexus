import { keycloak } from '../auth/keycloak.js'

const BASE = 'http://localhost:8080' // the API gateway

const authHeaders = async () => {
  try { await keycloak.updateToken(30) } catch { keycloak.login() }
  return keycloak.token ? { Authorization: `Bearer ${keycloak.token}` } : {}
}

async function request(path, { method = 'GET', body } = {}) {
  const headers = await authHeaders()
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { data = null }

  if (!res.ok) {
    let msg = data?.detail || data?.message
    if (!msg && res.status === 403) msg = 'You do not have permission for this action (403)'
    if (!msg && res.status === 401) msg = 'Session expired, please log in again (401)'
    const err = new Error(msg || `HTTP ${res.status}`)
    err.status = res.status
    throw err
  }
  return data
}

export const hasRole = (...roles) => roles.some((r) => keycloak.hasRealmRole(r))

export const welfareApi = {
  schemes: () => request('/api/welfare/schemes'),
  summary: (id) => request(`/api/welfare/schemes/${id}/summary`),
  eligibility: (id, body) => request(`/api/welfare/schemes/${id}/eligibility`, { method: 'POST', body }),
  enroll: (id, body) => request(`/api/welfare/schemes/${id}/enroll`, { method: 'POST', body }),
  beneficiaries: (schemeId, page = 0, status = '') =>
    request(`/api/welfare/beneficiaries?schemeId=${schemeId}&page=${page}&size=10${status ? `&status=${status}` : ''}`),
  activate: (id) => request(`/api/welfare/beneficiaries/${id}/activate`, { method: 'PUT' }),
  suspend: (id) => request(`/api/welfare/beneficiaries/${id}/suspend`, { method: 'PUT' }),
  compliance: (body) => request('/api/welfare/disbursements/compliance', { method: 'POST', body }),
  createDisbursement: (body) => request('/api/welfare/disbursements', { method: 'POST', body }),
  approve: (id) => request(`/api/welfare/disbursements/${id}/approve`, { method: 'PUT' }),
  disbursements: (schemeId) => request(`/api/welfare/disbursements?schemeId=${schemeId}`),
}

export const budgetApi = {
  report: (fiscalYear = '2026-27') => request(`/api/budgets/report?fiscalYear=${fiscalYear}`),
  expenses: (id) => request(`/api/budgets/${id}/expenses`),
  categories: (id) => request(`/api/budgets/${id}/categories`),
}