import { useEffect, useState } from 'react';
import { api, getCurrentUserId, clearCurrentUserId } from './api.js';
import ProfileSelect from './components/ProfileSelect.jsx';
import Home from './components/Home.jsx';
import WatchlistOverview from './components/WatchlistOverview.jsx';
import WatchlistDetail from './components/WatchlistDetail.jsx';
import AddTitleForm from './components/AddTitleForm.jsx';

export default function App() {
  const [currentUser, setCurrentUser] = useState(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [page, setPage] = useState({ name: 'home' });

  useEffect(() => {
    const storedId = getCurrentUserId();
    if (!storedId) {
      setCheckingSession(false);
      return;
    }
    api.getUsers()
      .then((users) => {
        const user = users.find((u) => u.id === storedId);
        if (user) setCurrentUser(user);
      })
      .finally(() => setCheckingSession(false));
  }, []);

  function switchProfile() {
    clearCurrentUserId();
    setCurrentUser(null);
    setPage({ name: 'home' });
  }

  if (checkingSession) return null;

  if (!currentUser) {
    return <ProfileSelect onSelected={setCurrentUser} />;
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1 onClick={() => setPage({ name: 'home' })}>🎬 Watchlist</h1>
        <button className="link-button" onClick={switchProfile}>
          {currentUser.displayName || 'Profil'} wechseln
        </button>
      </header>

      <main>
        {page.name === 'home' && <Home onNavigate={setPage} />}
        {page.name === 'overview' && (
          <WatchlistOverview category={page.category} onNavigate={setPage} />
        )}
        {page.name === 'detail' && (
          <WatchlistDetail
            category={page.category}
            watchlistId={page.watchlistId}
            watchlistName={page.watchlistName}
            onNavigate={setPage}
          />
        )}
        {page.name === 'add' && (
          <AddTitleForm category={page.category} onNavigate={setPage} />
        )}
      </main>
    </div>
  );
}
