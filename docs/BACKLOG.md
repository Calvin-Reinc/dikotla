## Dikotla
```text
Project: Dikotla (Recipe Planner)
Stack: Java 21, Spring Boot 4, PostgreSQL, Flyway, React 19 (Vite), Docker, Spring AI
Workflow: Kanban (Backlog → Sprint Ready → In Progress → Testing → Done)
```

### Priority & Sizing Legend
* **Priorities:** `MVP` (Must have for v1) | `P1` (Core post-MVP) | `P2` (AI & Polish)
* **Story Points (Complexity):** `1` (Trivial) · `2` (Small) · `3` (Medium) · `5` (Large) · `8` (Complex)

---

### Epics Overview

| Epic ID | Epic Name | Goal | Target Phase |
| :--- | :--- | :--- | :--- |
| **E1** | Foundation & DevOps | Monorepo, Postgres container, Spring + React wired together | Sprint 0 |
| **E2** | Ingredient Dataset & Pantry | Seed ingredient dataset, fast search, add/remove pantry items | Sprint 1 (MVP) |
| **E3** | Recipe Suggestions Engine | Match pantry ingredients to recipes & show missing items | Sprint 2 (MVP) |
| **E4** | Accounts & Saved Recipes | Registration, JWT login, persistent pantry & liked recipes | Sprint 3 |
| **E5** | AI Recipe Chef | Generate custom recipes from pantry items using Spring AI | Sprint 4 |
| **E6** | Meal Planner & Deployment | Weekly planner view, tests, Dockerfiles & CI/CD | Sprint 5 |

---

### Product Backlog (Prioritized User Stories)

#### E1: Foundation & DevOps
* **`US-01` | Walking Skeleton & Health Check** `[Priority: MVP]` `[Points: 2]` `[Sprint 0]`
  * **Story:** As a developer, I want the Spring Boot API, PostgreSQL database, and React app connected locally so I can build features on a working pipeline.
  * **Acceptance Criteria:**
    * [ ] `docker compose up` starts PostgreSQL cleanly with a persistent volume.
    * [ ] Spring Boot connects to Postgres and runs Flyway without errors.
    * [ ] `GET /api/health` returns `200 OK` (`{"status": "UP"}`).
    * [ ] React displays the live API health status in the browser (CORS configured).

---

#### E2: Ingredient Dataset & Pantry (MVP)
* **`US-02` | Seed Ingredient & Starter Recipe Dataset** `[Priority: MVP]` `[Points: 3]` `[Sprint 1]`
  * **Story:** As a developer, I want the database seeded with a real ingredient and starter recipe dataset on startup so search and suggestions work immediately.
  * **Acceptance Criteria:**
    * [ ] Flyway creates `ingredients`, `recipes`, and `recipe_ingredients` tables.
    * [ ] Startup seeder loads normalized ingredients (e.g., name, category) and 50–100 starter recipes idempotently (does not duplicate on restart).
* **`US-03` | Search Ingredients from Dataset** `[Priority: MVP]` `[Points: 3]` `[Sprint 1]`
  * **Story:** As a user, I want to type an ingredient name into a search bar and see matching suggestions from the dataset so I can find items quickly.
  * **Acceptance Criteria:**
    * [ ] `GET /api/ingredients?q=tom` performs a case-insensitive partial match (capped at ~15 results).
    * [ ] React search bar debounces typing (~300ms) before hitting the API.
    * [ ] Displays a friendly "No ingredients found" state when results are empty.
* **`US-04` | Manage Pantry / Basket** `[Priority: MVP]` `[Points: 3]` `[Sprint 1]`
  * **Story:** As a user, I want to add searched ingredients to my pantry basket and remove them so I can track what I currently have at home.
  * **Acceptance Criteria:**
    * [ ] Clicking an ingredient adds it to the Pantry Basket (prevents duplicates).
    * [ ] Users can remove individual items or clear the entire basket.
    * [ ] Basket persists in `localStorage` across page refreshes (pre-login MVP behavior).

---

#### E3: Recipe Suggestions Engine (MVP)
* **`US-05` | Get Ranked Recipe Suggestions** `[Priority: MVP]` `[Points: 5]` `[Sprint 2]`
  * **Story:** As a user, I want to see recipe suggestions ranked by how many ingredients in my pantry match them so I know what I can cook right now.
  * **Acceptance Criteria:**
    * [ ] `POST /api/recipes/suggest` accepts a list of `ingredientIds` and returns matching recipes sorted by match percentage descending.
    * [ ] Each recipe card shows: Title, Prep Time, Match % badge (e.g., `4/5 ingredients matched`), and count of missing items.
    * [ ] Empty pantry shows a clear prompt telling the user to add ingredients first.
* **`US-06` | View Recipe Details & Missing Ingredients** `[Priority: MVP]` `[Points: 3]` `[Sprint 2]`
  * **Story:** As a user, I want to open a recipe to read its instructions and clearly see which ingredients I have vs. what I'm missing.
  * **Acceptance Criteria:**
    * [ ] `GET /api/recipes/{id}` returns full instructions, quantities, and ingredient list.
    * [ ] UI visually distinguishes **Have** (green check) vs. **Missing** (gray/amber tag) based on the current pantry.

---

#### E4: Accounts & Saved Recipes
* **`US-07` | User Registration & Login** `[Priority: P1]` `[Points: 5]` `[Sprint 3]`
  * **Story:** As a user, I want to create an account and log in securely so my saved recipes and pantry belong to me.
  * **Acceptance Criteria:**
    * [ ] Passwords are hashed with BCrypt; `users` table enforces unique email.
    * [ ] `POST /api/auth/register` and `POST /api/auth/login` return a valid JWT.
    * [ ] React stores auth state in `AuthContext` and provides Login / Register forms with validation errors.
* **`US-08` | Save / Unsave Liked Recipes** `[Priority: P1]` `[Points: 3]` `[Sprint 3]`
  * **Story:** As a logged-in user, I want to bookmark recipes I like and view them in a "Saved Recipes" page so I can find favorites later.
  * **Acceptance Criteria:**
    * [ ] `POST /api/users/me/saved-recipes/{recipeId}` and `DELETE` require a valid JWT.
    * [ ] Recipe cards show a heart/bookmark toggle (prompts login if guest clicks it).
    * [ ] Dedicated `/saved` route lists all recipes bookmarked by the logged-in user.
* **`US-09` | Sync Pantry to User Account** `[Priority: P1]` `[Points: 3]` `[Sprint 3]`
  * **Story:** As a logged-in user, I want my pantry basket saved in the database so it stays synced across browsers and devices.
  * **Acceptance Criteria:**
    * [ ] `GET /api/users/me/pantry` and `PUT /api/users/me/pantry` persist pantry items in Postgres.
    * [ ] Logging in merges or loads the user's saved pantry cleanly.

---

#### E5: AI Recipe Chef
* **`US-10` | Generate New Recipe from Pantry with AI** `[Priority: P2]` `[Points: 5]` `[Sprint 4]`
  * **Story:** As a user, I want to click "Generate AI Recipe" using my pantry ingredients so I can get fresh ideas when dataset recipes don't fit.
  * **Acceptance Criteria:**
    * [ ] Backend uses Spring AI `ChatClient` with Structured Output mapped to a Java `record` (`title`, `prepTime`, `ingredients`, `steps`).
    * [ ] Frontend displays a loading state while waiting and renders the generated recipe cleanly.
    * [ ] Graceful error message if the AI provider times out or fails.
* **`US-11` | Customize AI Constraints & Save Generated Recipe** `[Priority: P2]` `[Points: 3]` `[Sprint 4]`
  * **Story:** As a logged-in user, I want to add preferences (e.g., "Under 20 mins", "Vegetarian") to my AI request and save the result to my Saved Recipes.
  * **Acceptance Criteria:**
    * [ ] User can pass optional dietary/time tags in the generation request.
    * [ ] Clicking "Save Recipe" persists the AI recipe into `recipes` (`is_ai_generated = true`) and links it to the user's Saved Recipes.

---

#### E6: Meal Planner & Production Polish
* **`US-12` | Weekly Meal Planner** `[Priority: P2]` `[Points: 5]` `[Sprint 5]`
  * **Story:** As a logged-in user, I want to assign my saved recipes to days of the week (Mon–Sun) so I can plan my meals ahead.
  * **Acceptance Criteria:**
    * [ ] `meal_plans` table stores `user_id`, `recipe_id`, `day_of_week`, and `meal_slot`.
    * [ ] UI displays a clean 7-day planner allowing add/remove from saved recipes.
* **`US-13` | Production Dockerization & CI Pipeline** `[Priority: P2]` `[Points: 3]` `[Sprint 5]`
  * **Story:** As a developer, I want automated tests, Dockerfiles, and a GitHub Actions workflow so the app builds and deploys reliably.
  * **Acceptance Criteria:**
    * [ ] Multi-stage `Dockerfile` for Spring Boot backend and Nginx-served React frontend.
    * [ ] GitHub Actions runs backend JUnit tests and frontend `npm run build` on every PR.

---
---
