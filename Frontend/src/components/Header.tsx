import { Activity } from 'lucide-react'

export function Header() {
  return (
    <header className="site-header">
      <a className="brand" href="#top" aria-label="ModPulse home">
        <span className="brand__mark" aria-hidden="true">
          <Activity size={19} strokeWidth={2.4} />
        </span>
        <span>ModPulse</span>
      </a>

      <nav className="site-nav" aria-label="Primary navigation">
        <a href="#discover">Discover</a>
        <a href="#about">About</a>
      </nav>
    </header>
  )
}
