### Agile Rules of Engagement (Solo Sprint Guide)
* **Sprint Cadence:** 1 week per sprint maximum (Sprint 0 is 2–3 days).
* **Order of work:** Backend first, frontend second. The MVP backend (Sprints 0–2) is finished and tested through Swagger/`curl` before any real React work starts (Sprint 3 onward).
* **Git Flow:** We never push features straight to `main`. One branch per issue: `feature/us-03b-ingredient-search`, `tech/ts-02-exception-handler`. Merge through a PR that says `Closes #<issue>`.
* **Board rule:** Max 2 issues in **In Progress** at a time.

### Global Definition of Done (DoD)
**All issues**
  1. Code compiles with zero errors/warnings.
  2. PR merged to `main` and linked issue closed.
  3. Issue moved to **Done** on the GitHub Project board.

**Backend (`-B`) issues**
  4. Endpoint tested via Swagger UI / `curl` / Postman (include the request you used in the PR description).
  5. Flyway migrations run cleanly on a fresh database.

**Frontend (`-F`) issues**
  4. UI verified on desktop & mobile viewports with zero console errors.
  5. Loading, empty and error states are handled.

---

### Sprint 0: Project Setup & Backend Skeleton (Days 1–3)
* **Sprint Goal:** Get the board, monorepo, PostgreSQL container and a running Spring Boot API in place.
* **Issues:** `TS-01` (1 pt), `US-01B` (2 pts) · **3 pts**
* **Tasks:**
  * **Board (TS-01):** *Add the new user stories to GitHub Projects* (see the step-by-step below).
  * **DevOps/DB:** Create monorepo (`/backend`, `/frontend` placeholder, `docker-compose.yml` for PostgreSQL 16 with a named volume).
  * **Backend:** Generate project via Spring Initializr (Java 21, Spring Web, Data JPA, PostgreSQL, Flyway, Validation). Add `HealthController`, `CorsConfig`, and springdoc-openapi for Swagger UI.
* **Learning Focus:** Spring Boot project layout (`application.yml`, `@RestController`), Flyway basics, CORS.
* **Notes:** Spring Boot 4 uses modular starters, so use `spring-boot-starter-flyway` for Flyway auto-configuration. Check springdoc's release notes for the version that supports Spring Boot 4.
* **Sprint Demo Check:** Run `docker compose up`, start the backend, open Swagger UI and call `GET /api/health` → `{"status": "UP"}`.

#### TS-01: Adding the New User Stories to GitHub Projects
1. **Authenticate the GitHub CLI** with project access:
   ```bash
   gh auth login
   gh auth refresh -s project
   ```
2. **Create the project** and note its number:
   ```bash
   gh project create --owner "@me" --title "Dikotla"
   gh project list --owner "@me"
   ```
3. **Set up the board in the GitHub web UI** (Project → Settings):
   * Rename the **Status** field options to: `Backlog`, `Sprint Ready`, `In Progress`, `Testing`, `Done`.
   * Add custom fields: `Priority` (single select: MVP / P1 / P2), `Points` (number), `Sprint` (single select: Sprint 0–10), `Epic` (single select: E1–E6), `Layer` (single select: Backend / Frontend / DevOps).
   * Create views: **Board** (grouped by Status), **Sprint** (filtered by current Sprint field), **Roadmap/Table** (grouped by Epic).
4. **Create labels and milestones** in the repo:
   ```bash
   gh label create mvp      --color 0E8A16
   gh label create p1       --color FBCA04
   gh label create p2       --color 1D76DB
   gh label create backend  --color 5319E7
   gh label create frontend --color D93F0B
   gh label create devops   --color 006B75
   gh label create story    --color C5DEF5
   gh label create tech     --color BFD4F2
   # one milestone per sprint (repeat for 0..10)
   gh api repos/:owner/:repo/milestones -f title="Sprint 0" -f description="Project setup & backend skeleton"
   ```
5. **Create one issue per backlog item** (copy the title and acceptance criteria from `BACKLOG_2.md`). Use GitHub checkboxes (`- [ ]`) for the acceptance criteria. Example:
   ```bash
   gh issue create \
     --title "US-03B | Ingredient Search API" \
     --label "story,backend,mvp" \
     --milestone "Sprint 1" \
     --body-file issues/us-03b.md
   ```
   Tip: keep the issue bodies in an `issues/` folder (or a throwaway script) so you can recreate them if needed, then delete the folder.
6. **Add each issue to the project**, then fill in `Priority`, `Points`, `Sprint`, `Epic` and `Layer`:
   ```bash
   gh project item-add <PROJECT_NUMBER> --owner "@me" --url <ISSUE_URL>
   ```
   Tip: in the web UI you can also use **Add item → paste multiple issues** or bulk-add from the repo's issue list.
7. **Set the initial status:** Sprint 0 and Sprint 1 issues → `Sprint Ready`; everything else → `Backlog`.
8. **Turn on the built-in project workflows** (Project → Workflows): *Item closed → Done* and *Pull request merged → Done*, so the board stays accurate without extra effort.
9. **Retire the old plan:** close or archive any v1 issues that no longer match (the split `-B` / `-F` issues replace them) so nothing is double-tracked.

---

### Sprint 1: Data Model, Seeding & Ingredient Search API — *MVP Backend Part 1* (Week 1)
* **Sprint Goal:** The database is seeded with real ingredients and recipes, and the ingredient search API works.
* **Issues:** `US-02` (3), `US-03B` (2), `TS-02` (1) · **6 pts**
* **Tasks:**
  * **DB:** Write `V1__init_schema.sql` (`ingredients`, `recipes`, `recipe_ingredients`). Prepare `ingredients.json` / `recipes.json` in `src/main/resources/data/`.
  * **Backend:**
    * Create the `Ingredient`, `Recipe` and `RecipeIngredient` entities and repositories.
    * Build `DataSeeder` (`CommandLineRunner`) to populate Postgres on first boot (idempotent).
    * Create `IngredientRepository` (`findTop15ByNameContainingIgnoreCase`) and `IngredientController` (`GET /api/ingredients?q=`) returning a Java `record` DTO.
    * Add `@RestControllerAdvice` for consistent error responses.
* **Learning Focus:** JPA `@Entity` & Repositories vs. raw JDBC, Java `record` DTOs, `CommandLineRunner`, validation basics.
* **Sprint Demo Check:** Restart the app twice and confirm the row counts don't change. In Swagger, search `"chick"` and `"garl"` and see matching ingredients.

---

### Sprint 2: Suggestions & Recipe Detail API — *MVP Backend Complete* (Week 2)
* **Sprint Goal:** The API returns ranked recipe suggestions for a list of ingredients and full details for any recipe.
* **Issues:** `US-05B` (5), `US-06B` (2), `TS-03` (1) · **8 pts**
* **Tasks:**
  * **DB:** Make sure the 50–100 starter recipes are linked to real `ingredients` rows.
  * **Backend:**
    * Model `RecipeIngredient` relationships (`@ManyToOne` / `@OneToMany` with quantity & unit).
    * Implement `RecipeMatchService` + `POST /api/recipes/suggest` (matched vs. missing ingredients, sorted by highest match %).
    * Implement `GET /api/recipes/{id}` for full details (404 for unknown ids).
    * Write JUnit 5 + Mockito tests for `RecipeMatchService`.
* **Learning Focus:** JPA entity relationships, custom JPQL/SQL queries, N+1 queries (`JOIN FETCH`), service-layer unit testing.
* **Sprint Demo Check:** In Swagger, POST the ids for *eggs, tomato, onion* → *Shakshuka / Omelette* ranked at the top; GET one recipe by id and see its full ingredient list. All unit tests pass.

---

### Sprint 3: React Foundations & Ingredient Search UI — *MVP Frontend Part 1* (Week 3)
* **Sprint Goal:** Learn React fundamentals, connect the frontend to the API and build the ingredient search bar.
* **Issues:** `TS-04` (2), `US-01F` (2), `US-03F` (3) · **7 pts**
* **Tasks:**
  * **Learning (Days 1–2):** React core concepts with small throwaway exercises (components & props, `useState`, `useEffect` + `fetch`, lists/keys, conditional rendering, controlled inputs). Notes go in `LEARNING.md`.
  * **Frontend:**
    * Scaffold Vite + React in `/frontend` with `VITE_API_URL`.
    * Fetch `/api/health` in `App.jsx` and render "Backend Status: UP".
    * Build `<IngredientSearch />` with debounced `useEffect` API fetching, loading, empty and error states.
* **Learning Focus:** React `useState`, `useEffect`, controlled inputs, debouncing with cleanup functions, Vite environment variables.
* **Sprint Demo Check:** `localhost:5173` shows "Backend Status: UP"; typing `"chick"` shows suggestions after a short pause; a nonsense query shows "No ingredients found".

---

### Sprint 4: Pantry Basket & Suggestions UI — *MVP Frontend Part 2* (Week 4)
* **Sprint Goal:** Users can build a pantry basket and see ranked recipe suggestions.
* **Issues:** `US-04` (3), `US-05F` (3) · **6 pts**
* **Tasks:**
  * **Frontend:**
    * Lift state up: hold the pantry in a parent component and pass it to children via props/callbacks.
    * Build `<PantryBasket />` powered by `useState` + `localStorage` persistence (no duplicates, remove, clear).
    * Add a "Find Recipes" button that POSTs the pantry ids to `/api/recipes/suggest`.
    * Build `<RecipeGrid />` and `<RecipeCard />` (title, prep time, match badge, missing count) plus the empty-pantry prompt.
* **Learning Focus:** Passing state/callbacks between parent and child components, `localStorage` with `useEffect`, rendering lists, conditional CSS styling.
* **Sprint Demo Check:** Add 3 ingredients → refresh the browser → the 3 items remain → click "Find Recipes" and see ranked cards with match badges.

---

### Sprint 5: Recipe Detail & MVP Polish — *MVP Complete!* (Week 5)
* **Sprint Goal:** Users can open a recipe and see what they have vs. what's missing. The MVP is polished and tagged.
* **Issues:** `US-06F` (3), `TS-05` (2) · **5 pts** (lighter on purpose, to absorb React learning overruns)
* **Tasks:**
  * **Frontend:**
    * Install `react-router-dom` (`/` for Pantry + Suggestions, `/recipes/:id` for details).
    * Build `<RecipeDetail />` using `useParams`, highlighting **Have** (green check) vs. **Missing** (gray/amber tag).
    * Polish: responsive layout, error and loading states, README with run instructions.
  * **Release:** Tag `v1.0-mvp` on `main`.
* **Learning Focus:** React Router dynamic routes (`useParams`, `Link`, `useNavigate`), sharing pantry state across routes, responsive CSS.
* **Sprint Demo Check:** Add *eggs, tomato, onion* → "Find Recipes" → open *Shakshuka* → see missing items highlighted → go back and the pantry is still there.

---

### Sprint 6: Accounts, Saved Recipes & Pantry Sync API — *Backend* (Week 6)
* **Sprint Goal:** The API supports registration, JWT login, saved recipes and a synced pantry, with tests.
* **Issues:** `US-07B` (3), `US-08B` (2), `US-09B` (2), `TS-06` (1) · **8 pts**
* **Tasks:**
  * **DB:** Write `V2__users_and_saved.sql` (`users`, `saved_recipes`, `user_pantry_items`).
  * **Backend:**
    * Add `spring-boot-starter-security` + JJWT.
    * Build `JwtAuthFilter` (`OncePerRequestFilter`), `SecurityConfig`, `AuthController` (`/register`, `/login`), and `UserController` (`/me/saved-recipes`, `/me/pantry`).
    * Integration tests for register, login and a protected endpoint (with and without token).
    * Configure Swagger "Authorize" with a Bearer token so you can test protected endpoints.
* **Learning Focus:** Mapping your Jakarta EE `Filter` knowledge to Spring Security's `SecurityFilterChain`, stateless JWT auth, BCrypt, `@SpringBootTest`/`@WebMvcTest`.
* **Sprint Demo Check:** In Swagger: register → login → authorize with the token → save a recipe → `GET /me/saved-recipes` returns it → `PUT /me/pantry` then `GET` returns the same items → request without a token gets `401`.

---

### Sprint 7: Accounts, Saved Recipes & Pantry Sync UI — *Frontend* (Week 7)
* **Sprint Goal:** Users can register, log in, bookmark recipes and have their pantry synced.
* **Issues:** `US-07F` (3), `US-08F` (3), `US-09F` (2) · **8 pts**
* **Tasks:**
  * **Frontend:**
    * Create `AuthContext` (`useContext`) to track JWT + current user.
    * Build `/login` and `/register` pages with validation errors, plus `<ProtectedRoute />` for `/saved`.
    * Create a centralized `apiClient` helper that injects `Authorization: Bearer <token>`.
    * Add the heart toggle to recipe cards (prompt login for guests) and the `/saved` page.
    * Merge the `localStorage` pantry with the server pantry on login and sync changes.
* **Learning Focus:** React Context API, protected client routing, form handling and validation, optimistic UI updates.
* **Sprint Demo Check:** Register → log in → heart a recipe → open `/saved` in a fresh browser tab → saved recipes & pantry load from Postgres.

---

### Sprint 8: AI Generation & Meal Planner API — *Backend* (Week 8)
* **Sprint Goal:** The API can generate and save AI recipes and manage a weekly meal plan.
* **Issues:** `US-10B` (3), `US-11B` (2), `US-12B` (2) · **7 pts**
* **Tasks:**
  * **DB:** Write `V3__add_ai_flag_to_recipes.sql` (`is_ai_generated BOOLEAN DEFAULT FALSE`, `created_by_user_id`) and `V4__meal_plans.sql`.
  * **Backend:**
    * Add the **Spring AI** starter (Gemini, OpenAI, or local Ollama). Keep the API key in an environment variable.
    * Build `AiRecipeService` using `ChatClient` + `.entity(GeneratedRecipeDto.class)` so the LLM always outputs structured JSON mapped to a Java `record`.
    * Build `POST /api/ai/recipes/generate` (optional tags) and the endpoint to save generated recipes.
    * Build `MealPlanController` (list, add, remove).
* **Learning Focus:** Spring AI `ChatClient`, prompt engineering with Structured Outputs, handling provider timeouts, relational modelling for `meal_plans`.
* **Sprint Demo Check:** In Swagger: generate a recipe from 4 pantry items + `"Under 20 mins"` → save it → it appears in saved recipes → add it to *Monday Dinner* and list the plan.

---

### Sprint 9: AI Chef & Meal Planner UI — *Frontend* (Week 9)
* **Sprint Goal:** Users can generate and save AI recipes and plan their week.
* **Issues:** `US-10F` (3), `US-11F` (2), `US-12F` (3) · **8 pts**
* **Tasks:**
  * **Frontend:**
    * Build `<AiChefModal />` with optional tags (*Quick, Vegetarian, High Protein*), loading spinner, error alert, and a "Save to My Recipes" button.
    * Build the `/planner` 7-day grid with add/remove from saved recipes.
* **Learning Focus:** Handling slow/async UI states and timeouts, modals, derived state, building a grid layout.
* **Sprint Demo Check:** With 4 random pantry items + `"Under 20 mins"` → "Generate with AI" → view recipe → "Save" → it appears on `/saved` → assign it to *Monday Dinner* on `/planner` and refresh.

---

### Sprint 10: Docker, CI & Frontend Tests (Week 10)
* **Sprint Goal:** The app builds, tests and deploys reliably from production containers.
* **Issues:** `US-13` (3), `TS-07` (2) · **5 pts**
* **Tasks:**
  * **DevOps:** Production `Dockerfile` for `/backend` and `/frontend` (Nginx), a production `docker-compose`, and `.github/workflows/ci.yml` (backend tests + `npm run build` + Vitest on every PR).
  * **Frontend:** Set up Vitest + React Testing Library; test `<PantryBasket />` and `<RecipeCard />`.
* **Learning Focus:** Multi-stage Docker builds, Nginx config for a SPA, GitHub Actions, Vitest.
* **Sprint Demo Check:** GitHub Actions passes green on a PR; the full stack boots cleanly from production Docker containers.

---

### Sprint Review Ritual (end of every sprint, 15 min)
1. Run the **Sprint Demo Check** from scratch.
2. Move unfinished issues back to `Sprint Ready` (re-estimate if needed).
3. Update the `Sprint` field on the board for the next sprint's issues.
4. Add a one-line retro note to `LEARNING.md`: what slowed me down, what I'd do differently.
