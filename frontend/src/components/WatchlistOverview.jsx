import { useEffect, useState } from 'react';
import { api } from '../api.js';

export default function WatchlistOverview({ category, onNavigate }) {
  const [watchlists, setWatchlists] = useState([]);
  const [newName, setNewName] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  function load() {
    setLoading(true);
    api.getWatchlists()
      .then(setWatchlists)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }

  useEffect(load, []);

  async function createList(e) {
    e.preventDefault();
    if (!newName.trim()) return;
    try {
      await api.createWatchlist(newName.trim());
      setNewName('');
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function deleteList(id) {
    if (!confirm('Liste wirklich löschen?')) return;
    try {
      await api.deleteWatchlist(id);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function toggleShare(list) {
    try {
      await api.shareWatchlist(list.id, !list.shared);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <button className="link-button" onClick={() => onNavigate({ name: 'home' })}>← Zurück</button>
      <h2>{category === 'Serie' ? 'Serien' : 'Filme'}</h2>
      {error && <p className="error">{error}</p>}

      <button
        className="list-row"
        onClick={() => onNavigate({ name: 'detail', category, watchlistId: null, watchlistName: 'Alle' })}
      >
        Alle
      </button>

      {loading && <p>Lade Listen…</p>}
      {watchlists.map((list) => (
        <div key={list.id} className="list-row-wrapper">
          <button
            className="list-row"
            onClick={() => onNavigate({ name: 'detail', category, watchlistId: list.id, watchlistName: list.name })}
          >
            {list.name} {list.shared ? '👥' : ''}
          </button>
          <button className="icon-button" title="Freigeben" onClick={() => toggleShare(list)}>
            {list.shared ? '🔓' : '🔒'}
          </button>
          <button className="icon-button" title="Löschen" onClick={() => deleteList(list.id)}>🗑️</button>
        </div>
      ))}

      <form onSubmit={createList} className="inline-form">
        <input value={newName} onChange={(e) => setNewName(e.target.value)} placeholder="Neue Liste" />
        <button type="submit">+ Liste</button>
      </form>
    </div>
  );
}
