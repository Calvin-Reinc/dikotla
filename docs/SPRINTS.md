### Agile Rules of Engagement (Solo Sprint Guide)
* **Sprint Cadence:** 1 week per sprint maximum (Sprint 0 is 2–3 days).
* **Git Flow:**  We never push features straight to `main`.
* **Global Definition of Done (DoD):**
  1. Code compiles with zero errors/warnings.
  2. Backend endpoint tested via Swagger UI / `curl` / Postman.
  3. React UI verified on desktop & mobile viewports with zero console errors.
  4. Story moved to **Done** on the GitHub Project board.

---

### Sprint 0: The Walking Skeleton (Days 1–3)
* **Sprint Goal:** Stand up the monorepo, PostgreSQL container, and verify Spring Boot $\leftrightarrow$ React communication.
* **Stories:** `US-01` (2 pts)
* **Tasks:**
  * **DevOps/DB:** Create monorepo (`/backend`, `/frontend`, `docker-compose.yml` for PostgreSQL 16).
  * **Backend:** Generate project via Spring Initializr (Java 21, Spring Web, Data JPA, PostgreSQL, Flyway, Validation). Add `HealthController` + `CorsConfig`.
  * **Frontend:** Scaffold Vite + React app. Add a basic `App.jsx` fetch call to `/api/health`.
* **Learning Focus:** Spring Boot project layout (`application.yml`, `@RestController`), CORS, Vite environment variables (`VITE_API_URL`).
* **Sprint Demo Check:** Run `docker compose up`, start backend + frontend, and see `"Backend Status: UP"` rendered on `localhost:5173`.

---

### Sprint 1: Ingredient Dataset & Pantry Basket — *MVP Part 1* (Week 1)
* **Sprint Goal:** Users can search real ingredients from a seeded dataset and build their pantry basket.
* **Stories:** `US-02`, `US-03`, `US-04` (9 pts total)
* **Tasks:**
  * **DB:** Write `V1__init_schema.sql` (`ingredients`, `recipes`, `recipe_ingredients`). Prepare `ingredients.json` / `recipes.json` dataset in `src/main/resources/data/`.
  * **Backend:**
    * Create `Ingredient` JPA entity + `IngredientRepository` (`findTop15ByNameContainingIgnoreCase`).
    * Build `DataSeeder` (`CommandLineRunner`) to populate Postgres on first boot.
    * Build `IngredientController` (`GET /api/ingredients?q=`) returning a Java `record` DTO.
  * **Frontend:**
    * Build `<IngredientSearch />` with debounced `useEffect` API fetching.
    * Build `<PantryBasket />` powered by `useState` + `localStorage` persistence.
* **Learning Focus:** JPA `@Entity` & Repositories vs. raw JDBC, Java `record` DTOs, React `useState`, `useEffect`, and passing state/callbacks between parent and child components.
* **Sprint Demo Check:** Type `"chick"` or `"garl"` $\rightarrow$ add 3 ingredients $\rightarrow$ refresh browser $\rightarrow$ confirm the 3 items remain in the basket.

---

### Sprint 2: Recipe Suggestions Engine — *MVP Complete!* (Week 2)
* **Sprint Goal:** Users get ranked recipe suggestions from their pantry and can inspect full recipe instructions.
* **Stories:** `US-05`, `US-06` (8 pts total)
* **Tasks:**
  * **DB:** Seed 50–100 starter recipes linked to your `ingredients` table.
  * **Backend:**
    * Model `Recipe` and `RecipeIngredient` (`@ManyToOne` with quantity & unit).
    * Implement `RecipeMatchService` + `POST /api/recipes/suggest` (calculates matched vs. missing ingredients and sorts by highest match %).
    * Implement `GET /api/recipes/{id}` for full details.
  * **Frontend:**
    * Install `react-router-dom` (`/` for Pantry + Suggestions, `/recipes/:id` for Recipe Details).
    * Build `<RecipeGrid />`, `<RecipeCard />` (showing match badge), and `<RecipeDetail />` highlighting owned vs. missing ingredients.
* **Learning Focus:** JPA entity relationships (`@OneToMany` / `@ManyToOne`), custom JPQL/SQL queries, React Router dynamic routes (`useParams`), and conditional CSS styling.
* **Sprint Demo Check:** Add *eggs, tomato, onion* $\rightarrow$ click "Find Recipes" $\rightarrow$ see *Shakshuka / Omelette* ranked at the top $\rightarrow$ click it and see missing items highlighted.

---

### Sprint 3: User Accounts & Saved Recipes (Week 3)
* **Sprint Goal:** Users can register, log in with JWT, persist their pantry, and bookmark favorite recipes.
* **Stories:** `US-07`, `US-08`, `US-09` (11 pts total)
* **Tasks:**
  * **DB:** Write `V2__users_and_saved.sql` (`users`, `saved_recipes`, `user_pantry_items`).
  * **Backend:**
    * Add `spring-boot-starter-security` + JJWT library.
    * Build `JwtAuthFilter` (`OncePerRequestFilter`), `SecurityConfig`, `AuthController` (`/register`, `/login`), and `UserController` (`/me/saved-recipes`, `/me/pantry`).
  * **Frontend:**
    * Create `AuthContext` (`useContext`) to track JWT + current user.
    * Build `/login` and `/register` pages + `<ProtectedRoute />` wrapper for `/saved`.
    * Create a centralized `apiClient` helper that injects `Authorization: Bearer <token>`.
* **Learning Focus:** Mapping your Jakarta EE `Filter` knowledge to Spring Security's `SecurityFilterChain`, stateless JWT auth, React Context API (`useContext`), and protected client routing.
* **Sprint Demo Check:** Register a new account $\rightarrow$ log in $\rightarrow$ heart a recipe $\rightarrow$ open `/saved` in a fresh browser tab $\rightarrow$ confirm saved recipes & pantry load from Postgres.

---

### Sprint 4: AI Recipe Generator (Week 4)
* **Sprint Goal:** Users can generate brand-new recipes from their pantry using Spring AI and save them.
* **Stories:** `US-10`, `US-11` (8 pts total)
* **Tasks:**
  * **DB:** Write `V3__add_ai_flag_to_recipes.sql` (`is_ai_generated BOOLEAN DEFAULT FALSE`, `created_by_user_id`).
  * **Backend:**
    * Add **Spring AI** starter (configured for Gemini, OpenAI, or local Ollama).
    * Build `AiRecipeService` using `ChatClient` + `.entity(GeneratedRecipeDto.class)` so the LLM always outputs structured JSON mapped to a Java `record`.
    * Build `POST /api/ai/recipes/generate` and endpoint to save generated recipes.
  * **Frontend:**
    * Build `<AiChefModal />` with optional tags (*Quick, Vegetarian, High Protein*), loading spinner, error alert, and "Save to My Recipes" button.
* **Learning Focus:** Spring AI `ChatClient`, prompt engineering with Structured Outputs, handling slow/async UI loading states and timeouts gracefully in React.
* **Sprint Demo Check:** With 4 random pantry items + `"Under 20 mins"` tag $\rightarrow$ click "Generate with AI" $\rightarrow$ view structured recipe $\rightarrow$ click "Save" $\rightarrow$ confirm it appears on `/saved`.

---

### Sprint 5: Meal Planner, Testing & Deployment (Week 5)
* **Sprint Goal:** Add a weekly meal planner, automated tests, and production Docker deployment.
* **Stories:** `US-12`, `US-13` (8 pts total)
* **Tasks:**
  * **DB & Backend:** Write `V4__meal_plans.sql`, `MealPlanController`, plus JUnit 5 + Mockito unit tests for `RecipeMatchService` and integration tests for `AuthController`.
  * **Frontend:** Build `/planner` 7-day grid + add basic Vitest component tests.
  * **DevOps:** Write production `Dockerfile` for `/backend` and `/frontend` (Nginx) + `.github/workflows/ci.yml`.
* **Learning Focus:** Spring Boot testing (`@WebMvcTest` / `@SpringBootTest`), multi-stage Docker builds, GitHub Actions CI.
* **Sprint Demo Check:** GitHub Actions passes green on PR; full stack boots cleanly from production Docker containers; assign a saved recipe to *Monday Dinner* and refresh.

---

### Quick Tip Before You Start Sprint 0
Want me to generate the **starter `docker-compose.yml`**, **`V1__init_schema.sql`**, and a **50-ingredient starter JSON dataset** next so you can knock out Sprint 0 and the database part of Sprint 1 tonight?
