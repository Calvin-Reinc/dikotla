import { useState } from "react";
import { apiClient, AUTH_STORAGE_KEY } from "../api/apiClient";
import { AuthContext } from "./useAuth";

function readStoredAuth() {
  try {
    const raw = localStorage.getItem(AUTH_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed?.token && parsed?.email) {
      return { token: parsed.token, email: parsed.email };
    }
    return null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(readStoredAuth);

  function saveAuth(data) {
    const nextAuth = { token: data.token, email: data.email };
    try {
      localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(nextAuth));
    } catch {
      // Ignore storage errors in restricted browsing modes
    }
    setAuth(nextAuth);
  }

  async function login(email, password) {
    const data = await apiClient("/api/auth/login", {
      method: "POST",
      body: { email, password },
    });
    saveAuth(data);
    return data;
  }

  async function register(email, password) {
    const data = await apiClient("/api/auth/register", {
      method: "POST",
      body: { email, password },
    });
    saveAuth(data);
    return data;
  }

  function logout() {
    try {
      localStorage.removeItem(AUTH_STORAGE_KEY);
    } catch {
      // Ignore storage errors in restricted browsing modes
    }
    setAuth(null);
  }

  const value = {
    user: auth ? { email: auth.email } : null,
    token: auth?.token ?? null,
    isAuthenticated: Boolean(auth?.token),
    login,
    register,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}