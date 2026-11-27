export default function Home({ onNavigate }) {
  return (
    <div className="home">
      <button className="nav-tile" onClick={() => onNavigate({ name: 'overview', category: 'Film' })}>
        🎞️ Filme
      </button>
      <button className="nav-tile" onClick={() => onNavigate({ name: 'overview', category: 'Serie' })}>
        📺 Serien
      </button>
      <button className="nav-tile" onClick={() => onNavigate({ name: 'add', category: 'Film' })}>
        ➕ Hinzufügen
      </button>
    </div>
  );
}
