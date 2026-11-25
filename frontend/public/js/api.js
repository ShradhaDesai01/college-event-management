// All pages use a relative API path. Nginx forwards /api to Spring Boot.
// For a separate local frontend server, set window.API_BASE_URL before this file loads.
const API_BASE_URL = window.API_BASE_URL || "/api";
async function apiRequest(path, options = {}) {
  const token = localStorage.getItem("cem_token");
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  if (response.status === 204) return null;
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(payload.error || payload.message || `Request failed (${response.status})`);
  return payload;
}
