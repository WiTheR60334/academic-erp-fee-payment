import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import api, { setAuthToken } from '../services/api';

const AuthContext = createContext(null);

const TOKEN_KEY = 'fee_payment_jwt';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [authError, setAuthError] = useState(null);

  const loadCurrentUser = useCallback(async (token) => {
    if (!token) {
      setUser(null);
      setLoading(false);
      return;
    }
    setAuthToken(token);
    try {
      const res = await api.get('/api/me');
      setUser(res.data);
    } catch (err) {
      // Expired/invalid token -> clear it rather than leaving a broken session
      localStorage.removeItem(TOKEN_KEY);
      setAuthToken(null);
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    // Handle redirect back from backend after Google OAuth
    const params = new URLSearchParams(window.location.search);
    const tokenFromUrl = params.get('token');
    const errorFromUrl = params.get('error');

    if (tokenFromUrl) {
      localStorage.setItem(TOKEN_KEY, tokenFromUrl);
      window.history.replaceState({}, document.title, window.location.pathname);
      loadCurrentUser(tokenFromUrl);
      return;
    }

    if (errorFromUrl) {
      setAuthError(describeError(errorFromUrl));
      window.history.replaceState({}, document.title, window.location.pathname);
      setLoading(false);
      return;
    }

    const existingToken = localStorage.getItem(TOKEN_KEY);
    loadCurrentUser(existingToken);
  }, [loadCurrentUser]);

  const login = () => {
    const backendBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
    window.location.href = `${backendBase}/oauth2/authorization/google`;
  };

  const logout = async () => {
    try {
      await api.post('/api/auth/logout');
    } catch {
      // Logout should always succeed client-side even if the call fails
    }
    localStorage.removeItem(TOKEN_KEY);
    setAuthToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, authError, setAuthError, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

function describeError(code) {
  switch (code) {
    case 'email_not_registered':
      return 'This Google account is not registered as a Student or Admin. Please contact the Accounts department.';
    case 'account_disabled':
      return 'This account has been disabled. Please contact the Accounts department.';
    case 'no_email_from_google':
      return 'Google did not share an email address with this app. Please try a different account.';
    case 'oauth_failed':
      return 'Google sign-in failed. Please try again.';
    default:
      return 'Something went wrong while signing in. Please try again.';
  }
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
