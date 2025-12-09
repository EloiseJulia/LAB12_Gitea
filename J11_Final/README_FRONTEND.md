# J11 Final – Frontend Execution Plan (Fast Path)

This file locks choices and lists the concrete steps to evolve `lab12_-gitea/movie-api` into a working full-stack demo with minimal overhead.

## Locked choices (opted for speed and clarity)
- Theme: **Dumpling House** (multi-city chain).
- Frontend stack: **React + Vite + TypeScript + Ant Design**.
- UI library: **Ant Design** (fast to wire, great docs).
- Package manager: **npm**.
- Dev ports: backend `8080`, frontend `5173` (Vite).
- API base URL (dev): `http://localhost:8080`.

## Work plan (do in order)
1) Backend CORS check  
   - Allow origins `http://localhost:5173` (and `http://localhost:3000` as fallback). Add Spring `CorsConfigurationSource` bean if not already open.
   - Verify `mvn test` passes; `docker compose up --build` still OK.

2) Scaffold frontend  
   - Path: `movie-api/frontend/`  
   - Commands:  
     ```
     cd movie-api
     npm create vite@latest frontend -- --template react-ts
     cd frontend
     npm install
     npm install antd axios react-router-dom
     npm install -D eslint prettier
     ```
   - Env: create `.env.local` with `VITE_API_BASE_URL=http://localhost:8080`.

3) Project structure  
   ```
   src/
   ├── components/        # UI pieces (tables, forms, layout)
   ├── pages/             # Restaurants, RestaurantDetail, Reservations, Auth
   ├── services/          # axios instance + API functions
   ├── hooks/             # auth/useFetch helpers
   ├── types/             # DTO types aligned to API
   └── main.tsx
   ```

4) API layer (axios)  
   - `services/api.ts`: axios instance with baseURL from env, interceptors attach JWT from localStorage.  
   - Functions: `login`, `register`, `getRestaurants`, `getRestaurant(id)`, `createReservation`, `getCustomerReservations(id)`, `cancelReservation(id)`.

5) Auth state  
   - Simple Context to store `token` + `user` (from login/register).  
   - Persist token to localStorage; restore on load.

6) Pages to deliver (bonus checklist coverage)  
   - Restaurants list page: table with name/city/address; loading/error states.  
   - Restaurant detail modal/drawer: tables & capacities.  
   - Reservation form modal/page: fields `customerId, tableId, date, time, guestCount` → POST.  
   - Customer reservations page: list + cancel action.  
   - Global error + loading indicators.

7) Routing & layout  
   - `react-router-dom`: `/`, `/restaurants/:id`, `/reservations`, `/login`.  
   - Top nav shows login/logout; wrap routes with AuthProvider.

8) Manual validation  
   - Backend up (`docker compose up`).  
   - Frontend: `npm run dev`.  
   - Verify flows: list restaurants → view detail → login/register → create reservation → see my reservations → cancel → see errors on failure.

9) Optional: Dockerize frontend  
   - Build: `npm run build` → `dist/`.  
   - Nginx Dockerfile in `frontend/`; extend root `docker-compose.yml` with `frontend` service proxying to backend.

10) Documentation updates  
   - Update `movie-api/README.md` with frontend run/build steps.  
   - Add screenshots (web/mobile) under `J11_Final/` if needed.

## Next immediate action
If you agree with these choices, I will:
1) Add/confirm CORS config in backend for `localhost:5173`.  
2) Scaffold `movie-api/frontend` with Vite React TS + Ant Design and commit the bootstrap.  
3) Implement API layer + auth context + required pages, committing in small steps.

