import { Download, Heart, Sparkles } from 'lucide-react'
import { useState } from 'react'
import type { Mod } from '../types/mod'

interface ModCardProps {
  mod: Mod
}

const compactNumber = new Intl.NumberFormat('en', {
  notation: 'compact',
  maximumFractionDigits: 1,
})

export function ModCard({ mod }: ModCardProps) {
  const [imageFailed, setImageFailed] = useState(false)
  const showImage = Boolean(mod.iconUrl) && !imageFailed

  return (
    <article className="mod-card">
      <div className="mod-card__top">
        {showImage ? (
          <img
            className="mod-card__icon"
            src={mod.iconUrl}
            alt=""
            onError={() => setImageFailed(true)}
          />
        ) : (
          <span className="mod-card__fallback" aria-hidden="true">
            {mod.name.charAt(0).toUpperCase()}
          </span>
        )}

        <span className="score-badge" title="ModPulse score">
          <Sparkles size={13} aria-hidden="true" />
          {mod.score}
        </span>
      </div>

      <h3>{mod.name}</h3>
      <p className="mod-card__author">by {mod.author || 'Community creator'}</p>
      <p className="mod-card__description">{mod.description || 'No description is available yet.'}</p>

      <div className="mod-card__categories" aria-label="Categories">
        {(mod.categories ?? []).slice(0, 3).map((category) => (
          <span key={category}>{category}</span>
        ))}
      </div>

      <div className="mod-card__stats">
        <span title="Downloads">
          <Download size={14} aria-hidden="true" />
          {compactNumber.format(mod.downloads ?? 0)}
        </span>
        <span title="Followers">
          <Heart size={14} aria-hidden="true" />
          {compactNumber.format(mod.follows ?? 0)}
        </span>
        <span className="mod-card__source">{mod.sourceApi || 'Unknown'}</span>
      </div>
    </article>
  )
}
