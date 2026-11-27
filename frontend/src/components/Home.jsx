export default function Home({ onNavigate }) {
  return (
    <div className="home">
      <button className="nav-tile" onClick={() => onNavigate({ name: 'overview' })}>
        📚 Meine Listen
      </button>
      <button className="nav-tile" onClick={() => onNavigate({ name: 'add' })}>
        ➕ Hinzufügen
      </button>
    </div>
  );
}
