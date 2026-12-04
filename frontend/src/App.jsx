import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import StudentDashboard from './pages/StudentDashboard';
import AdminDashboard from './pages/AdminDashboard';

export default function App() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div className="spinner-wrap">Loading…</div>;
  }

  return (
    <div className="app-shell">
      {user && <Navbar />}
      <Routes>
        <Route
          path="/"
          element={
            !user ? (
              <LoginPage />
            ) : user.role === 'ADMIN' ? (
              <Navigate to="/admin" replace />
            ) : (
              <Navigate to="/student" replace />
            )
          }
        />
        <Route
          path="/student"
          element={
            user?.role === 'STUDENT' ? <StudentDashboard /> : <Navigate to="/" replace />
          }
        />
        <Route
          path="/admin"
          element={
            user?.role === 'ADMIN' ? <AdminDashboard /> : <Navigate to="/" replace />
          }
        />
        <Route path="/oauth/callback" element={<Navigate to="/" replace />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
}
