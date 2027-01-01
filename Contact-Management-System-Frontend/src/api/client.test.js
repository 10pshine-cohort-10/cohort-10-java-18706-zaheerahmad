import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, request, setUnauthorizedHandler, tokenStorage } from './client'

function jsonResponse(status, body) {
  return new Response(body === undefined ? null : JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

function mockFetch(response) {
  const fetchMock = vi.fn().mockResolvedValue(response)
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

afterEach(() => {
  vi.unstubAllGlobals()
  localStorage.clear()
  setUnauthorizedHandler(() => {})
})

describe('request', () => {
  it('sends the bearer token and returns the parsed body', async () => {
    tokenStorage.set('abc')
    const fetchMock = mockFetch(jsonResponse(200, { id: 1 }))

    const result = await request('/api/contacts')

    expect(result).toEqual({ id: 1 })
    expect(fetchMock.mock.calls[0][1].headers.Authorization).toBe('Bearer abc')
  })

  it('omits the token when auth is false', async () => {
    tokenStorage.set('abc')
    const fetchMock = mockFetch(jsonResponse(200, {}))

    await request('/api/auth/login', { method: 'POST', body: { a: 1 }, auth: false })

    const { headers, body } = fetchMock.mock.calls[0][1]
    expect(headers.Authorization).toBeUndefined()
    expect(headers['Content-Type']).toBe('application/json')
    expect(body).toBe('{"a":1}')
  })

  it('returns null for 204 responses', async () => {
    mockFetch(new Response(null, { status: 204 }))

    expect(await request('/api/contacts/1', { method: 'DELETE' })).toBeNull()
  })

  it('rejects with an ApiError carrying the message and field errors', async () => {
    mockFetch(
      jsonResponse(400, {
        message: 'Validation failed',
        fieldErrors: { firstName: 'must not be blank' },
      }),
    )

    const promise = request('/api/contacts')

    await expect(promise).rejects.toBeInstanceOf(ApiError)
    await expect(promise).rejects.toMatchObject({
      status: 400,
      message: 'Validation failed',
      fieldErrors: { firstName: 'must not be blank' },
    })
  })

  it('rejects with status 0 on a network failure', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('offline')))

    const promise = request('/api/contacts')

    await expect(promise).rejects.toBeInstanceOf(ApiError)
    await expect(promise).rejects.toMatchObject({ status: 0 })
  })

  it('clears the token and notifies on 401 for an authenticated request', async () => {
    tokenStorage.set('abc')
    const onUnauthorized = vi.fn()
    setUnauthorizedHandler(onUnauthorized)
    mockFetch(new Response(null, { status: 401 }))

    await expect(request('/api/contacts')).rejects.toMatchObject({
      status: 401,
      message: 'Your session has expired. Please log in again.',
    })

    expect(tokenStorage.get()).toBeNull()
    expect(onUnauthorized).toHaveBeenCalledTimes(1)
  })

  it('does not log out when a login attempt returns 401', async () => {
    tokenStorage.set('abc')
    const onUnauthorized = vi.fn()
    setUnauthorizedHandler(onUnauthorized)
    mockFetch(jsonResponse(401, { message: 'Invalid credentials' }))

    await expect(
      request('/api/auth/login', { method: 'POST', body: {}, auth: false }),
    ).rejects.toMatchObject({ status: 401, message: 'Invalid credentials' })

    expect(tokenStorage.get()).toBe('abc')
    expect(onUnauthorized).not.toHaveBeenCalled()
  })
})
