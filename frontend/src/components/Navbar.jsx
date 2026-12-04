import React from 'react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();

  return (
    <div className="navbar">
      <h1>Academic ERP &middot; Fee Payment</h1>
      <div className="user-info">
        <span>{user.fullName}</span>
        <span className="badge">{user.role === 'ADMIN' ? 'Accounts Admin' : 'Student'}</span>
        <button className="btn btn-outline" onClick={logout}>Logout</button>
      </div>
    </div>
  );
}
