import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import * as authApi from '../api/auth'
import { TOKEN_KEY, setUnauthorizedHandler, tokenStorage } from '../api/client'
import { AuthContext } from './AuthContext'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(() => Boolean(tokenStorage.get()))
  const sessionGeneration = useRef(0)

  const clearSession = useCallback(() => {
    sessionGeneration.current += 1
    tokenStorage.clear()
    setUser(null)
  }, [])

  // Loads the user that owns the stored token. A result is ignored if the session
  // changed (login, logout, another tab) while the request was in flight.
  const loadSession = useCallback(() => {
    const generation = sessionGeneration.current
    const isCurrent = () => sessionGeneration.current === generation

    authApi
      .getMe()
      .then((me) => {
        if (isCurrent()) setUser(me)
      })
      .catch(() => {
        if (isCurrent()) clearSession()
      })
      .finally(() => {
        if (isCurrent()) setLoading(false)
      })
  }, [clearSession])

  useEffect(() => {
    setUnauthorizedHandler(clearSession)
  }, [clearSession])

  useEffect(() => {
    if (tokenStorage.get()) {
      loadSession()
    }
  }, [loadSession])

  // The token lives in localStorage, which all tabs share. When another tab logs in,
  // logs out or switches account, this tab follows so it never shows one account
  // while sending requests as another.
  useEffect(() => {
    function handleStorage(event) {
      if (event.key !== null && event.key !== TOKEN_KEY) {
        return
      }
      sessionGeneration.current += 1
      if (!tokenStorage.get()) {
        setUser(null)
        setLoading(false)
        return
      }
      setLoading(true)
      loadSession()
    }

    window.addEventListener('storage', handleStorage)
    return () => window.removeEventListener('storage', handleStorage)
  }, [loadSession])

  const applySession = useCallback((response) => {
    sessionGeneration.current += 1
    tokenStorage.set(response.accessToken)
    setUser(response.user)
    setLoading(false)
    return response.user
  }, [])

  const login = useCallback(
    async (payload) => applySession(await authApi.login(payload)),
    [applySession],
  )

  const register = useCallback(
    async (payload) => applySession(await authApi.register(payload)),
    [applySession],
  )

  const value = useMemo(
    () => ({ user, loading, login, register, logout: clearSession }),
    [user, loading, login, register, clearSession],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
