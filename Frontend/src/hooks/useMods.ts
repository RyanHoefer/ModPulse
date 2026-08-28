import { useCallback, useState } from 'react'
import { featuredMods } from '../data/featuredMods'
import { searchMods } from '../services/modApi'
import type { Mod } from '../types/mod'

type LoadStatus = 'idle' | 'loading' | 'success' | 'error'
type DataMode = 'preview' | 'live'

interface UseModsResult {
  error: string | null
  mode: DataMode
  mods: Mod[]
  search: (query: string) => Promise<void>
  status: LoadStatus
}

export function useMods(): UseModsResult {
  const [mods, setMods] = useState<Mod[]>(featuredMods)
  const [status, setStatus] = useState<LoadStatus>('idle')
  const [mode, setMode] = useState<DataMode>('preview')
  const [error, setError] = useState<string | null>(null)

  const search = useCallback(async (rawQuery: string) => {
    const query = rawQuery.trim()

    if (!query) {
      setMods(featuredMods)
      setMode('preview')
      setStatus('idle')
      setError(null)
      return
    }

    setStatus('loading')
    setMode('live')
    setError(null)

    try {
      const results = await searchMods(query)
      setMods(results)
      setStatus('success')
    } catch {
      setMods([])
      setStatus('error')
      setError('Make sure the ModPulse backend is running on port 8080, then try again.')
    }
  }, [])

  return { error, mode, mods, search, status }
}
