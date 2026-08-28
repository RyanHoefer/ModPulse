import type { FormEvent } from 'react'
import { Search } from 'lucide-react'

interface SearchBarProps {
  isLoading: boolean
  onSearch: (query: string) => void
  onValueChange: (value: string) => void
  value: string
}

export function SearchBar({ isLoading, onSearch, onValueChange, value }: SearchBarProps) {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    onSearch(value)
  }

  return (
    <form className="search-form" onSubmit={handleSubmit}>
      <label className="search-form__field">
        <Search size={20} strokeWidth={2} aria-hidden="true" />
        <span hidden>Search mods</span>
        <input
          autoComplete="off"
          name="query"
          onChange={(event) => onValueChange(event.target.value)}
          placeholder="Search mods, categories, or creators"
          type="search"
          value={value}
        />
      </label>
      <button className="search-form__submit" disabled={isLoading} type="submit">
        {isLoading ? 'Searching' : 'Search'}
      </button>
    </form>
  )
}
