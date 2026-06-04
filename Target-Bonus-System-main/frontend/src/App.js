import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { AnimatePresence } from 'framer-motion';

// Layout
import Navbar from './components/layout/Navbar';
import Footer from './components/layout/Footer';
import PageAnimation from './components/layout/PageAnimation';
import ProtectedRoute from './components/layout/ProtectedRoute';

// Pages
import Login from './components/Login';
import HomePage from './components/HomePage';

// Master data
import CargoInformation from './components/master-data/CargoInformation';
import VesselInformation from './components/master-data/VesselInformation';
import LabourInformation from './components/master-data/LabourInformation';
import NonLabourRegister from './components/master-data/NonLabourRegister';

// Bonus
import LabourBonusEntry from './components/bonus/LabourBonusEntry';
import NonLabourPayments from './components/bonus/NonLabourPayments';
import BatchBonusEntry from './components/bonus/BatchBonusEntry';

// Reports
import MonthlyReport from './components/reports/MonthlyReport';
import BonusReport from './components/reports/BonusReport';

// Admin
import SuperAdminDashboard from './components/admin/SuperAdminDashboard';

const isAuthenticated = () => {
  const token = localStorage.getItem('token');
  const storedUser = localStorage.getItem('user');
  if (!token || !storedUser) return false;
  try {
    JSON.parse(storedUser);
    return true;
  } catch {
    return false;
  }
};

function App() {
  const [isInitialized, setIsInitialized] = useState(false);
  const [user, setUser] = useState(null);

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      try {
        setUser(JSON.parse(storedUser));
      } catch {
        // invalid data — leave user null
      }
    }
    setIsInitialized(true);
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    setUser(null);
    window.location.href = '/login';
  };

  if (!isInitialized) {
    return (
      <div className="min-h-screen bg-[#020617] flex items-center justify-center">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-pink-500" />
          <p className="text-white mt-4 font-semibold">Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <Router>
      <div className="min-h-screen flex flex-col">
        <NavbarController user={user} onLogout={handleLogout} />
        <div className="flex-1 overflow-x-hidden relative">
          <AnimatedRoutes setUser={setUser} user={user} />
        </div>
        <Footer />
      </div>
    </Router>
  );
}

function NavbarController({ user, onLogout }) {
  const location = useLocation();
  const hideOn = ['/login', '/'];
  if (!user || hideOn.includes(location.pathname)) return null;
  return (
    <div className="relative z-50">
      <Navbar user={user} onLogout={onLogout} />
    </div>
  );
}

function AnimatedRoutes({ setUser, user }) {
  const location = useLocation();
  return (
    <AnimatePresence mode="wait">
      <Routes location={location} key={location.pathname}>

        {/* Public */}
        <Route
          path="/login"
          element={user ? <Navigate to="/home" replace /> : <PageAnimation><Login setUser={setUser} /></PageAnimation>}
        />

        {/* Home */}
        <Route path="/home" element={<ProtectedRoute><PageAnimation><HomePage /></PageAnimation></ProtectedRoute>} />

        {/* Master data */}
        <Route path="/vessel-information" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <PageAnimation><VesselInformation /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/labour-information" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <PageAnimation><LabourInformation /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/cargo-information" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <PageAnimation><CargoInformation /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/nonlabour-info" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ADMIN']}>
            <PageAnimation><NonLabourRegister /></PageAnimation>
          </ProtectedRoute>
        } />

        {/* Bonus */}
        <Route path="/bonus/daily" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ADMIN', 'CLERK']}>
            <PageAnimation><LabourBonusEntry /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/non-labour-information" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'CLERK']}>
            <PageAnimation><NonLabourPayments /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/bonus/batch" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ADMIN']}>
            <PageAnimation><BatchBonusEntry /></PageAnimation>
          </ProtectedRoute>
        } />

        {/* Reports */}
        <Route path="/bonus/report" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ADMIN', 'CLERK']}>
            <PageAnimation><MonthlyReport /></PageAnimation>
          </ProtectedRoute>
        } />
        <Route path="/bonus/final-report" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN', 'ADMIN']}>
            <PageAnimation><BonusReport /></PageAnimation>
          </ProtectedRoute>
        } />

        {/* Admin */}
        <Route path="/super-admin-dashboard" element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <PageAnimation><SuperAdminDashboard /></PageAnimation>
          </ProtectedRoute>
        } />

        {/* Redirects */}
        <Route path="/" element={<Navigate to={isAuthenticated() ? '/home' : '/login'} replace />} />
        <Route path="/dashboard" element={<Navigate to="/home" replace />} />
      </Routes>
    </AnimatePresence>
  );
}

export default App;
