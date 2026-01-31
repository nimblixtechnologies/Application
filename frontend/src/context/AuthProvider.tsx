import { useEffect, useMemo, useState } from 'react'
import { clearToken, getToken, setToken } from '../lib/storage'
import { decodeJwt } from '../lib/jwt'
import { post } from '../lib/api'
import { AuthContext, type AuthUser, type AuthContextValue } from './auth'

export default function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setTokenState] = useState<string | null>(() => getToken())

  const user = useMemo<AuthUser | null>(() => {
    return token ? decodeJwt<AuthUser>(token) : null
  }, [token])

  useEffect(() => {
    if (token) {
      setToken(token)
    } else {
      clearToken()
    }
  }, [token])

  const login = async (email: string, password: string) => {
    const res = await post<{ token: string }>('/auth/login', { email, password })
    setTokenState(res.token)
  }

  const logout = () => {
    setTokenState(null)
  }

  const value = useMemo<AuthContextValue>(() => ({ user, token, login, logout }), [user, token])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
