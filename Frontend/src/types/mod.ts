export interface Mod {
  id: string
  externalId?: string
  name: string
  description: string
  iconUrl?: string
  downloads: number
  follows: number
  slug: string
  date_modified?: string
  author?: string
  date_created?: string
  categories: string[]
  project_type?: string
  license?: string
  client_side?: string
  server_side?: string
  score: number
  sourceApi: string
}
