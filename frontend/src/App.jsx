import { useEffect, useState } from "react";
import "./App.css";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

function App() {
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const controller = new AbortController();

    async function checkHealth() {
      try {
        setLoading(true);
        setError(null);

        const response = await fetch(`${API_URL}/api/health`, {
          signal: controller.signal,
        });

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.json();
        setStatus(data.status);
      } catch (err) {
        if (err.name === "AbortError") return;
        setError("Unable to reach backend API");
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    checkHealth();

    return () => controller.abort();
  }, []);

  return (
    <main className="app-container">
      <header className="app-header">
        <h1>Dikotla</h1>
        <p>Find recipes from what you already have in your kitchen.</p>

        <div className="health-badge">
          {loading && <span>Backend Status: Checking...</span>}
          {!loading && error && (
            <span className="status-error">Backend Status: DOWN ({error})</span>
          )}
          {!loading && !error && (
            <span className="status-up">Backend Status: {status}</span>
          )}
        </div>
      </header>
    </main>
  );
}

export default App;