import { useState } from 'react'
import { Footer } from './components/Footer'
import { Header } from './components/Header'
import { Hero } from './components/Hero'
import { ModGrid } from './components/ModGrid'
import { SearchBar } from './components/SearchBar'
import { useMods } from './hooks/useMods'
import './App.css'

const quickSearches = ['Performance', 'Shaders', 'Adventure', 'Technology']

function App() {
  const [searchValue, setSearchValue] = useState('')
  const { error, mode, mods, search, status } = useMods()

  const handleSearch = (query: string) => {
    setSearchValue(query)
    void search(query)
  }

  const resultTitle = mode === 'preview' ? 'A first look at ModPulse' : 'Search results'
  const resultCopy =
    mode === 'preview'
      ? 'Preview cards show how live results from your backend will be presented.'
      : `${mods.length} ${mods.length === 1 ? 'mod' : 'mods'} found for “${searchValue.trim()}”`

  return (
    <div className="app-shell">
      <Header />

      <main>
        <Hero />

        <section className="search-section" aria-label="Search mods">
          <SearchBar
            isLoading={status === 'loading'}
            onSearch={handleSearch}
            onValueChange={setSearchValue}
            value={searchValue}
          />

          <div className="quick-searches" aria-label="Popular searches">
            <span>Try</span>
            {quickSearches.map((label) => (
              <button key={label} type="button" onClick={() => handleSearch(label)}>
                {label}
              </button>
            ))}
          </div>
        </section>

        <section className="results-section" id="discover" aria-labelledby="results-title">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Discover</p>
              <h2 id="results-title">{resultTitle}</h2>
              <p>{resultCopy}</p>
            </div>
            {mode === 'preview' && <span className="preview-badge">UI preview</span>}
          </div>

          <ModGrid
            error={error}
            isLoading={status === 'loading'}
            mods={mods}
            onRetry={() => handleSearch(searchValue)}
          />
        </section>

        <section className="about-section" id="about" aria-labelledby="about-title">
          <p className="eyebrow">One clear signal</p>
          <h2 id="about-title">Compare mods without the noise.</h2>
          <p>
            ModPulse brings source, popularity, compatibility, and quality signals into one calm,
            consistent view.
          </p>
        </section>
      </main>

      <Footer />
    </div>
  )
}

export default App
