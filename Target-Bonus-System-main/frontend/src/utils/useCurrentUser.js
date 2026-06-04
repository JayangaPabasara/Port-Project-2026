import { useState, useEffect } from 'react';

/**
 * Custom hook that reads the current user from localStorage.
 * Components inside ProtectedRoute never need to manually re-check
 * the token — use this hook to access user info and role helpers.
 */
const useCurrentUser = () => {
  const [user, setUser] = useState(null);

  useEffect(() => {
    const stored = localStorage.getItem('user');
    if (stored) {
      try {
        setUser(JSON.parse(stored));
      } catch {
        // Corrupted data — axiosConfig 401 handler will clear it
      }
    }
  }, []);

  const normalizeRoles = () =>
    (user?.roles || []).map((r) => r.replace('ROLE_', ''));

  const isSuperAdmin = () => normalizeRoles().includes('SUPER_ADMIN');
  const isAdmin = () => normalizeRoles().includes('ADMIN');
  const isClerk = () => normalizeRoles().includes('CLERK');
  const hasRole = (role) => normalizeRoles().includes(role);

  return { user, isSuperAdmin, isAdmin, isClerk, hasRole };
};

export default useCurrentUser;
