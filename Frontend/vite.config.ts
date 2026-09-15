import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode, command }) => {
  const env = loadEnv(mode, process.cwd(), '')
  if (command === 'build') {
    let apiUrl: URL
    try { apiUrl = new URL(env.VITE_API_BASE_URL) }
    catch { throw new Error('Set VITE_API_BASE_URL to the production HTTPS backend origin before building.') }
    if (apiUrl.protocol !== 'https:' || apiUrl.username || apiUrl.password || apiUrl.pathname !== '/' || apiUrl.search || apiUrl.hash) {
      throw new Error('VITE_API_BASE_URL must be an HTTPS origin without credentials, a path, query, or fragment.')
    }
  }
  return {
    plugins: [react()],
    server: { port: 3000 },
  }
})
