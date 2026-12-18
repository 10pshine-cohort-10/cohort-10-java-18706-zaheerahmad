import { request } from './client'

export const register = (payload) =>
  request('/api/auth/register', { method: 'POST', body: payload, auth: false })

export const login = (payload) =>
  request('/api/auth/login', { method: 'POST', body: payload, auth: false })

export const getMe = () => request('/api/auth/me')

export const changePassword = (payload) =>
  request('/api/auth/change-password', { method: 'POST', body: payload })
