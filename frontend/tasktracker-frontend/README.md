# Team Task Tracker

A Vue-based frontend for managing projects, project memberships, tasks, and users. The app uses Keycloak for sign-in and sends authenticated requests to a REST API.

## Features

- Sign in and account registration through Keycloak.
- Dashboard summaries for projects, tasks, memberships, and (for admins) users.
- Create, view, update, filter, and delete projects and tasks.
- Manage project membership and inspect project and task details.
- Admin-only user management.
- Display the signed-in username and recognized Admin/TL labels in the app bar.

## Technology stack

- **Vue 3** with **Composition API** and **TypeScript**
- **Vite** for local development and production builds
- **Vuetify** and **Material Design Icons** for UI components and icons
- **Pinia** for client-side state
- **Vue Router** for navigation and route guards
- **Axios** for REST API requests
- **Keycloak JS** for authentication and access tokens
- **Vitest**, Vue Test Utils, ESLint, and Oxlint for development checks

## Requirements

- Node.js `^22.18.0` or `>=24.12.0` (as specified in `package.json`)
- npm
- The Task Tracker backend reachable at `http://localhost:8081`
- A Keycloak server at `http://localhost:8180` with realm `tasktracker` and client `tasktracker-client`

The Keycloak URL, realm, client ID, and API proxy target are currently configured in the source and Vite config. Adjust those values there when using a different environment.

## Run locally

The repository has a parent package for shared runtime dependencies and this app's package for frontend tooling. Install both sets of dependencies:

```sh
# From the repository's frontend directory (the parent of tasktracker-frontend)
npm install

cd tasktracker-frontend
npm install
npm run dev
```

Open the local URL printed by Vite. The development server proxies `/api` requests to `http://localhost:8081`; the backend and Keycloak must be running separately.

## Authentication and access

On startup, the frontend checks the Keycloak session. Users can sign in or register from the login page. The access token is added as a Bearer token to API requests. If an API request returns `401`, the client attempts to refresh the token and retries once; if refresh fails, it returns the user to the login page.

The router requires authentication for the dashboard and application pages. The `/users` page and its navigation entry require the `admin` realm role. The app bar reads the username from the Keycloak `preferred_username` claim and recognizes `admin` and TL role names (`tl`, `team-lead`, `team_lead`, or `teamlead`) for its label. The frontend role checks control navigation and display; the backend must enforce authorization for API operations as well.

## Application workflow

1. **Sign in:** A user authenticates or registers with Keycloak.
2. **Dashboard:** The app loads summary counts from the API and provides shortcuts to projects, tasks, and memberships.
3. **Projects:** Users browse and manage projects, then open a project to view its details and members.
4. **Memberships:** Project members can be added or removed; membership information connects users to projects.
5. **Tasks:** Users browse and manage tasks, associate tasks with projects, set status and priority, add due dates, and assign users.
6. **Users:** Admins can browse and manage registered application users.
7. **Sign out:** Logout ends the Keycloak session and clears the local authentication state.

## Main routes

| Route | Page | Access |
| --- | --- | --- |
| `/login` | Sign in or register | Public |
| `/` | Dashboard | Authenticated |
| `/projects` | Project list | Authenticated |
| `/projects/:id` | Project details | Authenticated |
| `/tasks` | Task list | Authenticated |
| `/tasks/:id` | Task details | Authenticated |
| `/members` | Project memberships | Authenticated |
| `/users` | User management | Admin role |

## API overview

The frontend uses `/api` as its base URL. In development, Vite forwards those requests to the backend at `http://localhost:8081`. Service modules are grouped by resource:

- `/projects` — project CRUD operations
- `/tasks` — task CRUD operations
- `/users` — user CRUD operations
- `/project-members` — list, add, and remove project memberships

List requests use pagination and filtering parameters where supported. See `src/services/` and `src/types/index.ts` for request and response shapes.
The standalone Swagger UI is available at `/swagger-ui.html`, with its OpenAPI document at `/openapi.json`. It is served outside the authenticated Vue app shell. The page loads Swagger UI assets from unpkg, so a network connection is needed to display it. Use the **Authorize** control to enter a Keycloak access token when trying secured endpoints.

## Useful commands

Run these from `tasktracker-frontend/`:

```sh
npm run dev          # Start the Vite development server
npm run build        # Type-check and create a production build
npm run preview      # Preview the production build locally
npm run test:unit    # Run Vitest
npm run type-check   # Run vue-tsc
npm run lint         # Run Oxlint and ESLint
```

## Project structure

```text
src/
  api/          Axios client, token handling, and API interceptors
  layouts/      Authenticated application shell and navigation
  router/       Routes and authentication/role guards
  services/     API calls grouped by resource
  stores/       Pinia state for authentication and app data
  types/        Shared API and domain TypeScript types
  views/        Login, dashboard, project, task, user, and membership pages
public/         Static assets, including Keycloak silent SSO callback page
```

## Production build

Run `npm run build` from `tasktracker-frontend/`. The generated static site is written to `dist/`. Configure the production web server to serve the SPA entry point for app routes, and configure the API and Keycloak endpoints for the target environment.
