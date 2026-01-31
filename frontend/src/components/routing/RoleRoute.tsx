import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../../context/auth'

type Props = {
  allowed: Array<'ADMIN' | 'HR' | 'EMPLOYEE'>
}

export default function RoleRoute({ allowed }: Props) {
  const { user } = useAuth()
  if (!user?.role || !allowed.includes(user.role)) {
    return <Navigate to="/dashboard" replace />
  }
  return <Outlet />
}
