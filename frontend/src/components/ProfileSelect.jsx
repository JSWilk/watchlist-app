import { useEffect, useState } from 'react';
import { api, setCurrentUserId } from '../api.js';

export default function ProfileSelect({ onSelected }) {
  const [users, setUsers] = useState([]);
  const [newName, setNewName] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.getUsers()
      .then(setUsers)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  function selectUser(user) {
    setCurrentUserId(user.id);
    onSelected(user);
  }

  async function createProfile(e) {
    e.preventDefault();
    if (!newName.trim()) return;
    try {
      const user = await api.createUser(newName.trim());
      setUsers((prev) => [...prev, user]);
      setNewName('');
      selectUser(user);
    } catch (err) {
      setError(err.message);
    }
  }

  if (loading) return <div className="page-center">Lade Profile…</div>;

  return (
    <div className="page-center">
      <h1>Wer bist du?</h1>
      {error && <p className="error">{error}</p>}
      <div className="profile-list">
        {users.map((u) => (
          <button key={u.id} className="profile-button" onClick={() => selectUser(u)}>
            {u.displayName}
          </button>
        ))}
      </div>
      {users.length < 2 && (
        <form onSubmit={createProfile} className="profile-form">
          <input
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="Neues Profil anlegen"
          />
          <button type="submit">Anlegen</button>
        </form>
      )}
    </div>
  );
}
