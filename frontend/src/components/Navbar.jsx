import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Train, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <Link to="/" className="brand">
        <span className="brand-badge">MP</span>
        <Train size={20} />
        <span>MetroPulse</span>
      </Link>

      <nav className="nav-links">
        {(!user || user.role === 'COMMUTER') && (
          <Link
            to="/"
            className={`nav-link ${location.pathname === '/' ? 'active' : ''}`}
          >
            Commuter Portal
          </Link>
        )}
        {user?.role === 'STATION_CONTROLLER' && (
          <Link
            to="/gate"
            className={`nav-link ${location.pathname === '/gate' ? 'active' : ''}`}
          >
            AFC Gate Console
          </Link>
        )}
        {user?.role === 'METRO_ADMIN' && (
          <Link
            to="/admin"
            className={`nav-link ${location.pathname === '/admin' ? 'active' : ''}`}
          >
            OCC Admin Dashboard
          </Link>
        )}
      </nav>

      <div className="user-pill">
        {user ? (
          <>
            <span>{user.fullName}</span>
            <span className="role-tag">{user.role}</span>
            <button className="btn btn-secondary btn-sm" onClick={handleLogout}>
              <LogOut size={14} /> Logout
            </button>
          </>
        ) : (
          <Link to="/login" className="btn btn-primary btn-sm">
            Sign In / Register
          </Link>
        )}
      </div>
    </header>
  );
}
