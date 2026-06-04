import React from 'react';
import { Navigate } from 'react-router-dom';

const ProtectedRoute = ({ children, allowedRoles = [] }) => {
  const token = localStorage.getItem('token');
  const storedUser = localStorage.getItem('user');
  if (!token || !storedUser) return <Navigate to="/login" replace />;
  try {
    const user = JSON.parse(storedUser);
    const userRoles = (Array.isArray(user.roles) ? user.roles : [user.role])
      .filter(Boolean)
      .map((r) => r.replace('ROLE_', ''));
    if (allowedRoles.length > 0) {
      const allowed = allowedRoles.map((r) => r.replace('ROLE_', ''));
      if (!userRoles.some((r) => allowed.includes(r))) return <Navigate to="/home" replace />;
    }
    return children;
  } catch {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    return <Navigate to="/login" replace />;
  }
};
export default ProtectedRoute;
