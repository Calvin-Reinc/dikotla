# Dikotla: Issue → PR Cheatsheet (Terminal + Web UI)

One issue = one branch = one PR. Never commit straight to `main`.

```text
 TERMINAL                         WEB UI                        TERMINAL
 pull main → start issue →  push  →  create PR → merge  →  sync main → next issue
```

Board stages: `Sprint Ready` → `In Progress` → `Testing` → `Done`

---

## Part 1: Terminal (start the issue)

### 1. Pull the latest `main`
```bash
git switch main
git pull
```

### 2. Find the issue number (`N`)
`N` is the `#` number GitHub gave the issue, not the `US-01B` ID.
```bash
gh issue list --milestone "Sprint 0"
gh issue list --search "US-01B"
```

### 3. Start the issue (creates a branch linked to it)
```bash
gh issue develop <N> --checkout --base main
```
Example: `gh issue develop 2 --checkout --base main`

Want your own branch name? Add `--name feature/us-01b-skeleton`.

*(No `gh`? `git switch -c feature/us-01b-skeleton` works too. The PR's `Closes #N` still links it.)*

### 4. Work and commit small
```bash
git add -p
git commit -m "US-01B: add docker-compose for PostgreSQL"
```
Commit format: `<ISSUE-ID>: <what you did>`

### 5. Check before pushing

| Layer | Check |
| :--- | :--- |
| **Backend** | `./mvnw test` passes · app starts clean · endpoint tried in Swagger/`curl` · Flyway works on a fresh DB (`docker compose down -v && docker compose up -d`) |
| **Frontend** | `npm run build` passes · `npm run lint` clean · desktop + mobile width · zero console errors · loading/empty/error states |

### 6. Push
```bash
git push -u origin HEAD
```

---

## Part 2: Web UI (PR, merge, board)

### 7. Move the card to **In Progress**
On the project board, when you start (do this at step 3 if you like).

### 8. Create the PR
1. Open the repo on GitHub. After a push you get a yellow banner **"Compare & pull request"**. Click it.
   (Otherwise: **Pull requests → New pull request**, base `main`, compare your branch.)
2. **Title:** `US-01B: Walking skeleton API, DB & health check`
3. **Description:** must contain `Closes #<N>` (this closes the issue and moves the card to Done on merge).
   ```markdown
   Closes #2

   ## What
   - one-line summary

   ## How I tested
   - Swagger/curl request used, or screenshots
   ```
4. Click **Create pull request**.
5. Move the card to **Testing**.

### 9. Review your own PR
Open the **Files changed** tab and read it like a reviewer: leftover `System.out`/`console.log`, secrets, commented-out code, unrelated changes. Fix with more commits and `git push` (the PR updates itself). Tick the acceptance-criteria boxes in the issue.

### 10. Merge
1. Click **Squash and merge** → **Confirm**.
2. Click **Delete branch**.
3. Check the card is in **Done** (drag it if not).

---

## Part 3: Terminal (sync and go again)

### 11. Sync `main` and clean up
```bash
git switch main
git pull
git fetch --prune
git branch -D <your-branch-name>      # squash merges need -D, not -d
```
Then go back to Part 1, step 2, for the next issue.

---

## Optional: PR template
Save as `.github/pull_request_template.md` so the web UI pre-fills your PR description:

```markdown
Closes #

## What
-

## How I tested
-

## Checklist
- [ ] Acceptance criteria ticked in the issue
- [ ] Backend: tests pass + endpoint tried in Swagger/curl
- [ ] Frontend: build passes, no console errors, mobile checked
- [ ] No secrets or debug leftovers
```

---

## Quick fixes

| Problem | Fix |
| :--- | :--- |
| `gh issue develop` fails | Make sure `main` exists on GitHub (`git push -u origin main`) |
| Committed on `main` by mistake | `git branch feature/x && git reset --hard origin/main && git switch feature/x` |
| `main` moved while you worked | `git fetch && git rebase origin/main`, then `git push --force-with-lease` |
| No "Compare & pull request" banner | Pull requests → New pull request → pick your branch |
| PR didn't close the issue | The description needs `Closes #N` exactly; edit the PR description |
| Card didn't move to Done | Project → Workflows → enable *Item closed* and *Pull request merged* |
| Undo last commit, keep changes | `git reset --soft HEAD~1` |
| Pushed a secret | Rotate it first, then clean history. Deleting the commit alone is not enough |

---

## Sprint 0 first run
1. Make sure `main` has at least one commit on GitHub.
2. **TS-01:** commit `create_issues.sh` under `scripts/` on a branch, push, open the PR on the web, merge.
3. **US-01B:** monorepo, `docker-compose.yml`, Spring Boot skeleton, health endpoint, Swagger. Follow Parts 1–3.
