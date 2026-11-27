import { useEffect, useState } from 'react';
import { api, getCurrentUserId } from '../api.js';

export default function TitleEntry({ title, watchlistId, onChanged }) {
  const [ratings, setRatings] = useState([]);
  const [showRating, setShowRating] = useState(false);

  useEffect(() => {
    if (showRating) {
      api.getRatings(title.id).then(setRatings).catch(() => {});
    }
  }, [showRating, title.id]);

  async function toggleWatched() {
    await api.setWatched(title.id, !title.watched);
    onChanged();
  }

  async function removeFromList() {
    if (watchlistId == null) {
      if (!confirm(`"${title.name}" überall löschen?`)) return;
      await api.deleteTitleEverywhere(title.id);
    } else {
      await api.removeTitleFromWatchlist(title.id, watchlistId);
    }
    onChanged();
  }

  async function rate(value) {
    await api.setRating(title.id, value);
    const updated = await api.getRatings(title.id);
    setRatings(updated);
  }

  const myRating = ratings.find((r) => r.userId === getCurrentUserId());

  return (
    <div className={`title-entry ${title.watched ? 'watched' : ''}`}>
      <div className="title-main">
        <span className="title-name">{title.name}</span>
        <span className="title-meta">
          {title.category === 'Serie' ? '📺' : '🎞️'}{' '}
          {title.category === 'Serie'
            ? (title.seasons ? `${title.seasons} Staffeln` : '')
            : (title.lengthMinutes ? `${title.lengthMinutes} min` : '')}
          {title.provider ? ` · ${title.provider}` : ''}
        </span>
      </div>
      <div className="title-actions">
        <button className="icon-button" title="Gesehen" onClick={toggleWatched}>
          {title.watched ? '✅' : '⬜'}
        </button>
        <button className="icon-button" title="Bewerten" onClick={() => setShowRating((v) => !v)}>⭐</button>
        <button className="icon-button" title="Entfernen" onClick={removeFromList}>🗑️</button>
      </div>

      {showRating && (
        <div className="rating-panel">
          <div className="stars">
            {[1, 2, 3, 4, 5].map((n) => (
              <button
                key={n}
                className={`star ${myRating && n <= myRating.value ? 'filled' : ''}`}
                onClick={() => rate(n)}
              >
                ★
              </button>
            ))}
          </div>
          <ul className="rating-list">
            {ratings.map((r) => (
              <li key={r.userId}>{r.displayName}: {r.value}/5</li>
            ))}
            {ratings.length === 0 && <li>Noch keine Bewertung</li>}
          </ul>
        </div>
      )}
    </div>
  );
}
