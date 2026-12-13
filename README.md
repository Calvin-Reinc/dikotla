# Dikotla

**Find something delicious to make with what you already have.**

Dikotla is a recipe-planning app that matches your pantry ingredients to recipes. Search for ingredients, add them to your pantry, and explore suggestions ranked by how much of each recipe you can make.

## What you can do

- Search the ingredient list and build a pantry.
- Keep your pantry between visits with browser storage.
- See recipe suggestions ranked by ingredient match, including what you have and what is missing.
- Open a recipe to view its ingredients, quantities, preparation time, servings, and instructions.

## MVP DEMO

**Demo:** https://dikotla.vercel.app
- "Note: Initial request may take a few seconds if the backend container is waking up."

<p align="center">
  <img src="docs/screenshots/demo.gif" width="60%" alt="Suggestions" />
</p>

<p align="center">
  <img src="docs/screenshots/ipad.png" width="48%" alt="Suggestions" />
  <img src="docs/screenshots/iphone.png" width="48%" alt="Recipe detail" />
</p>

## About
### Build In Progress

- The MVP is running. You can send a query to get ingredients by name, and get suggested recipes(API)
- Frontend is connected to the Api, it renders suggested recipes and search bar to send query.
- If you want to see the full scope of the project. Head to BACKLOG.md
  
## Built with

- **Backend:** Java 21, Spring Boot 4, Spring MVC, Spring Data JPA, Bean Validation
- **Database:** PostgreSQL 16, with Flyway schema migrations
- **Frontend:** React 19, React Router, and Vite
- **Local database setup:** Docker Compose
- **SDLC:** Agile/Scrum

## Before you start

Install:

- Docker with Docker Compose
- Java 21
- Node.js 20+ and npm

## Run Dikotla locally

Start each part in its own terminal.

### 1. Start the database

From the repository root, run:

```bash
docker compose up -d
```

This starts PostgreSQL on port `5432`. The local development database is configured in `docker-compose.yml`.

### 2. Start the backend

In a new terminal:

```bash
cd backend
./mvnw spring-boot:run
```

The backend starts at `http://localhost:8080`. On startup, Flyway creates the database schema and the app loads its initial ingredient and recipe data.

### 3. Start the frontend

In another terminal:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open the local URL printed by Vite (by default, `http://localhost:5173`). The provided `.env.example` points the frontend at the local backend.

## Useful URLs

| What | URL |
| --- | --- |
| Dikotla app | [http://localhost:5173](http://localhost:5173) |
| API documentation | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| Backend health check | [http://localhost:8080/api/health](http://localhost:8080/api/health) |

## MVP API

| Method | Endpoint | What it does |
| --- | --- | --- |
| `GET` | `/api/health` | Confirms the backend is running. |
| `GET` | `/api/ingredients?q={query}` | Searches ingredients. The `q` query parameter is optional. |
| `POST` | `/api/recipes/suggest` | Returns recipes matching the supplied pantry ingredient IDs. |
| `GET` | `/api/recipes/{id}` | Returns a recipe's details and ingredients. |

Example request to get recipe suggestions:

```http
POST /api/recipes/suggest
Content-Type: application/json
```

```json
{
  "ingredientIds": [1, 2, 3]
}
```

## Repository layout

```text
backend/          Spring Boot API and Flyway migrations
frontend/         React application
docker-compose.yml  Local PostgreSQL service
```
