import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import * as authApi from '../api/auth'
import { setUnauthorizedHandler, tokenStorage } from '../api/client'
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

  useEffect(() => {
    setUnauthorizedHandler(clearSession)
  }, [clearSession])

  useEffect(() => {
    if (!tokenStorage.get()) {
      return
    }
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