import { request } from './client'

export function listContacts({ search = '', page = 0, size = 10 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) })
  if (search.trim()) {
    params.set('search', search.trim())
  }
  return request(`/api/contacts?${params}`)
}

export const getContact = (id) => request(`/api/contacts/${id}`)

export const createContact = (payload) =>
  request('/api/contacts', { method: 'POST', body: payload })

export const updateContact = (id, payload) =>
  request(`/api/contacts/${id}`, { method: 'PUT', body: payload })

export const deleteContact = (id) => request(`/api/contacts/${id}`, { method: 'DELETE' })
