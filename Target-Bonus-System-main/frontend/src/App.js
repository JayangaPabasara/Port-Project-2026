import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { AnimatePresence } from 'framer-motion';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import Login from './components/Login';
import HomePage from './components/HomePage';
import LabourPayment from './components/bonus/LabourPayment';
import NonLabourPayment from './components/bonus/NonLabourPayment';
import SuperAdminDashboardPage from './components/admin/SuperAdminDashboard';
import AdminDashboard from './components/admin/AdminDashboard';
import InquiryPage from './components/inquiry/InquiryPage';
import EmployeeCategoryFile from './components/master-files/EmployeeCategoryFile';
import EmployeeMasterFile from './components/master-files/EmployeeMasterFile';
import RateFile from './components/master-files/RateFile';
import VesselInformationEntry from './components/data-entry/VesselInformationEntry';
import ManpowerEntry from './components/data-entry/ManpowerEntry';
import MonthlyReport from './components/reports/MonthlyReport';
import ProtectedRoute from './components/layout/ProtectedRoute';
import Footer from './components/layout/Footer';
import NotFoundPage from './components/layout/NotFoundPage';
import NavbarDropdown from './components/layout/Navbar';
import PageAnimation from './components/layout/PageAnimation';
import { ThemeProvider, useTheme } from './utils/ThemeContext';
import ThemeToggle from './components/layout/ThemeToggle';


// Check if user is authenticated
const isAuthenticated = () => {
  const token = localStorage.getItem('token');
  const storedUser = localStorage.getItem('user');
  if (!token || !storedUser) return false;
  try {
    JSON.parse(storedUser);
    return true;
  } catch (e) {
    return false;
  }
};

// Add this inner component just before the App function:
function AppShell({ user, setUser, handleLogout, isInitialized }) {
  const { isDark } = useTheme();

  if (!isInitialized) {
    return (
      <div className="min-h-screen bg-[#020617] flex items-center justify-center">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12
                          border-t-2 border-b-2 border-pink-500" />
          <p className="text-white mt-4 font-semibold">Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <>
      {/*
        ALL content goes inside this wrapper div.
        The CSS filter is applied here — NOT on <body> — so that
        position:fixed on ThemeToggle still anchors to the viewport.
      */}
      <div id="theme-wrapper" className={isDark ? '' : 'light-mode'}>
        <Router>
          <div className="min-h-screen flex flex-col">
            <NavbarController user={user} onLogout={handleLogout} />
            <div className="flex-1 overflow-x-hidden relative">
              <AnimatedRoutes setUser={setUser} user={user} />
            </div>
            <Footer />
          </div>
        </Router>
      </div>

      {/*
        ThemeToggle is OUTSIDE #theme-wrapper.
        position:fixed is now relative to the VIEWPORT, not the body,
        so the button stays at the bottom-left corner in both themes.
      */}
      <ThemeToggle />
      <ToastContainer position="top-right" autoClose={4000} theme="dark" />
    </>
  );
}

function App() {
  const [isInitialized, setIsInitialized] = useState(false);
  const [user, setUser] = useState(null);

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      try { setUser(JSON.parse(storedUser)); } catch { /* ignore */ }
    }
    setIsInitialized(true);
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    setUser(null);
    window.location.href = '/login';
  };

  return (
    <ThemeProvider>
      <AppShell
        user={user}
        setUser={setUser}
        handleLogout={handleLogout}
        isInitialized={isInitialized}
      />
    </ThemeProvider>
  );
}

// Separate component to handle Navbar visibility based on route
function NavbarController({ user, onLogout }) {
  const location = useLocation();
  const hideNavbarOn = ['/login', '/'];
  
  const showNavbar = user && !hideNavbarOn.includes(location.pathname);
  
  if (!showNavbar) return null;
  
  return (
    <div className="relative z-50">
      <NavbarDropdown user={user} onLogout={onLogout} />
    </div>
  );
}


function AnimatedRoutes({ setUser, user }) {
  const location = useLocation();

  return (
    <AnimatePresence mode="wait">
      <Routes location={location} key={location.pathname}>
        {/* Public Route */}
        <Route
          path="/login"
          element={user ? <Navigate to="/home" replace /> : <PageAnimation><Login setUser={setUser} /></PageAnimation>}
        />

        {/* Protected Routes */}
        <Route
          path="/home"
          element={
            <ProtectedRoute>
              <PageAnimation><HomePage /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/master-files/employee-category"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <PageAnimation><EmployeeCategoryFile /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/master-files/employee"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <PageAnimation><EmployeeMasterFile /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/master-files/rate-file"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <PageAnimation><RateFile /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/data-entry/vessel"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER', 'DATA_ENTRY']}>
              <PageAnimation><VesselInformationEntry /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/data-entry/manpower"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER', 'DATA_ENTRY']}>
              <PageAnimation><ManpowerEntry /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route path="/data-entry/non-labour" element={<Navigate to="/data-entry/manpower" replace />} />
        <Route
          path="/bonus/labour"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER']}>
              <PageAnimation><LabourPayment /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/bonus/non-labour"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER']}>
              <PageAnimation><NonLabourPayment /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/users"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <PageAnimation><SuperAdminDashboardPage /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route path="/super-admin-dashboard" element={<Navigate to="/admin/users" replace />} />
        <Route
          path="/admin/dashboard"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER']}>
              <PageAnimation><AdminDashboard /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/inquiry"
          element={
            <ProtectedRoute allowedRoles={['DATA_ENTRY']}>
              <PageAnimation><InquiryPage /></PageAnimation>
            </ProtectedRoute>
          }
        />
        <Route
          path="/reports/monthly"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'PAYMENT_OFFICER']}>
              <PageAnimation><MonthlyReport /></PageAnimation>
            </ProtectedRoute>
          }
        />

        {/* Default redirect */}
        <Route path="/" element={<Navigate to={isAuthenticated() ? "/home" : "/login"} replace />} />
        <Route path="/dashboard" element={<Navigate to="/home" replace />} />

        {/* Catch-all — must be the absolute last route */}
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </AnimatePresence>
  );
}

export default App;
