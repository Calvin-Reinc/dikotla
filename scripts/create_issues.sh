#!/usr/bin/env bash
# Dikotla: creates labels, milestones, all 30 backlog issues, and (optionally) adds them to a GitHub Project.
#
# Usage (run from inside your cloned repo):
#   DRY_RUN=1 ./create_issues.sh                     # preview only, creates nothing
#   ./create_issues.sh                               # issues only
#   PROJECT_NUMBER=1 ./create_issues.sh              # issues + add to board + set fields
#
# Optional env vars:
#   OWNER=@me            project owner (use your org name for an org project)
#   PROJECT_NUMBER=      number from `gh project list --owner @me`
#   DRY_RUN=1            print what would happen
#
# Requirements: gh (authenticated: `gh auth refresh -s project`), jq (only needed when PROJECT_NUMBER is set).
# Safe to re-run: issues whose "US-xx | " / "TS-xx | " ID already exists are skipped.

set -uo pipefail

OWNER="${OWNER:-@me}"
PROJECT_NUMBER="${PROJECT_NUMBER:-}"
DRY_RUN="${DRY_RUN:-0}"

die()  { echo "ERROR: $*" >&2; exit 1; }
warn() { echo "  ! $*" >&2; }

command -v gh >/dev/null || die "GitHub CLI (gh) not found."
gh auth status >/dev/null 2>&1 || die "Not logged in. Run: gh auth login"
REPO=$(gh repo view --json nameWithOwner --jq .nameWithOwner 2>/dev/null) || die "Run this from inside your cloned GitHub repo."
echo "Repo: $REPO"
[[ -n "$PROJECT_NUMBER" ]] && { command -v jq >/dev/null || die "jq is required when PROJECT_NUMBER is set."; }

run() { if [[ "$DRY_RUN" == "1" ]]; then echo "  [dry-run] $*"; else "$@"; fi; }

# ---------------------------------------------------------------- labels
echo "== Labels"
create_label() { run gh label create "$1" --color "$2" --description "$3" --force >/dev/null; }
create_label mvp      0E8A16 "Must have for v1"
create_label p1       FBCA04 "Core post-MVP"
create_label p2       1D76DB "AI & polish"
create_label backend  5319E7 "Spring Boot / SQL"
create_label frontend D93F0B "React"
create_label devops   006B75 "Docker / CI / tooling"
create_label story    C5DEF5 "User story"
create_label tech     BFD4F2 "Technical task"

# ---------------------------------------------------------------- milestones
echo "== Milestones"
EXISTING_MS=$(gh api "repos/$REPO/milestones?state=all&per_page=100" --jq '.[].title' 2>/dev/null || true)
while IFS='|' read -r n desc; do
  [[ -z "$n" ]] && continue
  if grep -qxF "Sprint $n" <<<"$EXISTING_MS"; then
    echo "  skip Sprint $n"
  else
    echo "  create Sprint $n"
    run gh api "repos/$REPO/milestones" -f title="Sprint $n" -f description="$desc" >/dev/null
  fi
done <<'EOF'
0|Project setup & backend skeleton
1|Data model, seeding & ingredient search API
2|Suggestions & recipe detail API (MVP backend done)
3|React foundations & ingredient search UI
4|Pantry basket & suggestions UI
5|Recipe detail UI & MVP polish (MVP complete)
6|Accounts, saved recipes & pantry sync API
7|Accounts, saved recipes & pantry sync UI
8|AI generation & meal planner API
9|AI chef & meal planner UI
10|Docker, CI & frontend tests
EOF

# ---------------------------------------------------------------- project setup
PROJECT_ID=""
FIELDS_JSON=""
if [[ -n "$PROJECT_NUMBER" ]]; then
  echo "== Project fields"
  PROJECT_ID=$(gh project view "$PROJECT_NUMBER" --owner "$OWNER" --format json --jq .id) || die "Cannot open project $PROJECT_NUMBER."
  FIELDS_JSON=$(gh project field-list "$PROJECT_NUMBER" --owner "$OWNER" --format json --limit 100)
  have_field() { jq -e --arg n "$1" '.fields[] | select(.name==$n)' <<<"$FIELDS_JSON" >/dev/null 2>&1; }
  add_select() { have_field "$1" || { echo "  create field $1"; run gh project field-create "$PROJECT_NUMBER" --owner "$OWNER" --name "$1" --data-type SINGLE_SELECT --single-select-options "$2" >/dev/null; }; }
  add_select Priority "MVP,P1,P2"
  add_select Epic     "E1,E2,E3,E4,E5,E6"
  add_select Layer    "Backend,Frontend,DevOps"
  add_select Sprint   "Sprint 0,Sprint 1,Sprint 2,Sprint 3,Sprint 4,Sprint 5,Sprint 6,Sprint 7,Sprint 8,Sprint 9,Sprint 10"
  have_field Points || { echo "  create field Points"; run gh project field-create "$PROJECT_NUMBER" --owner "$OWNER" --name Points --data-type NUMBER >/dev/null; }
  FIELDS_JSON=$(gh project field-list "$PROJECT_NUMBER" --owner "$OWNER" --format json --limit 100)
  jq -e '.fields[] | select(.name=="Status") | .options[] | select(.name=="Sprint Ready")' <<<"$FIELDS_JSON" >/dev/null 2>&1 \
    || warn "Status has no 'Sprint Ready' option. Rename Status options in the project settings UI (Backlog, Sprint Ready, In Progress, Testing, Done); status will be skipped until then."
fi

field_id()  { jq -r --arg n "$1" '.fields[] | select(.name==$n) | .id' <<<"$FIELDS_JSON"; }
option_id() { jq -r --arg n "$1" --arg o "$2" '.fields[] | select(.name==$n) | .options[]? | select(.name==$o) | .id' <<<"$FIELDS_JSON"; }

set_select() { # item field option
  local fid oid; fid=$(field_id "$2"); oid=$(option_id "$2" "$3")
  if [[ -z "$fid" || -z "$oid" ]]; then warn "field '$2' / option '$3' not found; skipped"; return; fi
  gh project item-edit --id "$1" --project-id "$PROJECT_ID" --field-id "$fid" --single-select-option-id "$oid" >/dev/null
}
set_number() { # item field number
  local fid; fid=$(field_id "$2")
  [[ -z "$fid" ]] && { warn "field '$2' not found; skipped"; return; }
  gh project item-edit --id "$1" --project-id "$PROJECT_ID" --field-id "$fid" --number "$3" >/dev/null
}

# ---------------------------------------------------------------- issue creation
echo "== Issues"
EXISTING_ISSUES=$(gh issue list --state all --limit 500 --json title --jq '.[].title' 2>/dev/null || true)
CREATED=0; SKIPPED=0

lower() { echo "$1" | tr '[:upper:]' '[:lower:]'; }

# mk ID TITLE TYPE PRIORITY LAYER EPIC SPRINT_NUMBER POINTS STORY AC...
mk() {
  local id=$1 title=$2 type=$3 prio=$4 layer=$5 epic=$6 snum=$7 pts=$8 story=$9
  local sprint="Sprint $snum"
  shift 9
  local full="$id | $title"

  if grep -qF "$id | " <<<"$EXISTING_ISSUES"; then
    echo "  skip   $id (already exists)"; SKIPPED=$((SKIPPED+1)); return
  fi

  local body="**Story:** $story"$'\n\n'"**Acceptance Criteria:**"$'\n'
  local ac
  for ac in "$@"; do body+="- [ ] $ac"$'\n'; done
  body+=$'\n'"---"$'\n'"**Priority:** $prio · **Points:** $pts · **Layer:** $layer · **Epic:** $epic · **Sprint:** $sprint"
  body+=$'\n'"_Start with:_ \`gh issue develop <this issue number> --checkout\`"

  local labels="$type,$(lower "$prio"),$(lower "$layer")"

  if [[ "$DRY_RUN" == "1" ]]; then
    echo "  [dry-run] $full  [$labels]  milestone=$sprint  pts=$pts"
    return
  fi

  local url
  url=$(gh issue create --title "$full" --body "$body" --label "$labels" --milestone "$sprint") || { warn "failed to create $id"; return; }
  echo "  create $id -> $url"
  CREATED=$((CREATED+1))

  if [[ -n "$PROJECT_NUMBER" ]]; then
    local item status="Backlog"
    [[ "$snum" == "0" || "$snum" == "1" ]] && status="Sprint Ready"
    item=$(gh project item-add "$PROJECT_NUMBER" --owner "$OWNER" --url "$url" --format json --jq .id) || { warn "could not add $id to project"; return; }
    set_select "$item" Status   "$status"
    set_select "$item" Priority "$prio"
    set_select "$item" Epic     "$epic"
    set_select "$item" Layer    "$layer"
    set_select "$item" Sprint   "$sprint"
    set_number "$item" Points   "$pts"
  fi
  sleep 1   # be gentle with GitHub's secondary rate limits
}

# ================================================================ E1: Foundation & DevOps
mk "TS-01" "GitHub Project Board, Labels & Issues" tech MVP DevOps E1 0 1 \
  'As a developer, I want my GitHub Project board, labels, milestones and issues created from this backlog so every piece of work is tracked from day one.' \
  'A GitHub Project (v2) named `Dikotla` exists with Status columns: Backlog, Sprint Ready, In Progress, Testing, Done.' \
  'Custom fields exist on the board: Priority, Points, Sprint, Epic, Layer.' \
  'Labels exist for priority (mvp, p1, p2), layer (backend, frontend, devops) and type (story, tech).' \
  'One milestone per sprint (Sprint 0 to Sprint 10).' \
  'Every issue in the backlog has a matching GitHub issue with its acceptance criteria as a checklist, added to the board.' \
  'Sprint 0 and Sprint 1 issues are in Sprint Ready; everything else is in Backlog.'

mk "US-01B" "Walking Skeleton: API, Database & Health Check" story MVP Backend E1 0 2 \
  'As a developer, I want the Spring Boot API connected to PostgreSQL with Flyway so I can build features on a working backend pipeline.' \
  '`docker compose up` starts PostgreSQL cleanly with a persistent volume.' \
  'Spring Boot connects to Postgres and runs Flyway without errors.' \
  '`GET /api/health` returns `200 OK` (`{"status": "UP"}`).' \
  'Swagger UI (springdoc-openapi) is reachable and lists the health endpoint.' \
  'CORS is configured for `http://localhost:5173`.'

mk "US-01F" "Walking Skeleton: React Health Check" story MVP Frontend E1 3 2 \
  'As a developer, I want the React app to call the API so I know the full pipeline works end to end.' \
  'Vite + React app is scaffolded in `/frontend` with a `VITE_API_URL` env variable.' \
  'React displays the live API health status in the browser ("Backend Status: UP").' \
  'No CORS or console errors.'

# ================================================================ E2: Ingredient Dataset & Pantry
mk "US-02" "Seed Ingredient & Starter Recipe Dataset" story MVP Backend E2 1 3 \
  'As a developer, I want the database seeded with a real ingredient and starter recipe dataset on startup so search and suggestions work immediately.' \
  'Flyway creates `ingredients`, `recipes`, and `recipe_ingredients` tables.' \
  'Startup seeder loads normalized ingredients (e.g., name, category) and 50-100 starter recipes idempotently (does not duplicate on restart).' \
  'Row counts verified with a SQL query after two consecutive restarts.'

mk "US-03B" "Ingredient Search API" story MVP Backend E2 1 2 \
  'As a developer, I want an endpoint that searches ingredients by name so the UI can offer suggestions as the user types.' \
  '`GET /api/ingredients?q=tom` performs a case-insensitive partial match (capped at ~15 results).' \
  'Returns a list of `record` DTOs (id, name, category), not JPA entities.' \
  'Empty/blank `q` returns an empty list (not an error).' \
  'Verified in Swagger UI.'

mk "TS-02" "Global Exception Handling & Validation" tech MVP Backend E2 1 1 \
  'As a developer, I want consistent JSON error responses so the frontend can handle failures predictably.' \
  '`@RestControllerAdvice` returns a consistent error body (status, message, timestamp).' \
  'Missing resources return 404; invalid input returns 400.'

mk "TS-04" "React Foundations (Timeboxed Learning)" tech MVP Frontend E2 3 2 \
  'As a developer new to React, I want to learn the core concepts with small exercises so I can build the MVP UI with confidence.' \
  'Throwaway exercises completed (kept in `/frontend/playground` or a separate branch): components & props, `useState`, `useEffect` + `fetch`, lists/keys, conditional rendering.' \
  'A short `LEARNING.md` with notes and any questions to revisit.' \
  'Timeboxed to ~1-2 days; not blocked on perfection.'

mk "US-03F" "Ingredient Search Bar" story MVP Frontend E2 3 3 \
  'As a user, I want to type an ingredient name into a search bar and see matching suggestions so I can find items quickly.' \
  'React search bar debounces typing (~300ms) before hitting the API.' \
  'Displays matching ingredients as a clickable list.' \
  'Displays a friendly "No ingredients found" state when results are empty.' \
  'Loading and error states handled.'

mk "US-04" "Manage Pantry / Basket" story MVP Frontend E2 4 3 \
  'As a user, I want to add searched ingredients to my pantry basket and remove them so I can track what I currently have at home.' \
  'Clicking an ingredient adds it to the Pantry Basket (prevents duplicates).' \
  'Users can remove individual items or clear the entire basket.' \
  'Basket persists in `localStorage` across page refreshes (pre-login MVP behavior).'

# ================================================================ E3: Recipe Suggestions Engine
mk "US-05B" "Ranked Recipe Suggestions API" story MVP Backend E3 2 5 \
  'As a developer, I want an endpoint that ranks recipes by how many pantry ingredients match so the UI can show what the user can cook now.' \
  '`POST /api/recipes/suggest` accepts a list of `ingredientIds` and returns matching recipes sorted by match percentage descending.' \
  'Each result includes: id, title, prepTime, matchedCount, totalCount, missingCount, matchPercent.' \
  'Empty `ingredientIds` returns an empty list.' \
  'Recipes with zero matches are excluded.' \
  'Verified in Swagger UI with at least 3 different ingredient combinations.'

mk "US-06B" "Recipe Details API" story MVP Backend E3 2 2 \
  'As a developer, I want an endpoint returning a full recipe so the UI can show instructions and ingredients.' \
  '`GET /api/recipes/{id}` returns title, prep time, instructions, and ingredient list with quantity & unit.' \
  'Unknown id returns 404 using the global error format.'

mk "TS-03" "RecipeMatchService Unit Tests" tech MVP Backend E3 2 1 \
  'As a developer, I want unit tests on the matching logic so I can refactor it safely.' \
  'JUnit 5 + Mockito tests cover: full match, partial match, no match, empty pantry, sort order.'

mk "US-05F" "Suggestions UI" story MVP Frontend E3 4 3 \
  'As a user, I want to see recipe suggestions ranked by how many ingredients in my pantry match so I know what I can cook right now.' \
  '"Find Recipes" sends the pantry `ingredientIds` to `POST /api/recipes/suggest`.' \
  'Each recipe card shows: Title, Prep Time, Match % badge (e.g., `4/5 ingredients matched`), and count of missing items.' \
  'Empty pantry shows a clear prompt telling the user to add ingredients first.' \
  'Loading, empty-result and error states handled.'

mk "US-06F" "Recipe Detail Page" story MVP Frontend E3 5 3 \
  'As a user, I want to open a recipe to read its instructions and clearly see which ingredients I have vs. what I am missing.' \
  '`react-router-dom` routes: `/` (pantry + suggestions) and `/recipes/:id` (details).' \
  'UI visually distinguishes Have (green check) vs. Missing (gray/amber tag) based on the current pantry.' \
  'Back navigation keeps the pantry intact.'

mk "TS-05" "MVP Polish & Demo" tech MVP Frontend E3 5 2 \
  'As a developer, I want to polish and demo the MVP so I can call v1 done.' \
  'Works on desktop & mobile viewports with zero console errors.' \
  'README documents how to run the whole stack locally.' \
  'Git tag `v1.0-mvp` created from `main`.'

# ================================================================ E4: Accounts & Saved Recipes
mk "US-07B" "Registration & Login API" story P1 Backend E4 6 3 \
  'As a developer, I want secure registration and login endpoints so users can own their data.' \
  'Passwords are hashed with BCrypt; `users` table enforces unique email.' \
  '`POST /api/auth/register` and `POST /api/auth/login` return a valid JWT.' \
  '`JwtAuthFilter` + `SecurityConfig` protect `/api/users/**`; public endpoints (ingredients, recipes, auth, health) stay open.' \
  'Duplicate email returns 409; bad credentials return 401.'

mk "US-08B" "Saved Recipes API" story P1 Backend E4 6 2 \
  'As a developer, I want endpoints to save and list a user liked recipes.' \
  '`POST /api/users/me/saved-recipes/{recipeId}` and `DELETE` require a valid JWT.' \
  '`GET /api/users/me/saved-recipes` returns the user bookmarked recipes.' \
  'Saving twice is idempotent.'

mk "US-09B" "Pantry Sync API" story P1 Backend E4 6 2 \
  'As a developer, I want to persist a logged-in user pantry in Postgres.' \
  '`GET /api/users/me/pantry` and `PUT /api/users/me/pantry` persist pantry items.' \
  '`PUT` replaces the stored pantry with the submitted list.'

mk "TS-06" "Auth Integration Tests" tech P1 Backend E4 6 1 \
  'As a developer, I want integration tests around auth so security regressions get caught.' \
  '`@SpringBootTest`/`@WebMvcTest` tests cover register, login, and a protected endpoint with and without a token.'

mk "US-07F" "Login & Register Pages" story P1 Frontend E4 7 3 \
  'As a user, I want to create an account and log in so my saved recipes and pantry belong to me.' \
  'React stores auth state in `AuthContext` and provides Login / Register forms with validation errors.' \
  'Centralized `apiClient` injects `Authorization: Bearer <token>`.' \
  '`<ProtectedRoute />` guards logged-in-only routes.'

mk "US-08F" "Save Recipes UI" story P1 Frontend E4 7 3 \
  'As a logged-in user, I want to bookmark recipes I like and view them in a "Saved Recipes" page so I can find favorites later.' \
  'Recipe cards show a heart/bookmark toggle (prompts login if guest clicks it).' \
  'Dedicated `/saved` route lists all recipes bookmarked by the logged-in user.'

mk "US-09F" "Pantry Sync UI" story P1 Frontend E4 7 2 \
  'As a logged-in user, I want my pantry to stay synced across browsers and devices.' \
  'Logging in merges the `localStorage` pantry with the saved pantry cleanly (no duplicates, no lost items).' \
  'Pantry changes while logged in are saved to the API.'

# ================================================================ E5: AI Recipe Chef
mk "US-10B" "AI Recipe Generation API" story P2 Backend E5 8 3 \
  'As a developer, I want an endpoint that generates a recipe from pantry items using Spring AI.' \
  'Spring AI `ChatClient` with Structured Output mapped to a Java `record` (title, prepTime, ingredients, steps).' \
  '`POST /api/ai/recipes/generate` accepts ingredient names/ids.' \
  'Timeouts/provider failures return a clean error (e.g., 503) using the global error format.' \
  'API key is read from environment variables, never committed.'

mk "US-11B" "AI Constraints & Save Generated Recipe API" story P2 Backend E5 8 2 \
  'As a developer, I want to support optional preferences and persisting AI recipes.' \
  'Generation request accepts optional dietary/time tags.' \
  'Save endpoint persists the AI recipe into `recipes` (`is_ai_generated = true`) and links it to the user Saved Recipes.'

mk "US-12B" "Weekly Meal Planner API" story P2 Backend E6 8 2 \
  'As a developer, I want endpoints to manage a user weekly meal plan.' \
  '`meal_plans` table stores `user_id`, `recipe_id`, `day_of_week`, and `meal_slot`.' \
  '`MealPlanController` supports list, add and remove for the logged-in user.'

mk "US-10F" "AI Chef Modal" story P2 Frontend E5 9 3 \
  'As a user, I want to click "Generate AI Recipe" using my pantry so I can get fresh ideas when dataset recipes do not fit.' \
  'Frontend displays a loading state while waiting and renders the generated recipe cleanly.' \
  'Graceful error message if the AI provider times out or fails.'

mk "US-11F" "AI Preferences & Save UI" story P2 Frontend E5 9 2 \
  'As a logged-in user, I want to add preferences (e.g., "Under 20 mins", "Vegetarian") and save the result to my Saved Recipes.' \
  'Tag picker (Quick, Vegetarian, High Protein) is sent with the request.' \
  '"Save Recipe" saves the result and it appears on `/saved`.'

mk "US-12F" "Weekly Meal Planner UI" story P2 Frontend E6 9 3 \
  'As a logged-in user, I want to assign my saved recipes to days of the week (Mon-Sun) so I can plan my meals ahead.' \
  '`/planner` displays a clean 7-day grid allowing add/remove from saved recipes.' \
  'Plan persists after refresh.'

# ================================================================ E6: Deployment
mk "US-13" "Production Dockerization & CI Pipeline" story P2 DevOps E6 10 3 \
  'As a developer, I want Dockerfiles and a GitHub Actions workflow so the app builds and deploys reliably.' \
  'Multi-stage `Dockerfile` for Spring Boot backend and Nginx-served React frontend.' \
  'Full stack boots from `docker compose` using production images.' \
  'GitHub Actions runs backend JUnit tests and frontend `npm run build` on every PR.'

mk "TS-07" "Frontend Component Tests" tech P2 Frontend E6 10 2 \
  'As a developer, I want basic Vitest component tests so UI regressions are caught in CI.' \
  'Vitest + React Testing Library set up.' \
  'Tests cover at least `<PantryBasket />` and `<RecipeCard />`.' \
  'Tests run in the CI workflow.'

echo
echo "Done. Created: $CREATED  Skipped: $SKIPPED"
[[ "$DRY_RUN" == "1" ]] && echo "(dry run: nothing was actually created)"
echo "Next: gh issue list --label mvp   |   gh project item-list ${PROJECT_NUMBER:-<n>} --owner $OWNER"
