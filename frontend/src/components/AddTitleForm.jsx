import { useEffect, useState } from 'react';
import { api } from '../api.js';

export default function AddTitleForm({ onNavigate }) {
  const [category, setCategory] = useState('Film');
  const [name, setName] = useState('');
  const [lengthMinutes, setLengthMinutes] = useState('');
  const [seasons, setSeasons] = useState('');
  const [provider, setProvider] = useState('');
  const [watchlists, setWatchlists] = useState([]);
  const [selectedLists, setSelectedLists] = useState([]);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const [tmdbQuery, setTmdbQuery] = useState('');
  const [tmdbResults, setTmdbResults] = useState([]);
  const [tmdbError, setTmdbError] = useState(null);
  const [tmdbLoading, setTmdbLoading] = useState(false);

  useEffect(() => {
    api.getWatchlists().then(setWatchlists).catch(() => {});
  }, []);

  useEffect(() => {
    const query = tmdbQuery.trim();
    if (query.length < 2) {
      setTmdbResults([]);
      setTmdbError(null);
      return;
    }
    setTmdbLoading(true);
    const timeout = setTimeout(() => {
      api.searchTmdb(query)
        .then((results) => {
          setTmdbResults(results);
          setTmdbError(null);
        })
        .catch((err) => setTmdbError(err.message))
        .finally(() => setTmdbLoading(false));
    }, 350);
    return () => clearTimeout(timeout);
  }, [tmdbQuery]);

  function toggleList(id) {
    setSelectedLists((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  }

  async function pickTmdbResult(result) {
    setName(result.name);
    setCategory(result.category);
    try {
      const details = await api.getTmdbDetails(result.tmdbId, result.category);
      if (details.lengthMinutes) setLengthMinutes(String(details.lengthMinutes));
      if (details.seasons) setSeasons(String(details.seasons));
    } catch {
      // Details optional, Formular bleibt nutzbar ohne sie
    }
    setTmdbResults([]);
    setTmdbQuery('');
  }

  async function submit(e) {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      await api.addTitle({
        name,
        category,
        lengthMinutes: category === 'Film' && lengthMinutes ? Number(lengthMinutes) : null,
        seasons: category === 'Serie' && seasons ? Number(seasons) : null,
        provider: provider || null,
        watchlistIds: selectedLists,
      });
      setSuccess(`"${name}" hinzugefügt`);
      setName('');
      setLengthMinutes('');
      setSeasons('');
      setProvider('');
      setSelectedLists([]);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <button className="link-button" onClick={() => onNavigate({ name: 'home' })}>← Zurück</button>
      <h2>Titel hinzufügen</h2>

      <section className="tmdb-search">
        <h3>Über TMDb suchen</h3>
        <input
          placeholder="Titel tippen…"
          value={tmdbQuery}
          onChange={(e) => setTmdbQuery(e.target.value)}
        />
        {tmdbLoading && <p className="muted">Suche…</p>}
        {tmdbError && <p className="error">{tmdbError}</p>}
        <ul className="tmdb-results">
          {tmdbResults.map((r) => (
            <li key={`${r.category}-${r.tmdbId}`}>
              <button className="link-button" onClick={() => pickTmdbResult(r)}>
                {r.category === 'Serie' ? '📺' : '🎞️'} {r.name} {r.releaseDate ? `(${r.releaseDate.slice(0, 4)})` : ''}
              </button>
            </li>
          ))}
        </ul>
      </section>

      <form onSubmit={submit} className="add-title-form">
        <label>
          Name
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <label>
          Kategorie
          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            <option value="Film">Film</option>
            <option value="Serie">Serie</option>
          </select>
        </label>
        {category === 'Film' ? (
          <label>
            Länge (Minuten)
            <input
              type="number"
              value={lengthMinutes}
              onChange={(e) => setLengthMinutes(e.target.value)}
            />
          </label>
        ) : (
          <label>
            Staffeln
            <input
              type="number"
              value={seasons}
              onChange={(e) => setSeasons(e.target.value)}
            />
          </label>
        )}
        <label>
          Anbieter
          <input value={provider} onChange={(e) => setProvider(e.target.value)} />
        </label>

        <fieldset>
          <legend>Zu Listen hinzufügen</legend>
          {watchlists.map((list) => (
            <label key={list.id} className="checkbox-label">
              <input
                type="checkbox"
                checked={selectedLists.includes(list.id)}
                onChange={() => toggleList(list.id)}
              />
              {list.name}
            </label>
          ))}
        </fieldset>

        {error && <p className="error">{error}</p>}
        {success && <p className="success">{success}</p>}
        <button type="submit" className="primary-button">Hinzufügen</button>
      </form>
    </div>
  );
}
