import type { Mod } from '../types/mod'

const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || (import.meta.env.DEV ? 'http://localhost:8080' : '')).replace(/\/$/, '')

export async function searchMods(query: string): Promise<Mod[]> {
  const params = new URLSearchParams({
    page: '0',
    query,
    size: '12',
  })
  const response = await fetch(`${apiBaseUrl}/api/mods?${params.toString()}`)

  if (!response.ok) {
    throw new Error(`Mod search failed with status ${response.status}`)
  }

  return (await response.json()) as Mod[]
}
