# ModPulse Frontend

A Vite, React, and TypeScript frontend for discovering and comparing Minecraft mods.

## Local development

1. Start the Spring Boot backend on port `8080`.
2. From this folder, run `npm run dev`.
3. Open `http://localhost:3000`.

The frontend uses `VITE_API_BASE_URL` when set and otherwise connects to
`http://localhost:8080`. Copy `.env.example` to `.env.local` to override it.

## Structure

- `src/components` contains focused interface components.
- `src/hooks` owns reusable React state and data-loading behavior.
- `src/services` contains backend API calls.
- `src/types` mirrors backend response shapes.
- `src/data` contains clearly labeled preview content used before a live search.
