import { createContext, useContext } from 'react'

type Role = 'ADMIN' | 'HR' | 'EMPLOYEE'

export type AuthUser = {
  sub?: string
  name?: string
  role?: Role
  tenantId?: string
}

export type AuthContextValue = {
  user: AuthUser | null
  token: string | null
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
