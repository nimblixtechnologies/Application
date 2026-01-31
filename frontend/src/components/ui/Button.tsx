import type { PropsWithChildren } from 'react'

type Props = PropsWithChildren<{
  variant?: 'primary' | 'secondary'
  className?: string
  onClick?: () => void
}>

export function Button({ variant = 'primary', className = '', onClick, children }: Props) {
  const base = 'inline-flex items-center justify-center rounded-md px-4 py-2 text-sm font-medium transition-colors'
  const styles =
    variant === 'primary'
      ? 'bg-blue-600 text-white hover:bg-blue-700'
      : 'bg-gray-200 text-gray-900 hover:bg-gray-300'
  return (
    <button className={`${base} ${styles} ${className}`} onClick={onClick}>
      {children}
    </button>
  )
}
