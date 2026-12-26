import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const [isRegister, setIsRegister] = useState(false);
  const [form, setForm] = useState({ fullName: '', email: '', phone: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login, register } = useAuth();
  const navigate = useNavigate();

  const redirectByRole = (role) => {
    if (role === 'METRO_ADMIN') navigate('/admin');
    else if (role === 'STATION_CONTROLLER') navigate('/gate');
    else navigate('/');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const userData = isRegister
        ? await register(form)
        : await login(form.email, form.password);
      redirectByRole(userData.role);
    } catch (err) {
      const data = err.response?.data;
      if (data?.details && typeof data.details === 'object') {
        setError(Object.values(data.details).join('. '));
      } else {
        setError(data?.message || 'Authentication failed');
      }
    } finally {
      setLoading(false);
    }
  };

  const quickLogin = async (email, password) => {
    setError('');
    setLoading(true);
    try {
      const userData = await login(email, password);
      redirectByRole(userData.role);
    } catch (err) {
      setError(err.response?.data?.message || 'Demo login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 460, margin: '2rem auto' }}>
      <div className="card">
        <h2 className="card-title">{isRegister ? 'Create Commuter Account' : 'Sign In to MetroPulse'}</h2>
        {error && <div className="feedback-box feedback-red" style={{ marginBottom: '1rem', marginTop: 0 }}>{error}</div>}

        <form onSubmit={handleSubmit}>
          {isRegister && (
            <>
              <div className="form-group">
                <label>Full Name</label>
                <input
                  required
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                  placeholder="Aarav Kulkarni"
                />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input
                  required
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                  placeholder="9800000003"
                />
              </div>
            </>
          )}
          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              required
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              placeholder="commuter@metropulse.in"
            />
          </div>
          <div className="form-group">
            <label>Password {isRegister && <span style={{ fontWeight: 400 }}>(min 6 characters)</span>}</label>
            <input
              type="password"
              required
              minLength={isRegister ? 6 : undefined}
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              placeholder="••••••••"
            />
          </div>

          <button className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Please wait...' : isRegister ? 'Register as Commuter' : 'Sign In'}
          </button>
        </form>

        <div style={{ marginTop: '1rem', textAlign: 'center' }}>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => { setIsRegister(!isRegister); setError(''); }}
          >
            {isRegister ? 'Already have an account? Sign In' : 'New Commuter? Create Account'}
          </button>
        </div>

        {!isRegister && (
          <div style={{ marginTop: '1.25rem', borderTop: '1px solid var(--border)', paddingTop: '1rem' }}>
            <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '0.5rem', fontWeight: 600 }}>
              Quick Demo Role Sign-In:
            </p>
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => quickLogin('commuter@metropulse.in', 'commuter123')}>
                Commuter
              </button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => quickLogin('controller@metropulse.in', 'gate123')}>
                Station Controller
              </button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => quickLogin('admin@metropulse.in', 'admin123')}>
                OCC Metro Admin
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
