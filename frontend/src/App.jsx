import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/Navbar';
import AlertBanner from './components/AlertBanner';
import LoginPage from './pages/LoginPage';
import CommuterPortal from './pages/CommuterPortal';
import GateConsole from './pages/GateConsole';
import AdminDashboard from './pages/AdminDashboard';

function ProtectedRoute({ allowedRoles, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (allowedRoles && !allowedRoles.includes(user.role)) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div className="app-shell">
          <Navbar />
          <AlertBanner />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<CommuterPortal />} />
              <Route path="/login" element={<LoginPage />} />
              <Route
                path="/gate"
                element={
                  <ProtectedRoute allowedRoles={['STATION_CONTROLLER']}>
                    <GateConsole />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/admin"
                element={
                  <ProtectedRoute allowedRoles={['METRO_ADMIN']}>
                    <AdminDashboard />
                  </ProtectedRoute>
                }
              />
            </Routes>
          </main>
        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}
