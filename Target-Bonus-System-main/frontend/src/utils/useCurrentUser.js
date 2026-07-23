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

  const isAdmin = () => normalizeRoles().includes('ADMIN');
  const isPaymentOfficer = () => normalizeRoles().includes('PAYMENT_OFFICER');
  const isDataEntry = () => normalizeRoles().includes('DATA_ENTRY');
  const hasRole = (role) => normalizeRoles().includes(role);

  // Helper: can manage master files (ADMIN only)
  const canManageMasterFiles = () => isAdmin();

  // Helper: can access data entry forms
  const canDoDataEntry = () => isAdmin() || isPaymentOfficer() || isDataEntry();

  // Helper: can access bonus payment
  const canViewBonus = () => isAdmin() || isPaymentOfficer();

  // Helper: can manage users
  const canManageUsers = () => isAdmin();

  // Helper: can access admin dashboard
  const canSeeDashboard = () => isAdmin() || isPaymentOfficer();

  return {
    user, isAdmin, isPaymentOfficer, isDataEntry,
    canManageMasterFiles, canDoDataEntry, canViewBonus,
    canManageUsers, canSeeDashboard, hasRole,
  };
};

export default useCurrentUser;
