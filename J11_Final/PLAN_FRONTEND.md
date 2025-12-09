# J11 Final – Full-Stack Upgrade Plan

Goal: turn `movie-api` into a demo-ready full-stack app with a simple frontend that exercises the existing REST API. Follow steps in order; keep commits small and in English.

## 0) Decisions to lock before coding
- [ ] Theme/brand (e.g., Dumpling House) and cities to feature.
- [ ] Frontend stack: **React + Vite + TypeScript + Ant Design** (simple, good docs). If you prefer Vue, replace with Vue 3 + Vite + Element Plus.
- [ ] API base URL for local dev (default `http://localhost:8080`).

## 1) Backend readiness (quick)
- [ ] Ensure backend runs locally: `mvn test` then `docker compose up --build`.
- [ ] Enable CORS for `http://localhost:5173` (Vite default) and `http://localhost:3000` if using CRA. Add Spring `@Bean CorsConfigurationSource` if needed.
- [ ] Create minimal API tokens or confirm login endpoints work for JWT flow.

## 2) Frontend project bootstrap
- [ ] In `movie-api/frontend/`, scaffold: `npm create vite@latest frontend -- --template react-ts` (or Vue).
- [ ] Add UI library: `npm install antd axios react-router-dom`.
- [ ] Add lint/format: `npm install -D eslint prettier`.
- [ ] Add `.env.local` with `VITE_API_BASE_URL=http://localhost:8080`.

## 3) Project structure
```
movie-api/frontend/
├── src/
│   ├── components/        # Buttons, forms, tables
│   ├── pages/             # Pages: Restaurants, RestaurantDetail, Reservations
│   ├── services/          # API clients (axios)
│   ├── hooks/             # auth/useFetch helpers
│   ├── types/             # DTO typings matching API
│   └── main.tsx
└── package.json
```

## 4) API client layer
- [ ] Create `src/services/api.ts` with axios instance (base URL from env) + interceptors for JWT.
- [ ] Create typed functions: `getRestaurants`, `getRestaurant(id)`, `createReservation`, `getCustomerReservations(id)`, `cancelReservation(id)`, `login`, `register`.

## 5) Auth & state
- [ ] Simple auth store (Context or Zustand) to hold JWT + user info.
- [ ] Persist token in `localStorage`; attach in axios interceptor.
- [ ] Provide login/register page or modal; on success store token.

## 6) Pages (meet bonus deliverables)
- [ ] Restaurants list page: table with name, city, address; loading/error states.
- [ ] Restaurant detail drawer/modal: tables & capacities.
- [ ] Reservation form page/modal: customerId, tableId, date, time, guestCount → POST to API; show success/error.
- [ ] Customer reservations page: list + cancel action (DELETE/POST cancel).
- [ ] Global error + loading indicators.

## 7) Routing & layout
- [ ] Set up `react-router-dom` routes: `/`, `/restaurants/:id`, `/reservations`, `/login`.
- [ ] Add top nav with links; show login/logout based on auth state.

## 8) Styling & UX (only after working)
- [ ] Use Ant Design components (Table, Form, Button, Modal, Spin, Alert).
- [ ] Minimal theming with Ant Design tokens; no heavy custom CSS.

## 9) Integration testing (manual)
- [ ] Run backend (`docker compose up`).
- [ ] Run frontend: `npm install && npm run dev`.
- [ ] Validate flows: list restaurants, view details, login, create reservation, list & cancel reservation, see errors.

## 10) Build & Dockerize frontend (optional but recommended)
- [ ] `npm run build` produces `dist/`.
- [ ] Option A: Serve via `vite preview` during dev.
- [ ] Option B: Add Nginx-based Dockerfile under `frontend/` and extend root `docker-compose.yml` with a `frontend` service proxying to backend.

## 11) Docs & commits
- [ ] Update `movie-api/README.md` with frontend run/build steps.
- [ ] Add screenshots (web/mobile) to `J11_Final/` if desired.
- [ ] Commit each milestone (bootstrap, API client, pages, Docker) with English messages.

## 12) Stretch (only if time)
- [ ] Analytics dashboard via Metabase Docker (from guide).
- [ ] Cloud deploy: backend on Railway, frontend on Vercel; update envs.
- [ ] WeChat mini-program design doc (no code required).

Next step suggestion: confirm stack choice (React+AntD vs Vue+Element) and theme, then proceed with step 2 bootstrap inside `movie-api/frontend/`.

