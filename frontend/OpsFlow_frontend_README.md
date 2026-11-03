# OpsFlow — Frontend

React and TypeScript client for OpsFlow, an internal incident management platform. The interface supports authentication, workspace navigation, incident reporting, team workflows, and administration according to the logged-in user's role.

[← Project overview](../README.md) · [Backend documentation](../backend/README.md)

## Stack

- **React 19** with functional components and hooks
- **TypeScript 6** for typed application code
- **Vite 8** for development and production builds
- **React Router 7** for client-side routing
- **Tailwind CSS 4** and application styles for the UI
- **ESLint** for code quality checks

## Features and navigation

- Signup and login against OpsFlow's authentication API
- Protected profile and authenticated workspace screens
- Workspace and incident dashboards
- Incident reporting and agent resolution views
- Team and operational service management screens
- Workspace administration and platform administration interfaces
- Role-aware route rendering for visitors, employees, agents, workspace administrators, and platform administrators

The React application obtains a JWT from the backend, stores it in browser `localStorage`, and sends it in the `Authorization` header for protected API calls. On load, it fetches the authenticated profile to determine which screens to show. Backend authorization remains the source of truth: hiding a frontend route is not a security boundary.

## Project organization

```text
frontend/
├── public/                    # Static assets and icons
├── src/
│   ├── components/            # Screens, auth, and domain UI
│   │   ├── AuthContext.tsx
│   │   ├── Login.tsx
│   │   ├── Signup.tsx
│   │   ├── Profile.tsx
│   │   ├── IncidentPanel.tsx
│   │   ├── WorkspacePanel.tsx
│   │   ├── WorkspaceAdminPanel.tsx
│   │   └── ...
│   ├── config.ts               # API origin from Vite environment
│   ├── App.tsx                 # Routes and profile loading
│   └── main.tsx                # React entry point
├── package.json
├── vite.config.ts
└── README.md
```

## Run locally

### Requirements

Node.js **22** and npm. The Spring Boot API must also be running, normally on `http://localhost:8080`.

```bash
cd frontend
npm ci
npm run dev
```

Open the local URL printed by Vite, normally `http://localhost:5173`.

### API configuration

The API base URL is defined in `src/config.ts`:

```ts
export const API_BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080"
```

To override it locally, create `frontend/.env.local`:

```dotenv
VITE_API_URL=http://localhost:8080
```

**Do not include a trailing slash.** Components append paths such as `/api/auth/signup`, so a value ending in `/` creates `//api/...` requests.

Vite exposes `VITE_` variables in the client bundle. Never place passwords, private keys, or backend-only secrets in `VITE_*` variables.

## Commands

| Command | Purpose |
| --- | --- |
| `npm run dev` | Start the Vite development server |
| `npm run lint` | Run ESLint |
| `npm run build` | Type-check and generate the production bundle |
| `npm run preview` | Preview a local production build |

Production output is written to `frontend/dist/`.

## Routing and authentication

`src/App.tsx` defines routes for signup, profile, workspace dashboards, incident management, agent resolution, and administrator views. `AuthContext.tsx` provides the login/logout state and persists the JWT in `localStorage`.

Because the project uses client-side routing, a static hosting provider must serve `index.html` for requests to application routes such as `/profile`. This is a **rewrite**, not a browser redirect; React Router keeps the current URL and renders the matching component.

## Deployment to Render

Create a **Static Site** connected to the repository:

| Setting | Value |
| --- | --- |
| Branch | Your selected deployment branch (for this project, `newdesign`) |
| Root Directory | `frontend` |
| Build Command | `npm ci && npm run build` |
| Publish Directory | `dist` |
| Build-time environment variable | `VITE_API_URL=https://YOUR_BACKEND_HOST` |

**Routing rewrite:** Add `Source: /*`, `Destination: /index.html`, `Action: Rewrite`.

The backend must also permit the exact frontend HTTPS origin using its `FRONTEND_ORIGIN` setting. CORS is enforced by the backend; changing only the frontend variable cannot fix a backend CORS mismatch.

**Important:** `VITE_API_URL` is compiled into the frontend during the build. After changing it in Render, rebuild/redeploy the **Static Site** to update the generated JavaScript.

## CI

The frontend GitHub Actions workflow runs on pushes and pull requests using **Node.js 22**, `npm ci`, and `npm run build`. Run `npm run lint` locally before committing to catch lint issues too.

## Backend integration

The frontend expects the OpsFlow REST API under `/api`. Most requests require a JWT bearer token and are subject to server-side role and workspace authorization. For the API structure and database setup, see the [backend README](../backend/README.md).
