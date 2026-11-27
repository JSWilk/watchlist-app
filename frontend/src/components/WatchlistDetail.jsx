import { useEffect, useState } from 'react';
import { api } from '../api.js';
import TitleEntry from './TitleEntry.jsx';

export default function WatchlistDetail({ watchlistId, watchlistName, onNavigate }) {
  const [titles, setTitles] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({ search: '', category: '', watched: '', lengthMin: '', lengthMax: '', sortBy: '' });
  const [picked, setPicked] = useState(null);
  const [pickError, setPickError] = useState(null);

  function load() {
    setLoading(true);
    api.getTitles({ listId: watchlistId ?? undefined, ...filters })
      .then(setTitles)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }

  useEffect(load, [watchlistId, filters]);

  async function pickRandom() {
    setPickError(null);
    try {
      const title = await api.getRandomTitle(filters.category || undefined, watchlistId ?? undefined);
      setPicked(title);
    } catch (err) {
      setPickError(err.message);
    }
  }

  async function markPickedWatched() {
    await api.setWatched(picked.id, true);
    setPicked(null);
    load();
  }

  return (
    <div>
      <button className="link-button" onClick={() => onNavigate({ name: 'overview' })}>← Zurück</button>
      <h2>{watchlistName}</h2>
      {error && <p className="error">{error}</p>}

      <div className="filter-bar">
        <input
          placeholder="Suchen…"
          value={filters.search}
          onChange={(e) => setFilters((f) => ({ ...f, search: e.target.value }))}
        />
        <select
          value={filters.category}
          onChange={(e) => setFilters((f) => ({ ...f, category: e.target.value }))}
        >
          <option value="">Film &amp; Serie</option>
          <option value="Film">Nur Filme</option>
          <option value="Serie">Nur Serien</option>
        </select>
        <select
          value={filters.watched}
          onChange={(e) => setFilters((f) => ({ ...f, watched: e.target.value }))}
        >
          <option value="">Alle</option>
          <option value="false">Ungesehen</option>
          <option value="true">Gesehen</option>
        </select>
        <input
          type="number"
          placeholder="Min. Länge"
          value={filters.lengthMin}
          onChange={(e) => setFilters((f) => ({ ...f, lengthMin: e.target.value }))}
        />
        <input
          type="number"
          placeholder="Max. Länge"
          value={filters.lengthMax}
          onChange={(e) => setFilters((f) => ({ ...f, lengthMax: e.target.value }))}
        />
        <select
          value={filters.sortBy}
          onChange={(e) => setFilters((f) => ({ ...f, sortBy: e.target.value }))}
        >
          <option value="">Sortierung</option>
          <option value="provider">Anbieter</option>
          <option value="length">Länge</option>
        </select>
      </div>

      <button className="primary-button" onClick={pickRandom}>🎲 Zufälliger Pick</button>
      {pickError && <p className="error">{pickError}</p>}

      {picked && (
        <div className="pick-result">
          <p>Dein Pick: <strong>{picked.name}</strong></p>
          <button onClick={markPickedWatched}>Jetzt ansehen</button>
          <button onClick={pickRandom}>Neuer Film</button>
          <button className="link-button" onClick={() => setPicked(null)}>Schließen</button>
        </div>
      )}

      {loading && <p>Lade…</p>}
      {!loading && titles.length === 0 && <p>Keine Titel gefunden.</p>}
      {titles.map((title) => (
        <TitleEntry key={title.id} title={title} watchlistId={watchlistId} onChanged={load} />
      ))}
    </div>
  );
}
