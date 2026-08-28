import { AlertCircle, SearchX } from 'lucide-react'
import type { Mod } from '../types/mod'
import { ModCard } from './ModCard'

interface ModGridProps {
  error: string | null
  isLoading: boolean
  mods: Mod[]
  onRetry: () => void
}

export function ModGrid({ error, isLoading, mods, onRetry }: ModGridProps) {
  if (isLoading) {
    return (
      <div className="state-panel" role="status">
        <div className="state-panel__content">
          <div className="loading-spinner" aria-hidden="true" />
          <h3>Scanning the catalog</h3>
          <p>Pulling together the strongest matches for your search.</p>
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="state-panel" role="alert">
        <div className="state-panel__content">
          <AlertCircle size={28} color="var(--ocean-600)" aria-hidden="true" />
          <h3>We couldn’t reach the catalog</h3>
          <p>{error}</p>
          <button type="button" onClick={onRetry}>
            Try again
          </button>
        </div>
      </div>
    )
  }

  if (mods.length === 0) {
    return (
      <div className="state-panel">
        <div className="state-panel__content">
          <SearchX size={28} color="var(--ocean-600)" aria-hidden="true" />
          <h3>No matches yet</h3>
          <p>Try a broader title, category, or creator name.</p>
        </div>
      </div>
    )
  }

  return (
    <div className="mod-grid">
      {mods.map((mod) => (
        <ModCard key={mod.id || mod.externalId || mod.slug} mod={mod} />
      ))}
    </div>
  )
}
