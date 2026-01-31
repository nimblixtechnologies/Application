function base64UrlDecode(input: string): string {
  const pad = '==='.slice((input.length + 3) % 4)
  const base64 = input.replace(/-/g, '+').replace(/_/g, '/') + pad
  try {
    return atob(base64)
  } catch {
    return ''
  }
}

export function decodeJwt<T = unknown>(token: string): T | null {
  const parts = token.split('.')
  if (parts.length < 2) return null
  const json = base64UrlDecode(parts[1])
  try {
    return JSON.parse(json) as T
  } catch {
    return null
  }
}
