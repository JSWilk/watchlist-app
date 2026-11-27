const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

function getUserId() {
  return localStorage.getItem('userId');
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  const userId = getUserId();
  if (userId) {
    headers['X-User-Id'] = userId;
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });

  if (!response.ok) {
    let message = `Fehler ${response.status}`;
    try {
      const body = await response.json();
      if (body?.error) message = body.error;
    } catch {
      // response had no JSON body
    }
    throw new Error(message);
  }

  if (response.status === 204) return null;
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export const api = {
  getUsers: () => request('/users'),
  createUser: (displayName) => request('/users', { method: 'POST', body: JSON.stringify({ displayName }) }),

  getWatchlists: () => request('/watchlists'),
  createWatchlist: (name) => request('/watchlists', { method: 'POST', body: JSON.stringify({ name }) }),
  deleteWatchlist: (id) => request(`/watchlists/${id}`, { method: 'DELETE' }),
  shareWatchlist: (id, shared) => request(`/watchlists/${id}/share`, { method: 'PUT', body: JSON.stringify({ shared }) }),

  getTitles: (params) => {
    const query = new URLSearchParams(
      Object.entries(params).filter(([, v]) => v !== undefined && v !== null && v !== '')
    );
    return request(`/titles?${query.toString()}`);
  },
  getRandomTitle: (category, watchlistId) => {
    const query = new URLSearchParams(
      Object.entries({ category, watchlistId }).filter(([, v]) => v !== undefined && v !== null && v !== '')
    );
    return request(`/titles/random?${query.toString()}`);
  },
  addTitle: (data) => request('/titles', { method: 'POST', body: JSON.stringify(data) }),
  updateTitle: (id, data) => request(`/titles/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  setWatched: (id, watched) => request(`/titles/${id}/watched`, { method: 'PUT', body: JSON.stringify({ watched }) }),
  deleteTitleEverywhere: (id) => request(`/titles/${id}`, { method: 'DELETE' }),
  removeTitleFromWatchlist: (titleId, watchlistId) =>
    request(`/titles/${titleId}/watchlists/${watchlistId}`, { method: 'DELETE' }),

  getRatings: (titleId) => request(`/titles/${titleId}/ratings`),
  setRating: (titleId, value) => request(`/titles/${titleId}/ratings`, { method: 'PUT', body: JSON.stringify({ value }) }),

  searchTmdb: (query, category) => {
    const q = new URLSearchParams(
      Object.entries({ query, category }).filter(([, v]) => v !== undefined && v !== null && v !== '')
    );
    return request(`/tmdb/search?${q.toString()}`);
  },
  getTmdbDetails: (tmdbId, category) => request(`/tmdb/${tmdbId}/details?category=${encodeURIComponent(category)}`),
};

export function getCurrentUserId() {
  const id = getUserId();
  return id ? Number(id) : null;
}

export function setCurrentUserId(id) {
  localStorage.setItem('userId', String(id));
}

export function clearCurrentUserId() {
  localStorage.removeItem('userId');
}
