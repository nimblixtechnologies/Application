import { useAuth } from '../context/auth'
import { Button } from '../components/ui/Button'

export default function Dashboard() {
  const { user, logout } = useAuth()
  return (
    <div className="min-h-screen bg-gray-50 text-gray-900">
      <header className="border-b bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-4">
          <h1 className="text-xl font-semibold">Dashboard</h1>
          <div className="space-x-2">
            <span className="text-sm text-gray-600">{user?.name ?? user?.sub}</span>
            <Button variant="secondary" onClick={logout}>Logout</Button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-6 py-10">
        <div className="rounded-lg border bg-white p-6 shadow-sm">
          <p className="text-sm text-gray-700">Role: <span className="font-mono">{user?.role ?? 'Unknown'}</span></p>
          <p className="text-sm text-gray-700">Tenant: <span className="font-mono">{user?.tenantId ?? '-'}</span></p>
        </div>
      </main>
    </div>
  )
}
