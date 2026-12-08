## Dikotla
```text
Project: Dikotla (Recipe Planner)
Stack: Java 21, Spring Boot 4, PostgreSQL, Flyway, React 19 (Vite), Docker, Spring AI
Workflow: Kanban (Backlog → Sprint Ready → In Progress → Testing → Done)
Approach: Backend first, frontend second. Every feature is split into a Backend issue (B) and a Frontend issue (F).
```

### What Changed From v1
* **Same MVP scope.** The 6 MVP user stories (US-01 to US-06) are unchanged; only the issues needed to deliver them were split and re-ordered.
* **Every story is split by layer:** `-B` = Backend (Spring, SQL, tested with Swagger/`curl`), `-F` = Frontend (React). Each one is its own GitHub issue.
* **Backend first.** The whole MVP backend is finished and tested before any real React work starts. A short React learning sprint comes before the frontend issues.
* **Frontend points were bumped** (about +1 vs. v1) because React is new. Backend points are unchanged.
* **New technical issues (`TS-xx`)** cover GitHub Projects setup, error handling, tests and React learning. They aren't user stories, but they get tracked like any other issue.
* **Post-MVP features follow the same pattern:** backend sprint, then frontend sprint.

### Priority & Sizing Legend
* **Priorities:** `MVP` (Must have for v1) | `P1` (Core post-MVP) | `P2` (AI & Polish)
* **Layer:** `B` = Backend · `F` = Frontend · `T` = Technical/Tooling
* **Story Points (Complexity):** `1` (Trivial) · `2` (Small) · `3` (Medium) · `5` (Large) · `8` (Complex)

---

### Epics Overview

| Epic ID | Epic Name | Goal | Backend Sprint(s) | Frontend Sprint(s) |
| :--- | :--- | :--- | :--- | :--- |
| **E1** | Foundation & DevOps | Monorepo, Postgres container, Spring + React wired together, project board | Sprint 0 | Sprint 3 |
| **E2** | Ingredient Dataset & Pantry | Seed ingredient dataset, fast search, add/remove pantry items | Sprint 1 | Sprints 3–4 |
| **E3** | Recipe Suggestions Engine | Match pantry ingredients to recipes & show missing items | Sprint 2 | Sprints 4–5 |
| **E4** | Accounts & Saved Recipes | Registration, JWT login, persistent pantry & liked recipes | Sprint 6 | Sprint 7 |
| **E5** | AI Recipe Chef | Generate custom recipes from pantry items using Spring AI | Sprint 8 | Sprint 9 |
| **E6** | Meal Planner & Deployment | Weekly planner, tests, Dockerfiles & CI/CD | Sprint 8 | Sprints 9–10 |

> **MVP is reached at the end of Sprint 5.**

---

### Delivery Map (at a glance)

| Sprint | Focus | Layer | Issues | Points |
| :--- | :--- | :--- | :--- | :--- |
| 0 | Project setup + backend skeleton | Backend | TS-01, US-01B | 3 |
| 1 | Data model, seeding, ingredient search API | Backend | US-02, US-03B, TS-02 | 6 |
| 2 | Suggestions + recipe detail API (**MVP backend done**) | Backend | US-05B, US-06B, TS-03 | 8 |
| 3 | React foundations + search UI | Frontend | TS-04, US-01F, US-03F | 7 |
| 4 | Pantry basket + suggestions UI | Frontend | US-04, US-05F | 6 |
| 5 | Recipe detail UI + MVP polish (**MVP complete**) | Frontend | US-06F, TS-05 | 5 |
| 6 | Auth, saved recipes, synced pantry API | Backend | US-07B, US-08B, US-09B, TS-06 | 8 |
| 7 | Auth, saved recipes, synced pantry UI | Frontend | US-07F, US-08F, US-09F | 8 |
| 8 | AI generation + meal planner APIs | Backend | US-10B, US-11B, US-12B | 7 |
| 9 | AI chef + meal planner UI | Frontend | US-10F, US-11F, US-12F | 8 |
| 10 | Docker, CI, frontend tests | DevOps | US-13, TS-07 | 5 |

---

### Product Backlog (Prioritized Issues)

#### E1: Foundation & DevOps

* **`TS-01` | GitHub Project Board, Labels & Issues** `[Priority: MVP]` `[Layer: T]` `[Points: 1]` `[Sprint 0]`
  * **Story:** As a developer, I want my GitHub Project board, labels, milestones and issues created from this backlog so every piece of work is tracked from day one.
  * **Acceptance Criteria:**
    * [ ] A GitHub Project (v2) named `Dikotla` exists with Status columns: `Backlog`, `Sprint Ready`, `In Progress`, `Testing`, `Done`.
    * [ ] Custom fields exist on the board: `Priority`, `Points`, `Sprint`, `Epic`, `Layer`.
    * [ ] Labels exist for priority (`mvp`, `p1`, `p2`), layer (`backend`, `frontend`, `devops`) and type (`story`, `tech`).
    * [ ] One milestone per sprint (`Sprint 0` … `Sprint 10`).
    * [ ] Every issue in this backlog has a matching GitHub issue with its acceptance criteria as a checklist, added to the board.
    * [ ] Sprint 0 and Sprint 1 issues are in `Sprint Ready`; everything else is in `Backlog`.

* **`US-01B` | Walking Skeleton: API, Database & Health Check** `[Priority: MVP]` `[Layer: B]` `[Points: 2]` `[Sprint 0]`
  * **Story:** As a developer, I want the Spring Boot API connected to PostgreSQL with Flyway so I can build features on a working backend pipeline.
  * **Acceptance Criteria:**
    * [ ] `docker compose up` starts PostgreSQL cleanly with a persistent volume.
    * [ ] Spring Boot connects to Postgres and runs Flyway without errors.
    * [ ] `GET /api/health` returns `200 OK` (`{"status": "UP"}`).
    * [ ] Swagger UI (springdoc-openapi) is reachable and lists the health endpoint.
    * [ ] CORS is configured for `http://localhost:5173`.

* **`US-01F` | Walking Skeleton: React Health Check** `[Priority: MVP]` `[Layer: F]` `[Points: 2]` `[Sprint 3]`
  * **Story:** As a developer, I want the React app to call the API so I know the full pipeline works end to end.
  * **Acceptance Criteria:**
    * [ ] Vite + React app is scaffolded in `/frontend` with `VITE_API_URL` env variable.
    * [ ] React displays the live API health status in the browser ("Backend Status: UP").
    * [ ] No CORS or console errors.

---

#### E2: Ingredient Dataset & Pantry (MVP)

* **`US-02` | Seed Ingredient & Starter Recipe Dataset** `[Priority: MVP]` `[Layer: B]` `[Points: 3]` `[Sprint 1]`
  * **Story:** As a developer, I want the database seeded with a real ingredient and starter recipe dataset on startup so search and suggestions work immediately.
  * **Acceptance Criteria:**
    * [ ] Flyway creates `ingredients`, `recipes`, and `recipe_ingredients` tables.
    * [ ] Startup seeder loads normalized ingredients (e.g., name, category) and 50–100 starter recipes idempotently (does not duplicate on restart).
    * [ ] Row counts verified with a SQL query after two consecutive restarts.

* **`US-03B` | Ingredient Search API** `[Priority: MVP]` `[Layer: B]` `[Points: 2]` `[Sprint 1]`
  * **Story:** As a developer, I want an endpoint that searches ingredients by name so the UI can offer suggestions as the user types.
  * **Acceptance Criteria:**
    * [ ] `GET /api/ingredients?q=tom` performs a case-insensitive partial match (capped at ~15 results).
    * [ ] Returns a list of `record` DTOs (`id`, `name`, `category`), not JPA entities.
    * [ ] Empty/blank `q` returns an empty list (not an error).
    * [ ] Verified in Swagger UI.

* **`TS-02` | Global Exception Handling & Validation** `[Priority: MVP]` `[Layer: B]` `[Points: 1]` `[Sprint 1]`
  * **Story:** As a developer, I want consistent JSON error responses so the frontend can handle failures predictably.
  * **Acceptance Criteria:**
    * [ ] `@RestControllerAdvice` returns a consistent error body (`status`, `message`, `timestamp`).
    * [ ] Missing resources return `404`; invalid input returns `400`.

* **`TS-04` | React Foundations (Timeboxed Learning)** `[Priority: MVP]` `[Layer: T]` `[Points: 2]` `[Sprint 3]`
  * **Story:** As a developer new to React, I want to learn the core concepts with small exercises so I can build the MVP UI with confidence.
  * **Acceptance Criteria:**
    * [ ] Throwaway exercises completed (kept in `/frontend/playground` or a separate branch): components & props, `useState`, `useEffect` + `fetch`, lists/keys, conditional rendering.
    * [ ] A short `LEARNING.md` with notes and any questions to revisit.
    * [ ] Timeboxed to ~1–2 days; not blocked on perfection.

* **`US-03F` | Ingredient Search Bar** `[Priority: MVP]` `[Layer: F]` `[Points: 3]` `[Sprint 3]`
  * **Story:** As a user, I want to type an ingredient name into a search bar and see matching suggestions so I can find items quickly.
  * **Acceptance Criteria:**
    * [ ] React search bar debounces typing (~300ms) before hitting the API.
    * [ ] Displays matching ingredients as a clickable list.
    * [ ] Displays a friendly "No ingredients found" state when results are empty.
    * [ ] Loading and error states handled.

* **`US-04` | Manage Pantry / Basket** `[Priority: MVP]` `[Layer: F]` `[Points: 3]` `[Sprint 4]`
  * **Story:** As a user, I want to add searched ingredients to my pantry basket and remove them so I can track what I currently have at home.
  * **Acceptance Criteria:**
    * [ ] Clicking an ingredient adds it to the Pantry Basket (prevents duplicates).
    * [ ] Users can remove individual items or clear the entire basket.
    * [ ] Basket persists in `localStorage` across page refreshes (pre-login MVP behavior).

---

#### E3: Recipe Suggestions Engine (MVP)

* **`US-05B` | Ranked Recipe Suggestions API** `[Priority: MVP]` `[Layer: B]` `[Points: 5]` `[Sprint 2]`
  * **Story:** As a developer, I want an endpoint that ranks recipes by how many pantry ingredients match so the UI can show what the user can cook now.
  * **Acceptance Criteria:**
    * [ ] `POST /api/recipes/suggest` accepts a list of `ingredientIds` and returns matching recipes sorted by match percentage descending.
    * [ ] Each result includes: `id`, `title`, `prepTime`, `matchedCount`, `totalCount`, `missingCount`, `matchPercent`.
    * [ ] Empty `ingredientIds` returns an empty list.
    * [ ] Recipes with zero matches are excluded.
    * [ ] Verified in Swagger UI with at least 3 different ingredient combinations.

* **`US-06B` | Recipe Details API** `[Priority: MVP]` `[Layer: B]` `[Points: 2]` `[Sprint 2]`
  * **Story:** As a developer, I want an endpoint returning a full recipe so the UI can show instructions and ingredients.
  * **Acceptance Criteria:**
    * [ ] `GET /api/recipes/{id}` returns title, prep time, instructions, and ingredient list with quantity & unit.
    * [ ] Unknown id returns `404` using the global error format.

* **`TS-03` | RecipeMatchService Unit Tests** `[Priority: MVP]` `[Layer: B]` `[Points: 1]` `[Sprint 2]`
  * **Story:** As a developer, I want unit tests on the matching logic so I can refactor it safely.
  * **Acceptance Criteria:**
    * [ ] JUnit 5 + Mockito tests cover: full match, partial match, no match, empty pantry, sort order.

* **`US-05F` | Suggestions UI** `[Priority: MVP]` `[Layer: F]` `[Points: 3]` `[Sprint 4]`
  * **Story:** As a user, I want to see recipe suggestions ranked by how many ingredients in my pantry match so I know what I can cook right now.
  * **Acceptance Criteria:**
    * [ ] "Find Recipes" sends the pantry's `ingredientIds` to `POST /api/recipes/suggest`.
    * [ ] Each recipe card shows: Title, Prep Time, Match % badge (e.g., `4/5 ingredients matched`), and count of missing items.
    * [ ] Empty pantry shows a clear prompt telling the user to add ingredients first.
    * [ ] Loading, empty-result and error states handled.

* **`US-06F` | Recipe Detail Page** `[Priority: MVP]` `[Layer: F]` `[Points: 3]` `[Sprint 5]`
  * **Story:** As a user, I want to open a recipe to read its instructions and clearly see which ingredients I have vs. what I'm missing.
  * **Acceptance Criteria:**
    * [ ] `react-router-dom` routes: `/` (pantry + suggestions) and `/recipes/:id` (details).
    * [ ] UI visually distinguishes **Have** (green check) vs. **Missing** (gray/amber tag) based on the current pantry.
    * [ ] Back navigation keeps the pantry intact.

* **`TS-05` | MVP Polish & Demo** `[Priority: MVP]` `[Layer: T]` `[Points: 2]` `[Sprint 5]`
  * **Story:** As a developer, I want to polish and demo the MVP so I can call v1 done.
  * **Acceptance Criteria:**
    * [ ] Works on desktop & mobile viewports with zero console errors.
    * [ ] README documents how to run the whole stack locally.
    * [ ] Git tag `v1.0-mvp` created from `main`.

---

#### E4: Accounts & Saved Recipes

* **`US-07B` | Registration & Login API** `[Priority: P1]` `[Layer: B]` `[Points: 3]` `[Sprint 6]`
  * **Story:** As a developer, I want secure registration and login endpoints so users can own their data.
  * **Acceptance Criteria:**
    * [ ] Passwords are hashed with BCrypt; `users` table enforces unique email.
    * [ ] `POST /api/auth/register` and `POST /api/auth/login` return a valid JWT.
    * [ ] `JwtAuthFilter` + `SecurityConfig` protect `/api/users/**`; public endpoints (ingredients, recipes, auth, health) stay open.
    * [ ] Duplicate email returns `409`; bad credentials return `401`.

* **`US-08B` | Saved Recipes API** `[Priority: P1]` `[Layer: B]` `[Points: 2]` `[Sprint 6]`
  * **Story:** As a developer, I want endpoints to save and list a user's liked recipes.
  * **Acceptance Criteria:**
    * [ ] `POST /api/users/me/saved-recipes/{recipeId}` and `DELETE` require a valid JWT.
    * [ ] `GET /api/users/me/saved-recipes` returns the user's bookmarked recipes.
    * [ ] Saving twice is idempotent.

* **`US-09B` | Pantry Sync API** `[Priority: P1]` `[Layer: B]` `[Points: 2]` `[Sprint 6]`
  * **Story:** As a developer, I want to persist a logged-in user's pantry in Postgres.
  * **Acceptance Criteria:**
    * [ ] `GET /api/users/me/pantry` and `PUT /api/users/me/pantry` persist pantry items.
    * [ ] `PUT` replaces the stored pantry with the submitted list.

* **`TS-06` | Auth Integration Tests** `[Priority: P1]` `[Layer: B]` `[Points: 1]` `[Sprint 6]`
  * **Story:** As a developer, I want integration tests around auth so security regressions get caught.
  * **Acceptance Criteria:**
    * [ ] `@SpringBootTest`/`@WebMvcTest` tests cover register, login, and a protected endpoint with and without a token.

* **`US-07F` | Login & Register Pages** `[Priority: P1]` `[Layer: F]` `[Points: 3]` `[Sprint 7]`
  * **Story:** As a user, I want to create an account and log in so my saved recipes and pantry belong to me.
  * **Acceptance Criteria:**
    * [ ] React stores auth state in `AuthContext` and provides Login / Register forms with validation errors.
    * [ ] Centralized `apiClient` injects `Authorization: Bearer <token>`.
    * [ ] `<ProtectedRoute />` guards logged-in-only routes.

* **`US-08F` | Save Recipes UI** `[Priority: P1]` `[Layer: F]` `[Points: 3]` `[Sprint 7]`
  * **Story:** As a logged-in user, I want to bookmark recipes I like and view them in a "Saved Recipes" page so I can find favorites later.
  * **Acceptance Criteria:**
    * [ ] Recipe cards show a heart/bookmark toggle (prompts login if guest clicks it).
    * [ ] Dedicated `/saved` route lists all recipes bookmarked by the logged-in user.

* **`US-09F` | Pantry Sync UI** `[Priority: P1]` `[Layer: F]` `[Points: 2]` `[Sprint 7]`
  * **Story:** As a logged-in user, I want my pantry to stay synced across browsers and devices.
  * **Acceptance Criteria:**
    * [ ] Logging in merges the `localStorage` pantry with the saved pantry cleanly (no duplicates, no lost items).
    * [ ] Pantry changes while logged in are saved to the API.

---

#### E5: AI Recipe Chef

* **`US-10B` | AI Recipe Generation API** `[Priority: P2]` `[Layer: B]` `[Points: 3]` `[Sprint 8]`
  * **Story:** As a developer, I want an endpoint that generates a recipe from pantry items using Spring AI.
  * **Acceptance Criteria:**
    * [ ] Spring AI `ChatClient` with Structured Output mapped to a Java `record` (`title`, `prepTime`, `ingredients`, `steps`).
    * [ ] `POST /api/ai/recipes/generate` accepts ingredient names/ids.
    * [ ] Timeouts/provider failures return a clean error (e.g., `503`) using the global error format.
    * [ ] API key is read from environment variables, never committed.

* **`US-11B` | AI Constraints & Save Generated Recipe API** `[Priority: P2]` `[Layer: B]` `[Points: 2]` `[Sprint 8]`
  * **Story:** As a developer, I want to support optional preferences and persisting AI recipes.
  * **Acceptance Criteria:**
    * [ ] Generation request accepts optional dietary/time tags.
    * [ ] Save endpoint persists the AI recipe into `recipes` (`is_ai_generated = true`) and links it to the user's Saved Recipes.

* **`US-12B` | Weekly Meal Planner API** `[Priority: P2]` `[Layer: B]` `[Points: 2]` `[Sprint 8]`
  * **Story:** As a developer, I want endpoints to manage a user's weekly meal plan.
  * **Acceptance Criteria:**
    * [ ] `meal_plans` table stores `user_id`, `recipe_id`, `day_of_week`, and `meal_slot`.
    * [ ] `MealPlanController` supports list, add and remove for the logged-in user.

* **`US-10F` | AI Chef Modal** `[Priority: P2]` `[Layer: F]` `[Points: 3]` `[Sprint 9]`
  * **Story:** As a user, I want to click "Generate AI Recipe" using my pantry so I can get fresh ideas when dataset recipes don't fit.
  * **Acceptance Criteria:**
    * [ ] Frontend displays a loading state while waiting and renders the generated recipe cleanly.
    * [ ] Graceful error message if the AI provider times out or fails.

* **`US-11F` | AI Preferences & Save UI** `[Priority: P2]` `[Layer: F]` `[Points: 2]` `[Sprint 9]`
  * **Story:** As a logged-in user, I want to add preferences (e.g., "Under 20 mins", "Vegetarian") and save the result to my Saved Recipes.
  * **Acceptance Criteria:**
    * [ ] Tag picker (*Quick, Vegetarian, High Protein*) is sent with the request.
    * [ ] "Save Recipe" saves the result and it appears on `/saved`.

* **`US-12F` | Weekly Meal Planner UI** `[Priority: P2]` `[Layer: F]` `[Points: 3]` `[Sprint 9]`
  * **Story:** As a logged-in user, I want to assign my saved recipes to days of the week (Mon–Sun) so I can plan my meals ahead.
  * **Acceptance Criteria:**
    * [ ] `/planner` displays a clean 7-day grid allowing add/remove from saved recipes.
    * [ ] Plan persists after refresh.

---

#### E6: Production Polish & Deployment

* **`US-13` | Production Dockerization & CI Pipeline** `[Priority: P2]` `[Layer: T]` `[Points: 3]` `[Sprint 10]`
  * **Story:** As a developer, I want Dockerfiles and a GitHub Actions workflow so the app builds and deploys reliably.
  * **Acceptance Criteria:**
    * [ ] Multi-stage `Dockerfile` for Spring Boot backend and Nginx-served React frontend.
    * [ ] Full stack boots from `docker compose` using production images.
    * [ ] GitHub Actions runs backend JUnit tests and frontend `npm run build` on every PR.

* **`TS-07` | Frontend Component Tests** `[Priority: P2]` `[Layer: F]` `[Points: 2]` `[Sprint 10]`
  * **Story:** As a developer, I want basic Vitest component tests so UI regressions are caught in CI.
  * **Acceptance Criteria:**
    * [ ] Vitest + React Testing Library set up.
    * [ ] Tests cover at least `<PantryBasket />` and `<RecipeCard />`.
    * [ ] Tests run in the CI workflow.

---
---
