import { Button } from '../components/ui/Button'

export default function Home() {
  return (
    <div className="min-h-screen bg-gray-50 text-gray-900">
      <header className="border-b bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-4">
          <h1 className="text-xl font-semibold">HR SaaS</h1>
          <div className="space-x-2">
            <Button>Get Started</Button>
            <Button variant="secondary">Docs</Button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-6 py-10">
        <h2 className="mb-4 text-3xl font-bold">Welcome</h2>
        <p className="mb-6 text-gray-700">This is a React + Vite + TypeScript app with Tailwind CSS v4.</p>
        <div className="rounded-lg border bg-white p-6 shadow-sm">
          <p className="text-sm text-gray-600">API URL: <span className="font-mono">{import.meta.env.VITE_API_URL}</span></p>
        </div>
      </main>
    </div>
  )
}
